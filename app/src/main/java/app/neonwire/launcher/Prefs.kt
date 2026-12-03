package app.neonwire.launcher

import android.content.Context
import android.content.SharedPreferences

/** Configurações guardadas no aparelho. Também é lido pelo serviço de acessibilidade. */
class Prefs(ctx: Context) {
    val sp: SharedPreferences =
        ctx.applicationContext.getSharedPreferences("nc", Context.MODE_PRIVATE)

    /** "b" = inferior, "l" = esquerda, "r" = direita */
    var navPos: String
        get() = sp.getString("navPos", "b") ?: "b"
        set(v) { sp.edit().putString("navPos", v).apply() }

    /** Versão das telas iniciais já concluídas ou puladas (0 = ainda não viu). */
    var onboardingDone: Int
        get() = sp.getInt("onboardingDone", 0)
        set(v) { sp.edit().putInt("onboardingDone", v).apply() }

    /** True depois que o usuário aceitou o aviso de divulgação do serviço de acessibilidade. */
    var a11yConsent: Boolean
        get() = sp.getBoolean("a11yConsent", false)
        set(v) { sp.edit().putBoolean("a11yConsent", v).apply() }

    /** "Reduzir efeitos": desliga glitch, animações giratórias e o efeito de notificação em tela cheia. */
    var reduceFx: Boolean
        get() = sp.getBoolean("reduceFx", false)
        set(v) { sp.edit().putBoolean("reduceFx", v).apply() }

    /** Registro curto de eventos dos serviços (para diagnosticar paradas); uma linha por evento. */
    var svcLog: String
        get() = sp.getString("svcLog", "") ?: ""
        set(v) { sp.edit().putString("svcLog", v).apply() }

    /** Carimbo da última saída de processo já registrada (evita repetir linhas). */
    var exitSeenTs: Long
        get() = sp.getLong("exitSeenTs", 0L)
        set(v) { sp.edit().putLong("exitSeenTs", v).apply() }

    /** Pasta do vault do Obsidian escolhida no seletor de pastas (URI); vazio = nenhuma. */
    var vaultTree: String
        get() = sp.getString("vaultTree", "") ?: ""
        set(v) { sp.edit().putString("vaultTree", v).apply() }

    /** Idioma do app: "auto" (segue o sistema), "pt" ou "en". */
    var lang: String
        get() = sp.getString("lang", "auto") ?: "auto"
        set(v) { sp.edit().putString("lang", v).apply() }

    /** Atalho de recentes: "auto" (lado oposto à barra; barra embaixo = esquerda), "l", "r" ou "off". */
    var recSide: String
        get() = sp.getString("recSide", "auto") ?: "auto"
        set(v) { sp.edit().putString("recSide", v).apply() }

    /** Estilo da janela de recentes: 0 = cascata, 1 = dial. */
    var recStyle: Int
        get() {
            // Converte uma única vez os índices antigos: leque/cascata -> cascata; dial -> dial.
            if (!sp.getBoolean("recStyleMigratedV2", false)) {
                val oldStyle = sp.getInt("recStyle", 0)
                val migratedStyle = if (oldStyle == 2) 1 else 0
                sp.edit()
                    .putInt("recStyle", migratedStyle)
                    .putBoolean("recStyleMigratedV2", true)
                    .apply()
                return migratedStyle
            }
            return sp.getInt("recStyle", 0).coerceIn(0, 1)
        }
        set(v) {
            sp.edit()
                .putInt("recStyle", v.coerceIn(0, 1))
                .putBoolean("recStyleMigratedV2", true)
                .apply()
        }

    var palKey: String
        get() = sp.getString("palKey", "night") ?: "night"
        set(v) { sp.edit().putString("palKey", v).apply() }

    var guide: Boolean
        get() = sp.getBoolean("guide", true)
        set(v) { sp.edit().putBoolean("guide", v).apply() }

    /** "mono" = monograma, "real" = ícone do app */
    var iconMode: String
        get() = sp.getString("iconMode", "mono") ?: "mono"
        set(v) { sp.edit().putString("iconMode", v).apply() }

    /** Afastamento da faixa de gesto em relação à borda, em dp. */
    var edgeInset: Int
        get() = sp.getInt("edgeInset", 16)
        set(v) { sp.edit().putInt("edgeInset", v).apply() }

    var lat: String
        get() = sp.getString("lat", "") ?: ""
        set(v) { sp.edit().putString("lat", v).apply() }

    var lon: String
        get() = sp.getString("lon", "") ?: ""
        set(v) { sp.edit().putString("lon", v).apply() }

    fun dock(): List<String?> {
        val raw = sp.getString("dock", "") ?: ""
        val parts = raw.split(",")
        return List(4) { i -> parts.getOrNull(i)?.takeIf { it.isNotBlank() } }
    }

    fun saveDock(list: List<String?>) {
        sp.edit().putString("dock", list.joinToString(",") { it ?: "" }).apply()
    }

    /** Pares (pacote, instante do último uso em ms). */
    fun recents(): List<Pair<String, Long>> {
        val raw = sp.getString("recents", "") ?: ""
        if (raw.isBlank()) return emptyList()
        return raw.split(";").mapNotNull {
            val p = it.split("|")
            val t = p.getOrNull(1)?.toLongOrNull()
            if (p.size == 2 && t != null) p[0] to t else null
        }
    }

    fun saveRecents(list: List<Pair<String, Long>>) {
        sp.edit().putString("recents", list.joinToString(";") { "${it.first}|${it.second}" }).apply()
    }

