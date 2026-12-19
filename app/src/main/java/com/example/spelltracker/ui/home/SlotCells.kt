package com.example.spelltracker.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun SlotCells(used: Int, total: Int, modifier: Modifier, accent: Color) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(if (total > 10) 1.dp else 3.dp)) {
        repeat(total) { index ->
            SlotCell(accent = accent, used = index >= total - used, modifier = Modifier.weight(1f).height(14.dp))
        }
    }
}
