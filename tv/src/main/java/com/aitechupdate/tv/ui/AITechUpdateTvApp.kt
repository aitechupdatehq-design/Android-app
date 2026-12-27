package com.aitechupdate.tv.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusRestorer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.tv.material3.Border
import androidx.tv.material3.Button
import androidx.tv.material3.Card
import androidx.tv.material3.CardDefaults
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.OutlinedButton
import androidx.tv.material3.Surface
import androidx.tv.material3.Text
import coil3.compose.AsyncImage
import com.aitechupdate.app.billing.PlusPlan
import com.aitechupdate.app.billing.PlusProducts
import com.aitechupdate.app.billing.PlusUiState
import com.aitechupdate.app.data.ChannelLinks
import com.aitechupdate.app.data.FeedCategory
import com.aitechupdate.app.data.RemoteConfigSet
import com.aitechupdate.app.data.Story
import com.aitechupdate.tv.ui.theme.Amber
import com.aitechupdate.tv.ui.theme.Lime
import com.aitechupdate.tv.ui.theme.Navy
import com.aitechupdate.tv.ui.theme.NavySurface
import com.aitechupdate.tv.ui.theme.NavySurfaceHigh
import com.aitechupdate.tv.ui.theme.OnNavy
import com.aitechupdate.tv.ui.theme.OnNavyMuted

