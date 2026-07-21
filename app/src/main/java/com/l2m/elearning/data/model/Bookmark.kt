package com.l2m.elearning.data.model

enum class BookmarkType { COURSE, LESSON }

data class Bookmark(
    val id: String = "",
    val userId: String = "",
    val targetId: String = "", // courseId or lessonId
    val courseId: String = "",
    val type: BookmarkType = BookmarkType.COURSE,
    val title: String = "",
    val thumbnailUrl: String = "",
    val createdAt: Long = 0L
)
