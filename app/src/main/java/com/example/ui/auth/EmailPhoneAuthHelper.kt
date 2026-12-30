package com.example.ui.auth

import android.app.Activity
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import kotlinx.coroutines.tasks.await
import java.security.SecureRandom
import java.util.concurrent.TimeUnit

data class KorakaCountryCode(
    val name: String,
    val iso: String,
    val dialCode: String,
    val flag: String
)

val KORAKA_COUNTRY_CODES: List<KorakaCountryCode> = listOf(
    KorakaCountryCode("Indonesia", "ID", "+62", "🇮🇩"),
    KorakaCountryCode("Malaysia", "MY", "+60", "🇲🇾"),
    KorakaCountryCode("Singapura", "SG", "+65", "🇸🇬"),
    KorakaCountryCode("Thailand", "TH", "+66", "🇹🇭"),
    KorakaCountryCode("Filipina", "PH", "+63", "🇵🇭"),
    KorakaCountryCode("Vietnam", "VN", "+84", "🇻🇳"),
    KorakaCountryCode("Brunei", "BN", "+673", "🇧🇳"),
    KorakaCountryCode("Jepang", "JP", "+81", "🇯🇵"),
    KorakaCountryCode("Korea Selatan", "KR", "+82", "🇰🇷"),
    KorakaCountryCode("Tiongkok", "CN", "+86", "🇨🇳"),
    KorakaCountryCode("Taiwan", "TW", "+886", "🇹🇼"),
    KorakaCountryCode("Hong Kong", "HK", "+852", "🇭🇰"),
    KorakaCountryCode("India", "IN", "+91", "🇮🇳"),
    KorakaCountryCode("Australia", "AU", "+61", "🇦🇺"),
    KorakaCountryCode("Selandia Baru", "NZ", "+64", "🇳🇿"),
    KorakaCountryCode("Amerika Serikat", "US", "+1", "🇺🇸"),
    KorakaCountryCode("Kanada", "CA", "+1", "🇨🇦"),
    KorakaCountryCode("Inggris", "GB", "+44", "🇬🇧"),
    KorakaCountryCode("Jerman", "DE", "+49", "🇩🇪"),
    KorakaCountryCode("Prancis", "FR", "+33", "🇫🇷"),
    KorakaCountryCode("Belanda", "NL", "+31", "🇳🇱"),
    KorakaCountryCode("Spanyol", "ES", "+34", "🇪🇸"),
    KorakaCountryCode("Italia", "IT", "+39", "🇮🇹"),
    KorakaCountryCode("Brasil", "BR", "+55", "🇧🇷"),
    KorakaCountryCode("Arab Saudi", "SA", "+966", "🇸🇦"),
    KorakaCountryCode("Uni Emirat Arab", "AE", "+971", "🇦🇪"),
    KorakaCountryCode("Turki", "TR", "+90", "🇹🇷")
)

/**
 * Validated Email/Password & Phone OTP helpers backed directly by FirebaseAuth.
 * Strictly forbids anonymous authentication and disposable/fake email domains.
 */
object KorakaAuthValidation {
    val allowedEmailDomains: Set<String> = setOf(
        "gmail.com",
        "yahoo.com",
        "yahoo.co.id",
        "outlook.com",
        "hotmail.com",
        "live.com",
        "icloud.com",
        "me.com",
        "proton.me",
        "protonmail.com",
        "ymail.com"
    )

    private val basicEmailPattern = Regex("^[A-Za-z0-9._%+\\-]+@[A-Za-z0-9.\\-]+\\.[A-Za-z]{2,}$")

    const val MIN_PASSWORD_LENGTH = 6
    const val AUTH_COOLDOWN_MS = 3_000L
    const val OTP_RESEND_COOLDOWN_MS = 30_000L

    fun isValidAllowedEmail(rawEmail: String): Boolean {
        val clean = rawEmail.trim().lowercase()
        if (!basicEmailPattern.matches(clean)) return false
        val domain = clean.substringAfter('@', "")
        return domain in allowedEmailDomains
    }

