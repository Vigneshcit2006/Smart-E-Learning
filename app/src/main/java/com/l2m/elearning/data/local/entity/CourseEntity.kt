package com.l2m.elearning.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.l2m.elearning.data.model.Course

@Entity(tableName = "cached_courses")
data class CourseEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val thumbnailUrl: String,
    val instructorId: String,
    val instructorName: String,
    val instructorImageUrl: String,
    val categoryId: String,
    val categoryName: String,
    val level: String,
    val price: Double,
    val isFree: Boolean,
    val rating: Double,
    val ratingCount: Int,
    val enrolledCount: Int,
    val totalLessons: Int,
    val durationMinutes: Int,
    val isFeatured: Boolean,
    val isPopular: Boolean,
    val previewVideoUrl: String,
    val createdAt: Long,
    val updatedAt: Long,
    val cachedAt: Long
)

fun CourseEntity.toDomain() = Course(
    id = id, title = title, description = description, thumbnailUrl = thumbnailUrl,
    instructorId = instructorId, instructorName = instructorName, instructorImageUrl = instructorImageUrl,
    categoryId = categoryId, categoryName = categoryName, level = level, price = price, isFree = isFree,
    rating = rating, ratingCount = ratingCount, enrolledCount = enrolledCount, totalLessons = totalLessons,
    durationMinutes = durationMinutes, isFeatured = isFeatured, isPopular = isPopular,
    previewVideoUrl = previewVideoUrl, createdAt = createdAt, updatedAt = updatedAt
)

fun Course.toEntity(cachedAt: Long) = CourseEntity(
    id = id, title = title, description = description, thumbnailUrl = thumbnailUrl,
    instructorId = instructorId, instructorName = instructorName, instructorImageUrl = instructorImageUrl,
    categoryId = categoryId, categoryName = categoryName, level = level, price = price, isFree = isFree,
    rating = rating, ratingCount = ratingCount, enrolledCount = enrolledCount, totalLessons = totalLessons,
    durationMinutes = durationMinutes, isFeatured = isFeatured, isPopular = isPopular,
    previewVideoUrl = previewVideoUrl, createdAt = createdAt, updatedAt = updatedAt, cachedAt = cachedAt
)
