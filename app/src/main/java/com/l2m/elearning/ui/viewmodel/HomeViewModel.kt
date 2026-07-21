package com.l2m.elearning.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.l2m.elearning.data.model.Bookmark
import com.l2m.elearning.data.model.BookmarkType
import com.l2m.elearning.data.model.Category
import com.l2m.elearning.data.model.Course
import com.l2m.elearning.domain.repository.AuthRepository
import com.l2m.elearning.domain.repository.BookmarkRepository
import com.l2m.elearning.domain.repository.CourseRepository
import com.l2m.elearning.domain.repository.ProgressRepository
import com.l2m.elearning.ui.adapter.CourseUiState
import com.l2m.elearning.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val isLoading: Boolean,
    val featured: List<CourseUiState> = emptyList(),
    val popular: List<CourseUiState> = emptyList(),
    val recentlyAdded: List<CourseUiState> = emptyList(),
    val continueLearning: List<CourseUiState> = emptyList(),
    val categories: List<Category> = emptyList(),
    val error: String? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val courseRepository: CourseRepository,
    private val progressRepository: ProgressRepository,
    private val bookmarkRepository: BookmarkRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    // Raw fetched course lists (without bookmark state applied yet)
    private var featuredCourses: List<Course> = emptyList()
    private var popularCourses: List<Course> = emptyList()
    private var recentlyAddedCourses: List<Course> = emptyList()
    private var continueLearningCourses: List<Course> = emptyList()
    private var continueLearningProgress: Map<String, Int> = emptyMap()

    private val bookmarkedIds = MutableLiveData<Set<String>>(emptySet())

    private val _homeState = MediatorLiveData<HomeUiState>().apply {
        value = HomeUiState(isLoading = true)
    }
    val homeState: LiveData<HomeUiState> = _homeState

    private var bookmarksLiveData: LiveData<List<Bookmark>>? = null

    init {
        loadHome()
    }

    fun loadHome() {
        _homeState.value = (_homeState.value ?: HomeUiState(isLoading = true)).copy(isLoading = true, error = null)

        viewModelScope.launch {
            // Populate the local cache from the remote source first.
            courseRepository.refreshCourses()

            val userId = authRepository.currentUserId

            val featuredResult = courseRepository.getFeatured()
            val popularResult = courseRepository.getPopular()
            val recentResult = courseRepository.getRecentlyAdded()
            val categoriesResult = courseRepository.getCategories()

            var errorMessage: String? = null

            featuredCourses = (featuredResult as? Resource.Success)?.data ?: run {
                if (featuredResult is Resource.Error) errorMessage = featuredResult.message
                emptyList()
            }
            popularCourses = (popularResult as? Resource.Success)?.data ?: run {
                if (popularResult is Resource.Error) errorMessage = errorMessage ?: popularResult.message
                emptyList()
            }
            recentlyAddedCourses = (recentResult as? Resource.Success)?.data ?: run {
                if (recentResult is Resource.Error) errorMessage = errorMessage ?: recentResult.message
                emptyList()
            }
            val categories = (categoriesResult as? Resource.Success)?.data ?: run {
                if (categoriesResult is Resource.Error) errorMessage = errorMessage ?: categoriesResult.message
                emptyList()
            }

            if (userId != null) {
                loadContinueLearning(userId)
                observeBookmarksFor(userId)
            } else {
                continueLearningCourses = emptyList()
                continueLearningProgress = emptyMap()
                bookmarkedIds.value = emptySet()
            }

            publishState(categories = categories, isLoading = false, error = errorMessage)
        }
    }

    private suspend fun loadContinueLearning(userId: String) {
        when (val progressResult = progressRepository.getAllForUser(userId)) {
            is Resource.Success -> {
                val inProgress = progressResult.data.filter { !it.isCompleted && it.percentage > 0 }
                val courseIds = inProgress.map { it.courseId }
                if (courseIds.isEmpty()) {
                    continueLearningCourses = emptyList()
                    continueLearningProgress = emptyMap()
                } else {
                    val coursesResult = courseRepository.getCoursesByIds(courseIds)
                    val courses = (coursesResult as? Resource.Success)?.data ?: emptyList()
                    continueLearningCourses = courses
                    continueLearningProgress = inProgress.associate { it.courseId to it.percentage }
                }
            }
            is Resource.Error -> {
                continueLearningCourses = emptyList()
                continueLearningProgress = emptyMap()
            }
            Resource.Loading -> Unit
        }
    }

    private fun observeBookmarksFor(userId: String) {
        bookmarksLiveData?.let { _homeState.removeSource(it) }
        val liveData = bookmarkRepository.observeBookmarks(userId).asLiveData()
        bookmarksLiveData = liveData
        _homeState.addSource(liveData) { bookmarks ->
            bookmarkedIds.value = bookmarks.map { it.targetId }.toSet()
            publishState(categories = _homeState.value?.categories ?: emptyList(), isLoading = false)
        }
    }

    private fun publishState(categories: List<Category>, isLoading: Boolean, error: String? = null) {
        val bookmarks = bookmarkedIds.value ?: emptySet()

        _homeState.value = HomeUiState(
            isLoading = isLoading,
            featured = featuredCourses.map { toUiState(it, bookmarks) },
            popular = popularCourses.map { toUiState(it, bookmarks) },
            recentlyAdded = recentlyAddedCourses.map { toUiState(it, bookmarks) },
            continueLearning = continueLearningCourses.map {
                toUiState(it, bookmarks, continueLearningProgress[it.id])
            },
            categories = categories,
            error = error
        )
    }

    private fun toUiState(course: Course, bookmarks: Set<String>, progress: Int? = null) = CourseUiState(
        course = course,
        isBookmarked = bookmarks.contains(course.id),
        progressPercentage = progress
    )

    fun toggleBookmark(course: Course) {
        val userId = authRepository.currentUserId ?: return
        viewModelScope.launch {
            bookmarkRepository.toggleBookmark(
                userId = userId,
                targetId = course.id,
                courseId = course.id,
                type = BookmarkType.COURSE,
                title = course.title,
                thumbnailUrl = course.thumbnailUrl
            )
        }
    }
}
