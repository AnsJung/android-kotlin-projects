package com.example.memoapp.domain.usecase

import com.example.memoapp.domain.model.Memo
import com.example.memoapp.test.FakeMemoRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TogglePinnedMemoUseCaseTest {
    @Test
    fun `고정 상태 전환은 고정 값을 반대로 바꾸고 수정 시각을 갱신한다`() = runTest {
        val repository = FakeMemoRepository()
        val useCase = TogglePinnedMemoUseCase(repository)
        val memo = Memo(id = "memo-1", title = "title", content = "content", isPinned = false, updatedAt = 1L)

        useCase(memo)

        val updated = repository.upsertedMemos.first()
        assertTrue(updated.isPinned)
        assertTrue(updated.updatedAt > memo.updatedAt)
    }

    @Test
    fun `이미 고정된 메모의 고정 상태를 전환하면 고정이 해제된다`() = runTest {
        val repository = FakeMemoRepository()
        val useCase = TogglePinnedMemoUseCase(repository)

        useCase(Memo(id = "memo-1", title = "title", content = "content", isPinned = true))

        assertFalse(repository.upsertedMemos.first().isPinned)
    }
}
