package com.example.memoapp.data.local

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.example.memoapp.data.repository.RoomMemoRepository
import java.util.UUID
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class LegacyMemoDatabaseTest {
    @Test
    fun originalMemosSurviveEditInsertAndReopen() = runTest {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext
        val name = "legacy-test-${UUID.randomUUID()}.db"
        val file = context.getDatabasePath(name)
        val pinned = MemoEntity(
            "5341ff66-4bde-4cf0-9aaf-c539c2f2bdd9", "baseline-first", "original-body",
            true, 1796276301483L, 1796276316082L
        ).toDomain()
        val second = MemoEntity(
            "c988758a-ad82-4d34-bbc9-4fb0ec3ea33f", "baseline-second", "second-body",
            false, 1796276318791L, 1796276328264L
        ).toDomain()
        val edited = pinned.copy(content = "edited", updatedAt = pinned.updatedAt + 1)
        val added = second.copy(id = "new-id", title = "new memo", updatedAt = second.updatedAt + 1)

        suspend fun withRepository(check: suspend (RoomMemoRepository) -> Unit) {
            val database = Room.databaseBuilder(context, MemoDatabase::class.java, name).build()
            try {
                check(RoomMemoRepository(database.memoDao()))
            } finally {
                database.close()
            }
        }

        try {
            file.parentFile!!.mkdirs()
            instrumentation.context.assets.open("legacy-v1/memo.db").use { source ->
                file.outputStream().use { source.copyTo(it) }
            }
            withRepository { repository ->
                assertEquals(listOf(pinned, second), repository.observeMemos("").first())
                repository.upsertMemo(edited)
                repository.upsertMemo(added)
            }
            withRepository { repository ->
                assertEquals(listOf(edited, added, second), repository.observeMemos("").first())
                assertEquals(edited, repository.getMemo(pinned.id))
            }
        } finally {
            context.deleteDatabase(name)
        }
    }
}
