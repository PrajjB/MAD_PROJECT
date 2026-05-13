package com.example.redoswas.DataModels

class User {
    // Getters and Setters
    var id: Int = 0
    @JvmField
    var name: String?
    @JvmField
    var email: String?
    @JvmField
    var password: String?
    @JvmField
    var heightCm: Double
    @JvmField
    var weightKg: Double
    @JvmField
    var age: Int
    @JvmField
    var gender: String?
    @JvmField
    var bmr: Double

    // Constructor for registration/login
    constructor(name: String?, email: String?, password: String?) {
        this.name = name
        this.email = email
        this.password = password
        this.heightCm = 0.0
        this.weightKg = 0.0
        this.age = 0
        this.gender = "NA"
        this.bmr = 0.0
    }

    // Constructor for retrieving user profile data from DB
    constructor(
        id: Int,
        name: String?,
        email: String?,
        password: String?,
        heightCm: Double,
        weightKg: Double,
        age: Int,
        gender: String?,
        bmr: Double
    ) {
        this.id = id
        this.name = name
        this.email = email
        this.password = password
        this.heightCm = heightCm
        this.weightKg = weightKg
        this.age = age
        this.gender = gender
        this.bmr = bmr
    }
}