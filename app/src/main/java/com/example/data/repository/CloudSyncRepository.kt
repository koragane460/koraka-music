package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.local.AudioSettings
import com.example.data.model.MusicPlaylist
import com.example.data.model.MusicTrack
import com.example.data.remote.OperationType
import com.example.data.remote.handleFirestoreError
import com.google.firebase.Firebase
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
    private val databaseId = appContext.getString(R.string.firestore_database_id)

    private val firestore: FirebaseFirestore
        get() {
            check(com.google.firebase.FirebaseApp.getApps(appContext).isNotEmpty()) {
                "Firebase is not configured in this build."
            }
            return FirebaseFirestore.getInstance(databaseId)
        }

    private fun requireUserId(): String {
        val uid = if (com.google.firebase.FirebaseApp.getApps(appContext).isNotEmpty()) {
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

    suspend fun syncAll(
        localLikedTracks: List<MusicTrack>,
        localPlaylists: List<MusicPlaylist>,
        localAudioSettings: AudioSettings
    ): Result<SyncSnapshot> {
        return try {
            val uid = requireUserId()

            // 1. Push local liked tracks (skip local device URIs that won't resolve on another device)
            val likedPath = "users/$uid/likedTracks"
            localLikedTracks
                .filterNot { it.sourceLabel == "File HP" }
                .take(100)
                .forEach { track ->
                    val docId = sanitizeDocId(track.id)
                    val docRef = firestore.collection(likedPath).document(docId)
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
                        "updatedAt" to FieldValue.serverTimestamp()
                    ).filterValues { it != null }

                    val existing = try {
                        docRef.get().await()
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        handleFirestoreError(e, OperationType.GET, "$likedPath/$docId")
                    }

                    val writeMap = if (!existing.exists()) {
                        payload + ("createdAt" to FieldValue.serverTimestamp())
                    } else {
                        val existingCreated = existing.getTimestamp("createdAt")
                        if (existingCreated != null) payload + ("createdAt" to existingCreated)
                        else payload + ("createdAt" to FieldValue.serverTimestamp())
                    }

                    try {
                        docRef.set(writeMap, SetOptions.merge()).await()
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        handleFirestoreError(e, OperationType.WRITE, "$likedPath/$docId")
                    }
                }

            // 2. Push local playlists
            val playlistPath = "users/$uid/playlists"
            localPlaylists.take(50).forEach { playlist ->
                val plKey = sanitizeDocId("pl_${playlist.name.lowercase().trim()}_${playlist.id}")
                val docRef = firestore.collection(playlistPath).document(plKey)
                val payload = linkedMapOf<String, Any?>(
                    "userId" to uid,
                    "playlistKey" to plKey,
                    "name" to playlist.name.take(120),
                    "description" to playlist.description.take(300).ifBlank { null },
                    "coverUrl" to playlist.coverUrl.take(1000).ifBlank { null },
                    "trackCount" to playlist.trackCount.coerceIn(0, 5000),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }

                val existing = try {
                    docRef.get().await()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    handleFirestoreError(e, OperationType.GET, "$playlistPath/$plKey")
                }

                val writeMap = if (!existing.exists()) {
                    payload + ("createdAt" to FieldValue.serverTimestamp())
                } else {
                    val existingCreated = existing.getTimestamp("createdAt")
                    if (existingCreated != null) payload + ("createdAt" to existingCreated)
                    else payload + ("createdAt" to FieldValue.serverTimestamp())
                }

                try {
                    docRef.set(writeMap, SetOptions.merge()).await()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    handleFirestoreError(e, OperationType.WRITE, "$playlistPath/$plKey")
                }
            }

            // 3. Push audio settings
            val settingsPath = "users/$uid/settings/audio"
            val settingsMap = linkedMapOf<String, Any>(
                "userId" to uid,
                "playbackSpeed" to localAudioSettings.playbackSpeed.toDouble().coerceIn(0.5, 2.0),
                "autoPlayNext" to localAudioSettings.autoPlayNext,
                "bassBoostStrength" to localAudioSettings.bassBoostStrength.coerceIn(0, 1000),
                "equalizerPreset" to localAudioSettings.equalizerPreset.take(30).ifBlank { "Flat" },
                "updatedAt" to FieldValue.serverTimestamp()
            )
            try {
                firestore.document(settingsPath).set(settingsMap, SetOptions.merge()).await()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.WRITE, settingsPath)
            }

            // 4. Pull merged remote state back
            val remoteLiked = try {
                firestore.collection(likedPath).get().await().documents.mapNotNull { it.toLikedTrack() }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.LIST, likedPath)
            }

            val remotePlaylists = try {
                firestore.collection(playlistPath).get().await().documents.mapNotNull { it.toPlaylist() }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.LIST, playlistPath)
            }

            val remoteSettingsDoc = try {
                firestore.document(settingsPath).get().await()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.GET, settingsPath)
            }

            Result.success(
                SyncSnapshot(
                    remoteLikedTracks = remoteLiked,
                    remotePlaylists = remotePlaylists,
                    remoteAudioSettings = remoteSettingsDoc.toAudioSettings()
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
