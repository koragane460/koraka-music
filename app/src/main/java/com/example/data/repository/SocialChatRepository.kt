package com.example.data.repository

import android.content.Context
import android.util.Log
import com.example.R
import com.example.data.model.MusicTrack
import com.example.data.remote.OperationType
import com.example.data.remote.handleFirestoreError
import com.example.data.remote.korakaFirestoreInstance
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.tasks.await

const val KORAKA_OWNER_EMAIL = "inspiration9102@gmail.com"
private const val TAG = "SocialChatRepo"

data class KorakaUserProfile(
    val userId: String = "",
    val korakaId: String = "",
    val korakaNumber: Int = 0,
    val displayName: String = "",
    val photoUrl: String = "",
    val isOwner: Boolean = false,
    val isOnline: Boolean = false,
    val lastActiveAtMs: Long = 0L
)

data class FriendListItem(
    val friendUid: String,
    val friendKorakaId: String,
    val friendName: String,
    val friendPhotoUrl: String,
    val chatId: String,
    val isOnline: Boolean = false,
    val lastActiveAtMs: Long = 0L,
    val isTypingToMe: Boolean = false,
    val lastMessage: String = "",
    val lastSenderUid: String = "",
    val lastMessageAtMs: Long = 0L,
    val isAddedFriend: Boolean = true
)

data class FriendRequestItem(
    val fromUid: String,
    val fromKorakaId: String,
    val fromName: String,
    val fromPhotoUrl: String,
    val createdAtMs: Long = 0L
)

data class ChatRoomState(
    val chatId: String = "",
    val participantUids: List<String> = emptyList(),
    val typingByUid: Map<String, Boolean> = emptyMap(),
    val lastMessage: String = "",
    val lastSenderUid: String = "",
    val lastMessageAtMs: Long = 0L
)

enum class MessageTickStatus {
    SENT_OFFLINE,      // 1 grey check: deliveredAt == null && readAt == null
    DELIVERED_ONLINE,  // 2 grey checks: deliveredAt != null && readAt == null
    READ_BLUE          // 2 blue checks: readAt != null
}

data class ChatMessageItem(
    val id: String,
    val senderUid: String,
    val recipientUid: String,
    val text: String,
    val sharedTrackId: String? = null,
    val sharedTrackTitle: String? = null,
    val sharedTrackArtist: String? = null,
    val sharedTrackArtworkUrl: String? = null,
    val createdAtMs: Long,
    val deliveredAtMs: Long? = null,
    val readAtMs: Long? = null,
    val localMediaUri: String? = null,
    val mediaType: String? = null // "image" or "video"
) {
    fun tickStatus(): MessageTickStatus = when {
        readAtMs != null -> MessageTickStatus.READ_BLUE
        deliveredAtMs != null -> MessageTickStatus.DELIVERED_ONLINE
        else -> MessageTickStatus.SENT_OFFLINE
    }
}

data class OwnerUpdateConfig(
    val githubRepoSlug: String = "",
    val autoCheckUpdates: Boolean = true
)

class SocialChatRepository(context: Context) {
    private val appContext = context.applicationContext

    private val firestore: FirebaseFirestore
        get() = korakaFirestoreInstance(appContext)

    @Volatile
    private var cachedUsers: List<KorakaUserProfile> = emptyList()

    @Volatile
    private var cachedUsersAtMs: Long = 0L
    private val userCacheTtlMs = 30_000L

    private val identityPrefs by lazy {
        appContext.getSharedPreferences("koraka_identity_cache", Context.MODE_PRIVATE)
    }

    fun getCachedUserProfile(uid: String): KorakaUserProfile? {
        if (uid.isBlank()) return null
        val krId = identityPrefs.getString("kr_id_$uid", null)?.takeIf { it.isNotBlank() } ?: return null
        val krNum = identityPrefs.getInt("kr_num_$uid", 0)
        val isOwner = identityPrefs.getBoolean("kr_owner_$uid", false)
        val name = identityPrefs.getString("kr_name_$uid", "").orEmpty()
        val photo = identityPrefs.getString("kr_photo_$uid", "").orEmpty()
        val authEmail = safeAuthUser()?.email
        return KorakaUserProfile(
            userId = uid,
            korakaId = krId,
            korakaNumber = krNum,
            displayName = name,
            photoUrl = photo,
            isOwner = isOwner && krNum == 1 && isEmailOwner(authEmail),
            isOnline = true
        )
    }

