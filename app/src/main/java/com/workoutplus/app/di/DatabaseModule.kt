package com.workoutplus.app.di

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.workoutplus.app.data.local.WorkoutPlusDatabase
import com.workoutplus.app.data.local.dao.BodyStatDao
import com.workoutplus.app.data.local.dao.LibraryExerciseDao
import com.workoutplus.app.data.local.dao.RunSessionDao
import com.workoutplus.app.data.local.dao.WorkoutSessionDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    private val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `library_exercises` (" +
                    "`id` TEXT NOT NULL, `category` TEXT NOT NULL, " +
                    "`nameEn` TEXT, `nameFa` TEXT, `noteEn` TEXT, `noteFa` TEXT, " +
                    "`imageURLs` TEXT NOT NULL, `localImage` TEXT, " +
                    "`isTimed` INTEGER NOT NULL, `sets` INTEGER NOT NULL, " +
                    "`repLow` INTEGER NOT NULL, `repHigh` INTEGER NOT NULL, " +
                    "`restSeconds` INTEGER NOT NULL, `isCustom` INTEGER NOT NULL, " +
                    "`seeded` INTEGER NOT NULL, PRIMARY KEY(`id`))"
            )
        }
    }

    private val MIGRATION_2_3 = object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `run_sessions` (" +
                    "`id` TEXT NOT NULL, `startDate` INTEGER NOT NULL, `endDate` INTEGER NOT NULL, " +
                    "`distanceMeters` REAL NOT NULL, `durationSec` INTEGER NOT NULL, " +
                    "`elevationGainM` REAL NOT NULL, `calories` REAL NOT NULL, " +
                    "`usedGps` INTEGER NOT NULL, `note` TEXT NOT NULL, PRIMARY KEY(`id`))"
            )
        }
    }

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): WorkoutPlusDatabase =
        Room.databaseBuilder(context, WorkoutPlusDatabase::class.java, "workoutplus.db")
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun provideSessionDao(db: WorkoutPlusDatabase): WorkoutSessionDao = db.sessionDao()

    @Provides
    fun provideBodyStatDao(db: WorkoutPlusDatabase): BodyStatDao = db.bodyStatDao()

    @Provides
    fun provideLibraryExerciseDao(db: WorkoutPlusDatabase): LibraryExerciseDao = db.libraryExerciseDao()

    @Provides
    fun provideRunSessionDao(db: WorkoutPlusDatabase): RunSessionDao = db.runSessionDao()
}
