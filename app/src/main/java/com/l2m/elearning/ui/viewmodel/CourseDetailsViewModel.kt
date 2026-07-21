package com.l2m.elearning.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.l2m.elearning.data.model.BookmarkType
import com.l2m.elearning.data.model.Course
import com.l2m.elearning.data.model.Lesson
import com.l2m.elearning.data.model.Review
import com.l2m.elearning.domain.repository.AuthRepository
import com.l2m.elearning.domain.repository.BookmarkRepository
import com.l2m.elearning.domain.repository.CourseRepository
import com.l2m.elearning.domain.repository.LessonRepository
import com.l2m.elearning.domain.repository.ProgressRepository
import com.l2m.elearning.ui.adapter.LessonUiState
import com.l2m.elearning.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CourseDetailsUiState(
    val isLoading: Boolean = true,
    val course: Course? = null,
    val lessons: List<LessonUiState> = emptyList(),
    val reviews: List<Review> = emptyList(),
    val isBookmarked: Boolean = false,
    val isEnrolled: Boolean = false,
    val progressPercentage: Int = 0,
    val error: String? = null
)

@HiltViewModel
class CourseDetailsViewModel @Inject constructor(
    private val courseRepository: CourseRepository,
    private val lessonRepository: LessonRepository,
    private val progressRepository: ProgressRepository,
    private val bookmarkRepository: BookmarkRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _state = MutableLiveData(CourseDetailsUiState())
    val state: LiveData<CourseDetailsUiState> = _state

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private var courseId: String = ""
    private var course: Course? = null
    private var rawLessons: List<Lesson> = emptyList()
    private var completedLessonIds: Set<String> = emptySet()
    private var reviews: List<Review> = emptyList()
    private var isBookmarked: Boolean = false
    private var isEnrolled: Boolean = false
    private var progressPercentage: Int = 0

    fun load(courseId: String) {
        this.courseId = courseId
        _state.value = (_state.value ?: CourseDetailsUiState()).copy(isLoading = true, error = null)

        viewModelScope.launch {
            val userId = authRepository.currentUserId

            coroutineScope {
                val courseDeferred = async { courseRepository.getCourseById(courseId) }
                val lessonsDeferred = async { lessonRepository.getLessonsForCourse(courseId) }
                val reviewsDeferred = async { courseRepository.getReviews(courseId) }
                val progressDeferred = if (userId != null) {
                    async { progressRepository.getProgress(userId, courseId) }
                } else null
                val bookmarkDeferred = if (userId != null) {
                    async { bookmarkRepository.isBookmarked(userId, courseId) }
                } else null

                val courseResult = courseDeferred.await()
                val lessonsResult = lessonsDeferred.await()
                val reviewsResult = reviewsDeferred.await()
                val progressResult = progressDeferred?.await()
                val bookmarkResult = bookmarkDeferred?.await() ?: false

                var errorMessage: String? = null

                course = (courseResult as? Resource.Success)?.data
                if (courseResult is Resource.Error) {
                    errorMessage = courseResult.message
                }

                rawLessons = (lessonsResult as? Resource.Success)?.data?.sortedBy { it.order } ?: emptyList()

                reviews = (reviewsResult as? Resource.Success)?.data?.sortedByDescending { it.createdAt } ?: emptyList()

                val progress = (progressResult as? Resource.Success)?.data
                completedLessonIds = progress?.completedLessonIds?.toSet() ?: emptySet()
                isEnrolled = progress != null
                progressPercentage = progress?.percentage ?: 0
                isBookmarked = bookmarkResult

                publish(isLoading = false, error = errorMessage)
            }
        }
    }

    private fun publish(isLoading: Boolean, error: String? = null) {
        val lessonUiStates = rawLessons.map { lesson ->
            LessonUiState(
                lesson = lesson,
                isCompleted = completedLessonIds.contains(lesson.id),
                isCurrent = false,
                isLocked = !lesson.isFreePreview && !isEnrolled
            )
        }

        _state.value = CourseDetailsUiState(
            isLoading = isLoading,
            course = course,
            lessons = lessonUiStates,
            reviews = reviews,
            isBookmarked = isBookmarked,
            isEnrolled = isEnrolled,
            progressPercentage = progressPercentage,
            error = error
        )
    }

    fun enroll() {
        val userId = authRepository.currentUserId
        if (userId == null) {
            _error.value = "Please login to enroll in this course"
            return
        }
        val id = courseId
        viewModelScope.launch {
            when (val result = courseRepository.enrollInCourse(userId, id)) {
                is Resource.Success -> {
                    isEnrolled = true
                    val progressResult = progressRepository.getProgress(userId, id)
                    val progress = (progressResult as? Resource.Success)?.data
                    completedLessonIds = progress?.completedLessonIds?.toSet() ?: emptySet()
                    progressPercentage = progress?.percentage ?: 0
                    publish(isLoading = false)
                }
                is Resource.Error -> _error.value = result.message
                Resource.Loading -> Unit
            }
        }
    }

    fun toggleBookmark() {
        val userId = authRepository.currentUserId
        val currentCourse = course
        if (userId == null) {
            _error.value = "Please login to bookmark this course"
            return
        }
        if (currentCourse == null) return

        viewModelScope.launch {
            when (
                val result = bookmarkRepository.toggleBookmark(
                    userId = userId,
                    targetId = currentCourse.id,
                    courseId = currentCourse.id,
                    type = BookmarkType.COURSE,
                    title = currentCourse.title,
                    thumbnailUrl = currentCourse.thumbnailUrl
                )
            ) {
                is Resource.Success -> {
                    isBookmarked = result.data
                    publish(isLoading = false)
                }
                is Resource.Error -> _error.value = result.message
                Resource.Loading -> Unit
            }
        }
    }

    fun submitReview(rating: Float, comment: String, reviewerName: String) {
        val userId = authRepository.currentUserId
        if (userId == null) {
            _error.value = "Please login to add a review"
            return
        }
        if (comment.isBlank()) {
            _error.value = "Please write a comment before submitting"
            return
        }
        if (rating <= 0f) {
            _error.value = "Please select a rating"
            return
        }

        val id = courseId
        viewModelScope.launch {
            val review = Review(
                id = "",
                courseId = id,
                userId = userId,
                userName = reviewerName,
                userImageUrl = "",
                rating = rating,
                comment = comment.trim(),
                createdAt = System.currentTimeMillis()
            )
            when (val result = courseRepository.addReview(review)) {
                is Resource.Success -> {
                    val reviewsResult = courseRepository.getReviews(id)
                    reviews = (reviewsResult as? Resource.Success)?.data?.sortedByDescending { it.createdAt } ?: reviews
                    val courseResult = courseRepository.getCourseById(id)
                    (courseResult as? Resource.Success)?.let { course = it.data }
                    publish(isLoading = false)
                }
                is Resource.Error -> _error.value = result.message
                Resource.Loading -> Unit
            }
        }
    }

    fun consumeError() {
        _error.value = null
    }
}
