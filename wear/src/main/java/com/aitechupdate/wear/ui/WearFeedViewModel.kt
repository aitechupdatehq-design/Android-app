package com.aitechupdate.wear.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.aitechupdate.app.billing.PlusMembershipManager
import com.aitechupdate.app.data.FeedRepository
import com.aitechupdate.app.data.Story
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface WearFeedState {
    data object Loading : WearFeedState
    data class Loaded(val stories: List<Story>, val offline: Boolean) : WearFeedState
    data class Error(val message: String) : WearFeedState
}

class WearFeedViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = FeedRepository(application)
    val membership = PlusMembershipManager(application)

    private val _state = MutableStateFlow<WearFeedState>(WearFeedState.Loading)
    val state: StateFlow<WearFeedState> = _state.asStateFlow()

    private val _refreshing = MutableStateFlow(false)
    val refreshing: StateFlow<Boolean> = _refreshing.asStateFlow()

    init {
        refresh()
    }

    override fun onCleared() {
        membership.destroy()
        super.onCleared()
    }

    fun refresh() {
        if (_refreshing.value) return
        viewModelScope.launch {
            _refreshing.value = true
            if (_state.value !is WearFeedState.Loaded) {
                val cached = repository.readCache()
                if (cached != null) {
                    _state.value = WearFeedState.Loaded(
                        stories = cached.stories.sortedByDescending { it.date },
                        offline = false
                    )
                } else {
                    _state.value = WearFeedState.Loading
                }
            }
            val fetched = runCatching { repository.fetchFeed() }
            fetched.onSuccess { feed ->
                _state.value = WearFeedState.Loaded(
                    stories = feed.stories.sortedByDescending { it.date },
                    offline = false
                )
            }.onFailure { error ->
                val current = _state.value
                _state.value = if (current is WearFeedState.Loaded) {
                    current.copy(offline = true)
                } else {
                    WearFeedState.Error(
                        error.message ?: "Couldn't load stories. Check your watch connection."
                    )
                }
            }
            _refreshing.value = false
        }
    }
}
