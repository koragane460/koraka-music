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
    if (com.google.firebase.FirebaseApp.getApps(context).isEmpty()) return null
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
        Log.w("Auth", "Auto sign-in dibatalkan: ${e.message}")
        null
    } catch (e: GetCredentialException) {
        Log.w("Auth", "Auto sign-in dilewati: ${e.message}")
        null
    } catch (e: Exception) {
        Log.w("Auth", "Auto sign-in gagal: ${e.message}")
        null
    }
}

suspend fun signInWithGoogleInteractive(context: Context): Result<FirebaseUser> {
    val activity = context.findActivity()
        ?: return Result.failure(IllegalStateException("Activity tidak ditemukan."))
    if (activity.isFinishing || activity.isDestroyed) {
        return Result.failure(IllegalStateException("Halaman belum siap, silakan coba lagi."))
    }
    if (com.google.firebase.FirebaseApp.getApps(context).isEmpty()) {
        return Result.failure(
            IllegalStateException("Konfigurasi Firebase (google-services.json) tidak ditemukan di build ini.")
        )
    }
    val serverClientId = resolveDefaultWebClientId(context)
        ?: return Result.failure(
            IllegalStateException("default_web_client_id tidak ditemukan di build ini. Pastikan GOOGLE_SERVICES_JSON di GitHub Secrets sudah memakai file terbaru dengan oauth_client tipe 3.")
        )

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
                ?: return Result.failure(IllegalStateException("Login Google gagal memuat profil."))
            Result.success(user)
        } else {
            Result.failure(IllegalStateException("Kredensial Google tidak valid."))
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: GetCredentialCancellationException) {
        val detail = e.message.orEmpty()
        val sha1 = getAppSigningSha1(context)
        Log.w("Auth", "Login Google dibatalkan (${e.type}): $detail | SHA-1=$sha1")
        val looksLikeConfigError = detail.contains("28444") ||
            detail.contains("DEVELOPER_ERROR", ignoreCase = true) ||
            detail.contains("developer console", ignoreCase = true) ||
            detail.contains("not set up", ignoreCase = true) ||
            detail.contains("reauth", ignoreCase = true) ||
            detail.contains("10:") ||
            detail.contains("[16]")
        val msg = when {
            looksLikeConfigError && sha1 != null ->
                "SHA-1 APK ini belum terdaftar di Firebase Console (Project Settings > Your apps > Add fingerprint), lalu unduh ulang google-services.json.\nSHA-1: $sha1"
            sha1 != null ->
                "Login Google dibatalkan. Jika terjadi sesaat setelah memilih akun, daftarkan SHA-1 APK ini di Firebase Console (lalu perbarui GOOGLE_SERVICES_JSON).\nSHA-1: $sha1"
            else ->
                "Login Google dibatalkan. Jika terjadi setelah memilih akun, periksa SHA-1 keystore di Firebase Console."
        }
        Result.failure(IllegalStateException(msg))
    } catch (e: NoCredentialException) {
        Log.w("Auth", "Tidak ada akun Google tersedia: ${e.message}")
        Result.failure(IllegalStateException("Tidak ada akun Google aktif di perangkat ini."))
    } catch (e: GetCredentialException) {
        val sha1 = getAppSigningSha1(context)
        Log.e("Auth", "CredentialManager error (${e.type}): ${e.message} | SHA-1=$sha1", e)
        val detail = e.message.orEmpty()
        val msg = when {
            detail.contains("28444") || detail.contains("DEVELOPER_ERROR", ignoreCase = true) ||
                detail.contains("10:") || detail.contains("reauth", ignoreCase = true) ->
                if (sha1 != null) {
                    "SHA-1 keystore belum terdaftar di Firebase Console (Project Settings > Your apps > Add fingerprint), lalu unduh ulang google-services.json.\nSHA-1: $sha1"
                } else {
                    "Konfigurasi SHA-1 keystore belum terdaftar di Firebase Console (Project Settings > Your apps > Add fingerprint), lalu unduh ulang google-services.json."
                }
            else -> "Gagal membuka pemilih akun Google (${e.type.substringAfterLast('.')})."
        }
        Result.failure(IllegalStateException(msg))
    } catch (e: Exception) {
        Log.e("Auth", "Firebase auth error: ${e.message}", e)
        val detail = e.message.orEmpty()
        val msg = if (detail.contains("DEVELOPER_ERROR", ignoreCase = true)) {
            val sha1 = getAppSigningSha1(context)
            if (sha1 != null) {
                "Konfigurasi SHA-1 di Firebase Console tidak cocok dengan APK ini.\nSHA-1: $sha1"
            } else {
                "Konfigurasi SHA-1 di Firebase Console tidak cocok dengan APK ini."
            }
        } else {
            "Login Google gagal. Periksa koneksi internet dan konfigurasi Firebase."
        }
        Result.failure(IllegalStateException(msg))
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
