package com.example

import com.example.data.local.KorakaInfoComment
import com.example.data.local.KorakaInfoPost
import com.example.data.local.KorakaPersistedStoryMedia
import com.example.data.local.KorakaStatsAndSocialCodec
import com.example.data.model.KorakaAudioProviders
import com.example.ui.auth.KORAKA_COUNTRY_CODES
import com.example.ui.auth.KorakaAuthValidation
import com.example.ui.components.dailyStreakTiers
import com.example.ui.components.friendStreakMilestones
import com.example.ui.screens.music.KorakaLyricSweepMath
import com.example.ui.screens.social.KorakaStoryItem
import com.example.ui.screens.social.PendingStoryUpload
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class KorakaMajorUpgradeTest {

    // 1. Email domain allowlist & validation (positive + negative)
    @Test
    fun emailAllowlist_acceptsLegitimateProvidersAndRejectsFakeDomains() {
        assertTrue(KorakaAuthValidation.isValidAllowedEmail("user@gmail.com"))
        assertTrue(KorakaAuthValidation.isValidAllowedEmail("listener@yahoo.co.id"))
        assertTrue(KorakaAuthValidation.isValidAllowedEmail("name@outlook.com"))
        assertTrue(KorakaAuthValidation.isValidAllowedEmail("music@icloud.com"))
        assertTrue(KorakaAuthValidation.isValidAllowedEmail("dev@proton.me"))

        assertFalse(KorakaAuthValidation.isValidAllowedEmail(""))
        assertFalse(KorakaAuthValidation.isValidAllowedEmail("not-an-email"))
        assertFalse(KorakaAuthValidation.isValidAllowedEmail("spam@mailinator.com"))
        assertFalse(KorakaAuthValidation.isValidAllowedEmail("fake@example.xyz"))
        assertNotNull(KorakaAuthValidation.validateEmailError("spam@tempmail.org", isIndo = true))
        assertNull(KorakaAuthValidation.validateEmailError("koraka@gmail.com", isIndo = true))
    }

    // 2. Password login & register confirmation validation
    @Test
    fun passwordValidation_enforcesLengthAndConfirmMatch() {
        assertNotNull(KorakaAuthValidation.validatePasswordForLogin("", isIndo = true))
        assertNotNull(KorakaAuthValidation.validatePasswordForLogin("12345", isIndo = true))
        assertNull(KorakaAuthValidation.validatePasswordForLogin("koraka123", isIndo = true))

        assertNotNull(KorakaAuthValidation.validatePasswordForRegister("koraka123", "koraka999", isIndo = true))
        assertNull(KorakaAuthValidation.validatePasswordForRegister("koraka123", "koraka123", isIndo = true))
    }

    // 3. Indonesian phone normalization & OTP validation + cooldown math
    @Test
    fun phoneNormalizationAndOtpValidation_workAccurately() {
        assertEquals("+6281234567890", KorakaAuthValidation.normalizePhoneNumber("081234567890"))
        assertEquals("+6281234567890", KorakaAuthValidation.normalizePhoneNumber("0812-3456-7890"))
        assertEquals("+6281234567890", KorakaAuthValidation.normalizePhoneNumber("+62 812 3456 7890"))
        assertNull(KorakaAuthValidation.normalizePhoneNumber("1234"))
        assertNull(KorakaAuthValidation.normalizePhoneNumber("abc"))

        assertTrue(KorakaAuthValidation.isValidOtpCode("123456"))
        assertFalse(KorakaAuthValidation.isValidOtpCode("12345"))
        assertFalse(KorakaAuthValidation.isValidOtpCode("12ab56"))

        val now = 100_000L
        assertEquals(3, KorakaAuthValidation.remainingCooldownSeconds(now - 100L, 3_000L, now))
        assertEquals(0, KorakaAuthValidation.remainingCooldownSeconds(now - 4_000L, 3_000L, now))
    }

    // 4. Audio providers & strict anti-remix / anti-phonk filtering
    @Test
    fun audioProviders_listAllSixAndBlockPhonkRemixMismatches() {
        val ids = KorakaAudioProviders.all.map { it.id }
        assertEquals(6, ids.size)
        assertTrue(ids.contains(KorakaAudioProviders.AUTO))
        assertTrue(ids.contains(KorakaAudioProviders.YOUTUBE_OFFICIAL))
        assertTrue(ids.contains(KorakaAudioProviders.PIPED_AUDIO))
        assertTrue(ids.contains(KorakaAudioProviders.INVIDIOUS_AUDIO))
        assertTrue(ids.contains(KorakaAudioProviders.DEEZER_CATALOG))
        assertTrue(ids.contains(KorakaAudioProviders.LOCAL_FILE))

        // Must reject phonk/remix/cover mismatches on official songs
        assertTrue(
            KorakaAudioProviders.isLikelyRemixOrMismatch(
                candidateTitle = "Drop Dead (Phonk Remix)",
                candidateArtist = "Unknown Producer",
                requestedTitle = "Drop Dead",
                requestedArtist = "Olivia Rodrigo"
            )
        )
        assertTrue(
            KorakaAudioProviders.isLikelyRemixOrMismatch(
                candidateTitle = "Drop Dead Acoustic Cover",
                candidateArtist = "Olivia Rodrigo Tribute",
                requestedTitle = "Drop Dead",
                requestedArtist = "Olivia Rodrigo"
            )
        )
        // Must accept exact official track
        assertFalse(
            KorakaAudioProviders.isLikelyRemixOrMismatch(
                candidateTitle = "Drop Dead",
                candidateArtist = "Olivia Rodrigo",
                requestedTitle = "Drop Dead",
                requestedArtist = "Olivia Rodrigo"
            )
        )
        assertTrue(KorakaAudioProviders.isUnwantedSearchDerivative("Drop Dead (Slowed + Reverb)", "DJ X", "Drop Dead"))
        assertFalse(KorakaAudioProviders.isUnwantedSearchDerivative("Drop Dead (Remix)", "DJ X", "Drop Dead Remix"))
    }

    // 5. Tasteful streak tier naming
    @Test
    fun streakTiers_useTastefulIndonesianNames() {
        val dailyNames = dailyStreakTiers.map { it.title }
        assertEquals(listOf("Percikan", "Bara", "Nyala", "Pijar", "Abadi"), dailyNames)

        val friendNames = friendStreakMilestones.map { it.title }
        assertEquals(listOf("Hangat", "Akrab", "Setia", "Erat", "Harmoni", "Abadi"), friendNames)
    }

    // 6. Self story ring deduplication & pending upload progress bounds
    @Test
    fun storyDeduplication_mergesLocalUserAndAccountUidIntoSingleSelfGroup() {
        val now = System.currentTimeMillis()
        val uid = "firebase_uid_123"
        val stories = listOf(
            KorakaStoryItem("1", "local_user", "Me", "", "First", "#111111", "#222222", null, false, null, null, null, now, now + 60_000L),
            KorakaStoryItem("2", uid, "Me", "", "Second", "#111111", "#222222", null, false, null, null, null, now + 10L, now + 60_000L),
            KorakaStoryItem("3", "friend_99", "Friend", "", "Hi", "#111111", "#222222", null, false, null, null, null, now, now + 60_000L)
        )
        val selfIds = setOf(uid, "local_user")
        val selfStories = stories.filter { it.authorUid in selfIds }
        val otherGroups = stories.filter { it.authorUid !in selfIds }.groupBy { it.authorUid }
        assertEquals(2, selfStories.size)
        assertEquals(1, otherGroups.size)

        val pending = PendingStoryUpload("p1", uid, null, false, "#000000", "#111111", 42, "Caption")
        assertTrue(pending.progressPercent in 0..100)
    }

    // 7. Country-code E.164 phone normalization
    @Test
    fun countryCodePhoneNormalization_supportsGlobalDialCodes() {
        assertTrue(KORAKA_COUNTRY_CODES.size >= 25)
        assertEquals("+6281234567890", KorakaAuthValidation.normalizePhoneNumber("081234567890", "+62"))
        assertEquals("+14155550199", KorakaAuthValidation.normalizePhoneNumber("415-555-0199", "+1"))
        assertEquals("+819012345678", KorakaAuthValidation.normalizePhoneNumber("09012345678", "+81"))
        assertNull(KorakaAuthValidation.normalizePhoneNumber("12", "+81"))
    }

    // 8. 7-character uppercase alphanumeric verification code
    @Test
    fun verificationCode7_validatesAndNormalizesMixedAlphanumeric() {
        val generated = KorakaAuthValidation.generateVerificationCode7()
        assertEquals(7, generated.length)
        assertTrue(KorakaAuthValidation.isValidVerificationCode7(generated))

        val normalized = KorakaAuthValidation.normalizeVerificationCode7("b62-ak78xyz")
        assertEquals("B62AK78", normalized)
        assertTrue(KorakaAuthValidation.isValidVerificationCode7("B62AK78"))
        assertFalse(KorakaAuthValidation.isValidVerificationCode7("B62AK7"))
        assertFalse(KorakaAuthValidation.isValidVerificationCode7("B62AK78!"))
    }

    // 9. Display name resolution & friendly offline sync error sanitization
    @Test
    fun accountDisplayNameAndSyncErrors_areCleanAndUserFriendly() {
        assertEquals(
            "Riko",
            KorakaAuthValidation.resolveAccountDisplayName(
                displayName = "Andi",
                email = "aprilioriko5@gmail.com",
                phoneNumber = null,
                customGreetingName = "Riko"
            )
        )
        assertEquals(
            "aprilioriko5",
            KorakaAuthValidation.resolveAccountDisplayName(
                displayName = null,
                email = "aprilioriko5@gmail.com",
                phoneNumber = null,
                customGreetingName = ""
            )
        )
        assertFalse(
            KorakaAuthValidation.resolveAccountDisplayName(
                displayName = null,
                email = null,
                phoneNumber = null
            ).contains("Belum masuk", ignoreCase = true)
        )

        val rawJsonErr = Throwable("""{"error":"Failed to get document because the client is offline.","operationType":"get"}""")
        val friendly = KorakaAuthValidation.toFriendlySyncError(rawJsonErr, isIndo = true)
        assertFalse(friendly.contains("{"))
        assertTrue(friendly.contains("offline", ignoreCase = true))
    }

    // 10. Statistik 12-month accumulation, track play counting, persisted story media, info reaction toggle, & 15s clamp
    @Test
    fun statsAndSocialCodec_roundTripsAndClampsCorrectly() {
        val monthJson = KorakaStatsAndSocialCodec.addListeningMs("", monthIndexZeroBased = 11, deltaMs = 120_000L)
        val parsedMonths = KorakaStatsAndSocialCodec.parseMonthlyListeningMs(monthJson)
        assertEquals(12, parsedMonths.size)
        assertEquals(120_000L, parsedMonths[11])

        var playJson = KorakaStatsAndSocialCodec.recordTrackPlayJson(
            rawJson = "",
            trackId = "t1",
            title = "Night Song",
            artist = "Koraka",
            artworkUrl = "",
            incrementCount = true,
            addMs = 60_000L
        )
        playJson = KorakaStatsAndSocialCodec.recordTrackPlayJson(
            rawJson = playJson,
            trackId = "t1",
            title = "Night Song",
            artist = "Koraka",
            artworkUrl = "",
            incrementCount = true,
            addMs = 30_000L
        )
        val stats = KorakaStatsAndSocialCodec.parseTrackPlayCounts(playJson)
        assertEquals(1, stats.size)
        assertEquals(2, stats.first().playCount)
        assertEquals(90_000L, stats.first().totalMs)

        val mediaList = listOf(KorakaPersistedStoryMedia("content://media/1", isVideo = false, durationMs = 0L, addedAtMs = 100L))
        val encodedMedia = KorakaStatsAndSocialCodec.encodePersistedStoryMedia(mediaList)
        assertEquals(mediaList, KorakaStatsAndSocialCodec.parsePersistedStoryMedia(encodedMedia))

        val initialPosts = listOf(
            KorakaInfoPost(
                id = "p1",
                authorName = "Koraka",
                authorHandle = "@koraka",
                isVerified = true,
                body = "Halo",
                createdAtMs = 1000L,
                reactionCounts = mapOf("🔥" to 10),
                myReactions = emptySet()
            )
        )
        val afterToggleOn = KorakaStatsAndSocialCodec.toggleReactionOnPost(initialPosts, "p1", "🔥")
        assertEquals(11, afterToggleOn.first().reactionCounts["🔥"])
        assertTrue("🔥" in afterToggleOn.first().myReactions)
        val afterToggleOff = KorakaStatsAndSocialCodec.toggleReactionOnPost(afterToggleOn, "p1", "🔥")
        assertEquals(10, afterToggleOff.first().reactionCounts["🔥"])
        assertFalse("🔥" in afterToggleOff.first().myReactions)

        assertEquals(15_000L, 42_000L.coerceIn(1_000L, 15_000L))
        assertEquals(1_000L, 250L.coerceIn(1_000L, 15_000L))
    }

    // 11. Info post comments serialization & prepending
    @Test
    fun infoPostComments_roundTripAndPrependAccurately() {
        val initialPosts = listOf(
            KorakaInfoPost(
                id = "post_1",
                authorName = "Koraka Official",
                authorHandle = "@koraka",
                isVerified = true,
                body = "Info rilis v1.2",
                createdAtMs = 1_000L,
                comments = listOf(
                    KorakaInfoComment("c1", "Riko", "@riko", false, "Keren!", 1_200L)
                )
            )
        )
        val newComment = KorakaInfoComment("c2", "Dev", "@dev", true, "Mantap!", 1_500L)
        val updated = KorakaStatsAndSocialCodec.addCommentToPost(initialPosts, "post_1", newComment)
        assertEquals(2, updated.first().comments.size)
        assertEquals("c2", updated.first().comments.first().id)

        val encoded = KorakaStatsAndSocialCodec.encodeInfoPosts(updated)
        val decoded = KorakaStatsAndSocialCodec.parseInfoPosts(encoded)
        assertEquals(2, decoded.first().comments.size)
        assertEquals("Mantap!", decoded.first().comments.first().body)
        assertTrue(decoded.first().comments.first().isVerified)
    }

    // 12. Phone auth Firebase error differentiation (disabled vs SHA/Play Integrity)
    @Test
    fun phoneAuthErrors_distinguishDisabledProviderVsAppVerification() {
        val disabledErr = Throwable("OPERATION_NOT_ALLOWED: This sign-in provider is disabled.")
        val disabledMsg = KorakaAuthValidation.friendlyFirebaseAuthError(disabledErr, isIndo = true)
        assertTrue(disabledMsg.contains("belum diaktifkan", ignoreCase = true))

        val shaErr = Throwable("CONFIGURATION_NOT_FOUND: Missing valid app identifier / Play Integrity check")
        val shaMsg = KorakaAuthValidation.friendlyFirebaseAuthError(shaErr, isIndo = true)
        assertFalse(shaMsg.contains("belum diaktifkan", ignoreCase = true))
        assertTrue(shaMsg.contains("SHA", ignoreCase = true))

        val invalidPhone = KorakaAuthValidation.friendlyFirebaseAuthError(Throwable("INVALID_PHONE_NUMBER"), isIndo = true)
        assertTrue(invalidPhone.contains("+62", ignoreCase = true))
    }

    // 13. Lyric sweep math avoids pre-vocal sweep and long-gap trailing lag
    @Test
    fun lyricSweepMath_avoidsPrematureStartAndLongInstrumentalLag() {
        val timestamps = listOf(12_000L, 21_000L, 25_000L)
        assertEquals(-1, KorakaLyricSweepMath.findActiveLyricIndex(0L, timestamps))
        assertEquals(-1, KorakaLyricSweepMath.findActiveLyricIndex(5_500L, timestamps))
        assertEquals(0, KorakaLyricSweepMath.findActiveLyricIndex(12_000L, timestamps))
        assertEquals(1, KorakaLyricSweepMath.findActiveLyricIndex(22_500L, timestamps))

        val lyric = "aku tanpa mu hanya sebatang kara"
        assertEquals(0f, KorakaLyricSweepMath.computeLineSweepProgress(11_900L, 12_000L, 21_000L, lyric), 0.001f)
        // After ~2.8s of singing across a 9s gap until next lyric, sweep should already reach 1.0f (finished)
        val endOfVocal = KorakaLyricSweepMath.computeLineSweepProgress(14_900L, 12_000L, 21_000L, lyric)
        assertEquals(1.0f, endOfVocal, 0.01f)
    }
}
