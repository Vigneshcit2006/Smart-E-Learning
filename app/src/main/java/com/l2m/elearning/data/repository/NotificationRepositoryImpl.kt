package com.l2m.elearning.data.repository

import com.l2m.elearning.data.firebase.NotificationFirestoreSource
import com.l2m.elearning.data.model.Notification
import com.l2m.elearning.domain.repository.NotificationRepository
import com.l2m.elearning.utils.Resource
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationRepositoryImpl @Inject constructor(
    private val notificationFirestoreSource: NotificationFirestoreSource
) : NotificationRepository {

    override suspend fun getForUser(userId: String): Resource<List<Notification>> = try {
        Resource.Success(notificationFirestoreSource.getForUser(userId))
    } catch (e: Exception) {
        Resource.Error(e.message ?: "Failed to load notifications", e)
    }

    override suspend fun markRead(notificationId: String) {
        runCatching { notificationFirestoreSource.markRead(notificationId) }
    }
}
