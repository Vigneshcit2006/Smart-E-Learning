package com.l2m.elearning.utils

import android.text.format.DateUtils
import java.util.Locale
import java.util.concurrent.TimeUnit

fun Int.formatDuration(): String {
    val minutes = TimeUnit.SECONDS.toMinutes(this.toLong())
    val seconds = this - TimeUnit.MINUTES.toSeconds(minutes)
    return String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)
}

fun Long.formatDurationMs(): String = (this / 1000).toInt().formatDuration()

fun Long.formatRelativeTime(): String = DateUtils.getRelativeTimeSpanString(
    this, System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS
).toString()

fun Int.formatCourseDuration(): String {
    val hours = this / 60
    val mins = this % 60
    return when {
        hours > 0 && mins > 0 -> "${hours}h ${mins}m"
        hours > 0 -> "${hours}h"
        else -> "${mins}m"
    }
}
