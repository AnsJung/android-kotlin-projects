package com.example.memoapp.domain.usecase

import com.example.memoapp.domain.model.Memo
import com.example.memoapp.domain.repository.MemoRepository

class DeleteMemoUseCase(
    private val repository: MemoRepository
) {
    suspend operator fun invoke(memo: Memo) {
        repository.deleteMemo(memo)
    }
}
