package com.example.dreamerdiary.data

import android.content.Context

class AppPrefs(context: Context) {
    private val prefs = context.getSharedPreferences("dreamer_prefs", Context.MODE_PRIVATE)

    fun getFirstLaunchDate(): Long {
        val stored = prefs.getLong("first_launch", 0L)
        if (stored == 0L) {
            val now = System.currentTimeMillis()
            prefs.edit().putLong("first_launch", now).apply()
            return now
        }
        return stored
    }

    fun daysSinceFirstLaunch(): Int =
        ((System.currentTimeMillis() - getFirstLaunchDate()) / 86_400_000L).toInt()
}
