package com.example.memoapp.presentation.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.memoapp.presentation.MemoViewModel

@Composable
fun MemoRoute(
    viewModel: MemoViewModel = hiltViewModel()
) {
    val uiState by viewModel.presenter.uiState.collectAsStateWithLifecycle()
    MemoContent(uiState, viewModel.presenter)
}
