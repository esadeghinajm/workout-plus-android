package com.workoutplus.app.data.engine

import com.workoutplus.app.domain.model.ExerciseTemplate
import com.workoutplus.app.domain.model.Workout
import kotlinx.serialization.Serializable
import java.util.UUID

/** One in-memory set being edited. */
@Serializable
data class DraftSet(
    val id: String = UUID.randomUUID().toString(),
    var weightKg: Double = 0.0,
    var reps: Int = 0,
    var seconds: Int = 0,
    var isWarmup: Boolean = false,
    var isAssisted: Boolean = false,
    var rir: Int? = null,
    var isDone: Boolean = false,
    var finishedAt: Long? = null,
) {
    /** A row you never actually performed. */
    val isEmptyPlaceholder: Boolean get() = !isDone && reps == 0 && seconds == 0
}

/** Everything needed to rebuild an interrupted workout after a crash. */
@Serializable
data class WorkoutSnapshot(
    val workout: Workout,
    val startDate: Long,
    val drafts: Map<String, List<DraftSet>> = emptyMap(),
    val logged: List<String> = emptyList(),
    val substitutions: Map<String, ExerciseTemplate> = emptyMap(),
    val lastActivity: Long,
    val planID: String? = null,
)
