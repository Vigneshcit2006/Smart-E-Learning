package com.l2m.elearning.domain.repository

import com.l2m.elearning.data.model.Lesson
import com.l2m.elearning.utils.Resource

interface LessonRepository {
    suspend fun getLessonsForCourse(courseId: String): Resource<List<Lesson>>
    suspend fun getLesson(lessonId: String): Resource<Lesson>
}
