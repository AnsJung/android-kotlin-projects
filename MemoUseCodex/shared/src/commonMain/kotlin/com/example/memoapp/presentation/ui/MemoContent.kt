package com.example.memoapp.presentation.ui

import androidx.compose.material.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import com.example.memoapp.presentation.MemoPresenter
import com.example.memoapp.presentation.mvi.MemoEffect
import com.example.memoapp.presentation.mvi.MemoUiState
import kotlinx.coroutines.flow.collectLatest

@Composable
fun MemoContent(uiState: MemoUiState, presenter: MemoPresenter) {
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(presenter) {
        presenter.effects.collectLatest { effect ->
            when (effect) {
                is MemoEffect.Message -> snackbar.showSnackbar(effect.text)
            }
        }
    }
    MemoScreen(uiState, snackbar, presenter::onIntent)
}
