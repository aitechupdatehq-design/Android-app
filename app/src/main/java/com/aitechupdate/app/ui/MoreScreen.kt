package com.aitechupdate.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.aitechupdate.app.data.ChannelLinks
import com.aitechupdate.app.data.IntentHelper

@Composable
fun MoreScreen(
    viewModel: FeedViewModel,
    onAbout: () -> Unit,
    onSettings: () -> Unit,
    onSaved: () -> Unit,
    onSupport: () -> Unit,
    onContact: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val config by viewModel.config.collectAsState()
    val plus by viewModel.membership.state.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        MoreRow("About", "What the channel covers, and how stories are labelled", onAbout)
        MoreRow("Settings", "Text size, refresh, and feed status", onSettings)
        MoreRow("Saved stories", "Stories saved on this phone", onSaved)
        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
        MoreRow("Merch store", "Made-to-order tees, hoodies, mugs, and gear", {
            IntentHelper.openExternalUrl(context, config.merchStoreUrl)
        })
        MoreRow(
            title = "AI Tech Update Plus & Support",
            subtitle = if (plus.isSupporter) {
                "Supporter active · merch, one-time donations, and help"
            } else {
                "Monthly or annual Plus membership, merch, donations, and help"
            },
            onClick = onSupport
        )
        MoreRow("Contact", "Publisher details and editorial guidelines", onContact)
        MoreRow("Privacy policy", "How this app handles data on your device", {
            IntentHelper.openExternalUrl(context, config.privacyUrl)
        })
        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
        ListItem(
            supportingContent = { Text(ChannelLinks.HANDLE) }
        ) {
            Text("Channel")
        }
        Text(
            text = "Accounts, synced bookmarks, and push story alerts are still ahead.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Composable
private fun MoreRow(title: String, subtitle: String, onClick: () -> Unit) {
    ListItem(
        supportingContent = { Text(subtitle) },
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Text(title)
    }
}
