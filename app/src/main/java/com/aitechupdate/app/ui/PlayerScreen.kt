package com.aitechupdate.app.ui

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.view.View
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.aitechupdate.app.data.FeedLinkValidator

/**
 * YouTube requires an embedded player to identify the app with a Referer.
 * The value is the Android application ID, as YouTube documents for apps.
 */
private const val PLAYER_REFERER = "https://com.aitechupdate.app"

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun PlayerScreen(youtubeId: String, modifier: Modifier = Modifier) {
    val safeId = FeedLinkValidator.sanitizedYouTubeId(youtubeId)
    if (safeId == null) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text("This video isn't available.")
        }
        return
    }

    val activity = LocalContext.current as? Activity
    val lifecycleOwner = LocalLifecycleOwner.current
    val holder = remember(safeId) { PlayerHolder() }
    var fullscreen by remember(safeId) { mutableStateOf(false) }

    BackHandler(enabled = fullscreen) {
        holder.exitFullscreen()
    }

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
            modifier = modifier.fillMaxSize(),
            factory = { context ->
                val initiallyPaused = !lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
                holder.create(context, activity, safeId, initiallyPaused) { fullscreen = it }
            }
        )
    }
}

private class PlayerHolder {
    private var webView: WebView? = null
    private var container: FrameLayout? = null
    private var customView: View? = null
    private var customCallback: WebChromeClient.CustomViewCallback? = null
    private var activity: Activity? = null
    private var onFullscreen: (Boolean) -> Unit = {}
    private var isPaused: Boolean = false

    fun create(
        context: Context,
        activity: Activity?,
        youtubeId: String,
        initiallyPaused: Boolean,
        onFullscreen: (Boolean) -> Unit
    ): FrameLayout {
        this.activity = activity
        this.onFullscreen = onFullscreen
        if (initiallyPaused) {
            isPaused = true
        }
        val frame = FrameLayout(context)
        val player = WebView(context).apply {
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.mediaPlaybackRequiresUserGesture = false
            webViewClient = WebViewClient()
            webChromeClient = object : WebChromeClient() {
                override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                    if (view == null || callback == null) return
                    if (customView != null) {
                        callback.onCustomViewHidden()
                        return
                    }
                    customView = view
                    customCallback = callback
                    val host = this@PlayerHolder.activity?.window?.decorView as? ViewGroup
                    if (host != null) {
                        host.addView(
                            view,
                            ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                        )
                        setSystemBarsVisible(false)
                    } else {
                        frame.addView(
                            view,
                            FrameLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                        )
                    }
                    onFullscreen(true)
                }

                override fun onHideCustomView() {
                    exitFullscreen()
                }
            }
            loadDataWithBaseURL(
                PLAYER_REFERER,
                playerHtml(youtubeId),
                "text/html",
                "utf-8",
                null
            )
        }
        frame.addView(player)
        webView = player
        container = frame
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

    fun exitFullscreen() {
        val view = customView ?: return
        (view.parent as? ViewGroup)?.removeView(view)
        customCallback?.onCustomViewHidden()
        customView = null
        customCallback = null
        setSystemBarsVisible(true)
        onFullscreen(false)
    }

    fun destroy() {
        exitFullscreen()
        webView?.apply {
            if (isPaused) {
                resumeTimers()
            }
            stopLoading()
            loadUrl("about:blank")
            destroy()
        }
        webView = null
        container = null
        activity = null
    }

    private fun setSystemBarsVisible(visible: Boolean) {
        val window = activity?.window ?: return
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        if (visible) {
            controller.show(WindowInsetsCompat.Type.systemBars())
        } else {
            controller.hide(WindowInsetsCompat.Type.systemBars())
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }
}

private fun playerHtml(youtubeId: String): String = """
    <!DOCTYPE html>
    <html>
    <head>
      <meta name="viewport" content="width=device-width, initial-scale=1">
      <meta name="referrer" content="strict-origin-when-cross-origin">
      <style>
        html, body { margin: 0; padding: 0; background: #000; height: 100%; }
        iframe { border: 0; width: 100%; height: 100%; }
      </style>
    </head>
    <body>
      <iframe
        src="https://www.youtube-nocookie.com/embed/$youtubeId?playsinline=1&rel=0"
        allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; fullscreen"
        allowfullscreen>
      </iframe>
    </body>
    </html>
""".trimIndent()
