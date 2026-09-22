package com.workoutplus.app.data

import android.content.Context
import android.util.Log
import com.workoutplus.app.data.engine.DraftSet
import com.workoutplus.app.data.engine.WorkoutSnapshot
import com.workoutplus.app.data.local.dao.WorkoutSessionDao
import com.workoutplus.app.data.local.entity.SetEntry
import com.workoutplus.app.data.local.entity.WorkoutSession
import com.workoutplus.app.data.notifications.NotificationState
import com.workoutplus.app.data.notifications.RestAlarm
import com.workoutplus.app.data.notifications.WorkoutNotifications
import com.workoutplus.app.domain.model.ExerciseTemplate
import com.workoutplus.app.domain.model.Plan
import com.workoutplus.app.domain.model.Workout
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

data class EngineState(
    val workout: Workout? = null,
    val planID: String? = null,
    val startDate: Long? = null,
    val drafts: Map<String, List<DraftSet>> = emptyMap(),
    val loggedExercises: Set<String> = emptySet(),
    val substitutions: Map<String, ExerciseTemplate> = emptyMap(),
    val lastActivity: Long? = null,
    val resolvedBodyweightKg: Double? = null,
    val lastSaveError: String? = null,
    val restEndsAt: Long? = null,
    val restTotal: Int = 0,
    val restingFor: String? = null,
    val upNext: String? = null,
    val upNextIsSuperset: Boolean = false,
) {
    val isActive: Boolean get() = workout != null
}

/** A workout together with the plan it came from. */
data class WorkoutRef(val planID: String, val workout: Workout) {
    val id: String get() = Plan.slug(planID, workout.id)
}

/** An exercise slot together with the workout and plan it belongs to. */
data class ExerciseRef(val planID: String, val workoutID: String, val exercise: ExerciseTemplate) {
    val id: String get() = "$planID/$workoutID/${exercise.id}"
}

