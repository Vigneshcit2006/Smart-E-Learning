package com.l2m.elearning.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.l2m.elearning.data.model.Bookmark
import com.l2m.elearning.domain.repository.AuthRepository
import com.l2m.elearning.domain.repository.BookmarkRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BookmarksViewModel @Inject constructor(
    private val bookmarkRepository: BookmarkRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _bookmarks = MutableLiveData<List<Bookmark>>(emptyList())
    val bookmarks: LiveData<List<Bookmark>> = _bookmarks

    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> = _loading

    init {
        val userId = authRepository.currentUserId
        if (userId.isNullOrBlank()) {
            _bookmarks.value = emptyList()
        } else {
            _loading.value = true
            viewModelScope.launch {
                bookmarkRepository.observeBookmarks(userId)
                    .catch { emit(emptyList()) }
                    .collect { list ->
                        _loading.value = false
                        _bookmarks.value = list
                    }
            }
        }
    }

    fun removeBookmark(bookmark: Bookmark) {
        val userId = authRepository.currentUserId ?: return
        viewModelScope.launch {
            bookmarkRepository.toggleBookmark(
                userId = userId,
                targetId = bookmark.targetId,
                courseId = bookmark.courseId,
                type = bookmark.type,
                title = bookmark.title,
                thumbnailUrl = bookmark.thumbnailUrl
            )
        }
    }
}
