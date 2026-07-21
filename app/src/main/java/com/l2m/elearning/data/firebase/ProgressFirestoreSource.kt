package com.l2m.elearning.data.firebase

import com.google.firebase.firestore.FirebaseFirestore
import com.l2m.elearning.data.model.Progress
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProgressFirestoreSource @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    private val progressRef get() = firestore.collection(FirestoreCollections.PROGRESS)

    private fun docId(userId: String, courseId: String) = "${userId}_$courseId"

    suspend fun getProgress(userId: String, courseId: String): Progress? =
        progressRef.document(docId(userId, courseId)).get().await().toObject(Progress::class.java)

    suspend fun getAllForUser(userId: String): List<Progress> =
        progressRef.whereEqualTo("userId", userId).get().await().toObjects(Progress::class.java)

    suspend fun upsertProgress(progress: Progress) {
        val id = docId(progress.userId, progress.courseId)
        progressRef.document(id).set(progress.copy(id = id)).await()
    }
}
