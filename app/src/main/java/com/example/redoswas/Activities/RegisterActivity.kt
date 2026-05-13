package com.example.redoswas.Activities

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.redoswas.DataModels.User
import com.example.redoswas.R
import com.example.redoswas.Utils.DatabaseHelper

class RegisterActivity : AppCompatActivity() {

    private var nameInput: EditText? = null
    private var emailInput: EditText? = null
    private var passwordInput: EditText? = null

    private var dbHelper: DatabaseHelper? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setupScreen()
        initializeDatabase()
        bindViews()
        setupActions()
    }

    private fun setupScreen() {
        setContentView(R.layout.activity_register)
    }

    private fun initializeDatabase() {
        dbHelper = DatabaseHelper(this)
    }

    private fun bindViews() {

        nameInput = findViewById(R.id.et_reg_name)

        emailInput = findViewById(R.id.et_reg_email)

        passwordInput = findViewById(R.id.et_reg_password)
    }

    private fun setupActions() {

        findViewById<Button>(R.id.btn_register)
            .setOnClickListener {
                registerNewUser()
            }

        findViewById<TextView>(R.id.tv_link_login)
            .setOnClickListener {
                finish()
            }
    }

    private fun registerNewUser() {

        val enteredName =
            nameInput!!.text.toString().trim()

        val enteredEmail =
            emailInput!!.text.toString().trim()

        val enteredPassword =
            passwordInput!!.text.toString().trim()

        if (
            enteredName.isEmpty() ||
            enteredEmail.isEmpty() ||
            enteredPassword.isEmpty()
        ) {

            Toast.makeText(
                this,
                "Please fill all fields",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        val createdUser = User(
            enteredName,
            enteredEmail,
            enteredPassword
        )

        if (dbHelper!!.registerUser(createdUser)) {

            Toast.makeText(
                this,
                "Registration Successful! Please log in.",
                Toast.LENGTH_LONG
            ).show()

            finish()

        } else {

            Toast.makeText(
                this,
                "Registration Failed or Email Already Exists.",
                Toast.LENGTH_LONG
            ).show()
        }
    }
}