package app.neonwire.launcher

import android.content.Context
import android.provider.Settings
import androidx.compose.runtime.compositionLocalOf

/** True quando as telas devem usar menos movimento (glitch, giros, pulsos e efeitos em tela cheia). */
val LocalReduceFx = compositionLocalOf { false }

object Motion {
    /**
     * Menos movimento quando o usuário ligou "Reduzir efeitos" no app ou desligou as animações do Android
     * (Configurações > Acessibilidade > Remover animações).
     */
    fun reduced(ctx: Context, pref: Boolean): Boolean {
        if (pref) return true
        return try {
            Settings.Global.getFloat(ctx.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
        } catch (e: Exception) {
            false
        }
    }
}