    private fun saveCachedUserProfile(profile: KorakaUserProfile) {
        if (profile.userId.isBlank() || profile.korakaId.isBlank()) return
        identityPrefs.edit()
            .putString("kr_id_${profile.userId}", profile.korakaId)
            .putInt("kr_num_${profile.userId}", profile.korakaNumber)
            .putBoolean("kr_owner_${profile.userId}", profile.isOwner)
            .putString("kr_name_${profile.userId}", profile.displayName)
            .putString("kr_photo_${profile.userId}", profile.photoUrl)
            .apply()
    }

    private fun safeAuthUser() =
        if (com.google.firebase.FirebaseApp.getApps(appContext).isNotEmpty()) {
            runCatching { Firebase.auth.currentUser }.getOrNull()
        } else {
            null
        }

    fun deterministicChatId(uid1: String, uid2: String): String {
        val sorted = listOf(uid1.trim(), uid2.trim()).sorted()
        return "${sorted[0]}__${sorted[1]}"
    }

    private fun sanitizeDocId(raw: String): String {
        return raw.replace(Regex("[^a-zA-Z0-9._-]"), "_")
            .take(150)
            .ifBlank { "doc_${System.currentTimeMillis()}" }
    }

    private fun isEmailOwner(email: String?): Boolean =
        email != null && email.trim().equals(KORAKA_OWNER_EMAIL, ignoreCase = true)

