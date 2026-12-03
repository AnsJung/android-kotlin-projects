package com.example.memoapp.presentation.ui.util

import platform.Foundation.NSDate
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSLocale
import platform.Foundation.currentLocale
import platform.Foundation.dateWithTimeIntervalSince1970

internal actual fun formatDate(timestamp: Long): String {
    val formatter = NSDateFormatter()
    formatter.locale = NSLocale.currentLocale
    formatter.dateFormat = "yyyy.MM.dd HH:mm"
    return formatter.stringFromDate(NSDate.dateWithTimeIntervalSince1970(timestamp / 1000.0))
}
