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
import android.content.Context
import android.view.View
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.math.roundToInt

private const val KORAKA_PERSIST_ORIGIN = "https://www.youtube.com"

data class PersistentYouTubeState(
    val activeVideoId: String = "",
    val candidates: List<String> = emptyList(),
    val candidateIndex: Int = 0,
    val shouldPlay: Boolean = false,
    val isReady: Boolean = false,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val hasFailedAll: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val loadNonce: Int = 0,
    val slotRectInRoot: Rect? = null,
    val slotVisible: Boolean = false
)

/**
 * Single process-scoped YouTube IFrame controller.
 * Keeps ONE pre-warmed WebView alive inside KorakaApp so closing NowPlaying fullscreen,
 * switching to Poster/Lyrics mode, or leaving the app for the Dynamic Island NEVER pauses,
 * destroys, or restarts the YouTube stream!
 */
object KorakaYouTubeBridge {
    private val _state = MutableStateFlow(PersistentYouTubeState())
    val state: StateFlow<PersistentYouTubeState> = _state.asStateFlow()

    @Volatile private var commandHandler: ((String) -> Unit)? = null
    @Volatile private var loadHandler: ((String) -> Unit)? = null

    @Volatile var onProgress: ((positionMs: Long, durationMs: Long, isPlaying: Boolean, isBuffering: Boolean) -> Unit)? = null
    @Volatile var onEnded: (() -> Unit)? = null
    @Volatile var onAllCandidatesFailed: (() -> Unit)? = null
    @Volatile var onCandidateChanged: ((newVideoId: String, index: Int, total: Int) -> Unit)? = null

    internal fun attachWebViewHandlers(
        onLoad: (String) -> Unit,
        onCommand: (String) -> Unit
    ) {
        loadHandler = onLoad
        commandHandler = onCommand
    }

    internal fun detachWebViewHandlers() {
        loadHandler = null
        commandHandler = null
    }

    fun loadTrack(videoId: String, fallbacks: List<String> = emptyList(), autoPlay: Boolean = true) {
        val cleanList = (listOf(videoId) + fallbacks)
            .map { it.replace(Regex("[^A-Za-z0-9_-]"), "") }
            .filter { it.isNotBlank() }
            .distinct()
        if (cleanList.isEmpty()) return
        val first = cleanList.first()
        val prev = _state.value
        val sameTrackPlaying = prev.activeVideoId == first && !prev.hasFailedAll && prev.shouldPlay
        _state.update {
            it.copy(
                activeVideoId = first,
                candidates = cleanList,
                candidateIndex = 0,
                shouldPlay = autoPlay,
                isPlaying = if (sameTrackPlaying) it.isPlaying else false,
                isBuffering = !sameTrackPlaying,
                hasFailedAll = false,
                positionMs = if (sameTrackPlaying) it.positionMs else 0L,
                durationMs = if (sameTrackPlaying) it.durationMs else 0L,
                loadNonce = if (sameTrackPlaying) it.loadNonce else it.loadNonce + 1
            )
        }
        if (!sameTrackPlaying) {
            loadHandler?.invoke(first)
        } else if (autoPlay) {
            play()
        }
    }

    fun tryNextCandidate(): Boolean {
        val cur = _state.value
        val nextIdx = cur.candidateIndex + 1
        if (nextIdx >= cur.candidates.size) {
            _state.update { it.copy(hasFailedAll = true, isBuffering = false, isPlaying = false) }
            onAllCandidatesFailed?.invoke()
            return false
        }
        val nextId = cur.candidates[nextIdx]
        _state.update {
            it.copy(
                activeVideoId = nextId,
                candidateIndex = nextIdx,
                isBuffering = true,
                isPlaying = false,
                hasFailedAll = false,
                positionMs = 0L,
                loadNonce = it.loadNonce + 1
            )
        }
        onCandidateChanged?.invoke(nextId, nextIdx, cur.candidates.size)
        loadHandler?.invoke(nextId)
        return true
    }

