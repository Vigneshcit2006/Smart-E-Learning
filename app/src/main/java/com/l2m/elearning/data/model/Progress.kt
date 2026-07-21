package com.l2m.elearning.data.model

import com.google.firebase.firestore.PropertyName

data class Progress(
    val id: String = "", // userId_courseId
    val userId: String = "",
    val courseId: String = "",
    val completedLessonIds: List<String> = emptyList(),
    val currentLessonId: String = "",
    val lastPositionMs: Long = 0L,
    val percentage: Int = 0,
    @get:PropertyName("isCompleted") @set:PropertyName("isCompleted")
    var isCompleted: Boolean = false,
    val startedAt: Long = 0L,
    val updatedAt: Long = 0L
)
