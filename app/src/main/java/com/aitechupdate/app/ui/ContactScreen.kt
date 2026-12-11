package com.aitechupdate.app.ui

import android.content.Intent
import android.net.Uri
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * Dedicated contact page required by the Google Play News and Magazines
 * policy: easy to find (mail icon in the top bar on Home) and clearly
 * showing the developer's contact information.
 */
@Composable
fun ContactScreen() {
    val context = LocalContext.current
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
            text = "aitechupdatehq@gmail.com",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.clickable {
                val intent = Intent(Intent.ACTION_SENDTO).apply {
                    data = Uri.parse("mailto:aitechupdatehq@gmail.com")
                }
                context.startActivity(intent)
            }
        )
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "Website",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "https://aitechupdate.ca/contact",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.clickable {
                context.startActivity(
                    Intent(Intent.ACTION_VIEW, Uri.parse("https://aitechupdate.ca/contact"))
                )
            }
        )
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "Editorial guidelines",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "https://aitechupdate.ca/editorial-guidelines",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.clickable {
                context.startActivity(
                    Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("https://aitechupdate.ca/editorial-guidelines")
                    )
                )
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
