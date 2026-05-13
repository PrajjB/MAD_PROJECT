package com.example.redoswas.DataModels

class MedicationReminder {
    // Getters and Setters
    var id: Int = 0
        private set
    @JvmField
    val userEmail: String?
    @JvmField
    val medicationName: String?
    @JvmField
    val time: String? // Stored as "HH:mm" string
    @JvmField
    val requestCode: Int // Unique ID for PendingIntent

    // Constructor for adding new reminder
    constructor(userEmail: String?, medicationName: String?, time: String?, requestCode: Int) {
        this.userEmail = userEmail
        this.medicationName = medicationName
        this.time = time
        this.requestCode = requestCode
    }

    // Constructor for retrieving from DB
    constructor(
        id: Int,
        userEmail: String?,
        medicationName: String?,
        time: String?,
        requestCode: Int
    ) {
        this.id = id
        this.userEmail = userEmail
        this.medicationName = medicationName
        this.time = time
        this.requestCode = requestCode
    }
}