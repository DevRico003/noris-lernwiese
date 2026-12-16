package de.nori.lernwiese.data

import android.content.Context

class SettingsStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("nori_settings", Context.MODE_PRIVATE)

    val parentPin: String get() = prefs.getString("parent_pin", DEFAULT_PIN) ?: DEFAULT_PIN
    val pinChanged: Boolean get() = prefs.getBoolean("pin_changed", false)
    val timeLimitEnabled: Boolean get() = prefs.getBoolean("time_limit_enabled", false)
    val timeLimitMinutes: Int get() = prefs.getInt("time_limit_minutes", 15)

    fun setParentPin(pin: String) {
        prefs.edit().putString("parent_pin", pin).putBoolean("pin_changed", true).apply()
    }

    fun setTimeLimitEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("time_limit_enabled", enabled).apply()
    }

    fun setTimeLimitMinutes(minutes: Int) {
        prefs.edit().putInt("time_limit_minutes", minutes.coerceIn(5, 30)).apply()
    }

    companion object {
        const val DEFAULT_PIN = "2468"
    }
}
