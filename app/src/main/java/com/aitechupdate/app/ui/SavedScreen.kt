package com.aitechupdate.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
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

    FeedGate(state = state, onRetry = { viewModel.refresh() }) {
        val saved = viewModel.savedStories(savedIds)
        if (saved.isEmpty()) {
            EmptyStories("No saved stories yet. Open a story and tap Save.")
        } else {
            LazyColumn(
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(saved, key = { it.id }) { story ->
                    StoryCard(story = story, onClick = { onStoryClick(story.id) })
                }
            }
        }
    }
}