@Composable
fun AITechUpdateTvApp(viewModel: TvFeedViewModel = viewModel()) {
    val navController = rememberNavController()
    val state by viewModel.state.collectAsState()
    val config by viewModel.config.collectAsState()
    val refreshing by viewModel.refreshing.collectAsState()
    val category by viewModel.category.collectAsState()
    val plus by viewModel.membership.state.collectAsState()

    Surface(modifier = Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = "browse",
            modifier = Modifier
                .fillMaxSize()
                .background(Navy)
        ) {
            composable("browse") {
                TvBrowseScreen(
                    state = state,
                    config = config,
                    category = category,
                    refreshing = refreshing,
                    isSupporter = plus.isSupporter,
                    onSelectCategory = viewModel::selectCategory,
                    onRefresh = viewModel::refresh,
                    onOpenPlus = { navController.navigate("plus") },
                    onStoryClick = { id -> navController.navigate("story/${Uri.encode(id)}") }
                )
            }
            composable("plus") {
                TvPlusScreen(
                    plus = plus,
                    config = config,
                    onRefresh = { viewModel.membership.refresh() },
                    onPurchase = { activity, plan -> viewModel.membership.purchase(activity, plan) },
                    onRestore = { viewModel.membership.restore() },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(
                route = "story/{storyId}",
                arguments = listOf(navArgument("storyId") { type = NavType.StringType })
            ) { entry ->
                val storyId = entry.arguments?.getString("storyId")
                val story = (state as? TvFeedState.Loaded)?.stories?.firstOrNull { it.id == storyId }
                TvStoryDetailScreen(
                    story = story,
                    onPlay = { youtubeId -> navController.navigate("play/${Uri.encode(youtubeId)}") },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(
                route = "play/{youtubeId}",
                arguments = listOf(navArgument("youtubeId") { type = NavType.StringType })
            ) { entry ->
                val youtubeId = entry.arguments?.getString("youtubeId").orEmpty()
                TvPlayerScreen(youtubeId = youtubeId)
            }
        }
    }
}

@Composable
private fun TvBrowseScreen(
    state: TvFeedState,
    config: RemoteConfigSet,
    category: FeedCategory,
    refreshing: Boolean,
    isSupporter: Boolean,
    onSelectCategory: (FeedCategory) -> Unit,
    onRefresh: () -> Unit,
    onOpenPlus: () -> Unit,
    onStoryClick: (String) -> Unit
) {
    val retryFocus = remember { FocusRequester() }
    val firstChipFocus = remember { FocusRequester() }

    when (state) {
        is TvFeedState.Loading -> Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Navy),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Loading AI Tech Update…",
                style = MaterialTheme.typography.headlineSmall,
                color = Lime
            )
        }

        is TvFeedState.Error -> Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Navy)
                .padding(horizontal = 48.dp, vertical = 28.dp),
            contentAlignment = Alignment.Center
        ) {
            LaunchedEffect(Unit) {
                try { retryFocus.requestFocus() } catch (_: IllegalStateException) {}
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Couldn't load the latest stories.",
                    style = MaterialTheme.typography.headlineSmall,
                    color = OnNavy
                )
                Text(
                    text = state.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnNavyMuted
                )
                Button(
                    onClick = onRefresh,
                    modifier = Modifier.focusRequester(retryFocus)
                ) {
                    Text("Try again")
                }
            }
        }

        is TvFeedState.Loaded -> {
            LaunchedEffect(Unit) {
                try { firstChipFocus.requestFocus() } catch (_: IllegalStateException) {}
            }

            val recentVideos = state.stories.filter { story ->
                story.isVideo && story.youtubeId != null && when (category) {
                    FeedCategory.HOME -> !story.isShort
                    FeedCategory.SHORTS -> story.isShort
                    else -> story.category == category.feedValue && !story.isShort
                }
            }
            val shorts = state.stories.filter { it.isShort && it.youtubeId != null }
            val articles = state.stories.filter { story ->
                story.isArticle && (category == FeedCategory.HOME || story.category == category.feedValue)
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Navy),
                contentPadding = PaddingValues(top = 28.dp, bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                item {
                    Column(modifier = Modifier.padding(horizontal = 48.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Text(
                                text = "AI Tech Update",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = Lime
                            )
                            if (isSupporter) {
                                TvLabelChip("Supporter")
                            }
                            Text(
                                text = "${ChannelLinks.HANDLE} · no hype, no fluff",
                                style = MaterialTheme.typography.bodyMedium,
                                color = OnNavyMuted
                            )
                        }
                        if (state.offline) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Offline — showing saved stories",
                                style = MaterialTheme.typography.bodySmall,
                                color = Amber
                            )
                        }
                        config.activeBanner?.let { banner ->
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = banner.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Lime
                            )
                        }
                        Spacer(Modifier.height(16.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FeedCategory.entries.forEachIndexed { index, item ->
                                val selected = item == category
                                val chipModifier = if (index == 0) {
                                    Modifier.focusRequester(firstChipFocus)
                                } else {
                                    Modifier
                                }
                                if (selected) {
                                    Button(
                                        onClick = { onSelectCategory(item) },
                                        modifier = chipModifier
                                    ) {
                                        Text(item.tabTitle)
                                    }
                                } else {
                                    OutlinedButton(
                                        onClick = { onSelectCategory(item) },
                                        modifier = chipModifier
                                    ) {
                                        Text(item.tabTitle)
                                    }
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            OutlinedButton(
                                onClick = onRefresh,
                                enabled = !refreshing
                            ) {
                                Text(if (refreshing) "Refreshing…" else "Refresh")
                            }
                            OutlinedButton(onClick = onOpenPlus) {
                                Text(if (isSupporter) "Plus ✓" else "Plus")
                            }
                        }
                    }
                }

                if (recentVideos.isNotEmpty()) {
                    item {
                        TvStoryRail(
                            title = if (category == FeedCategory.SHORTS) "Shorts" else "Recent Videos",
                            stories = recentVideos,
                            onStoryClick = onStoryClick
                        )
                    }
                }

                if (category == FeedCategory.HOME && shorts.isNotEmpty()) {
                    item {
                        TvStoryRail(
                            title = "Shorts",
                            stories = shorts,
                            onStoryClick = onStoryClick
                        )
                    }
                }

                if (category != FeedCategory.SHORTS && articles.isNotEmpty()) {
                    item {
                        TvStoryRail(
                            title = "Latest Articles",
                            stories = articles,
                            onStoryClick = onStoryClick
                        )
                    }
                }

                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 48.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Merch store: ${config.merchStoreUrl.removePrefix("https://")}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Lime
                        )
                        Text(
                            text = config.merchTrackingNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = OnNavyMuted
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TvStoryRail(
    title: String,
    stories: List<Story>,
    onStoryClick: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            color = OnNavy,
            modifier = Modifier.padding(horizontal = 48.dp)
        )
        LazyRow(
            modifier = Modifier.focusRestorer(),
            contentPadding = PaddingValues(horizontal = 48.dp),
            horizontalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            items(stories, key = { "$title-${it.id}" }) { story ->
                TvStoryCard(
                    story = story,
                    onClick = { onStoryClick(story.id) }
                )
            }
        }
    }
}

