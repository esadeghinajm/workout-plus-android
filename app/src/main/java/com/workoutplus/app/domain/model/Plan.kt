package com.workoutplus.app.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * One exercise as defined by the plan (the "how to do it" info).
 * Template data — it never changes when you work out.
 */
@Serializable
data class ExerciseTemplate(
    @SerialName("id") val explicitID: String? = null,
    val name: String,
    val category: String,
    val sets: Int,
    val repRangeLow: Int,
    val repRangeHigh: Int,
    val isTimed: Boolean,
    val imageURLs: List<String> = emptyList(),
    val feel: String = "",
    val steps: List<String> = emptyList(),
    val tip: String = "",
    val supersetGroup: String? = null,
    val isAssisted: Boolean? = null,
    val isBodyweight: Boolean? = null,
    val restSeconds: Int? = null,
    /** Bilingual content for exercises added from the library. */
    val nameEn: String? = null,
    val nameFa: String? = null,
    val noteEn: String? = null,
    val noteFa: String? = null,
) {
    val id: String get() = explicitID ?: name

    /** True when a BIGGER number means an EASIER set — assist machines. */
    val loadIsAssistance: Boolean
        get() = isAssisted ?: ExerciseMath.nameImpliesAssistance(name)

    /** True when there is no external load to add. */
    val loadIsBodyweight: Boolean
        get() = isBodyweight ?: ExerciseMath.nameImpliesBodyweight(name)

    /** Seconds to rest after a set of this exercise. */
    val prescribedRest: Int
        get() {
            restSeconds?.let { if (it > 0) return it }
            if (isTimed) return 60
            if (repRangeHigh <= 8) return 180
            if (repRangeHigh <= 12) return 120
            if (repRangeHigh <= 15) return 90
            return 60
        }

    /** "3 × 12–15" or "3 × 30–45 sec". */
    val prescription: String
        get() {
            val unit = if (isTimed) " sec" else ""
            val range = if (repRangeLow == repRangeHigh) "$repRangeLow$unit"
            else "$repRangeLow–$repRangeHigh$unit"
            return "$sets × $range"
        }

    /** "2 min" / "90 sec". */
    val restText: String
        get() {
            val s = prescribedRest
            return if (s % 60 == 0 && s >= 60) "${s / 60} min" else "$s sec"
        }
}

/** One of the workouts (A / B / C). */
@Serializable
data class Workout(
    val id: String,
    val name: String,
    val focus: String,
    val exercises: List<ExerciseTemplate>,
) {
    /** Makes slot ids unique within a workout, matching the iOS behaviour. */
    fun disambiguated(): Workout {
        val seen = HashSet<String>()
        val out = exercises.mapIndexed { index, exercise ->
            var e = exercise
            if (!seen.add(e.id)) {
                e = e.copy(explicitID = "${e.name}#$index")
                var salt = 1
                while (!seen.add(e.id)) {
                    e = e.copy(explicitID = "${e.name}#$index-$salt")
                    salt++
                }
            }
            e
        }
        return copy(exercises = out)
    }
}

/** The whole training plan. */
@Serializable
data class Plan(
    val id: String,
    val name: String,
    val summary: String = "",
    val daysPerWeek: Int = 3,
    val rotation: List<String> = emptyList(),
    val workouts: List<Workout> = emptyList(),
) {
    fun workout(id: String): Workout? = workouts.firstOrNull { it.id == id }

    fun disambiguated(): Plan = copy(workouts = workouts.map { it.disambiguated() })

    companion object {
        fun slug(planID: String, workoutID: String) = "$planID/$workoutID"
    }
}
