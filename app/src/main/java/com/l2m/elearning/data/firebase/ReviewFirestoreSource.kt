package com.l2m.elearning.data.firebase

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.l2m.elearning.data.model.Review
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReviewFirestoreSource @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    private val reviewsRef get() = firestore.collection(FirestoreCollections.REVIEWS)
    private val coursesRef get() = firestore.collection(FirestoreCollections.COURSES)

    suspend fun getForCourse(courseId: String): List<Review> =
        reviewsRef.whereEqualTo("courseId", courseId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .get().await().toObjects(Review::class.java)

    suspend fun addReview(review: Review) {
        val ref = reviewsRef.document()
        val saved = review.copy(id = ref.id)
        ref.set(saved).await()
        recalculateRating(review.courseId)
    }

    private suspend fun recalculateRating(courseId: String) {
        val reviews = getForCourse(courseId)
        if (reviews.isEmpty()) return
        val avg = reviews.map { it.rating }.average()
        coursesRef.document(courseId).update(
            mapOf("rating" to avg, "ratingCount" to reviews.size)
        ).await()
    }
}
