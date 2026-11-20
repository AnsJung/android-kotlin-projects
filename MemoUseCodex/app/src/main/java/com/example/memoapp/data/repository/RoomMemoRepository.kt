package com.example.memoapp.data.repository

import com.example.memoapp.data.local.MemoDao
import com.example.memoapp.data.local.toDomain
import com.example.memoapp.data.local.toEntity
import com.example.memoapp.domain.model.Memo
import com.example.memoapp.domain.repository.MemoRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class RoomMemoRepository @Inject constructor(
    private val dao: MemoDao
) : MemoRepository {
    override fun observeMemos(query: String): Flow<List<Memo>> {
        return dao.observeMemos(query.trim())
            .map { memos -> memos.map { it.toDomain() } }
    }

    override suspend fun getMemo(id: String): Memo? {
        return dao.getMemo(id)?.toDomain()
    }

    override suspend fun upsertMemo(memo: Memo) {
        dao.upsertMemo(memo.toEntity())
    }

    override suspend fun deleteMemo(memo: Memo) {
        dao.deleteMemo(memo.toEntity())
    }
}
