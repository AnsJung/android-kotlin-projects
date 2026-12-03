package com.example.memoapp.domain.usecase

import com.example.memoapp.domain.model.Memo
import com.example.memoapp.test.FakeMemoRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class DeleteMemoUseCaseTest {
    @Test
    fun `메모 삭제 요청은 저장소에 위임한다`() = runTest {
        val repository = FakeMemoRepository()
        val useCase = DeleteMemoUseCase(repository)
        val memo = Memo(id = "memo-1", title = "title", content = "content")

        useCase(memo)

        assertEquals(listOf(memo), repository.deletedMemos)
    }
}
