package app.neonwire.launcher

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Pasta aberta na navegação (id do documento e caminho relativo à raiz do vault). */
class VDir(val docId: String, val path: String)

/** O que está na tela: lista de arquivos, nota, imagem ou editor. */
sealed class VView {
    object Browse : VView()
    class Note(val e: VEntry, val history: List<VEntry>) : VView()
    class Image(val e: VEntry, val prev: VView) : VView()
    class Edit(val e: VEntry, val history: List<VEntry>, val text: String) : VView()
}

sealed class VDialog {
    object NewFolder : VDialog()
    object NewNote : VDialog()
    class Missing(val name: String, val parentDocId: String) : VDialog()
    class Rename(val e: VEntry) : VDialog()
    class Delete(val e: VEntry) : VDialog()
    class Menu(val e: VEntry) : VDialog()
}

/** Tira caracteres que o Obsidian e os sistemas de arquivos não aceitam em nomes. */
private fun cleanName(s: String): String = s.replace(Regex("[\\\\/:*?\"<>|]"), "").trim()

/**
 * Painel do vault do Obsidian: navega nas pastas, abre notas .md (com links [[internos]], imagens e estilos),
 * mostra e compartilha imagens, e cria pastas e notas. Tudo na pasta que o usuário escolheu.
 */
