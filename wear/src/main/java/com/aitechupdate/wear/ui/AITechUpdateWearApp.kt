package com.aitechupdate.wear.ui

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.Card
import androidx.wear.compose.material3.CardDefaults
import androidx.wear.compose.material3.CircularProgressIndicator
import androidx.wear.compose.material3.ListHeader
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.lazy.rememberTransformationSpec
import androidx.wear.compose.material3.lazy.transformedHeight
import androidx.wear.compose.navigation.SwipeDismissableNavHost
import androidx.wear.compose.navigation.composable
import androidx.wear.compose.navigation.rememberSwipeDismissableNavController
import com.aitechupdate.app.data.Story
import com.aitechupdate.wear.ui.theme.Amber
import com.aitechupdate.wear.ui.theme.Lime
import com.aitechupdate.wear.ui.theme.Navy
import com.aitechupdate.wear.ui.theme.NavySurface
import com.aitechupdate.wear.ui.theme.OnNavyMuted

@Composable
fun AITechUpdateWearApp(viewModel: WearFeedViewModel = viewModel()) {
    val navController = rememberSwipeDismissableNavController()
    val state by viewModel.state.collectAsState()
    val refreshing by viewModel.refreshing.collectAsState()

    AppScaffold(modifier = Modifier.background(Navy)) {
        SwipeDismissableNavHost(
            navController = navController,
            startDestination = "feed"
        ) {
            composable("feed") {
                WearFeedScreen(
                    state = state,
                    refreshing = refreshing,
                    onRefresh = { viewModel.refresh() },
                    onStoryClick = { id -> navController.navigate("story/${Uri.encode(id)}") }
                )
            }
            composable(
                route = "story/{storyId}",
                arguments = listOf(navArgument("storyId") { type = NavType.StringType })
            ) { entry ->
                val storyId = entry.arguments?.getString("storyId")
                val story = (state as? WearFeedState.Loaded)?.stories?.firstOrNull { it.id == storyId }
                WearStoryScreen(story = story)
            }
        }
    }
}

@Composable
private fun WearFeedScreen(
    state: WearFeedState,
    refreshing: Boolean,
    onRefresh: () -> Unit,
    onStoryClick: (String) -> Unit
) {
    when (state) {
        is WearFeedState.Loading -> Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Navy),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }

        is WearFeedState.Error -> Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Navy)
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Couldn't load stories.",
                    style = MaterialTheme.typography.titleSmall,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = state.message,
                    fontSize = 11.sp,
                    color = OnNavyMuted,
                    textAlign = TextAlign.Center,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                Button(onClick = onRefresh) {
                    Text("Retry")
                }
            }
        }

        is WearFeedState.Loaded -> {
            val columnState = rememberTransformingLazyColumnState()
            val transformationSpec = rememberTransformationSpec()
            ScreenScaffold(scrollState = columnState) { contentPadding ->
                TransformingLazyColumn(
                    state = columnState,
                    contentPadding = contentPadding,
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        ListHeader(
                            modifier = Modifier
                                .fillMaxWidth()
                                .transformedHeight(this, transformationSpec),
                            transformation = SurfaceTransformation(transformationSpec)
                        ) {
                            Text(
                                text = "AI Tech Update",
                                color = Lime,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    if (state.offline) {
                        item {
                            Text(
                                text = "Offline — saved stories",
                                fontSize = 11.sp,
                                color = Amber,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 4.dp)
                            )
                        }
                    }
                    items(state.stories, key = { it.id }) { story ->
                        Card(
                            onClick = { onStoryClick(story.id) },
                            colors = CardDefaults.cardColors(containerColor = NavySurface),
                            modifier = Modifier
                                .fillMaxWidth()
                                .transformedHeight(this, transformationSpec),
                            transformation = SurfaceTransformation(transformationSpec)
                        ) {
                            WearLabelLine(story.resolvedLabel)
                            Text(
                                text = story.title,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                            Text(
                                text = story.formattedDate,
                                fontSize = 11.sp,
                                color = OnNavyMuted,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }
                    item {
                        Button(
                            onClick = onRefresh,
                            enabled = !refreshing,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp)
                                .transformedHeight(this, transformationSpec),
                            transformation = SurfaceTransformation(transformationSpec)
                        ) {
                            Text(if (refreshing) "Refreshing…" else "Refresh")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WearStoryScreen(story: Story?) {
    val columnState = rememberTransformingLazyColumnState()
    val transformationSpec = rememberTransformationSpec()

    ScreenScaffold(scrollState = columnState) { contentPadding ->
        TransformingLazyColumn(
            state = columnState,
            contentPadding = contentPadding,
            modifier = Modifier
                .fillMaxSize()
                .background(Navy)
        ) {
            if (story == null) {
                item {
                    Text(
                        text = "Story not found.",
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                return@TransformingLazyColumn
            }

            item {
                ListHeader(
                    modifier = Modifier
                        .fillMaxWidth()
                        .transformedHeight(this, transformationSpec),
                    transformation = SurfaceTransformation(transformationSpec)
                ) {
                    WearLabelLine(story.resolvedLabel)
                }
            }
            item {
                Text(
                    text = story.title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                Text(
                    text = "${story.formattedDate} · ${story.type.replaceFirstChar { it.uppercase() }}",
                    fontSize = 11.sp,
                    color = OnNavyMuted,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            val body = story.summary?.takeIf { it.isNotBlank() }
                ?: story.article?.takeIf { it.isNotBlank() }
            if (body != null) {
                item {
                    Text(
                        text = body.split(Regex("\\n\\s*\\n|\\n"))
                            .map { it.trim() }
                            .filter { it.isNotEmpty() }
                            .take(2)
                            .joinToString("\n\n"),
                        fontSize = 13.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp)
                    )
                }
            }
            if (story.audioUrl != null) {
                item {
                    Text(
                        text = "Narrated audio is available in the phone app.",
                        fontSize = 11.sp,
                        color = OnNavyMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp)
                    )
                }
            }
            item {
                Text(
                    text = "Open on phone or TV for the full story and video.",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Lime,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp)
                )
            }
        }
    }
}

@Composable
private fun WearLabelLine(label: String) {
    val color = when {
        label.contains("Confirmed", ignoreCase = true) -> Lime
        label.contains("Rumour", ignoreCase = true) || label.contains("Rumor", ignoreCase = true) -> Amber
        else -> OnNavyMuted
    }
    Text(
        text = label.uppercase(),
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        color = color
    )
}
