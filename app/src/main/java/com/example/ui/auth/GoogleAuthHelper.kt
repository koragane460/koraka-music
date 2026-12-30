package com.example.ui.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import android.os.Build
import android.os.SystemClock
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.security.MessageDigest

tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

private fun resolveDefaultWebClientId(context: Context): String? =
    runCatching { context.getString(R.string.default_web_client_id) }
        .getOrNull()
        ?.takeIf { it.isNotBlank() }

/**
 * Developer diagnostic helper (logged only to Logcat — never exposed in end-user UI).
 */
@Suppress("DEPRECATION")
private fun getAppSigningSha1(context: Context): String? = runCatching {
    val pm = context.packageManager
    val sigBytes = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        val info = pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNING_CERTIFICATES)
        val signingInfo = info.signingInfo ?: return null
        val certs = if (signingInfo.hasMultipleSigners()) {
            signingInfo.apkContentsSigners
        } else {
            signingInfo.signingCertificateHistory
        }
        certs?.firstOrNull()?.toByteArray()
    } else {
        val info = pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNATURES)
        info.signatures?.firstOrNull()?.toByteArray()
    } ?: return null

    MessageDigest.getInstance("SHA-1")
        .digest(sigBytes)
        .joinToString(":") { "%02X".format(it) }
}.getOrNull()

internal const val AMBIGUOUS_CANCEL_THRESHOLD_MS = 900L

internal fun isGenuineUserCancel(detail: String): Boolean {
    val lower = detail.lowercase()
    val systemFailureTokens = listOf(
        "reauth",
        "[16]",
        "28444",
        "10:",
        "developer",
        "certificate",
        "hash",
        "network",
        "internal",
        "unavailable",
        "timeout",
        "error",
        "failed",
        "no credential",
        "invalid"
    )
    if (systemFailureTokens.any { lower.contains(it) }) return false
    return lower.isBlank() ||
        lower.contains("activity is cancelled by the user") ||
        lower.contains("canceled by user") ||
        lower.contains("cancelled by user") ||
        lower.contains("user canceled") ||
        lower.contains("user cancelled")
}

internal fun shouldAttemptAccountPickerFallback(
    detail: String,
    hasTriedFallback: Boolean
): Boolean {
    if (hasTriedFallback) return false
    return !isGenuineUserCancel(detail)
}

internal fun resolveCancellationMessage(
    detail: String,
    elapsedMs: Long,
    apkSha1: String? = null
): String {
    if (!isGenuineUserCancel(detail)) {
        return friendlyAuthError(detail, apkSha1)
    }
    return if (elapsedMs >= AMBIGUOUS_CANCEL_THRESHOLD_MS) {
        val shaHint = apkSha1?.takeIf { it.isNotBlank() }?.let { "\nSHA-1 APK ini: $it" }.orEmpty()
        "Gagal memverifikasi akun Google setelah dipilih. Jika tertutup sendiri saat loading, konfigurasi OAuth/SHA-1 Firebase belum cocok.$shaHint"
    } else {
        "Login dibatalkan."
    }
}

private fun friendlyAuthError(detail: String, apkSha1: String? = null): String = when {
    detail.contains("network", ignoreCase = true) ||
        detail.contains("connection", ignoreCase = true) ||
        detail.contains("timeout", ignoreCase = true) ->
        "Koneksi bermasalah. Periksa jaringan internetmu lalu coba lagi."
    detail.contains("28444") ||
        detail.contains("DEVELOPER_ERROR", ignoreCase = true) ||
        detail.contains("certificate", ignoreCase = true) ||
        detail.contains("hash", ignoreCase = true) ||
        detail.contains("10:") -> {
        val shaHint = apkSha1?.takeIf { it.isNotBlank() }?.let { "\nSHA-1 APK ini: $it" }.orEmpty()
        "Layanan login Google belum cocok dengan konfigurasi Firebase (OAuth/SHA-1).$shaHint"
    }
    detail.contains("reauth", ignoreCase = true) ||
        detail.contains("[16]") ->
        "Sesi akun Google perlu disegarkan. Ketuk ulang untuk memilih akun."
    detail.contains("no credentials", ignoreCase = true) ->
        "Belum ada akun Google di perangkat ini."
    isGenuineUserCancel(detail) ->
        "Login dibatalkan."
    else ->
        "Tidak dapat masuk dengan Google saat ini. Coba lagi ya."
}

