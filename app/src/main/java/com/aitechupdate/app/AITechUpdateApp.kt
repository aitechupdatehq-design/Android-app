package com.aitechupdate.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.aitechupdate.app.ui.ContactScreen
import com.aitechupdate.app.ui.FeedUiState
import com.aitechupdate.app.ui.FeedViewModel
import com.aitechupdate.app.ui.HomeScreen
import com.aitechupdate.app.ui.StoryDetailScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AITechUpdateApp(feedViewModel: FeedViewModel = viewModel()) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val route = backStackEntry?.destination?.route
    val onStory = route?.startsWith("story") == true
    val onContact = route == "contact"
    val onDetail = onStory || onContact

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        when {
                            onStory -> "Story"
                            onContact -> "Contact"
                            else -> "AI Tech Update"
                        }
                    )
                },
                navigationIcon = {
                    if (onDetail) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back"
                            )
                        }
                    }
                },
                actions = {
                    if (!onDetail) {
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
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("home") {
                HomeScreen(
                    viewModel = feedViewModel,
                    onStoryClick = { id -> navController.navigate("story/$id") }
                )
            }
            composable("contact") {
                ContactScreen()
            }
            composable(
                route = "story/{storyId}",
                arguments = listOf(navArgument("storyId") { type = NavType.StringType })
            ) { entry ->
                val storyId = entry.arguments?.getString("storyId")
                val story = storyId?.let { feedViewModel.storyById(it) }
                val state by feedViewModel.state.collectAsState()
                Box {
                    when {
                        story != null -> StoryDetailScreen(story = story)
                        state is FeedUiState.Loading ->
                            Text("Loading…", modifier = Modifier.padding())
                        else ->
                            Text("Story not found.", modifier = Modifier.padding())
                    }
                }
            }
        }
    }
}
