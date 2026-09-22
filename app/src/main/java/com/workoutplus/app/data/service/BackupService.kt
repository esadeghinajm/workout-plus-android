package com.workoutplus.app.data.service

import com.workoutplus.app.data.PlanStore
import com.workoutplus.app.data.local.dao.BodyStatDao
import com.workoutplus.app.data.local.dao.WorkoutSessionDao
import com.workoutplus.app.data.local.entity.BodyStat
import com.workoutplus.app.data.local.entity.SetEntry
import com.workoutplus.app.data.local.entity.WorkoutSession
import com.workoutplus.app.data.local.entity.WorkoutSessionWithSets
import com.workoutplus.app.domain.model.Plan
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
data class SetDTO(
    val exerciseName: String,
    val category: String,
    val setNumber: Int,
    val weightKg: Double,
    val reps: Int,
    val seconds: Int,
    val isTimed: Boolean,
    val substitutedFor: String? = null,
    val orderIndex: Int? = null,
    val isWarmup: Boolean? = null,
    val isAssisted: Boolean? = null,
    val rir: Int? = null,
    val targetLow: Int? = null,
    val targetHigh: Int? = null,
    val note: String? = null,
    val performedAt: Long? = null,
)

@Serializable
data class SessionDTO(
    val id: String,
    val date: Long,
    val endDate: Long? = null,
    val workoutID: String,
    val workoutName: String,
    val healthKitUUID: String? = null,
    val planID: String? = null,
    val notes: String? = null,
    val bodyweightKgAtTime: Double? = null,
    val sets: List<SetDTO> = emptyList(),
)

@Serializable
data class BodyStatDTO(
    val id: String,
    val date: Long,
    val weightKg: Double? = null,
    val waistCm: Double? = null,
    val note: String = "",
)

@Serializable
data class BackupFile(
    val version: Int = 3,
    val exportedAt: Long = System.currentTimeMillis(),
    val plans: List<Plan> = emptyList(),
    val sessions: List<SessionDTO> = emptyList(),
    val bodyStats: List<BodyStatDTO> = emptyList(),
)

data class RestoreResult(val sessions: Int, val stats: Int, val plans: Int)

object BackupService {

    fun makeBackup(plans: List<Plan>, sessions: List<WorkoutSessionWithSets>, stats: List<BodyStat>): BackupFile {
        val s = sessions.map { sw ->
            SessionDTO(
                id = sw.session.id,
                date = sw.session.date,
                endDate = sw.session.endDate,
                workoutID = sw.session.workoutID,
                workoutName = sw.session.workoutName,
                healthKitUUID = sw.session.healthKitUUID,
                planID = sw.session.planID,
                notes = sw.session.notes,
                bodyweightKgAtTime = sw.session.bodyweightKgAtTime,
                sets = sw.sets.sortedWith(compareBy({ it.orderIndex }, { it.exerciseName }, { it.setNumber }))
                    .map {
                        SetDTO(
                            exerciseName = it.exerciseName, category = it.category,
                            setNumber = it.setNumber, weightKg = it.weightKg,
                            reps = it.reps, seconds = it.seconds, isTimed = it.isTimed,
                            substitutedFor = it.substitutedFor, orderIndex = it.orderIndex,
                            isWarmup = it.isWarmup, isAssisted = it.isAssisted, rir = it.rir,
                            targetLow = it.targetLow, targetHigh = it.targetHigh,
                            note = it.note, performedAt = it.performedAt
                        )
                    }
            )
        }
        val b = stats.map {
            BodyStatDTO(id = it.id, date = it.date, weightKg = it.weightKg, waistCm = it.waistCm, note = it.note)
        }
        return BackupFile(plans = plans, sessions = s, bodyStats = b)
    }

    suspend fun restore(
        backup: BackupFile,
        sessionDao: WorkoutSessionDao,
        bodyStatDao: BodyStatDao,
        planStore: PlanStore,
        json: kotlinx.serialization.json.Json,
    ): RestoreResult {
        val existingSessionIDs = sessionDao.getAllSessions().map { it.id }.toHashSet()
        val existingStatIDs = bodyStatDao.getAll().map { it.id }.toHashSet()

        var addedSessions = 0
        for (s in backup.sessions) {
            if (s.id in existingSessionIDs) continue
            val session = WorkoutSession(
                id = s.id, date = s.date, endDate = s.endDate,
                workoutID = s.workoutID, workoutName = s.workoutName,
                planID = s.planID ?: "", notes = s.notes ?: "",
                healthKitUUID = s.healthKitUUID, bodyweightKgAtTime = s.bodyweightKgAtTime
            )
            sessionDao.insertSession(session)
            val entries = s.sets.mapIndexed { index, d ->
                SetEntry(
                    id = UUID.randomUUID().toString(),
                    sessionId = s.id,
                    exerciseName = d.exerciseName, category = d.category,
                    setNumber = d.setNumber, weightKg = d.weightKg,
                    reps = d.reps, seconds = d.seconds, isTimed = d.isTimed,
                    substitutedFor = d.substitutedFor,
                    orderIndex = d.orderIndex ?: index,
                    isWarmup = d.isWarmup ?: false,
                    isAssisted = d.isAssisted ?: false,
                    rir = d.rir,
                    targetLow = d.targetLow ?: 0, targetHigh = d.targetHigh ?: 0,
                    note = d.note ?: "", performedAt = d.performedAt
                )
            }
            if (entries.isNotEmpty()) sessionDao.insertSets(entries)
            addedSessions++
        }

        var addedStats = 0
        for (b in backup.bodyStats) {
            if (b.id in existingStatIDs) continue
            bodyStatDao.insert(
                BodyStat(id = b.id, date = b.date, weightKg = b.weightKg, waistCm = b.waistCm, note = b.note)
            )
            addedStats++
        }

        var addedPlans = 0
        for (p in backup.plans) {
            if (planStore.plans.value.any { it.id == p.id }) continue
            try {
                planStore.importPlan(p, makeActive = false)
                addedPlans++
            } catch (e: Exception) {
                // skip invalid plan
            }
        }

        return RestoreResult(addedSessions, addedStats, addedPlans)
    }
}
