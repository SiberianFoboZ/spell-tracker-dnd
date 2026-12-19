package com.example.spelltracker.ui.spells

import android.view.HapticFeedbackConstants
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.spelltracker.R
import com.example.spelltracker.data.*
import com.example.spelltracker.ui.theme.AppColors
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalDensity

@Composable
fun SpellsScreen(viewModel: SpellsViewModel, onOpenSpell: (Long) -> Unit) {
    val state by viewModel.state.collectAsState()
    val filters = state.filters
    val focus = LocalFocusManager.current
    val keyboard = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    val list = rememberLazyListState()
    val levelScroll = rememberScrollState()
    val tagScroll = rememberScrollState()
    LaunchedEffect(filters.level) {
        if (filters.level == null) levelScroll.scrollTo(0)
    }
    val tags = selectedTags(filters, state)
    val view = LocalView.current
    val count = state.visibleSpells.size
    val change: (SpellFilterState) -> Unit = {
        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
        viewModel.setFilters(it)
    }

    Column(Modifier.fillMaxSize().background(AppColors.ScreenGradient)) {
        if (state.isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = AppColors.Gold)
            }
            return@Column
        }
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.weight(1f)) {
                SearchField(filters.search) { viewModel.setFilters(filters.copy(search = it)) }
            }
            Spacer(Modifier.width(8.dp))
            FilledIconButton(
                onClick = {
                    focus.clearFocus()
                    view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                    viewModel.openFilters()
                },
                modifier = Modifier.size(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = if (tags.isEmpty()) AppColors.CardBgLighter else AppColors.Gold,
                    contentColor = if (tags.isEmpty()) AppColors.Gold else AppColors.BgDark,
                ),
            ) {
                BadgedBox(badge = {
                    if (tags.isNotEmpty()) Badge(containerColor = AppColors.BgDark, contentColor = AppColors.Gold) {
                        Text(tags.size.toString())
                    }
                }) {
                    Icon(Icons.Filled.Tune, stringResource(R.string.spells_filter_button))
                }
            }
        }
        Row(
            Modifier.padding(horizontal = 12.dp).fillMaxWidth()
                .background(AppColors.CardBg, RoundedCornerShape(14.dp)).padding(3.dp),
        ) {
            for (only in listOf(false, true)) {
                val selected = state.showPreparedOnly == only
                val label = stringResource(if (only) R.string.spells_prepared_action_only_prepared else R.string.spells_prepared_action_show_all)
                val value = if (only) state.preparedCount else state.allCount
                Choice(
                    text = stringResource(if (only) R.string.book_prepared else R.string.book_all, value),
                    selected = selected, description = label,
                    modifier = Modifier.weight(if (only) 1.75f else 1f),
                ) {
                    focus.clearFocus()
                    viewModel.setPreparedOnly(only)
                }
            }
        }
        if (!keyboard) {
            Row(
                Modifier.horizontalScroll(levelScroll).padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                val all = stringResource(R.string.book_levels)
                for (value in listOf(null) + (0..9)) {
                    Choice(
                        text = value?.toString() ?: all, selected = filters.level == value,
                        description = value?.let { levelLabel(it) } ?: all,
                        modifier = Modifier.widthIn(min = 44.dp),
                    ) {
                        viewModel.setFilters(filters.copy(level = if (filters.level == value) null else value))
                    }
                }
            }
            if (tags.isNotEmpty()) {
                Row(
                    Modifier.horizontalScroll(tagScroll).padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    tags.forEach { tag ->
                        val remove = stringResource(R.string.book_remove, tag.title)
                        InputChip(
                            selected = true,
                            onClick = { change(tag.removed) },
                            label = { Text(tag.title) },
                            trailingIcon = { Icon(Icons.Filled.Close, remove, Modifier.size(16.dp)) },
                            colors = InputChipDefaults.inputChipColors(
                                selectedContainerColor = AppColors.CardBgLighter,
                                selectedLabelColor = AppColors.Cream,
                                selectedTrailingIconColor = AppColors.Gold,
                            ),
                        )
                    }
                }
            }
        }
        LazyColumn(
            state = list, modifier = Modifier.fillMaxWidth().weight(1f),
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (count == 0) {
                item {
                    Column(Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        val noPrepared = state.showPreparedOnly && state.preparedIds.isEmpty()
                        Text(stringResource(if (noPrepared) R.string.spells_empty_no_prepared else R.string.book_empty),
                            color = AppColors.TextGrey)
                        if (state.showPreparedOnly) {
                            TextButton(onClick = { viewModel.setPreparedOnly(false) }) {
                                Text(stringResource(R.string.spells_prepared_action_show_all), color = AppColors.Gold)
                            }
                        }
                        if (filters.hasAny) {
                            TextButton(onClick = { change(filters.reset()) }) {
                                Text(stringResource(R.string.spells_filter_clear), color = AppColors.Gold)
                            }
                        }
                    }
                }
            }
            items(state.visibleSpells, key = { it.id }) { spell ->
                SpellRow(
                    spell, spell.id in state.preparedIds,
                    onToggle = { viewModel.togglePrepared(spell.id) },
                    onClick = { focus.clearFocus(); onOpenSpell(spell.id) },
                )
            }
        }
    }

    state.draft?.let {
        FiltersSheet(state, it, viewModel::editDraft, viewModel::cancelFilters, viewModel::applyFilters)
    }
}

