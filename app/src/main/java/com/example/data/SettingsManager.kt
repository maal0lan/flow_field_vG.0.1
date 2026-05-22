package com.example.data

import android.content.Context
import android.graphics.Color

class SettingsManager(context: Context) {
    private val prefs = context.getSharedPreferences("retro_focus_settings", Context.MODE_PRIVATE)

    companion object {
        const val PREF_DARK_MODE = "is_dark_mode"
        const val PREF_THEME_ACCENT = "theme_accent"
        const val PREF_FOCUS_MINS = "focus_mins"
        const val PREF_BREAK_MINS = "break_mins"
        const val PREF_AUTO_SWITCH = "auto_switch"
        const val PREF_SOUND = "sound_enabled"
        const val PREF_CHIPTUNE = "chiptune_enabled"
        const val PREF_FONT_STYLE = "font_style"
        const val PREF_BG_COLOR = "bg_color"
        const val PREF_PANEL_COLOR = "panel_color"
        const val PREF_SCREENSAVER_TIMEOUT = "screensaver_timeout"
        const val PREF_MCP_ENABLED = "mcp_enabled"

        // Preset theme hexes
        const val ACCENT_NEON_BLUE = "#00F0FF"   // Cyan Blue
        const val ACCENT_NEON_YELLOW = "#FFFF00" // Neon Yellow
        const val ACCENT_HOT_PINK = "#FF00FF"    // Hot Pink
        const val ACCENT_CYBER_GREEN = "#39FF14" // Matrix Green
    }

    var isDarkMode: Boolean
        get() = prefs.getBoolean(PREF_DARK_MODE, true)
        set(value) = prefs.edit().putBoolean(PREF_DARK_MODE, value).apply()

    var themeAccentHex: String
        get() = prefs.getString(PREF_THEME_ACCENT, ACCENT_NEON_BLUE) ?: ACCENT_NEON_BLUE
        set(value) = prefs.edit().putString(PREF_THEME_ACCENT, value).apply()

    var customBgColorHex: String
        get() = prefs.getString(PREF_BG_COLOR, "#050505") ?: "#050505"
        set(value) = prefs.edit().putString(PREF_BG_COLOR, value).apply()

    var customPanelColorHex: String
        get() = prefs.getString(PREF_PANEL_COLOR, "#111111") ?: "#111111"
        set(value) = prefs.edit().putString(PREF_PANEL_COLOR, value).apply()

    var fontStyle: String
        get() = prefs.getString(PREF_FONT_STYLE, "PixelGrid") ?: "PixelGrid"
        set(value) = prefs.edit().putString(PREF_FONT_STYLE, value).apply()

    var focusMinutes: Int
        get() = prefs.getInt(PREF_FOCUS_MINS, 25)
        set(value) = prefs.edit().putInt(PREF_FOCUS_MINS, value).apply()

    var breakMinutes: Int
        get() = prefs.getInt(PREF_BREAK_MINS, 5)
        set(value) = prefs.edit().putInt(PREF_BREAK_MINS, value).apply()

    var isAutoSwitch: Boolean
        get() = prefs.getBoolean(PREF_AUTO_SWITCH, true)
        set(value) = prefs.edit().putBoolean(PREF_AUTO_SWITCH, value).apply()

    var isSoundEnabled: Boolean
        get() = prefs.getBoolean(PREF_SOUND, true)
        set(value) = prefs.edit().putBoolean(PREF_SOUND, value).apply()

    var isChiptuneEnabled: Boolean
        get() = prefs.getBoolean(PREF_CHIPTUNE, false)
        set(value) = prefs.edit().putBoolean(PREF_CHIPTUNE, value).apply()

    var screensaverTimeoutSeconds: Int
        get() = prefs.getInt(PREF_SCREENSAVER_TIMEOUT, 60) // Default to 60 seconds of idle for demo, configurable to 10 mins (600s)
        set(value) = prefs.edit().putInt(PREF_SCREENSAVER_TIMEOUT, value).apply()

    var isMcpEnabled: Boolean
        get() = prefs.getBoolean(PREF_MCP_ENABLED, true)
        set(value) = prefs.edit().putBoolean(PREF_MCP_ENABLED, value).apply()

    var gifUri: String?
        get() = prefs.getString("gif_uri", null)
        set(value) = prefs.edit().putString("gif_uri", value).apply()

    var birthYear: Int
        get() = prefs.getInt("birth_year", 2000)
        set(value) = prefs.edit().putInt("birth_year", value).apply()

    var birthMonth: Int
        get() = prefs.getInt("birth_month", 1)
        set(value) = prefs.edit().putInt("birth_month", value).apply()

    var birthDay: Int
        get() = prefs.getInt("birth_day", 1)
        set(value) = prefs.edit().putInt("birth_day", value).apply()

    var focusSecondsAccumulated: Int
        get() = prefs.getInt("focus_seconds_accumulated", 0)
        set(value) = prefs.edit().putInt("focus_seconds_accumulated", value).apply()
}
