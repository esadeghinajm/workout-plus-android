package com.workoutplus.app.data.service

import com.workoutplus.app.data.engine.DraftSet
import com.workoutplus.app.data.local.entity.BodyStat
import com.workoutplus.app.data.local.entity.WorkoutSessionWithSets
import com.workoutplus.app.domain.model.ExerciseMath
import kotlin.math.abs

/** Bodyweight resolved for a session: stamped at finish, else nearest BodyStat. */
fun WorkoutSessionWithSets.resolvedBodyweightKg(bodyStats: List<BodyStat>): Double? {
    session.bodyweightKgAtTime?.let { return it }
    return bodyStats.filter { it.weightKg != null }
        .minByOrNull { abs(it.date - session.date) }
        ?.weightKg
}

data class PRResult(val kind: Kind, val value: Double, val previous: Double) {
    enum class Kind { WEIGHT, EFFECTIVE_LOAD, REPS, VOLUME, DURATION }
}

object PRService {

    data class Bests(
        val weight: Double = 0.0,
        val reps: Int = 0,
        val volume: Double = 0.0,
        val seconds: Int = 0,
    )

    fun bests(
        exerciseName: String,
        usesBodyweight: Boolean = false,
        sessions: List<WorkoutSessionWithSets>,
        bodyStats: List<BodyStat> = emptyList(),
    ): Bests {
        var w = 0.0
        var v = 0.0
        var r = 0
        var s = 0
        val canonical = ExerciseMath.canonicalName(exerciseName)
        for (session in sessions) {
            for (e in session.workingSets) {
                if (ExerciseMath.canonicalName(e.exerciseName) != canonical) continue
                r = maxOf(r, e.reps)
                s = maxOf(s, e.seconds)
                if (usesBodyweight) {
                    val bw = session.resolvedBodyweightKg(bodyStats) ?: continue
                    val load = ExerciseMath.effectiveLoad(e.weightKg, e.resolvedIsAssisted, bw)
                    w = maxOf(w, load)
                } else {
                    w = maxOf(w, e.weightKg)
                    v = maxOf(v, e.weightKg * e.reps)
                }
            }
        }
        return Bests(w, r, v, s)
    }

    fun check(
        old: Bests,
        isTimed: Boolean,
        usesBodyweight: Boolean = false,
        bodyweightKg: Double? = null,
        draft: List<DraftSet>,
    ): List<PRResult> {
        val out = mutableListOf<PRResult>()

        if (isTimed) {
            val best = draft.maxOfOrNull { it.seconds } ?: 0
            if (best > old.seconds && old.seconds > 0) {
                out.add(PRResult(PRResult.Kind.DURATION, best.toDouble(), old.seconds.toDouble()))
            }
            return out
        }

        if (usesBodyweight) {
            if (bodyweightKg == null) return out
            val newLoad = draft.maxOfOrNull { ExerciseMath.effectiveLoad(it.weightKg, it.isAssisted, bodyweightKg) } ?: 0.0
            if (newLoad > old.weight && old.weight > 0) {
                out.add(PRResult(PRResult.Kind.EFFECTIVE_LOAD, newLoad, old.weight))
            }
            val newReps = draft.maxOfOrNull { it.reps } ?: 0
            if (newReps > old.reps && old.reps > 0 && newLoad >= old.weight) {
                out.add(PRResult(PRResult.Kind.REPS, newReps.toDouble(), old.reps.toDouble()))
            }
            return out
        }

        val newWeight = draft.maxOfOrNull { it.weightKg } ?: 0.0
        if (newWeight > old.weight && old.weight > 0) {
            out.add(PRResult(PRResult.Kind.WEIGHT, newWeight, old.weight))
        }
        val newVolume = draft.maxOfOrNull { it.weightKg * it.reps } ?: 0.0
        if (newVolume > old.volume && old.volume > 0) {
            out.add(PRResult(PRResult.Kind.VOLUME, newVolume, old.volume))
        }
        val newReps = draft.maxOfOrNull { it.reps } ?: 0
        if (newReps > old.reps && old.reps > 0 && newWeight >= old.weight) {
            out.add(PRResult(PRResult.Kind.REPS, newReps.toDouble(), old.reps.toDouble()))
        }
        return out
    }
}