@Composable
fun ObsidianPane(treeStr: String, onPick: () -> Unit, onBackHome: () -> Unit) {
    if (treeStr.isBlank()) {
        VaultChoose(onPick, onBackHome)
        return
    }
    val ctx = LocalContext.current
    val fs = remember(treeStr) { VaultFs(ctx, Uri.parse(treeStr)) }
    var stack by remember(treeStr) { mutableStateOf(listOf(VDir(fs.rootDocId, ""))) }
    var tick by remember(treeStr) { mutableIntStateOf(0) }
    var view by remember(treeStr) { mutableStateOf<VView>(VView.Browse) }
    var dialog by remember { mutableStateOf<VDialog?>(null) }
    var query by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    val cur = stack.last()

    val entries by produceState(emptyList<VEntry>(), fs, cur, tick) {
        value = withContext(Dispatchers.IO) { fs.children(cur.docId, cur.path) }
    }
    val index by produceState<VaultIndex?>(null, fs, tick) {
        value = withContext(Dispatchers.IO) { fs.buildIndex() }
    }

    fun fail() {
        message = tr(R.string.vk_err_op)
    }

    fun openEntry(e: VEntry, from: VView) {
        when {
            e.isNote -> {
                val hist = (from as? VView.Note)?.let { it.history + it.e } ?: emptyList()
                view = VView.Note(e, hist)
            }
            e.isImage -> view = VView.Image(e, from)
            !e.isDir -> fs.openExternal(ctx, e)
        }
    }

    /** Cria a nota e já abre o editor nela. */
    fun createNoteAndEdit(parentDocId: String, parentPath: String, name: String, from: VView) {
        val clean = cleanName(name)
        if (clean.isEmpty()) return
        val id = fs.createNote(parentDocId, clean)
        if (id == null) {
            fail()
            return
        }
        val file = if (clean.lowercase().endsWith(".md")) clean else "$clean.md"
        val path = if (parentPath.isEmpty()) file else "$parentPath/$file"
        val e = VEntry(id, parentDocId, file, "", System.currentTimeMillis(), false, path)
        tick++
        val hist = (from as? VView.Note)?.let { it.history + it.e } ?: emptyList()
        view = VView.Edit(e, hist, "")
    }

    BackHandler(enabled = view !is VView.Browse || stack.size > 1 || dialog != null || query.isNotEmpty()) {
        val v = view
        when {
            dialog != null -> dialog = null
            v is VView.Note -> view = if (v.history.isNotEmpty()) VView.Note(v.history.last(), v.history.dropLast(1)) else VView.Browse
            v is VView.Image -> view = v.prev
            v is VView.Edit -> view = if (v.history.isNotEmpty()) VView.Note(v.history.last(), v.history.dropLast(1)) else VView.Browse
            query.isNotEmpty() -> query = ""
            stack.size > 1 -> stack = stack.dropLast(1)
        }
    }

    Box(Modifier.fillMaxSize()) {
        when (val v = view) {
            is VView.Browse -> BrowseScreen(
                fs = fs,
                cur = cur,
                atRoot = stack.size <= 1,
                entries = entries,
                index = index,
                query = query,
                message = message,
                onQuery = { query = it },
                onUp = { stack = stack.dropLast(1) },
                onClick = { e ->
                    if (e.isDir) {
                        stack = stack + VDir(e.docId, e.path)
                        query = ""
                    } else {
                        openEntry(e, VView.Browse)
                    }
                },
                onMenu = { dialog = VDialog.Menu(it) },
                onNewFolder = { dialog = VDialog.NewFolder },
                onNewNote = { dialog = VDialog.NewNote },
                onPick = onPick,
                onBackHome = onBackHome,
            )
            is VView.Note -> NoteScreen(
                fs = fs,
                index = index,
                e = v.e,
                tick = tick,
                onBack = {
                    view = if (v.history.isNotEmpty()) VView.Note(v.history.last(), v.history.dropLast(1)) else VView.Browse
                },
                onEdit = { text -> view = VView.Edit(v.e, v.history, text) },
                onShare = { text -> shareText(ctx, v.e.title, text) },
                onOpen = { openEntry(it, v) },
                onMissing = { dialog = VDialog.Missing(it, v.e.parent) },
                onToggle = { text, line ->
                    val ls = text.split("\n").toMutableList()
                    if (line in ls.indices) {
                        ls[line] = toggleTaskLine(ls[line])
                        if (fs.writeText(v.e.docId, ls.joinToString("\n"))) tick++ else fail()
                    }
                },
            )
            is VView.Image -> ImageScreen(
                fs = fs,
                e = v.e,
                onBack = { view = v.prev },
                onShare = { fs.shareFile(ctx, v.e) },
            )
            is VView.Edit -> EditScreen(
                title = v.e.title,
                initial = v.text,
                onSave = { text ->
                    if (fs.writeText(v.e.docId, text)) {
                        tick++
                        view = VView.Note(v.e, v.history)
                    } else {
                        fail()
                    }
                },
                onCancel = {
                    view = if (v.history.isNotEmpty()) VView.Note(v.history.last(), v.history.dropLast(1)) else VView.Browse
                },
            )
        }

        when (val d = dialog) {
            null -> Unit
            is VDialog.NewFolder -> InputDialog(
                title = tr(R.string.vk_new_folder_title),
                initial = "",
                okLabel = tr(R.string.vk_create),
                onOk = { name ->
                    val clean = cleanName(name)
                    if (clean.isNotEmpty()) {
                        if (fs.createDir(cur.docId, clean) == null) fail() else tick++
                    }
                    dialog = null
                },
                onCancel = { dialog = null },
            )
            is VDialog.NewNote -> InputDialog(
                title = tr(R.string.vk_new_note_title),
                initial = "",
                okLabel = tr(R.string.vk_create),
                onOk = { name ->
                    dialog = null
                    createNoteAndEdit(cur.docId, cur.path, name, VView.Browse)
                },
                onCancel = { dialog = null },
            )
            is VDialog.Missing -> ConfirmDialog(
                title = tr(R.string.vk_new_note_title),
                body = tr(R.string.vk_missing_fmt, d.name),
                okLabel = tr(R.string.vk_create),
                onOk = {
                    dialog = null
                    val from = view
                    val parentPath = (from as? VView.Note)?.e?.path?.substringBeforeLast('/', "") ?: cur.path
                    createNoteAndEdit(d.parentDocId, parentPath, d.name.substringAfterLast('/'), from)
                },
                onCancel = { dialog = null },
            )
            is VDialog.Rename -> InputDialog(
                title = tr(R.string.vk_rename_title),
                initial = d.e.title,
                okLabel = tr(R.string.save),
                onOk = { name ->
                    dialog = null
                    val clean = cleanName(name)
                    if (clean.isNotEmpty()) {
                        val newName = if (d.e.isNote && !clean.lowercase().endsWith(".md")) "$clean.md" else clean
                        if (fs.rename(d.e.docId, newName) == null) fail() else tick++
                    }
                },
                onCancel = { dialog = null },
            )
            is VDialog.Delete -> ConfirmDialog(
                title = tr(R.string.vk_delete_title),
                body = tr(R.string.vk_delete_body_fmt, d.e.name),
                okLabel = tr(R.string.delete),
                onOk = {
                    dialog = null
                    if (fs.delete(d.e.docId)) tick++ else fail()
                },
                onCancel = { dialog = null },
            )
            is VDialog.Menu -> MenuDialog(
                e = d.e,
                onOpen = {
                    dialog = null
                    if (d.e.isDir) {
                        stack = stack + VDir(d.e.docId, d.e.path)
                    } else {
                        openEntry(d.e, VView.Browse)
                    }
                },
                onShare = {
                    dialog = null
                    if (d.e.isNote) {
                        val t = fs.readText(d.e.docId)
                        if (t != null) shareText(ctx, d.e.title, t) else fail()
                    } else {
                        fs.shareFile(ctx, d.e)
                    }
                },
                onRename = { dialog = VDialog.Rename(d.e) },
                onDelete = { dialog = VDialog.Delete(d.e) },
                onCancel = { dialog = null },
            )
        }
    }
}

