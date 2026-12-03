package app.neonwire.launcher

import android.content.ClipData
import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.DocumentsContract.Document
import android.util.LruCache
import java.text.Normalizer
import kotlin.math.max

private val IMG_EXT = setOf("png", "jpg", "jpeg", "gif", "webp", "bmp", "heic", "heif")

/** Texto normalizado para comparar nomes: sem diferença de maiúsculas e de acentos compostos. */
fun vnorm(s: String): String = Normalizer.normalize(s, Normalizer.Form.NFC).lowercase()

/** Um arquivo ou pasta do vault. [path] é relativo à raiz do vault, com "/" (ex.: "Pasta/Nota.md"). */
class VEntry(
    val docId: String,
    val parent: String,
    val name: String,
    val mime: String,
    val modified: Long,
    val isDir: Boolean,
    val path: String,
) {
    val ext: String get() = name.substringAfterLast('.', "").lowercase()
    val isNote: Boolean get() = !isDir && ext == "md"
    val isImage: Boolean get() = !isDir && ext in IMG_EXT
    val title: String get() = if (isNote) name.dropLast(3) else name
}

/**
 * Índice de todos os arquivos do vault, usado para resolver links como o Obsidian:
 * pelo nome (sem a extensão para notas), ignorando maiúsculas; com várias notas de mesmo nome vale a da
 * mesma pasta e, depois, a de caminho mais curto; com "/" no destino vale o caminho.
 */
class VaultIndex(val files: List<VEntry>) {
    private val byKey = HashMap<String, MutableList<VEntry>>()
    private val byPath = HashMap<String, VEntry>()

    init {
        for (f in files) {
            val key = if (f.isNote) vnorm(f.title) else vnorm(f.name)
            byKey.getOrPut(key) { ArrayList() }.add(f)
            byPath[vnorm(f.path)] = f
        }
    }

    fun resolve(raw: String, fromPath: String): VEntry? {
        var t = raw.trim().substringBefore('#').substringBefore('^').trim()
        if (t.isEmpty()) return null
        t = t.replace('\\', '/').removePrefix("./")
        while (t.startsWith("../")) t = t.removePrefix("../")
        val low = vnorm(t)
        if ('/' in low) {
            byPath[low]?.let { return it }
            byPath["$low.md"]?.let { return it }
            val cands = files.filter {
                val p = vnorm(it.path)
                p.endsWith("/$low") || p.endsWith("/$low.md")
            }
            return pick(cands, fromPath)
        }
        val key = if (low.endsWith(".md")) low.dropLast(3) else low
        return pick(byKey[key] ?: byKey[low] ?: emptyList<VEntry>(), fromPath)
    }

    private fun pick(c: List<VEntry>, fromPath: String): VEntry? {
        if (c.isEmpty()) return null
        if (c.size == 1) return c[0]
        val dir = fromPath.substringBeforeLast('/', "")
        return c.firstOrNull { it.path.substringBeforeLast('/', "") == dir } ?: c.minByOrNull { it.path.length }
    }

    /** Busca pelo nome do arquivo (notas e imagens primeiro). */
    fun search(q: String, limit: Int = 120): List<VEntry> {
        val n = vnorm(q.trim())
        if (n.isEmpty()) return emptyList()
        return files.filter { vnorm(it.name).contains(n) }
            .sortedWith(compareBy<VEntry>({ !it.isNote && !it.isImage }, { it.path.length }))
            .take(limit)
    }
}

/** Cache pequeno das imagens já decodificadas (miniaturas e imagens das notas). */
object VaultImages {
    private val cache = object : LruCache<String, Bitmap>(24 * 1024 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.allocationByteCount
    }

    fun get(fs: VaultFs, e: VEntry, maxPx: Int): Bitmap? {
        val key = fs.tree.toString() + "|" + e.docId + "|" + maxPx
        cache.get(key)?.let { return it }
        val b = fs.decode(e.docId, maxPx) ?: return null
        cache.put(key, b)
        return b
    }
}

/**
 * Acesso à pasta do vault escolhida pelo usuário no seletor de pastas do Android (Storage Access Framework).
 * Não precisa de permissão ampla de armazenamento: só da pasta escolhida.
 */
class VaultFs(private val ctx: Context, val tree: Uri) {
    private val cr: ContentResolver get() = ctx.contentResolver
    val rootDocId: String = DocumentsContract.getTreeDocumentId(tree)

    fun docUri(docId: String): Uri = DocumentsContract.buildDocumentUriUsingTree(tree, docId)

