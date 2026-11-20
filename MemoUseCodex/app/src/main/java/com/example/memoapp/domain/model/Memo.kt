package com.example.memoapp.domain.model

import java.util.UUID

data class Memo(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val content: String,
    val isPinned: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val displayTitle: String
        get() = title.ifBlank { "Untitled" }
}
