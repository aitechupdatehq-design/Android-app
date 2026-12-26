package com.aitechupdate.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.aitechupdate.app.ui.components.ChipRow
import com.aitechupdate.app.ui.components.EmptyStories
import com.aitechupdate.app.ui.components.FeedGate
import com.aitechupdate.app.ui.components.StoryCard

@Composable
fun SavedScreen(
    viewModel: FeedViewModel,
    onStoryClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsState()
    val savedIds by viewModel.library.savedIds.collectAsState()
    var filter by rememberSaveable { mutableStateOf("All") }

    FeedGate(state = state, onRetry = { viewModel.refresh() }) {
        val allSaved = viewModel.savedStories(savedIds)
        val filtered = when (filter) {
            "Videos" -> allSaved.filter { it.isVideo }
            "Articles" -> allSaved.filter { it.isArticle }
            else -> allSaved
        }
        Column(modifier = modifier.fillMaxSize()) {
            if (allSaved.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 8.dp, top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${allSaved.size} saved",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    TextButton(onClick = { viewModel.library.clearSaved() }) {
                        Text("Clear all")
                    }
                }
                ChipRow(
                    labels = listOf("All", "Videos", "Articles"),
                    selected = filter,
                    onSelect = { filter = it }
                )
            }
            if (allSaved.isEmpty()) {
                EmptyStories("No saved stories yet. Open a story and tap Save.")
            } else if (filtered.isEmpty()) {
                EmptyStories("No saved ${filter.lowercase()} yet.")
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filtered, key = { it.id }) { story ->
                        StoryCard(story = story, onClick = { onStoryClick(story.id) })
                    }
                }
            }
        }
    }
}
