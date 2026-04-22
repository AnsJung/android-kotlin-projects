package com.example.memoapp.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.memoapp.domain.model.Memo
import com.example.memoapp.domain.usecase.MemoUseCases
import com.example.memoapp.presentation.mvi.MemoEditorState
import com.example.memoapp.presentation.mvi.MemoEffect
import com.example.memoapp.presentation.mvi.MemoIntent
import com.example.memoapp.presentation.mvi.MemoUiState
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
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
@OptIn(ExperimentalCoroutinesApi::class)
class MemoViewModel @Inject constructor(
    private val useCases: MemoUseCases
) : ViewModel() {
    private val query = MutableStateFlow("")
    private val editor = MutableStateFlow<MemoEditorState?>(null)
    private val effectChannel = Channel<MemoEffect>(Channel.BUFFERED)

    private val memos = query
        .flatMapLatest { useCases.observeMemos(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _uiState = MutableStateFlow(MemoUiState())
    val uiState: StateFlow<MemoUiState> = _uiState.asStateFlow()
    val effects = effectChannel.receiveAsFlow()

    init {
        viewModelScope.launch {
            query.collect { value ->
                _uiState.update { it.copy(query = value) }
            }
        }
        viewModelScope.launch {
            editor.collect { value ->
                _uiState.update { it.copy(editor = value) }
            }
        }
        viewModelScope.launch {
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
            is MemoIntent.QueryChanged -> query.value = intent.query
            MemoIntent.NewMemoClicked -> editor.value = MemoEditorState()
            is MemoIntent.EditMemoClicked -> editor.value = intent.memo.toEditorState()
            is MemoIntent.EditorTitleChanged -> updateEditor { it.copy(title = intent.title) }
            is MemoIntent.EditorContentChanged -> updateEditor { it.copy(content = intent.content) }
            MemoIntent.SaveMemoClicked -> saveEditor()
            MemoIntent.DismissEditor -> editor.value = null
            is MemoIntent.TogglePinnedClicked -> togglePinned(intent.memo)
            is MemoIntent.DeleteMemoClicked -> deleteMemo(intent.memo)
        }
    }

    private fun updateEditor(reducer: (MemoEditorState) -> MemoEditorState) {
        editor.update { current -> current?.let(reducer) }
    }

    private fun saveEditor() {
        val current = editor.value ?: return
        if (!current.canSave) return

        viewModelScope.launch {
            useCases.upsertMemo(
                Memo(
                    id = current.id ?: UUID.randomUUID()
                        .toString(),
                    title = current.title.trim(),
                    content = current.content.trim(),
                    isPinned = current.isPinned,
                    createdAt = current.createdAt
                )
            )
            editor.value = null
            effectChannel.send(MemoEffect.Message("메모가 저장되었습니다."))
        }
    }

    private fun togglePinned(memo: Memo) {
        viewModelScope.launch {
            useCases.togglePinnedMemo(memo)
            val message = if (memo.isPinned) "고정을 해제했습니다." else "메모를 고정했습니다."
            effectChannel.send(MemoEffect.Message(message))
        }
    }

    private fun deleteMemo(memo: Memo) {
        viewModelScope.launch {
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

