package com.l2m.elearning.domain.repository

import com.l2m.elearning.data.model.Progress
import com.l2m.elearning.utils.Resource

interface ProgressRepository {
    suspend fun getProgress(userId: String, courseId: String): Resource<Progress?>
    suspend fun getAllForUser(userId: String): Resource<List<Progress>>
    suspend fun updateLessonProgress(
        userId: String,
        courseId: String,
        lessonId: String,
        lastPositionMs: Long,
        isLessonCompleted: Boolean,
        totalLessonsInCourse: Int
    ): Resource<Progress>

    suspend fun syncOfflineProgress()
}
