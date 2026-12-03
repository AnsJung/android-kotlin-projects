package com.example.memoapp.domain.usecase

import com.example.memoapp.domain.model.Memo
import com.example.memoapp.test.FakeMemoRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UpsertMemoUseCaseTest {
    @Test
    fun `제목과 내용이 모두 비어 있으면 저장하지 않는다`() = runTest {
        val repository = FakeMemoRepository()
        val useCase = UpsertMemoUseCase(repository)

        useCase(Memo(id = "blank", title = "   ", content = "   "))

        assertTrue(repository.upsertedMemos.isEmpty())
    }

    @Test
    fun `내용이 있는 메모는 저장하고 수정 시각을 갱신한다`() = runTest {
        val repository = FakeMemoRepository()
        val useCase = UpsertMemoUseCase(repository)
        val memo = Memo(id = "memo-1", title = "", content = "body", updatedAt = 1L)

        useCase(memo)

        assertEquals(1, repository.upsertedMemos.size)
        assertEquals("memo-1", repository.upsertedMemos.first().id)
        assertEquals("body", repository.upsertedMemos.single().content)
        assertTrue(repository.upsertedMemos.single().updatedAt > memo.updatedAt)
    }
}
