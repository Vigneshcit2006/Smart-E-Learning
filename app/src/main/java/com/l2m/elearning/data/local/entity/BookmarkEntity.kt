package com.l2m.elearning.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.l2m.elearning.data.model.Bookmark
import com.l2m.elearning.data.model.BookmarkType

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val targetId: String,
    val courseId: String,
    val type: String,
    val title: String,
    val thumbnailUrl: String,
    val createdAt: Long
)

fun BookmarkEntity.toDomain() = Bookmark(
    id = id, userId = userId, targetId = targetId, courseId = courseId,
    type = BookmarkType.valueOf(type), title = title, thumbnailUrl = thumbnailUrl, createdAt = createdAt
)

fun Bookmark.toEntity() = BookmarkEntity(
    id = id, userId = userId, targetId = targetId, courseId = courseId,
    type = type.name, title = title, thumbnailUrl = thumbnailUrl, createdAt = createdAt
)