@Composable
internal fun Choice(
    text: String, selected: Boolean, description: String,
    modifier: Modifier = Modifier, onClick: () -> Unit,
) {
    val view = LocalView.current
    val bg by animateColorAsState(if (selected) AppColors.Gold else AppColors.CardBg, tween(150), label = "selection")
    Box(
        modifier.heightIn(min = 44.dp).clip(RoundedCornerShape(11.dp)).background(bg)
            .selectable(selected = selected, role = Role.RadioButton) {
                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                onClick()
            }.semantics { contentDescription = description }.padding(horizontal = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, color = if (selected) AppColors.BgDark else AppColors.TextWhite,
            style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun SearchField(value: String, onChange: (String) -> Unit) {
    val focus = LocalFocusManager.current
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        placeholder = { Text(stringResource(R.string.spells_search_placeholder), color = AppColors.TextGrey) },
        leadingIcon = { Icon(Icons.Filled.Search, null, tint = AppColors.Gold) },
        shape = RoundedCornerShape(16.dp),
        trailingIcon = if (value.isEmpty()) null else ({
            IconButton(onClick = { focus.clearFocus(); onChange("") }) {
                Icon(Icons.Filled.Close, stringResource(R.string.clear_search), tint = AppColors.TextWhite)
            }
        }),
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = AppColors.TextWhite,
            unfocusedTextColor = AppColors.TextWhite,
            focusedBorderColor = AppColors.PurpleLight,
            unfocusedBorderColor = AppColors.Outline,
            cursorColor = AppColors.Gold,
        ),
    )
}

@Composable
private fun SpellRow(
    spell: Spell,
    isPrepared: Boolean,
    onToggle: () -> Unit,
    onClick: () -> Unit,
) {
    val view = LocalView.current
    val label = stringResource(if (isPrepared) R.string.unprepare_spell else R.string.prepare_spell, spell.name)
    val bg by animateColorAsState(if (isPrepared) AppColors.CardBgLighter else AppColors.CardBg,
        tween(180), label = "spellBackground")
    val edge by animateColorAsState(if (isPrepared) AppColors.GoldDeep else AppColors.Outline,
        tween(180), label = "spellOutline")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .border(1.dp, edge, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(
            checked = isPrepared,
            modifier = Modifier.semantics { contentDescription = label },
            onCheckedChange = {
                onToggle()
                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
            },
            colors = CheckboxDefaults.colors(
                checkedColor = AppColors.Gold,
                uncheckedColor = AppColors.TextGreyDark,
                checkmarkColor = AppColors.BgDark,
            ),
        )
        Spacer(Modifier.size(6.dp))
        LevelBadge(spell.level)
        Spacer(Modifier.size(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                spell.name,
                color = AppColors.TextWhite,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            val subtitle = subtitleFor(spell)
            if (subtitle.isNotBlank()) {
                Text(
                    subtitle,
                    color = AppColors.TextGrey,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun subtitleFor(spell: Spell): String {
    val schoolLabel = stringResource(
        SpellMenuConfig.SCHOOLS
            .firstOrNull { it.key == spell.school }?.labelRes ?: R.string.school_unknown
    )
    val flag = if (spell.ritual) stringResource(R.string.spells_subtitle_ritual_suffix) else ""
    return "$schoolLabel$flag"
}

@Composable
private fun LevelBadge(level: Int) {
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(AppColors.PurpleDeep),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            if (level == 0) "0" else romanLevel(level),
            color = AppColors.Gold,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

// =============================================================
// helpers
// =============================================================

@Composable
private fun levelLabel(level: Int): String = when (level) {
    0 -> stringResource(R.string.spells_filter_chip_cantrip)
    else -> stringResource(R.string.spells_filter_chip_level, romanLevel(level))
}

private fun romanLevel(n: Int): String = when (n) {
    1 -> "I"; 2 -> "II"; 3 -> "III"; 4 -> "IV"
    5 -> "V"; 6 -> "VI"; 7 -> "VII"; 8 -> "VIII"; 9 -> "IX"
    else -> n.toString()
}
