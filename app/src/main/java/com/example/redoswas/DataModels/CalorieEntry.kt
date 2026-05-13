package com.example.redoswas.DataModels

class CalorieEntry(
    @JvmField val userEmail: String?,
    @JvmField val calories: Int,
    @JvmField val timestamp: Long,
    @JvmField val mealType: String?
) {
    // Getters
    val id: Int = 0
}