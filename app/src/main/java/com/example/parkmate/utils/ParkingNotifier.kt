package com.example.parkmate.utils

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import java.util.concurrent.TimeUnit

class ParkingWorker(
    private val context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val title = inputData.getString(KEY_TITLE) ?: "ParkMate"
        val message = inputData.getString(KEY_MESSAGE) ?: "Il parcheggio sta per scadere."
        val notificationId = inputData.getInt(KEY_NOTIFICATION_ID, 1)

        ParkingNotifier.showNotification(context, title, message, notificationId)
        return Result.success()
    }

    companion object {
        const val KEY_TITLE = "title"
        const val KEY_MESSAGE = "message"
        const val KEY_NOTIFICATION_ID = "notification_id"
    }
}

object ParkingNotifier {
    private const val CHANNEL_ID = "parking_channel"
    private const val CHANNEL_NAME = "Notifiche Parcheggio"

    fun scheduleParkingNotifications(
        context: Context,
        parkingId: String,
        startTimestamp: Long,
        endTimestamp: Long?
    ) {
        if (endTimestamp != null) {
            val timeUntilEnd = endTimestamp - System.currentTimeMillis()
            if (timeUntilEnd <= 0) return

            scheduleWarningNotification(context, parkingId, startTimestamp, endTimestamp, timeUntilEnd)
            scheduleExpiredParkingNotification(context, parkingId, timeUntilEnd)
        } else {
            scheduleOngoingReminder(context, parkingId, startTimestamp)
        }
    }

    fun scheduleExpiredParkingNotification(context: Context, parkingId: String, timeUntilEnd: Long) {
        if (timeUntilEnd <= 0) return
        
        enqueueNotificationWork(
            context = context,
            delayMillis = timeUntilEnd,
            title = "Parcheggio scaduto!",
            message = "Il tempo per il tuo parcheggio è terminato.",
            notificationId = parkingId.hashCode() + 1,
            tag = "expired_$parkingId"
        )
    }

    private fun scheduleWarningNotification(
        context: Context,
        parkingId: String,
        startTimestamp: Long,
        endTimestamp: Long,
        timeUntilEnd: Long
    ) {
        val durationMinutes = TimeUnit.MILLISECONDS.toMinutes(endTimestamp - startTimestamp)
        val warningMinutes = getWarningMinutes(durationMinutes)
        
        val warningTimeMillis = TimeUnit.MINUTES.toMillis(warningMinutes.toLong())
        val timeUntilWarning = timeUntilEnd - warningTimeMillis

        if (warningMinutes > 0 && timeUntilWarning > 0) {
            enqueueNotificationWork(
                context = context,
                delayMillis = timeUntilWarning,
                title = "Attenzione: Parcheggio in scadenza",
                message = "Il tuo parcheggio scadrà tra $warningMinutes minuti",
                notificationId = parkingId.hashCode(),
                tag = "warning_$parkingId"
            )
        }
    }

    private fun getWarningMinutes(durationMinutes: Long): Int = when {
        durationMinutes <= 2 -> 1 // PER TESTING
        durationMinutes <= 15 -> 0
        durationMinutes <= 30 -> 5
        durationMinutes <= 120 -> 10
        else -> 20
    }
    
    private fun scheduleOngoingReminder(
        context: Context,
        parkingId: String,
        startTimestamp: Long
    ) {
        val now = System.currentTimeMillis()
        val oneHourMillis = TimeUnit.HOURS.toMillis(1)
        val elapsed = now - startTimestamp
        
        val initialDelay = if (elapsed < 0) {
            oneHourMillis - (Math.abs(elapsed) % oneHourMillis)
        } else {
            oneHourMillis - (elapsed % oneHourMillis)
        }

        val request = PeriodicWorkRequestBuilder<ParkingWorker>(1, TimeUnit.HOURS)
            .setInitialDelay(initialDelay, TimeUnit.MILLISECONDS)
            .setInputData(
                workDataOf(
                    ParkingWorker.KEY_TITLE to "Parcheggio in corso",
                    ParkingWorker.KEY_MESSAGE to "Il tuo veicolo è parcheggiato da un po'.",
                    ParkingWorker.KEY_NOTIFICATION_ID to parkingId.hashCode() + 2
                )
            )
            .addTag("ongoing_$parkingId")
            .build()

        WorkManager.getInstance(context).enqueue(request)
    }

    private fun enqueueNotificationWork(
        context: Context,
        delayMillis: Long,
        title: String,
        message: String,
        notificationId: Int,
        tag: String
    ) {
        val request = OneTimeWorkRequestBuilder<ParkingWorker>()
            .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
            .setInputData(
                workDataOf(
                    ParkingWorker.KEY_TITLE to title,
                    ParkingWorker.KEY_MESSAGE to message,
                    ParkingWorker.KEY_NOTIFICATION_ID to notificationId
                )
            )
            .addTag(tag)
            .build()

        WorkManager.getInstance(context).enqueue(request)
    }

    fun cancelParkingNotifications(context: Context, parkingId: String) {
        val workManager = WorkManager.getInstance(context)
        workManager.cancelAllWorkByTag("warning_$parkingId")
        workManager.cancelAllWorkByTag("expired_$parkingId")
        workManager.cancelAllWorkByTag("ongoing_$parkingId")
    }

    fun showNotification(context: Context, title: String, message: String, notificationId: Int) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            )
            notificationManager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(notificationId, notification)
    }

    fun startParkingNotification(context: Context, locationName: String, locationId: Int) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        createChannelIfNeeded(notificationManager)

        val intent = android.content.Intent(context, com.example.parkmate.MainActivity::class.java).apply {
            flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK or android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("START_PARKING_WITH_ID", locationId)
        }
        
        val pendingIntent = android.app.PendingIntent.getActivity(
            context,
            locationId,
            intent,
            android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Parcheggia a $locationName")
            .setContentText("Vuoi iniziare un nuovo parcheggio in questa posizione?")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .addAction(android.R.drawable.ic_menu_add, "Parcheggia", pendingIntent)
            .build()

        notificationManager.notify(locationId, notification)
    }

    fun stopParkingNotification(context: Context, parkingId: Int) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        createChannelIfNeeded(notificationManager)

        val intent = android.content.Intent(context, com.example.parkmate.MainActivity::class.java).apply {
            flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK or android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("END_PARKING_WITH_ID", parkingId)
        }

        val pendingIntent = android.app.PendingIntent.getActivity(
            context,
            parkingId,
            intent,
            android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Termina Parcheggio")
            .setContentText("Sei tornato al veicolo. Vuoi terminare il parcheggio?")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Termina", pendingIntent)
            .build()

        notificationManager.notify(parkingId, notification)
    }

    private fun createChannelIfNeeded(notificationManager: NotificationManager) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if (notificationManager.getNotificationChannel(CHANNEL_ID) == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_HIGH
                )
                notificationManager.createNotificationChannel(channel)
            }
        }
    }
}