package com.example.memoapp.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.memoapp.domain.usecase.MemoUseCases
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class MemoViewModel @Inject constructor(useCases: MemoUseCases) : ViewModel() {
    val presenter = MemoPresenter(viewModelScope, useCases)
}
