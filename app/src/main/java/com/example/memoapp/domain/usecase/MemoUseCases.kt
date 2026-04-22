package com.example.memoapp.domain.usecase

data class MemoUseCases(
    val observeMemos: ObserveMemosUseCase,
    val upsertMemo: UpsertMemoUseCase,
    val togglePinnedMemo: TogglePinnedMemoUseCase,
    val deleteMemo: DeleteMemoUseCase
)
