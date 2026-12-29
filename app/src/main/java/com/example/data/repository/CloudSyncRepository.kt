package com.example.data.repository

import android.content.Context
import com.example.data.local.AudioSettings
import com.example.data.model.MusicPlaylist
import com.example.data.model.MusicTrack
import com.example.data.remote.OperationType
import com.example.data.remote.handleFirestoreError
import com.example.data.remote.korakaFirestoreInstance
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

data class SyncSnapshot(
    val remoteLikedTracks: List<MusicTrack>,
    val remotePlaylists: List<MusicPlaylist>,
    val remoteAudioSettings: AudioSettings?
)

class CloudSyncRepository(context: Context) {
    private val appContext = context.applicationContext

    private val firestore: FirebaseFirestore
        get() = korakaFirestoreInstance(appContext)

    private fun requireUserId(): String {
        val uid = if (FirebaseApp.getApps(appContext).isNotEmpty()) {
            Firebase.auth.currentUser?.uid
        } else null
        check(!uid.isNullOrBlank()) { "Please sign in with Google first." }
        return uid
    }

    private fun sanitizeDocId(raw: String): String {
        return raw.replace(Regex("[^a-zA-Z0-9._-]"), "_")
            .take(120)
            .ifBlank { "item_${raw.hashCode().toUInt()}" }
    }

    /**
     * Fetches current remote docs once, diffs unchanged items, and pushes updates
     * in a single Firestore WriteBatch (fast, gentle on quota, atomic across updates).
     */
    suspend fun syncAll(
        localLikedTracks: List<MusicTrack>,
        localPlaylists: List<MusicPlaylist>,
        localAudioSettings: AudioSettings
    ): Result<SyncSnapshot> {
        return try {
            val uid = requireUserId()
            val likedPath = "users/$uid/likedTracks"
            val playlistPath = "users/$uid/playlists"
            val settingsPath = "users/$uid/settings/audio"

            // 1. Read existing remote collections ONCE
            val remoteLikedDocs = try {
                firestore.collection(likedPath).get().await().documents
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.LIST, likedPath)
            }
            val remoteLikedById = remoteLikedDocs.associateBy { it.id }

            val remotePlaylistDocs = try {
                firestore.collection(playlistPath).get().await().documents
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.LIST, playlistPath)
            }
            val remotePlaylistsById = remotePlaylistDocs.associateBy { it.id }

