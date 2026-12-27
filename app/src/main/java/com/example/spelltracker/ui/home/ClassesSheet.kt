package com.example.spelltracker.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.spelltracker.R
import com.example.spelltracker.data.Classes
import com.example.spelltracker.nameRes
import com.example.spelltracker.ui.theme.AppColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ClassesSheet(
    initial: Map<String, Int>,
    onDismiss: () -> Unit,
    onApply: (Map<String, Int>) -> Unit,
) {
    // Keep a draft until Apply so replacing a level never clears spent slots midway.
    val levels = remember { mutableStateMapOf<String, Int>().apply { putAll(initial) } }
    val ordered = remember { Classes.ALL.sortedByDescending { (initial[it.id] ?: 0) > 0 } }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = AppColors.bottom,
        contentColor = AppColors.text,
    ) {
        Text(stringResource(R.string.manage_levels), Modifier.padding(horizontal = 16.dp),
            style = MaterialTheme.typography.titleLarge)
        LazyColumn(Modifier.weight(1f, fill = false).fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
            items(ordered, key = { it.id }) { info ->
                val name = stringResource(info.nameRes())
                val level = levels[info.id] ?: 0
                Row(Modifier.fillMaxWidth().padding(vertical = 3.dp)
                    .background(if (level > 0) AppColors.raised else AppColors.card, RoundedCornerShape(12.dp))
                    .padding(start = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(name, color = if (level > 0) AppColors.accent else AppColors.text)
                        if (info.factor > 0) {
                            val factor = when {
                                info.factor >= 1 -> R.string.home_class_factor_one
                                info.isThirdCaster -> R.string.home_class_factor_third_up
                                info.roundUp -> R.string.home_class_factor_half_up
                                else -> R.string.home_class_factor_half
                            }
                            Text("×" + stringResource(factor), style = MaterialTheme.typography.labelSmall, color = AppColors.secondaryText)
                        }
                    }
                    IconButton(enabled = level > 0, onClick = { levels[info.id] = level - 1 }) {
                        Icon(Icons.Filled.Remove, stringResource(R.string.remove_level, name))
                    }
                    BasicTextField(
                        value = if (level == 0) "" else level.toString(),
                        onValueChange = { value ->
                            if (value.length <= 2 && value.all { it.isDigit() }) {
                                levels[info.id] = (value.toIntOrNull() ?: 0).coerceAtMost(20)
                            }
                        },
                        modifier = Modifier.size(48.dp).semantics { contentDescription = name },
                        textStyle = MaterialTheme.typography.titleMedium.copy(color = AppColors.accent, textAlign = TextAlign.Center),
                        singleLine = true,
                        cursorBrush = SolidColor(AppColors.accent),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        decorationBox = { field ->
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                if (level == 0) Text("0", color = AppColors.secondaryText)
                                field()
                            }
                        },
                    )
                    IconButton(enabled = level < 20, onClick = { levels[info.id] = level + 1 }) {
                        Icon(Icons.Filled.Add, stringResource(R.string.add_level, name))
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.common_cancel), color = AppColors.secondaryText)
            }
            Button(onClick = { onApply(levels.toMap()) },
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.accent, contentColor = AppColors.bottom)) {
                Text(stringResource(R.string.apply_levels))
            }
        }
    }
}
