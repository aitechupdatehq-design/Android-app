package com.aitechupdate.app.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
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
import com.aitechupdate.app.data.HonestyFilter
import com.aitechupdate.app.ui.components.ChipRow
import com.aitechupdate.app.ui.components.EmptyStories
import com.aitechupdate.app.ui.components.FeedGate
import com.aitechupdate.app.ui.components.OfflineBanner
import com.aitechupdate.app.ui.components.StoryCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReadScreen(
    viewModel: FeedViewModel,
    onStoryClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsState()
    val refreshing by viewModel.refreshing.collectAsState()
    val savedIds by viewModel.library.savedIds.collectAsState()
    var query by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf("All") }
    var label by rememberSaveable { mutableStateOf(HonestyFilter.ALL.title) }

    FeedGate(state = state, onRetry = { viewModel.refresh() }) {
        val loaded = state as FeedUiState.Loaded
        val honesty = HonestyFilter.entries.firstOrNull { it.title == label } ?: HonestyFilter.ALL
        val articles = loaded.stories.filter { story ->
            if (!story.isArticle) return@filter false
            val matchesQuery = story.matchesQuery(query)
            val matchesCategory = when (category) {
                "All" -> true
                "Saved" -> story.id in savedIds
                else -> story.category == FeedCategory.entries.firstOrNull { it.tabTitle == category }?.feedValue
            }
            matchesQuery && matchesCategory && honesty.matches(story)
        }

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
                        label = { Text("Search articles") }
                    )
                }
                item {
                    ChipRow(
                        labels = listOf("All", "Saved", "Apple", "AI", "Rumours"),
                        selected = category,
                        onSelect = { category = it }
                    )
                }
                item {
                    ChipRow(
                        labels = HonestyFilter.entries.map { it.title },
                        selected = label,
                        onSelect = { label = it }
                    )
                }
                if (articles.isEmpty()) {
                    item { EmptyStories("No articles match those filters.") }
                } else {
                    items(articles, key = { it.id }) { story ->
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
