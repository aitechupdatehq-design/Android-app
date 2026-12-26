package com.aitechupdate.app

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.aitechupdate.app.data.UserLibrary
import com.aitechupdate.app.ui.AboutScreen
import com.aitechupdate.app.ui.ContactScreen
import com.aitechupdate.app.ui.FeedUiState
import com.aitechupdate.app.ui.FeedViewModel
import com.aitechupdate.app.ui.HomeScreen
import com.aitechupdate.app.ui.MoreScreen
import com.aitechupdate.app.ui.PlayerScreen
import com.aitechupdate.app.ui.ReadScreen
import com.aitechupdate.app.ui.SavedScreen
import com.aitechupdate.app.ui.SearchScreen
import com.aitechupdate.app.ui.SettingsScreen
import com.aitechupdate.app.ui.StoryDetailScreen
import com.aitechupdate.app.ui.SupportScreen
import com.aitechupdate.app.ui.WatchScreen

private data class TabDestination(
    val route: String,
    val label: String,
    val icon: ImageVector
)

private val tabs = listOf(
    TabDestination("home", "Home", Icons.Filled.Home),
    TabDestination("watch", "Watch", Icons.Filled.PlayArrow),
    TabDestination("read", "Read", Icons.AutoMirrored.Filled.MenuBook),
    TabDestination("search", "Search", Icons.Filled.Search),
    TabDestination("more", "More", Icons.Filled.MoreHoriz)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AITechUpdateApp(feedViewModel: FeedViewModel = viewModel()) {
    val textSize by feedViewModel.library.textSize.collectAsState()
    val density = LocalDensity.current
    val scale = when (textSize) {
        UserLibrary.TEXT_SMALL -> 0.9f
        UserLibrary.TEXT_LARGE -> 1.15f
        UserLibrary.TEXT_XLARGE -> 1.3f
        else -> 1f
    }

    CompositionLocalProvider(
        LocalDensity provides Density(density.density, density.fontScale * scale)
    ) {
        AppScaffold(feedViewModel)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppScaffold(feedViewModel: FeedViewModel) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val route = backStackEntry?.destination?.route
    val onTab = tabs.any { it.route == route }
    val savedIds by feedViewModel.library.savedIds.collectAsState()

    fun openStory(id: String) {
        navController.navigate("story/${android.net.Uri.encode(id)}")
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(titleFor(route)) },
                navigationIcon = {
                    if (!onTab) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back"
                            )
                        }
                    }
                },
                actions = {
                    if (onTab) {
                        IconButton(onClick = { navController.navigate("contact") }) {
                            Icon(
                                imageVector = Icons.Filled.Mail,
                                contentDescription = "Contact the developer"
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.primary
                )
            )
        },
        bottomBar = {
            if (onTab) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = route == tab.route,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("home") {
                HomeScreen(viewModel = feedViewModel, onStoryClick = ::openStory)
            }
            composable("watch") {
                WatchScreen(viewModel = feedViewModel, onStoryClick = ::openStory)
            }
            composable("read") {
                ReadScreen(viewModel = feedViewModel, onStoryClick = ::openStory)
            }
            composable("search") {
                SearchScreen(viewModel = feedViewModel, onStoryClick = ::openStory)
            }
            composable("more") {
                MoreScreen(
                    viewModel = feedViewModel,
                    onAbout = { navController.navigate("about") },
                    onSettings = { navController.navigate("settings") },
                    onSaved = { navController.navigate("saved") },
                    onSupport = { navController.navigate("support") },
                    onContact = { navController.navigate("contact") }
                )
            }
            composable("about") { AboutScreen(feedViewModel) }
            composable("settings") { SettingsScreen(feedViewModel) }
            composable("saved") {
                SavedScreen(viewModel = feedViewModel, onStoryClick = ::openStory)
            }
            composable("support") { SupportScreen(feedViewModel) }
            composable("contact") { ContactScreen(feedViewModel) }
            composable(
                route = "story/{storyId}",
                arguments = listOf(navArgument("storyId") { type = NavType.StringType })
            ) { entry ->
                val storyId = entry.arguments?.getString("storyId")
                val state by feedViewModel.state.collectAsState()
                val story = (state as? FeedUiState.Loaded)?.stories?.firstOrNull { it.id == storyId }
                when {
                    story != null -> StoryDetailScreen(
                        story = story,
                        saved = story.id in savedIds,
                        onToggleSaved = { feedViewModel.library.toggleSaved(story.id) },
                        onPlay = { youtubeId ->
                            navController.navigate("play/${android.net.Uri.encode(youtubeId)}")
                        }
                    )
                    state is FeedUiState.Loading -> Text("Loading…")
                    else -> Text("Story not found.")
                }
            }
            composable(
                route = "play/{youtubeId}",
                arguments = listOf(navArgument("youtubeId") { type = NavType.StringType })
            ) { entry ->
                val youtubeId = entry.arguments?.getString("youtubeId").orEmpty()
                PlayerScreen(youtubeId = youtubeId)
            }
        }
    }
}

private fun titleFor(route: String?): String = when {
    route == null -> "AI Tech Update"
    route.startsWith("story") -> "Story"
    route.startsWith("play") -> "Watch"
    route == "contact" -> "Contact"
    route == "about" -> "About"
    route == "settings" -> "Settings"
    route == "saved" -> "Saved"
    route == "support" -> "Support"
    route == "watch" -> "Watch"
    route == "read" -> "Read"
    route == "search" -> "Search"
    route == "more" -> "More"
    else -> "AI Tech Update"
}
