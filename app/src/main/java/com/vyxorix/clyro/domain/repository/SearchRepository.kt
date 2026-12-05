package com.vyxorix.clyro.domain.repository

import com.vyxorix.clyro.domain.model.SearchHistoryItem
import com.vyxorix.clyro.domain.model.SearchQueryRequest
import com.vyxorix.clyro.domain.model.SearchResults
import com.vyxorix.clyro.domain.model.Tag
import com.vyxorix.clyro.domain.model.WorkspaceCollection
import kotlinx.coroutines.flow.Flow

/**
 * Repository contract for Universal Search and local search history.
 */
interface SearchRepository {

    fun observeSearchResults(request: SearchQueryRequest): Flow<SearchResults>

    suspend fun searchOnce(request: SearchQueryRequest): SearchResults

    fun observeRecentSearches(limit: Int = 12): Flow<List<SearchHistoryItem>>

    fun observeCollections(): Flow<List<WorkspaceCollection>>

    fun observeTags(): Flow<List<Tag>>

    suspend fun recordSearchQuery(query: String)

    suspend fun removeSearchHistoryItem(query: String)

    suspend fun clearSearchHistory()
}