    // --- DAEMONS: até DAEMON_SLOTS apps fixados (slot vazio = null)
    fun daemons(): List<String?> {
        val raw = sp.getString("nc_daemons", "") ?: ""
        val parts = raw.split(",")
        return List(DAEMON_SLOTS) { i -> parts.getOrNull(i)?.takeIf { it.isNotBlank() } }
    }

    fun saveDaemons(list: List<String?>) {
        sp.edit().putString("nc_daemons", list.joinToString(",") { it ?: "" }).apply()
    }

    // --- notificações e filtros
    /** "compact" | "detail" | "hidden" */
    var notifStyle: String
        get() = sp.getString("notifStyle", "detail") ?: "detail"
        set(v) { sp.edit().putString("notifStyle", v).apply() }

    var notifMax: Int
        get() = sp.getInt("notifMax", 5)
        set(v) { sp.edit().putInt("notifMax", v).apply() }

    /** "off" | "pal" | "amber" | "dim" (o antigo "mono" foi removido e vira "off") */
    var filterMode: String
        get() = (sp.getString("filterMode", "off") ?: "off").let { if (it == "mono") "off" else it }
        set(v) { sp.edit().putString("filterMode", v).apply() }

    var filterLevel: Int
        get() = sp.getInt("filterLevel", 40)
        set(v) { sp.edit().putInt("filterLevel", v).apply() }

    // --- efeito de notificação (OLED)
    /** "off" | "glitch" | "crt" | "matrix" */
    var fxMode: String
        get() = sp.getString("fxMode", "off") ?: "off"
        set(v) { sp.edit().putString("fxMode", v).apply() }

    var fxSecs: Int
        get() = sp.getInt("fxSecs", 4)
        set(v) { sp.edit().putInt("fxSecs", v).apply() }

    /** Acender a tela apagada para mostrar o efeito (e apagar de novo depois). */
    var fxWake: Boolean
        get() = sp.getBoolean("fxWake", false)
        set(v) { sp.edit().putBoolean("fxWake", v).apply() }

    /** Mostrar o efeito por cima dos apps quando a tela está ligada. */
    var fxOver: Boolean
        get() = sp.getBoolean("fxOver", true)
        set(v) { sp.edit().putBoolean("fxOver", v).apply() }

    /** Onde aplicar o papel de parede do tema: "lock" (bloqueio), "both" (bloqueio + início) ou "off". */
    var wpTarget: String
        get() = sp.getString("wpTarget", "off") ?: "off"
        set(v) { sp.edit().putString("wpTarget", v).apply() }

    /** Animação de progressão do player: 0 = cassete, 1 = CD, 2 = futurista. */
    var playerStyle: Int
        get() = sp.getInt("playerStyle", 0).coerceIn(0, PLAYER_STYLE_COUNT - 1)
        set(v) { sp.edit().putInt("playerStyle", v).apply() }

    /** Player em formato horizontal (girado de lado) ou vertical (animação no topo). */
    var playerLandscape: Boolean
        get() = sp.getBoolean("playerLandscape", true)
        set(v) { sp.edit().putBoolean("playerLandscape", v).apply() }

    // --- paletas criadas pelo usuário: "chave|nome|y|c|r|bg|bg2|pn|dim|off;..." (cores em hexadecimal)
    fun customPalettes(): List<NcPalette> {
        val raw = sp.getString("customPalettes", "") ?: ""
        if (raw.isBlank()) return emptyList()
        val out = ArrayList<NcPalette>()
        for (item in raw.split(";")) {
            val f = item.split("|")
            if (f.size != 10) continue
            val v = ArrayList<Long>()
            for (h in f.drop(2)) {
                val x = parseHex(h) ?: break
                v.add(x)
            }
            if (v.size == 8) out.add(paletteOf(f[0], f[1], v))
        }
        return out
    }

    fun saveCustomPalettes(list: List<NcPalette>) {
        val raw = list.joinToString(";") { p -> p.key + "|" + p.name + "|" + p.hexList().joinToString("|") }
        sp.edit().putString("customPalettes", raw).apply()
    }

    data class VaultEntry(
        val id: String,
        val title: String,
        val body: String,
        val updatedAt: Long,
    )

    // Serializa como id|titulo|corpo_escapado|timestamp ;; ...
    fun vaultEntries(): List<VaultEntry> {
        val raw = sp.getString("nc_vault", "") ?: ""
        if (raw.isBlank()) return emptyList()
        return raw.split(";;").mapNotNull { chunk ->
            val parts = chunk.split("|")
            if (parts.size < 4) return@mapNotNull null
            val id = parts[0]
            val title = parts[1].replace("\\n", "\n").replace("\\p", "|")
            val ts = parts.last().toLongOrNull() ?: return@mapNotNull null
            val body = parts.subList(2, parts.size - 1).joinToString("|")
                .replace("\\n", "\n")
                .replace("\\p", "|")
            VaultEntry(id, title, body, ts)
        }.sortedByDescending { it.updatedAt }
    }

    fun saveVaultEntries(list: List<VaultEntry>) {
        val raw = list.joinToString(";;") { e ->
            fun esc(s: String) = s.replace("|", "\\p").replace("\n", "\\n").replace(";;", " ")
            "${e.id}|${esc(e.title)}|${esc(e.body)}|${e.updatedAt}"
        }
        sp.edit().putString("nc_vault", raw).apply()
    }

    /** Paleta em uso (de fábrica ou criada). Usado também pelo serviço dos botões. */
    fun currentPalette(): NcPalette = paletteFrom(palKey, customPalettes())
}