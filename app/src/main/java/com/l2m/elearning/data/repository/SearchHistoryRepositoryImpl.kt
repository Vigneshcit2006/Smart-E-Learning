package com.l2m.elearning.data.repository

import com.l2m.elearning.data.local.dao.RecentSearchDao
import com.l2m.elearning.data.local.entity.RecentSearchEntity
import com.l2m.elearning.domain.repository.SearchHistoryRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SearchHistoryRepositoryImpl @Inject constructor(
    private val recentSearchDao: RecentSearchDao
) : SearchHistoryRepository {

    override fun observeRecentSearches(): Flow<List<RecentSearchEntity>> = recentSearchDao.observeRecent()

    override suspend fun recordSearch(query: String) {
        if (query.isBlank()) return
        recentSearchDao.deleteByQuery(query)
        recentSearchDao.insert(RecentSearchEntity(query = query, searchedAt = System.currentTimeMillis()))
    }

    override suspend fun clearHistory() = recentSearchDao.clearAll()
}
