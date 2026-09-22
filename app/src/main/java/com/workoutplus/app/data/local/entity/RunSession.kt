package com.workoutplus.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** One recorded run. */
@Entity(tableName = "run_sessions")
data class RunSession(
    @PrimaryKey val id: String,
    val startDate: Long,
    val endDate: Long,
    val distanceMeters: Double,
    val durationSec: Int,
    val elevationGainM: Double = 0.0,
    val calories: Double = 0.0,
    val usedGps: Boolean = true,
    val note: String = "",
)
