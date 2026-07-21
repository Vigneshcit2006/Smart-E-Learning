package com.l2m.elearning.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.l2m.elearning.data.local.entity.RecentSearchEntity
import com.l2m.elearning.domain.repository.CourseRepository
import com.l2m.elearning.domain.repository.SearchHistoryRepository
import com.l2m.elearning.ui.adapter.CourseUiState
import com.l2m.elearning.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val courseRepository: CourseRepository,
    private val searchHistoryRepository: SearchHistoryRepository
) : ViewModel() {

    val recentSearches: LiveData<List<RecentSearchEntity>> =
        searchHistoryRepository.observeRecentSearches().asLiveData()

    private val _results = MutableLiveData<List<CourseUiState>>(emptyList())
    val results: LiveData<List<CourseUiState>> = _results

    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> = _loading

    private val _error = MutableLiveData<String?>(null)
    val error: LiveData<String?> = _error

    private val _currentQuery = MutableLiveData("")
    val currentQuery: LiveData<String> = _currentQuery

    /** True once a non-blank search has been performed (used to distinguish "no results yet" from "no matches"). */
    private val _hasSearched = MutableLiveData(false)
    val hasSearched: LiveData<Boolean> = _hasSearched

    fun search(query: String) {
        _currentQuery.value = query
        if (query.isBlank()) {
            _hasSearched.value = false
            _results.value = emptyList()
            _error.value = null
            return
        }
        _loading.value = true
        _error.value = null
        viewModelScope.launch {
            when (val result = courseRepository.searchCourses(query.trim())) {
                is Resource.Success -> {
                    _loading.value = false
                    _hasSearched.value = true
                    _results.value = result.data.map { CourseUiState(course = it) }
                    searchHistoryRepository.recordSearch(query.trim())
                }
                is Resource.Error -> {
                    _loading.value = false
                    _hasSearched.value = true
                    _results.value = emptyList()
                    _error.value = result.message
                }
                Resource.Loading -> Unit
            }
        }
    }

    fun selectRecentSearch(query: String) {
        search(query)
    }

    fun clearHistory() {
        viewModelScope.launch {
            searchHistoryRepository.clearHistory()
        }
    }

    fun consumeError() {
        _error.value = null
    }
}
