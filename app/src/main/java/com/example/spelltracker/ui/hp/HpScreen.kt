package com.example.spelltracker.ui.hp

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.TextButton
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.spelltracker.R
import com.example.spelltracker.ui.theme.AppColors

@Composable
fun HpScreen(viewModel: HpViewModel) {
    val state by viewModel.state.collectAsState()
    var showHpEditDialog by remember { mutableStateOf(false) }
    var showHitDiceEditDialog by remember { mutableStateOf(false) }
    val emptyHint = stringResource(R.string.hp_empty_hint)

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(AppColors.ScreenGradient),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        item {
            HpHealthSection(
                state = state,
                onEditClick = { showHpEditDialog = true },
                emptyHint = emptyHint,
                onAdjust = viewModel::adjustCurrentHp,
            )
        }
        item {
            HitDiceSection(state = state, onEditClick = { showHitDiceEditDialog = true })
        }
    }

    if (showHpEditDialog) {
        HpEditDialog(
            hp = state.hp,
            onDismiss = { showHpEditDialog = false },
            onApply = { newMax, newCurrent, newTemp ->
                viewModel.editHp(newMax, newCurrent, newTemp)
                showHpEditDialog = false
            },
        )
    }
    if (showHitDiceEditDialog) {
        HitDiceEditDialog(
            hd = state.hitDice,
            onDismiss = { showHitDiceEditDialog = false },
            onApply = { newHd ->
                viewModel.updateHitDice(newHd)
                showHitDiceEditDialog = false
            },
        )
    }
}

// =============================================================
// Секция «Здоровье»
// =============================================================

