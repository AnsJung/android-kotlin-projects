package com.example.memoapp.domain.usecase

import com.example.memoapp.domain.repository.MemoRepository

class MemoUseCases(repository: MemoRepository) {
    val observeMemos = ObserveMemosUseCase(repository)
    val upsertMemo = UpsertMemoUseCase(repository)
    val togglePinnedMemo = TogglePinnedMemoUseCase(repository)
    val deleteMemo = DeleteMemoUseCase(repository)
}