    fun validateEmailError(rawEmail: String, isIndo: Boolean): String? {
        val clean = rawEmail.trim().lowercase()
        if (clean.isBlank()) {
            return if (isIndo) "Email tidak boleh kosong." else "Email cannot be empty."
        }
        if (!basicEmailPattern.matches(clean)) {
            return if (isIndo) "Format email tidak valid." else "Invalid email format."
        }
        val domain = clean.substringAfter('@', "")
        if (domain !in allowedEmailDomains) {
            return if (isIndo) {
                "Gunakan email resmi (@gmail.com, @yahoo.com, @outlook.com, @icloud.com, @proton.me)."
            } else {
                "Please use a verified email provider (@gmail.com, @yahoo.com, @outlook.com, @icloud.com, @proton.me)."
            }
        }
        return null
    }

    fun validatePasswordForLogin(password: String, isIndo: Boolean): String? {
        if (password.isBlank()) {
            return if (isIndo) "Kata sandi tidak boleh kosong." else "Password cannot be empty."
        }
        if (password.length < MIN_PASSWORD_LENGTH) {
            return if (isIndo) "Kata sandi minimal 6 karakter." else "Password must be at least 6 characters."
        }
        return null
    }

    fun validatePasswordForRegister(password: String, confirmPassword: String, isIndo: Boolean): String? {
        validatePasswordForLogin(password, isIndo)?.let { return it }
        if (password != confirmPassword) {
            return if (isIndo) "Konfirmasi kata sandi tidak cocok." else "Passwords do not match."
        }
        return null
    }

    /**
     * Normalizes Indonesian or international phone numbers to E.164 (`+62...` or selected [defaultDialCode]).
     * Returns null when the input is clearly too short or malformed.
     */
    fun normalizePhoneNumber(rawInput: String, defaultDialCode: String = "+62"): String? {
        val trimmed = rawInput.trim().replace(Regex("[\\s\\-()]"), "")
        if (trimmed.isBlank()) return null
        val cleanDial = if (defaultDialCode.startsWith("+")) defaultDialCode else "+$defaultDialCode"
        val dialDigits = cleanDial.drop(1)
        val normalized = when {
            trimmed.startsWith("+") -> trimmed
            trimmed.startsWith("00") -> "+${trimmed.drop(2)}"
            trimmed.startsWith("0") -> "$cleanDial${trimmed.drop(1)}"
            dialDigits.isNotBlank() && trimmed.startsWith(dialDigits) && trimmed.length >= dialDigits.length + 7 -> "+$trimmed"
            else -> "$cleanDial$trimmed"
        }
        val digits = normalized.drop(1)
        if (!digits.all { it.isDigit() } || digits.length !in 9..15) return null
        return normalized
    }

    fun isValidOtpCode(rawCode: String): Boolean {
        val clean = rawCode.trim()
        return clean.length == 6 && clean.all { it.isDigit() }
    }

    private const val VERIFY_CODE_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
    private val verifyCodeRegex = Regex("^[A-Z0-9]{7}$")

    fun generateVerificationCode7(): String {
        val rnd = SecureRandom()
        return buildString(7) {
            // Ensure at least one letter + digits mix like B62AK78
            append(VERIFY_CODE_ALPHABET[rnd.nextInt(24)]) // uppercase letter
            repeat(6) {
                append(VERIFY_CODE_ALPHABET[rnd.nextInt(VERIFY_CODE_ALPHABET.length)])
            }
        }
    }

    fun normalizeVerificationCode7(raw: String): String =
        raw.uppercase().replace(Regex("[^A-Z0-9]"), "").take(7)

    fun isValidVerificationCode7(raw: String): Boolean =
        verifyCodeRegex.matches(raw.trim().uppercase())

    fun remainingCooldownSeconds(lastActionMs: Long, cooldownMs: Long, nowMs: Long = System.currentTimeMillis()): Int {
        if (lastActionMs <= 0L) return 0
        val elapsed = nowMs - lastActionMs
        if (elapsed >= cooldownMs) return 0
        return ((cooldownMs - elapsed + 999L) / 1000L).toInt().coerceAtLeast(1)
    }

