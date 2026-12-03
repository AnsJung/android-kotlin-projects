package com.example.memoapp.domain.usecase

import com.example.memoapp.domain.model.Memo
import com.example.memoapp.domain.repository.MemoRepository
import kotlinx.coroutines.flow.Flow

class ObserveMemosUseCase(
    private val repository: MemoRepository
) {
    operator fun invoke(query: String): Flow<List<Memo>> {
        return repository.observeMemos(query)
    }
}
