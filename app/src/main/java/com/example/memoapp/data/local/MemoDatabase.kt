package com.example.memoapp.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [MemoEntity::class],
    version = 1,
    exportSchema = false
)
abstract class MemoDatabase : RoomDatabase() {
    abstract fun memoDao(): MemoDao

    companion object {
        fun create(context: Context): MemoDatabase = Room.databaseBuilder(
            context.applicationContext,
            MemoDatabase::class.java,
            "memo.db"
        )
            .fallbackToDestructiveMigration(false)
            .build()
    }
}
