package com.example.myapplication

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

data class ExerciseRecord(val id: Long, val name: String)
data class GoalRecord(val id: Long, val title: String, val completed: Boolean)
data class ReservationRecord(val id: Long, val activity: String, val schedule: String)

class GymDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE exercises (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL)")
        db.execSQL("CREATE TABLE goals (id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT NOT NULL, completed INTEGER NOT NULL DEFAULT 0)")
        db.execSQL("CREATE TABLE reservations (id INTEGER PRIMARY KEY AUTOINCREMENT, activity TEXT NOT NULL, schedule TEXT NOT NULL)")

        db.execSQL("INSERT INTO exercises(name) VALUES ('Supino'), ('Agachamento'), ('Remada')")
        db.execSQL("INSERT INTO goals(title, completed) VALUES ('Treinar 3 vezes esta semana', 0), ('Beber 2 litros de água', 1)")
        db.execSQL("INSERT INTO reservations(activity, schedule) VALUES ('Aula de Cycling', 'Terça-feira · 18:30')")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS exercises")
        db.execSQL("DROP TABLE IF EXISTS goals")
        db.execSQL("DROP TABLE IF EXISTS reservations")
        onCreate(db)
    }

    fun getExercises(): List<ExerciseRecord> = readableDatabase.rawQuery(
        "SELECT id, name FROM exercises ORDER BY id DESC", null
    ).use { cursor ->
        buildList {
            while (cursor.moveToNext()) add(ExerciseRecord(cursor.getLong(0), cursor.getString(1)))
        }
    }

    fun addExercise(name: String): Long = writableDatabase.insert(
        "exercises", null, ContentValues().apply { put("name", name.trim()) }
    )

    fun deleteExercise(id: Long) {
        writableDatabase.delete("exercises", "id = ?", arrayOf(id.toString()))
    }

    fun getGoals(): List<GoalRecord> = readableDatabase.rawQuery(
        "SELECT id, title, completed FROM goals ORDER BY id DESC", null
    ).use { cursor ->
        buildList {
            while (cursor.moveToNext()) add(GoalRecord(cursor.getLong(0), cursor.getString(1), cursor.getInt(2) == 1))
        }
    }

    fun addGoal(title: String): Long = writableDatabase.insert(
        "goals", null, ContentValues().apply { put("title", title.trim()); put("completed", 0) }
    )

    fun updateGoal(record: GoalRecord) {
        writableDatabase.update(
            "goals",
            ContentValues().apply { put("completed", if (record.completed) 1 else 0) },
            "id = ?",
            arrayOf(record.id.toString())
        )
    }

    fun deleteGoal(id: Long) {
        writableDatabase.delete("goals", "id = ?", arrayOf(id.toString()))
    }

    fun getReservations(): List<ReservationRecord> = readableDatabase.rawQuery(
        "SELECT id, activity, schedule FROM reservations ORDER BY id DESC", null
    ).use { cursor ->
        buildList {
            while (cursor.moveToNext()) add(ReservationRecord(cursor.getLong(0), cursor.getString(1), cursor.getString(2)))
        }
    }

    fun addReservation(activity: String, schedule: String): Long = writableDatabase.insert(
        "reservations", null, ContentValues().apply {
            put("activity", activity.trim())
            put("schedule", schedule.trim())
        }
    )

    fun deleteReservation(id: Long) {
        writableDatabase.delete("reservations", "id = ?", arrayOf(id.toString()))
    }

    companion object {
        private const val DATABASE_NAME = "iron_peak.db"
        private const val DATABASE_VERSION = 1
    }
}
