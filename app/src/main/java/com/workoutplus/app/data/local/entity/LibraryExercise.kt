package com.workoutplus.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** One entry in the exercise library (seeded or user-created). */
@Entity(tableName = "library_exercises")
data class LibraryExercise(
    @PrimaryKey val id: String,
    val category: String,
    val nameEn: String? = null,
    val nameFa: String? = null,
    val noteEn: String? = null,
    val noteFa: String? = null,
    /** Comma-separated remote image URLs. */
    val imageURLs: String = "",
    /** A photo the user attached, stored in the app's files dir. */
    val localImage: String? = null,
    val isTimed: Boolean = false,
    val sets: Int = 3,
    val repLow: Int = 10,
    val repHigh: Int = 15,
    val restSeconds: Int = 90,
    val isCustom: Boolean = false,
    val seeded: Boolean = false,
) {
    fun urls(): List<String> = imageURLs.split(",").map { it.trim() }.filter { it.isNotEmpty() }

    /** Every image source, local first. */
    fun allImages(): List<String> = buildList {
        localImage?.let { add("local:$it") }
        addAll(urls())
    }
}