    fun updateSlot(rectInRoot: Rect?, visible: Boolean) {
        _state.update {
            if (it.slotRectInRoot == rectInRoot && it.slotVisible == visible) it
            else it.copy(slotRectInRoot = rectInRoot, slotVisible = visible)
        }
    }

    fun play() {
        _state.update { it.copy(shouldPlay = true) }
        commandHandler?.invoke("if(window.__korakaPlay) window.__korakaPlay();")
    }

    fun pause() {
        _state.update { it.copy(shouldPlay = false, isPlaying = false) }
        commandHandler?.invoke("if(window.__korakaPause) window.__korakaPause();")
    }

    fun togglePlayPause() {
        if (_state.value.isPlaying) pause() else play()
    }

    fun seekTo(positionMs: Long) {
        val sec = (positionMs / 1000.0).coerceAtLeast(0.0)
        _state.update { it.copy(positionMs = positionMs.coerceAtLeast(0L)) }
        commandHandler?.invoke("if(window.__korakaSeek) window.__korakaSeek($sec);")
    }

    fun stop() {
        _state.update {
            it.copy(
                activeVideoId = "",
                shouldPlay = false,
                isPlaying = false,
                isBuffering = false,
                hasFailedAll = false,
                positionMs = 0L,
                durationMs = 0L,
                slotVisible = false
            )
        }
        commandHandler?.invoke("if(window.__korakaStop) window.__korakaStop();")
    }

    internal fun onJsReady() {
        _state.update { it.copy(isReady = true) }
        val active = _state.value.activeVideoId
        if (active.isNotBlank() && _state.value.shouldPlay) {
            loadHandler?.invoke(active)
        }
    }

    internal fun onJsTick(videoId: String, posMs: Long, durMs: Long, stateCode: Int) {
        if (videoId != _state.value.activeVideoId) return
        val playing = stateCode == 1
        val buffering = stateCode == 3 || (stateCode == -1 && _state.value.shouldPlay)
        val effectiveDur = if (durMs > 0L) durMs else _state.value.durationMs
        _state.update {
            it.copy(
                positionMs = posMs,
                durationMs = effectiveDur,
                isPlaying = playing,
                isBuffering = buffering,
                hasFailedAll = false
            )
        }
        onProgress?.invoke(posMs, effectiveDur, playing, buffering)
    }

    internal fun onJsEnded(videoId: String) {
        if (videoId != _state.value.activeVideoId) return
        _state.update { it.copy(isPlaying = false, isBuffering = false) }
        onEnded?.invoke()
    }

    internal fun onJsError(videoId: String, code: Int) {
        if (videoId != _state.value.activeVideoId) return
        if (code in setOf(2, 5, 100, 101, 150, 152, 153)) {
            tryNextCandidate()
        }
    }
}

