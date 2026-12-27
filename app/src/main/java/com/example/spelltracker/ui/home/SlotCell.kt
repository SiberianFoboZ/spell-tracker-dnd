package com.example.spelltracker.ui.home

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.dp
import com.example.spelltracker.ui.theme.AppColors

@Composable
internal fun SlotCell(used: Boolean, accent: Color, modifier: Modifier) {
    // A new row starts at its current value, including after scrolling back into view.
    val fill by animateFloatAsState(if (used) 0f else 1f, tween(210), label = "slotFill")
    val palette = AppColors
    Canvas(modifier) {
        val radius = CornerRadius(4.dp.toPx())
        drawRoundRect(palette.used, cornerRadius = radius)
        drawRoundRect(palette.usedEdge, cornerRadius = radius, style = Stroke(1.dp.toPx()))
        if (fill > 0f) {
            scale(.78f + .22f * fill) {
                drawRoundRect(
                    Brush.verticalGradient(listOf(accent, accent.copy(alpha = .74f))),
                    cornerRadius = radius, alpha = fill,
                )
            }
        }
    }
}