suspend fun attemptAutoSignIn(context: Context): FirebaseUser? {
    if (FirebaseApp.getApps(context).isEmpty()) return null
    val existing = runCatching { Firebase.auth.currentUser }.getOrNull()
    if (existing != null) return existing

    val activity = context.findActivity() ?: return null
    if (activity.isFinishing || activity.isDestroyed) return null
    val serverClientId = resolveDefaultWebClientId(context) ?: return null

    val credentialManager = CredentialManager.create(activity)
    val googleIdOption = GetGoogleIdOption.Builder()
        .setServerClientId(serverClientId)
        .setFilterByAuthorizedAccounts(true)
        .setAutoSelectEnabled(true)
        .build()

    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()

    return try {
        val result = credentialManager.getCredential(activity, request)
        val credential = result.credential
        if (credential is CustomCredential &&
            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            val tokenCred = GoogleIdTokenCredential.createFrom(credential.data)
            val firebaseCred = GoogleAuthProvider.getCredential(tokenCred.idToken, null)
            Firebase.auth.signInWithCredential(firebaseCred).await().user
        } else {
            null
        }
    } catch (e: CancellationException) {
        throw e
    } catch (_: NoCredentialException) {
        null
    } catch (e: GetCredentialCancellationException) {
        Log.w("Auth", "Auto sign-in cancelled: ${e.message}")
        null
    } catch (e: GetCredentialException) {
        Log.w("Auth", "Auto sign-in skipped: ${e.message}")
        null
    } catch (e: Exception) {
        Log.w("Auth", "Auto sign-in failed: ${e.message}")
        null
    }
}

