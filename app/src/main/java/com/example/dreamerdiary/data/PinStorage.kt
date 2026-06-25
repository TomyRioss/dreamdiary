package com.example.dreamerdiary.data

import android.content.Context

class PinStorage(context: Context) {
    private val prefs = context.getSharedPreferences("dreamer_prefs", Context.MODE_PRIVATE)

    fun getPin(): String? = prefs.getString("pin", null)
    fun hasPin(): Boolean = !prefs.getString("pin", null).isNullOrEmpty()
    fun setPin(pin: String) = prefs.edit().putString("pin", pin).apply()
    fun clearPin() = prefs.edit().remove("pin").apply()
}
