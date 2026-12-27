package com.example.spelltracker.ui.home

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import android.view.HapticFeedbackConstants
import com.example.spelltracker.ui.theme.RuneLevel
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.spelltracker.R
import com.example.spelltracker.data.Classes
import com.example.spelltracker.data.RestType
import com.example.spelltracker.nameRes
import com.example.spelltracker.ui.theme.AppColors

private val ranks = listOf("", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX")

@Composable
fun HomeScreen(viewModel: HomeViewModel, onEditCustomSlot: (Long) -> Unit) {
    val state by viewModel.state.collectAsState()
    var showClasses by remember { mutableStateOf(false) }
    var adding by remember { mutableStateOf(false) }
    val spells = stringResource(R.string.home_section_spell_slots)
    val pact = stringResource(R.string.home_section_pact_magic)
    val arcanums = stringResource(R.string.home_section_arcanums)

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(AppColors.gradient),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        item("classes") { ClassSummary(state) { showClasses = true } }
        if (state.regularSlots.isNotEmpty() || state.pactSlot != null || state.customSlots.isNotEmpty()) {
            item("help") { Hint(stringResource(R.string.resource_help)) }
        } else {
            item("empty") { Hint(stringResource(R.string.home_spell_slots_empty)) }
        }
        state.pactSlot?.let { slot ->
            item("pact") {
                SectionTitle(pact)
                ResourceRow(
                    ranks[slot.level], "$pact ${ranks[slot.level]}", slot.used, slot.total,
                    viewModel::spendPact, viewModel::restorePact, accent = AppColors.highlight,
                )
            }
        }
        if (state.regularSlots.isNotEmpty()) {
            item("spellTitle") { SectionTitle(spells) }
            items(state.regularSlots, key = { "spell-${it.level}" }) { slot ->
                ResourceRow(
                    ranks[slot.level], "$spells ${ranks[slot.level]}", slot.used, slot.total,
                    { viewModel.spendSlot(slot.level) }, { viewModel.restoreSlot(slot.level) },
                )
            }
        }
        if (state.arcanums.isNotEmpty()) {
            item("arcanumTitle") { SectionTitle(arcanums) }
            items(state.arcanums, key = { "arcanum-${it.level}" }) { slot ->
                ResourceRow(
                    ranks[slot.level], "$arcanums ${ranks[slot.level]}", if (slot.used) 1 else 0, 1,
                    { viewModel.setArcanumUsed(slot.level, true) },
                    { viewModel.setArcanumUsed(slot.level, false) }, accent = AppColors.sky,
                )
            }
        }
        item("customTitle") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f)) { SectionTitle(stringResource(R.string.home_section_custom_slots)) }
                IconButton(onClick = { adding = true }) {
                    Icon(Icons.Filled.Add, stringResource(R.string.home_class_add_custom_content_description), tint = AppColors.accent)
                }
            }
        }
        if (state.customSlots.isEmpty()) {
            item("customEmpty") { Hint(stringResource(R.string.home_custom_slots_empty)) }
        }
        items(state.customSlots, key = { "custom-${it.id}" }) { slot ->
            val title = slot.title.ifBlank { stringResource(R.string.home_custom_slot_no_title) }
            ResourceRow(
                slot.die.label, title, slot.used, slot.total,
                { viewModel.spendCustom(slot.id) }, { viewModel.restoreCustom(slot.id) },
                edit = { onEditCustomSlot(slot.id) }, accent = AppColors.mint,
                rest = stringResource(if (slot.restType == RestType.SHORT) R.string.rest_short_title else R.string.rest_long_title),
            )
        }
    }

    if (showClasses) {
        ClassesSheet(state.classLevels, onDismiss = { showClasses = false }) {
            viewModel.applyLevels(it)
            showClasses = false
        }
    }
    if (adding) {
        AddCustomSlotSheet(onDismiss = { adding = false }) {
            viewModel.addCustomSlot(it.copy(id = System.currentTimeMillis()))
            adding = false
        }
    }
}

