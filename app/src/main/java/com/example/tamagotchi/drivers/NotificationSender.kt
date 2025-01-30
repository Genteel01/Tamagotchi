package com.example.tamagotchi.drivers

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.example.tamagotchi.R
import com.example.tamagotchi.presentation.MainActivity

class NotificationSender(appContext: Context, workerParams: WorkerParameters):
    Worker(appContext, workerParams) {
        private val context = appContext
    @SuppressLint("MissingPermission") //Handling this in the calling function, not here
    override fun doWork(): Result {

        val notificationId = inputData.getInt(NOTIFICATION_ID_KEY, 0)
        val notificationTitle = inputData.getString(NOTIFICATION_TITLE_KEY)
        val notificationText = inputData.getString(NOTIFICATION_TEXT_KEY)
        val notificationIcon = inputData.getInt(NOTIFICATION_ICON_KEY, R.drawable.fox)
        val notificationPriority = inputData.getInt(NOTIFICATION_PRIORITY_KEY, NotificationCompat.PRIORITY_DEFAULT)
        //TODO notification intent isn't working
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent: PendingIntent = PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_IMMUTABLE)
        val notification = NotificationCompat.Builder(context, NOTIFICATION_CHANNEL_ID)
            .setSmallIcon(notificationIcon)
            .setContentTitle(notificationTitle)
            .setContentText(notificationText)
            .setPriority(notificationPriority)
            .setContentIntent(pendingIntent)
        NotificationManagerCompat.from(context).notify(notificationId, notification.build())


        // Indicate whether the work finished successfully with the Result
        return Result.success()
    }

    companion object {
        const val NOTIFICATION_CHANNEL_ID = "PET_NOTIFICATION_CHANNEL"
        const val NOTIFICATION_ID_KEY = "NOTIFICATION_ID"
        const val NOTIFICATION_TITLE_KEY = "NOTIFICATION_TITLE"
        const val NOTIFICATION_TEXT_KEY = "NOTIFICATION_TEXT"
        const val NOTIFICATION_ICON_KEY = "NOTIFICATION_ICON"
        const val NOTIFICATION_PRIORITY_KEY = "NOTIFICATION_PRIORITY"
    }
}