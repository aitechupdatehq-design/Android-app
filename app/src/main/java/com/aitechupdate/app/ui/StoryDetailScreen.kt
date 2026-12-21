package com.aitechupdate.app.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.aitechupdate.app.data.Story
import com.aitechupdate.app.ui.components.LabelChip

@Composable
fun StoryDetailScreen(
    story: Story,
    saved: Boolean,
    onToggleSaved: () -> Unit,
    onPlay: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    fun openUrl(url: String) {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }

    fun share() {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, story.title)
            putExtra(Intent.EXTRA_TEXT, "${story.title}\n${story.readerUrl}")
        }
        context.startActivity(Intent.createChooser(intent, "Share story"))
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        val image = story.displayImage
        if (image != null) {
            AsyncImage(
                model = image,
                contentDescription = story.imageAlt ?: story.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
            )
        }
        Column(modifier = Modifier.padding(20.dp)) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                story.labels.forEach { LabelChip(it) }
            }
            if (story.labels.isNotEmpty()) Spacer(Modifier.height(10.dp))

            Text(text = story.title, style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(6.dp))
            Text(
                text = "${story.formattedDate} · ${story.type.replaceFirstChar { it.uppercase() }}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(16.dp))

            // Older video and short entries can have no written article.
            // Fall back to the summary, then to a watch prompt, so no
            // story ever renders blank.
            val body = story.article?.takeIf { it.isNotBlank() }
                ?: story.summary?.takeIf { it.isNotBlank() }
            if (body != null) {
                body.split(Regex("\\n\\s*\\n|\\n"))
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
                    .forEach { paragraph ->
                        Text(
                            text = paragraph,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }
            } else {
                Text(
                    text = "This story was published as a video. Watch it here or on YouTube.",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            }

            Spacer(Modifier.height(8.dp))
            if (story.youtubeId != null) {
                Button(
                    onClick = { onPlay(story.youtubeId) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Play")
                }
                Spacer(Modifier.height(10.dp))
            }
            if (story.websiteUrl != null) {
                OutlinedButton(
                    onClick = { openUrl(story.websiteUrl) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Open on the website")
                }
                Spacer(Modifier.height(10.dp))
            }
            OutlinedButton(
                onClick = { openUrl(story.watchUrl ?: story.url) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (story.youtubeId != null) "Watch on YouTube" else "Open source")
            }
            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = onToggleSaved,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (saved) "Remove from saved" else "Save story")
            }
            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = { share() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Share")
            }
            Spacer(Modifier.height(24.dp))
            Text(
                text = "© 2026 Ai Tech Update",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
