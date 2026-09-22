package com.workoutplus.app.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.workoutplus.app.data.AppSettings
import com.workoutplus.app.data.PlanStore
import com.workoutplus.app.data.WorkoutEngine
import com.workoutplus.app.data.toTemplate
import com.workoutplus.app.data.engine.DraftSet
import com.workoutplus.app.data.image.DiskImageCache
import com.workoutplus.app.data.local.dao.BodyStatDao
import com.workoutplus.app.data.local.dao.WorkoutSessionDao
import com.workoutplus.app.data.local.entity.BodyStat
import com.workoutplus.app.data.local.entity.WorkoutSessionWithSets
import com.workoutplus.app.data.service.SetPrefill
import com.workoutplus.app.data.service.SetPrefillService
import com.workoutplus.app.domain.model.ExerciseTemplate
import com.workoutplus.app.domain.model.Plan
import com.workoutplus.app.domain.model.Workout
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AppViewModel @Inject constructor(
    val engine: WorkoutEngine,
    val planStore: PlanStore,
    val settings: AppSettings,
    val imageCache: DiskImageCache,
    val library: com.workoutplus.app.data.ExerciseLibrary,
    val runTracker: com.workoutplus.app.data.run.RunTracker,
    private val sessionDao: WorkoutSessionDao,
    private val bodyStatDao: BodyStatDao,
    private val runDao: com.workoutplus.app.data.local.dao.RunSessionDao,
) : ViewModel() {

    val engineState = engine.state
    val plans = planStore.plans
    val activePlanID = planStore.activePlanID
    val settingsState = settings.state

    val sessions: StateFlow<List<WorkoutSessionWithSets>> =
        sessionDao.observeSessionsWithSets().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val bodyStats: StateFlow<List<BodyStat>> =
        bodyStatDao.observeAll().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val libraryExercises: StateFlow<List<com.workoutplus.app.data.local.entity.LibraryExercise>> =
        library.exercises.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun addLibraryExercise(item: com.workoutplus.app.data.local.entity.LibraryExercise) {
        viewModelScope.launch { library.add(item) }
    }

    fun updateLibraryExercise(item: com.workoutplus.app.data.local.entity.LibraryExercise) {
        viewModelScope.launch { library.update(item) }
    }

    fun deleteLibraryExercise(item: com.workoutplus.app.data.local.entity.LibraryExercise) {
        viewModelScope.launch { library.delete(item) }
    }

    fun substituteWithLibrary(item: com.workoutplus.app.data.local.entity.LibraryExercise, slotID: String) {
        engine.substitute(item.toTemplate(), slotID)
    }

    fun libraryExercise(id: String, onResult: (com.workoutplus.app.data.local.entity.LibraryExercise?) -> Unit) {
        viewModelScope.launch { onResult(library.get(id)) }
    }

    // MARK: Run

    val runState = runTracker.state

    val runs: StateFlow<List<com.workoutplus.app.data.local.entity.RunSession>> =
        runDao.observeAll().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun startRun(useGps: Boolean) {
        val bw = bodyStats.value.firstOrNull { it.weightKg != null }?.weightKg
        runTracker.start(useGps, bw, bw != null)
    }

    fun setManualDistance(meters: Double) = runTracker.setManualDistance(meters)

    fun finishRun(onDone: (com.workoutplus.app.data.local.entity.RunSession?) -> Unit) {
        val session = runTracker.finish()
        if (session != null) {
            viewModelScope.launch { runDao.insert(session) }
        }
        onDone(session)
    }

    fun cancelRun() = runTracker.cancel()

    fun deleteRun(run: com.workoutplus.app.data.local.entity.RunSession) {
        viewModelScope.launch { runDao.delete(run) }
    }

    val activePlan: Plan get() = planStore.activePlan

    // MARK: Workout lifecycle

    fun startWorkout(workout: Workout, planID: String) {
        engine.start(workout, planID)
    }

    fun cancelWorkout() = engine.cancel()

    fun finishWorkout(onDone: (Boolean) -> Unit) {
        viewModelScope.launch {
            val bw = bodyStats.value.firstOrNull { it.weightKg != null }?.weightKg
            val ok = engine.finish(bw)
            onDone(ok)
        }
    }

    fun resumeSnapshot(fallbackPlanID: String, snapshot: com.workoutplus.app.data.engine.WorkoutSnapshot) {
        engine.resume(snapshot, fallbackPlanID)
    }

    fun clearSnapshot() = engine.clearSnapshot()

    fun pendingSnapshot() = engine.pendingSnapshot()

    fun setRestAlertsEnabled(v: Boolean) {
        settings.setRestAlertsEnabled(v)
        engine.restAlertsEnabled = v
    }

    fun syncRestAlertsFromSettings() {
        engine.restAlertsEnabled = settings.current.restAlertsEnabled
    }

    // MARK: Substitution

    fun substitute(replacement: ExerciseTemplate, slotID: String) = engine.substitute(replacement, slotID)

    fun clearSubstitution(slotID: String) = engine.clearSubstitution(slotID)

    // MARK: Sets

    fun saveSets(sets: List<DraftSet>, slotID: String, restSeconds: Int?, exerciseName: String?) =
        engine.saveSets(sets, slotID, restSeconds, exerciseName)

    fun prefill(context: Context, effective: ExerciseTemplate): SetPrefill =
        SetPrefillService.make(context, effective, sessions.value, bodyStats.value)

    /** Best-effort quick log of the suggested sets. */
    fun quickLog(context: Context, exercise: ExerciseTemplate) {
        val effective = engine.effective(exercise)
        if (effective.loadIsBodyweight && !effective.isTimed) {
            engine.resolveBodyweight(bodyStats.value)
        }
        val prefill = SetPrefillService.make(context, effective, sessions.value, bodyStats.value)
        val now = System.currentTimeMillis()
        val sets = prefill.sets.map { it.copy(isDone = true, finishedAt = now) }
        engine.saveSets(
            sets, exercise.id,
            if (settings.current.restTimerEnabled) effective.prescribedRest else null,
            effective.name
        )
    }

    // MARK: Sessions

    suspend fun sessionsNow(): List<WorkoutSessionWithSets> = sessionDao.getSessionsWithSets()

    suspend fun session(id: String): WorkoutSessionWithSets? = sessionDao.getSessionWithSets(id)

    fun updateSet(set: com.workoutplus.app.data.local.entity.SetEntry) {
        viewModelScope.launch { sessionDao.updateSet(set) }
    }

    fun updateSets(sets: List<com.workoutplus.app.data.local.entity.SetEntry>) {
        viewModelScope.launch { sessionDao.updateSets(sets) }
    }

    fun deleteSet(set: com.workoutplus.app.data.local.entity.SetEntry) {
        viewModelScope.launch { sessionDao.deleteSet(set) }
    }

    fun updateSession(session: com.workoutplus.app.data.local.entity.WorkoutSession) {
        viewModelScope.launch { sessionDao.updateSession(session) }
    }

    fun deleteSession(session: com.workoutplus.app.data.local.entity.WorkoutSession) {
        viewModelScope.launch { sessionDao.deleteSession(session) }
    }

    fun deleteBodyStat(stat: BodyStat) {
        viewModelScope.launch { bodyStatDao.delete(stat) }
    }

    fun insertBodyStat(stat: BodyStat) {
        viewModelScope.launch { bodyStatDao.insert(stat) }
    }

    fun updateBodyStat(stat: BodyStat) {
        viewModelScope.launch { bodyStatDao.update(stat) }
    }

    // MARK: Plans

    fun importPlan(jsonText: String): Plan = planStore.importPlan(jsonText)

    fun deletePlan(plan: Plan) = planStore.delete(plan)

    fun setActivePlan(id: String) = planStore.setActivePlanID(id)

    // MARK: Images

    fun prefetchImages(urls: List<String>, onProgress: (Int, Int) -> Unit = { _, _ -> }, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            var done = 0
            for (chunk in urls.chunked(6)) {
                chunk.forEach { url ->
                    imageCache.image(url)
                    done++
                    onProgress(done, urls.size)
                }
            }
            onDone()
        }
    }

    // MARK: Suggested workout

    fun suggestedWorkoutID(plan: Plan): String {
        val mine = sessions.value.firstOrNull {
            it.session.planID == plan.id ||
                (it.session.planID.isEmpty() && plan.rotation.contains(it.session.workoutID))
        }
        val last = mine ?: return plan.rotation.firstOrNull() ?: "A"
        val idx = plan.rotation.indexOf(last.session.workoutID)
        if (idx < 0) return plan.rotation.firstOrNull() ?: "A"
        return plan.rotation[(idx + 1) % plan.rotation.size]
    }

    suspend fun currentSessions(): List<WorkoutSessionWithSets> =
        sessionDao.observeSessionsWithSets().first()

    // MARK: Backup restore

    fun prepareRestore(backup: com.workoutplus.app.data.service.BackupFile, onDone: (com.workoutplus.app.data.service.RestoreResult) -> Unit) {
        viewModelScope.launch {
            val result = com.workoutplus.app.data.service.BackupService.restore(
                backup, sessionDao, bodyStatDao, planStore, planStore.json
            )
            onDone(result)
        }
    }
}
