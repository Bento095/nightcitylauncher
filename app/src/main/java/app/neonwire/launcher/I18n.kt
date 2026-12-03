package app.neonwire.launcher

import android.app.Application
import android.content.Context
import android.content.res.Configuration
import androidx.annotation.StringRes
import java.util.Locale

/** Application: inicia o resolvedor de idioma antes de qualquer tela ou serviço. */
class NwApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Loc.init(this)
        // Por que o processo morreu da última vez (se foi o sistema ou o usuário) e quando ele voltou.
        ServiceLog.recordExits(this)
        ServiceLog.add(this, "APP: processo iniciado")
    }
}

/**
 * Idioma do app. Preferência "lang":
 *  - "auto": segue o sistema (os recursos escolhem português se o sistema for português; qualquer outro idioma cai no inglês);
 *  - "pt" ou "en": força o idioma escolhido, sem depender do sistema.
 */
object Loc {
    private lateinit var app: Context
    private lateinit var prefs: Prefs
    private var cached: Pair<String, Context>? = null

    fun init(a: Context) {
        app = a.applicationContext
        prefs = Prefs(app)
    }

    /** Descarta o contexto em cache depois de trocar o idioma. */
    fun refresh() {
        cached = null
    }

    fun lang(): String = prefs.lang

    private fun ctx(): Context {
        val l = prefs.lang
        if (l != "pt" && l != "en") return app
        cached?.let { if (it.first == l) return it.second }
        val cfg = Configuration(app.resources.configuration)
        cfg.setLocale(Locale.forLanguageTag(l))
        val c = app.createConfigurationContext(cfg)
        cached = l to c
        return c
    }

    fun get(@StringRes id: Int, args: Array<out Any>): String =
        if (args.isEmpty()) ctx().getString(id) else ctx().getString(id, *args)
}

/** Texto traduzido no idioma atual do app; vale em qualquer lugar (telas, serviços, Canvas). */
fun tr(@StringRes id: Int, vararg args: Any): String = Loc.get(id, args)