@Composable
private fun ClassSummary(state: HomeState, open: () -> Unit) {
    val caption = when (val mode = state.spellMode) {
        SpellMode.None -> if (state.warlockLevel > 0) stringResource(R.string.home_section_pact_magic)
                          else stringResource(R.string.manage_levels)
        SpellMode.Multiclass -> stringResource(R.string.home_mode_multiclass)
        is SpellMode.Monoclass -> if (state.pactSlot != null) stringResource(R.string.manage_levels) else stringResource(
            R.string.home_mode_monoclass_format,
            Classes.BY_ID[mode.classId]?.let { stringResource(it.nameRes()) } ?: mode.classId,
        )
    }
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(AppColors.banner)
            .border(1.dp, AppColors.highlight.copy(alpha = .38f), RoundedCornerShape(16.dp))
            .clickable(onClickLabel = stringResource(R.string.manage_levels), onClick = open)
            .padding(horizontal = 14.dp, vertical = 8.dp).heightIn(min = 48.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(caption, color = AppColors.text, fontWeight = FontWeight.Bold)
            if (state.spellMode != SpellMode.None) {
                Text(stringResource(R.string.home_effective_caster_level_caption), color = AppColors.secondaryText, fontSize = 11.sp)
            }
        }
        if (state.spellMode != SpellMode.None) {
            RuneLevel(state.casterLevel)
        }
        Spacer(Modifier.width(16.dp))
        Icon(Icons.Filled.Tune, stringResource(R.string.manage_levels), tint = AppColors.accent)
    }
}

@Composable
private fun SectionTitle(text: String) {
    Row(Modifier.padding(top = 8.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(text.uppercase(), Modifier,
            color = AppColors.cream, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        Spacer(Modifier.width(12.dp))
        HorizontalDivider(Modifier.weight(1f), color = AppColors.outline)
    }
}

@Composable
private fun Hint(text: String) {
    Text(text, Modifier.padding(vertical = 4.dp), color = AppColors.secondaryText, fontSize = 13.sp, lineHeight = 18.sp)
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun ResourceRow(
    badge: String,
    name: String,
    used: Int,
    total: Int,
    spend: () -> Unit,
    restore: () -> Unit,
    edit: (() -> Unit)? = null,
    rest: String? = null,
    accent: Color = AppColors.accent,
) {
    val view = LocalView.current
    val remaining = total - used
    val background by animateColorAsState(
        if (remaining == 0) AppColors.bottom else AppColors.card,
        tween(180), label = "resourceBackground",
    )
    val spendLabel = stringResource(R.string.spend_one, name)
    val available = stringResource(R.string.available_count, remaining, total)
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(background)
        .border(1.dp, AppColors.outline.copy(alpha = .55f), RoundedCornerShape(12.dp))) {
        if (edit != null) {
            Row(
                Modifier.fillMaxWidth().combinedClickable(onClick = edit, onLongClick = edit).padding(start = 14.dp, end = 12.dp, top = 6.dp).heightIn(min = 48.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(name, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.SemiBold)
                    if (rest != null) Text(rest, fontSize = 12.sp, lineHeight = 16.sp, color = AppColors.secondaryText)
                }
                Icon(Icons.Filled.Edit, stringResource(R.string.edit_resource, name), tint = AppColors.accent)
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(
                Modifier.weight(1f).heightIn(min = 52.dp)
                    .combinedClickable(
                        enabled = remaining > 0,
                        onClick = {
                            if (remaining > 0) {
                                spend()
                                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                            }
                        },
                        onLongClick = edit,
                    )
                    .semantics { contentDescription = spendLabel; stateDescription = available }
                    .padding(start = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.width(44.dp), contentAlignment = Alignment.Center) {
                    Text(badge, fontWeight = FontWeight.Bold, color = accent)
                }
                SlotCells(used, total, Modifier.weight(1f), accent)
                Text(
                    "$remaining / $total",
                    modifier = Modifier.padding(horizontal = 10.dp),
                    color = if (remaining == 0) AppColors.secondaryText else AppColors.text,
                    fontSize = 14.sp, fontWeight = FontWeight.Bold,
                )
            }
            IconButton(enabled = used > 0, onClick = {
                restore()
                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
            }) {
                Icon(Icons.AutoMirrored.Filled.Undo, stringResource(R.string.restore_one, name),
                    tint = if (used > 0) AppColors.accent else AppColors.muted)
            }
        }
    }
}
