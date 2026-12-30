package com.poranstudio.porancalc.data

import android.content.Context
import android.content.SharedPreferences
import com.poranstudio.porancalc.engine.AngleMode

enum class CalcMode { STANDARD, SCIENTIFIC }

class PreferencesManager(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var isDarkTheme: Boolean
        get() = prefs.getBoolean(KEY_DARK_THEME, true)
        set(value) = prefs.edit().putBoolean(KEY_DARK_THEME, value).apply()

    var angleMode: AngleMode
        get() = if (prefs.getString(KEY_ANGLE_MODE, AngleMode.DEG.name) == AngleMode.RAD.name) {
            AngleMode.RAD
        } else {
            AngleMode.DEG
        }
        set(value) = prefs.edit().putString(KEY_ANGLE_MODE, value.name).apply()

    var scientificNotation: Boolean
        get() = prefs.getBoolean(KEY_SCI_NOTATION, false)
        set(value) = prefs.edit().putBoolean(KEY_SCI_NOTATION, value).apply()

    var hapticsEnabled: Boolean
        get() = prefs.getBoolean(KEY_HAPTICS, true)
        set(value) = prefs.edit().putBoolean(KEY_HAPTICS, value).apply()

    var calcMode: CalcMode
        get() = if (prefs.getString(KEY_CALC_MODE, CalcMode.STANDARD.name) == CalcMode.SCIENTIFIC.name) {
            CalcMode.SCIENTIFIC
        } else {
            CalcMode.STANDARD
        }
        set(value) = prefs.edit().putString(KEY_CALC_MODE, value.name).apply()

    companion object {
        private const val PREFS_NAME = "poran_calc_prefs"
        private const val KEY_DARK_THEME = "is_dark_theme"
        private const val KEY_ANGLE_MODE = "angle_mode"
        private const val KEY_SCI_NOTATION = "scientific_notation"
        private const val KEY_HAPTICS = "haptics_enabled"
        private const val KEY_CALC_MODE = "calc_mode"
    }
}