// ---------------------------------------------------------------- escolha do vault

@Composable
private fun VaultChoose(onPick: () -> Unit, onBackHome: () -> Unit) {
    val nc = LocalNc.current
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(Modifier.fillMaxWidth()) { VBtn("◂ HOME", onBackHome) }
        Spacer(Modifier.height(24.dp))
        Tx(tr(R.string.vk_choose_title), nc.y, 20, true, spacing = 2f, maxLines = 3)
        Spacer(Modifier.height(14.dp))
        Tx(tr(R.string.vk_choose_body), Color.White.copy(alpha = 0.9f), 13, mono = true, maxLines = 12)
        Spacer(Modifier.height(20.dp))
        VBtn(tr(R.string.vk_choose_btn), onPick, Modifier.fillMaxWidth(), strong = true)
    }
}

// ---------------------------------------------------------------- lista de arquivos

@Composable
private fun BrowseScreen(
    fs: VaultFs,
    cur: VDir,
    atRoot: Boolean,
    entries: List<VEntry>,
    index: VaultIndex?,
    query: String,
    message: String,
    onQuery: (String) -> Unit,
    onUp: () -> Unit,
    onClick: (VEntry) -> Unit,
    onMenu: (VEntry) -> Unit,
    onNewFolder: () -> Unit,
    onNewNote: () -> Unit,
    onPick: () -> Unit,
    onBackHome: () -> Unit,
) {
    val nc = LocalNc.current
    val results = remember(query, index) { if (query.isBlank()) emptyList<VEntry>() else index?.search(query).orEmpty() }
    Column(Modifier.fillMaxSize().padding(horizontal = 11.dp)) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            VBtn("◂ HOME", onBackHome)
            Tx(
                if (index == null) tr(R.string.loading) else tr(R.string.vk_files_fmt, index.files.size),
                nc.dim, 10, mono = true,
            )
            VBtn(tr(R.string.vk_change), onPick)
        }
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            if (!atRoot) VBtn("◂", onUp)
            Tx("/" + cur.path, nc.c, 12, true, mono = true, maxLines = 2, modifier = Modifier.weight(1f))
            VBtn(tr(R.string.vk_new_folder), onNewFolder)
            VBtn(tr(R.string.vk_new_note), onNewNote)
        }
        Spacer(Modifier.height(8.dp))
        Box(Modifier.fillMaxWidth().border(1.dp, nc.y.copy(alpha = 0.4f)).padding(8.dp)) {
            if (query.isEmpty()) Tx(tr(R.string.vk_search_hint), nc.dim, 12, mono = true)
            BasicTextField(
                value = query,
                onValueChange = onQuery,
                singleLine = true,
                textStyle = TextStyle(color = Color.White, fontSize = 13.sp, fontFamily = FontFamily.Monospace),
                cursorBrush = SolidColor(nc.y),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (message.isNotEmpty()) {
            Spacer(Modifier.height(6.dp))
            Tx(message, nc.r, 11, true, mono = true)
        }
        Spacer(Modifier.height(8.dp))
        val shown = if (query.isBlank()) entries else results
        if (shown.isEmpty()) {
            Tx(if (query.isBlank()) tr(R.string.vk_empty_folder) else tr(R.string.vk_no_results), nc.dim, 12, mono = true)
        }
        LazyColumn(Modifier.weight(1f).fillMaxWidth()) {
            items(shown, key = { it.docId }) { e ->
                VRow(fs, e, showPath = query.isNotBlank(), onClick = { onClick(e) }, onLong = { onMenu(e) })
            }
        }
    }
}

