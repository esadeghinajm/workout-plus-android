package com.workoutplus.app.data.service

import android.content.Context
import com.workoutplus.app.R
import com.workoutplus.app.data.local.entity.BodyStat
import com.workoutplus.app.data.local.entity.SetEntry
import com.workoutplus.app.domain.model.ExerciseMath
import com.workoutplus.app.domain.model.ExerciseTemplate
import com.workoutplus.app.util.Fmt
import kotlin.math.max
import kotlin.math.min

data class Suggestion(
    val headline: String,
    val detail: String,
    val suggestedWeight: Double?,
    val isReady: Boolean,
    val lowerIsBetter: Boolean = false,
    val baseWeight: Double? = null,
    val probeWeight: Double? = null,
    val suggestedIsAssisted: Boolean = false,
)

object ProgressionService {

    enum class Effort(val label: String?) {
        UNKNOWN(null), EASY("easy"), HARD("hard"), TO_FAILURE("like a max");

        companion object {
            fun from(sets: List<SetEntry>): Effort {
                val recorded = sets.mapNotNull { it.rir }
                val lowest = recorded.minOrNull() ?: return UNKNOWN
                return when {
                    lowest <= 0 -> TO_FAILURE
                    lowest == 1 -> HARD
                    else -> EASY
                }
            }
        }
    }

    fun increment(weight: Double): Double = when {
        weight < 12 -> 1.0
        weight < 30 -> 2.5
        else -> 5.0
    }

    private fun fmt(d: Double) = Fmt.one(d)

    fun suggest(
        context: Context,
        template: ExerciseTemplate,
        lastSets: List<SetEntry>,
        bodyweightKg: Double?,
        bodyStats: List<BodyStat> = emptyList(),
    ): Suggestion {
        val working = lastSets.filter { !it.isWarmup }
        val sets = if (working.isEmpty()) lastSets else working

        if (sets.isEmpty()) {
            return Suggestion(
                context.getString(R.string.first_time_headline),
                context.getString(R.string.first_time_detail),
                null, false
            )
        }

        if (template.loadIsBodyweight && !template.isTimed && bodyweightKg != null) {
            return suggestBodyweightRelative(context, template, sets, bodyweightKg)
        }

        if (template.isTimed) {
            val best = sets.minOfOrNull { it.seconds } ?: 0
            return if (best >= template.repRangeHigh) {
                Suggestion(
                    context.getString(R.string.progress_hold),
                    context.getString(R.string.progress_hold_detail, best),
                    null, true
                )
            } else {
                Suggestion(
                    context.getString(R.string.hold_steady),
                    context.getString(R.string.hold_steady_detail, template.repRangeHigh),
                    null, false
                )
            }
        }

        val assisted = template.loadIsAssistance
        val workingWeight = if (assisted) (sets.minOfOrNull { it.weightKg } ?: 0.0)
        else (sets.maxOfOrNull { it.weightKg } ?: 0.0)
        val setsAtWorking = sets.filter { it.weightKg == workingWeight }
        val minReps = setsAtWorking.minOfOrNull { it.reps } ?: 0
        val allAtCeiling = minReps >= template.repRangeHigh
        val effort = Effort.from(setsAtWorking)

        if (!assisted) {
            val probe = probeFrom(sets, workingWeight)
            if (probe != null) return followUpToProbe(context, template, probe)
        }

        if (allAtCeiling) {
            if (effort == Effort.TO_FAILURE) {
                val label = if (assisted) "${fmt(workingWeight)} kg assist" else "${fmt(workingWeight)} kg"
                return Suggestion(
                    context.getString(R.string.repeat_load, label),
                    context.getString(R.string.repeat_load_detail, template.repRangeHigh),
                    workingWeight, false, lowerIsBetter = assisted
                )
            }
            if (assisted) return dropAssistance(context, template, workingWeight, effort)
            if (workingWeight == 0.0) return progressBodyweight(context, template)
            return addWeight(context, template, workingWeight, effort)
        }

        val stay = if (assisted) context.getString(R.string.stay_at, "${fmt(workingWeight)} kg assist")
        else context.getString(R.string.stay_at, "${fmt(workingWeight)} kg")

        if (minReps < template.repRangeLow) {
            val advice = if (assisted) context.getString(R.string.keep_assist_until_reps)
            else context.getString(R.string.chase_reps)
            return Suggestion(
                stay,
                context.getString(R.string.lowest_set_below, minReps, template.repRangeLow, advice),
                workingWeight, false, lowerIsBetter = assisted
            )
        }

        var advice = if (assisted) context.getString(R.string.get_high_then_drop, template.repRangeHigh)
        else context.getString(R.string.get_high_then_add, template.repRangeHigh)
        if (effort == Effort.UNKNOWN) advice += " " + context.getString(R.string.tag_effort_sharper)
        return Suggestion(stay, advice, workingWeight, false, lowerIsBetter = assisted)
    }

