package com.example.memoapp.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class MemoDaoTest {
    private lateinit var database: MemoDatabase
    private lateinit var dao: MemoDao

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, MemoDatabase::class.java).build()
        dao = database.memoDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun upsertAndObserveMemos_returnsPinnedFirstThenRecentlyUpdated() = runTest {
        dao.upsertMemo(MemoEntity("old", "old", "content", false, 1L, 10L))
        dao.upsertMemo(MemoEntity("pinned", "pinned", "content", true, 1L, 5L))
        dao.upsertMemo(MemoEntity("new", "new", "content", false, 1L, 20L))

        val result = dao.observeMemos("").first()

        assertEquals(listOf("pinned", "new", "old"), result.map { it.id })
    }

    @Test
    fun observeMemos_filtersByTitleOrContent() = runTest {
        dao.upsertMemo(MemoEntity("title", "회의", "월요일", false, 1L, 1L))
        dao.upsertMemo(MemoEntity("content", "운동", "회의록 정리", false, 1L, 2L))
        dao.upsertMemo(MemoEntity("miss", "장보기", "우유", false, 1L, 3L))

        val result = dao.observeMemos("회의").first()

        assertEquals(listOf("content", "title"), result.map { it.id })
    }

    @Test
    fun deleteMemo_removesEntity() = runTest {
        val memo = MemoEntity("delete", "title", "content", false, 1L, 1L)
        dao.upsertMemo(memo)

        val other = memo.copy(id = "keep")
        dao.upsertMemo(other)
        dao.deleteMemo(memo)

        assertEquals(null, dao.getMemo(memo.id))
        assertEquals(listOf(other), dao.observeMemos("").first())
    }
}
