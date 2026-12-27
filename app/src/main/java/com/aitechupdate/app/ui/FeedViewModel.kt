package com.aitechupdate.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.aitechupdate.app.billing.PlusMembershipManager
import com.aitechupdate.app.data.FeedCategory
import com.aitechupdate.app.data.FeedRepository
import com.aitechupdate.app.data.RemoteConfigRepository
import com.aitechupdate.app.data.RemoteConfigSet
import com.aitechupdate.app.data.Story
import com.aitechupdate.app.data.UserLibrary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface FeedUiState {
    data object Loading : FeedUiState
    data class Loaded(
        val stories: List<Story>,
        val offline: Boolean,
        val generated: String?,
        val lastRefreshMillis: Long
    ) : FeedUiState
    data class Error(val message: String) : FeedUiState
}

class FeedViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = FeedRepository(application)
    private val configRepository = RemoteConfigRepository(application)
    val library = UserLibrary(application)
    val membership = PlusMembershipManager(application)

    private val _state = MutableStateFlow<FeedUiState>(FeedUiState.Loading)
    val state: StateFlow<FeedUiState> = _state.asStateFlow()

    private val _config = MutableStateFlow(RemoteConfigSet.DEFAULT)
    val config: StateFlow<RemoteConfigSet> = _config.asStateFlow()

    private val _refreshing = MutableStateFlow(false)
    val refreshing: StateFlow<Boolean> = _refreshing.asStateFlow()

    private val _category = MutableStateFlow(FeedCategory.HOME)
    val category: StateFlow<FeedCategory> = _category.asStateFlow()

    init {
        loadOnLaunch()
    }

    override fun onCleared() {
        membership.destroy()
        super.onCleared()
    }

    private fun loadOnLaunch() {
        viewModelScope.launch {
            configRepository.readCache()?.let { _config.value = it }
            configRepository.fetchConfig()?.let { _config.value = it }
        }
        viewModelScope.launch {
            val cached = repository.readCache()
            if (cached != null) {
                _state.value = FeedUiState.Loaded(
                    stories = cached.stories.sortedByDescending { it.date },
                    offline = false,
                    generated = cached.generated,
                    lastRefreshMillis = library.lastRefreshMillis()
                )
            }
            if (cached == null || library.refreshOnLaunch.value) {
                refresh()
            }
        }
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
            if (_state.value !is FeedUiState.Loaded) {
                val cached = repository.readCache()
                if (cached != null) {
                    _state.value = FeedUiState.Loaded(
                        stories = cached.stories.sortedByDescending { it.date },
                        // The refresh is still running, so this is saved
                        // content, not a failed load.
                        offline = false,
                        generated = cached.generated,
                        lastRefreshMillis = library.lastRefreshMillis()
                    )
                } else {
                    _state.value = FeedUiState.Loading
                }
            }
            val fetched = runCatching { repository.fetchFeed() }
            fetched.onSuccess { feed ->
                val now = System.currentTimeMillis()
                library.setLastRefreshMillis(now)
                _state.value = FeedUiState.Loaded(
                    stories = feed.stories.sortedByDescending { it.date },
                    offline = false,
                    generated = feed.generated,
                    lastRefreshMillis = now
                )
            }.onFailure { error ->
                val current = _state.value
                _state.value = if (current is FeedUiState.Loaded) {
                    current.copy(offline = true)
                } else {
                    FeedUiState.Error(error.message ?: "Could not load the feed.")
                }
            }
            _refreshing.value = false
        }
    }

    fun clearCache(onDone: (Boolean) -> Unit) {
        viewModelScope.launch {
            val cleared = repository.clearCache()
            onDone(cleared)
        }
    }

    fun storyById(id: String): Story? =
        (state.value as? FeedUiState.Loaded)?.stories?.firstOrNull { it.id == id }

    fun stories(): List<Story> =
        (state.value as? FeedUiState.Loaded)?.stories.orEmpty()

    fun videos(): List<Story> = stories().filter { it.isVideo && it.youtubeId != null }

    fun articles(): List<Story> = stories().filter { it.isArticle }

    fun visibleStories(): List<Story> {
        val selected = category.value
        val all = stories()
        return if (selected.feedValue == null) all else all.filter { it.category == selected.feedValue }
    }

    fun search(query: String): List<Story> {
        if (query.isBlank()) return emptyList()
        return stories().filter { it.matchesQuery(query) }
    }

    fun savedStories(savedIds: Set<String>): List<Story> =
        stories().filter { it.id in savedIds }
}