    fun friendlyFirebaseAuthError(err: Throwable, isIndo: Boolean): String {
        val msg = err.message.orEmpty()
        return when {
            msg.contains("OPERATION_NOT_ALLOWED", ignoreCase = true) ||
                msg.contains("sign-in provider is disabled", ignoreCase = true) ->
                if (isIndo) {
                    "Metode login ini belum diaktifkan di Firebase Console (Authentication → Sign-in method)."
                } else {
                    "This sign-in method isn't enabled yet in Firebase Console (Authentication → Sign-in method)."
                }
            msg.contains("CONFIGURATION_NOT_FOUND", ignoreCase = true) ||
                msg.contains("MISSING_CLIENT_IDENTIFIER", ignoreCase = true) ||
                msg.contains("app is not authorized", ignoreCase = true) ||
                msg.contains("Play Integrity", ignoreCase = true) ||
                msg.contains("CAPTCHA", ignoreCase = true) ||
                msg.contains("SHA", ignoreCase = true) ->
                if (isIndo) {
                    "Verifikasi keamanan Firebase (SHA-1/SHA-256 & Play Integrity / reCAPTCHA) belum cocok untuk build ini. Pastikan SHA-1 & SHA-256 APK sudah terdaftar di Firebase Console → Project Settings."
                } else {
                    "Firebase app verification (SHA-1/SHA-256 & Play Integrity / reCAPTCHA) does not match this build yet. Verify SHA-1 & SHA-256 in Firebase Console → Project Settings."
                }
            msg.contains("INVALID_PHONE_NUMBER", ignoreCase = true) ->
                if (isIndo) "Format nomor HP tidak valid. Gunakan awalan kode negara, misalnya +628..." else "Invalid phone number format."
            msg.contains("QUOTA_EXCEEDED", ignoreCase = true) ||
                msg.contains("TOO_MANY_REQUESTS", ignoreCase = true) ||
                msg.contains("TOO_MANY_ATTEMPTS", ignoreCase = true) ->
                if (isIndo) "Terlalu banyak percobaan atau kuota SMS sementara penuh. Tunggu sebentar lalu coba lagi." else "Too many attempts or SMS quota reached. Please wait and try again."
            msg.contains("INVALID_LOGIN_CREDENTIALS", ignoreCase = true) ||
                msg.contains("INVALID_PASSWORD", ignoreCase = true) ||
                msg.contains("wrong password", ignoreCase = true) ->
                if (isIndo) "Email atau kata sandi salah." else "Incorrect email or password."
            msg.contains("USER_NOT_FOUND", ignoreCase = true) ->
                if (isIndo) "Akun tidak ditemukan. Silakan daftar terlebih dahulu." else "Account not found. Please register first."
            msg.contains("EMAIL_EXISTS", ignoreCase = true) ||
                msg.contains("already in use", ignoreCase = true) ->
                if (isIndo) "Email ini sudah terdaftar. Silakan masuk." else "Email is already registered. Please sign in."
            msg.contains("INVALID_VERIFICATION_CODE", ignoreCase = true) ||
                msg.contains("invalid verification code", ignoreCase = true) ->
                if (isIndo) "Kode OTP salah. Periksa kembali SMS kamu." else "Invalid OTP code. Please check your SMS."
            msg.contains("SESSION_EXPIRED", ignoreCase = true) ->
                if (isIndo) "Sesi OTP berakhir. Kirim ulang kode baru." else "OTP session expired. Request a new code."
            msg.contains("BILLING_NOT_ENABLED", ignoreCase = true) ->
                if (isIndo) "Verifikasi SMS butuh konfigurasi billing aktif di Firebase Console." else "SMS verification requires billing enabled in Firebase Console."
            msg.contains("network", ignoreCase = true) ->
                if (isIndo) "Koneksi internet bermasalah. Coba lagi." else "Network error. Please try again."
            else -> err.localizedMessage ?: if (isIndo) "Gagal memproses autentikasi." else "Authentication failed."
        }
    }

