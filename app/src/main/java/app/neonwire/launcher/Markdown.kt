package app.neonwire.launcher

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.LinkInteractionListener
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle

/** Blocos de uma nota em Markdown, no estilo do Obsidian. */
sealed class MdBlock {
    class Heading(val level: Int, val text: String) : MdBlock()
    class Para(val text: String) : MdBlock()

    /** Item de lista. task: -1 = não é tarefa, 0 = aberta, 1 = concluída. srcLine = linha no arquivo. */
    class Item(val indent: Int, val marker: String, val task: Int, val text: String, val srcLine: Int) : MdBlock()

    /** Citação; kind != null quando é um callout (> [!note] Título). */
    class Quote(val kind: String?, val title: String, val lines: List<String>) : MdBlock()
    class Code(val lang: String, val text: String) : MdBlock()
    class Table(val rows: List<List<String>>) : MdBlock()
    class Embed(val target: String, val width: Int) : MdBlock()
    class Props(val pairs: List<Pair<String, String>>) : MdBlock()
    object Rule : MdBlock()
}

private val RE_COMMENT = Regex("%%.*?%%", RegexOption.DOT_MATCHES_ALL)
private val RE_PROP = Regex("^([^:\\s][^:]*):\\s*(.*)$")
private val RE_HEAD = Regex("^(#{1,6})\\s+(.*?)\\s*#*\\s*$")
private val RE_RULE = Regex("^\\s*([-*_])(\\s*\\1){2,}\\s*$")
private val RE_ITEM = Regex("^(\\s*)([-*+]|\\d+[.)])\\s+(?:\\[([ xX])]\\s+)?(.*)$")
private val RE_EMBED = Regex("^\\s*!\\[\\[([^\\]]+)]]\\s*$")
private val RE_MDIMG = Regex("^\\s*!\\[[^\\]]*]\\(([^)]+)\\)\\s*$")
private val RE_TABLE_SEP = Regex("^\\s*\\|?\\s*:?-{2,}:?\\s*(\\|\\s*:?-{2,}:?\\s*)*\\|?\\s*$")
private val RE_CALLOUT = Regex("^\\[!([A-Za-z-]+)][+-]?\\s*(.*)$")

private fun tableCells(line: String): List<String> = line.trim().trim('|').split('|').map { it.trim() }

/** Largura pedida num embed: ![[img.png|300]] ou ![[img.png|300x200]]; 0 = automática. */
private fun embedWidth(raw: String): Int {
    val spec = raw.substringAfter('|', "")
    return spec.substringBefore('x').trim().toIntOrNull() ?: 0
}

