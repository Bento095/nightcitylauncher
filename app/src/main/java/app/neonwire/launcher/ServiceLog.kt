package app.neonwire.launcher

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import androidx.annotation.RequiresApi
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Registro curto (últimas 40 linhas) do que aconteceu com o processo e com os serviços: iniciou, conectou,
 * desconectou e, no Android 11 ou mais novo, o MOTIVO da última morte do processo (ApplicationExitInfo).
 * Serve para descobrir por que os atalhos param de funcionar mesmo com o serviço ligado nas configurações.
 */
object ServiceLog {
    private const val MAX = 40
    private val fmt get() = SimpleDateFormat("MM-dd HH:mm:ss", Locale.US)

    @Synchronized
    fun add(ctx: Context, text: String) {
        val p = Prefs(ctx)
        val lines = p.svcLog.split('\n').filter { it.isNotBlank() }.toMutableList()
        lines.add(fmt.format(Date()) + " " + text)
        p.svcLog = lines.takeLast(MAX).joinToString("\n")
    }

    fun lines(ctx: Context): List<String> = Prefs(ctx).svcLog.split('\n').filter { it.isNotBlank() }

    /** Texto pronto para copiar e colar numa conversa de suporte. */
    fun report(ctx: Context): String {
        val enabled = navServiceEnabled(ctx)
        return buildString {
            appendLine("Neonwire diagnostics")
            appendLine("android=${Build.VERSION.RELEASE} (sdk ${Build.VERSION.SDK_INT}) device=${Build.MANUFACTURER} ${Build.MODEL}")
            appendLine("a11y enabled in settings=$enabled running=${NavState.running}")
            appendLine("notification listener connected=${NotifStore.service != null}")
            appendLine("---")
            lines(ctx).forEach { appendLine(it) }
        }
    }

    /** Lê por que o processo morreu das últimas vezes e anota o que ainda não foi registrado. */
    fun recordExits(ctx: Context) {
        if (Build.VERSION.SDK_INT >= 30) {
            try { recordExits30(ctx) } catch (e: Exception) { }
        }
    }

    @RequiresApi(30)
    private fun recordExits30(ctx: Context) {
        val am = ctx.getSystemService(ActivityManager::class.java) ?: return
        val p = Prefs(ctx)
        val seen = p.exitSeenTs
        var newest = seen
        for (i in am.getHistoricalProcessExitReasons(ctx.packageName, 0, 8).sortedBy { it.timestamp }) {
            if (i.timestamp <= seen) continue
            add(
                ctx,
                "EXIT ${reasonName(i.reason)} (${i.description ?: "-"}) importance=${i.importance} at ${fmt.format(Date(i.timestamp))}",
            )
            if (i.timestamp > newest) newest = i.timestamp
        }
        p.exitSeenTs = newest
    }

    private fun reasonName(r: Int): String = when (r) {
        0 -> "UNKNOWN"
        1 -> "EXIT_SELF"
        2 -> "SIGNALED"
        3 -> "LOW_MEMORY"
        4 -> "CRASH"
        5 -> "CRASH_NATIVE"
        6 -> "ANR"
        7 -> "INITIALIZATION_FAILURE"
        8 -> "PERMISSION_CHANGE"
        9 -> "EXCESSIVE_RESOURCE_USAGE"
        10 -> "USER_REQUESTED"
        11 -> "USER_STOPPED"
        12 -> "DEPENDENCY_DIED"
        13 -> "OTHER"
        14 -> "FREEZER"
        else -> "REASON_$r"
    }
}
