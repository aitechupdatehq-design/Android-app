package com.aitechupdate.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aitechupdate.app.data.FeedCategory
import com.aitechupdate.app.data.FeedRepository
import com.aitechupdate.app.data.Story
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface FeedUiState {
    data object Loading : FeedUiState
    data class Loaded(val stories: List<Story>) : FeedUiState
    data class Error(val message: String) : FeedUiState
}

class FeedViewModel(
    private val repository: FeedRepository = FeedRepository()
) : ViewModel() {

    private val _state = MutableStateFlow<FeedUiState>(FeedUiState.Loading)
    val state: StateFlow<FeedUiState> = _state.asStateFlow()

    private val _category = MutableStateFlow(FeedCategory.HOME)
    val category: StateFlow<FeedCategory> = _category.asStateFlow()

    init {
        refresh()
    }

    fun selectCategory(category: FeedCategory) {
        _category.value = category
    }

    fun refresh() {
        _state.value = FeedUiState.Loading
        viewModelScope.launch {
            _state.value = runCatching { repository.fetchFeed() }
                .map { feed ->
                    // Newest first; the feed is already date-ordered, sorting
                    // keeps that guarantee even if a publish ever lands out of order.
                    FeedUiState.Loaded(feed.stories.sortedByDescending { it.date })
                }
                .getOrElse { FeedUiState.Error(it.message ?: "Could not load the feed.") }
        }
    }

    fun storyById(id: String): Story? =
        (state.value as? FeedUiState.Loaded)?.stories?.firstOrNull { it.id == id }

    fun visibleStories(): List<Story> {
        val loaded = state.value as? FeedUiState.Loaded ?: return emptyList()
        val selected = category.value
        return if (selected.feedValue == null) {
            loaded.stories
        } else {
            loaded.stories.filter { it.category == selected.feedValue }
        }
    }
}
