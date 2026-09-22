package com.workoutplus.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.workoutplus.app.data.local.entity.RunSession
import kotlinx.coroutines.flow.Flow

@Dao
interface RunSessionDao {

    @Query("SELECT * FROM run_sessions ORDER BY startDate DESC")
    fun observeAll(): Flow<List<RunSession>>

    @Query("SELECT * FROM run_sessions ORDER BY startDate DESC")
    suspend fun getAll(): List<RunSession>

    @Insert
    suspend fun insert(run: RunSession)

    @Delete
    suspend fun delete(run: RunSession)
}
