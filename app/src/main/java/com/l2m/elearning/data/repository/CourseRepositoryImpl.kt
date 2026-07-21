package com.l2m.elearning.data.repository

import com.l2m.elearning.data.firebase.CategoryFirestoreSource
import com.l2m.elearning.data.firebase.CourseFirestoreSource
import com.l2m.elearning.data.firebase.ReviewFirestoreSource
import com.l2m.elearning.data.firebase.UserFirestoreSource
import com.l2m.elearning.data.local.dao.CourseDao
import com.l2m.elearning.data.local.entity.toDomain
import com.l2m.elearning.data.local.entity.toEntity
import com.l2m.elearning.data.model.Category
import com.l2m.elearning.data.model.Course
import com.l2m.elearning.data.model.Review
import com.l2m.elearning.domain.repository.CourseRepository
import com.l2m.elearning.utils.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CourseRepositoryImpl @Inject constructor(
    private val courseFirestoreSource: CourseFirestoreSource,
    private val categoryFirestoreSource: CategoryFirestoreSource,
    private val reviewFirestoreSource: ReviewFirestoreSource,
    private val userFirestoreSource: UserFirestoreSource,
    private val courseDao: CourseDao
) : CourseRepository {

    override fun observeCachedCourses(): Flow<List<Course>> =
        courseDao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun refreshCourses(): Resource<Unit> = try {
        val courses = courseFirestoreSource.getAllCourses()
        val now = System.currentTimeMillis()
        courseDao.upsertAll(courses.map { it.toEntity(now) })
        Resource.Success(Unit)
    } catch (e: Exception) {
        Resource.Error(e.message ?: "Failed to refresh courses", e)
    }

    override suspend fun getFeatured(): Resource<List<Course>> = safeCall { courseFirestoreSource.getFeatured() }

    override suspend fun getPopular(): Resource<List<Course>> = safeCall { courseFirestoreSource.getPopular() }

    override suspend fun getRecentlyAdded(): Resource<List<Course>> = safeCall { courseFirestoreSource.getRecentlyAdded() }

    override suspend fun getByCategory(categoryId: String): Resource<List<Course>> =
        safeCall { courseFirestoreSource.getByCategory(categoryId) }

    override suspend fun getCourseById(courseId: String): Resource<Course> = try {
        val cached = courseDao.getById(courseId)?.toDomain()
        val remote = courseFirestoreSource.getById(courseId)
        val course = remote ?: cached
        if (course != null) Resource.Success(course) else Resource.Error("Course not found")
    } catch (e: Exception) {
        val cached = courseDao.getById(courseId)?.toDomain()
        if (cached != null) Resource.Success(cached) else Resource.Error(e.message ?: "Failed to load course", e)
    }

    override suspend fun getCoursesByIds(ids: List<String>): Resource<List<Course>> =
        safeCall { courseFirestoreSource.getByIds(ids) }

    override suspend fun searchCourses(query: String): Resource<List<Course>> =
        safeCall { courseFirestoreSource.searchByTitle(query) }

    override suspend fun getCategories(): Resource<List<Category>> = safeCall { categoryFirestoreSource.getAll() }

    override suspend fun getReviews(courseId: String): Resource<List<Review>> =
        safeCall { reviewFirestoreSource.getForCourse(courseId) }

    override suspend fun addReview(review: Review): Resource<Unit> = try {
        reviewFirestoreSource.addReview(review)
        Resource.Success(Unit)
    } catch (e: Exception) {
        Resource.Error(e.message ?: "Failed to submit review", e)
    }

    override suspend fun enrollInCourse(userId: String, courseId: String): Resource<Unit> = try {
        userFirestoreSource.addEnrolledCourse(userId, courseId)
        courseFirestoreSource.incrementEnrolledCount(courseId)
        Resource.Success(Unit)
    } catch (e: Exception) {
        Resource.Error(e.message ?: "Failed to enroll", e)
    }

    private suspend inline fun <T> safeCall(block: () -> T): Resource<T> = try {
        Resource.Success(block())
    } catch (e: Exception) {
        Resource.Error(e.message ?: "Something went wrong", e)
    }
}
