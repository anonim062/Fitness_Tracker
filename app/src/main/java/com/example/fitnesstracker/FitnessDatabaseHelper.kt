package com.example.fitnesstracker

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class FitnessDatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "fitness.db"
        private const val DATABASE_VERSION = 4 // Incremented Version

        // Workouts Table
        const val TABLE_WORKOUTS = "workouts"
        const val COLUMN_ID = "id"
        const val COLUMN_TYPE = "type"
        const val COLUMN_TIMESTAMP = "timestamp"
        const val COLUMN_VALUE = "value"
        const val COLUMN_WORKOUT_USER_ID = "user_id" // Foreign Key

        // User Table
        const val TABLE_USERS = "users"
        const val COLUMN_USER_ID = "user_id"
        const val COLUMN_USERNAME = "username"
        const val COLUMN_PASSWORD = "password"
        const val COLUMN_NAME = "name"
        const val COLUMN_SURNAME = "surname"
        const val COLUMN_EMAIL = "email"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createWorkoutsTable = ("CREATE TABLE $TABLE_WORKOUTS ("
                + "$COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "$COLUMN_TYPE TEXT,"
                + "$COLUMN_TIMESTAMP INTEGER,"
                + "$COLUMN_VALUE REAL,"
                + "$COLUMN_WORKOUT_USER_ID INTEGER,"
                + "FOREIGN KEY($COLUMN_WORKOUT_USER_ID) REFERENCES $TABLE_USERS($COLUMN_USER_ID))")
        db.execSQL(createWorkoutsTable)

        val createUsersTable = ("CREATE TABLE $TABLE_USERS ("
                + "$COLUMN_USER_ID INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "$COLUMN_USERNAME TEXT UNIQUE,"
                + "$COLUMN_PASSWORD TEXT,"
                + "$COLUMN_NAME TEXT,"
                + "$COLUMN_SURNAME TEXT,"
                + "$COLUMN_EMAIL TEXT)")
        db.execSQL(createUsersTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            val createUsersTable = ("CREATE TABLE $TABLE_USERS ("
                    + "$COLUMN_USER_ID INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "$COLUMN_USERNAME TEXT UNIQUE,"
                    + "$COLUMN_PASSWORD TEXT)")
            db.execSQL(createUsersTable)
        }
        if (oldVersion < 3) {
             try {
                 db.execSQL("ALTER TABLE $TABLE_USERS ADD COLUMN $COLUMN_NAME TEXT DEFAULT ''")
                 db.execSQL("ALTER TABLE $TABLE_USERS ADD COLUMN $COLUMN_SURNAME TEXT DEFAULT ''")
                 db.execSQL("ALTER TABLE $TABLE_USERS ADD COLUMN $COLUMN_EMAIL TEXT DEFAULT ''")
             } catch (e: Exception) {
                // Should not happen in production, but good for dev
             }
        }
        if (oldVersion < 4) {
            try {
                db.execSQL("ALTER TABLE $TABLE_WORKOUTS ADD COLUMN $COLUMN_WORKOUT_USER_ID INTEGER")
            } catch (e: Exception) {
                // Should not happen in production, but good for dev
            }
        }
    }

    // --- User Operations ---
    fun registerUser(user: User): Boolean {
        val db = this.writableDatabase
        val values = ContentValues()
        values.put(COLUMN_USERNAME, user.username)
        values.put(COLUMN_PASSWORD, user.password)
        values.put(COLUMN_NAME, user.name)
        values.put(COLUMN_SURNAME, user.surname)
        values.put(COLUMN_EMAIL, user.email)

        val result = db.insert(TABLE_USERS, null, values)
        return result != -1L
    }

    fun checkUser(username: String): Boolean {
        val db = this.readableDatabase
        val cursor = db.query(
            TABLE_USERS,
            arrayOf(COLUMN_USER_ID),
            "$COLUMN_USERNAME = ?",
            arrayOf(username),
            null, null, null
        )
        val exists = cursor.count > 0
        cursor.close()
        return exists
    }

    fun loginUser(user: User): User? {
        val db = this.readableDatabase
        val cursor = db.query(
            TABLE_USERS,
            null,
            "$COLUMN_USERNAME = ? AND $COLUMN_PASSWORD = ?",
            arrayOf(user.username, user.password),
            null, null, null
        )
        var loggedInUser: User? = null
        if (cursor.moveToFirst()) {
             loggedInUser = User(
                 id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_USER_ID)),
                 username = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USERNAME)),
                 password = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PASSWORD)),
                 name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME)) ?: "",
                 surname = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SURNAME)) ?: "",
                 email = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL)) ?: ""
             )
        }
        cursor.close()
        return loggedInUser
    }

    fun getUser(username: String): User? {
        val db = this.readableDatabase
        val cursor = db.query(
            TABLE_USERS,
            null,
            "$COLUMN_USERNAME = ?",
            arrayOf(username),
            null, null, null
        )

        var user: User? = null
        if (cursor.moveToFirst()) {
             user = User(
                 id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_USER_ID)),
                 username = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USERNAME)),
                 password = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PASSWORD)),
                 name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME)) ?: "",
                 surname = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SURNAME)) ?: "",
                 email = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL)) ?: ""
             )
        }
        cursor.close()
        return user
    }

    // --- Workout Operations ---
    fun insertWorkout(workout: Workout, userId: Long): Long {
        val db = this.writableDatabase
        val values = ContentValues()
        values.put(COLUMN_WORKOUT_USER_ID, userId)
        values.put(COLUMN_TIMESTAMP, workout.timestamp)

        when (workout) {
            is Walking -> {
                values.put(COLUMN_TYPE, "Walking")
                values.put(COLUMN_VALUE, workout.steps.toDouble())
            }
            is Running -> {
                values.put(COLUMN_TYPE, "Running")
                values.put(COLUMN_VALUE, workout.distanceKm)
            }
            is WeightLifting -> {
                values.put(COLUMN_TYPE, "WeightLifting")
                values.put(COLUMN_VALUE, workout.durationMinutes.toDouble())
            }
        }

        return db.insert(TABLE_WORKOUTS, null, values)
    }

    fun deleteWorkout(id: Long) {
        val db = this.writableDatabase
        db.delete(TABLE_WORKOUTS, "$COLUMN_ID = ?", arrayOf(id.toString()))
    }

    fun getAllWorkouts(userId: Long): List<Workout> {
        val workouts = mutableListOf<Workout>()
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_WORKOUTS WHERE $COLUMN_WORKOUT_USER_ID = ? ORDER BY $COLUMN_TIMESTAMP DESC", arrayOf(userId.toString()))

        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID))
                val type = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TYPE))
                val timestamp = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_TIMESTAMP))
                val value = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_VALUE))

                val workout = when (type) {
                    "Walking" -> Walking(id, timestamp, value.toInt())
                    "Running" -> Running(id, timestamp, value)
                    "WeightLifting" -> WeightLifting(id, timestamp, value.toInt())
                    else -> null
                }

                if (workout != null) {
                    workouts.add(workout)
                }
            } while (cursor.moveToNext())
        }
        cursor.close()
        return workouts
    }
}
