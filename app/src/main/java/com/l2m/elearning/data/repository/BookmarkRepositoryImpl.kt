package com.l2m.elearning.data.repository

import com.l2m.elearning.data.local.dao.BookmarkDao
import com.l2m.elearning.data.local.entity.toDomain
import com.l2m.elearning.data.local.entity.toEntity
import com.l2m.elearning.data.model.Bookmark
import com.l2m.elearning.data.model.BookmarkType
import com.l2m.elearning.domain.repository.BookmarkRepository
import com.l2m.elearning.utils.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BookmarkRepositoryImpl @Inject constructor(
    private val bookmarkDao: BookmarkDao
) : BookmarkRepository {

    override fun observeBookmarks(userId: String): Flow<List<Bookmark>> =
        bookmarkDao.observeAll(userId).map { list -> list.map { it.toDomain() } }

    override suspend fun isBookmarked(userId: String, targetId: String): Boolean =
        bookmarkDao.find(userId, targetId) != null

    override suspend fun toggleBookmark(
        userId: String,
        targetId: String,
        courseId: String,
        type: BookmarkType,
        title: String,
        thumbnailUrl: String
    ): Resource<Boolean> = try {
        val existing = bookmarkDao.find(userId, targetId)
        if (existing != null) {
            bookmarkDao.deleteById(existing.id)
            Resource.Success(false)
        } else {
            val bookmark = Bookmark(
                id = "${userId}_$targetId",
                userId = userId,
                targetId = targetId,
                courseId = courseId,
                type = type,
                title = title,
                thumbnailUrl = thumbnailUrl,
                createdAt = System.currentTimeMillis()
            )
            bookmarkDao.insert(bookmark.toEntity())
            Resource.Success(true)
        }
    } catch (e: Exception) {
        Resource.Error(e.message ?: "Failed to update bookmark", e)
    }
}
