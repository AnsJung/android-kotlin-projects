package com.example.memoapp.di

import com.example.memoapp.domain.usecase.DeleteMemoUseCase
import com.example.memoapp.domain.usecase.MemoUseCases
import com.example.memoapp.domain.usecase.ObserveMemosUseCase
import com.example.memoapp.domain.usecase.TogglePinnedMemoUseCase
import com.example.memoapp.domain.usecase.UpsertMemoUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.scopes.ViewModelScoped

@Module
@InstallIn(ViewModelComponent::class)
object UseCaseModule {
    @Provides
    @ViewModelScoped
    fun provideMemoUseCases(
        observeMemosUseCase: ObserveMemosUseCase,
        upsertMemoUseCase: UpsertMemoUseCase,
        togglePinnedMemoUseCase: TogglePinnedMemoUseCase,
        deleteMemoUseCase: DeleteMemoUseCase
    ): MemoUseCases = MemoUseCases(
        observeMemos = observeMemosUseCase,
        upsertMemo = upsertMemoUseCase,
        togglePinnedMemo = togglePinnedMemoUseCase,
        deleteMemo = deleteMemoUseCase
    )
}
