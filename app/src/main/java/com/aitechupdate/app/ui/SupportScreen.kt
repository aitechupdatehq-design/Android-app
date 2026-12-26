package com.aitechupdate.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.aitechupdate.app.data.IntentHelper

@Composable
fun SupportScreen(viewModel: FeedViewModel, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val config by viewModel.config.collectAsState()

    fun open(url: String) {
        IntentHelper.openExternalUrl(context, url)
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
            text = config.supportIntro,
            style = MaterialTheme.typography.bodyLarge
        )

        Spacer(Modifier.height(20.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "Merch store", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Tees, hoodies, mugs, desk mats, phone cases, and seasonal gear — made to order in Canada. Prices are CAD before tax, with shipping calculated at checkout from Printful's actual rates.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = { open(config.merchStoreUrl) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Shop merch store")
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = config.merchTrackingNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(Modifier.height(20.dp))
        Text(text = "Donate once", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        Text(
            text = config.donateSubtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(12.dp))
        Button(onClick = { open(config.donateCardUrl) }, modifier = Modifier.fillMaxWidth()) {
            Text("Donate by card")
        }
        Spacer(Modifier.height(8.dp))
        OutlinedButton(onClick = { open(config.donatePayPalUrl) }, modifier = Modifier.fillMaxWidth()) {
            Text("Donate with PayPal")
        }

        Spacer(Modifier.height(20.dp))
        Text(text = "Help & policies", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(6.dp))
        Text(
            text = config.helpSubtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(10.dp))
        OutlinedButton(
            onClick = { IntentHelper.openEmail(context, config.supportEmail) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Email the team")
        }
        Spacer(Modifier.height(8.dp))
        OutlinedButton(
            onClick = { open(config.privacyUrl) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Privacy policy")
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = "Plus membership is not offered in the Android app yet.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
