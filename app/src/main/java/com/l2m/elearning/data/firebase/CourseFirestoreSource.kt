package com.l2m.elearning.data.firebase

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.l2m.elearning.data.model.Course
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CourseFirestoreSource @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    private val coursesRef get() = firestore.collection(FirestoreCollections.COURSES)

    suspend fun getAllCourses(): List<Course> =
        coursesRef.get().await().toObjects(Course::class.java)

    suspend fun getFeatured(): List<Course> =
        coursesRef.whereEqualTo("isFeatured", true).limit(10).get().await().toObjects(Course::class.java)

    suspend fun getPopular(): List<Course> =
        coursesRef.orderBy("enrolledCount", Query.Direction.DESCENDING).limit(10).get().await()
            .toObjects(Course::class.java)

    suspend fun getRecentlyAdded(): List<Course> =
        coursesRef.orderBy("createdAt", Query.Direction.DESCENDING).limit(10).get().await()
            .toObjects(Course::class.java)

    suspend fun getByCategory(categoryId: String): List<Course> =
        coursesRef.whereEqualTo("categoryId", categoryId).get().await().toObjects(Course::class.java)

    suspend fun getById(courseId: String): Course? =
        coursesRef.document(courseId).get().await().toObject(Course::class.java)

    suspend fun getByIds(courseIds: List<String>): List<Course> {
        if (courseIds.isEmpty()) return emptyList()
        // Firestore whereIn supports max 30 items per query.
        return courseIds.chunked(30).flatMap { chunk ->
            coursesRef.whereIn("id", chunk).get().await().toObjects(Course::class.java)
        }
    }

    suspend fun searchByTitle(query: String): List<Course> {
        val lower = query.lowercase()
        // Client-side filter fallback since Firestore lacks native full-text search.
        return getAllCourses().filter {
            it.title.lowercase().contains(lower) || it.instructorName.lowercase().contains(lower)
        }
    }

    suspend fun incrementEnrolledCount(courseId: String) {
        val ref = coursesRef.document(courseId)
        firestore.runTransaction { txn ->
            val snapshot = txn.get(ref)
            val current = snapshot.getLong("enrolledCount") ?: 0L
            txn.update(ref, "enrolledCount", current + 1)
        }.await()
    }
}
