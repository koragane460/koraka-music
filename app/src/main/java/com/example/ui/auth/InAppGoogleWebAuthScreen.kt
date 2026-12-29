package com.example.ui.auth

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.net.Uri
import android.webkit.CookieManager
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ui.theme.LocalKorakaStrings
import com.google.firebase.FirebaseApp

private val ALLOWED_AUTH_HOST_SUFFIXES = listOf(
    "firebaseapp.com",
    "web.app",
    "accounts.google.com",
    "google.com",
    "googleusercontent.com",
    "googleapis.com",
    "gstatic.com",
    "firebaseio.com"
)

private fun isAllowedAuthUrl(uri: Uri?): Boolean {
    if (uri == null) return false
    if (!uri.scheme.equals("https", ignoreCase = true)) return false
    val host = uri.host?.lowercase() ?: return false
    return ALLOWED_AUTH_HOST_SUFFIXES.any { suffix ->
        host == suffix || host.endsWith(".$suffix")
    }
}

private fun buildFirebaseGoogleWebAuthUrl(context: android.content.Context): Pair<String, String>? {
    val app = FirebaseApp.getApps(context).firstOrNull() ?: return null
    val options = app.options
    val projectId = options.projectId?.takeIf { it.isNotBlank() } ?: return null
    val runtimeApiKey = options.apiKey.takeIf { it.isNotBlank() } ?: return null
    val authDomain = "$projectId.firebaseapp.com"
    val url = Uri.Builder()
        .scheme("https")
        .authority(authDomain)
        .appendEncodedPath("__/auth/handler")
        .appendQueryParameter("apiKey", runtimeApiKey)
        .appendQueryParameter("appName", "[DEFAULT]")
        .appendQueryParameter("authType", "signInViaRedirect")
        .appendQueryParameter("providerId", "google.com")
        .appendQueryParameter("scopes", "profile email")
        .appendQueryParameter("prompt", "select_account")
        .build()
        .toString()
    return url to authDomain
}

