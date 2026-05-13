package com.example.redoswas.Activities

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import com.example.redoswas.DataModels.CalorieEntry
import com.example.redoswas.DataModels.HealthEntry
import com.example.redoswas.R
import com.example.redoswas.Utils.DatabaseHelper
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class DashboardActivity : AppCompatActivity() {

    private var activeUserEmail: String? = null
    private var dbHelper: DatabaseHelper? = null

    private var caloriesDisplay: TextView? = null
    private var calorieInputField: EditText? = null

    private var caloriesBurnedField: EditText? = null
    private var activityMinutesField: EditText? = null
    private var systolicField: EditText? = null
    private var diastolicField: EditText? = null
    private var sugarField: EditText? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setupScreen()
        initializeData()
        bindViews()
        setupClickListeners()
        observeLifecycleChanges()
        checkNotificationPermission()
    }

    private fun setupScreen() {
        setContentView(R.layout.activity_dashboard)
    }

    private fun initializeData() {
        activeUserEmail = intent.getStringExtra("USER_EMAIL")
        dbHelper = DatabaseHelper(this)
    }

    private fun bindViews() {

        caloriesDisplay = findViewById(R.id.tv_total_calories)
        calorieInputField = findViewById(R.id.et_calorie_input)

        caloriesBurnedField = findViewById(R.id.et_cal_burned)
        activityMinutesField = findViewById(R.id.et_activity_min)
        systolicField = findViewById(R.id.et_bp_systolic)
        diastolicField = findViewById(R.id.et_bp_diastolic)
        sugarField = findViewById(R.id.et_sugar)
    }

    private fun setupClickListeners() {

        findViewById<Button>(R.id.btn_add_calories)
            .setOnClickListener(View.OnClickListener {
                recordCalories()
            })

        findViewById<Button>(R.id.btn_save_health)
            .setOnClickListener(View.OnClickListener {
                storeHealthMetrics()
            })

        findViewById<Button>(R.id.btn_see_all_calories)
            .setOnClickListener(View.OnClickListener {
                openCalorieHistory()
            })

        findViewById<Button>(R.id.btn_see_all_health)
            .setOnClickListener(View.OnClickListener {
                openHealthHistory()
            })

        findViewById<Button>(R.id.btn_go_profile)
            .setOnClickListener(View.OnClickListener {
                openProfileSection()
            })

        findViewById<Button>(R.id.btn_go_articles)
            .setOnClickListener(View.OnClickListener {
                startActivity(Intent(this, ArticlesActivity::class.java))
            })

        findViewById<Button>(R.id.btn_go_medication)
            .setOnClickListener(View.OnClickListener {
                openMedicationSection()
            })
    }

    private fun observeLifecycleChanges() {

        lifecycle.addObserver(
            object : LifecycleEventObserver {

                override fun onStateChanged(
                    source: LifecycleOwner,
                    event: Lifecycle.Event
                ) {

                    if (event == Lifecycle.Event.ON_RESUME) {
                        refreshCaloriesDisplay()
                    }
                }
            }
        )
    }

    private fun openCalorieHistory() {

        val historyIntent =
            Intent(this, CalorieHistoryActivity::class.java)

        historyIntent.putExtra("USER_EMAIL", activeUserEmail)

        startActivity(historyIntent)
    }

    private fun openHealthHistory() {

        val historyIntent =
            Intent(this, HealthHistoryActivity::class.java)

        historyIntent.putExtra("USER_EMAIL", activeUserEmail)

        startActivity(historyIntent)
    }

    private fun openProfileSection() {

        val profileIntent =
            Intent(this, ProfileActivity::class.java)

        profileIntent.putExtra("USER_EMAIL", activeUserEmail)

        startActivity(profileIntent)
    }

    private fun openMedicationSection() {

        if (checkNotificationPermission()) {

            val medicationIntent =
                Intent(this, MedicationActivity::class.java)

            medicationIntent.putExtra("USER_EMAIL", activeUserEmail)

            startActivity(medicationIntent)

        } else {

            requestNotificationPermission()
        }
    }

    private fun refreshCaloriesDisplay() {

        val totalCalories =
            dbHelper!!.getTodayTotalCalories(
                activeUserEmail,
                getTodayStartTimestamp()
            )

        caloriesDisplay!!.text =
            String.format(Locale.getDefault(), "%d kcal", totalCalories)
    }

    private fun recordCalories() {

        val calorieValue =
            calorieInputField!!.text.toString()

        if (calorieValue.isEmpty()) {

            Toast.makeText(
                this,
                "Enter a calorie amount.",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        try {

            val calories = calorieValue.toInt()

            val calorieEntry = CalorieEntry(
                activeUserEmail,
                calories,
                System.currentTimeMillis(),
                "Manual Entry"
            )

            if (dbHelper!!.addCalorieEntry(calorieEntry)) {

                Toast.makeText(
                    this,
                    "$calories kcal recorded!",
                    Toast.LENGTH_SHORT
                ).show()

                calorieInputField!!.setText("")
                refreshCaloriesDisplay()

            } else {

                Toast.makeText(
                    this,
                    "Failed to record calories.",
                    Toast.LENGTH_SHORT
                ).show()
            }

        } catch (e: NumberFormatException) {

            Toast.makeText(
                this,
                "Invalid number.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun storeHealthMetrics() {

        try {

            val burnedText =
                caloriesBurnedField!!.text.toString()

            val activityText =
                activityMinutesField!!.text.toString()

            val systolicText =
                systolicField!!.text.toString()

            val diastolicText =
                diastolicField!!.text.toString()

            val sugarText =
                sugarField!!.text.toString()

            if (
                burnedText.isEmpty() ||
                activityText.isEmpty() ||
                systolicText.isEmpty() ||
                diastolicText.isEmpty() ||
                sugarText.isEmpty()
            ) {

                Toast.makeText(
                    this,
                    "All health tracking fields must be filled.",
                    Toast.LENGTH_LONG
                ).show()

                return
            }

            val healthEntry = HealthEntry(
                activeUserEmail,
                SimpleDateFormat(
                    "yyyy-MM-dd",
                    Locale.getDefault()
                ).format(Date()),
                0,
                burnedText.toInt(),
                activityText.toInt(),
                systolicText.toInt(),
                diastolicText.toInt(),
                sugarText.toDouble()
            )

            if (dbHelper!!.addHealthEntry(healthEntry)) {

                Toast.makeText(
                    this,
                    "Health data saved successfully!",
                    Toast.LENGTH_SHORT
                ).show()

                clearHealthInputs()

            } else {

                Toast.makeText(
                    this,
                    "Failed to save data.",
                    Toast.LENGTH_SHORT
                ).show()
            }

        } catch (e: NumberFormatException) {

            Toast.makeText(
                this,
                "Please enter valid numbers.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun clearHealthInputs() {

        caloriesBurnedField!!.setText("")
        activityMinutesField!!.setText("")
        systolicField!!.setText("")
        diastolicField!!.setText("")
        sugarField!!.setText("")
    }

    private fun getTodayStartTimestamp(): Long {

        val currentCalendar = Calendar.getInstance()

        currentCalendar.time = Date()

        currentCalendar.set(Calendar.HOUR_OF_DAY, 0)
        currentCalendar.set(Calendar.MINUTE, 0)
        currentCalendar.set(Calendar.SECOND, 0)
        currentCalendar.set(Calendar.MILLISECOND, 0)

        return currentCalendar.timeInMillis
    }

    private fun checkNotificationPermission(): Boolean {

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {

            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED

        } else {
            true
        }
    }

    private fun requestNotificationPermission() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {

            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                PERMISSION_REQUEST_CODE
            )
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {

        super.onRequestPermissionsResult(
            requestCode,
            permissions,
            grantResults
        )

        if (requestCode == PERMISSION_REQUEST_CODE) {

            if (
                grantResults.isNotEmpty() &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED
            ) {

                Toast.makeText(
                    this,
                    "Notification permission granted.",
                    Toast.LENGTH_LONG
                ).show()

            } else {

                Toast.makeText(
                    this,
                    "Notification permission denied.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    companion object {

        private const val PERMISSION_REQUEST_CODE = 100
    }
}