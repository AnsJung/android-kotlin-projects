package com.example.memoapp.test

import com.example.memoapp.domain.model.Memo
import com.example.memoapp.domain.repository.MemoRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeMemoRepository(
    initialMemos: List<Memo> = emptyList()
) : MemoRepository {
    private val memoStore = MutableStateFlow(initialMemos)

    val upsertedMemos = mutableListOf<Memo>()
    val deletedMemos = mutableListOf<Memo>()
    val observedQueries = mutableListOf<String>()

    override fun observeMemos(query: String): Flow<List<Memo>> {
        observedQueries += query
        return memoStore.map { memos ->
            if (query.isBlank()) {
                memos
            } else {
                memos.filter {
                    it.title.contains(query, ignoreCase = true) ||
                        it.content.contains(query, ignoreCase = true)
                }
            }
        }
    }

    override suspend fun getMemo(id: String): Memo? {
        return memoStore.value.firstOrNull { it.id == id }
    }

    override suspend fun upsertMemo(memo: Memo) {
        upsertedMemos += memo
        memoStore.value = memoStore.value
            .filterNot { it.id == memo.id } + memo
    }

    override suspend fun deleteMemo(memo: Memo) {
        deletedMemos += memo
        memoStore.value = memoStore.value.filterNot { it.id == memo.id }
    }
}
