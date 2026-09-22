package com.workoutplus.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.workoutplus.app.data.local.entity.BodyStat
import com.workoutplus.app.data.local.entity.SetEntry
import com.workoutplus.app.data.local.entity.WorkoutSession
import com.workoutplus.app.data.local.entity.WorkoutSessionWithSets
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutSessionDao {

    @Transaction
    @Query("SELECT * FROM workout_sessions ORDER BY date DESC")
    fun observeSessionsWithSets(): Flow<List<WorkoutSessionWithSets>>

    @Transaction
    @Query("SELECT * FROM workout_sessions ORDER BY date DESC")
    suspend fun getSessionsWithSets(): List<WorkoutSessionWithSets>

    @Transaction
    @Query("SELECT * FROM workout_sessions WHERE id = :id")
    suspend fun getSessionWithSets(id: String): WorkoutSessionWithSets?

    @Insert
    suspend fun insertSession(session: WorkoutSession)

    @Insert
    suspend fun insertSets(sets: List<SetEntry>)

    @Update
    suspend fun updateSession(session: WorkoutSession)

    @Update
    suspend fun updateSet(set: SetEntry)

    @Update
    suspend fun updateSets(sets: List<SetEntry>)

    @Delete
    suspend fun deleteSession(session: WorkoutSession)

    @Delete
    suspend fun deleteSet(set: SetEntry)

    @Query("SELECT * FROM workout_sessions ORDER BY date DESC")
    suspend fun getAllSessions(): List<WorkoutSession>

    @Query("SELECT COUNT(*) FROM workout_sessions")
    suspend fun countSessions(): Int

    @Query("SELECT COUNT(*) FROM set_entries")
    suspend fun countSets(): Int
}

@Dao
interface BodyStatDao {

    @Query("SELECT * FROM body_stats ORDER BY date DESC")
    fun observeAll(): Flow<List<BodyStat>>

    @Query("SELECT * FROM body_stats ORDER BY date DESC")
    suspend fun getAll(): List<BodyStat>

    @Insert
    suspend fun insert(stat: BodyStat)

    @Update
    suspend fun update(stat: BodyStat)

    @Delete
    suspend fun delete(stat: BodyStat)
}
