package com.example.redoswas.Activities

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.redoswas.DataModels.User
import com.example.redoswas.R
import com.example.redoswas.Utils.DatabaseHelper
import java.util.Locale

class ProfileActivity : AppCompatActivity() {

    private var activeUserEmail: String? = null

    private var dbHelper: DatabaseHelper? = null

    private var nameField: EditText? = null
    private var heightField: EditText? = null
    private var weightField: EditText? = null
    private var ageField: EditText? = null

    private var genderSpinner: Spinner? = null

    private var emailText: TextView? = null
    private var bmiText: TextView? = null
    private var bmiCategoryText: TextView? = null
    private var bmrText: TextView? = null

    private var profileUser: User? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setupScreen()
        initializeData()
        bindViews()
        configureGenderSpinner()
        loadUserProfile()
        setupActions()
    }

    override fun onResume() {
        super.onResume()
        loadUserProfile()
    }

    private fun setupScreen() {
        setContentView(R.layout.activity_profile)
    }

    private fun initializeData() {
        activeUserEmail = intent.getStringExtra("USER_EMAIL")
        dbHelper = DatabaseHelper(this)
    }

    private fun bindViews() {

        nameField = findViewById(R.id.et_profile_name)
        heightField = findViewById(R.id.et_profile_height)
        weightField = findViewById(R.id.et_profile_weight)
        ageField = findViewById(R.id.et_profile_age)

        genderSpinner = findViewById(R.id.sp_profile_gender)

        emailText = findViewById(R.id.tv_profile_email)
        bmiText = findViewById(R.id.tv_bmi_value)
        bmiCategoryText = findViewById(R.id.tv_bmi_category)
        bmrText = findViewById(R.id.tv_bmr_value)
    }

    private fun configureGenderSpinner() {

        val genderAdapter = ArrayAdapter.createFromResource(
            this,
            R.array.gender_array,
            android.R.layout.simple_spinner_item
        )

        genderAdapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        genderSpinner!!.adapter = genderAdapter
    }

    private fun setupActions() {

        findViewById<Button>(R.id.btn_save_profile)
            .setOnClickListener {
                saveUserProfile()
            }

        findViewById<Button>(R.id.btn_calculate_bmr)
            .setOnClickListener {

                if (saveUserProfile()) {

                    val calculatorIntent =
                        Intent(this, BMRCalculatorActivity::class.java)

                    calculatorIntent.putExtra(
                        "USER_EMAIL",
                        activeUserEmail
                    )

                    startActivity(calculatorIntent)
                }
            }
    }

    private fun loadUserProfile() {

        profileUser =
            dbHelper!!.getProfileData(activeUserEmail)

        if (profileUser != null) {

            populateProfileFields()
            restoreGenderSelection()
            updateBMRDisplay()
            refreshBMISection()

        } else {

            Toast.makeText(
                this,
                "User data not found.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun populateProfileFields() {

        nameField!!.setText(profileUser!!.name)

        emailText!!.text = profileUser!!.email

        if (profileUser!!.heightCm > 0) {
            heightField!!.setText(
                profileUser!!.heightCm.toString()
            )
        }

        if (profileUser!!.weightKg > 0) {
            weightField!!.setText(
                profileUser!!.weightKg.toString()
            )
        }

        if (profileUser!!.age > 0) {
            ageField!!.setText(
                profileUser!!.age.toString()
            )
        }
    }

    private fun restoreGenderSelection() {

        val genderItems =
            resources.getStringArray(R.array.gender_array)

        for (index in genderItems.indices) {

            if (
                genderItems[index].equals(
                    profileUser!!.gender,
                    true
                )
            ) {

                genderSpinner!!.setSelection(index)
                break
            }
        }
    }

    private fun updateBMRDisplay() {

        bmrText!!.text = String.format(
            Locale.getDefault(),
            "BMR: %.0f kcal",
            profileUser!!.bmr
        )
    }

    private fun saveUserProfile(): Boolean {

        if (profileUser == null) {
            return false
        }

        return try {

            profileUser!!.name =
                nameField!!.text.toString().trim()

            profileUser!!.heightCm =
                heightField!!.text.toString().toDouble()

            profileUser!!.weightKg =
                weightField!!.text.toString().toDouble()

            profileUser!!.age =
                ageField!!.text.toString().toInt()

            profileUser!!.gender =
                genderSpinner!!.selectedItem.toString()

            if (dbHelper!!.updateProfile(profileUser!!)) {

                Toast.makeText(
                    this,
                    "Profile data saved.",
                    Toast.LENGTH_SHORT
                ).show()

                refreshBMISection()

                true

            } else {

                Toast.makeText(
                    this,
                    "Failed to update profile.",
                    Toast.LENGTH_SHORT
                ).show()

                false
            }

        } catch (e: NumberFormatException) {

            Toast.makeText(
                this,
                "Height, Weight, and Age must be valid numbers.",
                Toast.LENGTH_LONG
            ).show()

            false
        }
    }

    private fun refreshBMISection() {

        val userHeight = profileUser!!.heightCm
        val userWeight = profileUser!!.weightKg

        if (userHeight > 0 && userWeight > 0) {

            val heightInMeters = userHeight / 100.0

            val bmiValue =
                userWeight / (heightInMeters * heightInMeters)

            bmiText!!.text = String.format(
                Locale.getDefault(),
                "%.2f",
                bmiValue
            )

            bmiCategoryText!!.text =
                resolveBMICategory(bmiValue)

        } else {

            bmiText!!.text = "N/A"

            bmiCategoryText!!.text =
                "Enter height/weight to calculate BMI."
        }
    }

    private fun resolveBMICategory(bmi: Double): String {

        return when {

            bmi < 18.5 -> {
                "Underweight"
            }

            bmi < 25 -> {
                "Normal Weight"
            }

            bmi < 30 -> {
                "Overweight"
            }

            else -> {
                "Obesity"
            }
        }
    }
}