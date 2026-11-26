package de.example.simplebrowser

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity

class IntroActivity : AppCompatActivity() {

    private val prefs by lazy { getSharedPreferences("settings", MODE_PRIVATE) }
    private val admin by lazy { ComponentName(this, AdminReceiver::class.java) }

    // Egal ob erteilt oder abgelehnt: danach geht es zum Browser.
    private val adminLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { finishIntro() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (prefs.getBoolean("intro_done", false)) {
            openBrowser()
            return
        }
        setContentView(R.layout.activity_intro)

        findViewById<Button>(R.id.btnAdmin).setOnClickListener {
            adminLauncher.launch(
                Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
                    putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, admin)
                    putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION, getString(R.string.admin_reason))
                }
            )
        }
        findViewById<Button>(R.id.btnSkip).setOnClickListener { finishIntro() }
    }

    private fun finishIntro() {
        prefs.edit().putBoolean("intro_done", true).apply()
        openBrowser()
    }

    private fun openBrowser() {
        startActivity(Intent(this, BrowserActivity::class.java))
        finish()
    }
}
