/*
 * Kanade for Android
 * Foundation: Velune by Nikhil
 * Licensed Under GPL-3.0
 */

package com.nikhil.yt.viewmodels

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nikhil.yt.innertube.YouTube
import com.nikhil.yt.innertube.models.filterExplicit
import com.nikhil.yt.innertube.models.filterVideo
import com.nikhil.yt.innertube.pages.SearchSummaryPage
import com.nikhil.yt.constants.HideExplicitKey
import com.nikhil.yt.constants.HideVideoKey
import com.nikhil.yt.models.ItemsPage
import com.nikhil.yt.utils.dataStore
import com.nikhil.yt.utils.get
import com.nikhil.yt.utils.reportException
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OnlineSearchViewModel
@Inject
constructor(
    @ApplicationContext val context: Context,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {
    val query = savedStateHandle.get<String>("query")!!
    val filter = MutableStateFlow<YouTube.SearchFilter?>(null)
    var summaryPage by mutableStateOf<SearchSummaryPage?>(null)
    val viewStateMap = mutableStateMapOf<String, ItemsPage?>()

    private val _hasError = MutableStateFlow(false)
    val hasError = _hasError.asStateFlow()

    init {
        viewModelScope.launch {
            filter.collect { activeFilter ->
                loadResultsForFilter(activeFilter)
            }
        }
    }

    private suspend fun loadResultsForFilter(activeFilter: YouTube.SearchFilter?) {
        _hasError.value = false
        if (activeFilter == null) {
            if (summaryPage == null) {
                YouTube
                    .searchSummary(query)
                    .onSuccess {
                        summaryPage = it
                            .filterExplicit(context.dataStore.get(HideExplicitKey, false))
                            .filterVideo(context.dataStore.get(HideVideoKey, false))
                    }.onFailure {
                        _hasError.value = true
                        reportException(it)
                    }
            }
        } else {
            if (viewStateMap[activeFilter.value] == null) {
                YouTube
                    .search(query, activeFilter)
                    .onSuccess { result ->
                        viewStateMap[activeFilter.value] =
                            ItemsPage(
                                result.items
                                    .distinctBy { it.id }
                                    .filterExplicit(context.dataStore.get(HideExplicitKey, false))
                                    .filterVideo(context.dataStore.get(HideVideoKey, false)),
                                result.continuation,
                            )
                    }.onFailure {
                        _hasError.value = true
                        reportException(it)
                    }
            }
        }
    }

    fun retry() {
        viewModelScope.launch {
            loadResultsForFilter(filter.value)
        }
    }

    fun loadMore() {
        val filterValue = filter.value?.value ?: return
        viewModelScope.launch {
            val viewState = viewStateMap[filterValue] ?: return@launch
            val continuation = viewState.continuation ?: return@launch
            val searchResult =
                YouTube.searchContinuation(continuation).getOrNull() ?: return@launch
            viewStateMap[filterValue] = ItemsPage(
                (viewState.items + searchResult.items).distinctBy { it.id },
                searchResult.continuation
            )
        }
    }
}
