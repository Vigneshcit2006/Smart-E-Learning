package com.l2m.elearning.data.firebase

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.l2m.elearning.data.model.Notification
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationFirestoreSource @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    private val notificationsRef get() = firestore.collection(FirestoreCollections.NOTIFICATIONS)

    suspend fun getForUser(userId: String): List<Notification> =
        notificationsRef.whereEqualTo("userId", userId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .get().await().toObjects(Notification::class.java)

    suspend fun markRead(notificationId: String) {
        notificationsRef.document(notificationId).update("isRead", true).await()
    }

    suspend fun create(notification: Notification) {
        val ref = notificationsRef.document()
        notificationsRef.document(ref.id).set(notification.copy(id = ref.id)).await()
    }
}
