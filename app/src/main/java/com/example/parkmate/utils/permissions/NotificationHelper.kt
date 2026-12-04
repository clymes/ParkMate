package com.example.parkmate.utils.permissions

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.parkmate.R

object NotificationHelper {
    private const val CHANNEL_ID = "parkmate_notifications"
    private const val CHANNEL_NAME = "ParkMate Alerts"
    private const val KEY_NOTIFICATION_REQUESTED = "notification_requested"

    fun initChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT
            )
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        }
        return true
    }

    fun isNotificationPermanentlyDenied(context: Context, shouldShowRationale: Boolean): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return false
        val isDenied = !hasNotificationPermission(context)
        val hasBeenRequested = PermissionHelper.hasPermissionBeenRequested(context, KEY_NOTIFICATION_REQUESTED)
        return isDenied && hasBeenRequested && !shouldShowRationale
    }

    fun markNotificationRequested(context: Context) {
        PermissionHelper.setPermissionRequested(context, KEY_NOTIFICATION_REQUESTED)
    }

    fun sendNotification(context: Context, title: String, message: String, notificationId: Int = 1) {
        if (!hasNotificationPermission(context)) {
            return
        }

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)

        with(NotificationManagerCompat.from(context)) {
            try {
                notify(notificationId, builder.build())
            } catch (e: SecurityException) {
                e.printStackTrace()
            }
        }
    }
}
