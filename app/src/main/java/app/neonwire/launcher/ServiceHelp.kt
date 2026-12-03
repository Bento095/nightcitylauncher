package app.neonwire.launcher

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

/** Faixa de aviso: o serviço está ligado nas configurações do Android, mas não está rodando. */
@Composable
fun StalledBanner(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val nc = LocalNc.current
    Box(
        modifier
            .fillMaxWidth()
            .background(nc.bg)
            .border(1.5.dp, nc.r)
            .clickable { onClick() }
            .a11y(tr(R.string.svc_stalled_banner))
            .padding(horizontal = 10.dp, vertical = 8.dp),
    ) {
        Tx(tr(R.string.svc_stalled_banner), nc.r, 11, true, mono = true, spacing = 1f, maxLines = 2)
    }
}

/**
 * Ajuda para quando os atalhos param: explica a causa, leva às telas certas do sistema, mostra os últimos
 * eventos do registro e permite copiar o diagnóstico para mandar a quem dá suporte.
 */
@Composable
fun ServiceHelp(
    onClose: () -> Unit,
    onOpenA11y: () -> Unit,
    onOpenBattery: () -> Unit,
    onOpenAppInfo: () -> Unit,
    onCopy: () -> Unit,
) {
    val nc = LocalNc.current
    val ctx = LocalContext.current
    val log = ServiceLog.lines(ctx).takeLast(8)
    Box(
        Modifier
            .fillMaxSize()
            .background(Color(0xE6000000))
            .pointerInput(Unit) { detectTapGestures { } },
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier
                .padding(20.dp)
                .background(nc.bg)
                .border(1.5.dp, nc.y)
                .padding(18.dp),
        ) {
            Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) {
                Tx(tr(R.string.svc_help_title), nc.y, 20, true, spacing = 2f, maxLines = 2)
                Spacer(Modifier.height(12.dp))
                Tx(tr(R.string.svc_help_body), Color.White.copy(alpha = 0.9f), 13, mono = true, maxLines = 8)
                Spacer(Modifier.height(12.dp))
                Tx(tr(R.string.svc_help_1), Color.White.copy(alpha = 0.9f), 12, mono = true, maxLines = 6)
                Spacer(Modifier.height(8.dp))
                Tx(tr(R.string.svc_help_2), Color.White.copy(alpha = 0.9f), 12, mono = true, maxLines = 6)
                Spacer(Modifier.height(8.dp))
                Tx(tr(R.string.svc_help_3), Color.White.copy(alpha = 0.9f), 12, mono = true, maxLines = 8)
                Spacer(Modifier.height(14.dp))
                Tx(tr(R.string.svc_log_title), nc.c, 10, true, mono = true, spacing = 2f)
                Spacer(Modifier.height(4.dp))
                if (log.isEmpty()) {
                    Tx("-", nc.dim, 10, mono = true)
                } else {
                    log.forEach { Tx(it, nc.dim, 9, mono = true, maxLines = 3) }
                }
            }
            Spacer(Modifier.height(14.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                HelpBtn(tr(R.string.svc_btn_a11y), true, onOpenA11y)
                HelpBtn(tr(R.string.svc_btn_battery), false, onOpenBattery)
                HelpBtn(tr(R.string.svc_btn_appinfo), false, onOpenAppInfo)
                HelpBtn(tr(R.string.svc_btn_copy), false, onCopy)
                HelpBtn(tr(R.string.close), false, onClose)
            }
        }
    }
}

@Composable
private fun HelpBtn(text: String, filled: Boolean, onClick: () -> Unit) {
    val nc = LocalNc.current
    Box(
        Modifier
            .fillMaxWidth()
            .background(if (filled) nc.y else Color.Transparent)
            .border(1.5.dp, nc.y)
            .clickable { onClick() }
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) { Tx(text, if (filled) Color.Black else nc.y, 12, true, spacing = 1f) }
}
