package com.aitechupdate.app.ui

import android.media.AudioAttributes
import android.media.MediaPlayer
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil3.compose.AsyncImage
import com.aitechupdate.app.data.IntentHelper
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
        IntentHelper.openExternalUrl(context, url)
    }

    fun share() {
        IntentHelper.shareText(
            context = context,
            subject = story.title,
            text = "${story.title}\n${story.readerUrl}",
            chooserTitle = "Share story"
        )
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

            val audioUrl = story.audioUrl
            if (audioUrl != null) {
                Spacer(Modifier.height(14.dp))
                ReadAloudCard(audioUrl = audioUrl)
            }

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
            val youtubeId = story.youtubeId
            if (youtubeId != null) {
                Button(
                    onClick = { onPlay(youtubeId) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Play")
                }
                Spacer(Modifier.height(10.dp))
            }
            val websiteUrl = story.websiteUrl
            if (websiteUrl != null) {
                OutlinedButton(
                    onClick = { openUrl(websiteUrl) },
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

private enum class AudioState { IDLE, PREPARING, PLAYING, PAUSED, ERROR }

@Composable
private fun ReadAloudCard(audioUrl: String) {
    val lifecycleOwner = LocalLifecycleOwner.current
    var state by remember(audioUrl) { mutableStateOf(AudioState.IDLE) }
    var player by remember(audioUrl) { mutableStateOf<MediaPlayer?>(null) }

    fun releasePlayer() {
        runCatching { player?.release() }
        player = null
        state = AudioState.IDLE
    }

    fun startOrResume() {
        val existing = player
        if (existing != null && state == AudioState.PAUSED) {
            runCatching {
                existing.start()
                state = AudioState.PLAYING
            }.onFailure {
                releasePlayer()
                state = AudioState.ERROR
            }
            return
        }
        releasePlayer()
        state = AudioState.PREPARING
        val mp = MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
            )
            setOnPreparedListener {
                start()
                state = AudioState.PLAYING
            }
            setOnCompletionListener {
                state = AudioState.IDLE
            }
            setOnErrorListener { _, _, _ ->
                releasePlayer()
                state = AudioState.ERROR
                true
            }
        }
        player = mp
        runCatching {
            mp.setDataSource(audioUrl)
            mp.prepareAsync()
        }.onFailure {
            releasePlayer()
            state = AudioState.ERROR
        }
    }

    fun pause() {
        val existing = player ?: return
        if (state == AudioState.PLAYING) {
            runCatching {
                existing.pause()
                state = AudioState.PAUSED
            }
        }
    }

    DisposableEffect(lifecycleOwner, audioUrl) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) {
                pause()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            releasePlayer()
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(text = "Listen to this story", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(4.dp))
            Text(
                text = when (state) {
                    AudioState.PREPARING -> "Loading narration…"
                    AudioState.PLAYING -> "Playing narrated audio"
                    AudioState.PAUSED -> "Paused"
                    AudioState.ERROR -> "Couldn't play audio right now. Try again."
                    AudioState.IDLE -> "Read aloud in the channel's narration voice."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                when (state) {
                    AudioState.PLAYING -> {
                        Button(onClick = { pause() }) { Text("Pause") }
                        OutlinedButton(onClick = { releasePlayer() }) { Text("Stop") }
                    }
                    AudioState.PREPARING -> {
                        OutlinedButton(onClick = { releasePlayer() }) { Text("Cancel") }
                    }
                    AudioState.PAUSED -> {
                        Button(onClick = { startOrResume() }) { Text("Resume") }
                        OutlinedButton(onClick = { releasePlayer() }) { Text("Stop") }
                    }
                    else -> {
                        Button(onClick = { startOrResume() }) { Text("Play audio") }
                    }
                }
            }
        }
    }
}
