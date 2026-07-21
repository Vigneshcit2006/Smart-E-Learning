package com.l2m.elearning.data.model

data class Review(
    val id: String = "",
    val courseId: String = "",
    val userId: String = "",
    val userName: String = "",
    val userImageUrl: String = "",
    val rating: Float = 0f,
    val comment: String = "",
    val createdAt: Long = 0L
)
