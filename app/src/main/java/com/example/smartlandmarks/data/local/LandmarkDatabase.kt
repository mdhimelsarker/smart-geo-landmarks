package com.example.smartlandmarks.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.smartlandmarks.data.local.dao.LandmarkDao
import com.example.smartlandmarks.data.local.dao.PendingVisitDao
import com.example.smartlandmarks.data.local.dao.VisitDao
import com.example.smartlandmarks.data.local.entity.LandmarkEntity
import com.example.smartlandmarks.data.local.entity.PendingVisitEntity
import com.example.smartlandmarks.data.local.entity.VisitEntity

@Database(
    entities = [LandmarkEntity::class, VisitEntity::class, PendingVisitEntity::class],
    version = 1,
    exportSchema = false
)
abstract class LandmarkDatabase : RoomDatabase() {

    abstract fun landmarkDao(): LandmarkDao
    abstract fun visitDao(): VisitDao
    abstract fun pendingVisitDao(): PendingVisitDao

    companion object {
        @Volatile
        private var INSTANCE: LandmarkDatabase? = null

        fun getInstance(context: Context): LandmarkDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    LandmarkDatabase::class.java,
                    "smart_landmarks_db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