/**
 * Always-attached, pre-warmed WebView host placed at the root of KorakaApp.
 * Glides seamlessly into the 16:9 slot when NowPlayingScreen is in Video mode,
 * and shrinks to an invisible 1dp keepalive when minimized/Poster/Lyrics/backgrounded
 * so music NEVER stops or restarts!
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun KorakaPersistentYouTubeHost(modifier: Modifier = Modifier) {
    if (KorakaWebViewHealth.rendererCrashed) return

    val st by KorakaYouTubeBridge.state.collectAsState()
    val density = LocalDensity.current
    val mainHandler = remember { Handler(Looper.getMainLooper()) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var loadedInPlayer by remember { mutableStateOf("") }
    var isShellReady by remember { mutableStateOf(false) }

    val shellHtml = remember {
        """
            <!DOCTYPE html>
            <html>
            <head>
              <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
              <meta name="referrer" content="origin">
              <style>
                html, body { margin: 0; padding: 0; background: #000; width: 100%; height: 100%; overflow: hidden; }
                #player { width: 100%; height: 100%; border: 0; display: block; }
              </style>
            </head>
            <body>
              <div id="player"></div>
              <script src="https://www.youtube.com/iframe_api"></script>
              <script>
                var player = null;
                var tickTimer = null;
                var nudgeTimer = null;
                var currentVideoId = "";
                var pendingVideoId = "";
                var lastErrId = "";
                var tickIntervalMs = 240;

                function startTicker() {
                  if (tickTimer) clearInterval(tickTimer);
                  tickTimer = setInterval(function() {
                    try {
                      if (player && player.getCurrentTime && currentVideoId && window.KorakaYT) {
                        window.KorakaYT.onTick(
                          currentVideoId,
                          player.getCurrentTime() || 0,
                          player.getDuration() || 0,
                          player.getPlayerState()
                        );
                      }
                    } catch (_) {}
                  }, tickIntervalMs);
                }

                function schedulePlayNudge(vid) {
                  if (nudgeTimer) clearTimeout(nudgeTimer);
                  nudgeTimer = setTimeout(function() {
                    try {
                      if (!player || currentVideoId !== vid) return;
                      var st = player.getPlayerState ? player.getPlayerState() : -1;
                      if (st === -1 || st === 2 || st === 5) {
                        player.playVideo();
                      }
                    } catch (_) {}
                  }, 750);
                }

                window.__korakaSetBg = function(isBg) {
                  var nextMs = isBg ? 640 : 240;
                  if (nextMs !== tickIntervalMs) {
                    tickIntervalMs = nextMs;
                    if (tickTimer) startTicker();
                  }
                };

                window.__korakaLoad = function(videoId) {
                  if (!videoId) return;
                  currentVideoId = videoId;
                  lastErrId = "";
                  if (player && typeof player.loadVideoById === 'function') {
                    try {
                      if (player.unMute) player.unMute();
                      player.loadVideoById({ videoId: videoId, startSeconds: 0 });
                      player.playVideo();
                      startTicker();
                      schedulePlayNudge(videoId);
                      return;
                    } catch (_) {}
                  }
                  pendingVideoId = videoId;
                };

                window.__korakaPlay = function() {
                  try { if (player && player.playVideo) player.playVideo(); } catch (_) {}
                };
                window.__korakaPause = function() {
                  try { if (player && player.pauseVideo) player.pauseVideo(); } catch (_) {}
                };
                window.__korakaSeek = function(sec) {
                  try { if (player && player.seekTo) player.seekTo(sec, true); } catch (_) {}
                };
                window.__korakaStop = function() {
                  currentVideoId = "";
                  pendingVideoId = "";
                  if (nudgeTimer) { clearTimeout(nudgeTimer); nudgeTimer = null; }
                  try { if (player && player.stopVideo) player.stopVideo(); } catch (_) {}
                };

                function onYouTubeIframeAPIReady() {
                  try {
                    player = new YT.Player('player', {
                      width: '100%',
                      height: '100%',
                      host: '$KORAKA_PERSIST_ORIGIN',
                      playerVars: {
                        enablejsapi: 1,
                        autoplay: 1,
                        playsinline: 1,
                        controls: 0,
                        disablekb: 1,
                        fs: 0,
                        rel: 0,
                        modestbranding: 1,
                        iv_load_policy: 3,
                        origin: '$KORAKA_PERSIST_ORIGIN'
                      },
                      events: {
                        onReady: function(ev) {
                          try {
                            var ifr = ev && ev.target && ev.target.getIframe ? ev.target.getIframe() : null;
                            if (ifr) {
                              ifr.setAttribute('allow', 'autoplay; encrypted-media; picture-in-picture; fullscreen');
                            }
                          } catch (_) {}
                          startTicker();
                          if (window.KorakaYT) window.KorakaYT.onReady();
                          if (pendingVideoId) {
                            var vid = pendingVideoId;
                            pendingVideoId = "";
                            window.__korakaLoad(vid);
                          }
                        },
                        onStateChange: function(e) {
                          if (!window.KorakaYT || !currentVideoId) return;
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
                          if (!window.KorakaYT || !currentVideoId) return;
                          if (lastErrId === currentVideoId) return;
                          lastErrId = currentVideoId;
                          try { window.KorakaYT.onError(currentVideoId, e.data || 150); } catch (_) {}
                        }
                      }
                    });
                  } catch (_) {}
                }
              </script>
            </body>
            </html>
        """.trimIndent()
    }

    val jsBridge = remember {
        object {
            @JavascriptInterface
            fun onReady() {
                mainHandler.post {
                    isShellReady = true
                    KorakaYouTubeBridge.onJsReady()
                }
            }

            @JavascriptInterface
            fun onTick(id: String, posSec: Double, durSec: Double, stateCode: Int) {
                mainHandler.post {
                    KorakaYouTubeBridge.onJsTick(
                        videoId = id,
                        posMs = (posSec * 1000.0).toLong().coerceAtLeast(0L),
                        durMs = (durSec * 1000.0).toLong().coerceAtLeast(0L),
                        stateCode = stateCode
                    )
                }
            }

            @JavascriptInterface
            fun onEnded(id: String) {
                mainHandler.post { KorakaYouTubeBridge.onJsEnded(id) }
            }

            @JavascriptInterface
            fun onError(id: String, code: Int) {
                mainHandler.post { KorakaYouTubeBridge.onJsError(id, code) }
            }
        }
    }

    DisposableEffect(Unit) {
        KorakaYouTubeBridge.attachWebViewHandlers(
            onLoad = { vid ->
                mainHandler.post {
                    val wv = webViewRef ?: return@post
                    loadedInPlayer = vid
                    runCatching {
                        wv.resumeTimers()
                        wv.onResume()
                        wv.evaluateJavascript("if(window.__korakaLoad) window.__korakaLoad('$vid');", null)
                    }
                }
            },
            onCommand = { js ->
                mainHandler.post {
                    val wv = webViewRef ?: return@post
                    runCatching {
                        wv.resumeTimers()
                        wv.evaluateJavascript(js, null)
                    }
                }
            }
        )
        onDispose {
            KorakaYouTubeBridge.detachWebViewHandlers()
            mainHandler.removeCallbacksAndMessages(null)
        }
    }

    LaunchedEffect(isShellReady, st.activeVideoId, st.loadNonce) {
        if (isShellReady && st.activeVideoId.isNotBlank() && st.shouldPlay && loadedInPlayer != st.activeVideoId) {
            val wv = webViewRef ?: return@LaunchedEffect
            loadedInPlayer = st.activeVideoId
            runCatching {
                wv.evaluateJavascript("if(window.__korakaLoad) window.__korakaLoad('${st.activeVideoId}');", null)
            }
        }
    }

    // Watchdog: if YouTube player stays unstarted at 0ms for 3.2s, try next candidate (max 2 auto-attempts) or switch immediately to full audio mirror
    LaunchedEffect(st.activeVideoId, st.loadNonce, st.shouldPlay, st.isPlaying, st.positionMs, st.hasFailedAll) {
        if (st.shouldPlay && st.activeVideoId.isNotBlank() && !st.isPlaying && st.positionMs == 0L && !st.hasFailedAll) {
            delay(3_200L)
            val latest = KorakaYouTubeBridge.state.value
            if (latest.shouldPlay &&
                latest.activeVideoId == st.activeVideoId &&
                latest.loadNonce == st.loadNonce &&
                !latest.isPlaying &&
                latest.positionMs == 0L &&
                !latest.hasFailedAll
            ) {
                if (latest.candidateIndex >= 1) {
                    KorakaYouTubeBridge.onAllCandidatesFailed?.invoke()
                } else {
                    KorakaYouTubeBridge.tryNextCandidate()
                }
            }
        }
    }

    val rect = st.slotRectInRoot
    val showVisible = st.slotVisible && rect != null && st.activeVideoId.isNotBlank() && !st.hasFailedAll

    val boxModifier = if (showVisible && rect != null) {
        with(density) {
            modifier
                .offset { IntOffset(rect.left.roundToInt(), rect.top.roundToInt()) }
                .size(width = rect.width.toDp(), height = rect.height.toDp())
                .clip(RoundedCornerShape(18.dp))
                .background(Color.Black)
                .alpha(1f)
        }
    } else {
        // Keep WebView alive and decoding smoothly at 1dp alpha 0.01f (never destroyed or paused!)
        modifier
            .size(1.dp)
            .alpha(0.01f)
    }

    LaunchedEffect(showVisible, rect) {
        val wv = webViewRef ?: return@LaunchedEffect
        runCatching {
            wv.resumeTimers()
            wv.onResume()
            wv.requestLayout()
            wv.invalidate()
            wv.evaluateJavascript(
                "if(window.__korakaSetBg) window.__korakaSetBg(${!showVisible}); window.dispatchEvent(new Event('resize'));",
                null
            )
        }
    }

    Box(modifier = boxModifier) {
        AndroidView(
            factory = { ctx ->
                runCatching {
                    KeepAliveWebView(ctx).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        setBackgroundColor(android.graphics.Color.BLACK)
                        setLayerType(View.LAYER_TYPE_NONE, null)
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            setRendererPriorityPolicy(WebView.RENDERER_PRIORITY_IMPORTANT, false)
                        }
                        val currentWebView = this
                        runCatching {
                            CookieManager.getInstance().apply {
                                setAcceptCookie(true)
                                setAcceptThirdPartyCookies(currentWebView, true)
                            }
                        }
                        val baseUa = settings.userAgentString.orEmpty()
                        if (baseUa.isNotBlank()) {
                            settings.userAgentString = baseUa
                                .replace("; wv)", ")")
                                .replace("Version/4.0 ", "")
                        }
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.databaseEnabled = true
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
                                return !(url.contains("youtube.com") ||
                                    url.contains("youtube-nocookie.com") ||
                                    url.contains("googlevideo.com") ||
                                    url.contains("ytimg.com") ||
                                    url.contains("gstatic.com") ||
                                    url.contains("google.com"))
                            }

                            override fun onRenderProcessGone(
                                view: WebView?,
                                detail: RenderProcessGoneDetail?
                            ): Boolean {
                                KorakaWebViewHealth.rendererCrashed = true
                                mainHandler.post { KorakaYouTubeBridge.onAllCandidatesFailed?.invoke() }
                                return true
                            }
                        }
                        addJavascriptInterface(jsBridge, "KorakaYT")
                        loadDataWithBaseURL(KORAKA_PERSIST_ORIGIN, shellHtml, "text/html", "utf-8", KORAKA_PERSIST_ORIGIN)
                        webViewRef = this
                    }
                }.getOrElse {
                    KorakaWebViewHealth.rendererCrashed = true
                    mainHandler.post { KorakaYouTubeBridge.onAllCandidatesFailed?.invoke() }
                    View(ctx)
                }
            },
            update = { v ->
                (v as? WebView)?.let { wv ->
                    runCatching {
                        wv.resumeTimers()
                        wv.onResume()
                    }
                }
            },
            onRelease = { v ->
                (v as? WebView)?.let { wv ->
                    runCatching {
                        wv.removeJavascriptInterface("KorakaYT")
                        wv.stopLoading()
                        wv.loadUrl("about:blank")
                        (wv.parent as? ViewGroup)?.removeView(wv)
                        wv.destroy()
                    }
                    if (webViewRef === wv) webViewRef = null
                }
            },
            modifier = Modifier.fillMaxSize()
        )
        if (showVisible) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) {
                                awaitPointerEvent().changes.forEach { it.consume() }
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                if (!st.isPlaying && (st.isBuffering || st.positionMs == 0L)) {
                    CircularProgressIndicator(
                        color = Color(0xFFFF6B6B),
                        strokeWidth = 2.6.dp,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }
        }
    }
}

/**
 * Custom WebView that keeps audio & JS timers running smoothly when the user exits
 * Koraka to the home screen or other apps (no extra background permission prompt needed).
 */
private class KeepAliveWebView(context: Context) : WebView(context) {
    override fun onWindowVisibilityChanged(visibility: Int) {
        // Report VISIBLE to Chromium while audio is active so background YouTube playback never freezes
        val active = KorakaYouTubeBridge.state.value.shouldPlay &&
            KorakaYouTubeBridge.state.value.activeVideoId.isNotBlank()
        if (active && visibility != View.VISIBLE) {
            super.onWindowVisibilityChanged(View.VISIBLE)
        } else {
            super.onWindowVisibilityChanged(visibility)
        }
    }
}

