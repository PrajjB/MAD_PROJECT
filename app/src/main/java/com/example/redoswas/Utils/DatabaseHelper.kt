package com.example.redoswas.Utils

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.redoswas.DataModels.CalorieEntry
import com.example.redoswas.DataModels.HealthEntry
import com.example.redoswas.DataModels.MedicationReminder
import com.example.redoswas.DataModels.User

class DatabaseHelper(context: Context?) : SQLiteOpenHelper(
    context,
    DATABASE_NAME,
    null,
    DATABASE_VERSION
) {

    override fun onCreate(database: SQLiteDatabase) {

        database.execSQL(CREATE_USERS_TABLE)

        database.execSQL(CREATE_HEALTH_TABLE)

        database.execSQL(CREATE_CALORIE_TABLE)

        database.execSQL(CREATE_MEDICATION_TABLE)
    }

    override fun onUpgrade(
        database: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {

        if (oldVersion < 2) {

            database.execSQL(
                "ALTER TABLE $USER_TABLE ADD COLUMN $COL_USER_AGE INTEGER DEFAULT 0;"
            )

            database.execSQL(
                "ALTER TABLE $USER_TABLE ADD COLUMN $COL_USER_GENDER TEXT DEFAULT 'NA';"
            )

            database.execSQL(
                "ALTER TABLE $USER_TABLE ADD COLUMN $COL_USER_BMR REAL DEFAULT 0.0;"
            )

            database.execSQL(CREATE_CALORIE_TABLE)
        }

        if (oldVersion < 3) {

            database.execSQL(CREATE_MEDICATION_TABLE)
        }
    }

    fun registerUser(user: User): Boolean {

        val writableDatabase = writableDatabase

        val insertValues = ContentValues()

        insertValues.put(COL_USER_NAME, user.name)
        insertValues.put(COL_USER_EMAIL, user.email)
        insertValues.put(COL_USER_PASSWORD, user.password)

        val insertResult =
            writableDatabase.insert(
                USER_TABLE,
                null,
                insertValues
            )

        writableDatabase.close()

        return insertResult != -1L
    }

    fun checkUser(
        email: String?,
        password: String?
    ): Boolean {

        val readableDatabase = readableDatabase

        val selectionQuery =
            "$COL_USER_EMAIL = ? AND $COL_USER_PASSWORD = ?"

        val queryArguments =
            arrayOf(email, password)

        val resultCursor = readableDatabase.query(
            USER_TABLE,
            null,
            selectionQuery,
            queryArguments,
            null,
            null,
            null
        )

        val recordExists =
            resultCursor.count > 0

        resultCursor.close()

        readableDatabase.close()

        return recordExists
    }

    fun getProfileData(email: String?): User? {

        val readableDatabase = readableDatabase

        val resultCursor = readableDatabase.query(
            USER_TABLE,
            null,
            "$COL_USER_EMAIL = ?",
            arrayOf(email),
            null,
            null,
            null
        )

        var fetchedUser: User? = null

        if (resultCursor.moveToFirst()) {

            fetchedUser = User(
                resultCursor.getInt(
                    resultCursor.getColumnIndexOrThrow(COL_USER_ID)
                ),
                resultCursor.getString(
                    resultCursor.getColumnIndexOrThrow(COL_USER_NAME)
                ),
                resultCursor.getString(
                    resultCursor.getColumnIndexOrThrow(COL_USER_EMAIL)
                ),
                resultCursor.getString(
                    resultCursor.getColumnIndexOrThrow(COL_USER_PASSWORD)
                ),
                resultCursor.getDouble(
                    resultCursor.getColumnIndexOrThrow(COL_USER_HEIGHT)
                ),
                resultCursor.getDouble(
                    resultCursor.getColumnIndexOrThrow(COL_USER_WEIGHT)
                ),
                resultCursor.getInt(
                    resultCursor.getColumnIndexOrThrow(COL_USER_AGE)
                ),
                resultCursor.getString(
                    resultCursor.getColumnIndexOrThrow(COL_USER_GENDER)
                ),
                resultCursor.getDouble(
                    resultCursor.getColumnIndexOrThrow(COL_USER_BMR)
                )
            )
        }

        resultCursor.close()

        readableDatabase.close()

        return fetchedUser
    }

    fun updateProfile(user: User): Boolean {

        val writableDatabase = writableDatabase

        val updatedValues = ContentValues()

        updatedValues.put(COL_USER_NAME, user.name)
        updatedValues.put(COL_USER_HEIGHT, user.heightCm)
        updatedValues.put(COL_USER_WEIGHT, user.weightKg)
        updatedValues.put(COL_USER_AGE, user.age)
        updatedValues.put(COL_USER_GENDER, user.gender)
        updatedValues.put(COL_USER_BMR, user.bmr)

        val affectedRows =
            writableDatabase.update(
                USER_TABLE,
                updatedValues,
                "$COL_USER_EMAIL = ?",
                arrayOf(user.email)
            )

        writableDatabase.close()

        return affectedRows > 0
    }

    fun addHealthEntry(entry: HealthEntry): Boolean {

        val writableDatabase = writableDatabase

        val insertValues = ContentValues()

        insertValues.put(COL_HEALTH_USER_EMAIL, entry.userEmail)
        insertValues.put(COL_HEALTH_DATE, entry.date)
        insertValues.put(
            COL_HEALTH_CALORIES_CONSUMED,
            entry.caloriesConsumed
        )

        insertValues.put(
            COL_HEALTH_CALORIES_BURNED,
            entry.caloriesBurned
        )

        insertValues.put(
            COL_HEALTH_ACTIVITY_MIN,
            entry.activityDurationMinutes
        )

        insertValues.put(
            COL_HEALTH_SYSTOLIC,
            entry.systolicBP
        )

        insertValues.put(
            COL_HEALTH_DIASTOLIC,
            entry.diastolicBP
        )

        insertValues.put(
            COL_HEALTH_SUGAR,
            entry.bloodSugar
        )

        val insertResult =
            writableDatabase.insert(
                HEALTH_TABLE,
                null,
                insertValues
            )

        writableDatabase.close()

        return insertResult != -1L
    }

    fun getHealthEntries(
        email: String?
    ): MutableList<HealthEntry?> {

        val healthEntries: MutableList<HealthEntry?> =
            ArrayList()

        val readableDatabase = readableDatabase

        val resultCursor = readableDatabase.query(
            HEALTH_TABLE,
            null,
            "$COL_HEALTH_USER_EMAIL = ?",
            arrayOf(email),
            null,
            null,
            "$COL_HEALTH_DATE DESC"
        )

        if (resultCursor.moveToFirst()) {

            do {

                val healthEntry = HealthEntry(
                    resultCursor.getString(
                        resultCursor.getColumnIndexOrThrow(
                            COL_HEALTH_USER_EMAIL
                        )
                    ),
                    resultCursor.getString(
                        resultCursor.getColumnIndexOrThrow(
                            COL_HEALTH_DATE
                        )
                    ),
                    resultCursor.getInt(
                        resultCursor.getColumnIndexOrThrow(
                            COL_HEALTH_CALORIES_CONSUMED
                        )
                    ),
                    resultCursor.getInt(
                        resultCursor.getColumnIndexOrThrow(
                            COL_HEALTH_CALORIES_BURNED
                        )
                    ),
                    resultCursor.getInt(
                        resultCursor.getColumnIndexOrThrow(
                            COL_HEALTH_ACTIVITY_MIN
                        )
                    ),
                    resultCursor.getInt(
                        resultCursor.getColumnIndexOrThrow(
                            COL_HEALTH_SYSTOLIC
                        )
                    ),
                    resultCursor.getInt(
                        resultCursor.getColumnIndexOrThrow(
                            COL_HEALTH_DIASTOLIC
                        )
                    ),
                    resultCursor.getDouble(
                        resultCursor.getColumnIndexOrThrow(
                            COL_HEALTH_SUGAR
                        )
                    )
                )

                healthEntries.add(healthEntry)

            } while (resultCursor.moveToNext())
        }

        resultCursor.close()

        readableDatabase.close()

        return healthEntries
    }

    fun addCalorieEntry(entry: CalorieEntry): Boolean {

        val writableDatabase = writableDatabase

        val insertValues = ContentValues()

        insertValues.put(COL_CALORIE_USER_EMAIL, entry.userEmail)
        insertValues.put(COL_CALORIE_CALORIES, entry.calories)
        insertValues.put(COL_CALORIE_TIMESTAMP, entry.timestamp)
        insertValues.put(COL_CALORIE_MEAL_TYPE, entry.mealType)

        val insertResult =
            writableDatabase.insert(
                CALORIE_TABLE,
                null,
                insertValues
            )

        writableDatabase.close()

        return insertResult != -1L
    }

    fun getTodayTotalCalories(
        email: String?,
        startOfDayTimestamp: Long
    ): Int {

        val readableDatabase = readableDatabase

        var totalCalories = 0

        val query = """
            SELECT SUM($COL_CALORIE_CALORIES)
            FROM $CALORIE_TABLE
            WHERE $COL_CALORIE_USER_EMAIL = ?
            AND $COL_CALORIE_TIMESTAMP >= ?
        """.trimIndent()

        val resultCursor = readableDatabase.rawQuery(
            query,
            arrayOf(
                email,
                startOfDayTimestamp.toString()
            )
        )

        if (resultCursor.moveToFirst()) {

            totalCalories = resultCursor.getInt(0)
        }

        resultCursor.close()

        readableDatabase.close()

        return totalCalories
    }

    fun getTodayCalorieEntries(
        email: String?,
        startOfDayTimestamp: Long
    ): MutableList<CalorieEntry?> {

        val calorieEntries: MutableList<CalorieEntry?> =
            ArrayList()

        val readableDatabase = readableDatabase

        val query = """
            SELECT *
            FROM $CALORIE_TABLE
            WHERE $COL_CALORIE_USER_EMAIL = ?
            AND $COL_CALORIE_TIMESTAMP >= ?
            ORDER BY $COL_CALORIE_TIMESTAMP DESC
        """.trimIndent()

        val resultCursor = readableDatabase.rawQuery(
            query,
            arrayOf(
                email,
                startOfDayTimestamp.toString()
            )
        )

        if (resultCursor.moveToFirst()) {

            do {

                val calorieEntry = CalorieEntry(
                    resultCursor.getString(
                        resultCursor.getColumnIndexOrThrow(
                            COL_CALORIE_USER_EMAIL
                        )
                    ),
                    resultCursor.getInt(
                        resultCursor.getColumnIndexOrThrow(
                            COL_CALORIE_CALORIES
                        )
                    ),
                    resultCursor.getLong(
                        resultCursor.getColumnIndexOrThrow(
                            COL_CALORIE_TIMESTAMP
                        )
                    ),
                    resultCursor.getString(
                        resultCursor.getColumnIndexOrThrow(
                            COL_CALORIE_MEAL_TYPE
                        )
                    )
                )

                calorieEntries.add(calorieEntry)

            } while (resultCursor.moveToNext())
        }

        resultCursor.close()

        readableDatabase.close()

        return calorieEntries
    }

    fun addMedicationReminder(
        reminder: MedicationReminder
    ): Boolean {

        val writableDatabase = writableDatabase

        val insertValues = ContentValues()

        insertValues.put(
            COL_MED_USER_EMAIL,
            reminder.userEmail
        )

        insertValues.put(
            COL_MED_NAME,
            reminder.medicationName
        )

        insertValues.put(
            COL_MED_TIME,
            reminder.time
        )

        insertValues.put(
            COL_MED_REQUEST_CODE,
            reminder.requestCode
        )

        val insertResult =
            writableDatabase.insert(
                MEDICATION_TABLE,
                null,
                insertValues
            )

        writableDatabase.close()

        return insertResult != -1L
    }

    fun getReminderById(id: Int): MedicationReminder? {

        val readableDatabase = readableDatabase

        val resultCursor = readableDatabase.query(
            MEDICATION_TABLE,
            null,
            "$COL_MED_ID = ?",
            arrayOf(id.toString()),
            null,
            null,
            null
        )

        var fetchedReminder: MedicationReminder? = null

        if (resultCursor.moveToFirst()) {

            fetchedReminder = MedicationReminder(
                resultCursor.getInt(
                    resultCursor.getColumnIndexOrThrow(COL_MED_ID)
                ),
                resultCursor.getString(
                    resultCursor.getColumnIndexOrThrow(
                        COL_MED_USER_EMAIL
                    )
                ),
                resultCursor.getString(
                    resultCursor.getColumnIndexOrThrow(COL_MED_NAME)
                ),
                resultCursor.getString(
                    resultCursor.getColumnIndexOrThrow(COL_MED_TIME)
                ),
                resultCursor.getInt(
                    resultCursor.getColumnIndexOrThrow(
                        COL_MED_REQUEST_CODE
                    )
                )
            )
        }

        resultCursor.close()

        readableDatabase.close()

        return fetchedReminder
    }

    fun getMedicationReminders(
        email: String?
    ): MutableList<MedicationReminder?> {

        val reminderEntries: MutableList<MedicationReminder?> =
            ArrayList()

        val readableDatabase = readableDatabase

        val resultCursor = readableDatabase.query(
            MEDICATION_TABLE,
            null,
            "$COL_MED_USER_EMAIL = ?",
            arrayOf(email),
            null,
            null,
            "$COL_MED_TIME ASC"
        )

        if (resultCursor.moveToFirst()) {

            do {

                val reminder = MedicationReminder(
                    resultCursor.getInt(
                        resultCursor.getColumnIndexOrThrow(
                            COL_MED_ID
                        )
                    ),
                    resultCursor.getString(
                        resultCursor.getColumnIndexOrThrow(
                            COL_MED_USER_EMAIL
                        )
                    ),
                    resultCursor.getString(
                        resultCursor.getColumnIndexOrThrow(
                            COL_MED_NAME
                        )
                    ),
                    resultCursor.getString(
                        resultCursor.getColumnIndexOrThrow(
                            COL_MED_TIME
                        )
                    ),
                    resultCursor.getInt(
                        resultCursor.getColumnIndexOrThrow(
                            COL_MED_REQUEST_CODE
                        )
                    )
                )

                reminderEntries.add(reminder)

            } while (resultCursor.moveToNext())
        }

        resultCursor.close()

        readableDatabase.close()

        return reminderEntries
    }

    fun deleteMedicationReminder(id: Int): Boolean {

        val writableDatabase = writableDatabase

        val affectedRows =
            writableDatabase.delete(
                MEDICATION_TABLE,
                "$COL_MED_ID = ?",
                arrayOf(id.toString())
            )

        writableDatabase.close()

        return affectedRows > 0
    }

    val nextReminderId: Int

        get() {

            val readableDatabase = readableDatabase

            var highestId = 0

            val resultCursor = readableDatabase.rawQuery(
                "SELECT MAX($COL_MED_ID) FROM $MEDICATION_TABLE",
                null
            )

            if (resultCursor.moveToFirst()) {

                highestId = resultCursor.getInt(0)
            }

            resultCursor.close()

            readableDatabase.close()

            return highestId + 1
        }

    companion object {

        private const val DATABASE_NAME = "HealthDB"

        private const val DATABASE_VERSION = 3

        private const val USER_TABLE = "users"

        private const val COL_USER_ID = "id"
        private const val COL_USER_NAME = "name"
        private const val COL_USER_EMAIL = "email"
        private const val COL_USER_PASSWORD = "password"
        private const val COL_USER_HEIGHT = "height_cm"
        private const val COL_USER_WEIGHT = "weight_kg"
        private const val COL_USER_AGE = "age"
        private const val COL_USER_GENDER = "gender"
        private const val COL_USER_BMR = "bmr"

        private const val HEALTH_TABLE = "health_entries"

        private const val COL_HEALTH_ID = "id"
        private const val COL_HEALTH_USER_EMAIL = "user_email"
        private const val COL_HEALTH_DATE = "date"
        private const val COL_HEALTH_CALORIES_CONSUMED =
            "calories_consumed"

        private const val COL_HEALTH_CALORIES_BURNED =
            "calories_burned"

        private const val COL_HEALTH_ACTIVITY_MIN =
            "activity_min"

        private const val COL_HEALTH_SYSTOLIC =
            "systolic_bp"

        private const val COL_HEALTH_DIASTOLIC =
            "diastolic_bp"

        private const val COL_HEALTH_SUGAR =
            "blood_sugar"

        private const val CALORIE_TABLE =
            "calorie_entries"

        private const val COL_CALORIE_ID = "id"
        private const val COL_CALORIE_USER_EMAIL =
            "user_email"

        private const val COL_CALORIE_CALORIES =
            "calories"

        private const val COL_CALORIE_TIMESTAMP =
            "timestamp"

        private const val COL_CALORIE_MEAL_TYPE =
            "meal_type"

        private const val MEDICATION_TABLE =
            "medication_reminders"

        private const val COL_MED_ID = "id"

        private const val COL_MED_USER_EMAIL =
            "user_email"

        private const val COL_MED_NAME =
            "med_name"

        private const val COL_MED_TIME =
            "time_hhmm"

        private const val COL_MED_REQUEST_CODE =
            "request_code"

        private val CREATE_USERS_TABLE = """
            CREATE TABLE $USER_TABLE(
                $COL_USER_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_USER_NAME TEXT,
                $COL_USER_EMAIL TEXT UNIQUE,
                $COL_USER_PASSWORD TEXT,
                $COL_USER_HEIGHT REAL DEFAULT 0.0,
                $COL_USER_WEIGHT REAL DEFAULT 0.0,
                $COL_USER_AGE INTEGER DEFAULT 0,
                $COL_USER_GENDER TEXT DEFAULT 'NA',
                $COL_USER_BMR REAL DEFAULT 0.0
            )
        """.trimIndent()

        private val CREATE_HEALTH_TABLE = """
            CREATE TABLE $HEALTH_TABLE(
                $COL_HEALTH_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_HEALTH_USER_EMAIL TEXT,
                $COL_HEALTH_DATE TEXT,
                $COL_HEALTH_CALORIES_CONSUMED INTEGER,
                $COL_HEALTH_CALORIES_BURNED INTEGER,
                $COL_HEALTH_ACTIVITY_MIN INTEGER,
                $COL_HEALTH_SYSTOLIC INTEGER,
                $COL_HEALTH_DIASTOLIC INTEGER,
                $COL_HEALTH_SUGAR REAL
            )
        """.trimIndent()

        private val CREATE_CALORIE_TABLE = """
            CREATE TABLE $CALORIE_TABLE(
                $COL_CALORIE_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_CALORIE_USER_EMAIL TEXT,
                $COL_CALORIE_CALORIES INTEGER,
                $COL_CALORIE_TIMESTAMP INTEGER,
                $COL_CALORIE_MEAL_TYPE TEXT
            )
        """.trimIndent()

        private val CREATE_MEDICATION_TABLE = """
            CREATE TABLE $MEDICATION_TABLE(
                $COL_MED_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_MED_USER_EMAIL TEXT,
                $COL_MED_NAME TEXT,
                $COL_MED_TIME TEXT,
                $COL_MED_REQUEST_CODE INTEGER
            )
        """.trimIndent()
    }
}