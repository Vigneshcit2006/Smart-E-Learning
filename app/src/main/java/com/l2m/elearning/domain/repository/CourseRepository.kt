package com.l2m.elearning.domain.repository

import com.l2m.elearning.data.model.Category
import com.l2m.elearning.data.model.Course
import com.l2m.elearning.data.model.Review
import com.l2m.elearning.utils.Resource
import kotlinx.coroutines.flow.Flow

interface CourseRepository {
    fun observeCachedCourses(): Flow<List<Course>>
    suspend fun refreshCourses(): Resource<Unit>
    suspend fun getFeatured(): Resource<List<Course>>
    suspend fun getPopular(): Resource<List<Course>>
    suspend fun getRecentlyAdded(): Resource<List<Course>>
    suspend fun getByCategory(categoryId: String): Resource<List<Course>>
    suspend fun getCourseById(courseId: String): Resource<Course>
    suspend fun getCoursesByIds(ids: List<String>): Resource<List<Course>>
    suspend fun searchCourses(query: String): Resource<List<Course>>
    suspend fun getCategories(): Resource<List<Category>>
    suspend fun getReviews(courseId: String): Resource<List<Review>>
    suspend fun addReview(review: Review): Resource<Unit>
    suspend fun enrollInCourse(userId: String, courseId: String): Resource<Unit>
}
