package com.l2m.elearning.domain.repository

import com.l2m.elearning.data.model.Notification
import com.l2m.elearning.utils.Resource

interface NotificationRepository {
    suspend fun getForUser(userId: String): Resource<List<Notification>>
    suspend fun markRead(notificationId: String)
}
