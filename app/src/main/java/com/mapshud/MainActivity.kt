package com.mapshud

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var root: View
    private lateinit var arrow: ImageView
    private lateinit var distance: TextView
    private lateinit var instruction: TextView
    private lateinit var status: TextView
    private lateinit var grant: Button
    private lateinit var prefs: SharedPreferences
    private var hudMode = false
    private val mainHandler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        // Mantem a tela ligada durante a navegacao.
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        root = findViewById(R.id.root)
        arrow = findViewById(R.id.arrow)
        distance = findViewById(R.id.distance)
        instruction = findViewById(R.id.instruction)
        status = findViewById(R.id.status)
        grant = findViewById(R.id.grant)

        grant.setOnClickListener {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        }

        // Toque na tela liga/desliga o modo HUD (espelha p/ refletir no vidro).
        prefs = getSharedPreferences("mapshud", Context.MODE_PRIVATE)
        hudMode = prefs.getBoolean("hud", false)
        applyHud()
        root.setOnClickListener { toggleHud() }
    }

    private fun toggleHud() {
        hudMode = !hudMode
        prefs.edit().putBoolean("hud", hudMode).apply()
        applyHud()
        Toast.makeText(
            this,
            if (hudMode) R.string.hud_on else R.string.hud_off,
            Toast.LENGTH_SHORT
        ).show()
    }

    /** Modo HUD espelha o conteudo na horizontal para ler certo no reflexo do vidro. */
    private fun applyHud() {
        root.scaleX = if (hudMode) -1f else 1f
    }

    override fun onResume() {
        super.onResume()
        hideSystemBars()
        updateAccessState()
        NavBus.setListener { info -> mainHandler.post { render(info) } }
    }

    override fun onPause() {
        super.onPause()
        NavBus.setListener(null)
    }

    private fun render(info: NavInfo?) {
        if (info == null) {
            arrow.setImageDrawable(null)
            distance.text = ""
            instruction.text = ""
            if (hasNotificationAccess()) {
                status.visibility = View.VISIBLE
                status.text = getString(R.string.waiting)
            }
            return
        }
        status.visibility = View.GONE
        if (info.arrow != null) arrow.setImageBitmap(info.arrow) else arrow.setImageDrawable(null)
        distance.text = info.distance ?: ""
        instruction.text = info.instruction
    }

    private fun updateAccessState() {
        if (hasNotificationAccess()) {
            grant.visibility = View.GONE
            if (NavBus.last == null) {
                status.visibility = View.VISIBLE
                status.text = getString(R.string.waiting)
            }
        } else {
            grant.visibility = View.VISIBLE
            status.visibility = View.VISIBLE
            status.text = getString(R.string.need_access)
            arrow.setImageDrawable(null)
            distance.text = ""
            instruction.text = ""
        }
    }

    private fun hasNotificationAccess(): Boolean {
        val flat = Settings.Secure.getString(contentResolver, "enabled_notification_listeners")
        return !flat.isNullOrEmpty() && flat.contains(packageName)
    }

    @Suppress("DEPRECATION")
    private fun hideSystemBars() {
        window.decorView.systemUiVisibility = (
            View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
            )
    }
}
