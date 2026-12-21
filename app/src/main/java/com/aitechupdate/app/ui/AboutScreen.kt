package com.aitechupdate.app.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.aitechupdate.app.data.ChannelLinks
import com.aitechupdate.app.ui.components.LabelChip

@Composable
fun AboutScreen(viewModel: FeedViewModel, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val state by viewModel.state.collectAsState()
    val stories = (state as? FeedUiState.Loaded)?.stories.orEmpty()
    val videos = stories.count { it.isVideo && it.youtubeId != null }
    val articles = stories.count { it.isArticle }

    fun open(url: String) {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text(
            text = "AI Tech Update covers Apple, AI, and the smart home — honestly, with Canadian pricing and rumours labelled as rumours.",
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(Modifier.height(16.dp))
        Button(onClick = { open(ChannelLinks.SUBSCRIBE) }, modifier = Modifier.fillMaxWidth()) {
            Text("Subscribe on YouTube")
        }
        Spacer(Modifier.height(8.dp))
        OutlinedButton(onClick = { open(ChannelLinks.CHANNEL) }, modifier = Modifier.fillMaxWidth()) {
            Text("Open the channel")
        }
        Spacer(Modifier.height(8.dp))
        OutlinedButton(onClick = { open(ChannelLinks.WEBSITE) }, modifier = Modifier.fillMaxWidth()) {
            Text("Visit the website")
        }
        Spacer(Modifier.height(24.dp))
        Text(text = "How stories are labelled", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(12.dp))
        LabelChip("Confirmed")
        Text(
            text = "Announced by Apple or the company itself — facts on the record.",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 6.dp, bottom = 12.dp)
        )
        LabelChip("Reported")
        Text(
            text = "From named reporting. Solid, but not announced. A story with no label is shown as Reported, unless it is a rumour.",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 6.dp, bottom = 12.dp)
        )
        LabelChip("Rumour")
        Text(
            text = "Unconfirmed reports and speculation — labelled, never presented as fact.",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 6.dp, bottom = 12.dp)
        )
        Text(
            text = "${ChannelLinks.HANDLE} · no hype, no fluff",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "This phone currently holds $videos videos and $articles articles from the channel's shared feed.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
