package com.example.ui.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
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

suspend fun attemptAutoSignIn(context: Context): FirebaseUser? {
    if (com.google.firebase.FirebaseApp.getApps(context).isEmpty()) return null
    val existing = runCatching { Firebase.auth.currentUser }.getOrNull()
    if (existing != null) return existing
    val activity = context.findActivity() ?: return null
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
        Log.w("Auth", "Login Google dibatalkan pengguna: ${e.message}")
        Result.failure(IllegalStateException("Login Google dibatalkan."))
    } catch (e: NoCredentialException) {
        Log.w("Auth", "Tidak ada akun Google tersedia: ${e.message}")
        Result.failure(IllegalStateException("Tidak ada akun Google aktif di perangkat ini."))
    } catch (e: GetCredentialException) {
        Log.e("Auth", "CredentialManager error (${e.type}): ${e.message}", e)
        val detail = e.message.orEmpty()
        val msg = when {
            detail.contains("28444") || detail.contains("DEVELOPER_ERROR", ignoreCase = true) ||
                detail.contains("10:") || detail.contains("reauth", ignoreCase = true) ->
                "Konfigurasi SHA-1 keystore belum terdaftar di Firebase Console (Project Settings > Your apps > Add fingerprint), lalu unduh ulang google-services.json."
            else -> "Gagal membuka pemilih akun Google (${e.type.substringAfterLast('.')})."
        }
        Result.failure(IllegalStateException(msg))
    } catch (e: Exception) {
        Log.e("Auth", "Firebase auth error: ${e.message}", e)
        val detail = e.message.orEmpty()
        val msg = if (detail.contains("DEVELOPER_ERROR", ignoreCase = true)) {
            "Konfigurasi SHA-1 di Firebase Console tidak cocok dengan APK ini."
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