@Composable
private fun TvStoryCard(
    story: Story,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.width(280.dp),
        colors = CardDefaults.colors(
            containerColor = NavySurface,
            focusedContainerColor = NavySurfaceHigh
        ),
        border = CardDefaults.border(
            focusedBorder = Border(
                border = BorderStroke(3.dp, Lime),
                shape = RoundedCornerShape(12.dp)
            )
        )
    ) {
        Column {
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
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .background(NavySurfaceHigh),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "AI Tech Update",
                        color = Lime,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                TvLabelChip(story.resolvedLabel)
                Text(
                    text = story.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = OnNavy,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${story.formattedDate} · ${story.type.replaceFirstChar { it.uppercase() }}",
                    style = MaterialTheme.typography.bodySmall,
                    color = OnNavyMuted
                )
            }
        }
    }
}

@Composable
private fun TvStoryDetailScreen(
    story: Story?,
    onPlay: (String) -> Unit,
    onBack: () -> Unit
) {
    val primaryFocus = remember { FocusRequester() }
    LaunchedEffect(story?.id) {
        try { primaryFocus.requestFocus() } catch (_: IllegalStateException) {}
    }

    if (story == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Navy)
                .padding(horizontal = 48.dp, vertical = 28.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("Story not found.", style = MaterialTheme.typography.headlineSmall, color = OnNavy)
                Button(onClick = onBack, modifier = Modifier.focusRequester(primaryFocus)) {
                    Text("Back")
                }
            }
        }
        return
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(Navy)
            .padding(horizontal = 48.dp, vertical = 32.dp),
        horizontalArrangement = Arrangement.spacedBy(32.dp)
    ) {
        Column(
            modifier = Modifier.weight(0.45f),
            verticalArrangement = Arrangement.spacedBy(16.dp)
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
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                val youtubeId = story.youtubeId
                if (youtubeId != null) {
                    Button(
                        onClick = { onPlay(youtubeId) },
                        modifier = Modifier.focusRequester(primaryFocus)
                    ) {
                        Text("Play video")
                    }
                    OutlinedButton(onClick = onBack) {
                        Text("Back")
                    }
                } else {
                    Button(
                        onClick = onBack,
                        modifier = Modifier.focusRequester(primaryFocus)
                    ) {
                        Text("Back")
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(0.55f)
                .widthIn(max = 680.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                story.labels.forEach { TvLabelChip(it) }
            }
            Text(
                text = story.title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = OnNavy
            )
            Text(
                text = "${story.formattedDate} · ${story.type.replaceFirstChar { it.uppercase() }}",
                style = MaterialTheme.typography.bodyMedium,
                color = OnNavyMuted
            )
            val body = story.article?.takeIf { it.isNotBlank() }
                ?: story.summary?.takeIf { it.isNotBlank() }
                ?: "This story was published as a video. Select Play video to watch it here."
            body.split(Regex("\\n\\s*\\n|\\n"))
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .forEach { paragraph ->
                    Text(
                        text = paragraph,
                        style = MaterialTheme.typography.bodyLarge,
                        color = OnNavy
                    )
                }
        }
    }
}

@Composable
private fun TvLabelChip(label: String) {
    val bg: Color
    val fg: Color
    val borderColor: Color?
    when {
        label.contains("Confirmed", ignoreCase = true) ||
            label.equals("Supporter", ignoreCase = true) -> {
            bg = Lime
            fg = Navy
            borderColor = null
        }
        label.contains("Rumour", ignoreCase = true) || label.contains("Rumor", ignoreCase = true) -> {
            bg = Amber
            fg = Navy
            borderColor = null
        }
        else -> {
            bg = Color.Transparent
            fg = Lime
            borderColor = Lime
        }
    }

    Box(
        modifier = Modifier
            .background(bg, RoundedCornerShape(50))
            .then(
                if (borderColor != null) {
                    Modifier.border(
                        width = 1.dp,
                        color = borderColor,
                        shape = RoundedCornerShape(50)
                    )
                } else {
                    Modifier
                }
            )
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = label.uppercase(),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = fg
        )
    }
}

