package com.example.spelltracker.ui.nav

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bed
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.spelltracker.R
import com.example.spelltracker.ui.home.HomeEvent
import com.example.spelltracker.ui.home.HomeViewModel
import com.example.spelltracker.ui.hp.HitDiceSpendDialog
import com.example.spelltracker.ui.hp.HpEvent
import com.example.spelltracker.ui.hp.HpViewModel
import com.example.spelltracker.ui.theme.AppColors
import kotlinx.coroutines.flow.collectLatest

private enum class RestStep { Choose, Short, Long, Dice }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun RestSheet(home: HomeViewModel, hp: HpViewModel, dismiss: () -> Unit) {
    var step by remember { mutableStateOf(RestStep.Choose) }
    val state by hp.state.collectAsState()
    val canSpend = state.hitDice.available > 0 && state.hp.maxHp > 0
    val back = { step = RestStep.Choose }

    when (step) {
        RestStep.Choose -> ModalBottomSheet(
            onDismissRequest = dismiss,
            containerColor = AppColors.bottom,
            contentColor = AppColors.text,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        ) {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
                Text(stringResource(R.string.rest_title), style = MaterialTheme.typography.titleLarge)
                for (short in listOf(true, false)) {
                    Row(
                        Modifier.fillMaxWidth().clickable {
                            step = if (short) RestStep.Short else RestStep.Long
                        }.padding(vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(if (short) Icons.Filled.LocalCafe else Icons.Filled.Bed, null, tint = AppColors.accent)
                        Spacer(Modifier.width(16.dp))
                        Column {
                            Text(
                                stringResource(if (short) R.string.rest_short_title else R.string.rest_long_title),
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                stringResource(if (short) R.string.rest_short_confirm_body else R.string.rest_long_confirm_body),
                                style = MaterialTheme.typography.bodySmall, color = AppColors.secondaryText,
                            )
                        }
                    }
                }
                TextButton(onClick = dismiss, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.common_cancel), color = AppColors.secondaryText)
                }
            }
        }
        RestStep.Short, RestStep.Long -> {
            val short = step == RestStep.Short
            AlertDialog(
                onDismissRequest = back,
                title = {
                    Text(stringResource(if (short) R.string.rest_short_confirm_title else R.string.rest_long_confirm_title))
                },
                text = {
                    Column {
                        Text(stringResource(if (short) R.string.rest_short_confirm_body else R.string.rest_long_confirm_body))
                        if (short && canSpend) {
                            TextButton(onClick = { step = RestStep.Dice }) {
                                Text(stringResource(R.string.rest_with_dice), color = AppColors.accent)
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        if (short) home.shortRest() else home.longRest()
                        dismiss()
                    }) {
                        Text(
                            stringResource(if (short && canSpend) R.string.rest_no_dice else R.string.rest_confirm),
                            color = AppColors.accent,
                        )
                    }
                },
                dismissButton = {
                    TextButton(onClick = dismiss) {
                        Text(stringResource(R.string.common_cancel), color = AppColors.secondaryText)
                    }
                },
                containerColor = AppColors.card,
                titleContentColor = AppColors.text,
                textContentColor = AppColors.secondaryText,
            )
        }
        RestStep.Dice -> HitDiceSpendDialog(
            hd = state.hitDice,
            maxHealable = (state.hp.maxHp - state.hp.currentHp).coerceAtLeast(0),
            onDismiss = { step = RestStep.Short },
            onApply = { count, rolls ->
                hp.spendHitDice(count, rolls)
                home.shortRest()
                dismiss()
            },
        )
    }
}

@Composable
internal fun RestFeedback(home: HomeViewModel, hp: HpViewModel, snackbar: SnackbarHostState) {
    val short = stringResource(R.string.rest_short_done)
    val long = stringResource(R.string.rest_long_done)
    val blocked = stringResource(R.string.arcanum_blocked_short_rest)
    val noMax = stringResource(R.string.hit_dice_no_max_hp)
    val spent = stringResource(R.string.hp_snackbar_hit_dice_spent)
    LaunchedEffect(home) {
        home.events.collectLatest {
            snackbar.showSnackbar(when (it) {
                HomeEvent.ShortRest -> short
                HomeEvent.LongRest -> long
                HomeEvent.ArcanumShortRestBlocked -> blocked
            })
        }
    }
    LaunchedEffect(hp) {
        hp.events.collectLatest {
            snackbar.showSnackbar(when (it) {
                HpEvent.HitDiceBlockedNoMaxHp -> noMax
                is HpEvent.HitDiceSpent -> spent.format(
                    it.healed, it.dieSize, it.rolls.joinToString(", "), it.conTotal, it.count,
                )
            })
        }
    }
}
