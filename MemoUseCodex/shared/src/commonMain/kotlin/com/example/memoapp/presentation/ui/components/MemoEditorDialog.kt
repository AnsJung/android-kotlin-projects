package com.example.memoapp.presentation.ui.components

import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material.AlertDialog
import androidx.compose.material.Icon
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.memoapp.presentation.mvi.MemoEditorState
import com.example.memoapp.presentation.ui.theme.MemoTheme

@Composable
fun MemoEditorDialog(
    editor: MemoEditorState,
    onDismiss: () -> Unit,
    onSave: (title: String, content: String) -> Unit
) {
    val title = rememberTextFieldState(editor.title)
    val content = rememberTextFieldState(editor.content)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (editor.id == null) "새 메모" else "메모 수정") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    state = title,
                    modifier = Modifier.fillMaxWidth().testTag("memoTitle"),
                    lineLimits = TextFieldLineLimits.SingleLine,
                    label = { Text("제목") }
                )
                OutlinedTextField(
                    state = content,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    label = { Text("내용") }
                )
            }
        },
        confirmButton = {
            TextButton(
                modifier = Modifier.testTag("saveMemo"),
                onClick = { onSave(title.text.toString(), content.text.toString()) },
                enabled = title.text.isNotBlank() || content.text.isNotBlank()
            ) {
                Icon(Icons.Default.Check, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("저장")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Icon(Icons.Default.Close, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("취소")
            }
        }
    )
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun MemoEditorDialogPreview() {
    MemoTheme {
        MemoEditorDialog(
            editor = MemoEditorState(
                id = "preview-memo",
                title = "주간 회고",
                content = "이번 주에 진행한 작업과 다음 액션 아이템을 정리합니다.",
                isPinned = true,
                createdAt = 1_776_774_000_000L
            ),
            onDismiss = {},
            onSave = { _, _ -> }
        )
    }
}
