package com.l2m.elearning.data.firebase

import com.google.firebase.firestore.FirebaseFirestore
import com.l2m.elearning.data.model.User
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserFirestoreSource @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    private val usersRef get() = firestore.collection(FirestoreCollections.USERS)

    suspend fun createUser(user: User) {
        usersRef.document(user.uid).set(user.toMap()).await()
    }

    suspend fun getUser(uid: String): User? =
        usersRef.document(uid).get().await().toObject(User::class.java)

    suspend fun updateUser(uid: String, fields: Map<String, Any?>) {
        usersRef.document(uid).update(fields).await()
    }

    suspend fun updateFcmToken(uid: String, token: String) {
        usersRef.document(uid).update("fcmToken", token).await()
    }

    suspend fun addEnrolledCourse(uid: String, courseId: String) {
        val user = getUser(uid) ?: return
        val updated = (user.enrolledCourseIds + courseId).distinct()
        usersRef.document(uid).update("enrolledCourseIds", updated).await()
    }
}
