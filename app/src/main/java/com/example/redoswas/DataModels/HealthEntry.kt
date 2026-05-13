package com.example.redoswas.DataModels

class HealthEntry // Constructor
    (
    @JvmField val userEmail: String?,
    @JvmField val date: String?, // NOTE: Calories consumed/burned and activity are now primarily tracked in CalorieEntry
    // But kept here for legacy daily log structure if needed
    @JvmField val caloriesConsumed: Int,
    @JvmField val caloriesBurned: Int,
    @JvmField val activityDurationMinutes: Int,
    @JvmField val systolicBP: Int,
    @JvmField val diastolicBP: Int,
    @JvmField val bloodSugar: Double
) {
    // Getters
    val id: Int = 0
}