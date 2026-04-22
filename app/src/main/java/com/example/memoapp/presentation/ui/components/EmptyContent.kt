package com.example.memoapp.presentation.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.memoapp.presentation.ui.theme.MemoTheme

@Composable
fun EmptyContent(hasQuery: Boolean) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (hasQuery) "검색 결과가 없습니다." else "아직 메모가 없습니다.",
            style = MaterialTheme.typography.h6,
            color = MaterialTheme.colors.onBackground.copy(alpha = 0.64f)
        )
    }
}

@Preview(name = "No memos", showBackground = true, widthDp = 360, heightDp = 240)
@Composable
private fun EmptyContentPreview() {
    MemoTheme {
        EmptyContent(hasQuery = false)
    }
}

@Preview(name = "No search results", showBackground = true, widthDp = 360, heightDp = 240)
@Composable
private fun EmptyContentWithQueryPreview() {
    MemoTheme {
        EmptyContent(hasQuery = true)
    }
}
