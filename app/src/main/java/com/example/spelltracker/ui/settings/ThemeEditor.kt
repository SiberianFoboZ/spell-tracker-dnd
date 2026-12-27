package com.example.spelltracker.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.spelltracker.R
import com.example.spelltracker.data.Character
import com.example.spelltracker.data.SavedTheme
import com.example.spelltracker.data.ThemeColors
import com.example.spelltracker.data.ThemeLibrary
import com.example.spelltracker.data.hexRgb
import com.example.spelltracker.ui.home.SlotCell
import com.example.spelltracker.ui.theme.AppColors
import com.example.spelltracker.ui.theme.SpellTrackerTheme
import java.util.UUID
import kotlin.math.roundToInt

private enum class Target { Library, App, Hero }

@Composable
internal fun ThemeEditor(
    modifier: Modifier, library: ThemeLibrary, source: String, names: Map<String, String>,
    hero: Character?, forHero: Boolean, usage: String, onCancel: () -> Unit,
    onSave: (ThemeLibrary) -> Unit,
) {
    val original = library.colors(source)!!
    val existing = library.custom[source]
    var name by rememberSaveable { mutableStateOf(existing?.name.orEmpty()) }
    var fields by rememberSaveable { mutableStateOf(original.values().map { it.hexRgb() }) }
    var solid by rememberSaveable { mutableStateOf(original.top == original.bottom) }
    var index by rememberSaveable { mutableIntStateOf(0) }
    var target by rememberSaveable {
        mutableStateOf(when {
            existing != null -> Target.Library
            forHero -> Target.Hero
            else -> Target.App
        })
    }
    val values = if (solid) fields.mapIndexed { i, s -> if (i == 1) fields[0] else s } else fields
    val draft = ThemeColors.parse(values)
    val preview = ThemeColors.parse(values.mapIndexed { i, s ->
        if (s.length == 6) s else original.values()[i].hexRgb()
    }) ?: original
    val duplicate = names.any { (id, n) -> id != source && n.equals(name.trim(), true) }
        || existing == null && names.getValue(source).equals(name.trim(), true)
    val valid = !duplicate && name.isNotBlank() && draft != null

    fun save(copy: Boolean) {
        val id = if (copy) UUID.randomUUID().toString() else source
        var title = name.trim()
        if (copy && existing != null && existing.name.equals(title, true)) {
            var suffix = 2
            while (names.values.any { it.equals(title, true) }) title = "${name.trim()} (${suffix++})"
        }
        val updated = library.copy(custom = library.custom + (id to SavedTheme(title, draft ?: return)))
        onSave(when (target) {
            Target.Library -> updated
            Target.App -> updated.copy(global = id)
            Target.Hero -> updated.copy(personal = updated.personal + ((hero?.id ?: return) to id))
        })
    }

    BoxWithConstraints(modifier) {
        val pin = maxHeight >= 460.dp
        Column(Modifier.fillMaxSize()) {
            if (pin) Preview(preview)
            Column(Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (!pin) Preview(preview)
                if (existing != null) Text(usage, color = AppColors.secondaryText)
                OutlinedTextField(
                    name, { if (it.length <= 40) name = it }, Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.appearance_name)) },
                    singleLine = true, isError = duplicate,
                    colors = fieldColors(),
                )
                if (duplicate) Text(stringResource(R.string.appearance_duplicate), color = AppColors.error)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.appearance_solid), Modifier.weight(1f))
                    Switch(solid, { solid = it; if (it && index == 1) index = 0 },
                        colors = SwitchDefaults.colors(checkedTrackColor = AppColors.accent,
                            checkedThumbColor = AppColors.bottom, uncheckedThumbColor = AppColors.secondaryText,
                            uncheckedTrackColor = AppColors.card, uncheckedBorderColor = AppColors.outline))
                }
                val labels = listOf(R.string.appearance_top, R.string.appearance_bottom,
                    R.string.appearance_card, R.string.appearance_accent, R.string.appearance_highlight)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    labels.forEachIndexed { i, label ->
                        if (i != 1 || !solid) {
                            val description = stringResource(label)
                            Box(Modifier.size(48.dp).clip(CircleShape)
                                .clickable { index = i }
                                .semantics { contentDescription = description }
                                .border(if (i == index) 3.dp else 1.dp,
                                    if (i == index) AppColors.accent else AppColors.secondaryText, CircleShape)
                                .padding(5.dp).background(rgb(preview.values()[i]), CircleShape))
                        }
                    }
                }
                Text(stringResource(labels[index]), color = AppColors.accent)
                key(index) {
                    ColorControls(fields[index], preview.values()[index], index) { hex ->
                        fields = fields.toMutableList().also { it[index] = hex }
                    }
                }
                Text(stringResource(R.string.appearance_target), color = AppColors.accent)
                Choice(stringResource(R.string.appearance_library), target == Target.Library) { target = Target.Library }
                Choice(stringResource(R.string.appearance_global), target == Target.App) { target = Target.App }
                if (hero != null) {
                    Choice(stringResource(R.string.appearance_hero, hero.name), target == Target.Hero) { target = Target.Hero }
                    if (target == Target.App && hero.id in library.personal) {
                        Text(stringResource(R.string.appearance_override))
                    }
                }
                val buttons = ButtonDefaults.buttonColors(containerColor = AppColors.accent, contentColor = AppColors.bottom)
                Button({ save(existing == null) }, Modifier.fillMaxWidth(), enabled = valid, colors = buttons) {
                    Text(stringResource(R.string.common_save))
                }
                if (existing != null) {
                    Button({ save(true) }, Modifier.fillMaxWidth(), enabled = valid, colors = buttons) {
                        Text(stringResource(R.string.appearance_copy))
                    }
                }
                TextButton(onCancel, Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.common_cancel), color = AppColors.accent)
                }
            }
        }
    }
}

