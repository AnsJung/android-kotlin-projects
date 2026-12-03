package com.example.memoapp

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.ComposeUIViewController
import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.example.memoapp.data.local.MemoDatabase
import com.example.memoapp.data.local.MemoDatabaseConstructor
import com.example.memoapp.data.repository.RoomMemoRepository
import com.example.memoapp.domain.usecase.MemoUseCases
import com.example.memoapp.presentation.MemoPresenter
import com.example.memoapp.presentation.ui.MemoContent
import com.example.memoapp.presentation.ui.theme.MemoTheme
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask
import platform.UIKit.UIViewController

@OptIn(ExperimentalForeignApi::class)
private val database by lazy {
    val directory = NSFileManager.defaultManager.URLForDirectory(
        NSApplicationSupportDirectory, NSUserDomainMask, null, true, null
    )
    val path = requireNotNull(directory?.path) + "/memo.db"
    Room.databaseBuilder<MemoDatabase>(path, factory = MemoDatabaseConstructor::initialize)
        .setDriver(BundledSQLiteDriver())
        .build()
}

fun memoViewController(): UIViewController = ComposeUIViewController {
    val scope = rememberCoroutineScope()
    val presenter = remember(scope) {
        MemoPresenter(scope, MemoUseCases(RoomMemoRepository(database.memoDao())))
    }
    val state by presenter.uiState.collectAsState()
    MemoTheme {
        Box(Modifier.safeContentPadding()) {
            MemoContent(state, presenter)
        }
    }
}
