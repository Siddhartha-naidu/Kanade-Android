/*
 * Kanade for Android
 * Foundation: Velune by Nikhil
 * Licensed Under GPL-3.0
 */

package com.nikhil.yt.viewmodels

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nikhil.yt.innertube.YouTube
import com.nikhil.yt.innertube.models.YTItem
import com.nikhil.yt.innertube.models.filterExplicit
import com.nikhil.yt.innertube.models.filterVideo
import com.nikhil.yt.constants.HideExplicitKey
import com.nikhil.yt.constants.HideVideoKey
import com.nikhil.yt.db.MusicDatabase
import com.nikhil.yt.db.entities.SearchHistory
import com.nikhil.yt.utils.dataStore
import com.nikhil.yt.utils.get
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
@HiltViewModel
class OnlineSearchSuggestionViewModel
@Inject
constructor(
    @ApplicationContext val context: Context,
    database: MusicDatabase,
) : ViewModel() {
    val query = MutableStateFlow("")
    private val _viewState = MutableStateFlow(SearchSuggestionViewState())
    val viewState = _viewState.asStateFlow()

    init {
        viewModelScope.launch {
            query
                .map { it.trim() }
                .distinctUntilChanged()
                .debounce { currentQuery ->
                    if (currentQuery.isEmpty()) 0L else 300L
                }
                .flatMapLatest { currentQuery ->
                    if (currentQuery.isEmpty()) {
                        database.searchHistory().map { history ->
                            SearchSuggestionViewState(
                                history = history,
                                isLoading = false,
                                hasError = false,
                            )
                        }
                    } else {
                        val response = YouTube.searchSuggestions(currentQuery)
                        val result = response.getOrNull()
                        val hasError = response.isFailure
                        database
                            .searchHistory(currentQuery)
                            .map { it.take(3) }
                            .map { history ->
                                SearchSuggestionViewState(
                                    history = history,
                                    suggestions = result
                                        ?.queries
                                        ?.filter { suggestion ->
                                            history.none { it.query == suggestion }
                                        }.orEmpty(),
                                    items = result
                                        ?.recommendedItems
                                        ?.filterExplicit(
                                            context.dataStore.get(
                                                HideExplicitKey,
                                                false,
                                            ),
                                        )
                                        ?.filterVideo(context.dataStore.get(HideVideoKey, false))
                                        .orEmpty(),
                                    isLoading = false,
                                    hasError = hasError,
                                )
                            }
                    }
                }.collect {
                    _viewState.value = it
                }
        }
    }
}

data class SearchSuggestionViewState(
    val history: List<SearchHistory> = emptyList(),
    val suggestions: List<String> = emptyList(),
    val items: List<YTItem> = emptyList(),
    val isLoading: Boolean = false,
    val hasError: Boolean = false,
)
