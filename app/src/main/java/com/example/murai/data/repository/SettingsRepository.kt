package com.example.murai.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.murai.data.model.SettingsData

/**
 * Repository for persisting and retrieving user preferences.
 */
class SettingsRepository(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("murai_prefs", Context.MODE_PRIVATE)

    fun getSettings(): SettingsData {
        val isDark = prefs.getBoolean("is_dark_mode", false)
        val hwAccel = prefs.getBoolean("enable_hw_acceleration", true)

        return SettingsData(
            isDarkMode = isDark,
            enableHardwareAcceleration = hwAccel
        )
    }

    fun saveSettings(settings: SettingsData) {
        prefs.edit().apply {
            putBoolean("is_dark_mode", settings.isDarkMode)
            putBoolean("enable_hw_acceleration", settings.enableHardwareAcceleration)
            apply()
        }
    }
}
