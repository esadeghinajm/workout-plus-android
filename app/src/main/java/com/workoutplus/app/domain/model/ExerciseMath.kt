package com.workoutplus.app.domain.model

/** Load math that has to be reachable without a template (history lookup). */
object ExerciseMath {

    fun nameImpliesAssistance(name: String): Boolean =
        name.contains("assisted", ignoreCase = true)

    fun nameImpliesBodyweight(name: String): Boolean {
        val hints = listOf(
            "plank", "dead hang", "hanging knee", "hanging leg",
            "push-up", "push up", "hollow", "bird dog",
            "pull-up", "pull up", "chin-up", "chin up", "dip"
        )
        val n = canonicalName(name).lowercase()
        return hints.any { n.contains(it) }
    }

    /**
     * The load logged against your own bodyweight: negative (assisted) through
     * zero (plain bodyweight) to positive (added load).
     */
    fun effectiveLoad(weightKg: Double, isAssisted: Boolean, bodyweightKg: Double): Double =
        if (isAssisted) bodyweightKg - weightKg else bodyweightKg + weightKg

    val historicalNameAliases: Map<String, String> = mapOf(
        "Assisted Pull-up" to "Pull-up",
        "Assisted Chin-up" to "Chin-up",
    )

    fun canonicalName(name: String): String = historicalNameAliases[name] ?: name

    /** Every spelling this exercise has ever been logged under. */
    fun namesForHistory(name: String): Set<String> {
        val canonical = canonicalName(name)
        val names = mutableSetOf(name, canonical)
        historicalNameAliases.forEach { (old, new) ->
            if (new == canonical) names.add(old)
        }
        return names
    }
}
