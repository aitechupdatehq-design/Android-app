package com.aitechupdate.app.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aitechupdate.app.billing.PlusProducts
import com.aitechupdate.app.data.ChannelLinks
import com.aitechupdate.app.data.IntentHelper
import com.aitechupdate.app.ui.components.LabelChip

@Composable
fun SupportScreen(viewModel: FeedViewModel, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val activity = context.findActivity()
    val config by viewModel.config.collectAsState()
    val plus by viewModel.membership.state.collectAsState()
    val showTrialCopy = config.plusShowTrialCopy && plus.hasMonthlyFreeTrial

    LaunchedEffect(Unit) {
        viewModel.membership.refresh()
    }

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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = PlusProducts.TITLE,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (plus.isSupporter) {
                        LabelChip("Supporter")
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = PlusProducts.INTRO,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(12.dp))
                PlusProducts.BENEFITS.forEach { benefit ->
                    Row(
                        modifier = Modifier.padding(vertical = 3.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(16.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = benefit,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))
                when {
                    plus.isSupporter -> {
                        Text(
                            text = "You're a supporter — thank you.",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = { open(ChannelLinks.PLAY_SUBSCRIPTIONS) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Manage your subscription")
                        }
                    }

                    plus.hasAnyPlan -> {
                        plus.monthlyPlan?.let { monthly ->
                            Button(
                                onClick = {
                                    activity?.let { viewModel.membership.purchase(it, monthly) }
                                },
                                enabled = !plus.isWorking && activity != null,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    if (showTrialCopy) {
                                        "Start free trial — then ${monthly.formattedPrice}/month"
                                    } else {
                                        "Subscribe — ${monthly.formattedPrice}/month"
                                    }
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                        }
                        plus.annualPlan?.let { annual ->
                            OutlinedButton(
                                onClick = {
                                    activity?.let { viewModel.membership.purchase(it, annual) }
                                },
                                enabled = !plus.isWorking && activity != null,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Subscribe — ${annual.formattedPrice}/year")
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = PlusProducts.ANNUAL_SAVINGS_NOTE,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        TextButton(
                            onClick = { viewModel.membership.restore() },
                            enabled = !plus.isWorking
                        ) {
                            Text("Restore Purchases")
                        }
                    }

                    plus.isLoadingProducts -> {
                        Text(
                            text = "Checking Google Play membership plans…",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    else -> {
                        Text(
                            text = "Membership isn't available right now — please check back soon.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(6.dp))
                        TextButton(
                            onClick = { viewModel.membership.restore() },
                            enabled = !plus.isWorking
                        ) {
                            Text("Restore Purchases")
                        }
                    }
                }

                plus.message?.let { feedback ->
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = feedback,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(Modifier.height(10.dp))
                Text(
                    text = PlusProducts.renewalDisclosure(showTrialCopy),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    TextButton(onClick = { open(ChannelLinks.PLAY_TERMS) }) {
                        Text("Terms of Use")
                    }
                    TextButton(onClick = { open(config.privacyUrl) }) {
                        Text("Privacy Policy")
                    }
                }
            }
        }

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
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
