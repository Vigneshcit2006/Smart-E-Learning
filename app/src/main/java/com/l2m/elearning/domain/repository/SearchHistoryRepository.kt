package com.l2m.elearning.domain.repository

import com.l2m.elearning.data.local.entity.RecentSearchEntity
import kotlinx.coroutines.flow.Flow

interface SearchHistoryRepository {
    fun observeRecentSearches(): Flow<List<RecentSearchEntity>>
    suspend fun recordSearch(query: String)
    suspend fun clearHistory()
}
