package com.example.memoapp.presentation.mvi

import com.example.memoapp.domain.model.Memo
import kotlin.time.Clock

// 상태
data class MemoUiState(
    val isLoading: Boolean = true,
    val query: String = "",
    val memos: List<Memo> = emptyList(),
    val editor: MemoEditorState? = null
) {
    val isEmpty: Boolean
        get() = !isLoading && memos.isEmpty()
}

// 편집 상태
data class MemoEditorState(
    val id: String? = null,
    val title: String = "",
    val content: String = "",
    val isPinned: Boolean = false,
    val createdAt: Long = Clock.System.now().toEpochMilliseconds()
) {
    val canSave: Boolean
        get() = title.isNotBlank() || content.isNotBlank()
}

// 사용자 액션
sealed interface MemoIntent {
    data class QueryChanged(val query: String) : MemoIntent
    data object NewMemoClicked : MemoIntent
    data class EditMemoClicked(val memo: Memo) : MemoIntent
    data class EditorTitleChanged(val title: String) : MemoIntent
    data class EditorContentChanged(val content: String) : MemoIntent
    data object SaveMemoClicked : MemoIntent
    data object DismissEditor : MemoIntent
    data class TogglePinnedClicked(val memo: Memo) : MemoIntent
    data class DeleteMemoClicked(val memo: Memo) : MemoIntent
}

// 일회성 이벤트
sealed interface MemoEffect {
    data class Message(val text: String) : MemoEffect
}