@Composable
private fun HpHealthSection(
    state: HpState,
    onEditClick: () -> Unit,
    emptyHint: String,
    onAdjust: (Int) -> Unit,
) {
    Column {
        SectionTitle(R.string.hp_section_hp, onEditClick)
        Spacer(Modifier.height(10.dp))
        if (state.hp.maxHp == 0) {
            EmptyHintCard(text = emptyHint, onClick = onEditClick)
        } else {
            HpCard(state = state, onEditClick = onEditClick)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (damage in listOf(true, false)) {
                    val enabled = if (damage) state.hp.effectiveHp > 0 else state.hp.currentHp < state.hp.maxHp
                    Column(
                        Modifier.weight(1f).background(AppColors.CardBg, RoundedCornerShape(12.dp)).padding(top = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(stringResource(if (damage) R.string.hp_damage else R.string.hp_heal),
                            fontSize = 13.sp, color = AppColors.TextGrey)
                        Row {
                            for (amount in listOf(1, 5)) {
                                val label = stringResource(if (damage) R.string.hp_damage_amount else R.string.hp_heal_amount, amount)
                                TextButton(
                                    modifier = Modifier.weight(1f).semantics { contentDescription = label },
                                    enabled = enabled,
                                    onClick = { onAdjust(if (damage) -amount else amount) },
                                ) {
                                    Text(
                                        (if (damage) "−" else "+") + amount,
                                        color = if (!enabled) AppColors.TextGreyDark else if (damage) AppColors.Error else AppColors.Gold,
                                        fontSize = 18.sp, fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Главная карточка «Здоровье». Клик по любой части → [onEditClick]
 * (открывает модалку редактирования). Большая золотая цифра current
 * визуально доминирует — пользователь видит HP при первом взгляде.
 */
@Composable
private fun HpCard(
    state: HpState,
    onEditClick: () -> Unit,
) {
    val hp = state.hp
    Column(
        modifier = Modifier
            .fillMaxWidth()
            // Этап HP: единый стиль с HomeScreen — RoundedCornerShape(12.dp)
            // (как строки ячеек заклинаний), не 14.dp.
            .clip(RoundedCornerShape(12.dp))
            .background(AppColors.CardBg)
            .border(1.dp, AppColors.Outline, RoundedCornerShape(12.dp))
            .clickable(onClick = onEditClick)
            .padding(horizontal = 16.dp, vertical = 16.dp),
    ) {
        Text(
            text = stringResource(R.string.hp_value_format, hp.currentHp, hp.maxHp),
            color = if (hp.currentHp == 0) AppColors.Error else AppColors.Gold,
            fontSize = 30.sp, lineHeight = 36.sp, fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(12.dp))
        Box(Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)).background(AppColors.SlotUsed)) {
            Box(Modifier.fillMaxWidth(hp.currentHp.toFloat() / hp.maxHp).height(10.dp).background(AppColors.Gold))
        }
        if (hp.tempHp > 0) {
            Spacer(Modifier.height(10.dp))
            TempHpRow(tempHp = hp.tempHp)
        }
    }
}

/**
 * Строка «Временные хиты» внутри карточки. Зелёно-золотая плашка,
 * чтобы отличать от обычных HP. Описание «поглощают урон первыми»
 * помогает игроку не путать temp с обычным исцелением.
 */
@Composable
private fun TempHpRow(tempHp: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            // Этап HP: единый стиль — RoundedCornerShape(8.dp), как у
            // LevelInput'а и подложек на HomeScreen.
            .clip(RoundedCornerShape(8.dp))
            .background(AppColors.CardBgLighter)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.hp_temp_label),
                color = AppColors.TextGrey,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = stringResource(R.string.hp_temp_description),
                color = AppColors.TextGreyDark,
                fontSize = 10.sp,
            )
        }
        Text(
            text = stringResource(R.string.hp_temp_value_format, tempHp),
            color = AppColors.Gold,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

// =============================================================
// Hit Dice
// =============================================================

@Composable
private fun HitDiceSection(
    state: HpState,
    onEditClick: () -> Unit,
) {
    Column {
        SectionTitle(R.string.hp_section_hit_dice, onEditClick)
        Spacer(Modifier.height(10.dp))
        HitDiceCard(
            hd = state.hitDice,
            onEditClick = onEditClick,
        )
    }
}

/**
 * Карточка «Кость здоровья». Содержит:
 *   - Заголовок: тип кубика (например, «1d8»)
 *   - Доступно / всего (например, «5 из 8»)
 *   - conMod (например, «+2»)
 *   - Кнопка «Потратить» — disabled, если available = 0 или maxHp = 0
 *   - Тап по карточке (вне кнопки) — открывает диалог редактирования
 */
@Composable
private fun HitDiceCard(
    hd: com.example.spelltracker.data.HitDiceState,
    onEditClick: () -> Unit,
) {
    val totalText = stringResource(
        R.string.hit_dice_value_total_format,
        hd.total,
        hd.die.name.lowercase(),
    )
    val availableText = stringResource(
        R.string.hit_dice_value_available_format,
        hd.available,
        hd.total,
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            // Этап HP: единый стиль HomeScreen — RoundedCornerShape(12.dp).
            .clip(RoundedCornerShape(12.dp))
            .background(AppColors.CardBg)
            .border(1.dp, AppColors.Outline, RoundedCornerShape(12.dp))
            .clickable(onClick = onEditClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.hit_dice_label_die),
                    color = AppColors.TextGrey,
                    fontSize = 11.sp,
                )
                Text(
                    text = totalText,
                    color = AppColors.Gold,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = availableText,
                    color = if (hd.available > 0) AppColors.TextWhite else AppColors.TextGreyDark,
                    fontSize = 12.sp,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = stringResource(R.string.hit_dice_label_con_mod),
                    color = AppColors.TextGrey,
                    fontSize = 11.sp,
                )
                Text(
                    text = stringResource(R.string.hit_dice_con_mod_format, hd.conMod),
                    color = AppColors.TextWhite,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
        // Кнопка «Потратить» удалена — она дублировала «Короткий
        // отдых» в bottom-bar. Теперь карточка показывает только
        // информацию (тип кубика, available, conMod), а трата
        // выполняется через единую точку входа — кнопку
        // «Короткий отдых» в нижней панели.
    }
}

@Composable
private fun EmptyHintCard(text: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            // Этап HP: единый стиль — RoundedCornerShape(12.dp).
            .clip(RoundedCornerShape(12.dp))
            .background(AppColors.CardBg)
            .border(1.dp, AppColors.Outline, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = AppColors.TextGrey,
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
        )
    }
}

// =============================================================
// Общие helpers
// =============================================================

@Composable
private fun SectionTitle(@androidx.annotation.StringRes textRes: Int, onEdit: () -> Unit) {
    val label = stringResource(textRes)
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = label.uppercase(),
            modifier = Modifier.weight(1f),
            color = AppColors.PurpleLight,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.sp,
        )
        IconButton(onClick = onEdit) {
            Icon(Icons.Filled.Edit, stringResource(R.string.edit_resource, label), tint = AppColors.Gold)
        }
    }
}