/**
 * Fullscreen in-app Google Web Login overlay.
 *
 * Uses a strictly scoped HTTPS WebView limited to Firebase Auth / Google Sign-In hosts.
 * Because Google OAuth sometimes blocks generic embedded WebViews with `disallowed_useragent`,
 * this screen automatically detects that condition and surfaces a seamless one-tap handoff to
 * Firebase's SHA-1-independent secure browser tab inside the same flow.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun InAppGoogleWebAuthScreen(
    onClose: () -> Unit,
    onLaunchSecureTabFallback: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val strings = LocalKorakaStrings.current
    val cs = MaterialTheme.colorScheme
    val isIndo = strings.actionClose.equals("Tutup", ignoreCase = true)

    BackHandler(onBack = onClose)

    val authTarget = remember(context) { buildFirebaseGoogleWebAuthUrl(context) }
    var currentHost by remember { mutableStateOf(authTarget?.second ?: "accounts.google.com") }
    var loadProgress by remember { mutableIntStateOf(0) }
    var isLoading by remember { mutableStateOf(authTarget != null) }
    var blockedOrErrorReason by remember { mutableStateOf<String?>(null) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            runCatching {
                webViewRef?.apply {
                    stopLoading()
                    clearHistory()
                    loadUrl("about:blank")
                    destroy()
                }
            }
            webViewRef = null
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(cs.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("in_app_google_web_auth_screen")
    ) {
        // Fullscreen Web Login Header
        Surface(
            color = cs.surface,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("web_auth_close_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = if (isIndo) "Tutup login web" else "Close web sign-in",
                        tint = cs.onSurface
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 4.dp)
                ) {
                    Text(
                        text = if (isIndo) "Login Google Web" else "Google Web Sign-In",
                        style = MaterialTheme.typography.titleSmall,
                        color = cs.onSurface,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = cs.primary,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = currentHost,
                            style = MaterialTheme.typography.labelSmall,
                            color = cs.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                IconButton(
                    onClick = {
                        blockedOrErrorReason = null
                        val target = authTarget?.first
                        if (target != null) {
                            isLoading = true
                            webViewRef?.loadUrl(target)
                        }
                    },
                    modifier = Modifier.testTag("web_auth_reload_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = if (isIndo) "Muat ulang" else "Reload",
                        tint = cs.onSurfaceVariant
                    )
                }

                IconButton(
                    onClick = {
                        onClose()
                        onLaunchSecureTabFallback()
                    },
                    modifier = Modifier.testTag("web_auth_secure_tab_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.OpenInBrowser,
                        contentDescription = if (isIndo) "Gunakan tab aman Firebase" else "Use Firebase secure tab",
                        tint = cs.primary
                    )
                }
            }
        }

        if (isLoading && loadProgress in 1..99) {
            LinearProgressIndicator(
                progress = { loadProgress / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp),
                color = cs.primary,
                trackColor = cs.surfaceVariant
            )
        }

        // Main content area
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when {
                authTarget == null -> {
                    WebAuthFallbackCard(
                        title = if (isIndo) "Konfigurasi Web Auth belum siap" else "Web Auth is not ready",
                        message = if (isIndo) {
                            "Data proyek Firebase belum ditemukan pada build ini. Coba masuk menggunakan Tab Aman Firebase."
                        } else {
                            "Firebase project configuration was not found in this build. Try Firebase Secure Tab sign-in."
                        },
                        isIndo = isIndo,
                        onLaunchSecureTab = {
                            onClose()
                            onLaunchSecureTabFallback()
                        },
                        onClose = onClose
                    )
                }

                blockedOrErrorReason != null -> {
                    WebAuthFallbackCard(
                        title = if (isIndo) "Google membatasi browser tertanam" else "Google restricted embedded browser",
                        message = blockedOrErrorReason.orEmpty(),
                        isIndo = isIndo,
                        onLaunchSecureTab = {
                            onClose()
                            onLaunchSecureTabFallback()
                        },
                        onClose = onClose
                    )
                }

                else -> {
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { ctx ->
                            WebView(ctx).apply {
                                val targetWebView = this
                                webViewRef = targetWebView
                                setBackgroundColor(android.graphics.Color.TRANSPARENT)
                                runCatching {
                                    CookieManager.getInstance().apply {
                                        setAcceptCookie(true)
                                        setAcceptThirdPartyCookies(targetWebView, true)
                                    }
                                }
                                settings.apply {
                                    javaScriptEnabled = true
                                    domStorageEnabled = true
                                    allowFileAccess = false
                                    allowContentAccess = false
                                    setSupportMultipleWindows(false)
                                    mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                                    cacheMode = WebSettings.LOAD_DEFAULT
                                }
                                webChromeClient = object : WebChromeClient() {
                                    override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                        loadProgress = newProgress
                                        if (newProgress >= 100) isLoading = false
                                    }
                                }
                                webViewClient = object : WebViewClient() {
                                    override fun shouldOverrideUrlLoading(
                                        view: WebView?,
                                        request: WebResourceRequest?
                                    ): Boolean {
                                        val uri = request?.url ?: return true
                                        val raw = uri.toString()
                                        if (raw.contains("disallowed_useragent", ignoreCase = true)) {
                                            blockedOrErrorReason = if (isIndo) {
                                                "Demi keamanan akun, Google menolak login di dalam WebView biasa. Ketuk tombol di bawah untuk menyelesaikan login via Tab Aman Firebase tanpa butuh SHA-1."
                                            } else {
                                                "For account security, Google blocks sign-in inside embedded WebViews. Tap below to continue with Firebase Secure Tab without requiring SHA-1."
                                            }
                                            return true
                                        }
                                        return !isAllowedAuthUrl(uri)
                                    }

                                    override fun onPageStarted(
                                        view: WebView?,
                                        url: String?,
                                        favicon: Bitmap?
                                    ) {
                                        isLoading = true
                                        val uri = url?.let { runCatching { Uri.parse(it) }.getOrNull() }
                                        uri?.host?.takeIf { it.isNotBlank() }?.let { currentHost = it }
                                        if (url != null && url.contains("disallowed_useragent", ignoreCase = true)) {
                                            blockedOrErrorReason = if (isIndo) {
                                                "Demi keamanan akun, Google menolak login di dalam WebView biasa. Ketuk tombol di bawah untuk menyelesaikan login via Tab Aman Firebase tanpa butuh SHA-1."
                                            } else {
                                                "For account security, Google blocks sign-in inside embedded WebViews. Tap below to continue with Firebase Secure Tab without requiring SHA-1."
                                            }
                                        }
                                    }

                                    override fun onPageFinished(view: WebView?, url: String?) {
                                        isLoading = false
                                        // Detect Google's embedded WebView block text OR blank white page
                                        view?.evaluateJavascript(
                                            "(function(){var t=((document.body&&document.body.innerText)||'').trim();if(t.indexOf('disallowed_useragent')>=0||t.indexOf('browser or app may not be secure')>=0||t.indexOf('browser atau aplikasi ini mungkin tidak aman')>=0)return 'BLOCKED';if(t.length===0&&(!document.querySelector('input,button,form')))return 'BLANK';return 'OK';})();"
                                        ) { result ->
                                            val clean = result?.trim('"')
                                            if (clean == "BLOCKED") {
                                                blockedOrErrorReason = if (isIndo) {
                                                    "Google mendeteksi browser tertanam dan meminta login melalui tab aman. Ketuk tombol di bawah untuk lanjut tanpa butuh SHA-1."
                                                } else {
                                                    "Google detected an embedded browser and requires a secure tab. Tap below to continue without requiring SHA-1."
                                                }
                                            } else if (clean == "BLANK") {
                                                blockedOrErrorReason = if (isIndo) {
                                                    "Halaman login web tampak kosong di browser tertanam. Lanjutkan lewat Tab Aman Firebase untuk menampilkan daftar akun Google langsung."
                                                } else {
                                                    "The embedded login page rendered blank. Continue via Firebase Secure Tab to show your Google account picker directly."
                                                }
                                            }
                                        }
                                    }

                                    override fun onReceivedError(
                                        view: WebView?,
                                        request: WebResourceRequest?,
                                        error: WebResourceError?
                                    ) {
                                        if (request?.isForMainFrame == true) {
                                            isLoading = false
                                            blockedOrErrorReason = if (isIndo) {
                                                "Halaman login tidak dapat dimuat (${error?.description ?: "koneksi terputus"}). Gunakan Tab Aman Firebase di bawah."
                                            } else {
                                                "Could not load the sign-in page (${error?.description ?: "network error"}). Use Firebase Secure Tab below."
                                            }
                                        }
                                    }

                                    override fun onReceivedHttpError(
                                        view: WebView?,
                                        request: WebResourceRequest?,
                                        errorResponse: WebResourceResponse?
                                    ) {
                                        if (request?.isForMainFrame == true &&
                                            (errorResponse?.statusCode == 403 || errorResponse?.statusCode == 400)
                                        ) {
                                            isLoading = false
                                            blockedOrErrorReason = if (isIndo) {
                                                "Google menolak permintaan WebView (${errorResponse.statusCode}). Gunakan Tab Aman Firebase untuk login lancar."
                                            } else {
                                                "Google rejected the WebView request (${errorResponse.statusCode}). Use Firebase Secure Tab to sign in smoothly."
                                            }
                                        }
                                    }

                                    override fun onRenderProcessGone(
                                        view: WebView?,
                                        detail: RenderProcessGoneDetail?
                                    ): Boolean {
                                        isLoading = false
                                        blockedOrErrorReason = if (isIndo) {
                                            "Sesi web terhenti. Ketuk tombol di bawah untuk lanjut melalui Tab Aman Firebase."
                                        } else {
                                            "The web session stopped. Tap below to continue with Firebase Secure Tab."
                                        }
                                        return true
                                    }
                                }
                                loadUrl(authTarget.first)
                            }
                        }
                    )

                    if (isLoading && loadProgress < 20) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(cs.background.copy(alpha = 0.7f)),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = cs.primary)
                        }
                    }
                }
            }
        }

        // Compact bottom helper bar offering instant switch to Firebase Secure Tab
        Surface(
            color = cs.surface,
            border = BorderStroke(0.5.dp, cs.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shield,
                    contentDescription = null,
                    tint = cs.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = if (isIndo) {
                        "Jika Google menolak login di sini, lanjut via Tab Aman."
                    } else {
                        "If Google blocks login here, switch to Secure Tab."
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = cs.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(
                    onClick = {
                        onClose()
                        onLaunchSecureTabFallback()
                    },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("web_auth_bottom_secure_tab_btn")
                ) {
                    Text(
                        text = if (isIndo) "Tab Aman" else "Secure Tab",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun WebAuthFallbackCard(
    title: String,
    message: String,
    isIndo: Boolean,
    onLaunchSecureTab: () -> Unit,
    onClose: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = cs.surfaceVariant,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(0.75.dp, cs.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shield,
                    contentDescription = null,
                    tint = cs.primary,
                    modifier = Modifier.size(40.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = cs.onSurface,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = cs.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = onLaunchSecureTab,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = cs.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("web_auth_fallback_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.OpenInBrowser,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isIndo) "Lanjutkan via Tab Aman Firebase" else "Continue via Firebase Secure Tab",
                        fontWeight = FontWeight.SemiBold
                    )
                }
                OutlinedButton(
                    onClick = onClose,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("web_auth_cancel_btn")
                ) {
                    Text(if (isIndo) "Kembali" else "Back")
                }
            }
        }
    }
}
