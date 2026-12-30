package com.poranstudio.porancalc.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [HistoryEntry::class], version = 1, exportSchema = false)
abstract class PoranDatabase : RoomDatabase() {
    abstract fun historyDao(): HistoryDao

    companion object {
        @Volatile
        private var instance: PoranDatabase? = null

        fun getInstance(context: Context): PoranDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    PoranDatabase::class.java,
                    "poran_calc_offline.db",
                ).build().also { instance = it }
            }
        }
    }
}
