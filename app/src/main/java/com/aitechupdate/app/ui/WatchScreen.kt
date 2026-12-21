package com.aitechupdate.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.aitechupdate.app.data.FeedCategory
import com.aitechupdate.app.ui.components.ChipRow
import com.aitechupdate.app.ui.components.EmptyStories
import com.aitechupdate.app.ui.components.FeedGate
import com.aitechupdate.app.ui.components.OfflineBanner
import com.aitechupdate.app.ui.components.StoryCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WatchScreen(
    viewModel: FeedViewModel,
    onStoryClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsState()
    val refreshing by viewModel.refreshing.collectAsState()
    val savedIds by viewModel.library.savedIds.collectAsState()
    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf("All") }

    FeedGate(state = state, onRetry = { viewModel.refresh() }) {
        val loaded = state as FeedUiState.Loaded
        val videos = loaded.stories.filter { it.isVideo && it.youtubeId != null }
        val filtering = query.isNotBlank() || filter != "All"
        val filtered = videos.filter { story ->
            val matchesQuery = story.matchesQuery(query)
            val matchesFilter = when (filter) {
                "All" -> true
                "Saved" -> story.id in savedIds
                "Shorts" -> story.isShort
                else -> {
                    val category = FeedCategory.entries.firstOrNull { it.tabTitle == filter }
                    story.category == category?.feedValue && !story.isShort
                }
            }
            matchesQuery && matchesFilter
        }
        val shorts = videos.filter { it.isShort }
        val longForm = videos.filter { !it.isShort }

        PullToRefreshBox(
            isRefreshing = refreshing,
            onRefresh = { viewModel.refresh() },
            modifier = modifier.fillMaxSize()
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                item { OfflineBanner(loaded.offline) }
                item {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        singleLine = true,
                        label = { Text("Search videos") }
                    )
                }
                item {
                    ChipRow(
                        labels = listOf("All", "Saved", "Apple", "AI", "Rumours", "Shorts"),
                        selected = filter,
                        onSelect = { filter = it }
                    )
                }
                if (filtering) {
                    if (filtered.isEmpty()) {
                        item { EmptyStories("No videos match that search.") }
                    } else {
                        items(filtered, key = { it.id }) { story ->
                            StoryCard(
                                story = story,
                                onClick = { onStoryClick(story.id) },
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                            )
                        }
                    }
                } else {
                    if (shorts.isNotEmpty()) {
                        item {
                            Text(
                                text = "Shorts",
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                            )
                        }
                        item {
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(shorts, key = { "watch-short-${it.id}" }) { story ->
                                    StoryCard(
                                        story = story,
                                        onClick = { onStoryClick(story.id) },
                                        compact = true
                                    )
                                }
                            }
                        }
                    }
                    item {
                        Text(
                            text = "Videos",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                        )
                    }
                    if (longForm.isEmpty()) {
                        item { EmptyStories("No videos here yet.") }
                    } else {
                        items(longForm, key = { it.id }) { story ->
                            StoryCard(
                                story = story,
                                onClick = { onStoryClick(story.id) },
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
