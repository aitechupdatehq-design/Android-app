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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.aitechupdate.app.data.ChannelLinks

@Composable
fun MoreScreen(
    onAbout: () -> Unit,
    onSettings: () -> Unit,
    onSaved: () -> Unit,
    onSupport: () -> Unit,
    onContact: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val version = runCatching {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName
    }.getOrNull() ?: "3.3.1"

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        MoreRow("About", "What the channel covers, and how stories are labelled", onAbout)
        MoreRow("Settings", "Text size, refresh, and feed status", onSettings)
        MoreRow("Saved stories", "Stories saved on this phone", onSaved)
        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
        MoreRow("Support the channel", "One-time donations on the web", onSupport)
        MoreRow("Contact", "Publisher details and editorial guidelines", onContact)
        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
        ListItem(
            supportingContent = { Text(version) }
        ) {
            Text("Version")
        }
        ListItem(
            supportingContent = { Text(ChannelLinks.HANDLE) }
        ) {
            Text("Channel")
        }
        Text(
            text = "Accounts, synced bookmarks, story alerts, and Plus membership are not in this Android build yet.",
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
