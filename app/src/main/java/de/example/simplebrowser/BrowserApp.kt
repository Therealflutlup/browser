package de.example.simplebrowser

import android.app.Application

class BrowserApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Prefs.applyTheme(this)
    }
}
