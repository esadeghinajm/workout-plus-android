package com.workoutplus.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.workoutplus.app.data.local.dao.BodyStatDao
import com.workoutplus.app.data.local.dao.LibraryExerciseDao
import com.workoutplus.app.data.local.dao.RunSessionDao
import com.workoutplus.app.data.local.dao.WorkoutSessionDao
import com.workoutplus.app.data.local.entity.BodyStat
import com.workoutplus.app.data.local.entity.LibraryExercise
import com.workoutplus.app.data.local.entity.RunSession
import com.workoutplus.app.data.local.entity.SetEntry
import com.workoutplus.app.data.local.entity.WorkoutSession

@Database(
    entities = [
        WorkoutSession::class,
        SetEntry::class,
        BodyStat::class,
        LibraryExercise::class,
        RunSession::class,
    ],
    version = 3,
    exportSchema = false
)
abstract class WorkoutPlusDatabase : RoomDatabase() {
    abstract fun sessionDao(): WorkoutSessionDao
    abstract fun bodyStatDao(): BodyStatDao
    abstract fun libraryExerciseDao(): LibraryExerciseDao
    abstract fun runSessionDao(): RunSessionDao
}
