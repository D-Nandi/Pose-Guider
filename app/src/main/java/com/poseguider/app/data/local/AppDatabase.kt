package com.poseguider.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [PoseGuideEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(PoseTypeConverters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun poseGuideDao(): PoseGuideDao

    companion object {
        const val DATABASE_NAME = "pose_guider.db"
    }
}
