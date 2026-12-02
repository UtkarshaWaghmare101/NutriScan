package com.nutriscan.app.ui.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

/**
 * Formats Markdown text containing headers (`###`, `##`), bold (`**`), and italic (`*`)
 * into native Compose styles, stripping out raw syntax so text renders cleanly and beautifully.
 */
@Composable
fun FormattedMarkdownText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = 13.sp,
    fontWeight: FontWeight = FontWeight.Normal,
    lineHeight: TextUnit = 19.sp,
    textAlign: TextAlign = TextAlign.Start,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip
) {
    val annotated = parseMarkdownToAnnotatedString(text)
    Text(
        text = annotated,
        modifier = modifier,
        color = color,
        fontSize = fontSize,
        fontWeight = fontWeight,
        lineHeight = lineHeight,
        textAlign = textAlign,
        maxLines = maxLines,
        overflow = overflow
    )
}

/**
 * Converts markdown headings and inline styles into an AnnotatedString.
 */
fun parseMarkdownToAnnotatedString(raw: String): AnnotatedString {
    return buildAnnotatedString {
        val lines = raw.lines()
        for ((lineIndex, line) in lines.withIndex()) {
            val trimmed = line.trimStart()
            when {
                trimmed.startsWith("### ") -> {
                    pushStyle(SpanStyle(fontWeight = FontWeight.Bold, fontSize = 14.5.sp))
                    appendInlineStyledText(trimmed.removePrefix("### ").trim())
                    pop()
                }
                trimmed.startsWith("## ") -> {
                    pushStyle(SpanStyle(fontWeight = FontWeight.Bold, fontSize = 15.5.sp))
                    appendInlineStyledText(trimmed.removePrefix("## ").trim())
                    pop()
                }
                trimmed.startsWith("# ") -> {
                    pushStyle(SpanStyle(fontWeight = FontWeight.ExtraBold, fontSize = 16.5.sp))
                    appendInlineStyledText(trimmed.removePrefix("# ").trim())
                    pop()
                }
                else -> {
                    appendInlineStyledText(line)
                }
            }

            if (lineIndex < lines.size - 1) {
                append("\n")
            }
        }
    }
}

private fun AnnotatedString.Builder.appendInlineStyledText(raw: String) {
    var i = 0
    val len = raw.length

    while (i < len) {
        // Check for **bold**
        if (i + 1 < len && raw[i] == '*' && raw[i + 1] == '*') {
            val end = raw.indexOf("**", i + 2)
            if (end != -1) {
                val content = raw.substring(i + 2, end)
                pushStyle(SpanStyle(fontWeight = FontWeight.Bold))
                append(content)
                pop()
                i = end + 2
                continue
            }
        }

        // Check for *italic*
        if (raw[i] == '*') {
            val end = raw.indexOf('*', i + 1)
            if (end != -1) {
                val content = raw.substring(i + 1, end)
                pushStyle(SpanStyle(fontStyle = FontStyle.Italic, fontWeight = FontWeight.SemiBold))
                append(content)
                pop()
                i = end + 1
                continue
            }
        }

        // Regular character
        append(raw[i])
        i++
    }
}
