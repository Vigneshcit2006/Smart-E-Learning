package com.l2m.elearning.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.l2m.elearning.data.model.Lesson
import com.l2m.elearning.data.model.Progress
import com.l2m.elearning.domain.repository.AuthRepository
import com.l2m.elearning.domain.repository.LessonRepository
import com.l2m.elearning.domain.repository.ProgressRepository
import com.l2m.elearning.ui.adapter.LessonUiState
import com.l2m.elearning.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PlayerState(
    val lessons: List<Lesson> = emptyList(),
    val currentIndex: Int = 0,
    val progress: Progress? = null
) {
    val currentLesson: Lesson? get() = lessons.getOrNull(currentIndex)
    val hasNext: Boolean get() = currentIndex < lessons.lastIndex
    val hasPrevious: Boolean get() = currentIndex > 0
    val completionPercentage: Int get() = progress?.percentage ?: 0

    val lessonUiStates: List<LessonUiState>
        get() = lessons.mapIndexed { index, lesson ->
            LessonUiState(
                lesson = lesson,
                isCompleted = progress?.completedLessonIds?.contains(lesson.id) == true,
                isCurrent = index == currentIndex,
                isLocked = false
            )
        }
}

@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val lessonRepository: LessonRepository,
    private val progressRepository: ProgressRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _state = MutableLiveData(PlayerState())
    val state: LiveData<PlayerState> = _state

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private val _resumePositionMs = MutableLiveData<Long>(0L)
    val resumePositionMs: LiveData<Long> = _resumePositionMs

    private var courseId: String = ""

    fun load(courseId: String, initialLessonId: String?) {
        this.courseId = courseId
        viewModelScope.launch {
            when (val lessonsResult = lessonRepository.getLessonsForCourse(courseId)) {
                is Resource.Success -> {
                    val userId = authRepository.currentUserId
                    val progress = userId?.let {
                        (progressRepository.getProgress(it, courseId) as? Resource.Success)?.data
                    }
                    val lessons = lessonsResult.data
                    val startIndex = lessons.indexOfFirst { it.id == (initialLessonId ?: progress?.currentLessonId) }
                        .let { if (it >= 0) it else 0 }
                    _resumePositionMs.value = if (startIndex == lessons.indexOfFirst { it.id == progress?.currentLessonId }) {
                        progress?.lastPositionMs ?: 0L
                    } else 0L
                    _state.value = PlayerState(lessons = lessons, currentIndex = startIndex, progress = progress)
                }
                is Resource.Error -> _error.value = lessonsResult.message
                Resource.Loading -> Unit
            }
        }
    }

    fun selectLesson(lesson: Lesson) {
        val current = _state.value ?: return
        val index = current.lessons.indexOfFirst { it.id == lesson.id }
        if (index >= 0) {
            _resumePositionMs.value = 0L
            _state.value = current.copy(currentIndex = index)
        }
    }

    fun playNext() {
        val current = _state.value ?: return
        if (current.hasNext) {
            _resumePositionMs.value = 0L
            _state.value = current.copy(currentIndex = current.currentIndex + 1)
        }
    }

    fun playPrevious() {
        val current = _state.value ?: return
        if (current.hasPrevious) {
            _resumePositionMs.value = 0L
            _state.value = current.copy(currentIndex = current.currentIndex - 1)
        }
    }

    /** Called periodically and on pause/stop to persist playback position and completion. */
    fun saveProgress(positionMs: Long, isCompleted: Boolean) {
        val current = _state.value ?: return
        val lesson = current.currentLesson ?: return
        val userId = authRepository.currentUserId ?: return
        viewModelScope.launch {
            val result = progressRepository.updateLessonProgress(
                userId = userId,
                courseId = courseId,
                lessonId = lesson.id,
                lastPositionMs = positionMs,
                isLessonCompleted = isCompleted,
                totalLessonsInCourse = current.lessons.size
            )
            if (result is Resource.Success) {
                _state.value = current.copy(progress = result.data)
            }
        }
    }
}
