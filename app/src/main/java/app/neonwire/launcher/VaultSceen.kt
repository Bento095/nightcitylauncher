package app.neonwire.launcher

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.UUID

/**
 * Tela de Notas com duas abas: OBSIDIAN (abre a pasta de um vault do Obsidian) e LOCAL (as notas rápidas
 * guardadas dentro do app).
 */
@Composable
fun VaultScreen(
    entries: List<Prefs.VaultEntry>,
    onSaveEntry: (Prefs.VaultEntry) -> Unit,
    onDeleteEntry: (String) -> Unit,
    onBackHome: () -> Unit,
    vaultTree: String,
    onPickVault: () -> Unit,
) {
    val nc = LocalNc.current
    var tab by remember { mutableStateOf(if (vaultTree.isNotBlank()) 1 else 0) }
    Column(Modifier.fillMaxSize().background(nc.bg).systemBarsPadding()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 11.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            TabBtn(tr(R.string.vk_tab_vault), tab == 1) { tab = 1 }
            TabBtn(tr(R.string.vk_tab_local), tab == 0) { tab = 0 }
        }
        Box(Modifier.weight(1f).fillMaxWidth()) {
            if (tab == 0) LocalNotesScreen(entries, onSaveEntry, onDeleteEntry, onBackHome)
            else ObsidianPane(vaultTree, onPickVault, onBackHome)
        }
    }
}

@Composable
private fun TabBtn(text: String, on: Boolean, onClick: () -> Unit) {
    val nc = LocalNc.current
    Box(
        Modifier
            .background(if (on) nc.y else Color.Transparent)
            .border(1.dp, nc.y.copy(alpha = if (on) 1f else 0.4f))
            .clickable { onClick() }
            .a11y(text)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Tx(text, if (on) Color.Black else nc.y, 11, true, spacing = 1f)
    }
}