@Composable
private fun TvPlusScreen(
    plus: PlusUiState,
    config: RemoteConfigSet,
    onRefresh: () -> Unit,
    onPurchase: (Activity, PlusPlan) -> Unit,
    onRestore: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val activity = context.findTvActivity()
    val primaryFocus = remember { FocusRequester() }
    val showTrialCopy = config.plusShowTrialCopy && plus.hasMonthlyFreeTrial

    LaunchedEffect(Unit) {
        onRefresh()
        try { primaryFocus.requestFocus() } catch (_: IllegalStateException) {}
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Navy)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 56.dp, vertical = 36.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = PlusProducts.TITLE,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = Lime
            )
            if (plus.isSupporter) {
                TvLabelChip("Supporter")
            }
        }

        Text(
            text = PlusProducts.INTRO,
            style = MaterialTheme.typography.bodyLarge,
            color = OnNavyMuted,
            modifier = Modifier.widthIn(max = 760.dp)
        )

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            PlusProducts.BENEFITS.forEach { benefit ->
                Text(
                    text = "✓  $benefit",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnNavy,
                    modifier = Modifier.widthIn(max = 760.dp)
                )
            }
        }

        Spacer(Modifier.height(6.dp))

        when {
            plus.isSupporter -> {
                Text(
                    text = "You're a supporter — thank you.",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Lime
                )
                Text(
                    text = "Manage or cancel anytime in Google Play subscription settings.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnNavyMuted
                )
                OutlinedButton(
                    onClick = onBack,
                    modifier = Modifier.focusRequester(primaryFocus)
                ) {
                    Text("Back")
                }
            }

            plus.hasAnyPlan -> {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    plus.monthlyPlan?.let { monthly ->
                        Button(
                            onClick = { activity?.let { onPurchase(it, monthly) } },
                            enabled = !plus.isWorking && activity != null,
                            modifier = Modifier.focusRequester(primaryFocus)
                        ) {
                            Text(
                                if (showTrialCopy) {
                                    "Start free trial — ${monthly.formattedPrice}/mo"
                                } else {
                                    "Subscribe — ${monthly.formattedPrice}/mo"
                                }
                            )
                        }
                    }
                    plus.annualPlan?.let { annual ->
                        val mod = if (plus.monthlyPlan == null) {
                            Modifier.focusRequester(primaryFocus)
                        } else {
                            Modifier
                        }
                        OutlinedButton(
                            onClick = { activity?.let { onPurchase(it, annual) } },
                            enabled = !plus.isWorking && activity != null,
                            modifier = mod
                        ) {
                            Text("Subscribe — ${annual.formattedPrice}/yr")
                        }
                    }
                    OutlinedButton(
                        onClick = onRestore,
                        enabled = !plus.isWorking
                    ) {
                        Text("Restore Purchases")
                    }
                    OutlinedButton(onClick = onBack) {
                        Text("Back")
                    }
                }
                if (plus.annualPlan != null) {
                    Text(
                        text = PlusProducts.ANNUAL_SAVINGS_NOTE,
                        style = MaterialTheme.typography.bodySmall,
                        color = OnNavyMuted
                    )
                }
            }

            else -> {
                Text(
                    text = if (plus.isLoadingProducts) {
                        "Checking Google Play membership plans…"
                    } else {
                        "Membership isn't available right now — please check back soon."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnNavyMuted
                )
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    OutlinedButton(
                        onClick = onRestore,
                        enabled = !plus.isWorking,
                        modifier = Modifier.focusRequester(primaryFocus)
                    ) {
                        Text("Restore Purchases")
                    }
                    OutlinedButton(onClick = onBack) {
                        Text("Back")
                    }
                }
            }
        }

        plus.message?.let { feedback ->
            Text(
                text = feedback,
                style = MaterialTheme.typography.bodyMedium,
                color = Lime
            )
        }

        Text(
            text = PlusProducts.renewalDisclosure(showTrialCopy),
            style = MaterialTheme.typography.bodySmall,
            color = OnNavyMuted,
            modifier = Modifier.widthIn(max = 760.dp)
        )
    }
}

private tailrec fun Context.findTvActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findTvActivity()
    else -> null
}
