package com.example.redoswas.Utils

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import android.widget.Toast
import com.example.redoswas.DataModels.MedicationReminder
import com.example.redoswas.Services.NotificationReceiver
import java.util.Calendar
import java.util.Date

object AlarmScheduler {

    private const val LOG_TAG = "AlarmScheduler"

    const val ACTION_MEDICATION_REMINDER =
        "com.example.redoswas.MEDICATION_REMINDER"

    fun calculateNextTriggerTime(
        timeHHmm: String,
        includeNextDayIfPast: Boolean
    ): Long {

        val reminderCalendar = Calendar.getInstance()

        try {

            val splitTime =
                timeHHmm.split(":").toTypedArray()

            val selectedHour =
                splitTime[0].toInt()

            val selectedMinute =
                splitTime[1].toInt()

            reminderCalendar.timeInMillis =
                System.currentTimeMillis()

            reminderCalendar.set(
                Calendar.HOUR_OF_DAY,
                selectedHour
            )

            reminderCalendar.set(
                Calendar.MINUTE,
                selectedMinute
            )

            reminderCalendar.set(Calendar.SECOND, 0)

            reminderCalendar.set(Calendar.MILLISECOND, 0)

            if (
                includeNextDayIfPast &&
                reminderCalendar.timeInMillis <= System.currentTimeMillis()
            ) {

                reminderCalendar.add(
                    Calendar.DAY_OF_YEAR,
                    1
                )
            }

        } catch (exception: Exception) {

            Log.e(
                LOG_TAG,
                "Trigger calculation failed: ${exception.message}"
            )

            reminderCalendar.add(Calendar.MINUTE, 1)
        }

        return reminderCalendar.timeInMillis
    }

    fun scheduleAlarm(
        context: Context,
        reminder: MedicationReminder
    ) {

        try {

            val systemAlarmManager =
                context.getSystemService(
                    Context.ALARM_SERVICE
                ) as AlarmManager?

            if (systemAlarmManager == null) {

                Toast.makeText(
                    context,
                    "Alarm service unavailable.",
                    Toast.LENGTH_SHORT
                ).show()

                return
            }

            val nextTriggerTime =
                calculateNextTriggerTime(
                    reminder.time!!,
                    true
                )

            val reminderIntent =
                Intent(
                    context,
                    NotificationReceiver::class.java
                )

            reminderIntent.action =
                ACTION_MEDICATION_REMINDER

            reminderIntent.putExtra(
                "NOTIFICATION_TITLE",
                "Medication Time!"
            )

            reminderIntent.putExtra(
                "NOTIFICATION_MESSAGE",
                "It's time to take your ${reminder.medicationName}."
            )

            reminderIntent.putExtra(
                "REMINDER_ID",
                reminder.id
            )

            val reminderPendingIntent =
                PendingIntent.getBroadcast(
                    context,
                    reminder.requestCode,
                    reminderIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or
                            PendingIntent.FLAG_IMMUTABLE
                )

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {

                systemAlarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    nextTriggerTime,
                    reminderPendingIntent
                )

            } else {

                systemAlarmManager.setExact(
                    AlarmManager.RTC_WAKEUP,
                    nextTriggerTime,
                    reminderPendingIntent
                )
            }

            Log.d(
                LOG_TAG,
                "Scheduled ${reminder.medicationName} at ${reminder.time} | Trigger: ${
                    Date(
                        nextTriggerTime
                    )
                }"
            )

            Toast.makeText(
                context,
                "Reminder set for ${reminder.time}",
                Toast.LENGTH_LONG
            ).show()

        } catch (exception: Exception) {

            Log.e(
                LOG_TAG,
                "Alarm scheduling failed: ${exception.message}"
            )

            Toast.makeText(
                context,
                "Failed to schedule reminder.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    fun cancelAlarm(
        context: Context,
        requestCode: Int
    ) {

        val systemAlarmManager =
            context.getSystemService(
                Context.ALARM_SERVICE
            ) as AlarmManager?

        val cancelIntent =
            Intent(
                context,
                NotificationReceiver::class.java
            )

        cancelIntent.action =
            ACTION_MEDICATION_REMINDER

        val cancelPendingIntent =
            PendingIntent.getBroadcast(
                context,
                requestCode,
                cancelIntent,
                PendingIntent.FLAG_NO_CREATE or
                        PendingIntent.FLAG_IMMUTABLE
            )

        if (
            systemAlarmManager != null &&
            cancelPendingIntent != null
        ) {

            systemAlarmManager.cancel(
                cancelPendingIntent
            )

            Log.d(
                LOG_TAG,
                "Cancelled reminder with code: $requestCode"
            )

            Toast.makeText(
                context,
                "Reminder cancelled.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}