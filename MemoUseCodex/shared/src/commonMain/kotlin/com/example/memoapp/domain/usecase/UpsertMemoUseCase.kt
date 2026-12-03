package com.example.memoapp.domain.usecase

import kotlin.time.Clock
import com.example.memoapp.domain.model.Memo
import com.example.memoapp.domain.repository.MemoRepository

class UpsertMemoUseCase(
    private val repository: MemoRepository
) {
    suspend operator fun invoke(memo: Memo) {
        if (memo.title.isBlank() && memo.content.isBlank()) return
        repository.upsertMemo(memo.copy(updatedAt = Clock.System.now().toEpochMilliseconds()))
    }
}
