package com.etubi.stitch.functions

import org.jsoup.nodes.Document

private val ruleRegex = Regex("""([^{}]+)\{([^{}]*)\}""")
private val commentRegex = Regex("""/\*[\s\S]*?\*/""")
private val urlRegex = Regex("""url\([^)]*\)""", RegexOption.IGNORE_CASE)
private val colorRegex =
    Regex("""#[0-9a-f]{3,8}\b|rgba?\([^)]*\)|\bblack\b""", RegexOption.IGNORE_CASE)

fun hasCustomDarkBackground(doc: Document): Boolean {
    // Declarations that apply to .wrapper, in cascade order (later wins)
    val declarations = mutableListOf<String>()

    doc.select("style").forEach { style ->
        val css = style.data().replace(commentRegex, "")
        ruleRegex.findAll(css).forEach { match ->
            val (selectors, body) = match.destructured
            val targetsWrapper = selectors.split(',').any {
                it.trim().split(Regex("""[\s>]+""")).last() == ".wrapper"
            }
            if (targetsWrapper) declarations += body.split(';')
        }
    }
    doc.getElementsByClass("wrapper").let { declarations += it.attr("style").split(';') }

    var color: String? = null
    var hasImage = false

    for (declaration in declarations) {
        val property = declaration.substringBefore(':').trim().lowercase()
        val value = declaration.substringAfter(':', "").replace("!important", "").trim()
        if (value.isEmpty()) continue

        when (property) {
            "background-color" -> color = colorRegex.find(value)?.value
            "background-image" -> hasImage = value.contains("url(", ignoreCase = true)
            "background" -> {
                hasImage = value.contains("url(", ignoreCase = true)
                color = colorRegex.find(value.replace(urlRegex, ""))?.value
            }
        }
    }

    return (hasImage && color?.let(::hasOpacity) == true) ||
            color?.let(::isDarkerThanGrey) == true
}

private fun hasOpacity(css: String): Boolean {
    val value = css.lowercase()

    if (value.startsWith("#")) {
        var hex = value.drop(1)
        if (hex.length == 3 || hex.length == 4) {
            hex = hex.map { "$it$it" }.joinToString("")
        }
        return hex.length == 8 && hex.takeLast(2).toIntOrNull(16)?.let { it < 255 } == true
    }

    if (value.startsWith("rgba")) {
        val alpha = value.substringAfterLast(',')
            .substringBefore(')')
            .trim()
            .toFloatOrNull()
        return alpha != null && alpha < 1f
    }

    return false
}

private fun isDarkerThanGrey(css: String): Boolean {
    val value = css.lowercase()
    if (value == "black") return true

    val rgba: List<Float> = if (value.startsWith("#")) {
        var hex = value.drop(1)
        if (hex.length == 3 || hex.length == 4) hex = hex.map { "$it$it" }.joinToString("")
        if (hex.length != 6 && hex.length != 8) return false
        val channels = hex.chunked(2).map { it.toInt(16).toFloat() }
        if (channels.size == 4) channels.take(3) + channels[3] / 255f else channels + 1f
    } else {
        val parts = value.substringAfter('(').substringBefore(')')
            .split(',', ' ', '/')
            .mapNotNull { it.trim().toFloatOrNull() }
        if (parts.size < 3) return false
        if (parts.size == 3) parts + 1f else parts
    }

    val (r, g, b, a) = rgba
    if (a == 0f) return false // fully transparent
    return 0.299f * r + 0.587f * g + 0.114f * b < 0x88
}