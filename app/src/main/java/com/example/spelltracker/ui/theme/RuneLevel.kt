package com.example.spelltracker.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun RuneLevel(level: Int) {
    val palette = AppColors
    Box(Modifier.size(50.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.matchParentSize()) {
            val radius = size.minDimension / 2
            val fine = Stroke(.8.dp.toPx())
            drawCircle(palette.accent.copy(alpha = .5f), radius * .83f, style = fine)
            repeat(8) { i ->
                rotate(i * 45f) {
                    drawCircle(
                        palette.accent, if (i % 2 == 0) 1.5.dp.toPx() else 1.dp.toPx(),
                        center.copy(y = radius * .08f),
                    )
                }
            }
            drawCircle(palette.bottom.copy(alpha = .52f), radius * .72f)
        }
        Text(level.toString(), color = palette.accent, fontSize = 20.sp, fontWeight = FontWeight.Bold)
    }
}
