package com.example.memoapp.domain.usecase

import kotlin.time.Clock
import com.example.memoapp.domain.model.Memo
import com.example.memoapp.domain.repository.MemoRepository

class TogglePinnedMemoUseCase(
    private val repository: MemoRepository
) {
    suspend operator fun invoke(memo: Memo) {
        repository.upsertMemo(
            memo.copy(
                isPinned = !memo.isPinned,
                updatedAt = Clock.System.now().toEpochMilliseconds()
            )
        )
    }
}
