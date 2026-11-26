package de.example.simplebrowser

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class Bookmark(val title: String, val url: String)

/** Lesezeichen = Schnellzugriff-Kacheln auf der Startseite. */
object Bookmarks {
    private const val KEY = "bookmarks"

    private val defaults = listOf(
        Bookmark("Wikipedia", "https://de.wikipedia.org"),
        Bookmark("GitHub", "https://github.com"),
        Bookmark("OpenStreetMap", "https://www.openstreetmap.org"),
        Bookmark("YouTube", "https://www.youtube.com")
    )

    fun list(c: Context): MutableList<Bookmark> {
        val raw = Prefs.sp(c).getString(KEY, null) ?: return defaults.toMutableList()
        return try {
            val arr = JSONArray(raw)
            MutableList(arr.length()) {
                val o = arr.getJSONObject(it)
                Bookmark(o.getString("t"), o.getString("u"))
            }
        } catch (e: Exception) {
            defaults.toMutableList()
        }
    }

    private fun save(c: Context, items: List<Bookmark>) {
        val arr = JSONArray()
        items.forEach { arr.put(JSONObject().put("t", it.title).put("u", it.url)) }
        Prefs.sp(c).edit().putString(KEY, arr.toString()).apply()
    }

    fun add(c: Context, b: Bookmark) {
        val l = list(c)
        if (l.none { it.url == b.url }) {
            l.add(b)
            save(c, l)
        }
    }

    fun remove(c: Context, url: String) {
        save(c, list(c).filter { it.url != url })
    }
}
