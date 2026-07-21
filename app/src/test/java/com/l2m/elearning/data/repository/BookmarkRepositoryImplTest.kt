package com.l2m.elearning.data.repository

import com.l2m.elearning.data.local.dao.BookmarkDao
import com.l2m.elearning.data.local.entity.BookmarkEntity
import com.l2m.elearning.data.model.BookmarkType
import com.l2m.elearning.utils.Resource
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class BookmarkRepositoryImplTest {

    private lateinit var bookmarkDao: BookmarkDao
    private lateinit var repository: BookmarkRepositoryImpl

    @Before
    fun setUp() {
        bookmarkDao = mock()
        repository = BookmarkRepositoryImpl(bookmarkDao)
    }

    @Test
    fun `toggleBookmark inserts a new bookmark when none exists`() = runBlocking {
        whenever(bookmarkDao.find("user_1", "course_1")).thenReturn(null)

        val result = repository.toggleBookmark(
            userId = "user_1",
            targetId = "course_1",
            courseId = "course_1",
            type = BookmarkType.COURSE,
            title = "Android Bootcamp",
            thumbnailUrl = "https://example.com/thumb.jpg"
        )

        assertEquals(Resource.Success(true), result)
        verify(bookmarkDao).insert(org.mockito.kotlin.any())
    }

    @Test
    fun `toggleBookmark removes an existing bookmark`() = runBlocking {
        val existing = BookmarkEntity(
            id = "user_1_course_1", userId = "user_1", targetId = "course_1", courseId = "course_1",
            type = BookmarkType.COURSE.name, title = "Android Bootcamp", thumbnailUrl = "", createdAt = 0L
        )
        whenever(bookmarkDao.find("user_1", "course_1")).thenReturn(existing)

        val result = repository.toggleBookmark(
            userId = "user_1",
            targetId = "course_1",
            courseId = "course_1",
            type = BookmarkType.COURSE,
            title = "Android Bootcamp",
            thumbnailUrl = ""
        )

        assertEquals(Resource.Success(false), result)
        verify(bookmarkDao).deleteById(existing.id)
    }

    @Test
    fun `isBookmarked reflects whether a matching row exists`() = runBlocking {
        whenever(bookmarkDao.find("user_1", "course_2")).thenReturn(null)

        val bookmarked = repository.isBookmarked("user_1", "course_2")

        assertEquals(false, bookmarked)
    }
}
