package com.mapshud

import android.app.Notification
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import java.util.regex.Pattern

/**
 * Le as notificacoes do Google Maps durante a navegacao e repassa a
 * setinha da manobra + a distancia + a instrucao para a tela (NavBus).
 */
class MapsNotificationListener : NotificationListenerService() {

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (sbn == null || sbn.packageName != MAPS_PKG) return
        val n = sbn.notification ?: return
        val extras = n.extras

        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim()
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.trim()
        val sub = extras.getCharSequence(Notification.EXTRA_SUB_TEXT)?.toString()?.trim()
        val big = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()?.trim()

        val combined = listOfNotNull(title, text, sub, big).joinToString("  ")
        val distance = extractDistance(combined)

        // O Google Maps coloca a setinha da manobra no icone pequeno da notificacao.
        var arrow: Bitmap? = loadIcon(n.smallIcon?.loadDrawable(this))
        if (arrow == null) arrow = loadIcon(n.getLargeIcon()?.loadDrawable(this))

        // A instrucao costuma estar no titulo (ex.: "Vire a direita").
        val instruction = pickInstruction(title, text, distance)
        val secondary = listOfNotNull(text, sub).firstOrNull { it != distance } ?: ""

        NavBus.update(NavInfo(arrow, distance, instruction, secondary))
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        if (sbn?.packageName == MAPS_PKG) NavBus.clear()
    }

    private fun pickInstruction(title: String?, text: String?, distance: String?): String {
        // Prefere o texto que NAO e so a distancia.
        val candidates = listOf(title, text)
        for (c in candidates) {
            if (!c.isNullOrBlank() && c != distance) return c
        }
        return title ?: text ?: ""
    }

    private fun extractDistance(s: String): String? {
        val m = DISTANCE.matcher(s)
        return if (m.find()) m.group(0)?.trim() else null
    }

    private fun loadIcon(drawable: Drawable?): Bitmap? {
        if (drawable == null) return null
        if (drawable is BitmapDrawable && drawable.bitmap != null) return drawable.bitmap
        val w = if (drawable.intrinsicWidth > 0) drawable.intrinsicWidth else 96
        val h = if (drawable.intrinsicHeight > 0) drawable.intrinsicHeight else 96
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bmp
    }

    companion object {
        private const val MAPS_PKG = "com.google.android.apps.maps"

        // Captura "300 m", "1,2 km", "500 ft", etc.
        private val DISTANCE: Pattern =
            Pattern.compile("(\\d+([\\.,]\\d+)?)\\s?(km|m|mi|ft|yd)\\b", Pattern.CASE_INSENSITIVE)
    }
}