@Composable
private fun VRow(fs: VaultFs, e: VEntry, showPath: Boolean, onClick: () -> Unit, onLong: () -> Unit) {
    val nc = LocalNc.current
    val click by rememberUpdatedState(onClick)
    val long by rememberUpdatedState(onLong)
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
            .border(1.dp, nc.y.copy(alpha = 0.25f))
            .pointerInput(e.docId) { detectTapGestures(onTap = { click() }, onLongPress = { long() }) }
            .a11y(e.name)
            .padding(horizontal = 8.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.width(34.dp), contentAlignment = Alignment.Center) {
            if (e.isImage) Thumb(fs, e) else Tx(if (e.isDir) "▸" else if (e.isNote) "≡" else "·", if (e.isDir) nc.c else nc.y, 15, true)
        }
        Column(Modifier.weight(1f)) {
            Tx(e.title, if (e.isDir) nc.c else Color.White, 13, e.isDir, mono = true, maxLines = 1)
            if (showPath) Tx(e.path, nc.dim, 9, mono = true, maxLines = 1)
        }
    }
}

@Composable
private fun Thumb(fs: VaultFs, e: VEntry) {
    val nc = LocalNc.current
    val bmp by produceState<Bitmap?>(null, e.docId) {
        value = withContext(Dispatchers.IO) { VaultImages.get(fs, e, 96) }
    }
    val b = bmp
    if (b != null) {
        Image(
            bitmap = b.asImageBitmap(),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(30.dp),
        )
    } else {
        Tx("◫", nc.dim, 15, true)
    }
}

// ---------------------------------------------------------------- nota

@Composable
private fun NoteScreen(
    fs: VaultFs,
    index: VaultIndex?,
    e: VEntry,
    tick: Int,
    onBack: () -> Unit,
    onEdit: (String) -> Unit,
    onShare: (String) -> Unit,
    onOpen: (VEntry) -> Unit,
    onMissing: (String) -> Unit,
    onToggle: (String, Int) -> Unit,
) {
    val nc = LocalNc.current
    val ctx = LocalContext.current
    val text by produceState<String?>(null, e, tick) {
        value = withContext(Dispatchers.IO) { fs.readText(e.docId) }
    }
    val blocks by produceState(emptyList<MdBlock>(), text) {
        value = withContext(Dispatchers.Default) { parseMarkdown(text ?: "") }
    }
    val st = remember(nc) {
        MdStyle(
            text = Color.White.copy(alpha = 0.92f),
            dim = nc.dim,
            accent = nc.y,
            link = nc.c,
            tag = nc.y,
            codeBg = nc.pn,
            codeFg = nc.c,
        )
    }
    val h = remember(index, e) {
        MdHandlers(
            exists = { t -> index?.resolve(Uri.decode(t), e.path) != null },
            onWiki = { t ->
                val r = index?.resolve(Uri.decode(t), e.path)
                if (r != null) onOpen(r) else onMissing(t.substringBefore('#').substringBefore('|').trim())
            },
            onUrl = { u -> openLink(ctx, u, index, e, onOpen, onMissing) },
        )
    }
    Column(Modifier.fillMaxSize().padding(horizontal = 11.dp)) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            VBtn(tr(R.string.ob_back), onBack)
            Tx(e.title, nc.y, 15, true, mono = true, maxLines = 1, modifier = Modifier.weight(1f))
            VBtn(tr(R.string.edit), { onEdit(text ?: "") })
            VBtn(tr(R.string.vk_share), { onShare(text ?: "") })
        }
        Spacer(Modifier.height(8.dp))
        if (text == null) {
            Tx(tr(R.string.loading), nc.dim, 12, mono = true)
        }
        LazyColumn(Modifier.weight(1f).fillMaxWidth()) {
            itemsIndexed(blocks) { _, b ->
                Box(Modifier.padding(vertical = 4.dp)) {
                    MdBlockView(b, st, h, fs, index, e, onOpen) { line -> onToggle(text ?: "", line) }
                }
            }
            item { Spacer(Modifier.height(40.dp)) }
        }
    }
}

