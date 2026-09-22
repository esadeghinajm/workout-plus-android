package com.workoutplus.app.data.service

import android.content.Context
import com.workoutplus.app.R
import com.workoutplus.app.data.local.entity.BodyStat
import com.workoutplus.app.data.local.entity.WorkoutSessionWithSets
import com.workoutplus.app.domain.model.ExerciseMath
import com.workoutplus.app.util.Fmt

data class Stall(
    val exercise: String,
    val sessionCount: Int,
    val weight: Double,
    val isTimed: Boolean,
    val isAssisted: Boolean,
) {
    fun suggestedAction(context: Context): String = when {
        isTimed -> context.getString(R.string.stall_action_timed)
        isAssisted -> context.getString(R.string.stall_action_assisted)
        weight == 0.0 -> context.getString(R.string.stall_action_bodyweight)
        sessionCount >= 5 -> context.getString(R.string.stall_action_swap)
        else -> {
            val deload = Math.round(weight * 0.9 / 2.5) * 2.5
            context.getString(R.string.stall_action_deload, Fmt.one(deload))
        }
    }
}

object StallService {

    fun stalls(
        sessions: List<WorkoutSessionWithSets>,
        bodyStats: List<BodyStat> = emptyList(),
        minRepeats: Int = 3,
    ): List<Stall> {
        data class Point(val date: Long, val value: Double, val isTimed: Boolean, val isAssisted: Boolean)

        val byExercise = HashMap<String, MutableList<Point>>()

        for (session in sessions.sortedBy { it.session.date }) {
            val grouped = session.workingSets.groupBy { ExerciseMath.canonicalName(it.exerciseName) }
            for ((name, entries) in grouped) {
                val timed = entries.firstOrNull()?.isTimed ?: false
                val usesBodyweight = !timed && ExerciseMath.nameImpliesBodyweight(name)
                var top: Double
                var isAssistedTop = false

                if (timed) {
                    top = (entries.maxOfOrNull { it.seconds } ?: 0).toDouble()
                } else if (usesBodyweight && session.resolvedBodyweightKg(bodyStats) != null) {
                    val bw = session.resolvedBodyweightKg(bodyStats)!!
                    val best = entries.maxByOrNull {
                        ExerciseMath.effectiveLoad(it.weightKg, it.resolvedIsAssisted, bw)
                    }
                    top = best?.weightKg ?: 0.0
                    isAssistedTop = best?.resolvedIsAssisted ?: false
                } else {
                    val assisted = entries.firstOrNull()?.resolvedIsAssisted ?: false
                    top = if (assisted) (entries.minOfOrNull { it.weightKg } ?: 0.0)
                    else (entries.maxOfOrNull { it.weightKg } ?: 0.0)
                    isAssistedTop = assisted
                }
                byExercise.getOrPut(name) { mutableListOf() }
                    .add(Point(session.session.date, top, timed, isAssistedTop))
            }
        }

        val result = mutableListOf<Stall>()
        for ((name, points) in byExercise) {
            if (points.size < minRepeats) continue
            val latest = points.last()
            if (latest.value <= 0) continue
            var streak = 0
            for (point in points.asReversed()) {
                if (point.value == latest.value && point.isAssisted == latest.isAssisted) streak++ else break
            }
            if (streak < minRepeats) continue
            result.add(Stall(name, streak, latest.value, latest.isTimed, latest.isAssisted))
        }
        return result.sortedBy { it.exercise }
    }
}
