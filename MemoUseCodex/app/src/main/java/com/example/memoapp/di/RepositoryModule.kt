package com.example.memoapp.di

import com.example.memoapp.data.repository.RoomMemoRepository
import com.example.memoapp.domain.repository.MemoRepository
import com.example.memoapp.data.local.MemoDao
import dagger.Provides
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {
    @Provides
    @Singleton
    fun provideMemoRepository(dao: MemoDao): MemoRepository = RoomMemoRepository(dao)
}
