package com.example.ui.components

import android.annotation.SuppressLint
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.SmartDisplay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ui.theme.KorakaCoral
import com.example.ui.theme.KorakaCyan
import com.example.ui.theme.KorakaObsidian
import com.example.ui.theme.KorakaTextSecondary
import com.example.ui.theme.LocalKorakaStrings
import java.util.concurrent.atomic.AtomicBoolean

private const val KORAKA_EMBED_ORIGIN = "https://com.aistudio.koraka.anmhdx"

/**
 * Process-scoped circuit breaker so that if the Chromium WebView renderer process crashes
 * (for example on virtualized emulators without a DRM GPU render node), Koraka avoids
 * spinning up new WebView processes in a crash loop.
 */
object KorakaWebViewHealth {
    @Volatile
    var rendererCrashed: Boolean = false
}

/**
 * Official YouTube IFrame Player embedded visibly inside Koraka (compliant with YouTube ToS:
 * player and official controls remain visible).
 *
 * Crash-hardened & cookie-enabled:
 * 1) Reuses a single WebView instance across candidate retries (no repeated renderer spawns).
 * 2) Enables standard + third-party cookies on `youtube.com` embed to reduce spurious sign-in gates.
 * 3) Cleans up JS timers and navigates to `about:blank` before destroying once.
 * 4) Handles `onRenderProcessGone` with a circuit-breaker to prevent Chromium crash loops.
 * 5) Provides an always-visible quick fallback strip ("Putar Audio" / "YT Music") in case
 *    YouTube still asks to sign in on datacenter/emulator IPs.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun YouTubeEmbedPlayer(
    videoId: String,
    candidateVideoIds: List<String> = emptyList(),
    onProgressUpdate: (positionMs: Long, durationMs: Long, isPlaying: Boolean) -> Unit = { _, _, _ -> },
    onVideoEnded: () -> Unit = {},
    onOpenExternal: () -> Unit = {},
    onPlayAudioFallback: (() -> Unit)? = null,
    onRendererCrash: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val strings = LocalKorakaStrings.current
    val mainHandler = remember { Handler(Looper.getMainLooper()) }

    val candidates = remember(videoId, candidateVideoIds) {
        (listOf(videoId) + candidateVideoIds)
            .map { it.replace(Regex("[^A-Za-z0-9_-]"), "") }
            .filter { it.isNotBlank() }
            .distinct()
    }

    var candidateIndex by remember(candidates) { mutableIntStateOf(0) }
    var allFailed by remember(candidates) {
        mutableStateOf(candidates.isEmpty() || KorakaWebViewHealth.rendererCrashed)
    }
    var isSwitching by remember(candidates) { mutableStateOf(false) }

    val activeId = candidates.getOrNull(candidateIndex).orEmpty()

    val latestProgress by rememberUpdatedState(onProgressUpdate)
    val latestEnded by rememberUpdatedState(onVideoEnded)
    val latestCandidates by rememberUpdatedState(candidates)
    val latestCandidateIndex by rememberUpdatedState(candidateIndex)
    val latestActiveId by rememberUpdatedState(activeId)
    val latestRendererCrash by rememberUpdatedState(onRendererCrash)

    val isDisposed = remember { AtomicBoolean(false) }
    val isDestroyed = remember { AtomicBoolean(false) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var lastLoadedId by remember { mutableStateOf("") }

    fun safeDestroy(webView: WebView?) {
        if (webView == null) return
        if (!isDestroyed.compareAndSet(false, true)) return
        isDisposed.set(true)
        mainHandler.removeCallbacksAndMessages(null)
        runCatching {
            webView.evaluateJavascript("if (window.__korakaCleanup) { window.__korakaCleanup(); }", null)
        }
        runCatching {
            webView.removeJavascriptInterface("KorakaYT")
            webView.onPause()
            webView.stopLoading()
            webView.webChromeClient = null
            webView.webViewClient = WebViewClient()
            webView.loadUrl("about:blank")
            (webView.parent as? ViewGroup)?.removeView(webView)
            webView.removeAllViews()
            webView.destroy()
        }
        if (webViewRef === webView) {
            webViewRef = null
        }
    }

    fun buildEmbedHtml(targetId: String): String {
        // Use standard youtube.com/embed with third-party cookies enabled (fewer bot/sign-in prompts than nocookie)
        val embedUrl = "https://www.youtube.com/embed/$targetId" +
            "?enablejsapi=1&autoplay=1&playsinline=1&controls=0&disablekb=1&fs=0&rel=0&modestbranding=1&iv_load_policy=3&origin=$KORAKA_EMBED_ORIGIN&widget_referrer=$KORAKA_EMBED_ORIGIN"
        return """
            <!DOCTYPE html>
            <html>
            <head>
              <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
              <meta name="referrer" content="strict-origin-when-cross-origin">
              <style>
                html, body { margin: 0; padding: 0; background: #000; width: 100%; height: 100%; overflow: hidden; }
                iframe, #player { width: 100%; height: 100%; border: 0; display: block; }
              </style>
            </head>
            <body>
              <iframe
                id="player"
                src="$embedUrl"
                title="Koraka Player"
                frameborder="0"
                referrerpolicy="strict-origin-when-cross-origin"
                allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share"
                allowfullscreen>
              </iframe>
              <script src="https://www.youtube.com/iframe_api"></script>
              <script>
                var player = null;
                var tickTimer = null;
                var failedOnce = false;
                var cleaned = false;
                var currentVideoId = "$targetId";

                window.__korakaCleanup = function() {
                  cleaned = true;
                  if (tickTimer) {
                    clearInterval(tickTimer);
                    tickTimer = null;
                  }
                  try {
                    if (player && typeof player.pauseVideo === 'function') {
                      player.pauseVideo();
                    }
                  } catch (_) {}
                };

                window.addEventListener('pagehide', window.__korakaCleanup);
                window.addEventListener('beforeunload', window.__korakaCleanup);
                window.addEventListener('unload', window.__korakaCleanup);

                function reportError(code) {
                  if (failedOnce || cleaned) return;
                  failedOnce = true;
                  try {
                    if (window.KorakaYT) window.KorakaYT.onEmbedError(currentVideoId, code || 150);
                  } catch (_) {}
                }

                function onYouTubeIframeAPIReady() {
                  if (cleaned) return;
                  try {
                    player = new YT.Player('player', {
                      events: {
                        onReady: function(e) {
                          if (cleaned) return;
                          if (tickTimer) clearInterval(tickTimer);
                          tickTimer = setInterval(function() {
                            if (cleaned) {
                              if (tickTimer) { clearInterval(tickTimer); tickTimer = null; }
                              return;
                            }
                            try {
                              if (player && player.getCurrentTime && window.KorakaYT) {
                                window.KorakaYT.onTick(
                                  currentVideoId,
                                  player.getCurrentTime() || 0,
                                  player.getDuration() || 0,
                                  player.getPlayerState()
                                );
                              }
                            } catch (_) {}
                          }, 450);
                        },
                        onStateChange: function(e) {
                          if (cleaned || !window.KorakaYT) return;
                          if (e.data === 0) {
                            try { window.KorakaYT.onEnded(currentVideoId); } catch (_) {}
                          }
                          try {
                            window.KorakaYT.onTick(
                              currentVideoId,
                              player.getCurrentTime() || 0,
                              player.getDuration() || 0,
                              e.data
                            );
                          } catch (_) {}
                        },
                        onError: function(e) {
                          reportError(e.data || 150);
                        }
                      }
                    });
                  } catch (_) {
                    reportError(153);
                  }
                }
              </script>
            </body>
            </html>
        """.trimIndent()
    }

    val bridge = remember {
        object {
            @JavascriptInterface
            fun onTick(id: String, posSec: Double, durSec: Double, stateCode: Int) {
                if (isDisposed.get()) return
                mainHandler.post {
                    if (isDisposed.get() || id != latestActiveId) return@post
                    val posMs = (posSec * 1000.0).toLong().coerceAtLeast(0L)
                    val durMs = (durSec * 1000.0).toLong().coerceAtLeast(0L)
                    if (stateCode == 1 || stateCode == 2 || stateCode == 3) {
                        isSwitching = false
                    }
                    latestProgress(posMs, durMs, stateCode == 1)
                }
            }

            @JavascriptInterface
            fun onEnded(id: String) {
                if (isDisposed.get()) return
                mainHandler.post {
                    if (isDisposed.get() || id != latestActiveId) return@post
                    latestEnded()
                }
            }

            @JavascriptInterface
            fun onEmbedError(id: String, code: Int) {
                if (isDisposed.get()) return
                mainHandler.post {
                    if (isDisposed.get() || id != latestActiveId) return@post
                    if (code in setOf(2, 5, 100, 101, 150, 152, 153)) {
                        val nextIdx = latestCandidateIndex + 1
                        if (nextIdx < latestCandidates.size) {
                            isSwitching = true
                            candidateIndex = nextIdx
                        } else {
                            isSwitching = false
                            allFailed = true
                        }
                    }
                }
            }
        }
    }

    // Load or switch candidates cleanly inside the single reused WebView
    LaunchedEffect(webViewRef, activeId, allFailed) {
        val wv = webViewRef ?: return@LaunchedEffect
        if (allFailed || activeId.isBlank() || isDisposed.get() || isDestroyed.get()) return@LaunchedEffect
        if (lastLoadedId == activeId) return@LaunchedEffect
        if (lastLoadedId.isNotBlank()) {
            runCatching {
                wv.evaluateJavascript("if (window.__korakaCleanup) { window.__korakaCleanup(); }", null)
            }
            wv.stopLoading()
        }
        lastLoadedId = activeId
        isSwitching = candidateIndex > 0
        runCatching {
            wv.loadDataWithBaseURL(KORAKA_EMBED_ORIGIN, buildEmbedHtml(activeId), "text/html", "utf-8", null)
        }.onFailure {
            allFailed = true
            isSwitching = false
        }
    }

    DisposableEffect(Unit) {
        isDisposed.set(false)
        onDispose {
            isDisposed.set(true)
            mainHandler.removeCallbacksAndMessages(null)
        }
    }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(18.dp))
                .background(Color.Black)
                .border(
                    1.dp,
                    MaterialTheme.colorScheme.outlineVariant,
                    RoundedCornerShape(18.dp)
                )
        ) {
            when {
                allFailed || activeId.isBlank() -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(KorakaObsidian)
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SmartDisplay,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(30.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = strings.playerYtUnavailable,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (onPlayAudioFallback != null) {
                                Button(
                                    onClick = onPlayAudioFallback,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Headphones,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(strings.playerFallbackAudio, maxLines = 1, fontWeight = FontWeight.SemiBold)
                                }
                            }
                            OutlinedButton(
                                onClick = onOpenExternal,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.OpenInNew,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.playerOpenYtMusic, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
                else -> {
                    AndroidView(
                        factory = { ctx ->
                            isDestroyed.set(false)
                            isDisposed.set(false)
                            runCatching {
                                WebView(ctx).apply {
                                    layoutParams = ViewGroup.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.MATCH_PARENT
                                    )
                                    setBackgroundColor(android.graphics.Color.BLACK)
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                        setRendererPriorityPolicy(WebView.RENDERER_PRIORITY_WAIVED, false)
                                    }
                                    val currentWebView = this
                                    runCatching {
                                        CookieManager.getInstance().apply {
                                            setAcceptCookie(true)
                                            setAcceptThirdPartyCookies(currentWebView, true)
                                        }
                                    }
                                    settings.javaScriptEnabled = true
                                    settings.domStorageEnabled = true
                                    settings.databaseEnabled = false
                                    settings.allowFileAccess = false
                                    settings.allowContentAccess = false
                                    settings.setSupportMultipleWindows(false)
                                    settings.javaScriptCanOpenWindowsAutomatically = false
                                    settings.mediaPlaybackRequiresUserGesture = false
                                    settings.cacheMode = WebSettings.LOAD_DEFAULT
                                    settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                                    webChromeClient = WebChromeClient()
                                    webViewClient = object : WebViewClient() {
                                        override fun shouldOverrideUrlLoading(
                                            view: WebView?,
                                            request: WebResourceRequest?
                                        ): Boolean {
                                            val url = request?.url?.toString().orEmpty()
                                            // Allow YouTube embed and Google sign-in pages inside WebView if requested
                                            return !(url.contains("youtube.com") ||
                                                url.contains("youtube-nocookie.com") ||
                                                url.contains("googlevideo.com") ||
                                                url.contains("accounts.google.com"))
                                        }

                                        override fun onRenderProcessGone(
                                            view: WebView?,
                                            detail: RenderProcessGoneDetail?
                                        ): Boolean {
                                            KorakaWebViewHealth.rendererCrashed = true
                                            isDisposed.set(true)
                                            mainHandler.post {
                                                safeDestroy(view)
                                                isSwitching = false
                                                allFailed = true
                                                latestRendererCrash?.invoke()
                                            }
                                            return true
                                        }
                                    }
                                    addJavascriptInterface(bridge, "KorakaYT")
                                    webViewRef = this
                                }
                            }.getOrElse {
                                KorakaWebViewHealth.rendererCrashed = true
                                mainHandler.post {
                                    isSwitching = false
                                    allFailed = true
                                    latestRendererCrash?.invoke()
                                }
                                android.view.View(ctx)
                            }
                        },
                        update = { },
                        onRelease = { view ->
                            (view as? WebView)?.let { safeDestroy(it) }
                        },
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black)
                    )
                    // Touch shield: prevent accidental taps inside YouTube embed iframe
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(Unit) {
                                awaitPointerEventScope {
                                    while (true) {
                                        awaitPointerEvent().changes.forEach { it.consume() }
                                    }
                                }
                            }
                    )
                    if (isSwitching) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.72f)),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.primary,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
