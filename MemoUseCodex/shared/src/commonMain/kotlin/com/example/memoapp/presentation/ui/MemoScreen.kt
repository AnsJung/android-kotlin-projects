package com.example.memoapp.presentation.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.FloatingActionButton
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Scaffold
import androidx.compose.material.SnackbarHost
import androidx.compose.material.SnackbarHostState
import androidx.compose.material.Text
import androidx.compose.material.TopAppBar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.memoapp.domain.model.Memo
import com.example.memoapp.presentation.mvi.MemoIntent
import com.example.memoapp.presentation.mvi.MemoUiState
import com.example.memoapp.presentation.ui.components.EmptyContent
import com.example.memoapp.presentation.ui.components.LoadingContent
import com.example.memoapp.presentation.ui.components.MemoCard
import com.example.memoapp.presentation.ui.components.MemoEditorDialog
import com.example.memoapp.presentation.ui.components.SearchBar

@Composable
fun MemoScreen(
    uiState: MemoUiState,
    snackbarHostState: SnackbarHostState,
    onIntent: (MemoIntent) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Memo") },
                backgroundColor = MaterialTheme.colors.background,
                elevation = 0.dp
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                modifier = Modifier.testTag("newMemo"),
                onClick = { onIntent(MemoIntent.NewMemoClicked) },
                backgroundColor = MaterialTheme.colors.primary,
                contentColor = MaterialTheme.colors.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = "새 메모")
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        backgroundColor = MaterialTheme.colors.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            SearchBar(
                query = uiState.query,
                onQueryChanged = { onIntent(MemoIntent.QueryChanged(it)) },
                onClearClicked = { onIntent(MemoIntent.QueryChanged("")) }
            )

            when {
                uiState.isLoading -> LoadingContent()
                uiState.isEmpty -> EmptyContent(hasQuery = uiState.query.isNotBlank())
                else -> MemoList(
                    memos = uiState.memos,
                    onEdit = { onIntent(MemoIntent.EditMemoClicked(it)) },
                    onTogglePinned = { onIntent(MemoIntent.TogglePinnedClicked(it)) },
                    onDelete = { onIntent(MemoIntent.DeleteMemoClicked(it)) }
                )
            }
        }

        uiState.editor?.let { editor ->
            MemoEditorDialog(
                editor = editor,
                onTitleChanged = { onIntent(MemoIntent.EditorTitleChanged(it)) },
                onContentChanged = { onIntent(MemoIntent.EditorContentChanged(it)) },
                onDismiss = { onIntent(MemoIntent.DismissEditor) },
                onSave = { onIntent(MemoIntent.SaveMemoClicked) }
            )
        }
    }
}

@Composable
private fun MemoList(
    memos: List<Memo>,
    onEdit: (Memo) -> Unit,
    onTogglePinned: (Memo) -> Unit,
    onDelete: (Memo) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, top = 8.dp, end = 20.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(memos, key = { it.id }) { memo ->
            MemoCard(
                memo = memo,
                onEdit = { onEdit(memo) },
                onTogglePinned = { onTogglePinned(memo) },
                onDelete = { onDelete(memo) }
            )
        }
    }
}