    fun resolveAccountDisplayName(
        displayName: String?,
        email: String?,
        phoneNumber: String?,
        customGreetingName: String = "",
        fallback: String = "Pendengar Koraka"
    ): String {
        val custom = customGreetingName.trim()
        if (custom.isNotBlank()) return custom
        val disp = displayName?.trim().orEmpty()
        if (disp.isNotBlank()) return disp
        val emailLocal = email?.trim()?.substringBefore("@")?.takeIf { it.isNotBlank() }
        if (!emailLocal.isNullOrBlank()) return emailLocal
        val phone = phoneNumber?.trim()?.takeIf { it.isNotBlank() }
        if (!phone.isNullOrBlank()) return phone
        return fallback
    }

    fun resolveAccountDisplayName(
        user: FirebaseUser?,
        customGreetingName: String = "",
        fallback: String = "Pendengar Koraka"
    ): String = resolveAccountDisplayName(
        displayName = user?.displayName,
        email = user?.email,
        phoneNumber = user?.phoneNumber,
        customGreetingName = customGreetingName,
        fallback = fallback
    )

    fun toFriendlySyncError(err: Throwable?, isIndo: Boolean): String {
        val msg = err?.message.orEmpty()
        return when {
            msg.contains("offline", ignoreCase = true) ||
                msg.contains("UNAVAILABLE", ignoreCase = true) ||
                msg.contains("Failed to get document because the client is offline", ignoreCase = true) ->
                if (isIndo) "Kamu sedang offline. Periksa koneksi internet lalu coba sinkron lagi."
                else "You're currently offline. Check your connection and try syncing again."
            msg.contains("PERMISSION_DENIED", ignoreCase = true) ->
                if (isIndo) "Izin sinkronisasi ditolak oleh server. Coba masuk ulang."
                else "Cloud sync permission denied. Try signing in again."
            msg.contains("NOT_FOUND", ignoreCase = true) ->
                if (isIndo) "Data cloud belum tersedia. Ketuk Sinkronkan untuk membuat cadangan awal."
                else "Cloud backup not found yet. Tap Sync to create your initial backup."
            msg.contains("DEADLINE_EXCEEDED", ignoreCase = true) ||
                msg.contains("timeout", ignoreCase = true) ->
                if (isIndo) "Waktu koneksi habis. Coba sinkronisasi ulang sebentar lagi."
                else "Connection timed out. Please try syncing again shortly."
            msg.trim().startsWith("{") ->
                if (isIndo) "Sinkronisasi cloud tertunda sementara. Periksa koneksi lalu coba lagi."
                else "Cloud sync is temporarily unavailable. Check your connection and try again."
            else -> err?.localizedMessage?.takeUnless { it.trim().startsWith("{") }
                ?: if (isIndo) "Sinkronisasi cloud gagal. Coba lagi." else "Cloud sync failed. Please try again."
        }
    }
}

suspend fun signInWithEmailPassword(
    email: String,
    password: String,
    isIndo: Boolean
): Result<FirebaseUser> = runCatching {
    KorakaAuthValidation.validateEmailError(email, isIndo)?.let { throw IllegalArgumentException(it) }
    KorakaAuthValidation.validatePasswordForLogin(password, isIndo)?.let { throw IllegalArgumentException(it) }
    val auth = FirebaseAuth.getInstance()
    val res = auth.signInWithEmailAndPassword(email.trim().lowercase(), password).await()
    res.user ?: throw IllegalStateException(if (isIndo) "Gagal memuat akun." else "Failed to load account.")
}.recoverCatching { err ->
    if (err is IllegalArgumentException) throw err
    throw IllegalStateException(KorakaAuthValidation.friendlyFirebaseAuthError(err, isIndo), err)
}