/** Lê o texto Markdown e devolve os blocos. As linhas do arquivo são preservadas (para marcar tarefas). */
fun parseMarkdown(src: String): List<MdBlock> {
    val norm = src.replace("\r\n", "\n").replace('\r', '\n')
    // comentários %% ... %% somem, mas mantêm as quebras de linha (os números de linha continuam certos)
    val clean = RE_COMMENT.replace(norm) { m -> "\n".repeat(m.value.count { it == '\n' }) }
    val lines = clean.split('\n')
    val out = ArrayList<MdBlock>()
    var i = 0

    // propriedades (frontmatter YAML) no começo
    if (lines.isNotEmpty() && lines[0].trim() == "---") {
        var j = 1
        while (j < lines.size && lines[j].trim() != "---" && lines[j].trim() != "...") j++
        if (j < lines.size) {
            val pairs = ArrayList<Pair<String, String>>()
            for (k in 1 until j) {
                val l = lines[k]
                val m = RE_PROP.find(l)
                if (m != null && !l.startsWith(" ") && !l.startsWith("-")) {
                    pairs.add(m.groupValues[1].trim() to m.groupValues[2].trim())
                } else if (pairs.isNotEmpty() && l.isNotBlank()) {
                    val last = pairs.removeAt(pairs.size - 1)
                    val add = l.trim().removePrefix("-").trim()
                    pairs.add(last.first to (if (last.second.isEmpty()) add else last.second + ", " + add))
                }
            }
            if (pairs.isNotEmpty()) out.add(MdBlock.Props(pairs))
            i = j + 1
        }
    }

    val para = StringBuilder()
    fun flushPara() {
        if (para.isNotEmpty()) {
            out.add(MdBlock.Para(para.toString()))
            para.setLength(0)
        }
    }

    while (i < lines.size) {
        val l = lines[i]
        val t = l.trim()
        if (t.isEmpty()) {
            flushPara(); i++; continue
        }
        if (t.startsWith("```") || t.startsWith("~~~")) {
            flushPara()
            val fence = t.take(3)
            val lang = t.drop(3).trim()
            val sb = StringBuilder()
            i++
            while (i < lines.size && !lines[i].trim().startsWith(fence)) {
                if (sb.isNotEmpty()) sb.append('\n')
                sb.append(lines[i])
                i++
            }
            i++
            out.add(MdBlock.Code(lang, sb.toString()))
            continue
        }
        val hm = RE_HEAD.find(l)
        if (hm != null) {
            flushPara()
            out.add(MdBlock.Heading(hm.groupValues[1].length, hm.groupValues[2]))
            i++; continue
        }
        if (RE_RULE.matches(l)) {
            flushPara(); out.add(MdBlock.Rule); i++; continue
        }
        if ('|' in l && i + 1 < lines.size && RE_TABLE_SEP.matches(lines[i + 1])) {
            flushPara()
            val rows = ArrayList<List<String>>()
            rows.add(tableCells(l))
            i += 2
            while (i < lines.size && '|' in lines[i] && lines[i].isNotBlank()) {
                rows.add(tableCells(lines[i])); i++
            }
            out.add(MdBlock.Table(rows))
            continue
        }
        if (l.trimStart().startsWith(">")) {
            flushPara()
            val q = ArrayList<String>()
            while (i < lines.size && lines[i].trimStart().startsWith(">")) {
                q.add(lines[i].trimStart().removePrefix(">").removePrefix(" "))
                i++
            }
            val cm = if (q.isNotEmpty()) RE_CALLOUT.find(q[0]) else null
            if (cm != null) {
                val kind = cm.groupValues[1].lowercase()
                val title = cm.groupValues[2].ifBlank { kind.replaceFirstChar { it.uppercase() } }
                out.add(MdBlock.Quote(kind, title, q.drop(1)))
            } else {
                out.add(MdBlock.Quote(null, "", q))
            }
            continue
        }
        val im = RE_ITEM.find(l)
        if (im != null) {
            flushPara()
            val indent = im.groupValues[1].sumOf { if (it == '\t') 4 else 1 }
            val box = im.groupValues[3]
            val task = if (box.isEmpty()) -1 else if (box == " ") 0 else 1
            out.add(MdBlock.Item(indent, im.groupValues[2], task, im.groupValues[4], i))
            i++; continue
        }
        val em = RE_EMBED.find(l)
        if (em != null) {
            flushPara()
            val raw = em.groupValues[1]
            out.add(MdBlock.Embed(raw.substringBefore('|').trim(), embedWidth(raw)))
            i++; continue
        }
        val mm = RE_MDIMG.find(l)
        if (mm != null) {
            flushPara()
            out.add(MdBlock.Embed(mm.groupValues[1].substringBefore(" \"").trim().removeSurrounding("<", ">"), 0))
            i++; continue
        }
        if (para.isNotEmpty()) para.append('\n')
        para.append(t)
        i++
    }
    flushPara()
    return out
}

/** Marca ou desmarca a tarefa de uma linha ("- [ ] x" <-> "- [x] x"); devolve a mesma linha se não for tarefa. */
fun toggleTaskLine(line: String): String {
    val m = Regex("^(\\s*(?:[-*+]|\\d+[.)])\\s+\\[)([ xX])(].*)$").find(line) ?: return line
    val now = if (m.groupValues[2] == " ") "x" else " "
    return m.groupValues[1] + now + m.groupValues[3]
}

// ------------------------------------------------------------------ texto em linha

/** Cores e estilo usados para desenhar o texto. */
class MdStyle(
    val text: Color,
    val dim: Color,
    val accent: Color,
    val link: Color,
    val tag: Color,
    val codeBg: Color,
    val codeFg: Color,
)

/** Ações quando o usuário toca num link. */
class MdHandlers(
    val exists: (String) -> Boolean,
    val onWiki: (String) -> Unit,
    val onUrl: (String) -> Unit,
)

