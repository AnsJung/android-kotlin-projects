package com.example.memoapp.domain.usecase

import com.example.memoapp.domain.model.Memo
import com.example.memoapp.domain.repository.MemoRepository
import javax.inject.Inject

class UpsertMemoUseCase @Inject constructor(
    private val repository: MemoRepository
) {
    suspend operator fun invoke(memo: Memo) {
        if (memo.title.isBlank() && memo.content.isBlank()) return
        repository.upsertMemo(memo.copy(updatedAt = System.currentTimeMillis()))
    }
}
