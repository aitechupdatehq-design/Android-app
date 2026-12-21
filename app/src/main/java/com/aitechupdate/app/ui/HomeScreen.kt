package com.aitechupdate.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aitechupdate.app.data.FeedCategory
import com.aitechupdate.app.ui.components.ChipRow
import com.aitechupdate.app.ui.components.EmptyStories
import com.aitechupdate.app.ui.components.FeedGate
import com.aitechupdate.app.ui.components.OfflineBanner
import com.aitechupdate.app.ui.components.StoryCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: FeedViewModel,
    onStoryClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsState()
    val category by viewModel.category.collectAsState()
    val refreshing by viewModel.refreshing.collectAsState()

    FeedGate(state = state, onRetry = { viewModel.refresh() }) {
        val loaded = state as FeedUiState.Loaded
        val filter = category
        val recentVideos = loaded.stories.filter { story ->
            story.isVideo && story.youtubeId != null && when (filter) {
                FeedCategory.HOME -> !story.isShort
                FeedCategory.SHORTS -> story.isShort
                else -> story.category == filter.feedValue && !story.isShort
            }
        }.take(8)
        val shorts = loaded.stories.filter { it.isShort && it.youtubeId != null }
        val articles = loaded.stories.filter { story ->
            story.isArticle && (filter == FeedCategory.HOME || story.category == filter.feedValue)
        }.take(4)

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
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                        Text(
                            text = "AI Tech Update",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Apple, AI, and the smart home — no hype, no fluff.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                item {
                    Text(
                        text = "Recent",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
                item {
                    ChipRow(
                        labels = FeedCategory.entries.map { it.tabTitle },
                        selected = filter.tabTitle,
                        onSelect = { title ->
                            FeedCategory.entries.firstOrNull { it.tabTitle == title }
                                ?.let(viewModel::selectCategory)
                        }
                    )
                }
                if (recentVideos.isEmpty()) {
                    item { EmptyStories("No recent videos in this category.") }
                } else {
                    items(recentVideos, key = { "recent-${it.id}" }) { story ->
                        StoryCard(
                            story = story,
                            onClick = { onStoryClick(story.id) },
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                        )
                    }
                }
                if ((filter == FeedCategory.HOME || filter == FeedCategory.SHORTS) && shorts.isNotEmpty()) {
                    item {
                        Text(
                            text = "Shorts",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp)
                        )
                    }
                    item {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(shorts, key = { "short-${it.id}" }) { story ->
                                StoryCard(
                                    story = story,
                                    onClick = { onStoryClick(story.id) },
                                    compact = true
                                )
                            }
                        }
                    }
                }
                if (filter != FeedCategory.SHORTS && articles.isNotEmpty()) {
                    item {
                        Text(
                            text = "Latest articles",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 4.dp)
                        )
                    }
                    items(articles, key = { "article-${it.id}" }) { story ->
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
