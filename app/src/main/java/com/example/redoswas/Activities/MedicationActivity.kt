package com.example.redoswas.Activities

import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.TimePicker
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.redoswas.DataModels.MedicationReminder
import com.example.redoswas.R
import com.example.redoswas.Utils.AlarmScheduler
import com.example.redoswas.Utils.DatabaseHelper
import java.util.Locale

class MedicationActivity : AppCompatActivity() {

    private var activeUserEmail: String? = null

    private var dbHelper: DatabaseHelper? = null

    private var medicationInput: EditText? = null
    private var reminderTimePicker: TimePicker? = null
    private var remindersListView: ListView? = null

    private var reminderItems: MutableList<MedicationReminder>? = null
    private var remindersAdapter: ArrayAdapter<String?>? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setupScreen()
        initializeData()
        bindViews()
        configureTimePicker()
        initializeReminderList()
        setupListeners()
        refreshReminderList()
    }

    private fun setupScreen() {
        setContentView(R.layout.activity_medication)
    }

    private fun initializeData() {
        activeUserEmail = intent.getStringExtra("USER_EMAIL")
        dbHelper = DatabaseHelper(this)
    }

    private fun bindViews() {

        medicationInput =
            findViewById(R.id.et_medication_name)

        reminderTimePicker =
            findViewById(R.id.time_picker)

        remindersListView =
            findViewById(R.id.lv_reminders)
    }

    private fun configureTimePicker() {
        reminderTimePicker!!.setIs24HourView(true)
    }

    private fun initializeReminderList() {

        reminderItems = ArrayList()

        remindersAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1,
            ArrayList()
        )

        remindersListView!!.adapter = remindersAdapter
    }

    private fun setupListeners() {

        findViewById<Button>(R.id.btn_save_reminder)
            .setOnClickListener(View.OnClickListener {
                createReminder()
            })

        remindersListView!!.onItemClickListener =
            AdapterView.OnItemClickListener { _, _, position, _ ->

                showDeleteDialog(
                    reminderItems!![position]
                )
            }
    }

    private fun refreshReminderList() {

        reminderItems!!.clear()
        remindersAdapter!!.clear()

        val storedReminders =
            dbHelper!!.getMedicationReminders(activeUserEmail)

        if (storedReminders != null) {

            reminderItems!!.addAll(
                storedReminders as Collection<MedicationReminder>
            )

            for (item in reminderItems!!) {

                remindersAdapter!!.add(
                    String.format(
                        "%s • %s • ID %d",
                        item.medicationName,
                        item.time,
                        item.requestCode
                    )
                )
            }
        }

        remindersAdapter!!.notifyDataSetChanged()
    }

    private fun showDeleteDialog(reminder: MedicationReminder) {

        AlertDialog.Builder(this)
            .setTitle("Delete Reminder")
            .setMessage(
                "Remove reminder for " +
                        reminder.medicationName +
                        " at " +
                        reminder.time +
                        "?"
            )
            .setPositiveButton("Remove") { _, _ ->
                removeReminder(reminder)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun removeReminder(reminder: MedicationReminder) {

        AlarmScheduler.cancelAlarm(
            this,
            reminder.requestCode
        )

        if (dbHelper!!.deleteMedicationReminder(reminder.id)) {

            Toast.makeText(
                this,
                reminder.medicationName + " removed.",
                Toast.LENGTH_SHORT
            ).show()

            refreshReminderList()

        } else {

            Toast.makeText(
                this,
                "Failed to remove reminder.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun createReminder() {

        val medicineName =
            medicationInput!!.text.toString().trim()

        if (medicineName.isEmpty()) {

            Toast.makeText(
                this,
                "Please enter medication name.",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        val selectedHour: Int
        val selectedMinute: Int

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {

            selectedHour = reminderTimePicker!!.hour
            selectedMinute = reminderTimePicker!!.minute

        } else {

            selectedHour = reminderTimePicker!!.currentHour
            selectedMinute = reminderTimePicker!!.currentMinute
        }

        val formattedTime = String.format(
            Locale.getDefault(),
            "%02d:%02d",
            selectedHour,
            selectedMinute
        )

        val reminderRequestCode =
            dbHelper!!.nextReminderId

        val reminder = MedicationReminder(
            activeUserEmail,
            medicineName,
            formattedTime,
            reminderRequestCode
        )

        if (dbHelper!!.addMedicationReminder(reminder)) {

            AlarmScheduler.scheduleAlarm(
                this,
                reminder
            )

            Toast.makeText(
                this,
                "Reminder saved for $formattedTime",
                Toast.LENGTH_SHORT
            ).show()

            medicationInput!!.setText("")

            refreshReminderList()

        } else {

            Toast.makeText(
                this,
                "Failed to save reminder to database.",
                Toast.LENGTH_LONG
            ).show()
        }
    }
}