private val INLINE = listOf(
    Regex("`([^`\\n]+)`"),
    Regex("!\\[\\[([^\\]\\n]+)]]"),
    Regex("\\[\\[([^\\]\\n]+)]]"),
    Regex("!\\[([^\\]\\n]*)]\\(([^)\\n]+)\\)"),
    Regex("\\[([^\\]\\n]+)]\\(([^)\\n]+)\\)"),
    Regex("\\*\\*(.+?)\\*\\*|__(.+?)__"),
    Regex("~~(.+?)~~"),
    Regex("==(.+?)=="),
    Regex("\\*(?!\\s)(.+?)(?<!\\s)\\*|(?<![\\p{L}\\p{N}_])_(?!\\s)(.+?)(?<!\\s)_(?![\\p{L}\\p{N}_])"),
    Regex("(?<![\\p{L}\\p{N}_/#&])#([\\p{L}\\p{N}_/-]*[\\p{L}_/-][\\p{L}\\p{N}_/-]*)"),
    Regex("https?://[^\\s<>)\\]]+"),
)

/** Converte uma linha de Markdown em texto estilizado, com links tocáveis. */
fun mdInline(src: String, st: MdStyle, h: MdHandlers): AnnotatedString =
    buildAnnotatedString { appendInline(src, st, h) }

private fun AnnotatedString.Builder.link(target: String, label: String, ok: Boolean, st: MdStyle, action: () -> Unit) {
    val style = SpanStyle(color = if (ok) st.link else st.dim, textDecoration = TextDecoration.Underline)
    withLink(LinkAnnotation.Clickable("md", TextLinkStyles(style), LinkInteractionListener { action() })) {
        append(label)
    }
}

private fun AnnotatedString.Builder.appendInline(src: String, st: MdStyle, h: MdHandlers) {
    var i = 0
    while (i < src.length) {
        var best: MatchResult? = null
        var bestK = -1
        for (k in INLINE.indices) {
            val m = INLINE[k].find(src, i) ?: continue
            val b = best
            if (b == null || m.range.first < b.range.first) {
                best = m
                bestK = k
            }
        }
        val m = best
        if (m == null) {
            append(src.substring(i))
            return
        }
        if (m.range.first > i) append(src.substring(i, m.range.first))
        when (bestK) {
            0 -> withStyle(SpanStyle(fontFamily = FontFamily.Monospace, background = st.codeBg, color = st.codeFg)) {
                append(m.groupValues[1])
            }
            1 -> {
                val target = m.groupValues[1].substringBefore('|').trim()
                link(target, "⧉ " + target.substringAfterLast('/'), h.exists(target), st) { h.onWiki(target) }
            }
            2 -> {
                val raw = m.groupValues[1]
                val target = raw.substringBefore('|').trim()
                val label = if ('|' in raw) raw.substringAfter('|').trim() else target.replace("#", " > ")
                link(target, label, h.exists(target), st) { h.onWiki(target) }
            }
            3 -> {
                val url = m.groupValues[2].substringBefore(" \"").trim().removeSurrounding("<", ">")
                val label = m.groupValues[1].ifBlank { url.substringAfterLast('/') }
                link(url, "⧉ $label", h.exists(url), st) { h.onWiki(url) }
            }
            4 -> {
                val url = m.groupValues[2].substringBefore(" \"").trim().removeSurrounding("<", ">")
                link(url, m.groupValues[1], true, st) { h.onUrl(url) }
            }
            5 -> {
                val inner = m.groupValues[1].ifEmpty { m.groupValues[2] }
                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { appendInline(inner, st, h) }
            }
            6 -> withStyle(SpanStyle(textDecoration = TextDecoration.LineThrough, color = st.dim)) {
                appendInline(m.groupValues[1], st, h)
            }
            7 -> withStyle(SpanStyle(background = st.accent.copy(alpha = 0.35f))) {
                appendInline(m.groupValues[1], st, h)
            }
            8 -> {
                val inner = m.groupValues[1].ifEmpty { m.groupValues[2] }
                withStyle(SpanStyle(fontStyle = FontStyle.Italic)) { appendInline(inner, st, h) }
            }
            9 -> withStyle(SpanStyle(color = st.tag)) { append("#" + m.groupValues[1]) }
            else -> {
                val url = m.value
                link(url, url, true, st) { h.onUrl(url) }
            }
        }
        i = m.range.last + 1
    }
}