private suspend fun tryGoogleIdPickerFallback(
    activity: Activity,
    credentialManager: CredentialManager,
    serverClientId: String
): Result<FirebaseUser> {
    val googleIdOption = GetGoogleIdOption.Builder()
        .setServerClientId(serverClientId)
        .setFilterByAuthorizedAccounts(false)
        .setAutoSelectEnabled(false)
        .build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()

    val startedAtMs = SystemClock.elapsedRealtime()
    return try {
        val result = credentialManager.getCredential(activity, request)
        val credential = result.credential
        if (credential is CustomCredential &&
            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            val tokenCred = GoogleIdTokenCredential.createFrom(credential.data)
            val firebaseCred = GoogleAuthProvider.getCredential(tokenCred.idToken, null)
            val user = Firebase.auth.signInWithCredential(firebaseCred).await().user
                ?: return Result.failure(IllegalStateException("Gagal memuat profil akun Google."))
            Result.success(user)
        } else {
            Result.failure(IllegalStateException("Tidak dapat membaca kredensial Google."))
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: GetCredentialCancellationException) {
        val detail = e.message.orEmpty()
        val elapsedMs = SystemClock.elapsedRealtime() - startedAtMs
        val apkSha1 = getAppSigningSha1(activity)
        Log.w(
            "Auth",
            "GoogleId fallback cancelled (${e.type}, elapsed=${elapsedMs}ms): $detail | clientId=$serverClientId | SHA-1=$apkSha1"
        )
        Result.failure(IllegalStateException(resolveCancellationMessage(detail, elapsedMs, apkSha1)))
    } catch (e: NoCredentialException) {
        Result.failure(IllegalStateException("Belum ada akun Google di perangkat ini."))
    } catch (e: Exception) {
        val detail = e.message.orEmpty()
        val apkSha1 = getAppSigningSha1(activity)
        Log.e(
            "Auth",
            "GoogleId fallback failed: $detail | clientId=$serverClientId | SHA-1=$apkSha1",
            e
        )
        Result.failure(IllegalStateException(friendlyAuthError(detail, apkSha1)))
    }
}

/**
 * Native Google Sign-In via Jetpack CredentialManager + Firebase Auth.
 * Uses strictly one option per GetCredentialRequest (API 36 safe).
 * Falls back once to GetGoogleIdOption only for explicit Play Services errors or NoCredentialException,
 * and avoids misleading "Login dibatalkan." messages when Play Services aborts after account selection.
 */
suspend fun signInWithGoogleInteractive(context: Context): Result<FirebaseUser> {
    val activity = context.findActivity()
        ?: return Result.failure(IllegalStateException("Halaman belum siap. Coba lagi."))
    if (activity.isFinishing || activity.isDestroyed) {
        return Result.failure(IllegalStateException("Halaman belum siap. Coba lagi."))
    }
    if (FirebaseApp.getApps(context).isEmpty()) {
        return Result.failure(IllegalStateException("Konfigurasi layanan akun belum tersedia."))
    }
    val serverClientId = resolveDefaultWebClientId(context)
        ?: return Result.failure(IllegalStateException("Layanan login Google belum aktif di build ini."))

    val credentialManager = CredentialManager.create(activity)
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId).build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()

    val startedAtMs = SystemClock.elapsedRealtime()
    return try {
        val result = credentialManager.getCredential(activity, request)
        val credential = result.credential
        if (credential is CustomCredential &&
            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            val tokenCred = GoogleIdTokenCredential.createFrom(credential.data)
            val firebaseCred = GoogleAuthProvider.getCredential(tokenCred.idToken, null)
            val user = Firebase.auth.signInWithCredential(firebaseCred).await().user
                ?: return Result.failure(IllegalStateException("Gagal memuat profil akun Google."))
            Result.success(user)
        } else {
            tryGoogleIdPickerFallback(activity, credentialManager, serverClientId)
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: GetCredentialCancellationException) {
        val detail = e.message.orEmpty()
        val elapsedMs = SystemClock.elapsedRealtime() - startedAtMs
        val apkSha1 = getAppSigningSha1(context)
        Log.w(
            "Auth",
            "CredentialManager cancelled (${e.type}, elapsed=${elapsedMs}ms): $detail | clientId=$serverClientId | SHA-1=$apkSha1"
        )
        if (shouldAttemptAccountPickerFallback(detail, hasTriedFallback = false)) {
            runCatching { credentialManager.clearCredentialState(ClearCredentialStateRequest()) }
            return tryGoogleIdPickerFallback(activity, credentialManager, serverClientId)
        }
        Result.failure(IllegalStateException(resolveCancellationMessage(detail, elapsedMs, apkSha1)))
    } catch (e: NoCredentialException) {
        Log.w("Auth", "No credential on primary option, trying GoogleId picker: ${e.message}")
        tryGoogleIdPickerFallback(activity, credentialManager, serverClientId)
    } catch (e: GetCredentialException) {
        val detail = e.message.orEmpty()
        val elapsedMs = SystemClock.elapsedRealtime() - startedAtMs
        val apkSha1 = getAppSigningSha1(context)
        Log.e(
            "Auth",
            "CredentialManager error (${e.type}, elapsed=${elapsedMs}ms): $detail | clientId=$serverClientId | SHA-1=$apkSha1"
        )
        if (shouldAttemptAccountPickerFallback(detail, hasTriedFallback = false)) {
            runCatching { credentialManager.clearCredentialState(ClearCredentialStateRequest()) }
            return tryGoogleIdPickerFallback(activity, credentialManager, serverClientId)
        }
        Result.failure(IllegalStateException(friendlyAuthError(detail, apkSha1)))
    } catch (e: Exception) {
        val detail = e.message.orEmpty()
        val apkSha1 = getAppSigningSha1(context)
        Log.e(
            "Auth",
            "Google Sign-In failed: $detail | clientId=$serverClientId | SHA-1=$apkSha1",
            e
        )
        Result.failure(IllegalStateException(friendlyAuthError(detail, apkSha1)))
    }
}

suspend fun signOutGoogle(context: Context) {
    withContext(NonCancellable) {
        runCatching {
            val credentialManager = CredentialManager.create(context)
            credentialManager.clearCredentialState(ClearCredentialStateRequest())
        }
        if (FirebaseApp.getApps(context).isNotEmpty()) {
            runCatching { Firebase.auth.signOut() }
        }
    }
}
