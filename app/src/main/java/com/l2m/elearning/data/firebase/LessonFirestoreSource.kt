package com.l2m.elearning.data.firebase

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.l2m.elearning.data.model.Lesson
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LessonFirestoreSource @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    private val lessonsRef get() = firestore.collection(FirestoreCollections.LESSONS)

    suspend fun getLessonsForCourse(courseId: String): List<Lesson> =
        lessonsRef.whereEqualTo("courseId", courseId)
            .orderBy("order", Query.Direction.ASCENDING)
            .get().await().toObjects(Lesson::class.java)

    suspend fun getLesson(lessonId: String): Lesson? =
        lessonsRef.document(lessonId).get().await().toObject(Lesson::class.java)
}
