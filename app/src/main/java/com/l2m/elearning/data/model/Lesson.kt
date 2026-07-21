package com.l2m.elearning.data.model

import com.google.firebase.firestore.PropertyName

data class Lesson(
    val id: String = "",
    val courseId: String = "",
    val title: String = "",
    val description: String = "",
    val videoUrl: String = "",
    val thumbnailUrl: String = "",
    val order: Int = 0,
    val durationSeconds: Int = 0,
    @get:PropertyName("isFreePreview") @set:PropertyName("isFreePreview")
    var isFreePreview: Boolean = false
)
