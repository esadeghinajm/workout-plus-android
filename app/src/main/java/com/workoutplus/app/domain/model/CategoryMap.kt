package com.workoutplus.app.domain.model

/** Muscle-group tags are free text; synonyms are folded at display time. */
object CategoryMap {

    val canonicalOrder = listOf(
        "Legs", "Posterior Chain", "Calves",
        "Chest", "Back", "Upper Back", "Shoulders",
        "Arms", "Forearms", "Grip",
        "Core", "Mobility", "Cardio"
    )

    private val synonyms: Map<String, String> = buildMap {
        put("legs", "Legs"); put("leg", "Legs"); put("quads", "Legs")
        put("quadriceps", "Legs"); put("lower body", "Legs")
        put("posterior chain", "Posterior Chain"); put("hamstrings", "Posterior Chain")
        put("hamstring", "Posterior Chain"); put("glutes", "Posterior Chain")
        put("glute", "Posterior Chain"); put("hinge", "Posterior Chain")
        put("lower back", "Posterior Chain"); put("erectors", "Posterior Chain")
        put("calves", "Calves"); put("calf", "Calves")
        put("chest", "Chest"); put("pecs", "Chest"); put("pectorals", "Chest")
        put("back", "Back"); put("lats", "Back"); put("lat", "Back")
        put("upper back", "Upper Back"); put("posture", "Upper Back")
        put("rear delts", "Upper Back"); put("rear delt", "Upper Back")
        put("traps", "Upper Back")
        put("shoulders", "Shoulders"); put("shoulder", "Shoulders")
        put("delts", "Shoulders"); put("deltoids", "Shoulders")
        put("side delts", "Shoulders"); put("side delt", "Shoulders")
        put("arms", "Arms"); put("arm", "Arms"); put("biceps", "Arms")
        put("bicep", "Arms"); put("triceps", "Arms"); put("tricep", "Arms")
        put("forearms", "Forearms"); put("forearm", "Forearms")
        put("wrists", "Forearms"); put("wrist", "Forearms")
        put("grip", "Grip")
        put("core", "Core"); put("abs", "Core"); put("abdominals", "Core")
        put("obliques", "Core")
        put("mobility", "Mobility"); put("stretching", "Mobility")
        put("flexibility", "Mobility")
        put("cardio", "Cardio"); put("conditioning", "Cardio"); put("zone 2", "Cardio")
    }

    fun canonical(raw: String): String {
        val key = raw.trim().lowercase()
        if (key.isEmpty()) return "Other"
        return synonyms[key] ?: raw.trim()
    }

    fun chartDomain(present: List<String>): List<String> {
        val domain = canonicalOrder.toMutableList()
        present.sorted().forEach { tag -> if (tag !in domain) domain.add(tag) }
        return domain
    }

    data class RetagPreview(
        var matchedByExercise: Int = 0,
        var normalisedOnly: Int = 0,
        val changes: MutableList<String> = mutableListOf(),
    ) {
        val total: Int get() = matchedByExercise + normalisedOnly
    }

    /**
     * Works out (and optionally applies) what re-tagging history to the active
     * plan would do. Matching is by exercise NAME.
     */
    fun retag(
        sessions: List<com.workoutplus.app.data.local.entity.WorkoutSessionWithSets>,
        plan: Plan,
        apply: Boolean,
        onChange: (
            com.workoutplus.app.data.local.entity.WorkoutSession,
            com.workoutplus.app.data.local.entity.SetEntry,
            String
        ) -> Unit = { _, _, _ -> },
    ): RetagPreview {
        val planCategory = HashMap<String, String>()
        for (workout in plan.workouts) {
            for (exercise in workout.exercises) {
                planCategory[exercise.name.lowercase()] = canonical(exercise.category)
            }
        }
        val preview = RetagPreview()
        val seen = HashSet<String>()
        for (session in sessions) {
            for (entry in session.sets) {
                val current = entry.category
                val planTag = planCategory[entry.exerciseName.lowercase()]
                val fromPlan = planTag != null
                val target = planTag ?: canonical(current)
                if (target == current) continue
                if (fromPlan) preview.matchedByExercise++ else preview.normalisedOnly++
                val line = "$current → $target"
                if (seen.add(line)) preview.changes.add(line)
                if (apply) onChange(session.session, entry, target)
            }
        }
        preview.changes.sort()
        return preview
    }
}
