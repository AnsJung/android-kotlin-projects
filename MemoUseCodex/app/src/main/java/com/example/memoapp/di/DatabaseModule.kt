package com.example.memoapp.di

import android.content.Context
import androidx.room.Room
import com.example.memoapp.data.local.MemoDao
import com.example.memoapp.data.local.MemoDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideMemoDatabase(
        @ApplicationContext context: Context
    ): MemoDatabase = Room.databaseBuilder(context, MemoDatabase::class.java, "memo.db")
        .fallbackToDestructiveMigration(false)
        .build()

    @Provides
    fun provideMemoDao(database: MemoDatabase): MemoDao = database.memoDao()
}