private fun openLink(
    ctx: Context,
    url: String,
    index: VaultIndex?,
    from: VEntry,
    onOpen: (VEntry) -> Unit,
    onMissing: (String) -> Unit,
) {
    val u = url.trim()
    if (u.startsWith("http://") || u.startsWith("https://") || u.startsWith("mailto:") || u.startsWith("tel:")) {
        try {
            ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(u)))
        } catch (e: Exception) {
        }
        return
    }
    val path = Uri.decode(u)
    val r = index?.resolve(path, from.path)
    if (r != null) onOpen(r) else onMissing(path.substringAfterLast('/').removeSuffix(".md"))
}

@Composable
private fun MdBlockView(
    b: MdBlock,
    st: MdStyle,
    h: MdHandlers,
    fs: VaultFs,
    index: VaultIndex?,
    from: VEntry,
    onOpen: (VEntry) -> Unit,
    onToggle: (Int) -> Unit,
) {
    val nc = LocalNc.current
    val body = TextStyle(color = st.text, fontSize = 14.sp, lineHeight = 21.sp, fontFamily = Mono)
    when (b) {
        is MdBlock.Heading -> {
            val size = when (b.level) { 1 -> 22; 2 -> 19; 3 -> 17; 4 -> 15; else -> 14 }
            BasicText(
                mdInline(b.text, st, h),
                style = body.copy(
                    color = if (b.level <= 2) nc.y else nc.c,
                    fontSize = size.sp,
                    lineHeight = (size + 7).sp,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                ),
            )
        }
        is MdBlock.Para -> BasicText(mdInline(b.text, st, h), style = body)
        is MdBlock.Item -> Row(Modifier.padding(start = (b.indent / 2 * 12).dp)) {
            if (b.task >= 0) {
                Box(Modifier.clickable { onToggle(b.srcLine) }.a11y(tr(R.string.vk_task)).padding(end = 8.dp)) {
                    Tx(if (b.task == 1) "☑" else "☐", nc.y, 16, true)
                }
            } else {
                Box(Modifier.padding(end = 8.dp)) {
                    Tx(if (b.marker.first().isDigit()) b.marker else "•", nc.y, 14, true)
                }
            }
            BasicText(
                mdInline(b.text, st, h),
                style = if (b.task == 1) body.copy(color = st.dim, textDecoration = TextDecoration.LineThrough) else body,
            )
        }
        is MdBlock.Quote -> {
            val col = calloutColor(b.kind, nc)
            Row(
                Modifier.fillMaxWidth().height(IntrinsicSize.Min).background(col.copy(alpha = 0.08f)).padding(8.dp),
            ) {
                Box(Modifier.width(3.dp).fillMaxHeight().background(col))
                Spacer(Modifier.width(8.dp))
                Column {
                    if (b.kind != null) {
                        Tx(b.title.uppercase(), col, 12, true, mono = true, maxLines = 2)
                        Spacer(Modifier.height(4.dp))
                    }
                    b.lines.forEach { BasicText(mdInline(it, st, h), style = body) }
                }
            }
        }
        is MdBlock.Code -> Box(Modifier.fillMaxWidth().background(nc.pn).padding(8.dp)) {
            BasicText(
                b.text,
                style = TextStyle(color = nc.c, fontSize = 12.sp, lineHeight = 17.sp, fontFamily = FontFamily.Monospace),
            )
        }
        is MdBlock.Table -> Column(Modifier.fillMaxWidth()) {
            b.rows.forEachIndexed { r, row ->
                Row(Modifier.fillMaxWidth()) {
                    row.forEach { cell ->
                        Box(Modifier.weight(1f).border(1.dp, nc.y.copy(alpha = 0.25f)).padding(5.dp)) {
                            BasicText(
                                mdInline(cell, st, h),
                                style = body.copy(
                                    fontSize = 12.sp,
                                    lineHeight = 17.sp,
                                    fontWeight = if (r == 0) androidx.compose.ui.text.font.FontWeight.Bold else null,
                                ),
                            )
                        }
                    }
                }
            }
        }
        is MdBlock.Embed -> {
            val r = index?.resolve(Uri.decode(b.target), from.path)
            if (r != null && r.isImage) {
                EmbedImage(fs, r, b.width) { onOpen(r) }
            } else {
                BasicText(mdInline("[[" + b.target + "]]", st, h), style = body)
            }
        }
        is MdBlock.Props -> {
            var open by remember { mutableStateOf(false) }
            Column(Modifier.fillMaxWidth().border(1.dp, nc.y.copy(alpha = 0.25f)).padding(8.dp)) {
                Box(Modifier.clickable { open = !open }) {
                    Tx((if (open) "▾ " else "▸ ") + tr(R.string.vk_props), nc.c, 11, true, mono = true)
                }
                if (open) {
                    Spacer(Modifier.height(4.dp))
                    b.pairs.forEach { (k, v) ->
                        BasicText(
                            mdInline("**$k:** $v", st, h),
                            style = body.copy(fontSize = 12.sp, lineHeight = 17.sp),
                        )
                    }
                }
            }
        }
        MdBlock.Rule -> Box(Modifier.fillMaxWidth().height(1.dp).background(nc.dim))
    }
}