    data class Probe(val weight: Double, val reps: Int, val base: Double)

    private fun probeFrom(sets: List<SetEntry>, workingWeight: Double): Probe? {
        if (workingWeight <= 0) return null
        val atTop = sets.filter { it.weightKg == workingWeight }
        val below = sets.filter { it.weightKg < workingWeight }
        if (atTop.size != 1 || below.isEmpty()) return null
        val base = below.maxOfOrNull { it.weightKg } ?: return null
        if (base <= 0) return null
        return Probe(workingWeight, atTop[0].reps, base)
    }

    private fun followUpToProbe(context: Context, template: ExerciseTemplate, probe: Probe): Suggestion {
        val low = template.repRangeLow
        val high = template.repRangeHigh
        if (probe.reps >= high) {
            return Suggestion(
                context.getString(R.string.take_across_sets, fmt(probe.weight)),
                context.getString(R.string.top_set_full_range, fmt(probe.weight), probe.reps),
                probe.weight, true
            )
        }
        if (probe.reps >= low) {
            return Suggestion(
                context.getString(R.string.take_across_sets, fmt(probe.weight)),
                context.getString(R.string.top_set_in_range, fmt(probe.weight), probe.reps, low, high),
                probe.weight, true
            )
        }
        if (probe.reps >= max(1, low - 2)) {
            return Suggestion(
                context.getString(R.string.start_at, fmt(probe.weight)),
                context.getString(R.string.probe_just_under, probe.reps, low, fmt(probe.weight)),
                probe.weight, true
            )
        }
        val smaller = probe.base + max(increment(probe.base) / 2, 0.5)
        return Suggestion(
            context.getString(R.string.back_to, fmt(probe.base)),
            context.getString(R.string.probe_too_big, fmt(probe.weight), probe.reps, fmt(probe.base), fmt(smaller)),
            probe.base, false, baseWeight = probe.base, probeWeight = smaller
        )
    }

    private fun addWeight(context: Context, template: ExerciseTemplate, current: Double, effort: Effort): Suggestion {
        val step = if (effort == Effort.EASY) increment(current) * 2 else increment(current)
        val next = current + step
        val pct = if (current > 0) (next - current) / current * 100 else 0.0

        var detail = context.getString(R.string.all_sets_hit_kg, template.repRangeHigh, fmt(current))
        if (effort == Effort.EASY) detail += " " + context.getString(R.string.tagged_easy_double)
        if (pct > 20) detail += " " + context.getString(R.string.pct_jump, pct.toInt())
        if (effort == Effort.UNKNOWN) detail += " " + context.getString(R.string.tag_effort_sharper)
        return Suggestion(
            context.getString(R.string.try_kg, fmt(next)),
            detail, next, true, baseWeight = current, probeWeight = next
        )
    }

    private fun progressBodyweight(context: Context, template: ExerciseTemplate): Suggestion =
        Suggestion(
            context.getString(R.string.make_it_harder),
            context.getString(R.string.make_it_harder_detail, template.repRangeHigh),
            0.0, true
        )

    private fun dropAssistance(context: Context, template: ExerciseTemplate, current: Double, effort: Effort): Suggestion {
        if (current <= 0) {
            return Suggestion(
                context.getString(R.string.add_weight_headline),
                context.getString(R.string.add_weight_bodyweight_detail, template.repRangeHigh),
                0.0, true
            )
        }
        val step = if (effort == Effort.EASY) increment(current) * 2 else increment(current)
        val next = max(0.0, current - step)
        val base = context.getString(R.string.all_sets_assist, template.repRangeHigh, fmt(current))

        if (next == 0.0) {
            return Suggestion(
                context.getString(R.string.try_unassisted),
                "$base ${context.getString(R.string.last_of_assist)}",
                0.0, true, lowerIsBetter = true
            )
        }
        var detail = base
        val cut = (current - next) / current * 100
        if (cut > 20) detail += " " + context.getString(R.string.less_help_pct, cut.toInt())
        if (effort == Effort.UNKNOWN) detail += " " + context.getString(R.string.tag_effort_sharper)
        return Suggestion(
            context.getString(R.string.try_kg_assist, fmt(next)),
            detail, next, true, lowerIsBetter = true
        )
    }

