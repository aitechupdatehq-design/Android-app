package com.aitechupdate.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.aitechupdate.app.data.UserLibrary
import com.aitechupdate.app.ui.components.ChipRow
import java.text.DateFormat
import java.util.Date

@Composable
fun SettingsScreen(viewModel: FeedViewModel, modifier: Modifier = Modifier) {
    val textSize by viewModel.library.textSize.collectAsState()
    val state by viewModel.state.collectAsState()
    val refreshing by viewModel.refreshing.collectAsState()
    val loaded = state as? FeedUiState.Loaded

    val sizeLabel = when (textSize) {
        UserLibrary.TEXT_SMALL -> "Small"
        UserLibrary.TEXT_LARGE -> "Large"
        UserLibrary.TEXT_XLARGE -> "Extra large"
        else -> "System default"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp)
    ) {
        Text(
            text = "Text size",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp)
        )
        ChipRow(
            labels = listOf("Small", "System default", "Large", "Extra large"),
            selected = sizeLabel,
            onSelect = { label ->
                viewModel.library.setTextSize(
                    when (label) {
                        "Small" -> UserLibrary.TEXT_SMALL
                        "Large" -> UserLibrary.TEXT_LARGE
                        "Extra large" -> UserLibrary.TEXT_XLARGE
                        else -> UserLibrary.TEXT_SYSTEM
                    }
                )
            }
        )
        Button(
            onClick = { viewModel.refresh() },
            enabled = !refreshing,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text(if (refreshing) "Refreshing…" else "Refresh stories now")
        }
        Text(
            text = when {
                loaded == null -> "Stories have not loaded yet."
                refreshing -> "Refreshing stories."
                loaded.offline -> "Showing saved stories. The live feed did not load."
                else -> "Showing the live feed."
            },
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
        if (loaded != null) {
            Text(
                text = "${loaded.stories.size} stories",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            val stamp = loaded.lastRefreshMillis.takeIf { it > 0L }?.let {
                DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(it))
            }
            Text(
                text = if (stamp != null) "Last refreshed $stamp" else "Not refreshed on this phone yet",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
    }
}