private fun calloutColor(kind: String?, nc: NcPalette): Color = when (kind) {
    null -> nc.dim
    "warning", "caution", "danger", "error", "bug", "failure", "fail", "missing" -> nc.r
    "tip", "hint", "important", "success", "check", "done", "info", "todo" -> nc.c
    else -> nc.y
}

@Composable
private fun EmbedImage(fs: VaultFs, e: VEntry, widthDp: Int, onClick: () -> Unit) {
    val nc = LocalNc.current
    val bmp by produceState<Bitmap?>(null, e.docId) {
        value = withContext(Dispatchers.IO) { VaultImages.get(fs, e, 1600) }
    }
    val b = bmp
    if (b == null) {
        Tx("◫ " + e.name, nc.dim, 11, mono = true)
    } else {
        Image(
            bitmap = b.asImageBitmap(),
            contentDescription = e.name,
            contentScale = ContentScale.Fit,
            modifier = (if (widthDp > 0) Modifier.widthIn(max = widthDp.dp) else Modifier.fillMaxWidth())
                .clickable { onClick() },
        )
    }
}

// ---------------------------------------------------------------- imagem e editor

@Composable
private fun ImageScreen(fs: VaultFs, e: VEntry, onBack: () -> Unit, onShare: () -> Unit) {
    val nc = LocalNc.current
    val bmp by produceState<Bitmap?>(null, e.docId) {
        value = withContext(Dispatchers.IO) { VaultImages.get(fs, e, 2400) }
    }
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    Column(Modifier.fillMaxSize().padding(horizontal = 11.dp)) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            VBtn(tr(R.string.ob_back), onBack)
            Tx(e.name, nc.y, 13, true, mono = true, maxLines = 1, modifier = Modifier.weight(1f))
            VBtn(tr(R.string.vk_share), onShare)
        }
        Spacer(Modifier.height(8.dp))
        Box(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .clipToBounds()
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        scale = (scale * zoom).coerceIn(1f, 6f)
                        offset = if (scale <= 1f) Offset.Zero else offset + pan
                    }
                }
                .pointerInput(Unit) {
                    detectTapGestures(onDoubleTap = {
                        scale = 1f
                        offset = Offset.Zero
                    })
                },
            contentAlignment = Alignment.Center,
        ) {
            val b = bmp
            if (b == null) {
                Tx(tr(R.string.loading), nc.dim, 12, mono = true)
            } else {
                Image(
                    bitmap = b.asImageBitmap(),
                    contentDescription = e.name,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize().graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        translationX = offset.x
                        translationY = offset.y
                    },
                )
            }
        }
    }
}

