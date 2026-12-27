package com.example.spelltracker.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import com.example.spelltracker.data.ThemeColors

// The editor retains the original RGB. Limit only rendered luminance so light
// foregrounds stay readable even at the brighter end of the gradient.
internal fun readable(rgb: Int, background: Boolean): Color {
    val color = Color(rgb or 0xff000000.toInt())
    val luminance = color.luminance()
    if (if (background) luminance <= .05f else luminance >= .5f) return color
    val end = if (background) Color.Black else Color.White
    var low = 0f
    var high = 1f
    repeat(10) {
        val mid = (low + high) / 2
        val value = lerp(color, end, mid).luminance()
        if (if (background) value <= .05f else value >= .5f) high = mid else low = mid
    }
    return lerp(color, end, high)
}

internal class Palette(colors: ThemeColors) {
    private val classic = colors == ThemeColors.amethyst
    val top = readable(colors.top, true)
    val bottom = readable(colors.bottom, true)
    val card = readable(colors.card, true)
    val accent = readable(colors.accent, false)
    val highlight = readable(colors.highlight, false)
    val primary = if (classic) Color(0xFF7B2FB4) else lerp(Color.Black, highlight, .34f)
    val raised = if (classic) Color(0xFF352648) else lerp(card, highlight, .10f)
    val accentEdge = if (classic) Color(0xFFB8901A) else lerp(accent, card, .18f)
    val cream = if (classic) Color(0xFFF4E4C1) else lerp(accent, Color.White, .5f)
    val text = Color(0xFFF8F3FF)
    val secondaryText = Color(0xFFC4B9D6)
    val muted = if (classic) Color(0xFFA094B6) else secondaryText
    val error = Color(0xFFFF8A9B)
    val outline = if (classic) Color(0xFF524368) else lerp(card, highlight, .25f)
    val used = if (classic) Color(0xFF453854) else lerp(card, highlight, .15f)
    val usedEdge = if (classic) Color(0xFF62516F) else lerp(card, highlight, .4f)
    val mint = Color(0xFF7DE1BE)
    val sky = Color(0xFF83D4FF)
    val gradient = Brush.verticalGradient(listOf(top, bottom))
    val banner = Brush.horizontalGradient(
        if (classic) listOf(Color(0xFF493066), Color(0xFF302344)) else listOf(raised, card)
    )
}
