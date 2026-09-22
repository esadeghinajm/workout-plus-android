package com.workoutplus.app.data

import android.content.Context
import androidx.room.withTransaction
import com.workoutplus.app.data.local.WorkoutPlusDatabase
import com.workoutplus.app.data.local.entity.LibraryExercise
import com.workoutplus.app.data.seed.ExerciseCatalog
import com.workoutplus.app.domain.model.ExerciseTemplate
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ExerciseLibrary @Inject constructor(
    @ApplicationContext private val context: Context,
    private val db: WorkoutPlusDatabase,
) {
    private val dao = db.libraryExerciseDao()
    private val prefs = context.getSharedPreferences("workoutplus", Context.MODE_PRIVATE)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val exercises: Flow<List<LibraryExercise>> = dao.observeAll()

    init {
        scope.launch { ensureSeeded() }
    }

    /** Inserts/updates the built-in movements. Bumped when the catalogue changes. */
    suspend fun ensureSeeded() {
        if (prefs.getInt("librarySeedVersion", 0) >= SEED_VERSION) return
        // Keep only images that are actually bundled, so no slide is broken.
        val seed = ExerciseCatalog.seed().map { item ->
            item.copy(imageURLs = item.urls().filter { bundled(it) }.joinToString(","))
        }
        val seedIds = seed.map { it.id }.toSet()
        // Drop built-in entries that were renamed/removed, keeping custom ones.
        dao.getAll().filter { it.seeded && it.id !in seedIds }.forEach { dao.delete(it) }
        // REPLACE by id: refreshes built-in entries while leaving custom ones alone.
        dao.insertAll(seed)
        prefs.edit().putInt("librarySeedVersion", SEED_VERSION).apply()
    }

    private fun bundled(url: String): Boolean {
        val marker = "/exercises/"
        val idx = url.indexOf(marker)
        if (idx < 0) return false
        val path = "exercises/" + url.substring(idx + marker.length).substringBefore('?').substringBefore('#')
        return try {
            context.assets.open(path).use { }
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun add(item: LibraryExercise) = dao.insert(item)
    suspend fun update(item: LibraryExercise) = dao.update(item)
    suspend fun delete(item: LibraryExercise) = dao.delete(item)
    suspend fun get(id: String): LibraryExercise? = dao.get(id)
    suspend fun all(): List<LibraryExercise> = dao.getAll()

    companion object {
        /** Increment whenever ExerciseCatalog changes so devices re-seed. */
        private const val SEED_VERSION = 3
    }
}

/** Builds a plan exercise from a library entry, carrying both languages. */
fun LibraryExercise.toTemplate(): ExerciseTemplate {
    val canonical = nameEn ?: nameFa ?: id
    return ExerciseTemplate(
        explicitID = null,
        name = canonical,
        category = category,
        sets = sets,
        repRangeLow = repLow,
        repRangeHigh = repHigh,
        isTimed = isTimed,
        imageURLs = allImages(),
        feel = "",
        steps = emptyList(),
        tip = noteEn ?: noteFa ?: "",
        restSeconds = restSeconds,
        nameEn = nameEn,
        nameFa = nameFa,
        noteEn = noteEn,
        noteFa = noteFa,
    )
}
