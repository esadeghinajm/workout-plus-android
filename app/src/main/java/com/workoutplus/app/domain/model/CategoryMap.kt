package com.workoutplus.app.domain.model

/**
 * Muscle-group tags. The catalogue was replaced by an explicit eight-group
 * taxonomy: shoulders, chest, back, biceps, triceps, legs, abs, forearms.
 * Tags from older plans/history are folded onto these at display time so the
 * charts stay coherent without touching stored rows.
 */
object CategoryMap {

    val canonicalOrder = listOf(
        "Shoulders", "Chest", "Back", "Biceps", "Triceps", "Legs", "Abs", "Forearms"
    )

    private val synonyms: Map<String, String> = buildMap {
        // Shoulders (incl. rear delts / posture work)
        put("shoulders", "Shoulders"); put("shoulder", "Shoulders")
        put("delts", "Shoulders"); put("deltoid", "Shoulders"); put("deltoids", "Shoulders")
        put("side delts", "Shoulders"); put("side delt", "Shoulders")
        put("rear delts", "Shoulders"); put("rear delt", "Shoulders")
        put("posture", "Shoulders")
        // Chest
        put("chest", "Chest"); put("pecs", "Chest"); put("pectorals", "Chest")
        // Back
        put("back", "Back"); put("lats", "Back"); put("lat", "Back")
        put("upper back", "Back"); put("traps", "Back"); put("mid back", "Back")
        // Legs (old posterior-chain / calf work lives here now)
        put("legs", "Legs"); put("leg", "Legs"); put("quads", "Legs")
        put("quadriceps", "Legs"); put("lower body", "Legs")
        put("posterior chain", "Legs"); put("hamstrings", "Legs")
        put("hamstring", "Legs"); put("glutes", "Legs"); put("glute", "Legs")
        put("hinge", "Legs"); put("lower back", "Legs"); put("erectors", "Legs")
        put("calves", "Legs"); put("calf", "Legs")
        // Abs
        put("abs", "Abs"); put("core", "Abs"); put("abdominals", "Abs")
        put("obliques", "Abs"); put("ab", "Abs")
        // Forearms
        put("forearms", "Forearms"); put("forearm", "Forearms")
        put("wrists", "Forearms"); put("wrist", "Forearms")
        put("grip", "Forearms")
        // Biceps / Triceps explicit
        put("biceps", "Biceps"); put("bicep", "Biceps")
        put("triceps", "Triceps"); put("tricep", "Triceps")
    }

    /**
     * Folds a tag onto the canonical vocabulary. "Arms" is the one legacy tag
     * that cannot be split by tag alone, so the exercise name decides when it
     * is available.
     */
    fun canonical(raw: String, exerciseName: String? = null): String {
        val key = raw.trim().lowercase()
        if (key.isEmpty()) return "Other"
        if (key == "arms" || key == "arm") return armsSplit(exerciseName)
        return synonyms[key] ?: raw.trim()
    }

    /** Biceps vs triceps for a legacy "Arms" tag, by exercise name. */
    fun armsSplit(exerciseName: String?): String {
        val n = (exerciseName ?: "").lowercase()
        val tricepsHints = listOf(
            "tricep", "pushdown", "push down", "dip", "skull", "kickback",
            "extension", "فرنچ", "پشت‌بازو", "پشت بازو", "دیپ"
        )
        return if (tricepsHints.any { n.contains(it) }) "Triceps" else "Biceps"
    }

    /** Every group that could appear, in a stable order. */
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
                planCategory[exercise.name.lowercase()] = canonical(exercise.category, exercise.name)
            }
        }
        val preview = RetagPreview()
        val seen = HashSet<String>()
        for (session in sessions) {
            for (entry in session.sets) {
                val current = entry.category
                val planTag = planCategory[entry.exerciseName.lowercase()]
                val fromPlan = planTag != null
                val target = planTag ?: canonical(current, entry.exerciseName)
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
