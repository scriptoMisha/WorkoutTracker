package com.example.workouttracker

import android.content.Context
import com.google.gson.Gson

// Для небольшого дневника достаточно одной записи в настройках приложения.
class DiaryStorage(context: Context) {
    private val preferences = context.getSharedPreferences("workouts", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun load(): Diary {
        val json = preferences.getString("diary", null) ?: return Diary()
        return gson.fromJson(json, Diary::class.java)
    }

    fun save(diary: Diary) {
        preferences.edit().putString("diary", gson.toJson(diary)).apply()
    }
}
