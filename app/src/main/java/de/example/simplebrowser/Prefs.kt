package de.example.simplebrowser

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Color
import android.net.Uri
import androidx.appcompat.app.AppCompatDelegate
import androidx.preference.PreferenceManager

object Prefs {
    const val DEFAULT_ENGINE = "https://duckduckgo.com/?q=%s"
    private const val DEFAULT_ACCENT = "#FF6B00"

    fun sp(c: Context): SharedPreferences = PreferenceManager.getDefaultSharedPreferences(c)

    fun accent(c: Context): Int = try {
        Color.parseColor(sp(c).getString("accent", DEFAULT_ACCENT))
    } catch (e: IllegalArgumentException) {
        Color.parseColor(DEFAULT_ACCENT)
    }

    /** Baut die Such-URL aus der gewählten Suchmaschine. */
    fun searchUrl(c: Context, query: String): String {
        val p = sp(c)
        var template = p.getString("search_engine", DEFAULT_ENGINE) ?: DEFAULT_ENGINE
        if (template == "custom") {
            template = p.getString("custom_search", "")?.trim().orEmpty()
        }
        if (!template.startsWith("https://") || !template.contains("%s")) {
            template = DEFAULT_ENGINE
        }
        return template.replace("%s", Uri.encode(query))
    }

    fun applyTheme(c: Context) {
        val mode = when (sp(c).getString("theme", "system")) {
            "light" -> AppCompatDelegate.MODE_NIGHT_NO
            "dark" -> AppCompatDelegate.MODE_NIGHT_YES
            else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        }
        AppCompatDelegate.setDefaultNightMode(mode)
    }
}
