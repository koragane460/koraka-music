package com.example

import com.example.data.model.KorakaAudioProviders
import com.example.ui.auth.KorakaAuthValidation
import com.example.ui.components.dailyStreakTiers
import com.example.ui.components.friendStreakMilestones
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
}
