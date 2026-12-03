package com.example.memoapp.domain.usecase

import com.example.memoapp.domain.model.Memo
import com.example.memoapp.test.FakeMemoRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ObserveMemosUseCaseTest {
    @Test
    fun `메모 조회 요청은 검색어를 저장소에 전달한다`() = runTest {
        val repository = FakeMemoRepository(
            listOf(
                Memo(id = "1", title = "회의", content = "월요일"),
                Memo(id = "2", title = "장보기", content = "우유")
            )
        )
        val useCase = ObserveMemosUseCase(repository)

        val result = useCase("회의").first()

        assertEquals(listOf("회의"), repository.observedQueries)
        assertEquals(listOf("1"), result.map { it.id })
    }
}