    /** Conteúdo de uma pasta; esconde arquivos e pastas que começam com ponto (como .obsidian). */
    fun children(dirDocId: String, dirPath: String, sorted: Boolean = true): List<VEntry> {
        val uri = DocumentsContract.buildChildDocumentsUriUsingTree(tree, dirDocId)
        val proj = arrayOf(
            Document.COLUMN_DOCUMENT_ID,
            Document.COLUMN_DISPLAY_NAME,
            Document.COLUMN_MIME_TYPE,
            Document.COLUMN_LAST_MODIFIED,
        )
        val out = ArrayList<VEntry>()
        try {
            cr.query(uri, proj, null, null, null)?.use { c ->
                while (c.moveToNext()) {
                    val name = c.getString(1) ?: continue
                    if (name.startsWith(".")) continue
                    val mime = c.getString(2) ?: ""
                    val path = if (dirPath.isEmpty()) name else "$dirPath/$name"
                    out.add(VEntry(c.getString(0), dirDocId, name, mime, c.getLong(3), mime == Document.MIME_TYPE_DIR, path))
                }
            }
        } catch (e: Exception) {
        }
        return if (sorted) out.sortedWith(compareBy<VEntry>({ !it.isDir }, { vnorm(it.name) })) else out
    }

    /** Percorre o vault inteiro e monta o índice de arquivos. */
    fun buildIndex(): VaultIndex {
        val files = ArrayList<VEntry>()
        val todo = ArrayList<Pair<String, String>>()
        todo.add(rootDocId to "")
        var guard = 0
        while (todo.isNotEmpty() && guard < 20000) {
            val (id, p) = todo.removeAt(todo.lastIndex)
            guard++
            for (e in children(id, p, sorted = false)) {
                if (e.isDir) todo.add(e.docId to e.path) else files.add(e)
            }
        }
        return VaultIndex(files)
    }

    fun readText(docId: String): String? = try {
        cr.openInputStream(docUri(docId))?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
    } catch (e: Exception) {
        null
    }

    fun writeText(docId: String, text: String): Boolean = try {
        cr.openOutputStream(docUri(docId), "wt")?.use { it.write(text.toByteArray(Charsets.UTF_8)) } != null
    } catch (e: Exception) {
        false
    }

    fun createDir(parentDocId: String, name: String): String? = try {
        DocumentsContract.createDocument(cr, docUri(parentDocId), Document.MIME_TYPE_DIR, name)
            ?.let { DocumentsContract.getDocumentId(it) }
    } catch (e: Exception) {
        null
    }

    /** Cria a nota "nome.md" (tipo genérico, para o sistema não acrescentar ".txt") e devolve o id. */
    fun createNote(parentDocId: String, name: String, content: String = ""): String? = try {
        val want = if (name.lowercase().endsWith(".md")) name else "$name.md"
        val uri = DocumentsContract.createDocument(cr, docUri(parentDocId), "application/octet-stream", want)
        if (uri == null) null else {
            var id = DocumentsContract.getDocumentId(uri)
            val real = displayName(id)
            if (real != null && real != want) {
                // se o provedor trocou o nome, tenta acertar
                rename(id, want)?.let { id = it }
            }
            if (content.isNotEmpty()) writeText(id, content)
            id
        }
    } catch (e: Exception) {
        null
    }

    private fun displayName(docId: String): String? = try {
        cr.query(docUri(docId), arrayOf(Document.COLUMN_DISPLAY_NAME), null, null, null)?.use {
            if (it.moveToFirst()) it.getString(0) else null
        }
    } catch (e: Exception) {
        null
    }

    fun rename(docId: String, newName: String): String? = try {
        DocumentsContract.renameDocument(cr, docUri(docId), newName)?.let { DocumentsContract.getDocumentId(it) }
    } catch (e: Exception) {
        null
    }

    fun delete(docId: String): Boolean = try {
        DocumentsContract.deleteDocument(cr, docUri(docId))
    } catch (e: Exception) {
        false
    }

    /** Decodifica a imagem já reduzida para caber em [maxPx] no lado maior (economiza memória). */
    fun decode(docId: String, maxPx: Int): Bitmap? = try {
        val u = docUri(docId)
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        cr.openInputStream(u)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        val longest = max(bounds.outWidth, bounds.outHeight)
        var sample = 1
        while (longest / (sample * 2) >= maxPx) sample *= 2
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        cr.openInputStream(u)?.use { BitmapFactory.decodeStream(it, null, opts) }
    } catch (e: Exception) {
        null
    }

    /** Compartilha o arquivo (imagem ou nota) com outro app, sem copiá-lo para fora do vault. */
    fun shareFile(context: Context, e: VEntry) {
        try {
            val u = docUri(e.docId)
            val send = Intent(Intent.ACTION_SEND).apply {
                type = if (e.mime.isNotBlank() && e.mime != "application/octet-stream") e.mime else if (e.isImage) "image/*" else "*/*"
                putExtra(Intent.EXTRA_STREAM, u)
                clipData = ClipData.newRawUri(e.name, u)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(send, e.name))
        } catch (ex: Exception) {
        }
    }

    /** Abre um arquivo que o launcher não sabe mostrar (PDF, áudio...) num app do sistema. */
    fun openExternal(context: Context, e: VEntry) {
        try {
            val view = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(docUri(e.docId), e.mime.ifBlank { "*/*" })
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(view)
        } catch (ex: Exception) {
        }
    }
}

/** Compartilha texto puro (por exemplo, o conteúdo de uma nota). */
fun shareText(context: Context, title: String, text: String) {
    try {
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(send, title))
    } catch (ex: Exception) {
    }
}
