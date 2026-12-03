package com.example.memoapp.presentation

import com.example.memoapp.domain.model.Memo
import com.example.memoapp.domain.usecase.MemoUseCases
import com.example.memoapp.presentation.mvi.MemoEditorState
import com.example.memoapp.presentation.mvi.MemoEffect
import com.example.memoapp.presentation.mvi.MemoIntent
import com.example.memoapp.presentation.mvi.MemoUiState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalCoroutinesApi::class, ExperimentalUuidApi::class)
class MemoPresenter(
    private val scope: CoroutineScope,
    private val useCases: MemoUseCases
) {
    private val query = MutableStateFlow("")
    private val effectChannel = Channel<MemoEffect>(Channel.BUFFERED)

    private val memos = query
        .flatMapLatest { useCases.observeMemos(it) }
        .stateIn(scope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _uiState = MutableStateFlow(MemoUiState())
    val uiState: StateFlow<MemoUiState> = _uiState.asStateFlow()
    val effects = effectChannel.receiveAsFlow()

    init {
        scope.launch {
            memos.collect { values ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        memos = values
                    )
                }
            }
        }
    }

    fun onIntent(intent: MemoIntent) {
        when (intent) {
            is MemoIntent.QueryChanged -> {
                _uiState.update { it.copy(query = intent.query) }
                query.value = intent.query
            }
            MemoIntent.NewMemoClicked -> _uiState.update { it.copy(editor = MemoEditorState()) }
            is MemoIntent.EditMemoClicked -> _uiState.update { it.copy(editor = intent.memo.toEditorState()) }
            is MemoIntent.SaveMemoClicked -> saveEditor(intent.title, intent.content)
            MemoIntent.DismissEditor -> _uiState.update { it.copy(editor = null) }
            is MemoIntent.TogglePinnedClicked -> togglePinned(intent.memo)
            is MemoIntent.DeleteMemoClicked -> deleteMemo(intent.memo)
        }
    }

    private fun saveEditor(title: String, content: String) {
        val current = uiState.value.editor ?: return
        if (title.isBlank() && content.isBlank()) return

        scope.launch {
            useCases.upsertMemo(
                Memo(
                    id = current.id ?: Uuid.random().toString(),
                    title = title.trim(),
                    content = content.trim(),
                    isPinned = current.isPinned,
                    createdAt = current.createdAt
                )
            )
            _uiState.update { it.copy(editor = null) }
            effectChannel.send(MemoEffect.Message("메모가 저장되었습니다."))
        }
    }

    private fun togglePinned(memo: Memo) {
        scope.launch {
            useCases.togglePinnedMemo(memo)
            val message = if (memo.isPinned) "고정을 해제했습니다." else "메모를 고정했습니다."
            effectChannel.send(MemoEffect.Message(message))
        }
    }

    private fun deleteMemo(memo: Memo) {
        scope.launch {
            useCases.deleteMemo(memo)
            effectChannel.send(MemoEffect.Message("메모가 삭제되었습니다."))
        }
    }
}

private fun Memo.toEditorState(): MemoEditorState = MemoEditorState(
    id = id,
    title = title,
    content = content,
    isPinned = isPinned,
    createdAt = createdAt
)
