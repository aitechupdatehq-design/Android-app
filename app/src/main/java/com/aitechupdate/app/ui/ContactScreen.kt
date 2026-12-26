package com.aitechupdate.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aitechupdate.app.data.ChannelLinks
import com.aitechupdate.app.data.IntentHelper

/**
 * Dedicated contact page required by the Google Play News and Magazines
 * policy: easy to find (mail icon in the top bar on Home) and clearly
 * showing the developer's contact information.
 */
@Composable
fun ContactScreen(viewModel: FeedViewModel) {
    val context = LocalContext.current
    val config by viewModel.config.collectAsState()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text(
            text = "Contact",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "AI Tech Update is developed and published by:",
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Andrew MacKenzie (AiTechUpdate)\nHamilton, Canada",
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "Email",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = config.supportEmail,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.clickable {
                IntentHelper.openEmail(context, config.supportEmail)
            }
        )
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "Website",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = config.supportUrl,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.clickable {
                IntentHelper.openExternalUrl(context, config.supportUrl)
            }
        )
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "Editorial guidelines",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = ChannelLinks.EDITORIAL,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.clickable {
                IntentHelper.openExternalUrl(context, ChannelLinks.EDITORIAL)
            }
        )
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "Privacy policy",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = config.privacyUrl,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.clickable {
                IntentHelper.openExternalUrl(context, config.privacyUrl)
            }
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "All content in this app is generated using AI and reviewed " +
                "before publication. Stories are labelled Confirmed, Reported, " +
                "or Rumour based on their sourcing — no hype, no fluff.",
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
