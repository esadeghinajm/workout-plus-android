package com.workoutplus.app.data.service

import android.content.Context
import com.workoutplus.app.R
import com.workoutplus.app.data.BiologicalSex
import com.workoutplus.app.data.local.entity.WorkoutSessionWithSets
import com.workoutplus.app.util.Fmt

data class EnergyProfile(
    val bodyweightKg: Double,
    val heightCm: Double?,
    val age: Int?,
    val sex: BiologicalSex,
) {
    val isComplete: Boolean get() = heightCm != null && age != null

    /** Mifflin-St Jeor, kcal/day, with a bodyweight-only fallback. */
    val basalKcalPerDay: Double
        get() {
            val h = heightCm
            val a = age
            if (h == null || a == null) return 24.0 * bodyweightKg
            val base = 10 * bodyweightKg + 6.25 * h - 5.0 * a
            return when (sex) {
                BiologicalSex.MALE -> base + 5
                BiologicalSex.FEMALE -> base - 161
                BiologicalSex.UNSPECIFIED -> base - 78
            }
        }

    val basalKcalPerMinute: Double get() = basalKcalPerDay / 1440
}

data class EnergyEstimate(
    val activeKcal: Double,
    val activeMinutes: Double,
    val idleMinutesRemoved: Double,
    val workingSets: Int,
    val setsPerMinute: Double,
    val met: Double,
    val usedFullProfile: Boolean,
) {
    val rangeText: String
        get() {
            val low = Math.round(activeKcal * 0.75).toInt()
            val high = Math.round(activeKcal * 1.25).toInt()
            return "$low–$high kcal"
        }
}

object EnergyService {

    const val idleGapCutoff: Double = 6 * 60.0
    private const val sparseMET = 3.2
    private const val denseMET = 6.5

    fun estimate(session: WorkoutSessionWithSets, profile: EnergyProfile): EnergyEstimate? {
        if (profile.bodyweightKg <= 0) return null
        val working = session.workingSets
        if (working.isEmpty()) return null

        val start = session.session.date
        val end = session.session.endDate ?: System.currentTimeMillis()
        val wallClock = (end - start) / 1000.0

        val stamps = working.mapNotNull { it.performedAt }.sorted()
        var activeSeconds: Double
        var idleSeconds = 0.0

        if (stamps.size >= 2) {
            var previous = start
            var total = 0.0
            for (stamp in stamps) {
                val gap = (stamp - previous) / 1000.0
                if (gap > 0) {
                    if (gap > idleGapCutoff) {
                        total += idleGapCutoff
                        idleSeconds += gap - idleGapCutoff
                    } else {
                        total += gap
                    }
                }
                previous = stamp
            }
            activeSeconds = total
        } else {
            activeSeconds = wallClock
        }

        if (activeSeconds <= 60) return null
        val activeMinutes = activeSeconds / 60
        val setsPerMinute = working.size / activeMinutes
        val t = ((setsPerMinute - 0.15) / (0.60 - 0.15)).coerceIn(0.0, 1.0)
        val met = sparseMET + (denseMET - sparseMET) * t
        val activeKcal = (met - 1.0) * profile.basalKcalPerMinute * activeMinutes

        return EnergyEstimate(
            activeKcal = maxOf(activeKcal, 0.0),
            activeMinutes = activeMinutes,
            idleMinutesRemoved = idleSeconds / 60,
            workingSets = working.size,
            setsPerMinute = setsPerMinute,
            met = met,
            usedFullProfile = profile.isComplete,
        )
    }

    fun explanation(context: Context, e: EnergyEstimate): List<String> {
        val lines = mutableListOf<String>()
        lines.add(context.getString(R.string.energy_sets_over_minutes, e.workingSets, Math.round(e.activeMinutes).toInt()))
        if (e.idleMinutesRemoved >= 1) {
            lines.add(context.getString(R.string.energy_idle_removed, Math.round(e.idleMinutesRemoved).toInt()))
        }
        lines.add(context.getString(R.string.energy_density, Fmt.two(e.setsPerMinute), Fmt.one(e.met)))
        lines.add(
            if (e.usedFullProfile) context.getString(R.string.energy_scaled_profile)
            else context.getString(R.string.energy_scaled_bodyweight)
        )
        return lines
    }
}
