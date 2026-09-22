package com.workoutplus.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.workoutplus.app.data.local.entity.LibraryExercise
import kotlinx.coroutines.flow.Flow

@Dao
interface LibraryExerciseDao {

    @Query("SELECT * FROM library_exercises")
    fun observeAll(): Flow<List<LibraryExercise>>

    @Query("SELECT * FROM library_exercises")
    suspend fun getAll(): List<LibraryExercise>

    @Query("SELECT * FROM library_exercises WHERE id = :id")
    suspend fun get(id: String): LibraryExercise?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<LibraryExercise>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: LibraryExercise)

    @Update
    suspend fun update(item: LibraryExercise)

    @Delete
    suspend fun delete(item: LibraryExercise)

    @Query("SELECT COUNT(*) FROM library_exercises")
    suspend fun count(): Int
}
