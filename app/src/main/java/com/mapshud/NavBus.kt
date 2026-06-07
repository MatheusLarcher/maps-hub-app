package com.mapshud

import android.graphics.Bitmap

/** Informacao de navegacao extraida da notificacao do Google Maps. */
data class NavInfo(
    val arrow: Bitmap?,      // a setinha (icone da manobra)
    val distance: String?,   // ex.: "300 m"
    val instruction: String, // ex.: "Vire a direita na Rua X"
    val secondary: String    // texto auxiliar (rua/ETA)
)

/**
 * Canal simples em memoria entre o servico que le as notificacoes e a tela.
 * Ambos rodam no mesmo processo, entao um objeto estatico basta.
 */
object NavBus {
    @Volatile
    var last: NavInfo? = null
        private set

    private var listener: ((NavInfo?) -> Unit)? = null

    fun setListener(l: ((NavInfo?) -> Unit)?) {
        listener = l
        l?.invoke(last)
    }

    fun update(info: NavInfo) {
        last = info
        listener?.invoke(info)
    }

    fun clear() {
        last = null
        listener?.invoke(null)
    }
}
