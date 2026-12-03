package com.example.memoapp.presentation.ui.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

internal actual fun formatDate(timestamp: Long): String {
    return SimpleDateFormat("yyyy.MM.dd HH:mm", Locale.getDefault()).format(Date(timestamp))
}
