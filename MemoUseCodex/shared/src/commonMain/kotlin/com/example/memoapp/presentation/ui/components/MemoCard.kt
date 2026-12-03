package com.example.memoapp.presentation.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.Card
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Star
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.memoapp.domain.model.Memo
import com.example.memoapp.presentation.ui.theme.MemoTheme
import com.example.memoapp.presentation.ui.util.formatDate

@Composable
fun MemoCard(
    memo: Memo,
    onEdit: () -> Unit,
    onTogglePinned: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = 2.dp,
        backgroundColor = if (memo.isPinned) Color(0xFFFFFBEC) else MaterialTheme.colors.surface
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.Top) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = memo.displayTitle,
                        modifier = Modifier.testTag("memoTitleLabel"),
                        style = MaterialTheme.typography.h6,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = formatDate(memo.updatedAt),
                        style = MaterialTheme.typography.caption,
                        color = MaterialTheme.colors.onSurface.copy(alpha = 0.58f)
                    )
                }
                IconButton(onClick = onTogglePinned, modifier = Modifier.size(40.dp)) {
                    Icon(
                        Icons.Default.Star,
                        contentDescription = if (memo.isPinned) "고정 해제" else "고정",
                        tint = if (memo.isPinned) Color(0xFFC78600) else MaterialTheme.colors.onSurface.copy(alpha = 0.38f)
                    )
                }
            }

            if (memo.content.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = memo.content,
                    style = MaterialTheme.typography.body1,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                IconButton(onClick = onEdit, modifier = Modifier.size(40.dp).testTag("editMemo-${memo.title}")) {
                    Icon(Icons.Default.Edit, contentDescription = "수정")
                }
                Spacer(modifier = Modifier.width(4.dp))
                IconButton(onClick = onDelete, modifier = Modifier.size(40.dp)) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "삭제",
                        tint = MaterialTheme.colors.secondary
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun MemoCardPreview() {
    MemoTheme {
        MemoCard(
            memo = Memo(
                id = "preview-memo",
                title = "제품 아이디어 정리",
                content = "검색 필터, 고정 메모, 빠른 편집 동선을 다음 릴리스 후보로 검토합니다.",
                isPinned = true,
                createdAt = 1_776_774_000_000L,
                updatedAt = 1_776_777_600_000L
            ),
            onEdit = {},
            onTogglePinned = {},
            onDelete = {}
        )
    }
}
