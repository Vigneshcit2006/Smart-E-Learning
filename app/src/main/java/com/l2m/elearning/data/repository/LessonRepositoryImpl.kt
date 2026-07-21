package com.l2m.elearning.data.repository

import com.l2m.elearning.data.firebase.LessonFirestoreSource
import com.l2m.elearning.data.model.Lesson
import com.l2m.elearning.domain.repository.LessonRepository
import com.l2m.elearning.utils.Resource
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LessonRepositoryImpl @Inject constructor(
    private val lessonFirestoreSource: LessonFirestoreSource
) : LessonRepository {

    override suspend fun getLessonsForCourse(courseId: String): Resource<List<Lesson>> = try {
        Resource.Success(lessonFirestoreSource.getLessonsForCourse(courseId))
    } catch (e: Exception) {
        Resource.Error(e.message ?: "Failed to load lessons", e)
    }

    override suspend fun getLesson(lessonId: String): Resource<Lesson> = try {
        val lesson = lessonFirestoreSource.getLesson(lessonId)
        if (lesson != null) Resource.Success(lesson) else Resource.Error("Lesson not found")
    } catch (e: Exception) {
        Resource.Error(e.message ?: "Failed to load lesson", e)
    }
}
