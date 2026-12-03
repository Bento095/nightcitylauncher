package app.neonwire.launcher

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

/** Aumente quando surgir uma permissão nova, para as telas iniciais aparecerem de novo. */
const val ONBOARDING_VERSION = 1

/** Quantidade de etapas: boas-vindas, launcher, notificações, acessibilidade, localização, papel de parede, resumo. */
const val OB_STEPS = 7

/** O que está ligado agora (as etapas mostram o estado e deixam de pedir o que já foi concedido). */
class ObStatus(val launcher: Boolean, val notif: Boolean, val a11y: Boolean, val loc: Boolean)

/** True quando este app é o launcher padrão do sistema. */
fun isDefaultLauncher(ctx: Context): Boolean {
    val i = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
    val ri = ctx.packageManager.resolveActivity(i, PackageManager.MATCH_DEFAULT_ONLY)
    return ri?.activityInfo?.packageName == ctx.packageName
}

/**
 * Telas iniciais: explicam, uma por vez, cada permissão ou serviço, o que o app faz com ele e o que se perde
 * ao pular. Nenhuma etapa é obrigatória. Tudo pode ser refeito depois em Config > Permissões e serviços.
 */
@Composable
fun OnboardingScreen(
    step: Int,
    status: ObStatus,
    lang: String,
    wpTarget: String,
    onLang: (String) -> Unit,
    onWp: (String) -> Unit,
    onBack: () -> Unit,
    onNext: () -> Unit,
    onSkipAll: () -> Unit,
    onSetLauncher: () -> Unit,
    onOpenNotif: () -> Unit,
    onAgreeA11y: () -> Unit,
    onAskLoc: () -> Unit,
) {
    val nc = LocalNc.current
    val last = OB_STEPS - 1
    val ok: Boolean? = when (step) {
        1 -> status.launcher
        2 -> status.notif
        3 -> status.a11y
        4 -> status.loc
        else -> null
    }
    val actionLabel: Int = when (step) {
        1 -> R.string.ob_l_btn
        2 -> R.string.ob_n_btn
        3 -> R.string.ob_a_agree
        4 -> R.string.ob_g_btn
        else -> R.string.ob_continue
    }
    val action: () -> Unit = when (step) {
        1 -> onSetLauncher
        2 -> onOpenNotif
        3 -> onAgreeA11y
        4 -> onAskLoc
        else -> onNext
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.linearGradient(listOf(nc.bg2, nc.bg)))
            .pointerInput(Unit) { detectTapGestures { } },
    ) {
        Column(Modifier.fillMaxSize().padding(horizontal = 22.dp, vertical = 20.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Tx(tr(R.string.ob_step_fmt, step + 1, OB_STEPS), nc.c, 11, true, mono = true)
                if (step < last) {
                    Box(Modifier.clickable { onSkipAll() }.padding(6.dp)) {
                        Tx(tr(R.string.ob_skip_all), nc.dim, 10, true, mono = true)
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                for (i in 0 until OB_STEPS) {
                    Box(
                        Modifier
                            .weight(1f)
                            .height(3.dp)
                            .background(if (i <= step) nc.y else nc.y.copy(alpha = 0.2f)),
                    )
                }
            }
            Spacer(Modifier.height(18.dp))

            Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                when (step) {
                    0 -> {
                        Tx(tr(R.string.ob_w_title), nc.y, 24, true, spacing = 2f, maxLines = 3)
                        Spacer(Modifier.height(14.dp))
                        Tx(tr(R.string.ob_w_body), Color.White.copy(alpha = 0.9f), 13, mono = true, maxLines = 12)
                        Spacer(Modifier.height(22.dp))
                        Tx(tr(R.string.language), nc.dim, 10, mono = true)
                        Spacer(Modifier.height(6.dp))
                        ObOpts(
                            listOf(tr(R.string.auto) to "auto", "PORTUGUÊS" to "pt", "ENGLISH" to "en"),
                            lang, onLang,
                        )
                    }
                    1 -> ObPage(R.string.ob_l_title, ok, R.string.ob_l_what, R.string.ob_l_how, R.string.ob_l_skip)
                    2 -> ObPage(R.string.ob_n_title, ok, R.string.ob_n_what, R.string.ob_n_how, R.string.ob_n_skip) {
                        Spacer(Modifier.height(14.dp))
                        Tx(tr(R.string.ob_n_tip), nc.dim, 11, mono = true, maxLines = 6)
                    }
                    3 -> ObPage(R.string.ob_a_title, ok, R.string.ob_a_what, R.string.ob_a_how, R.string.ob_a_skip) {
                        Spacer(Modifier.height(14.dp))
                        Tx(tr(R.string.ob_a_note), nc.c, 11, mono = true, maxLines = 4)
                        Spacer(Modifier.height(10.dp))
                        Tx(tr(R.string.ob_a_oem_tip), nc.dim, 11, mono = true, maxLines = 8)
                    }
                    4 -> ObPage(R.string.ob_g_title, ok, R.string.ob_g_what, R.string.ob_g_how, R.string.ob_g_skip)
                    5 -> ObPage(R.string.theme_wallpaper, null, R.string.ob_p_what, R.string.ob_p_how, 0) {
                        Spacer(Modifier.height(16.dp))
                        ObOpts(
                            listOf(
                                tr(R.string.off) to "off",
                                tr(R.string.lock_only) to "lock",
                                tr(R.string.lock_home) to "both",
                            ),
                            wpTarget, onWp,
                        )
                    }
                    else -> {
                        Tx(tr(R.string.ob_d_title), nc.y, 24, true, spacing = 2f, maxLines = 2)
                        Spacer(Modifier.height(14.dp))
                        ObSummaryRow(tr(R.string.ob_s_launcher), status.launcher)
                        ObSummaryRow(tr(R.string.ob_s_notif), status.notif)
                        ObSummaryRow(tr(R.string.ob_s_a11y), status.a11y)
                        ObSummaryRow(tr(R.string.ob_s_loc), status.loc)
                        ObSummaryRow(tr(R.string.theme_wallpaper), wpTarget != "off")
                        Spacer(Modifier.height(16.dp))
                        Tx(tr(R.string.ob_d_body), Color.White.copy(alpha = 0.9f), 13, mono = true, maxLines = 8)
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            if (step > 0) {
                Box(Modifier.clickable { onBack() }.padding(vertical = 6.dp, horizontal = 2.dp)) {
                    Tx(tr(R.string.ob_back), nc.dim, 11, true, mono = true)
                }
                Spacer(Modifier.height(6.dp))
            }
            when {
                step == 0 -> ObBtn(tr(R.string.ob_start), true, onNext)
                step == last -> ObBtn(tr(R.string.ob_finish), true, onNext)
                ok == true -> ObBtn(tr(R.string.ob_next), true, onNext)
                ok == false -> {
                    ObBtn(tr(actionLabel), true, action)
                    Spacer(Modifier.height(8.dp))
                    ObBtn(tr(R.string.ob_not_now), false, onNext)
                }
                else -> ObBtn(tr(R.string.ob_continue), true, onNext)
            }
        }
    }
}

/**
 * Aviso de divulgação do serviço de acessibilidade com consentimento explícito. Aparece antes de o usuário
 * ser levado às configurações de acessibilidade fora das telas iniciais (por exemplo, a partir de Config).
 */
@Composable
fun A11yDisclosure(onAgree: () -> Unit, onCancel: () -> Unit) {
    val nc = LocalNc.current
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
                ObPage(R.string.ob_a_title, null, R.string.ob_a_what, R.string.ob_a_how, R.string.ob_a_skip) {
                    Spacer(Modifier.height(14.dp))
                    Tx(tr(R.string.ob_a_note), nc.c, 11, mono = true, maxLines = 4)
                }
            }
            Spacer(Modifier.height(16.dp))
            ObBtn(tr(R.string.ob_a_agree), true, onAgree)
            Spacer(Modifier.height(8.dp))
            ObBtn(tr(R.string.ob_not_now), false, onCancel)
        }
    }
}