suspend fun registerWithEmailPassword(
    email: String,
    password: String,
    confirmPassword: String,
    isIndo: Boolean
): Result<FirebaseUser> = runCatching {
    KorakaAuthValidation.validateEmailError(email, isIndo)?.let { throw IllegalArgumentException(it) }
    KorakaAuthValidation.validatePasswordForRegister(password, confirmPassword, isIndo)?.let { throw IllegalArgumentException(it) }
    val auth = FirebaseAuth.getInstance()
    val res = auth.createUserWithEmailAndPassword(email.trim().lowercase(), password).await()
    val user = res.user ?: throw IllegalStateException(if (isIndo) "Gagal membuat akun." else "Failed to create account.")
    runCatching { user.sendEmailVerification().await() }
    user
}.recoverCatching { err ->
    if (err is IllegalArgumentException) throw err
    throw IllegalStateException(KorakaAuthValidation.friendlyFirebaseAuthError(err, isIndo), err)
}

suspend fun sendPasswordResetEmail(
    email: String,
    isIndo: Boolean
): Result<Unit> = runCatching {
    KorakaAuthValidation.validateEmailError(email, isIndo)?.let { throw IllegalArgumentException(it) }
    FirebaseAuth.getInstance().sendPasswordResetEmail(email.trim().lowercase()).await()
    Unit
}.recoverCatching { err ->
    if (err is IllegalArgumentException) throw err
    throw IllegalStateException(KorakaAuthValidation.friendlyFirebaseAuthError(err, isIndo), err)
}

suspend fun reloadAndCheckEmailVerified(): Boolean = runCatching {
    val user = FirebaseAuth.getInstance().currentUser ?: return false
    user.reload().await()
    FirebaseAuth.getInstance().currentUser?.isEmailVerified == true
}.getOrDefault(false)

fun requestPhoneOtpCode(
    activity: Activity,
    e164Phone: String,
    resendToken: PhoneAuthProvider.ForceResendingToken? = null,
    isIndo: Boolean,
    onCodeSent: (verificationId: String, token: PhoneAuthProvider.ForceResendingToken) -> Unit,
    onAutoVerified: (PhoneAuthCredential) -> Unit,
    onFailed: (String) -> Unit
) {
    runCatching {
        val builder = PhoneAuthOptions.newBuilder(FirebaseAuth.getInstance())
            .setPhoneNumber(e164Phone)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                    onAutoVerified(credential)
                }

                override fun onVerificationFailed(e: FirebaseException) {
                    onFailed(KorakaAuthValidation.friendlyFirebaseAuthError(e, isIndo))
                }

                override fun onCodeSent(
                    verificationId: String,
                    token: PhoneAuthProvider.ForceResendingToken
                ) {
                    onCodeSent(verificationId, token)
                }
            })
        if (resendToken != null) {
            builder.setForceResendingToken(resendToken)
        }
        PhoneAuthProvider.verifyPhoneNumber(builder.build())
    }.onFailure { err ->
        onFailed(KorakaAuthValidation.friendlyFirebaseAuthError(err, isIndo))
    }
}

suspend fun verifyPhoneOtpCredential(
    verificationId: String,
    smsCode: String,
    isIndo: Boolean
): Result<FirebaseUser> = runCatching {
    if (!KorakaAuthValidation.isValidOtpCode(smsCode)) {
        throw IllegalArgumentException(if (isIndo) "Masukkan 6 digit kode OTP." else "Enter the 6-digit OTP code.")
    }
    val cred = PhoneAuthProvider.getCredential(verificationId, smsCode.trim())
    signInWithPhoneCredential(cred, isIndo).getOrThrow()
}.recoverCatching { err ->
    if (err is IllegalArgumentException) throw err
    throw IllegalStateException(KorakaAuthValidation.friendlyFirebaseAuthError(err, isIndo), err)
}

suspend fun signInWithPhoneCredential(
    credential: PhoneAuthCredential,
    isIndo: Boolean
): Result<FirebaseUser> = runCatching {
    val res = FirebaseAuth.getInstance().signInWithCredential(credential).await()
    res.user ?: throw IllegalStateException(if (isIndo) "Gagal verifikasi nomor HP." else "Phone verification failed.")
}.recoverCatching { err ->
    throw IllegalStateException(KorakaAuthValidation.friendlyFirebaseAuthError(err, isIndo), err)
}
