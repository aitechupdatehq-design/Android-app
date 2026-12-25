package com.aitechupdate.tv.ui

import android.annotation.SuppressLint
import android.content.Context
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.tv.material3.Text
import com.aitechupdate.app.data.FeedLinkValidator
import com.aitechupdate.tv.ui.theme.Navy

private const val PLAYER_REFERER = "https://com.aitechupdate.app"

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun TvPlayerScreen(youtubeId: String, modifier: Modifier = Modifier) {
    val safeId = FeedLinkValidator.sanitizedYouTubeId(youtubeId)
    if (safeId == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(Navy),
            contentAlignment = Alignment.Center
        ) {
            Text("This video isn't available.")
        }
        return
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    val holder = remember(safeId) { TvPlayerHolder() }

    DisposableEffect(lifecycleOwner, holder) {
        if (!lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            holder.pause()
        } else {
            holder.resume()
        }
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> holder.pause()
                Lifecycle.Event.ON_RESUME -> holder.resume()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            holder.destroy()
        }
    }

    key(safeId) {
        AndroidView(
            modifier = modifier
                .fillMaxSize()
                .background(Navy),
            factory = { context ->
                val initiallyPaused = !lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
                holder.create(context, safeId, initiallyPaused)
            }
        )
    }
}

private class TvPlayerHolder {
    private var webView: WebView? = null
    private var isPaused: Boolean = false

    fun create(context: Context, youtubeId: String, initiallyPaused: Boolean): FrameLayout {
        if (initiallyPaused) {
            isPaused = true
        }
        val frame = FrameLayout(context)
        val player = WebView(context).apply {
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            isFocusable = true
            isFocusableInTouchMode = true
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.mediaPlaybackRequiresUserGesture = false
            webViewClient = WebViewClient()
            webChromeClient = WebChromeClient()
            loadDataWithBaseURL(
                PLAYER_REFERER,
                tvPlayerHtml(youtubeId),
                "text/html",
                "utf-8",
                null
            )
            requestFocus()
        }
        frame.addView(player)
        webView = player
        if (isPaused) {
            player.onPause()
            player.pauseTimers()
        }
        return frame
    }

    fun pause() {
        isPaused = true
        webView?.onPause()
        webView?.pauseTimers()
    }

    fun resume() {
        isPaused = false
        webView?.onResume()
        webView?.resumeTimers()
    }

    fun destroy() {
        webView?.apply {
            if (isPaused) {
                resumeTimers()
            }
            stopLoading()
            loadUrl("about:blank")
            destroy()
        }
        webView = null
    }
}

private fun tvPlayerHtml(youtubeId: String): String = """
    <!DOCTYPE html>
    <html>
    <head>
      <meta name="viewport" content="width=device-width, initial-scale=1">
      <meta name="referrer" content="strict-origin-when-cross-origin">
      <style>
        html, body { margin: 0; padding: 0; background: #000; height: 100%; overflow: hidden; }
        iframe { border: 0; width: 100%; height: 100%; }
      </style>
    </head>
    <body>
      <iframe
        src="https://www.youtube-nocookie.com/embed/$youtubeId?autoplay=1&playsinline=1&rel=0"
        allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; fullscreen"
        allowfullscreen>
      </iframe>
    </body>
    </html>
""".trimIndent()
