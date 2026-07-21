package com.l2m.elearning.domain.repository

import com.l2m.elearning.data.model.Bookmark
import com.l2m.elearning.data.model.BookmarkType
import com.l2m.elearning.utils.Resource
import kotlinx.coroutines.flow.Flow

interface BookmarkRepository {
    fun observeBookmarks(userId: String): Flow<List<Bookmark>>
    suspend fun isBookmarked(userId: String, targetId: String): Boolean
    suspend fun toggleBookmark(
        userId: String,
        targetId: String,
        courseId: String,
        type: BookmarkType,
        title: String,
        thumbnailUrl: String
    ): Resource<Boolean> // returns new bookmarked state
}
