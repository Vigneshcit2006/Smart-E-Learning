package com.l2m.elearning.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.l2m.elearning.data.model.BookmarkType
import com.l2m.elearning.data.model.Course
import com.l2m.elearning.domain.repository.AuthRepository
import com.l2m.elearning.domain.repository.BookmarkRepository
import com.l2m.elearning.domain.repository.CourseRepository
import com.l2m.elearning.ui.adapter.CourseUiState
import com.l2m.elearning.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CourseListUiState(
    val isLoading: Boolean = true,
    val courses: List<CourseUiState> = emptyList(),
    val error: String? = null
) {
    val isEmpty: Boolean get() = !isLoading && error == null && courses.isEmpty()
}

@HiltViewModel
class CourseListViewModel @Inject constructor(
    private val courseRepository: CourseRepository,
    private val bookmarkRepository: BookmarkRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _state = MutableLiveData(CourseListUiState())
    val state: LiveData<CourseListUiState> = _state

    private var courses: List<Course> = emptyList()
    private var bookmarkedIds: Set<String> = emptySet()
    private var lastCategoryId: String = ""

    fun loadCourses(categoryId: String) {
        lastCategoryId = categoryId
        _state.value = (_state.value ?: CourseListUiState()).copy(isLoading = true, error = null)

        viewModelScope.launch {
            when (val result = courseRepository.getByCategory(categoryId)) {
                is Resource.Success -> {
                    courses = result.data
                    bookmarkedIds = fetchBookmarkedIds(courses)
                    publish(isLoading = false)
                }
                is Resource.Error -> {
                    courses = emptyList()
                    publish(isLoading = false, error = result.message)
                }
                Resource.Loading -> Unit
            }
        }
    }

    private suspend fun fetchBookmarkedIds(courses: List<Course>): Set<String> {
        val userId = authRepository.currentUserId ?: return emptySet()
        val bookmarked = mutableSetOf<String>()
        for (course in courses) {
            if (bookmarkRepository.isBookmarked(userId, course.id)) {
                bookmarked.add(course.id)
            }
        }
        return bookmarked
    }

    fun toggleBookmark(course: Course) {
        val userId = authRepository.currentUserId ?: return
        viewModelScope.launch {
            val result = bookmarkRepository.toggleBookmark(
                userId = userId,
                targetId = course.id,
                courseId = course.id,
                type = BookmarkType.COURSE,
                title = course.title,
                thumbnailUrl = course.thumbnailUrl
            )
            if (result is Resource.Success) {
                bookmarkedIds = if (result.data) {
                    bookmarkedIds + course.id
                } else {
                    bookmarkedIds - course.id
                }
                publish(isLoading = false)
            }
        }
    }

    fun retry() {
        loadCourses(lastCategoryId)
    }

    private fun publish(isLoading: Boolean, error: String? = null) {
        _state.value = CourseListUiState(
            isLoading = isLoading,
            courses = courses.map { CourseUiState(course = it, isBookmarked = bookmarkedIds.contains(it.id)) },
            error = error
        )
    }
}
