package com.example.redoswas.Services

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.redoswas.R
import com.example.redoswas.Utils.AlarmScheduler
import com.example.redoswas.Utils.DatabaseHelper

class NotificationReceiver : BroadcastReceiver() {

    override fun onReceive(
        context: Context,
        intent: Intent
    ) {

        if (intent.action != AlarmScheduler.ACTION_MEDICATION_REMINDER) {

            Log.d(
                LOG_TAG,
                "Ignored broadcast: ${intent.action}"
            )

            return
        }

        val notificationTitle =
            intent.getStringExtra("NOTIFICATION_TITLE")

        val notificationMessage =
            intent.getStringExtra("NOTIFICATION_MESSAGE")

        val reminderId =
            intent.getIntExtra("REMINDER_ID", -1)

        val reminderRequestCode =
            intent.getIntExtra("REQUEST_CODE", -1)

        val notificationManager =
            context.getSystemService(
                Context.NOTIFICATION_SERVICE
            ) as NotificationManager

        setupNotificationChannel(notificationManager)

        val reminderNotification =
            NotificationCompat.Builder(
                context,
                CHANNEL_ID
            )
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(notificationTitle)
                .setContentText(notificationMessage)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)

        val generatedNotificationId =
            if (reminderRequestCode != -1) {
                reminderRequestCode
            } else {
                notificationCounter++
            }

        notificationManager.notify(
            generatedNotificationId,
            reminderNotification.build()
        )

        Log.d(
            LOG_TAG,
            "Displayed notification ID: $generatedNotificationId"
        )

        rescheduleReminderIfNeeded(
            context,
            reminderId
        )
    }

    private fun rescheduleReminderIfNeeded(
        context: Context,
        reminderId: Int
    ) {

        if (reminderId == -1) {
            return
        }

        val dbHelper = DatabaseHelper(context)

        val storedReminder =
            dbHelper.getReminderById(reminderId)

        if (storedReminder != null) {

            AlarmScheduler.scheduleAlarm(
                context,
                storedReminder
            )

            Log.d(
                LOG_TAG,
                "Reminder rescheduled for ID: $reminderId"
            )

        } else {

            Log.e(
                LOG_TAG,
                "Reminder not found for ID: $reminderId"
            )
        }
    }

    private fun setupNotificationChannel(
        notificationManager: NotificationManager
    ) {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val reminderChannel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            )

            reminderChannel.description =
                "Channel for daily medication reminders."

            notificationManager.createNotificationChannel(
                reminderChannel
            )
        }
    }

    companion object {

        private const val CHANNEL_ID =
            "MEDICATION_REMINDER_CHANNEL"

        private const val CHANNEL_NAME =
            "Medication Reminders"

        private var notificationCounter = 1000

        private const val LOG_TAG =
            "NotificationReceiver"
    }
}