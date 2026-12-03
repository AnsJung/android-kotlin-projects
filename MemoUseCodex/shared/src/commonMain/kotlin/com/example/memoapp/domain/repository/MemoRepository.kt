package com.example.memoapp.domain.repository

import com.example.memoapp.domain.model.Memo
import kotlinx.coroutines.flow.Flow

interface MemoRepository {
    fun observeMemos(query: String): Flow<List<Memo>>
    suspend fun getMemo(id: String): Memo?
    suspend fun upsertMemo(memo: Memo)
    suspend fun deleteMemo(memo: Memo)
}