@Composable
private fun EditScreen(title: String, initial: String, onSave: (String) -> Unit, onCancel: () -> Unit) {
    val nc = LocalNc.current
    var text by remember { mutableStateOf(initial) }
    Column(Modifier.fillMaxSize().imePadding().padding(horizontal = 11.dp)) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            VBtn(tr(R.string.cancel), onCancel)
            Tx(title, nc.y, 15, true, mono = true, maxLines = 1, modifier = Modifier.weight(1f))
            VBtn(tr(R.string.save), { onSave(text) }, strong = true)
        }
        Spacer(Modifier.height(8.dp))
        Box(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .border(1.dp, nc.y.copy(alpha = 0.4f))
                .verticalScroll(rememberScrollState())
                .padding(8.dp),
        ) {
            BasicTextField(
                value = text,
                onValueChange = { text = it },
                textStyle = TextStyle(color = Color.White, fontSize = 13.sp, lineHeight = 19.sp, fontFamily = FontFamily.Monospace),
                cursorBrush = SolidColor(nc.y),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

// ---------------------------------------------------------------- caixas de diálogo e botões

@Composable
private fun VBtn(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, strong: Boolean = false) {
    val nc = LocalNc.current
    Box(
        modifier
            .border(1.dp, if (strong) nc.y else nc.y.copy(alpha = 0.5f))
            .background(if (strong) nc.y else Color.Transparent)
            .clickable { onClick() }
            .a11y(text)
            .padding(horizontal = 9.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Tx(text, if (strong) Color.Black else nc.y, 11, true, spacing = 1f)
    }
}

@Composable
private fun DialogFrame(content: @Composable () -> Unit) {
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
                .padding(24.dp)
                .fillMaxWidth()
                .background(nc.bg)
                .border(1.5.dp, nc.y)
                .padding(16.dp),
        ) { content() }
    }
}

@Composable
private fun InputDialog(title: String, initial: String, okLabel: String, onOk: (String) -> Unit, onCancel: () -> Unit) {
    val nc = LocalNc.current
    var text by remember { mutableStateOf(initial) }
    DialogFrame {
        Tx(title, nc.y, 16, true, spacing = 2f, maxLines = 2)
        Spacer(Modifier.height(10.dp))
        Box(Modifier.fillMaxWidth().border(1.dp, nc.y.copy(alpha = 0.5f)).padding(8.dp)) {
            if (text.isEmpty()) Tx(tr(R.string.vk_name_hint), nc.dim, 12, mono = true)
            BasicTextField(
                value = text,
                onValueChange = { text = it },
                singleLine = true,
                textStyle = TextStyle(color = Color.White, fontSize = 14.sp, fontFamily = FontFamily.Monospace),
                cursorBrush = SolidColor(nc.y),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            VBtn(tr(R.string.cancel), onCancel, Modifier.weight(1f))
            VBtn(okLabel, { onOk(text) }, Modifier.weight(1f), strong = true)
        }
    }
}

@Composable
private fun ConfirmDialog(title: String, body: String, okLabel: String, onOk: () -> Unit, onCancel: () -> Unit) {
    val nc = LocalNc.current
    DialogFrame {
        Tx(title, nc.y, 16, true, spacing = 2f, maxLines = 2)
        Spacer(Modifier.height(10.dp))
        Tx(body, Color.White.copy(alpha = 0.9f), 13, mono = true, maxLines = 6)
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            VBtn(tr(R.string.cancel), onCancel, Modifier.weight(1f))
            VBtn(okLabel, onOk, Modifier.weight(1f), strong = true)
        }
    }
}

@Composable
private fun MenuDialog(
    e: VEntry,
    onOpen: () -> Unit,
    onShare: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit,
    onCancel: () -> Unit,
) {
    val nc = LocalNc.current
    DialogFrame {
        Tx(e.name, nc.y, 14, true, mono = true, maxLines = 2)
        Spacer(Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            VBtn(tr(R.string.open), onOpen, Modifier.fillMaxWidth())
            if (!e.isDir) VBtn(tr(R.string.vk_share), onShare, Modifier.fillMaxWidth())
            VBtn(tr(R.string.vk_rename), onRename, Modifier.fillMaxWidth())
            VBtn(tr(R.string.delete), onDelete, Modifier.fillMaxWidth())
            VBtn(tr(R.string.cancel), onCancel, Modifier.fillMaxWidth())
        }
    }
}
