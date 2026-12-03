package com.example.memoapp.presentation.ui

import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import com.example.memoapp.MainActivity
import java.util.UUID
import org.junit.Rule
import org.junit.Test

class SharedMemoScreenTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun blankEditorCannotSaveAndCancelReturnsToList() {
        compose.onNodeWithContentDescription("새 메모").performClick()
        compose.onNodeWithText("내용").performTextInput("   ")
        compose.onNodeWithText("저장").assertIsNotEnabled()
        compose.onNodeWithText("취소").performClick()
        compose.onNodeWithText("저장").assertDoesNotExist()
    }

    @Test
    fun createSearchEditPinAndDeleteThroughAndroidRoute() {
        val title = "UI-${UUID.randomUUID()}"
        val body = "본문-$title"

        compose.onNodeWithContentDescription("새 메모").performClick()
        compose.onNodeWithText("제목").performTextInput(title)
        compose.onNodeWithText("내용").performTextInput(body)
        compose.onNodeWithText("저장").performClick()
        awaitText(title)

        val search = compose.onNode(hasSetTextAction())
        search.performTextInput("$title-missing")
        awaitText("검색 결과가 없습니다.")
        search.performTextReplacement(body)
        awaitText(title)

        compose.onNodeWithContentDescription("수정").performClick()
        compose.onNodeWithText("제목").performTextReplacement("수정-$title")
        compose.onNodeWithText("저장").performClick()
        awaitText("수정-$title")
        compose.onNodeWithContentDescription("고정").performClick()
        compose.waitUntil(5_000) {
            compose.onAllNodes(hasContentDescription("고정 해제"))
                .fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithContentDescription("삭제").performClick()
        awaitText("검색 결과가 없습니다.")
    }

    private fun awaitText(value: String) {
        compose.waitUntil(5_000) {
            compose.onAllNodes(hasText(value)).fetchSemanticsNodes().isNotEmpty()
        }
    }
}
