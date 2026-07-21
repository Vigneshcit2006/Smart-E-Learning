package com.l2m.elearning.data.repository

import com.l2m.elearning.data.firebase.ProgressFirestoreSource
import com.l2m.elearning.data.local.dao.OfflineProgressDao
import com.l2m.elearning.data.local.entity.OfflineProgressEntity
import com.l2m.elearning.data.model.Progress
import com.l2m.elearning.domain.repository.ProgressRepository
import com.l2m.elearning.utils.Resource
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProgressRepositoryImpl @Inject constructor(
    private val progressFirestoreSource: ProgressFirestoreSource,
    private val offlineProgressDao: OfflineProgressDao
) : ProgressRepository {

    override suspend fun getProgress(userId: String, courseId: String): Resource<Progress?> = try {
        Resource.Success(progressFirestoreSource.getProgress(userId, courseId))
    } catch (e: Exception) {
        Resource.Error(e.message ?: "Failed to load progress", e)
    }

    override suspend fun getAllForUser(userId: String): Resource<List<Progress>> = try {
        Resource.Success(progressFirestoreSource.getAllForUser(userId))
    } catch (e: Exception) {
        Resource.Error(e.message ?: "Failed to load progress", e)
    }

    override suspend fun updateLessonProgress(
        userId: String,
        courseId: String,
        lessonId: String,
        lastPositionMs: Long,
        isLessonCompleted: Boolean,
        totalLessonsInCourse: Int
    ): Resource<Progress> {
        val now = System.currentTimeMillis()
        return try {
            val existing = progressFirestoreSource.getProgress(userId, courseId)
            val completedIds = if (isLessonCompleted) {
                ((existing?.completedLessonIds ?: emptyList()) + lessonId).distinct()
            } else {
                existing?.completedLessonIds ?: emptyList()
            }
            val percentage = if (totalLessonsInCourse > 0) {
                (completedIds.size * 100) / totalLessonsInCourse
            } else 0
            val updated = Progress(
                userId = userId,
                courseId = courseId,
                completedLessonIds = completedIds,
                currentLessonId = lessonId,
                lastPositionMs = lastPositionMs,
                percentage = percentage,
                isCompleted = percentage >= 100,
                startedAt = existing?.startedAt ?: now,
                updatedAt = now
            )
            progressFirestoreSource.upsertProgress(updated)
            Resource.Success(updated)
        } catch (e: Exception) {
            // Queue for later sync when offline.
            offlineProgressDao.insert(
                OfflineProgressEntity(
                    userId = userId, courseId = courseId, lessonId = lessonId,
                    lastPositionMs = lastPositionMs, isCompleted = isLessonCompleted, recordedAt = now
                )
            )
            Resource.Error(e.message ?: "Progress saved offline, will sync later", e)
        }
    }

    override suspend fun syncOfflineProgress() {
        val pending = offlineProgressDao.getUnsynced()
        for (entry in pending) {
            try {
                val existing = progressFirestoreSource.getProgress(entry.userId, entry.courseId)
                val completedIds = if (entry.isCompleted) {
                    ((existing?.completedLessonIds ?: emptyList()) + entry.lessonId).distinct()
                } else {
                    existing?.completedLessonIds ?: emptyList()
                }
                val updated = Progress(
                    userId = entry.userId,
                    courseId = entry.courseId,
                    completedLessonIds = completedIds,
                    currentLessonId = entry.lessonId,
                    lastPositionMs = entry.lastPositionMs,
                    percentage = existing?.percentage ?: 0,
                    isCompleted = existing?.isCompleted ?: false,
                    startedAt = existing?.startedAt ?: entry.recordedAt,
                    updatedAt = entry.recordedAt
                )
                progressFirestoreSource.upsertProgress(updated)
                offlineProgressDao.markSynced(entry.id)
            } catch (_: Exception) {
                // Leave unsynced; will retry on next sync pass.
            }
        }
        offlineProgressDao.clearSynced()
    }
}
