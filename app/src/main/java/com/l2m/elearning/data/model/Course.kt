package com.l2m.elearning.data.model

import com.google.firebase.firestore.PropertyName

data class Course(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val thumbnailUrl: String = "",
    val instructorId: String = "",
    val instructorName: String = "",
    val instructorImageUrl: String = "",
    val categoryId: String = "",
    val categoryName: String = "",
    val level: String = "Beginner", // Beginner, Intermediate, Advanced
    val price: Double = 0.0,
    // Firestore's reflection mapper strips a leading "is" from Kotlin's compiled getter
    // (isFree() -> "free"), so without this annotation it can never match a document field
    // literally named "isFree" and would silently leave this at its default value.
    @get:PropertyName("isFree") @set:PropertyName("isFree")
    var isFree: Boolean = true,
    val rating: Double = 0.0,
    val ratingCount: Int = 0,
    val enrolledCount: Int = 0,
    val totalLessons: Int = 0,
    val durationMinutes: Int = 0,
    @get:PropertyName("isFeatured") @set:PropertyName("isFeatured")
    var isFeatured: Boolean = false,
    @get:PropertyName("isPopular") @set:PropertyName("isPopular")
    var isPopular: Boolean = false,
    val tags: List<String> = emptyList(),
    val previewVideoUrl: String = "",
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L
)