// ---------------------------------------------------------------- peças

/** Uma página explicativa: título, estado, e as três seções (o que ativa, como é usado, se pular). */
@Composable
private fun ObPage(
    title: Int,
    ok: Boolean?,
    what: Int,
    how: Int,
    skip: Int,
    extra: @Composable () -> Unit = {},
) {
    val nc = LocalNc.current
    Tx(tr(title), nc.y, 22, true, spacing = 2f, maxLines = 3)
    if (ok != null) {
        Spacer(Modifier.height(6.dp))
        Tx(if (ok) "✓ " + tr(R.string.on) else "✗ " + tr(R.string.off), if (ok) nc.c else nc.r, 11, true, mono = true)
    }
    Spacer(Modifier.height(16.dp))
    ObSection(R.string.ob_what, what)
    ObSection(R.string.ob_how, how)
    if (skip != 0) ObSection(R.string.ob_skipping, skip)
    extra()
}

@Composable
private fun ObSection(label: Int, text: Int) {
    val nc = LocalNc.current
    Tx(tr(label), nc.c, 10, true, mono = true, spacing = 2f)
    Spacer(Modifier.height(4.dp))
    Tx(tr(text), Color.White.copy(alpha = 0.9f), 13, mono = true, maxLines = 12)
    Spacer(Modifier.height(14.dp))
}

@Composable
private fun ObSummaryRow(label: String, on: Boolean) {
    val nc = LocalNc.current
    Row(
        Modifier.fillMaxWidth().padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Tx(label, Color.White.copy(alpha = 0.9f), 13, mono = true)
        Tx(if (on) "✓ " + tr(R.string.on) else "✗ " + tr(R.string.off), if (on) nc.c else nc.r, 12, true, mono = true)
    }
}

@Composable
private fun ObBtn(text: String, filled: Boolean, onClick: () -> Unit) {
    val nc = LocalNc.current
    Box(
        Modifier
            .fillMaxWidth()
            .background(if (filled) nc.y else Color.Transparent)
            .border(1.5.dp, nc.y)
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) { Tx(text, if (filled) Color.Black else nc.y, 13, true, spacing = 2f) }
}

@Composable
private fun <T> ObOpts(options: List<Pair<String, T>>, selected: T, onSel: (T) -> Unit) {
    val nc = LocalNc.current
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        options.forEach { (label, v) ->
            val on = v == selected
            Box(
                Modifier
                    .weight(1f)
                    .background(if (on) nc.y else Color.Transparent)
                    .border(1.dp, nc.y.copy(alpha = if (on) 1f else 0.33f))
                    .clickable { onSel(v) }
                    .semantics { this.selected = on; this.role = Role.RadioButton }
                    .padding(vertical = 9.dp),
                contentAlignment = Alignment.Center,
            ) { Tx(label, if (on) Color.Black else nc.y, 11, true, spacing = 1f) }
        }
    }
}
