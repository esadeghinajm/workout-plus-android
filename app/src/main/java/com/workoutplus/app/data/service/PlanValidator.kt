package com.workoutplus.app.data.service

import com.workoutplus.app.domain.model.ExerciseTemplate
import com.workoutplus.app.domain.model.Plan
import com.workoutplus.app.domain.model.Workout
import java.net.URI

class PlanValidationException(val problems: List<String>) : Exception(
    if (problems.size == 1) problems[0]
    else problems.joinToString("\n") { "• $it" }
)

object PlanValidator {

    val allowedImageExtensions = setOf("jpg", "jpeg", "png", "webp", "heic", "gif")
    const val maxImagesPerExercise = 8
    const val maxExercisesPerWorkout = 40
    const val maxWorkoutsPerPlan = 14

    fun validated(input: Plan): Plan {
        val problems = mutableListOf<String>()
        var clean = input

        if (clean.id.trim().isEmpty()) problems.add("The plan needs a non-empty \"id\".")
        if (clean.name.trim().isEmpty()) problems.add("The plan needs a non-empty \"name\".")
        if (clean.workouts.isEmpty()) problems.add("The plan has no workouts.")
        if (clean.workouts.size > maxWorkoutsPerPlan) {
            problems.add("${clean.workouts.size} workouts is more than this app supports ($maxWorkoutsPerPlan).")
        }

        val workoutIDs = clean.workouts.map { it.id }.toSet()
        if (workoutIDs.size != clean.workouts.size) {
            problems.add("Two workouts share the same \"id\". Workout ids must be unique within a plan.")
        }

        val rotation = clean.rotation.toMutableList()
        if (rotation.isEmpty()) {
            clean = clean.copy(rotation = clean.workouts.map { it.id })
        } else {
            val unknown = rotation.filter { it !in workoutIDs }
            if (unknown.isNotEmpty()) {
                problems.add("The rotation names workout(s) that don't exist: ${unknown.joinToString(", ")}.")
            }
        }

        var daysPerWeek = clean.daysPerWeek
        if (daysPerWeek <= 0 || daysPerWeek > 7) {
            daysPerWeek = minOf(maxOf(clean.rotation.size, 1), 7)
        }

        val cleanWorkouts = mutableListOf<Workout>()
        clean.workouts.forEachIndexed { wIndex, workout ->
            val where = if (workout.name.isEmpty()) "Workout ${wIndex + 1}" else workout.name
            if (workout.id.trim().isEmpty()) problems.add("$where has no \"id\".")
            if (workout.exercises.isEmpty()) problems.add("$where has no exercises.")
            if (workout.exercises.size > maxExercisesPerWorkout) {
                problems.add("$where has ${workout.exercises.size} exercises, more than this app supports ($maxExercisesPerWorkout).")
            }

            val cleanExercises = mutableListOf<ExerciseTemplate>()
            for (exercise in workout.exercises) {
                var e = exercise
                val name = e.name.trim()
                if (name.isEmpty()) problems.add("$where has an exercise with no name.")
                if (e.sets <= 0) problems.add("$where → $name: \"sets\" is ${e.sets}; it must be at least 1.")
                if (e.repRangeLow <= 0 || e.repRangeHigh <= 0) {
                    problems.add("$where → $name: rep range must be positive (got ${e.repRangeLow}–${e.repRangeHigh}).")
                }
                if (e.repRangeLow > e.repRangeHigh) {
                    problems.add("$where → $name: \"repRangeLow\" (${e.repRangeLow}) is above \"repRangeHigh\" (${e.repRangeHigh}).")
                }
                if (e.category.trim().isEmpty()) e = e.copy(category = "Other")
                e.restSeconds?.let { rest -> if (rest < 0 || rest > 1800) e = e.copy(restSeconds = null) }

                val (kept, rejected) = filterImageURLs(e.imageURLs)
                if (rejected.isNotEmpty()) {
                    problems.add("$where → $name: ${rejected.size} image URL(s) rejected. Only https links ending in an image file are allowed, up to $maxImagesPerExercise. First rejected: ${rejected[0]}")
                }
                e = e.copy(imageURLs = kept)
                cleanExercises.add(e)
            }
            cleanWorkouts.add(Workout(workout.id, workout.name, workout.focus, cleanExercises))
        }

        if (problems.isNotEmpty()) throw PlanValidationException(problems)
        return clean.copy(workouts = cleanWorkouts, daysPerWeek = daysPerWeek, rotation = rotation)
    }

    fun filterImageURLs(raw: List<String>): Pair<List<String>, List<String>> {
        val kept = mutableListOf<String>()
        val rejected = mutableListOf<String>()
        for (candidate in raw) {
            if (kept.size >= maxImagesPerExercise || !isAllowedImageURL(candidate)) rejected.add(candidate)
            else kept.add(candidate)
        }
        return kept to rejected
    }

    fun isAllowedImageURL(string: String): Boolean {
        val uri = try {
            URI(string)
        } catch (e: Exception) {
            return false
        }
        val scheme = uri.scheme?.lowercase() ?: return false
        val host = uri.host?.lowercase() ?: return false
        if (scheme != "https" || host.isEmpty()) return false
        if (host.endsWith(".local")) return false
        if (host.all { it.isDigit() || it == '.' }) return false
        if (host.contains(":")) return false
        val ext = string.substringAfterLast('.', "").lowercase().substringBefore('?').substringBefore('#')
        return ext in allowedImageExtensions
    }
}
