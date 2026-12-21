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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.aitechupdate.app.data.ChannelLinks

@Composable
fun SupportScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current

    fun open(url: String) {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text(text = "Support AI Tech Update", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(12.dp))
        Text(
            text = "The channel is free for everyone, and it stays that way. If it has helped you, a one-time donation helps keep it going — no hype, no pressure.",
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(Modifier.height(20.dp))
        Text(text = "Donate once", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        Text(
            text = "One-time support, handled securely on the web.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(12.dp))
        Button(onClick = { open(ChannelLinks.DONATE_CARD) }, modifier = Modifier.fillMaxWidth()) {
            Text("Donate by card")
        }
        Spacer(Modifier.height(8.dp))
        OutlinedButton(onClick = { open(ChannelLinks.DONATE_PAYPAL) }, modifier = Modifier.fillMaxWidth()) {
            Text("Donate with PayPal")
        }
        Spacer(Modifier.height(20.dp))
        Text(
            text = "Plus membership is not offered in the Android app yet.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
