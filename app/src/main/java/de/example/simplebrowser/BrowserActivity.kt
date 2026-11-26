package de.example.simplebrowser

import android.annotation.SuppressLint
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.BaseAdapter
import android.widget.EditText
import android.widget.GridView
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.webkit.WebSettingsCompat
import androidx.webkit.WebViewFeature
import java.io.ByteArrayInputStream

class BrowserActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private lateinit var urlBar: EditText
    private lateinit var progress: ProgressBar
    private lateinit var speedDial: GridView
    private lateinit var defaultUserAgent: String

    private var showingHome = true
    @Volatile private var blockAds = true

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_browser)

        webView = findViewById(R.id.webView)
        urlBar = findViewById(R.id.urlBar)
        progress = findViewById(R.id.progress)
        speedDial = findViewById(R.id.speedDial)

        defaultUserAgent = webView.settings.userAgentString
        webView.settings.domStorageEnabled = true

        webView.webViewClient = object : WebViewClient() {
            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                urlBar.setText(url)
                progress.visibility = View.VISIBLE
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                progress.visibility = View.GONE
            }

            override fun shouldOverrideUrlLoading(
                view: WebView?, request: WebResourceRequest?
            ): Boolean {
                val uri = request?.url ?: return false
                if (uri.scheme == "http" || uri.scheme == "https") return false
                try {
                    startActivity(Intent(Intent.ACTION_VIEW, uri))
                } catch (e: Exception) {
                    // keine App dafür installiert
                }
                return true
            }

            override fun shouldInterceptRequest(
                view: WebView?, request: WebResourceRequest?
            ): WebResourceResponse? {
                if (blockAds) {
                    val host = request?.url?.host.orEmpty()
                    if (AD_HOSTS.any { host == it || host.endsWith(".$it") }) {
                        return WebResourceResponse(
                            "text/plain", "utf-8", ByteArrayInputStream(ByteArray(0))
                        )
                    }
                }
                return null
            }
        }
        webView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                progress.progress = newProgress
            }
        }

        urlBar.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_GO) {
                load(urlBar.text.toString())
                true
            } else false
        }
        findViewById<View>(R.id.btnHome).setOnClickListener { showSpeedDial() }
        findViewById<View>(R.id.btnMenu).setOnClickListener { showMenu(it) }

        speedDial.setOnItemClickListener { _, _, pos, _ ->
            load((speedDial.adapter.getItem(pos) as Bookmark).url)
        }
        speedDial.setOnItemLongClickListener { _, _, pos, _ ->
            val b = speedDial.adapter.getItem(pos) as Bookmark
            AlertDialog.Builder(this)
                .setTitle(b.title)
                .setMessage("Lesezeichen entfernen?")
                .setPositiveButton("Entfernen") { _, _ ->
                    Bookmarks.remove(this, b.url)
                    fillSpeedDial()
                }
                .setNegativeButton("Abbrechen", null)
                .show()
            true
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                when {
                    !showingHome && webView.canGoBack() -> webView.goBack()
                    !showingHome -> showSpeedDial()
                    else -> {
                        isEnabled = false
                        onBackPressedDispatcher.onBackPressed()
                    }
                }
            }
        })

        applyPrefs()
        val external = intent?.data?.toString()
        if (external != null) load(external) else openHomepage()
    }

    override fun onResume() {
        super.onResume()
        applyPrefs() // übernimmt Änderungen aus den Einstellungen
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun applyPrefs() {
        val p = Prefs.sp(this)
        val s = webView.settings
        s.javaScriptEnabled = p.getBoolean("javascript", true)
        s.textZoom = p.getString("text_zoom", "100")?.toIntOrNull() ?: 100

        val desktop = p.getBoolean("desktop_mode", false)
        s.userAgentString = if (desktop) DESKTOP_UA else defaultUserAgent
        s.useWideViewPort = desktop
        s.loadWithOverviewMode = desktop

        if (WebViewFeature.isFeatureSupported(WebViewFeature.ALGORITHMIC_DARKENING)) {
            WebSettingsCompat.setAlgorithmicDarkeningAllowed(s, p.getBoolean("dark_pages", false))
        }
        blockAds = p.getBoolean("block_ads", true)

        val accent = Prefs.accent(this)
        progress.progressTintList = ColorStateList.valueOf(accent)
        findViewById<View>(R.id.accentLine).setBackgroundColor(accent)
        if (showingHome) fillSpeedDial()
    }

    private fun openHomepage() {
        val hp = Prefs.sp(this).getString("homepage", "")?.trim().orEmpty()
        if (hp.isEmpty()) showSpeedDial() else load(hp)
    }

    private fun load(input: String) {
        val t = input.trim()
        if (t.isEmpty()) return
        val url = when {
            t.startsWith("https://") -> t
            t.startsWith("http://") -> "https://" + t.removePrefix("http://")
            t.contains(".") && !t.contains(" ") -> "https://$t"
            else -> Prefs.searchUrl(this, t)
        }
        showingHome = false
        speedDial.visibility = View.GONE
        webView.visibility = View.VISIBLE
        webView.loadUrl(url)
    }

    private fun showSpeedDial() {
        showingHome = true
        webView.visibility = View.GONE
        speedDial.visibility = View.VISIBLE
        urlBar.setText("")
        progress.visibility = View.GONE
        fillSpeedDial()
    }

    private fun fillSpeedDial() {
        speedDial.adapter = DialAdapter(Bookmarks.list(this))
    }

    private fun showMenu(anchor: View) {
        val desktop = Prefs.sp(this).getBoolean("desktop_mode", false)
        val menu = PopupMenu(this, anchor)
        menu.menu.add(0, 1, 0, "Lesezeichen hinzufügen")
        menu.menu.add(0, 2, 1, "Desktop-Seite").apply {
            isCheckable = true
            isChecked = desktop
        }
        menu.menu.add(0, 3, 2, "Seite teilen")
        menu.menu.add(0, 4, 3, "Einstellungen")
        menu.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                1 -> addBookmark()
                2 -> {
                    Prefs.sp(this).edit().putBoolean("desktop_mode", !desktop).apply()
                    applyPrefs()
                    if (!showingHome) webView.reload()
                }
                3 -> sharePage()
                4 -> startActivity(Intent(this, SettingsActivity::class.java))
            }
            true
        }
        menu.show()
    }

    private fun addBookmark() {
        val url = webView.url
        if (showingHome || url == null) {
            Toast.makeText(this, "Öffne zuerst eine Seite", Toast.LENGTH_SHORT).show()
            return
        }
        Bookmarks.add(this, Bookmark(webView.title?.takeIf { it.isNotBlank() } ?: url, url))
        Toast.makeText(this, "Zum Schnellzugriff hinzugefügt", Toast.LENGTH_SHORT).show()
    }

    private fun sharePage() {
        val url = webView.url ?: return
        startActivity(
            Intent.createChooser(
                Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, url)
                }, null
            )
        )
    }

    /** Kacheln für den Schnellzugriff (Speed Dial). */
    private inner class DialAdapter(val items: List<Bookmark>) : BaseAdapter() {
        override fun getCount() = items.size
        override fun getItem(position: Int): Any = items[position]
        override fun getItemId(position: Int) = position.toLong()

        override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
            val b = items[position]
            val d = resources.displayMetrics.density
            val ctx = this@BrowserActivity

            val tile = TextView(ctx).apply {
                text = b.title.firstOrNull()?.uppercase() ?: "?"
                textSize = 26f
                setTextColor(Color.WHITE)
                gravity = Gravity.CENTER
                background = GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE
                    cornerRadius = 18 * d
                    setColor(Prefs.accent(ctx))
                }
                layoutParams = LinearLayout.LayoutParams((64 * d).toInt(), (64 * d).toInt())
            }
            val label = TextView(ctx).apply {
                text = b.title
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
                gravity = Gravity.CENTER
                setPadding(0, (6 * d).toInt(), 0, 0)
            }
            return LinearLayout(ctx).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER_HORIZONTAL
                setPadding((8 * d).toInt(), (12 * d).toInt(), (8 * d).toInt(), (12 * d).toInt())
                addView(tile)
                addView(label)
            }
        }
    }

    companion object {
        private const val DESKTOP_UA =
            "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) " +
                "Chrome/120.0.0.0 Safari/537.36"

        private val AD_HOSTS = listOf(
            "doubleclick.net", "googlesyndication.com", "googleadservices.com",
            "google-analytics.com", "adnxs.com", "taboola.com", "outbrain.com", "criteo.com"
        )
    }
}
