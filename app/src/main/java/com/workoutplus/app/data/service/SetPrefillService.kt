package com.workoutplus.app.data.service

import android.content.Context
import com.workoutplus.app.data.engine.DraftSet
import com.workoutplus.app.data.local.entity.BodyStat
import com.workoutplus.app.data.local.entity.SetEntry
import com.workoutplus.app.data.local.entity.WorkoutSessionWithSets
import com.workoutplus.app.domain.model.ExerciseMath
import com.workoutplus.app.domain.model.ExerciseTemplate
import kotlin.math.roundToInt

data class SetPrefill(
    val sets: List<DraftSet>,
    val lastSummary: String?,
    val suggestion: Suggestion?,
    val bests: PRService.Bests,
    val hasHistory: Boolean,
    val lastEffortLabel: String?,
    val lastWorkingWeight: Double?,
)

object SetPrefillService {

    const val weightStep = 0.5
    const val maxWeight = 300.0
    const val maxReps = 60
    const val secondsStep = 5
    const val maxSeconds = 300

    fun snapWeight(w: Double): Double = minOf(maxOf((w / weightStep).roundToInt() * weightStep, 0.0), maxWeight)

    fun snapReps(r: Int): Int = minOf(maxOf(r, 0), maxReps)

    fun snapSeconds(s: Int): Int {
        val onGrid = (s.toDouble() / secondsStep).roundToInt() * secondsStep
        return minOf(maxOf(onGrid, 0), maxSeconds)
    }

    fun make(
        context: Context,
        effective: ExerciseTemplate,
        sessions: List<WorkoutSessionWithSets>,
        bodyStats: List<BodyStat> = emptyList(),
    ): SetPrefill {
        val name = effective.name
        val names = ExerciseMath.namesForHistory(name)

        val matching = sessions
            .sortedByDescending { it.session.date }
            .map { it to it.sets.filter { s -> names.contains(s.exerciseName) }.sortedBy { it.setNumber } }
            .filter { it.second.isNotEmpty() }

        val usesBodyweight = effective.loadIsBodyweight && !effective.isTimed
        val bests = PRService.bests(name, usesBodyweight, sessions, bodyStats)

        val lastSession = matching.firstOrNull()?.first
        val last: List<SetEntry> = matching.firstOrNull()?.second ?: emptyList()
        val bodyweightForLast = lastSession?.resolvedBodyweightKg(bodyStats)

        val suggestion = ProgressionService.suggest(context, effective, last, bodyweightForLast, bodyStats)

        val setsOut = mutableListOf<DraftSet>()
        var lastSummary: String? = null

        if (last.isEmpty()) {
            repeat(maxOf(effective.sets, 1)) { setsOut.add(DraftSet()) }
        } else {
            last.forEach {
                setsOut.add(
                    DraftSet(
                        weightKg = snapWeight(it.weightKg),
                        reps = snapReps(it.reps),
                        seconds = snapSeconds(it.seconds),
                        isWarmup = it.isWarmup,
                        isAssisted = it.resolvedIsAssisted,
                    )
                )
            }
            lastSummary = last.filter { !it.isWarmup }.joinToString(",  ") { it.summary }

            if (!effective.isTimed && suggestion.isReady &&
                suggestion.baseWeight != null && suggestion.probeWeight != null
            ) {
                val base = suggestion.baseWeight
                val probe = suggestion.probeWeight
                val working = setsOut.indices.filter { !setsOut[it].isWarmup }
                working.forEach { setsOut[it].weightKg = snapWeight(base) }
                working.lastOrNull()?.let { setsOut[it].weightKg = snapWeight(probe) }
            } else if (!effective.isTimed && suggestion.suggestedWeight != null) {
                val snapped = snapWeight(suggestion.suggestedWeight)
                setsOut.indices.filter { !setsOut[it].isWarmup }.forEach {
                    setsOut[it].weightKg = snapped
                    setsOut[it].isAssisted = suggestion.suggestedIsAssisted
                }
            }
        }

        val lastWorking = last.filter { !it.isWarmup }
        val lastEffort = ProgressionService.Effort.from(lastWorking)
        val lastRegimeAssisted = lastWorking.firstOrNull()?.resolvedIsAssisted ?: false

        return SetPrefill(
            sets = setsOut,
            lastSummary = lastSummary,
            suggestion = suggestion,
            bests = bests,
            hasHistory = last.isNotEmpty(),
            lastEffortLabel = lastEffort.label,
            lastWorkingWeight = if (lastWorking.isEmpty()) null
            else if (lastRegimeAssisted) lastWorking.minOf { it.weightKg }
            else lastWorking.maxOf { it.weightKg },
        )
    }
}
