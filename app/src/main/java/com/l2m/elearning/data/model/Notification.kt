package com.l2m.elearning.data.model

import com.google.firebase.firestore.PropertyName

enum class NotificationType { NEW_COURSE, ASSIGNMENT_REMINDER, COURSE_UPDATE, ANNOUNCEMENT }

data class Notification(
    val id: String = "",
    val userId: String = "",
    val title: String = "",
    val message: String = "",
    val type: NotificationType = NotificationType.ANNOUNCEMENT,
    val relatedCourseId: String = "",
    @get:PropertyName("isRead") @set:PropertyName("isRead")
    var isRead: Boolean = false,
    val createdAt: Long = 0L
)
