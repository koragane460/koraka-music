package com.example.ui.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

object KorakaNotificationHelper {
    private const val CHANNEL_FRIENDS = "koraka_friends_chat"
    private const val CHANNEL_UPDATES = "koraka_updates"

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = context.getSystemService(NotificationManager::class.java) ?: return

        val friendsChannel = NotificationChannel(
            CHANNEL_FRIENDS,
            "Friends & Messages",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Incoming friend chat messages, shared songs, and friend alerts"
        }
        val updatesChannel = NotificationChannel(
            CHANNEL_UPDATES,
            "Koraka Updates",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "New Koraka releases and account alerts"
        }
        nm.createNotificationChannel(friendsChannel)
        nm.createNotificationChannel(updatesChannel)
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        }
    }

    private fun launchAppPendingIntent(context: Context, requestCode: Int): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun notifyFriendMessage(
        context: Context,
        friendUid: String,
        friendName: String,
        korakaId: String,
        messageText: String,
        fallbackText: String = "Sent you a new message"
    ) {
        if (!hasNotificationPermission(context)) return
        ensureChannels(context)
        val title = if (korakaId.isNotBlank()) "$friendName ($korakaId)" else friendName
        val notificationId = 2000 + (friendUid.hashCode() and 0x0FFF)
        val notification = NotificationCompat.Builder(context, CHANNEL_FRIENDS)
            .setSmallIcon(R.drawable.ic_koraka_notif)
            .setContentTitle(title.ifBlank { "Koraka" })
            .setContentText(messageText.ifBlank { fallbackText })
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(launchAppPendingIntent(context, notificationId))
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
        }
    }

    fun notifyFriendAdded(
        context: Context,
        friendName: String,
        korakaId: String,
        addedSuffix: String = "added to your Friends list"
    ) {
        if (!hasNotificationPermission(context)) return
        ensureChannels(context)
        val label = if (korakaId.isNotBlank()) "$friendName ($korakaId)" else friendName
        val notificationId = 3100 + (korakaId.hashCode() and 0x0FFF)
        val notification = NotificationCompat.Builder(context, CHANNEL_FRIENDS)
            .setSmallIcon(R.drawable.ic_koraka_notif)
            .setContentTitle("Koraka")
            .setContentText("$label $addedSuffix")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(launchAppPendingIntent(context, notificationId))
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
        }
    }

    fun notifyAppUpdate(
        context: Context,
        versionName: String,
        updateBody: String = "New Koraka release is ready to download"
    ) {
        if (!hasNotificationPermission(context)) return
        ensureChannels(context)
        val notification = NotificationCompat.Builder(context, CHANNEL_UPDATES)
            .setSmallIcon(R.drawable.ic_koraka_notif)
            .setContentTitle("Koraka $versionName")
            .setContentText(updateBody)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(launchAppPendingIntent(context, 4001))
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(4001, notification)
        }
    }
}