    suspend fun ensureCurrentUserProfile(): Result<KorakaUserProfile> {
        val authUser = safeAuthUser()
            ?: return Result.failure(IllegalStateException("Not signed in"))
        val uid = authUser.uid
        val displayName = authUser.displayName?.trim()?.take(80).orEmpty()
            .ifBlank { authUser.email?.substringBefore("@")?.take(40).orEmpty() }
            .ifBlank { "Koraka Listener" }
        val photoUrl = authUser.photoUrl?.toString()?.take(1000).orEmpty()
        val emailIsOwner = isEmailOwner(authUser.email)

        var lastError: Exception? = null
        repeat(2) { attempt ->
            try {
                val userRef = firestore.collection("users").document(uid)
                val existing = userRef.get().await()
                val existingProfile = existing.toKorakaUserProfile()
                if (existing.exists() && existingProfile != null && existingProfile.korakaId.isNotBlank()) {
                    val updateMap = hashMapOf<String, Any>(
                        "displayName" to displayName,
                        "displayNameLower" to displayName.lowercase(),
                        "photoUrl" to photoUrl,
                        "isOnline" to true,
                        "lastActiveAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    runCatching { userRef.update(updateMap).await() }
                    val verifiedOwner = existingProfile.korakaNumber == 1 &&
                        existingProfile.isOwner &&
                        emailIsOwner
                    val resolved = existingProfile.copy(
                        displayName = displayName,
                        photoUrl = photoUrl,
                        isOwner = verifiedOwner,
                        isOnline = true
                    )
                    saveCachedUserProfile(resolved)
                    return Result.success(resolved)
                }

                // Recover an existing KR-<n> claim owned by this UID (e.g. after reinstall or interrupted write)
                val recoveredClaim = runCatching {
                    firestore.collection("korakaIds")
                        .whereEqualTo("uid", uid)
                        .limit(1)
                        .get()
                        .await()
                        .documents
                        .firstOrNull()
                }.getOrNull()

                if (recoveredClaim != null && recoveredClaim.exists()) {
                    val recId = recoveredClaim.getString("korakaId") ?: recoveredClaim.id
                    val recNum = (recoveredClaim.get("korakaNumber") as? Number)?.toInt()
                        ?: recId.removePrefix("KR-").toIntOrNull()
                        ?: 0
                    if (recId.startsWith("KR-") && recNum >= 1) {
                        val isVerifiedOwner = recNum == 1 && emailIsOwner
                        val payload = mapOf(
                            "userId" to uid,
                            "korakaId" to recId,
                            "korakaNumber" to recNum.toLong(),
                            "displayName" to displayName,
                            "displayNameLower" to displayName.lowercase(),
                            "photoUrl" to photoUrl,
                            "isOwner" to isVerifiedOwner,
                            "isOnline" to true,
                            "lastActiveAt" to FieldValue.serverTimestamp(),
                            "createdAt" to (existing.getTimestamp("createdAt") ?: FieldValue.serverTimestamp()),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                        userRef.set(payload, SetOptions.merge()).await()
                        val recoveredProfile = KorakaUserProfile(
                            userId = uid,
                            korakaId = recId,
                            korakaNumber = recNum,
                            displayName = displayName,
                            photoUrl = photoUrl,
                            isOwner = isVerifiedOwner,
                            isOnline = true,
                            lastActiveAtMs = System.currentTimeMillis()
                        )
                        saveCachedUserProfile(recoveredProfile)
                        cachedUsersAtMs = 0L
                        return Result.success(recoveredProfile)
                    }
                }

                val counterRef = firestore.collection("meta").document("korakaCounter")
                val allocated = firestore.runTransaction { tx ->
                    val existingInTx = tx.get(userRef)
                    val existingInTxProfile = existingInTx.toKorakaUserProfile()
                    if (existingInTx.exists() && existingInTxProfile != null && existingInTxProfile.korakaId.isNotBlank()) {
                        return@runTransaction existingInTxProfile
                    }

                    val counterSnap = tx.get(counterRef)
                    var candidate = if (!counterSnap.exists()) {
                        1
                    } else {
                        ((counterSnap.get("nextNumber") as? Number)?.toInt() ?: 2).coerceAtLeast(1)
                    }

                    // Skip over any already-claimed KR-<n> doc to avoid immutable overwrite errors
                    var claimRef = firestore.collection("korakaIds").document("KR-$candidate")
                    var attempts = 0
                    while (attempts < 6) {
                        val claimSnap = tx.get(claimRef)
                        if (!claimSnap.exists()) break
                        val ownerOfClaim = claimSnap.getString("uid")
                        if (ownerOfClaim == uid) break
                        candidate += 1
                        claimRef = firestore.collection("korakaIds").document("KR-$candidate")
                        attempts += 1
                    }

                    val korakaId = "KR-$candidate"
                    val isVerifiedOwner = candidate == 1 && emailIsOwner

                    if (!counterSnap.exists()) {
                        tx.set(
                            counterRef,
                            mapOf(
                                "nextNumber" to (candidate + 1).toLong(),
                                "ownerUid" to if (emailIsOwner) uid else ""
                            )
                        )
                    } else {
                        tx.update(counterRef, "nextNumber", (candidate + 1).toLong())
                    }

                    val claimSnapFinal = tx.get(claimRef)
                    if (!claimSnapFinal.exists()) {
                        tx.set(
                            claimRef,
                            mapOf(
                                "uid" to uid,
                                "korakaId" to korakaId,
                                "korakaNumber" to candidate.toLong(),
                                "createdAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }

                    tx.set(
                        userRef,
                        mapOf(
                            "userId" to uid,
                            "korakaId" to korakaId,
                            "korakaNumber" to candidate.toLong(),
                            "displayName" to displayName,
                            "displayNameLower" to displayName.lowercase(),
                            "photoUrl" to photoUrl,
                            "isOwner" to isVerifiedOwner,
                            "isOnline" to true,
                            "lastActiveAt" to FieldValue.serverTimestamp(),
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        ),
                        SetOptions.merge()
                    )
                    KorakaUserProfile(
                        userId = uid,
                        korakaId = korakaId,
                        korakaNumber = candidate,
                        displayName = displayName,
                        photoUrl = photoUrl,
                        isOwner = isVerifiedOwner,
                        isOnline = true,
                        lastActiveAtMs = System.currentTimeMillis()
                    )
                }.await()
                saveCachedUserProfile(allocated)
                cachedUsersAtMs = 0L
                return Result.success(allocated)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                lastError = e
                val fsCode = generateSequence<Throwable>(e) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()?.code?.name
                Log.w(TAG, "ensureCurrentUserProfile attempt ${attempt + 1} failed (${fsCode ?: "ERR"}): ${e.message}")
                if (attempt == 0) {
                    kotlinx.coroutines.delay(500)
                }
            }
        }
        Log.e(TAG, "Failed to ensure Koraka profile after retries", lastError)
        // Return cached profile if offline/transiently unreachable so the UI keeps the user's ID
        getCachedUserProfile(uid)?.let { return Result.success(it) }
        return Result.failure(lastError ?: IllegalStateException("Failed to load Koraka ID"))
    }

    suspend fun setPresenceOnline(online: Boolean) {
        val uid = safeAuthUser()?.uid ?: return
        try {
            val userRef = firestore.collection("users").document(uid)
            val snap = userRef.get().await()
            if (snap.exists()) {
                userRef.update(
                    mapOf(
                        "isOnline" to online,
                        "lastActiveAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Presence update skipped: ${e.message}")
        }
    }

    suspend fun updateCurrentUserDisplayName(rawName: String) {
        val clean = rawName.trim().take(80)
        val uid = safeAuthUser()?.uid ?: return
        if (clean.isBlank()) return
        getCachedUserProfile(uid)?.let { cached ->
            saveCachedUserProfile(cached.copy(displayName = clean))
        }
        try {
            val userRef = firestore.collection("users").document(uid)
            val snap = userRef.get().await()
            if (snap.exists()) {
                userRef.update(
                    mapOf(
                        "displayName" to clean,
                        "displayNameLower" to clean.lowercase(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Display name sync skipped: ${e.message}")
        }
    }

    fun observeCurrentUserProfile(uid: String): Flow<KorakaUserProfile?> = callbackFlow {
        val reg: ListenerRegistration = firestore.collection("users").document(uid)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    close(err)
                    return@addSnapshotListener
                }
                val emailIsOwner = isEmailOwner(safeAuthUser()?.email)
                val parsed = snap?.toKorakaUserProfile()?.let { p ->
                    p.copy(isOwner = p.isOwner && p.korakaNumber == 1 && emailIsOwner)
                }
                trySend(parsed)
            }
        awaitClose { reg.remove() }
    }.catch { err ->
        if (err is CancellationException) throw err
        val fsErr = generateSequence(err) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
        Log.w(TAG, "observeCurrentUserProfile error: ${fsErr?.code ?: err.message}")
        emit(null)
    }

    fun observeUserProfile(uid: String): Flow<KorakaUserProfile?> = callbackFlow {
        val reg = firestore.collection("users").document(uid)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    close(err)
                    return@addSnapshotListener
                }
                trySend(snap?.toKorakaUserProfile())
            }
        awaitClose { reg.remove() }
    }.catch { err ->
        if (err is CancellationException) throw err
        emit(null)
    }

    suspend fun loadSuggestedUsers(limitCount: Int = 20): Result<List<KorakaUserProfile>> {
        val uid = safeAuthUser()?.uid
            ?: return Result.failure(IllegalStateException("Not signed in"))
        return try {
            val all = loadDirectoryUsersCached()
            Result.success(all.filter { it.userId != uid }.take(limitCount))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Suggested users failed: ${e.message}")
            Result.failure(e)
        }
    }

    private suspend fun loadDirectoryUsersCached(forceRefresh: Boolean = false): List<KorakaUserProfile> {
        val now = System.currentTimeMillis()
        val existing = cachedUsers
        if (!forceRefresh && existing.isNotEmpty() && (now - cachedUsersAtMs) < userCacheTtlMs) {
            return existing
        }
        val docs = firestore.collection("users")
            .limit(100)
            .get()
            .await()
        val parsed = docs.documents.mapNotNull { it.toKorakaUserProfile() }
        cachedUsers = parsed
        cachedUsersAtMs = now
        return parsed
    }

    suspend fun searchUsersByIdOrName(rawQuery: String): Result<List<KorakaUserProfile>> {
        val uid = safeAuthUser()?.uid
            ?: return Result.failure(IllegalStateException("Not signed in"))
        val trimmed = rawQuery.trim()
        if (trimmed.isBlank()) return Result.success(emptyList())

        return try {
            val normalizedId = when {
                trimmed.matches(Regex("^[Kk][Rr]-?\\d+$")) -> {
                    val digits = trimmed.filter { it.isDigit() }
                    "KR-$digits"
                }
                trimmed.all { it.isDigit() } -> "KR-$trimmed"
                else -> trimmed.uppercase()
            }

            // Fast in-memory match against cached directory (instant keystroke feedback)
            val directory = loadDirectoryUsersCached()
            val results = linkedMapOf<String, KorakaUserProfile>()
            directory
                .filter {
                    it.userId != uid && (
                        it.korakaId.equals(normalizedId, ignoreCase = true) ||
                            it.korakaId.contains(trimmed, ignoreCase = true) ||
                            it.displayName.contains(trimmed, ignoreCase = true)
                        )
                }
                .forEach { results[it.userId] = it }

            // Fallback exact Firestore lookup if directory cache didn't contain an exact KR-ID
            if (results.isEmpty() && normalizedId.startsWith("KR-")) {
                val idDocs = firestore.collection("users")
                    .whereEqualTo("korakaId", normalizedId)
                    .limit(10)
                    .get()
                    .await()
                idDocs.documents.mapNotNull { it.toKorakaUserProfile() }
                    .filter { it.userId != uid }
                    .forEach { results[it.userId] = it }
            }

            Result.success(results.values.toList())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "User search failed", e)
            Result.failure(e)
        }
    }

    fun observeFriendsAndChats(uid: String): Flow<List<FriendListItem>> {
        val friendsFlow: Flow<List<FriendRecord>> = callbackFlow {
            val reg = firestore.collection("users").document(uid).collection("friends")
                .addSnapshotListener { snap, err ->
                    if (err != null) {
                        close(err)
                        return@addSnapshotListener
                    }
                    val list = snap?.documents?.mapNotNull { doc ->
                        val fUid = doc.getString("friendUid") ?: return@mapNotNull null
                        FriendRecord(
                            friendUid = fUid,
                            friendKorakaId = doc.getString("friendKorakaId").orEmpty(),
                            friendName = doc.getString("friendName").orEmpty(),
                            friendPhotoUrl = doc.getString("friendPhotoUrl").orEmpty(),
                            chatId = doc.getString("chatId") ?: deterministicChatId(uid, fUid)
                        )
                    }.orEmpty()
                    trySend(list)
                }
            awaitClose { reg.remove() }
        }.catch { err ->
            if (err is CancellationException) throw err
            emit(emptyList())
        }

        val chatsFlow: Flow<List<ChatRoomState>> = callbackFlow {
            val reg = firestore.collection("chats")
                .whereArrayContains("participantUids", uid)
                .addSnapshotListener { snap, err ->
                    if (err != null) {
                        close(err)
                        return@addSnapshotListener
                    }
                    val rooms = snap?.documents?.mapNotNull { it.toChatRoomState() }.orEmpty()
                    trySend(rooms)
                }
            awaitClose { reg.remove() }
        }.catch { err ->
            if (err is CancellationException) throw err
            emit(emptyList())
        }

        val usersFlow: Flow<Map<String, KorakaUserProfile>> = callbackFlow {
            val reg = firestore.collection("users")
                .limit(100)
                .addSnapshotListener { snap, err ->
                    if (err != null) {
                        close(err)
                        return@addSnapshotListener
                    }
                    val map = snap?.documents?.mapNotNull { it.toKorakaUserProfile() }
                        ?.associateBy { it.userId }
                        .orEmpty()
                    trySend(map)
                }
            awaitClose { reg.remove() }
        }.catch { err ->
            if (err is CancellationException) throw err
            emit(emptyMap())
        }

        return combine(friendsFlow, chatsFlow, usersFlow) { friends, rooms, usersMap ->
            val roomsByOtherUid = mutableMapOf<String, ChatRoomState>()
            rooms.forEach { room ->
                val otherUid = room.participantUids.firstOrNull { it != uid } ?: return@forEach
                roomsByOtherUid[otherUid] = room
            }

            val mergedByUid = linkedMapOf<String, FriendListItem>()
            friends.forEach { rec ->
                val profile = usersMap[rec.friendUid]
                val room = roomsByOtherUid[rec.friendUid]
                mergedByUid[rec.friendUid] = FriendListItem(
                    friendUid = rec.friendUid,
                    friendKorakaId = profile?.korakaId?.ifBlank { rec.friendKorakaId } ?: rec.friendKorakaId,
                    friendName = profile?.displayName?.ifBlank { rec.friendName } ?: rec.friendName,
                    friendPhotoUrl = profile?.photoUrl?.ifBlank { rec.friendPhotoUrl } ?: rec.friendPhotoUrl,
                    chatId = room?.chatId ?: rec.chatId,
                    isOnline = profile?.isOnline == true,
                    lastActiveAtMs = profile?.lastActiveAtMs ?: 0L,
                    isTypingToMe = room?.typingByUid?.get(rec.friendUid) == true,
                    lastMessage = room?.lastMessage.orEmpty(),
                    lastSenderUid = room?.lastSenderUid.orEmpty(),
                    lastMessageAtMs = room?.lastMessageAtMs ?: 0L,
                    isAddedFriend = true
                )
            }

            // Include incoming active conversations from peers even before adding back
            roomsByOtherUid.forEach { (otherUid, room) ->
                if (otherUid !in mergedByUid) {
                    val profile = usersMap[otherUid]
                    if (profile != null) {
                        mergedByUid[otherUid] = FriendListItem(
                            friendUid = otherUid,
                            friendKorakaId = profile.korakaId,
                            friendName = profile.displayName,
                            friendPhotoUrl = profile.photoUrl,
                            chatId = room.chatId,
                            isOnline = profile.isOnline,
                            lastActiveAtMs = profile.lastActiveAtMs,
                            isTypingToMe = room.typingByUid[otherUid] == true,
                            lastMessage = room.lastMessage,
                            lastSenderUid = room.lastSenderUid,
                            lastMessageAtMs = room.lastMessageAtMs,
                            isAddedFriend = false
                        )
                    }
                }
            }

            mergedByUid.values.sortedWith(
                compareByDescending<FriendListItem> { it.lastMessageAtMs }
                    .thenByDescending { it.isOnline }
                    .thenBy { it.friendName.lowercase() }
            )
        }
    }

    suspend fun addFriend(friend: KorakaUserProfile): Result<String> {
        val uid = safeAuthUser()?.uid
            ?: return Result.failure(IllegalStateException("Not signed in"))
        if (friend.userId.isBlank() || friend.userId == uid) {
            return Result.failure(IllegalArgumentException("Invalid friend profile"))
        }
        val chatId = sanitizeDocId(deterministicChatId(uid, friend.userId))
        return try {
            val friendRef = firestore.collection("users").document(uid)
                .collection("friends").document(friend.userId)
            val existing = friendRef.get().await()
            val friendMap = linkedMapOf<String, Any?>(
                "userId" to uid,
                "friendUid" to friend.userId,
                "friendKorakaId" to friend.korakaId.ifBlank { "KR-1" },
                "friendName" to friend.displayName.take(80).ifBlank { "Koraka User" },
                "friendPhotoUrl" to friend.photoUrl.take(1000).ifBlank { null },
                "chatId" to chatId,
                "createdAt" to (existing.getTimestamp("createdAt") ?: FieldValue.serverTimestamp()),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            friendRef.set(friendMap).await()

            ensureChatRoom(chatId, uid, friend.userId)
            Result.success(chatId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Failed adding friend", e)
            Result.failure(e)
        }
    }

    suspend fun sendFriendRequest(
        target: KorakaUserProfile,
        myProfile: KorakaUserProfile?
    ): Result<Unit> {
        val authUser = safeAuthUser()
            ?: return Result.failure(IllegalStateException("Not signed in"))
        val uid = authUser.uid
        if (target.userId.isBlank() || target.userId == uid) {
            return Result.failure(IllegalArgumentException("Invalid target user"))
        }
        return try {
            val myName = myProfile?.displayName?.ifBlank { null }
                ?: authUser.displayName?.trim().orEmpty().ifBlank { "Koraka Listener" }
            val myKorakaId = myProfile?.korakaId?.ifBlank { null } ?: "KR-1"
            val myPhoto = myProfile?.photoUrl?.ifBlank { null }
                ?: authUser.photoUrl?.toString().orEmpty()
            val reqRef = firestore.collection("users").document(target.userId)
                .collection("friendRequests").document(uid)
            val payload = linkedMapOf<String, Any?>(
                "fromUid" to uid,
                "fromKorakaId" to myKorakaId,
                "fromName" to myName.take(80),
                "fromPhotoUrl" to myPhoto.take(1000).ifBlank { null },
                "createdAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            reqRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Failed sending friend request", e)
            Result.failure(e)
        }
    }

    fun observeIncomingFriendRequests(uid: String): Flow<List<FriendRequestItem>> = callbackFlow {
        val reg = firestore.collection("users").document(uid)
            .collection("friendRequests")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(50)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    close(err)
                    return@addSnapshotListener
                }
                val list = snap?.documents?.mapNotNull { doc ->
                    val fromUid = doc.getString("fromUid") ?: doc.id
                    if (fromUid.isBlank()) return@mapNotNull null
                    val ts = doc.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    FriendRequestItem(
                        fromUid = fromUid,
                        fromKorakaId = doc.getString("fromKorakaId").orEmpty(),
                        fromName = doc.getString("fromName").orEmpty().ifBlank { "Koraka Listener" },
                        fromPhotoUrl = doc.getString("fromPhotoUrl").orEmpty(),
                        createdAtMs = ts?.toDate()?.time ?: 0L
                    )
                }.orEmpty()
                trySend(list)
            }
        awaitClose { reg.remove() }
    }.catch { err ->
        if (err is CancellationException) throw err
        emit(emptyList())
    }

    suspend fun acceptFriendRequest(req: FriendRequestItem): Result<String> {
        val profile = KorakaUserProfile(
            userId = req.fromUid,
            korakaId = req.fromKorakaId.ifBlank { "KR-1" },
            displayName = req.fromName,
            photoUrl = req.fromPhotoUrl
        )
        val addRes = addFriend(profile)
        return addRes.onSuccess {
            declineFriendRequest(req.fromUid)
        }
    }

    suspend fun declineFriendRequest(fromUid: String): Result<Unit> {
        val uid = safeAuthUser()?.uid
            ?: return Result.failure(IllegalStateException("Not signed in"))
        return try {
            firestore.collection("users").document(uid)
                .collection("friendRequests").document(fromUid)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Failed declining friend request", e)
            Result.failure(e)
        }
    }

    suspend fun removeFriend(friendUid: String): Result<Unit> {
        val uid = safeAuthUser()?.uid
            ?: return Result.failure(IllegalStateException("Not signed in"))
        return try {
            firestore.collection("users").document(uid)
                .collection("friends").document(friendUid)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Failed removing friend", e)
            Result.failure(e)
        }
    }

    private suspend fun ensureChatRoom(chatId: String, uidA: String, uidB: String) {
        val roomRef = firestore.collection("chats").document(chatId)
        val snap = roomRef.get().await()
        if (!snap.exists()) {
            val sortedParticipants = listOf(uidA, uidB).sorted()
            roomRef.set(
                mapOf(
                    "participantUids" to sortedParticipants,
                    "typingByUid" to mapOf(uidA to false, uidB to false),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    fun observeChatRoom(chatId: String): Flow<ChatRoomState?> = callbackFlow {
        val reg = firestore.collection("chats").document(chatId)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    close(err)
                    return@addSnapshotListener
                }
                trySend(snap?.toChatRoomState())
            }
        awaitClose { reg.remove() }
    }.catch { err ->
        if (err is CancellationException) throw err
        emit(null)
    }

    fun observeMessages(chatId: String, currentUid: String): Flow<List<ChatMessageItem>> = callbackFlow {
        val reg = firestore.collection("chats").document(chatId)
            .collection("messages")
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .limitToLast(200)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    close(err)
                    return@addSnapshotListener
                }
                val list = snap?.documents?.mapNotNull { it.toChatMessageItem() }.orEmpty()
                trySend(list)

                // Automatically mark incoming unread messages as delivered + read while chat is open
                val unreadIncoming = snap?.documents.orEmpty().filter { doc ->
                    doc.getString("recipientUid") == currentUid &&
                        (doc.getTimestamp("readAt") == null || doc.getTimestamp("deliveredAt") == null)
                }
                if (unreadIncoming.isNotEmpty()) {
                    val batch = firestore.batch()
                    unreadIncoming.forEach { doc ->
                        val updates = mutableMapOf<String, Any>("readAt" to FieldValue.serverTimestamp())
                        if (doc.getTimestamp("deliveredAt") == null) {
                            updates["deliveredAt"] = FieldValue.serverTimestamp()
                        }
                        batch.update(doc.reference, updates)
                    }
                    batch.commit()
                }
            }
        awaitClose { reg.remove() }
    }.catch { err ->
        if (err is CancellationException) throw err
        emit(emptyList())
    }

    /**
     * Marks any incoming messages across all user's chats as delivered (double grey tick)
     * whenever the user comes online in Koraka, without marking them read yet.
     */
    suspend fun markIncomingChatsDelivered(uid: String) {
        try {
            val chatDocs = firestore.collection("chats")
                .whereArrayContains("participantUids", uid)
                .get()
                .await()
            chatDocs.documents.forEach { chatDoc ->
                val msgs = chatDoc.reference.collection("messages")
                    .limitToLast(50)
                    .get()
                    .await()
                val undelivered = msgs.documents.filter {
                    it.getString("recipientUid") == uid && it.getTimestamp("deliveredAt") == null
                }
                if (undelivered.isNotEmpty()) {
                    val batch = firestore.batch()
                    undelivered.forEach { msgDoc ->
                        batch.update(msgDoc.reference, "deliveredAt", FieldValue.serverTimestamp())
                    }
                    batch.commit().await()
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "markIncomingChatsDelivered skipped: ${e.message}")
        }
    }

    suspend fun sendMessage(
        chatId: String,
        recipientUid: String,
        text: String,
        sharedTrack: MusicTrack? = null
    ): Result<Unit> {
        val uid = safeAuthUser()?.uid
            ?: return Result.failure(IllegalStateException("Not signed in"))
        val cleanText = text.trim().take(2000)
        if (cleanText.isBlank()) return Result.failure(IllegalArgumentException("Empty message"))

        return try {
            ensureChatRoom(chatId, uid, recipientUid)
            val participants = listOf(uid, recipientUid).sorted()
            val msgId = "msg_${System.currentTimeMillis()}_${(1000..9999).random()}"
            val payload = linkedMapOf<String, Any?>(
                "senderUid" to uid,
                "recipientUid" to recipientUid,
                "participantUids" to participants,
                "text" to cleanText,
                "sharedTrackId" to sharedTrack?.id?.take(128),
                "sharedTrackTitle" to sharedTrack?.title?.take(240),
                "sharedTrackArtist" to sharedTrack?.artist?.take(200),
                "sharedTrackArtworkUrl" to sharedTrack?.artworkUrl?.take(1000),
                "createdAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            firestore.collection("chats").document(chatId)
                .collection("messages").document(msgId)
                .set(payload)
                .await()

            firestore.collection("chats").document(chatId)
                .update(
                    mapOf(
                        "lastMessage" to cleanText.take(500),
                        "lastSenderUid" to uid,
                        "lastMessageAt" to FieldValue.serverTimestamp(),
                        "typingByUid.$uid" to false,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "sendMessage failed", e)
            Result.failure(e)
        }
    }

    suspend fun setTyping(chatId: String, isTyping: Boolean) {
        val uid = safeAuthUser()?.uid ?: return
        try {
            val roomRef = firestore.collection("chats").document(chatId)
            val snap = roomRef.get().await()
            if (snap.exists()) {
                roomRef.update(
                    mapOf(
                        "typingByUid.$uid" to isTyping,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
        }
    }

    fun observeAppUpdateConfig(): Flow<OwnerUpdateConfig?> = callbackFlow {
        val reg = firestore.collection("appConfig").document("updates")
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    close(err)
                    return@addSnapshotListener
                }
                if (snap == null || !snap.exists()) {
                    trySend(null)
                } else {
                    trySend(
                        OwnerUpdateConfig(
                            githubRepoSlug = snap.getString("githubRepoSlug").orEmpty(),
                            autoCheckUpdates = snap.getBoolean("autoCheckUpdates") ?: true
                        )
                    )
                }
            }
        awaitClose { reg.remove() }
    }.catch { err ->
        if (err is CancellationException) throw err
        emit(null)
    }

    suspend fun saveAppUpdateConfig(repoSlug: String, autoCheck: Boolean): Result<Unit> {
        val user = safeAuthUser()
            ?: return Result.failure(IllegalStateException("Not signed in"))
        if (!isEmailOwner(user.email)) {
            return Result.failure(SecurityException("Only owner KR-1 can update GitHub configuration."))
        }
        val path = "appConfig/updates"
        return try {
            val payload = mapOf(
                "githubRepoSlug" to repoSlug.trim().take(200),
                "autoCheckUpdates" to autoCheck,
                "updatedByUid" to user.uid,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            firestore.document(path).set(payload, SetOptions.merge()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
        }
    }

    private data class FriendRecord(
        val friendUid: String,
        val friendKorakaId: String,
        val friendName: String,
        val friendPhotoUrl: String,
        val chatId: String
    )

    private fun DocumentSnapshot.toKorakaUserProfile(): KorakaUserProfile? {
        if (!exists()) return null
        val uid = getString("userId") ?: id
        val krId = getString("korakaId")?.trim()?.takeIf { it.isNotBlank() } ?: return null
        val rawNum = get("korakaNumber")
        val krNum = when (rawNum) {
            is Number -> rawNum.toInt()
            is String -> rawNum.toIntOrNull()
            else -> null
        } ?: krId.removePrefix("KR-").toIntOrNull() ?: 0
        val name = getString("displayName") ?: "Koraka User"
        val ts = getTimestamp("lastActiveAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        val parsed = KorakaUserProfile(
            userId = uid,
            korakaId = krId,
            korakaNumber = krNum,
            displayName = name,
            photoUrl = getString("photoUrl").orEmpty(),
            isOwner = getBoolean("isOwner") ?: false,
            isOnline = getBoolean("isOnline") ?: false,
            lastActiveAtMs = ts?.toDate()?.time ?: 0L
        )
        if (uid == safeAuthUser()?.uid && parsed.korakaId.isNotBlank()) {
            saveCachedUserProfile(parsed)
        }
        return parsed
    }

    private fun DocumentSnapshot.toChatRoomState(): ChatRoomState? {
        if (!exists()) return null
        @Suppress("UNCHECKED_CAST")
        val participants = (get("participantUids") as? List<*>)?.mapNotNull { it as? String }.orEmpty()
        @Suppress("UNCHECKED_CAST")
        val typingRaw = (get("typingByUid") as? Map<*, *>)?.entries
            ?.mapNotNull { (k, v) ->
                val key = k as? String ?: return@mapNotNull null
                val flag = v as? Boolean ?: false
                key to flag
            }?.toMap().orEmpty()
        val lastTs = getTimestamp("lastMessageAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        return ChatRoomState(
            chatId = id,
            participantUids = participants,
            typingByUid = typingRaw,
            lastMessage = getString("lastMessage").orEmpty(),
            lastSenderUid = getString("lastSenderUid").orEmpty(),
            lastMessageAtMs = lastTs?.toDate()?.time ?: 0L
        )
    }

    private fun DocumentSnapshot.toChatMessageItem(): ChatMessageItem? {
        if (!exists()) return null
        val sender = getString("senderUid") ?: return null
        val recipient = getString("recipientUid") ?: return null
        val text = getString("text") ?: return null
        val created = getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        val delivered = getTimestamp("deliveredAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        val read = getTimestamp("readAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        return ChatMessageItem(
            id = id,
            senderUid = sender,
            recipientUid = recipient,
            text = text,
            sharedTrackId = getString("sharedTrackId"),
            sharedTrackTitle = getString("sharedTrackTitle"),
            sharedTrackArtist = getString("sharedTrackArtist"),
            sharedTrackArtworkUrl = getString("sharedTrackArtworkUrl"),
            createdAtMs = created?.toDate()?.time ?: System.currentTimeMillis(),
            deliveredAtMs = delivered?.toDate()?.time,
            readAtMs = read?.toDate()?.time
        )
    }
}
