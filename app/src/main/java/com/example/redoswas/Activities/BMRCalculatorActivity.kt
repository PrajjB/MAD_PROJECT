package com.example.redoswas.Activities

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.redoswas.DataModels.User
import com.example.redoswas.R
import com.example.redoswas.Utils.DatabaseHelper
import java.util.Locale

class BMRCalculatorActivity : AppCompatActivity() {

    private var emailAddress: String? = null
    private var dbHelper: DatabaseHelper? = null
    private var profileData: User? = null

    private var bmrText: TextView? = null
    private var metricsText: TextView? = null
    private var recommendationText: TextView? = null
    private var activitySpinner: Spinner? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initializeLayout()
        setupDependencies()
        connectViews()
        configureSpinner()
        fetchAndDisplayUserMetrics()
        setupListeners()
    }

    private fun initializeLayout() {
        setContentView(R.layout.activity_bmr_calculator)
    }

    private fun setupDependencies() {
        emailAddress = intent.getStringExtra("USER_EMAIL")
        dbHelper = DatabaseHelper(this)
    }

    private fun connectViews() {
        bmrText = findViewById(R.id.tv_bmr_result)
        metricsText = findViewById(R.id.tv_user_metrics)
        activitySpinner = findViewById(R.id.sp_activity_level)
        recommendationText = findViewById(R.id.tv_tdee_recommendation)
    }

    private fun configureSpinner() {
        val spinnerAdapter = ArrayAdapter.createFromResource(
            this,
            R.array.activity_level_array,
            android.R.layout.simple_spinner_item
        )

        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        activitySpinner!!.adapter = spinnerAdapter
    }

    private fun setupListeners() {
        val calculateButton = findViewById<Button>(R.id.btn_calculate_tdee)

        calculateButton.setOnClickListener(View.OnClickListener {
            generateTDEEEstimate()
        })
    }

    private fun fetchAndDisplayUserMetrics() {

        profileData = dbHelper!!.getProfileData(emailAddress)

        if (
            profileData != null &&
            profileData!!.heightCm > 0 &&
            profileData!!.weightKg > 0 &&
            profileData!!.age > 0 &&
            profileData!!.gender != "NA"
        ) {

            metricsText!!.text = String.format(
                Locale.getDefault(),
                "Height: %.0f cm, Weight: %.0f kg, Age: %d, Gender: %s",
                profileData!!.heightCm,
                profileData!!.weightKg,
                profileData!!.age,
                profileData!!.gender
            )

            val calculatedBMR = computeBMR(
                profileData!!.weightKg,
                profileData!!.heightCm,
                profileData!!.age!!,
                profileData!!.gender!!
            )

            profileData!!.bmr = calculatedBMR
            dbHelper!!.updateProfile(profileData!!)

            bmrText!!.text = String.format(
                Locale.getDefault(),
                "Your Basal Metabolic Rate (BMR) is: %.0f kcal/day",
                calculatedBMR
            )

        } else {

            bmrText!!.text =
                "Please update your Height, Weight, Age, and Gender in the Profile to calculate BMR."
        }
    }

    private fun computeBMR(
        weightKg: Double,
        heightCm: Double,
        age: Int,
        gender: String
    ): Double {

        return if (gender.equals("Male", true)) {

            88.362 +
                    (13.397 * weightKg) +
                    (4.799 * heightCm) -
                    (5.677 * age)

        } else {

            447.593 +
                    (9.247 * weightKg) +
                    (3.098 * heightCm) -
                    (4.330 * age)
        }
    }

    private fun generateTDEEEstimate() {

        if (profileData == null || profileData!!.bmr == 0.0) {

            Toast.makeText(
                this,
                "Cannot calculate TDEE. BMR is missing.",
                Toast.LENGTH_LONG
            ).show()

            return
        }

        val selectedIndex = activitySpinner!!.selectedItemPosition

        if (selectedIndex == AdapterView.INVALID_POSITION) {
            return
        }

        val activityFactor = ACTIVITY_FACTORS[selectedIndex]
        val finalCalories = profileData!!.bmr * activityFactor

        recommendationText!!.text = String.format(
            Locale.getDefault(),
            "Recommended Daily Calorie Intake: %.0f kcal",
            finalCalories
        )
    }

    companion object {

        private val ACTIVITY_FACTORS = doubleArrayOf(
            1.2,
            1.375,
            1.55,
            1.725,
            1.9
        )
    }
}