package com.example.memoapp.di

import com.example.memoapp.data.repository.RoomMemoRepository
import com.example.memoapp.domain.repository.MemoRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindMemoRepository(
        repository: RoomMemoRepository
    ): MemoRepository
}
