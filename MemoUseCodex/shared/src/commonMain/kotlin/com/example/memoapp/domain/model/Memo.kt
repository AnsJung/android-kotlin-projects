package com.example.memoapp.domain.model

import kotlin.time.Clock
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
data class Memo(
    val id: String = Uuid.random().toString(),
    val title: String,
    val content: String,
    val isPinned: Boolean = false,
    val createdAt: Long = Clock.System.now().toEpochMilliseconds(),
    val updatedAt: Long = Clock.System.now().toEpochMilliseconds()
) {
    val displayTitle: String
        get() = title.ifBlank { "Untitled" }
}