private fun rgb(value: Int) = Color(value or 0xff000000.toInt())

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = AppColors.accent, focusedLabelColor = AppColors.accent,
    cursorColor = AppColors.accent, unfocusedBorderColor = AppColors.secondaryText,
)

@Composable
private fun ColorControls(hex: String, value: Int, index: Int, update: (String) -> Unit) {
    OutlinedTextField(hex, {
        val input = it.removePrefix("#")
        if (input.length <= 6 && input.all { digit -> digit in "0123456789abcdefABCDEF" }) update(input)
    }, Modifier.fillMaxWidth(), singleLine = true, prefix = { Text("#") },
        label = { Text(stringResource(R.string.appearance_hex)) },
        isError = hex.length != 6, colors = fieldColors())
    if (hex.length != 6) Text(stringResource(R.string.appearance_invalid), color = AppColors.error)
    val samples = remember(index) {
        ThemeColors.presets.values.map { it.values()[index] }.distinct()
    }
    Row(Modifier.horizontalScroll(rememberScrollState())) {
        for (sample in samples) {
            Box(Modifier.size(48.dp).clip(CircleShape).clickable { update(sample.hexRgb()) }
                .semantics { contentDescription = "#${sample.hexRgb()}" }.padding(6.dp)
                .border(1.dp, AppColors.secondaryText, CircleShape).background(rgb(sample), CircleShape))
        }
    }
    listOf(R.string.appearance_red, R.string.appearance_green, R.string.appearance_blue).forEachIndexed { i, label ->
        val shift = (2 - i) * 8
        val channel = (value shr shift) and 255
        val description = stringResource(label)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(description, Modifier.weight(1f))
            Slider(channel.toFloat(), {
                val cleared = value and (255 shl shift).inv()
                update((cleared or (it.roundToInt() shl shift)).hexRgb())
            }, Modifier.weight(2f).semantics { contentDescription = description }, valueRange = 0f..255f,
                colors = SliderDefaults.colors(thumbColor = AppColors.accent, activeTrackColor = AppColors.accent,
                    inactiveTrackColor = AppColors.outline))
            Text(channel.toString(), Modifier.width(38.dp))
        }
    }
}

@Composable
private fun Preview(colors: ThemeColors) {
    SpellTrackerTheme(colors) {
        val p = AppColors
        val adjusted = listOf(p.top, p.bottom, p.card, p.accent, p.highlight)
            .map { it.toArgb() and 0xffffff } != colors.values()
        Column(Modifier.fillMaxWidth().background(p.gradient).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth().background(p.card, RoundedCornerShape(14.dp)).padding(12.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(stringResource(R.string.appearance_slots), Modifier.weight(1f), color = p.text)
                repeat(4) { SlotCell(it == 3, p.accent, Modifier.size(22.dp)) }
            }
            Text(stringResource(R.string.low_hp) + " · 8 / 32", color = p.error)
            Text("✓ " + stringResource(R.string.appearance_preview), color = p.highlight)
            if (adjusted) Text(stringResource(R.string.appearance_auto), color = p.text,
                style = MaterialTheme.typography.bodySmall)
        }
    }
}
