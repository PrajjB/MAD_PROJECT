package com.example.redoswas.Activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.redoswas.R
import com.example.redoswas.Utils.DatabaseHelper

class LoginActivity : AppCompatActivity() {

    private var emailField: EditText? = null
    private var passwordField: EditText? = null

    private var dbHelper: DatabaseHelper? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setupScreen()
        initializeDatabase()
        bindViews()
        setupActions()
    }

    private fun setupScreen() {
        setContentView(R.layout.activity_login)
    }

    private fun initializeDatabase() {
        dbHelper = DatabaseHelper(this)
    }

    private fun bindViews() {

        emailField = findViewById(R.id.et_email)
        passwordField = findViewById(R.id.et_password)
    }

    private fun setupActions() {

        findViewById<Button>(R.id.btn_login)
            .setOnClickListener(View.OnClickListener {
                validateLogin()
            })

        findViewById<TextView>(R.id.tv_link_register)
            .setOnClickListener(View.OnClickListener {
                openRegisterScreen()
            })
    }

    private fun openRegisterScreen() {

        val registerIntent =
            Intent(this, RegisterActivity::class.java)

        startActivity(registerIntent)
    }

    private fun validateLogin() {

        val enteredEmail =
            emailField!!.text.toString().trim()

        val enteredPassword =
            passwordField!!.text.toString().trim()

        if (
            enteredEmail.isEmpty() ||
            enteredPassword.isEmpty()
        ) {

            Toast.makeText(
                this,
                "Please enter email and password.",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        if (dbHelper!!.checkUser(enteredEmail, enteredPassword)) {

            Toast.makeText(
                this,
                "Login Successful!",
                Toast.LENGTH_SHORT
            ).show()

            launchDashboard(enteredEmail)

        } else {

            Toast.makeText(
                this,
                "Invalid email or password.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun launchDashboard(userEmail: String) {

        val dashboardIntent =
            Intent(this, DashboardActivity::class.java)

        dashboardIntent.putExtra(
            "USER_EMAIL",
            userEmail
        )

        startActivity(dashboardIntent)

        finish()
    }
}