@Composable
private fun LocalNotesScreen(
    entries: List<Prefs.VaultEntry>,
    onSaveEntry: (Prefs.VaultEntry) -> Unit,
    onDeleteEntry: (String) -> Unit,
    onBackHome: () -> Unit,
) {
    val nc = LocalNc.current
    val ctx = LocalContext.current
    val clipboard = remember { ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager }

    var editingId by remember { mutableStateOf<String?>(null) }
    var titleInput by remember { mutableStateOf("") }
    var bodyInput by remember { mutableStateOf("") }
    var statusMsg by remember { mutableStateOf(tr(R.string.ready_vault_active)) }

    fun startNewNote(prefillBody: String = "") {
        editingId = null
        titleInput = ""
        bodyInput = prefillBody
        statusMsg = tr(R.string.new_entry)
    }

    fun editExisting(item: Prefs.VaultEntry) {
        editingId = item.id
        titleInput = item.title
        bodyInput = item.body
        statusMsg = tr(R.string.editing_fmt, item.title.ifBlank { tr(R.string.untitled) }.uppercase())
    }

    fun readClipboardText(): String? {
        val clip = clipboard.primaryClip ?: return null
        if (clip.itemCount == 0) return null
        return clip.getItemAt(0).coerceToText(ctx)?.toString()
    }

    fun copyToClipboard(text: String, label: String = "vault") {
        clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
        statusMsg = tr(R.string.copied_to_clipboard)
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(nc.bg)
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(start = 11.dp, end = 11.dp, top = 8.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Cabeçalho da segunda página (VAULT)
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Tx(tr(R.string.vault), nc.y, 24, true, spacing = 2f)
                Tx(statusMsg, nc.c, 10, mono = true)
            }
            Box(
                Modifier
                    .clip(CutShape(8.dp))
                    .background(nc.bg)
                    .border(1.dp, nc.y, CutShape(8.dp))
                    .clickable { onBackHome() }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
            ) {
                Tx("◂ HOME", nc.y, 11, true, mono = true)
            }
        }
        Box(Modifier.fillMaxWidth().height(2.dp).background(nc.y))

        // Editor / Área de colar e gerenciar conteúdo
        Panel(tr(R.string.notepad_editor), if (editingId == null) tr(R.string.new_entry_label) else tr(R.string.edit)) {
            Tx(tr(R.string.title), nc.dim, 10, mono = true)
            Spacer(Modifier.height(3.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(Color.Black)
                    .border(1.dp, nc.c.copy(alpha = 0.45f))
                    .padding(horizontal = 8.dp, vertical = 6.dp),
            ) {
                if (titleInput.isEmpty()) Tx(tr(R.string.e_g_quick_note), nc.off, 12, mono = true)
                BasicTextField(
                    value = titleInput,
                    onValueChange = { titleInput = it },
                    singleLine = true,
                    textStyle = TextStyle(color = nc.y, fontSize = 13.sp, fontFamily = Mono),
                    cursorBrush = SolidColor(nc.c),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Spacer(Modifier.height(6.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Tx(tr(R.string.content), nc.dim, 10, mono = true)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    // Colar direto no editor atual
                    Box(
                        Modifier
                            .border(1.dp, nc.c)
                            .clickable {
                                val pasted = readClipboardText()
                                if (!pasted.isNullOrEmpty()) {
                                    bodyInput = if (bodyInput.isEmpty()) pasted else "$bodyInput\n$pasted"
                                    statusMsg = tr(R.string.content_pasted_into_editor)
                                } else {
                                    statusMsg = tr(R.string.clipboard_empty)
                                }
                            }
                            .padding(horizontal = 7.dp, vertical = 2.dp),
                    ) {
                        Tx(tr(R.string.paste), nc.c, 10, true, mono = true)
                    }
                    // Colar e já salvar como novo item no cofre
                    Box(
                        Modifier
                            .border(1.dp, nc.y)
                            .clickable {
                                val pasted = readClipboardText()
                                if (!pasted.isNullOrEmpty()) {
                                    val entry = Prefs.VaultEntry(
                                        id = UUID.randomUUID().toString(),
                                        title = titleInput.trim().ifBlank { "CLIPBOARD" },
                                        body = pasted,
                                        updatedAt = System.currentTimeMillis(),
                                    )
                                    onSaveEntry(entry)
                                    statusMsg = tr(R.string.pasted_and_saved_to)
                                } else {
                                    statusMsg = tr(R.string.nothing_to_paste)
                                }
                            }
                            .padding(horizontal = 7.dp, vertical = 2.dp),
                    ) {
                        Tx(tr(R.string.paste_save), nc.y, 10, true, mono = true)
                    }
                }
            }

            Spacer(Modifier.height(4.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .background(Color.Black)
                    .border(1.dp, nc.y.copy(alpha = 0.45f))
                    .padding(8.dp),
            ) {
                if (bodyInput.isEmpty()) Tx(tr(R.string.type_or_paste_text), nc.off, 11, mono = true)
                BasicTextField(
                    value = bodyInput,
                    onValueChange = { bodyInput = it },
                    textStyle = TextStyle(color = Color.White, fontSize = 12.sp, fontFamily = Mono),
                    cursorBrush = SolidColor(nc.y),
                    modifier = Modifier.fillMaxSize(),
                )
            }

            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(
                    Modifier
                        .weight(1f)
                        .background(nc.y)
                        .clickable {
                            if (titleInput.isNotBlank() || bodyInput.isNotBlank()) {
                                val entry = Prefs.VaultEntry(
                                    id = editingId ?: UUID.randomUUID().toString(),
                                    title = titleInput.trim().ifBlank { tr(R.string.note) },
                                    body = bodyInput,
                                    updatedAt = System.currentTimeMillis(),
                                )
                                onSaveEntry(entry)
                                startNewNote()
                                statusMsg = tr(R.string.entry_saved)
                            } else {
                                statusMsg = tr(R.string.fill_in_title_or)
                            }
                        }
                        .padding(vertical = 7.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Tx(tr(R.string.save), Color.Black, 11, true, mono = true)
                }

                Box(
                    Modifier
                        .weight(1f)
                        .border(1.dp, nc.c)
                        .clickable {
                            val combined = if (titleInput.isNotBlank()) "$titleInput\n$bodyInput" else bodyInput
                            if (combined.isNotBlank()) copyToClipboard(combined, titleInput.ifBlank { "vault" })
                            else statusMsg = tr(R.string.nothing_to_copy)
                        }
                        .padding(vertical = 7.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Tx(tr(R.string.copy), nc.c, 11, true, mono = true)
                }

                Box(
                    Modifier
                        .weight(1f)
                        .border(1.dp, nc.r)
                        .clickable {
                            val idToDelete = editingId
                            startNewNote()
                            if (idToDelete != null) {
                                onDeleteEntry(idToDelete)
                                statusMsg = tr(R.string.entry_removed)
                            } else {
                                statusMsg = tr(R.string.fields_cleared)
                            }
                        }
                        .padding(vertical = 7.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Tx(if (editingId != null) tr(R.string.delete) else tr(R.string.clear_2), nc.r, 11, true, mono = true)
                }
            }
        }

        // Lista gerenciável de notas salvas no cofre
        Panel(tr(R.string.stored_items), tr(R.string.saved_fmt, entries.size), accent = nc.c, tagColor = nc.y) {
            if (entries.isEmpty()) {
                Tx(tr(R.string.vault_empty_paste_or), nc.dim, 11, mono = true, modifier = Modifier.padding(4.dp))
            }
            entries.forEach { item ->
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .border(1.dp, nc.y.copy(alpha = 0.25f))
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Tx(item.title.uppercase(), nc.y, 14, true, spacing = 1f, modifier = Modifier.weight(1f))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Tx(tr(R.string.edit), nc.c, 10, true, mono = true, modifier = Modifier.clickable { editExisting(item) })
                            Tx(tr(R.string.copy), nc.y, 10, true, mono = true, modifier = Modifier.clickable {
                                copyToClipboard(item.body, item.title)
                            })
                            Tx("✕", nc.r, 11, true, mono = true, modifier = Modifier.clickable {
                                if (editingId == item.id) startNewNote()
                                onDeleteEntry(item.id)
                                statusMsg = tr(R.string.item_deleted)
                            })
                        }
                    }
                    if (item.body.isNotBlank()) {
                        Tx(
                            item.body,
                            nc.dim,
                            11,
                            mono = true,
                            maxLines = 4,
                        )
                    }
                }
            }
        }
    }
}