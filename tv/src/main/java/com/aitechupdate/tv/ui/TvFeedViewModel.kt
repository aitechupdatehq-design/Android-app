package com.aitechupdate.tv.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.aitechupdate.app.billing.PlusMembershipManager
import com.aitechupdate.app.data.FeedCategory
import com.aitechupdate.app.data.FeedRepository
import com.aitechupdate.app.data.RemoteConfigRepository
import com.aitechupdate.app.data.RemoteConfigSet
import com.aitechupdate.app.data.Story
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface TvFeedState {
    data object Loading : TvFeedState
    data class Loaded(val stories: List<Story>, val offline: Boolean) : TvFeedState
    data class Error(val message: String) : TvFeedState
}

class TvFeedViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = FeedRepository(application)
    private val configRepository = RemoteConfigRepository(application)
    val membership = PlusMembershipManager(application)

    private val _state = MutableStateFlow<TvFeedState>(TvFeedState.Loading)
    val state: StateFlow<TvFeedState> = _state.asStateFlow()

    private val _config = MutableStateFlow(RemoteConfigSet.DEFAULT)
    val config: StateFlow<RemoteConfigSet> = _config.asStateFlow()

    private val _refreshing = MutableStateFlow(false)
    val refreshing: StateFlow<Boolean> = _refreshing.asStateFlow()

    private val _category = MutableStateFlow(FeedCategory.HOME)
    val category: StateFlow<FeedCategory> = _category.asStateFlow()

    init {
        viewModelScope.launch {
            configRepository.readCache()?.let { _config.value = it }
            configRepository.fetchConfig()?.let { _config.value = it }
        }
        refresh()
    }

    override fun onCleared() {
        membership.destroy()
        super.onCleared()
    }

    fun selectCategory(category: FeedCategory) {
        _category.value = category
    }

    fun refresh() {
        if (_refreshing.value) return
        viewModelScope.launch {
            _refreshing.value = true
            launch {
                configRepository.fetchConfig()?.let { _config.value = it }
            }
            if (_state.value !is TvFeedState.Loaded) {
                val cached = repository.readCache()
                if (cached != null) {
                    _state.value = TvFeedState.Loaded(
                        stories = cached.stories.sortedByDescending { it.date },
                        offline = false
                    )
                } else {
                    _state.value = TvFeedState.Loading
                }
            }
            val fetched = runCatching { repository.fetchFeed() }
            fetched.onSuccess { feed ->
                _state.value = TvFeedState.Loaded(
                    stories = feed.stories.sortedByDescending { it.date },
                    offline = false
                )
            }.onFailure { error ->
                val current = _state.value
                _state.value = if (current is TvFeedState.Loaded) {
                    current.copy(offline = true)
                } else {
                    TvFeedState.Error(error.message ?: "Could not load the feed.")
                }
            }
            _refreshing.value = false
        }
    }
}
