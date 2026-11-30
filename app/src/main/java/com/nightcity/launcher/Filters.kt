package com.nightcity.launcher

import android.content.Context
import androidx.compose.ui.graphics.toArgb

/** Cor (ARGB, sem transparência) e opacidade (0..1) da cobertura desenhada por cima de tudo. */
class FilterSpec(val color: Int, val alpha: Float)

/**
 * Cobertura que o modo atual precisa, ou null quando não precisa de nenhuma.
 *  - pal:   cor de destaque da paleta
 *  - amber: laranja quente (descanso para os olhos)
 *  - dim:   escurece a tela
 */
@Suppress("UNUSED_PARAMETER")
fun filterSpec(ctx: Context, prefs: Prefs): FilterSpec? {
    val level = prefs.filterLevel.coerceIn(0, 100) / 100f
    return when (prefs.filterMode) {
        "pal" -> FilterSpec(prefs.currentPalette().y.toArgb() or 0xFF000000.toInt(), level * 0.40f)
        "amber" -> FilterSpec(0xFFFF9A1F.toInt(), level * 0.45f)
        "dim" -> FilterSpec(0xFF000000.toInt(), level * 0.60f)
        else -> null
    }
}
