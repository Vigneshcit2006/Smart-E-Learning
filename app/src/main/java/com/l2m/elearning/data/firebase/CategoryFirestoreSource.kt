package com.l2m.elearning.data.firebase

import com.google.firebase.firestore.FirebaseFirestore
import com.l2m.elearning.data.model.Category
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CategoryFirestoreSource @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    private val categoriesRef get() = firestore.collection(FirestoreCollections.CATEGORIES)

    suspend fun getAll(): List<Category> =
        categoriesRef.get().await().toObjects(Category::class.java)
}