    private fun suggestBodyweightRelative(
        context: Context,
        template: ExerciseTemplate,
        sets: List<SetEntry>,
        bodyweightKg: Double,
    ): Suggestion {
        val entries = sets.map {
            ExerciseMath.effectiveLoad(it.weightKg, it.resolvedIsAssisted, bodyweightKg) to it.reps
        }
        val workingLoad = entries.maxOfOrNull { it.first } ?: bodyweightKg
        val atWorking = entries.filter { it.first == workingLoad }
        val minReps = atWorking.minOfOrNull { it.second } ?: 0
        val allAtCeiling = minReps >= template.repRangeHigh
        val effort = Effort.from(
            sets.filter {
                ExerciseMath.effectiveLoad(it.weightKg, it.resolvedIsAssisted, bodyweightKg) == workingLoad
            }
        )

        val curRaw = rawTerms(workingLoad, bodyweightKg)
        val curIsAssisted = curRaw.second
        val label = loadLabel(workingLoad, bodyweightKg)

        if (allAtCeiling) {
            if (effort == Effort.TO_FAILURE) {
                return Suggestion(
                    context.getString(R.string.repeat_load, label),
                    context.getString(R.string.repeat_load_detail, template.repRangeHigh),
                    curRaw.first, false, lowerIsBetter = curIsAssisted, suggestedIsAssisted = curIsAssisted
                )
            }
            return progressEffectiveLoad(context, template, workingLoad, bodyweightKg, effort)
        }

        if (minReps < template.repRangeLow) {
            return Suggestion(
                context.getString(R.string.stay_at, label),
                context.getString(R.string.lowest_set_below, minReps, template.repRangeLow,
                    context.getString(R.string.keep_assist_until_reps)),
                curRaw.first, false, lowerIsBetter = curIsAssisted, suggestedIsAssisted = curIsAssisted
            )
        }

        var advice = if (curIsAssisted) context.getString(R.string.get_high_then_drop, template.repRangeHigh)
        else context.getString(R.string.get_high_then_add, template.repRangeHigh)
        if (effort == Effort.UNKNOWN) advice += " " + context.getString(R.string.tag_effort_sharper)
        return Suggestion(
            context.getString(R.string.stay_at, label), advice,
            curRaw.first, false, lowerIsBetter = curIsAssisted, suggestedIsAssisted = curIsAssisted
        )
    }

    private fun progressEffectiveLoad(
        context: Context,
        template: ExerciseTemplate,
        workingLoad: Double,
        bodyweightKg: Double,
        effort: Effort,
    ): Suggestion {
        val curRaw = rawTerms(workingLoad, bodyweightKg)
        val curIsAssisted = curRaw.second
        val step = if (effort == Effort.EASY) increment(max(curRaw.first, 1.0)) * 2
        else increment(max(curRaw.first, 1.0))

        var detail = when {
            curIsAssisted -> context.getString(R.string.all_sets_assist, template.repRangeHigh, fmt(curRaw.first))
            curRaw.first == 0.0 -> context.getString(R.string.all_sets_bodyweight, template.repRangeHigh)
            else -> context.getString(R.string.all_sets_added, template.repRangeHigh, fmt(curRaw.first))
        }
        if (effort == Effort.EASY) detail += " " + context.getString(R.string.tagged_easy_double)
        if (effort == Effort.UNKNOWN) detail += " " + context.getString(R.string.tag_effort_sharper)

        if (curIsAssisted && workingLoad + step >= bodyweightKg) {
            return Suggestion(
                context.getString(R.string.try_unassisted),
                "$detail ${context.getString(R.string.last_of_assist)}",
                0.0, true, suggestedIsAssisted = false
            )
        }

        val next = workingLoad + step
        val nextRaw = rawTerms(next, bodyweightKg)
        val headline = if (nextRaw.second) context.getString(R.string.try_kg_assist, fmt(nextRaw.first))
        else if (nextRaw.first == 0.0) context.getString(R.string.try_unassisted)
        else context.getString(R.string.try_kg_added, fmt(nextRaw.first))

        return Suggestion(
            headline, detail, nextRaw.first, true,
            lowerIsBetter = nextRaw.second, suggestedIsAssisted = nextRaw.second
        )
    }

    private fun loadLabel(load: Double, bodyweightKg: Double): String {
        val (raw, isAssisted) = rawTerms(load, bodyweightKg)
        return when {
            isAssisted -> "$raw kg assist"
            raw == 0.0 -> "bodyweight"
            else -> "$raw kg added"
        }
    }

    private fun rawTerms(load: Double, bodyweightKg: Double): Pair<Double, Boolean> =
        if (load < bodyweightKg) (bodyweightKg - load) to true else (load - bodyweightKg) to false
}
