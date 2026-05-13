package com.example.redoswas.Activities

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.redoswas.R
import com.example.redoswas.Utils.DatabaseHelper
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class CalorieHistoryActivity : AppCompatActivity() {

    private var currentUserEmail: String? = null
    private var dbHelper: DatabaseHelper? = null

    private lateinit var calorieListView: ListView
    private lateinit var historyTitle: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setupScreen()
        initializeData()
        connectViews()
        displayTodayHistory()
    }

    private fun setupScreen() {
        setContentView(R.layout.activity_calorie_history)
    }

    private fun initializeData() {
        currentUserEmail = intent.getStringExtra("USER_EMAIL")
        dbHelper = DatabaseHelper(this)
    }

    private fun connectViews() {
        calorieListView = findViewById(R.id.lv_calorie_entries)
        historyTitle = findViewById(R.id.tv_history_date)
    }

    private fun displayTodayHistory() {

        val startTime = getStartOfToday()

        updateDateHeader()

        val calorieEntries =
            dbHelper!!.getTodayCalorieEntries(currentUserEmail, startTime)

        val formattedEntries = buildDisplayList(calorieEntries)

        val historyAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1,
            formattedEntries
        )

        calorieListView.adapter = historyAdapter
    }

    private fun getStartOfToday(): Long {

        val todayCalendar = Calendar.getInstance()

        todayCalendar.time = Date()

        todayCalendar.set(Calendar.HOUR_OF_DAY, 0)
        todayCalendar.set(Calendar.MINUTE, 0)
        todayCalendar.set(Calendar.SECOND, 0)
        todayCalendar.set(Calendar.MILLISECOND, 0)

        return todayCalendar.timeInMillis
    }

    private fun updateDateHeader() {

        val headerDateFormat =
            SimpleDateFormat("EEEE, MMM dd, yyyy", Locale.getDefault())

        historyTitle.text = String.format(
            "Entries for: %s",
            headerDateFormat.format(Date())
        )
    }

    private fun buildDisplayList(entries: List<com.example.redoswas.DataModels.CalorieEntry?>): MutableList<String> {

        val displayItems: MutableList<String> = ArrayList()

        val timeFormatter =
            SimpleDateFormat("hh:mm a", Locale.getDefault())

        for (item in entries) {

            val formattedTime =
                item?.let { timeFormatter.format(Date(it.timestamp)) }

            displayItems.add(
                String.format(
                    "%s • %s • %d kcal",
                    formattedTime,
                    item?.mealType,
                    item?.calories
                )
            )
        }

        return displayItems
    }
}