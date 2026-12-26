package com.aitechupdate.app.data

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

/**
 * Safely launches external intents (browser, email, share chooser) so devices
 * without a matching handler — such as TV boxes or minimal Android installs —
 * show a short message instead of crashing with ActivityNotFoundException.
 */
object IntentHelper {
    fun openExternalUrl(context: Context, url: String): Boolean {
        val safeUrl = FeedLinkValidator.sanitizedHttpsUrl(url) ?: return false
        return launch(
            context = context,
            intent = Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl)),
            fallbackMessage = "No app available to open this link."
        )
    }

    fun openEmail(context: Context, email: String): Boolean = launch(
        context = context,
        intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$email")),
        fallbackMessage = "No email app is installed on this device."
    )

    fun shareText(context: Context, subject: String, text: String, chooserTitle: String): Boolean {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        return launch(
            context = context,
            intent = Intent.createChooser(intent, chooserTitle),
            fallbackMessage = "No app available to share this story."
        )
    }

    private fun launch(context: Context, intent: Intent, fallbackMessage: String): Boolean =
        try {
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, fallbackMessage, Toast.LENGTH_SHORT).show()
            false
        }
}