@Singleton
class WorkoutEngine @Inject constructor(
    @ApplicationContext private val context: Context,
    private val sessionDao: WorkoutSessionDao,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private val snapshotFile = File(context.filesDir, "active-workout.json")

    private val _state = MutableStateFlow(EngineState())
    val state: StateFlow<EngineState> = _state.asStateFlow()

    var restAlertsEnabled: Boolean = false

    private var restJob: Job? = null

    companion object {
        const val bodyweightFreshnessWindow: Long = 30L * 24 * 3600 * 1000
    }

    // MARK: Bodyweight

    fun resolveBodyweight(bodyStats: List<com.workoutplus.app.data.local.entity.BodyStat>): Double? {
        _state.value.resolvedBodyweightKg?.let { return it }
        val recent = bodyStats.firstOrNull { it.weightKg != null } ?: return null
        val weight = recent.weightKg ?: return null
        if (System.currentTimeMillis() - recent.date > bodyweightFreshnessWindow) return null
        _state.value = _state.value.copy(resolvedBodyweightKg = weight)
        return weight
    }

    fun setResolvedBodyweight(kg: Double) {
        _state.value = _state.value.copy(resolvedBodyweightKg = kg)
    }

    fun isRunning(w: Workout, planID: String): Boolean {
        val s = _state.value
        return s.workout?.id == w.id && s.planID == planID
    }

    fun isRunning(ref: WorkoutRef): Boolean = isRunning(ref.workout, ref.planID)

    fun isRunning(ref: ExerciseRef): Boolean {
        val s = _state.value
        return s.workout?.id == ref.workoutID && s.planID == ref.planID
    }

    fun isLogged(slotID: String): Boolean = _state.value.loggedExercises.contains(slotID)

    fun completedSets(slotID: String): Int =
        _state.value.drafts[slotID]?.count { it.isDone } ?: 0

    fun isComplete(template: ExerciseTemplate): Boolean =
        completedSets(template.id) >= maxOf(template.sets, 1)

    val progressText: String
        get() {
            val s = _state.value
            val workout = s.workout ?: return ""
            return "${s.loggedExercises.size}/${workout.exercises.size}"
        }

    // MARK: Substitutions

    fun effective(template: ExerciseTemplate): ExerciseTemplate =
        _state.value.substitutions[template.id] ?: template

    fun substitute(replacement: ExerciseTemplate, slotID: String) {
        val s = _state.value
        val drafts = s.drafts.toMutableMap().apply { remove(slotID) }
        _state.value = s.copy(
            substitutions = s.substitutions + (slotID to replacement),
            drafts = drafts,
            loggedExercises = s.loggedExercises - slotID,
            lastActivity = System.currentTimeMillis(),
        )
        persist()
        notifyUpdate()
    }

    fun clearSubstitution(slotID: String) {
        val s = _state.value
        val drafts = s.drafts.toMutableMap().apply { remove(slotID) }
        _state.value = s.copy(
            substitutions = s.substitutions - slotID,
            drafts = drafts,
            loggedExercises = s.loggedExercises - slotID,
            lastActivity = System.currentTimeMillis(),
        )
        persist()
        notifyUpdate()
    }

    // MARK: Lifecycle

    fun start(workout: Workout, planID: String) {
        stopRest()
        _state.value = EngineState(
            workout = workout,
            planID = planID,
            startDate = System.currentTimeMillis(),
            lastActivity = System.currentTimeMillis(),
        )
        persist()
        WorkoutNotifications.start(context, notificationState())
    }

    fun saveSets(sets: List<DraftSet>, slotID: String, restSeconds: Int?, exerciseName: String?) {
        val s = _state.value
        _state.value = s.copy(
            drafts = s.drafts + (slotID to sets),
            loggedExercises = s.loggedExercises + slotID,
            lastActivity = System.currentTimeMillis(),
        )
        persist()
        if (restSeconds != null && restSeconds > 0) {
            startRest(restSeconds, exerciseName, slotID)
        } else {
            notifyUpdate()
        }
    }

    fun cancel() {
        stopRest()
        _state.value = EngineState()
        clearSnapshot()
        WorkoutNotifications.stop(context)
    }

    val resolvedEndDate: Long
        get() {
            val last = _state.value.lastActivity
            if (last != null && System.currentTimeMillis() - last > 3 * 3600 * 1000) return last
            return System.currentTimeMillis()
        }

    // MARK: Rest timer

    fun startRest(seconds: Int, exercise: String?, finishedSlot: String?) {
        if (seconds <= 0) return
        val s = _state.value
        val hop = if (finishedSlot != null) nextStop(finishedSlot) else null
        val endAt = System.currentTimeMillis() + seconds * 1000L
        _state.value = s.copy(
            restEndsAt = endAt,
            restTotal = seconds,
            restingFor = exercise,
            upNext = hop?.first,
            upNextIsSuperset = hop?.second ?: false,
        )
        armRestTimer(endAt)
    }

    private fun nextStop(afterSlotID: String): Pair<String, Boolean>? {
        val s = _state.value
        val workout = s.workout ?: return null
        val index = workout.exercises.indexOfFirst { it.id == afterSlotID }
        if (index < 0) return null
        val finished = workout.exercises[index]

        val group = finished.supersetGroup
        if (group != null) {
            val partner = workout.exercises.firstOrNull {
                it.id != afterSlotID && it.supersetGroup == group && !isComplete(it)
            }
            if (partner != null) return effective(partner).name to true
        }

        if (!isComplete(finished)) return null

        val after = workout.exercises.drop(index + 1)
        val before = workout.exercises.take(index)
        val next = (after + before).firstOrNull { !isComplete(it) } ?: return null
        return effective(next).name to false
    }

    fun adjustRest(delta: Int) {
        val s = _state.value
        val current = s.restEndsAt ?: return
        val newEnd = current + delta * 1000L
        if (newEnd <= System.currentTimeMillis()) {
            stopRest()
            return
        }
        _state.value = s.copy(restEndsAt = newEnd, restTotal = maxOf(0, s.restTotal + delta))
        armRestTimer(newEnd)
    }

    fun stopRest() {
        restJob?.cancel()
        restJob = null
        val s = _state.value
        _state.value = s.copy(
            restEndsAt = null, restTotal = 0, restingFor = null,
            upNext = null, upNextIsSuperset = false,
        )
        RestAlarm.cancel(context)
        notifyUpdate()
    }

    private fun armRestTimer(endAt: Long) {
        restJob?.cancel()
        if (restAlertsEnabled) {
            RestAlarm.schedule(context, endAt, _state.value.restingFor)
        } else {
            RestAlarm.cancel(context)
        }
        notifyUpdate()
        restJob = scope.launch {
            val delayMs = endAt - System.currentTimeMillis()
            if (delayMs > 0) delay(delayMs)
            if (_state.value.restEndsAt != endAt) return@launch
            _state.value = _state.value.copy(
                restEndsAt = null, restTotal = 0, restingFor = null,
                upNext = null, upNextIsSuperset = false,
            )
            notifyUpdate()
        }
    }

    // MARK: Crash recovery snapshot

    private fun persist() {
        val s = _state.value
        val workout = s.workout ?: return
        val start = s.startDate ?: return
        val snap = WorkoutSnapshot(
            workout = workout,
            startDate = start,
            drafts = s.drafts,
            logged = s.loggedExercises.toList(),
            substitutions = s.substitutions,
            lastActivity = s.lastActivity ?: System.currentTimeMillis(),
            planID = s.planID,
        )
        try {
            snapshotFile.writeText(json.encodeToString(snap))
        } catch (e: Exception) {
            Log.e("WorkoutEngine", "Snapshot write failed: ${e.message}")
        }
    }

    fun clearSnapshot() {
        try {
            if (snapshotFile.exists()) snapshotFile.delete()
        } catch (e: Exception) {
            // ignore
        }
    }

    fun pendingSnapshot(): WorkoutSnapshot? {
        return try {
            if (!snapshotFile.exists()) null
            else json.decodeFromString<WorkoutSnapshot>(snapshotFile.readText())
        } catch (e: Exception) {
            null
        }
    }

    fun resume(snap: WorkoutSnapshot, fallbackPlanID: String) {
        _state.value = EngineState(
            workout = snap.workout,
            planID = snap.planID ?: fallbackPlanID,
            startDate = snap.startDate,
            drafts = snap.drafts,
            loggedExercises = snap.logged.toSet(),
            substitutions = snap.substitutions,
            lastActivity = snap.lastActivity,
        )
        WorkoutNotifications.start(context, notificationState())
    }

    // MARK: Commit

    /** Commits the session to the database. Returns true when saved. */
    suspend fun finish(bodyweightKg: Double?): Boolean {
        val s = _state.value
        val workout = s.workout ?: return false
        val start = s.startDate ?: return false
        val end = resolvedEndDate

        val session = WorkoutSession(
            id = UUID.randomUUID().toString(),
            date = start,
            endDate = end,
            workoutID = workout.id,
            workoutName = workout.name,
            planID = s.planID ?: "",
            bodyweightKgAtTime = s.resolvedBodyweightKg,
        )

        try {
            sessionDao.insertSession(session)
            val entries = mutableListOf<SetEntry>()
            workout.exercises.forEachIndexed { index, ex ->
                val sets = s.drafts[ex.id] ?: return@forEachIndexed
                val eff = effective(ex)
                val performed = sets.filter { !it.isEmptyPlaceholder }
                performed.forEachIndexed { i, d ->
                    entries.add(
                        SetEntry(
                            id = UUID.randomUUID().toString(),
                            sessionId = session.id,
                            exerciseName = eff.name,
                            category = eff.category,
                            setNumber = i + 1,
                            weightKg = d.weightKg,
                            reps = d.reps,
                            seconds = d.seconds,
                            isTimed = eff.isTimed,
                            substitutedFor = if (eff.id == ex.id) null else ex.name,
                            orderIndex = index,
                            isWarmup = d.isWarmup,
                            isAssisted = d.isAssisted,
                            rir = d.rir,
                            targetLow = eff.repRangeLow,
                            targetHigh = eff.repRangeHigh,
                            performedAt = d.finishedAt,
                        )
                    )
                }
            }
            if (entries.isNotEmpty()) sessionDao.insertSets(entries)
        } catch (e: Exception) {
            _state.value = _state.value.copy(
                lastSaveError = "Couldn't save this workout: ${e.message}. It's still here — try Finish again."
            )
            return false
        }

        cancel()
        return true
    }

    // MARK: Notifications

    private fun notificationState(): NotificationState {
        val s = _state.value
        return NotificationState(
            workoutName = s.workout?.let { com.workoutplus.app.domain.i18n.ContentI18n.workoutName(it) } ?: "",
            progress = progressText,
            startDate = s.startDate ?: System.currentTimeMillis(),
            restEndsAt = s.restEndsAt,
            restingFor = s.restingFor,
            upNext = s.upNext,
        )
    }

    private fun notifyUpdate() {
        if (!_state.value.isActive) return
        WorkoutNotifications.update(context, notificationState())
    }
}
