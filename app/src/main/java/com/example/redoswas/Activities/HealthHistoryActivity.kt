package com.example.redoswas.Activities

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.redoswas.R
import com.example.redoswas.Utils.DatabaseHelper

class HealthHistoryActivity : AppCompatActivity() {

    private var activeUserEmail: String? = null
    private var dbHelper: DatabaseHelper? = null

    private var historyHeader: TextView? = null
    private var historyListView: ListView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setupScreen()
        initializeData()
        bindViews()
        updateHeader()
        displayHealthHistory()
    }

    private fun setupScreen() {
        setContentView(R.layout.activity_health_history)
    }

    private fun initializeData() {
        activeUserEmail = intent.getStringExtra("USER_EMAIL")
        dbHelper = DatabaseHelper(this)
    }

    private fun bindViews() {
        historyHeader = findViewById(R.id.tv_health_history_title)
        historyListView = findViewById(R.id.lv_health_entries)
    }

    private fun updateHeader() {

        historyHeader!!.text = String.format(
            "Health Log for: %s",
            activeUserEmail
        )
    }

    private fun displayHealthHistory() {

        val healthRecords =
            dbHelper!!.getHealthEntries(activeUserEmail)

        val formattedRecords: MutableList<String> = ArrayList()

        if (healthRecords.isEmpty()) {

            formattedRecords.add(
                "No health entries recorded yet."
            )

        } else {

            for (record in healthRecords) {

                val summary = String.format(
                    "Date: %s\nBP: %d/%d mmHg | Sugar: %.1f mg/dL\nActivity: %d min | Calories Burned: %d kcal",
                    record?.date,
                    record?.systolicBP,
                    record?.diastolicBP,
                    record?.bloodSugar,
                    record?.activityDurationMinutes,
                    record?.caloriesBurned
                )

                formattedRecords.add(summary)
            }
        }

        val recordsAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_2,
            android.R.id.text1,
            formattedRecords
        )

        historyListView!!.adapter = recordsAdapter
    }
}