            val remoteSettingsDoc = try {
                firestore.document(settingsPath).get().await()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.GET, settingsPath)
            }

            // 2. Stage only new/changed items into one WriteBatch
            val batch = firestore.batch()
            var pendingWrites = 0

            val mergedLikedMap = LinkedHashMap<String, MusicTrack>()
            remoteLikedDocs.mapNotNull { it.toLikedTrack() }.forEach { mergedLikedMap[it.id] = it }

            localLikedTracks
                .filterNot { it.sourceLabel == "File HP" }
                .take(100)
                .forEach { track ->
                    val docId = sanitizeDocId(track.id)
                    mergedLikedMap[docId] = track
                    val existing = remoteLikedById[docId]
                    val unchanged = existing != null &&
                        existing.getString("title") == track.title.take(240) &&
                        existing.getString("artist") == track.artist.take(200) &&
                        existing.getString("sourceLabel") == track.sourceLabel.take(60).ifBlank { "Deezer" } &&
                        existing.getString("artworkUrl").orEmpty() == track.artworkUrl.take(1000)
                    if (!unchanged) {
                        val payload = linkedMapOf<String, Any?>(
                            "userId" to uid,
                            "trackId" to docId,
                            "title" to track.title.take(240),
                            "artist" to track.artist.take(200),
                            "album" to track.album.take(200).ifBlank { null },
                            "artworkUrl" to track.artworkUrl.take(1000).ifBlank { null },
                            "previewUrl" to track.previewUrl?.take(1500)?.ifBlank { null },
                            "durationMs" to track.durationMs.coerceIn(0L, 86_400_000L),
                            "genre" to track.genre.take(100).ifBlank { null },
                            "releaseDate" to track.releaseDate.take(40).ifBlank { null },
                            "ytMusicSearchUrl" to track.ytMusicSearchUrl.take(1000).ifBlank { null },
                            "sourceLabel" to track.sourceLabel.take(60).ifBlank { "Deezer" },
                            "isFullTrack" to track.isFullTrack,
                            "updatedAt" to FieldValue.serverTimestamp(),
                            "createdAt" to (existing?.getTimestamp("createdAt") ?: FieldValue.serverTimestamp())
                        ).filterValues { it != null }
                        batch.set(firestore.collection(likedPath).document(docId), payload, SetOptions.merge())
                        pendingWrites += 1
                    }
                }

            val mergedPlaylistsMap = LinkedHashMap<String, MusicPlaylist>()
            remotePlaylistDocs.mapNotNull { doc -> doc.toPlaylist()?.let { doc.id to it } }
                .forEach { (k, v) -> mergedPlaylistsMap[k] = v }

            localPlaylists.take(50).forEach { playlist ->
                val plKey = sanitizeDocId("pl_${playlist.name.lowercase().trim()}_${playlist.id}")
                mergedPlaylistsMap[plKey] = playlist
                val existing = remotePlaylistsById[plKey]
                val unchanged = existing != null &&
                    existing.getString("name") == playlist.name.take(120) &&
                    existing.getString("description").orEmpty() == playlist.description.take(300) &&
                    (existing.getLong("trackCount") ?: 0L).toInt() == playlist.trackCount.coerceIn(0, 5000)
                if (!unchanged) {
                    val payload = linkedMapOf<String, Any?>(
                        "userId" to uid,
                        "playlistKey" to plKey,
                        "name" to playlist.name.take(120),
                        "description" to playlist.description.take(300).ifBlank { null },
                        "coverUrl" to playlist.coverUrl.take(1000).ifBlank { null },
                        "trackCount" to playlist.trackCount.coerceIn(0, 5000),
                        "updatedAt" to FieldValue.serverTimestamp(),
                        "createdAt" to (existing?.getTimestamp("createdAt") ?: FieldValue.serverTimestamp())
                    ).filterValues { it != null }
                    batch.set(firestore.collection(playlistPath).document(plKey), payload, SetOptions.merge())
                    pendingWrites += 1
                }
            }

            val localSpeed = localAudioSettings.playbackSpeed.toDouble().coerceIn(0.5, 2.0)
            val localPreset = localAudioSettings.equalizerPreset.take(30).ifBlank { "Flat" }
            val settingsUnchanged = remoteSettingsDoc.exists() &&
                kotlin.math.abs((remoteSettingsDoc.getDouble("playbackSpeed") ?: 1.0) - localSpeed) < 0.01 &&
                (remoteSettingsDoc.getBoolean("autoPlayNext") ?: true) == localAudioSettings.autoPlayNext &&
                (remoteSettingsDoc.getLong("bassBoostStrength") ?: 0L).toInt() == localAudioSettings.bassBoostStrength.coerceIn(0, 1000) &&
                remoteSettingsDoc.getString("equalizerPreset") == localPreset

            if (!settingsUnchanged) {
                val settingsMap = linkedMapOf<String, Any>(
                    "userId" to uid,
                    "playbackSpeed" to localSpeed,
                    "autoPlayNext" to localAudioSettings.autoPlayNext,
                    "bassBoostStrength" to localAudioSettings.bassBoostStrength.coerceIn(0, 1000),
                    "equalizerPreset" to localPreset,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                batch.set(firestore.document(settingsPath), settingsMap, SetOptions.merge())
                pendingWrites += 1
            }

            if (pendingWrites > 0) {
                try {
                    batch.commit().await()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    handleFirestoreError(e, OperationType.WRITE, "users/$uid")
                }
            }

            Result.success(
                SyncSnapshot(
                    remoteLikedTracks = mergedLikedMap.values.toList(),
                    remotePlaylists = mergedPlaylistsMap.values.toList(),
                    remoteAudioSettings = if (settingsUnchanged || !remoteSettingsDoc.exists()) {
                        remoteSettingsDoc.toAudioSettings()
                    } else {
                        localAudioSettings
                    }
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun pullAudioSettings(): Result<AudioSettings?> {
        return try {
            val uid = requireUserId()
            val path = "users/$uid/settings/audio"
            val doc = firestore.document(path).get().await()
            Result.success(doc.toAudioSettings())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun DocumentSnapshot.toLikedTrack(): MusicTrack? {
        if (!exists()) return null
        val trackId = getString("trackId") ?: return null
        val title = getString("title") ?: return null
        val artist = getString("artist") ?: return null
        val sourceLabel = getString("sourceLabel") ?: "Deezer"
        return MusicTrack(
            id = trackId,
            title = title,
            artist = artist,
            album = getString("album").orEmpty(),
            artworkUrl = getString("artworkUrl").orEmpty(),
            previewUrl = getString("previewUrl"),
            durationMs = getLong("durationMs") ?: 0L,
            genre = getString("genre").orEmpty(),
            releaseDate = getString("releaseDate").orEmpty(),
            ytMusicSearchUrl = getString("ytMusicSearchUrl").orEmpty(),
            sourceLabel = sourceLabel,
            isFullTrack = getBoolean("isFullTrack") ?: (sourceLabel == "Audius")
        )
    }

    private fun DocumentSnapshot.toPlaylist(): MusicPlaylist? {
        if (!exists()) return null
        val name = getString("name") ?: return null
        val createdTs = getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        return MusicPlaylist(
            id = 0L,
            name = name,
            description = getString("description").orEmpty(),
            coverUrl = getString("coverUrl").orEmpty(),
            trackCount = (getLong("trackCount") ?: 0L).toInt(),
            createdAt = createdTs?.toDate()?.time ?: System.currentTimeMillis()
        )
    }

    private fun DocumentSnapshot.toAudioSettings(): AudioSettings? {
        if (!exists()) return null
        val speed = (getDouble("playbackSpeed") ?: 1.0).toFloat().coerceIn(0.75f, 1.5f)
        val autoNext = getBoolean("autoPlayNext") ?: true
        val bass = (getLong("bassBoostStrength") ?: 0L).toInt().coerceIn(0, 1000)
        val preset = getString("equalizerPreset") ?: "Flat"
        return AudioSettings(
            playbackSpeed = speed,
            autoPlayNext = autoNext,
            bassBoostStrength = bass,
            equalizerPreset = preset
        )
    }
}
