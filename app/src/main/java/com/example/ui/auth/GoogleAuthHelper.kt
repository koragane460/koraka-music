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
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.OAuthProvider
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

@Suppress("DEPRECATION")
internal fun getAppSigningSha1(context: Context): String? = runCatching {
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
    if (com.google.firebase.FirebaseApp.getApps(context).isEmpty()) return null
    val existing = runCatching { Firebase.auth.currentUser }.getOrNull()
    if (existing != null) return existing
    val pending = runCatching { Firebase.auth.pendingAuthResult?.await()?.user }.getOrNull()
    if (pending != null) return pending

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

private fun looksLikeShaConfigFailure(detail: String): Boolean =
    detail.contains("28444") ||
        detail.contains("DEVELOPER_ERROR", ignoreCase = true) ||
        detail.contains("developer console", ignoreCase = true) ||
        detail.contains("not set up", ignoreCase = true) ||
        detail.contains("reauth", ignoreCase = true) ||
        detail.contains("10:") ||
        detail.contains("[16]") ||
        detail.contains("no credentials", ignoreCase = true)

/**
 * SHA-1-independent Google Sign-In via Firebase Web OAuth (Custom Tab).
 * Works across debug, GitHub Actions, and custom-signed APKs without Play Services SHA-1 matching.
 */
suspend fun signInWithGoogleWebOAuth(context: Context): Result<FirebaseUser> {
    val activity = context.findActivity()
        ?: return Result.failure(IllegalStateException("Activity unavailable."))
    if (activity.isFinishing || activity.isDestroyed) {
        return Result.failure(IllegalStateException("Screen not ready. Please try again."))
    }
    if (com.google.firebase.FirebaseApp.getApps(context).isEmpty()) {
        return Result.failure(IllegalStateException("Firebase configuration missing."))
    }

    return try {
        val pendingTask = Firebase.auth.pendingAuthResult
        if (pendingTask != null) {
            val pendingResult = pendingTask.await()
            pendingResult.user?.let { return Result.success(it) }
        }
        val provider = OAuthProvider.newBuilder("google.com")
            .addCustomParameter("prompt", "select_account")
            .build()
        val authResult = Firebase.auth
            .startActivityForSignInWithProvider(activity, provider)
            .await()
        val user = authResult.user
            ?: return Result.failure(IllegalStateException("Google Web Sign-In returned no profile."))
        Result.success(user)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        val sha1 = getAppSigningSha1(context)
        Log.e("Auth", "Google Web OAuth failed: ${e.message} | SHA-1=$sha1", e)
        val raw = e.message.orEmpty()
        val msg = when {
            raw.contains("canceled", ignoreCase = true) || raw.contains("cancelled", ignoreCase = true) ->
                "Sign-in cancelled."
            else -> raw.ifBlank { "Google Web Sign-In failed. Check your internet connection." }
        }
        Result.failure(IllegalStateException(msg))
    }
}

suspend fun signInWithGoogleInteractive(context: Context): Result<FirebaseUser> {
    val activity = context.findActivity()
        ?: return Result.failure(IllegalStateException("Activity unavailable."))
    if (activity.isFinishing || activity.isDestroyed) {
        return Result.failure(IllegalStateException("Screen not ready. Please try again."))
    }
    if (com.google.firebase.FirebaseApp.getApps(context).isEmpty()) {
        return Result.failure(
            IllegalStateException("Firebase configuration (google-services.json) missing in this build.")
        )
    }
    val serverClientId = resolveDefaultWebClientId(context)
        ?: return signInWithGoogleWebOAuth(context)

    val credentialManager = CredentialManager.create(activity)
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId)
        .build()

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
                ?: return Result.failure(IllegalStateException("Google Sign-In failed to load profile."))
            Result.success(user)
        } else {
            signInWithGoogleWebOAuth(context)
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: GetCredentialCancellationException) {
        val detail = e.message.orEmpty()
        val sha1 = getAppSigningSha1(context)
        Log.w("Auth", "CredentialManager cancelled (${e.type}): $detail | SHA-1=$sha1")
        if (looksLikeShaConfigFailure(detail) || detail.isNotBlank()) {
            // Seamlessly fall back to SHA-1-independent Web OAuth so standalone APKs succeed immediately
            val webAttempt = signInWithGoogleWebOAuth(context)
            if (webAttempt.isSuccess) return webAttempt
        }
        Result.failure(
            IllegalStateException(
                "Sign-in cancelled. You can also try Google Web Sign-In below."
            )
        )
    } catch (e: NoCredentialException) {
        Log.w("Auth", "No CredentialManager account, using Web OAuth fallback: ${e.message}")
        signInWithGoogleWebOAuth(context)
    } catch (e: GetCredentialException) {
        val sha1 = getAppSigningSha1(context)
        Log.w("Auth", "CredentialManager error (${e.type}): ${e.message} | SHA-1=$sha1 — falling back to Web OAuth")
        signInWithGoogleWebOAuth(context)
    } catch (e: Exception) {
        val detail = e.message.orEmpty()
        Log.w("Auth", "CredentialManager exception: $detail — trying Web OAuth")
        if (looksLikeShaConfigFailure(detail)) {
            signInWithGoogleWebOAuth(context)
        } else {
            val fallback = signInWithGoogleWebOAuth(context)
            if (fallback.isSuccess) fallback else Result.failure(
                IllegalStateException(detail.ifBlank { "Google Sign-In failed." })
            )
        }
    }
}

suspend fun signOutGoogle(context: Context) {
    withContext(NonCancellable) {
        runCatching {
            val credentialManager = CredentialManager.create(context)
            credentialManager.clearCredentialState(ClearCredentialStateRequest())
        }
        if (com.google.firebase.FirebaseApp.getApps(context).isNotEmpty()) {
            runCatching { Firebase.auth.signOut() }
        }
    }
}
