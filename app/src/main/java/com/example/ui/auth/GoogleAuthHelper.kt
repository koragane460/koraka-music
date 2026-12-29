package com.example.ui.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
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

fun Context?.findActivity(): Activity? {
    var current = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    return null
}

private fun resolveDefaultWebClientId(context: Context): String? {
    val resId = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
    if (resId == 0) return null
    return runCatching { context.getString(resId) }.getOrNull()?.takeIf { it.isNotBlank() }
}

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

private fun friendlyAuthError(detail: String): String = when {
    detail.contains("network", ignoreCase = true) ||
        detail.contains("connection", ignoreCase = true) ||
        detail.contains("timeout", ignoreCase = true) ->
        "Koneksi bermasalah. Periksa jaringan internetmu lalu coba lagi."
    detail.contains("28444") ||
        detail.contains("DEVELOPER_ERROR", ignoreCase = true) ||
        detail.contains("certificate", ignoreCase = true) ||
        detail.contains("10:") ->
        "Layanan login Google sedang disiapkan. Silakan coba lagi beberapa saat."
    detail.contains("no credentials", ignoreCase = true) ->
        "Belum ada akun Google di perangkat ini."
    detail.contains("cancel", ignoreCase = true) ->
        "Login dibatalkan."
    else ->
        "Tidak dapat masuk dengan Google saat ini. Coba lagi ya."
}

/**
 * Native Google Sign-In via Jetpack CredentialManager + Firebase Auth.
 * Once the developer registers the release/debug SHA-1 once in Firebase Console,
 * every user signs in smoothly with one tap — zero SHA-1 or web prompts in UI.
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
        Log.w("Auth", "CredentialManager cancelled (${e.type}): $detail | SHA-1=${getAppSigningSha1(context)}")
        Result.failure(IllegalStateException("Login dibatalkan."))
    } catch (e: NoCredentialException) {
        Log.w("Auth", "No Google credential available: ${e.message}")
        Result.failure(IllegalStateException("Belum ada akun Google di perangkat ini."))
    } catch (e: GetCredentialException) {
        val detail = e.message.orEmpty()
        Log.e("Auth", "CredentialManager error (${e.type}): $detail | SHA-1=${getAppSigningSha1(context)}")
        Result.failure(IllegalStateException(friendlyAuthError(detail)))
    } catch (e: Exception) {
        val detail = e.message.orEmpty()
        Log.e("Auth", "Google Sign-In failed: $detail | SHA-1=${getAppSigningSha1(context)}", e)
        Result.failure(IllegalStateException(friendlyAuthError(detail)))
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
