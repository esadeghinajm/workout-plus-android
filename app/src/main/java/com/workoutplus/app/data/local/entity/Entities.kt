package com.workoutplus.app.data.local.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

/** One logged training session. */
@Entity(
    tableName = "workout_sessions",
    indices = [Index("date")]
)
data class WorkoutSession(
    @PrimaryKey val id: String,
    val date: Long,
    var endDate: Long? = null,
    val workoutID: String,
    val workoutName: String,
    val planID: String = "",
    var notes: String = "",
    var healthKitUUID: String? = null,
    var bodyweightKgAtTime: Double? = null,
)

/** One logged set within a session. */
@Entity(
    tableName = "set_entries",
    foreignKeys = [
        ForeignKey(
            entity = WorkoutSession::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("sessionId"), Index("exerciseName")]
)
data class SetEntry(
    @PrimaryKey val id: String,
    val sessionId: String,
    val exerciseName: String,
    var category: String,
    val setNumber: Int,
    var weightKg: Double,
    var reps: Int,
    var seconds: Int,
    val isTimed: Boolean,
    var substitutedFor: String? = null,
    val orderIndex: Int = 0,
    var isWarmup: Boolean = false,
    var isAssisted: Boolean = false,
    var rir: Int? = null,
    val targetLow: Int = 0,
    val targetHigh: Int = 0,
    var note: String = "",
    val performedAt: Long? = null,
) {
    /** "40 × 12" or "45 sec" for display. */
    val summary: String
        get() = if (isTimed) "$seconds sec" else "${fmt(weightKg)} × $reps"

    /** "easy" / "hard" / "to failure", or null when not recorded. */
    val effortText: String?
        get() = when (val r = rir) {
            null -> null
            in Int.MIN_VALUE..0 -> "to failure"
            1 -> "hard"
            else -> "easy"
        }

    /**
     * Corrects for history logged before the per-set flag existed: an assist
     * exercise's old rows defaulted to false.
     */
    val resolvedIsAssisted: Boolean
        get() = isAssisted || com.workoutplus.app.domain.model.ExerciseMath.nameImpliesAssistance(exerciseName)
}

/** A body measurement entry. */
@Entity(tableName = "body_stats", indices = [Index("date")])
data class BodyStat(
    @PrimaryKey val id: String,
    val date: Long,
    var weightKg: Double? = null,
    var waistCm: Double? = null,
    var photoFilename: String? = null,
    var note: String = "",
    var syncedToHealth: Boolean = false,
)

/** A session together with its sets. */
data class WorkoutSessionWithSets(
    @Embedded val session: WorkoutSession,
    @Relation(parentColumn = "id", entityColumn = "sessionId")
    val sets: List<SetEntry>,
) {
    val workingSets: List<SetEntry> get() = sets.filter { !it.isWarmup }
}

private fun fmt(d: Double): String {
    val r = Math.round(d * 10.0) / 10.0
    return if (r == r.toLong().toDouble()) r.toLong().toString() else r.toString()
}
