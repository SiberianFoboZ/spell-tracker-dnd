package com.example.spelltracker.ui.settings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.spelltracker.ClassNames
import com.example.spelltracker.R
import com.example.spelltracker.data.ThemeColors
import com.example.spelltracker.ui.theme.AppColors
import com.example.spelltracker.ui.theme.Palette
import com.example.spelltracker.ui.theme.ThemeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AppearanceScreen(vm: ThemeViewModel, onBack: () -> Unit) {
    val library by vm.library.collectAsStateWithLifecycle()
    val heroes by vm.characters.collectAsStateWithLifecycle()
    val heroId by vm.heroId.collectAsStateWithLifecycle()
    val hero = heroes.find { it.id == heroId }
    val personal = library.personal[heroId]
    val globalLabel = stringResource(R.string.appearance_global)
    val heroLabel = stringResource(R.string.appearance_hero, hero?.name.orEmpty())
    val names = buildMap {
        put("amethyst", stringResource(R.string.appearance_amethyst))
        put("forest", stringResource(R.string.appearance_forest))
        put("midnight", stringResource(R.string.appearance_midnight))
        library.custom.entries.sortedBy { it.value.name }.forEach { put(it.key, it.value.name) }
        for (id in ThemeColors.classPresets.keys) {
            put(id, stringResource(if (id == "mystic") R.string.appearance_mystic else ClassNames.resFor(id)))
        }
    }
    var forHero by rememberSaveable(heroId) { mutableStateOf(false) }
    var editing by rememberSaveable { mutableStateOf<String?>(null) }
    var deleting by rememberSaveable { mutableStateOf<String?>(null) }
    val source = editing
    val back: () -> Unit = { if (source == null) onBack() else editing = null }
    BackHandler(enabled = source != null, onBack = back)

    @Composable
    fun usage(id: String): String {
        val users = buildList {
            if (library.global == id) add(globalLabel)
            addAll(heroes.filter { library.personal[it.id] == id }.map { it.name })
        }
        return if (users.isEmpty()) stringResource(R.string.appearance_unused)
        else stringResource(R.string.appearance_used, users.joinToString())
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(when {
                    source == null -> R.string.appearance_title
                    source in library.custom -> R.string.appearance_edit
                    else -> R.string.appearance_new
                })) },
                navigationIcon = {
                    IconButton(onClick = back) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.common_back))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AppColors.top),
            )
        },
    ) { padding ->
        val body = Modifier.padding(padding).fillMaxSize().imePadding()
        if (source != null) {
            ThemeEditor(
                body, library, source, names, hero, forHero, usage(source),
                onCancel = back,
                onSave = { vm.save(it); editing = null },
            )
        } else {
            LazyColumn(body, contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item {
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                        .background(AppColors.card).padding(4.dp)) {
                        ScopeTab(globalLabel, names.getValue(library.global), !forHero) { forHero = false }
                        if (hero != null) {
                            ScopeTab(heroLabel, names.getValue(personal ?: library.global), forHero) { forHero = true }
                        }
                    }
                    if (hero != null) {
                        if (personal != null && !forHero) {
                            Text(stringResource(R.string.appearance_override), Modifier.padding(top = 12.dp), color = AppColors.secondaryText)
                        }
                    }
                }
                if (forHero && hero != null) {
                    item {
                        Choice(stringResource(R.string.appearance_inherit, names.getValue(library.global)),
                            personal == null) {
                            vm.save(library.copy(personal = library.personal - hero.id))
                        }
                    }
                }
                items(names.keys.toList(), key = { it }) { id ->
                    if (id == ThemeColors.classPresets.keys.first()) {
                        Text(stringResource(R.string.appearance_classes), Modifier.padding(vertical = 12.dp),
                            style = MaterialTheme.typography.titleMedium, color = AppColors.accent)
                    }
                    val custom = id in library.custom
                    val selected = id == (if (forHero) personal else library.global)
                    val colors = remember(library, id) { Palette(library.colors(id)!!) }
                    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(AppColors.card)) {
                        Row(Modifier.fillMaxWidth().selectable(selected, role = Role.RadioButton) {
                            vm.save(if (forHero && hero != null)
                                library.copy(personal = library.personal + (hero.id to id))
                            else library.copy(global = id))
                        }.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Row(Modifier.background(colors.gradient, RoundedCornerShape(12.dp)).padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                for (c in listOf(colors.card, colors.accent, colors.highlight)) {
                                    Box(Modifier.size(16.dp).background(c, CircleShape))
                                }
                            }
                            Text(names.getValue(id), Modifier.weight(1f).padding(horizontal = 12.dp))
                            RadioButton(selected, null, colors = RadioButtonDefaults.colors(selectedColor = AppColors.accent))
                        }
                        Row(Modifier.padding(horizontal = 8.dp)) {
                            TextButton(onClick = { editing = id }, modifier = Modifier.testTag("edit-theme-$id")) {
                                Text(stringResource(if (custom) R.string.appearance_edit else R.string.appearance_create),
                                    color = AppColors.accent)
                            }
                            if (custom) {
                                TextButton(onClick = { deleting = id }) {
                                    Text(stringResource(R.string.common_delete), color = AppColors.error)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    deleting?.let { id ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text(stringResource(R.string.appearance_delete, names[id].orEmpty())) },
            text = { Text(usage(id) + "\n\n" + stringResource(R.string.appearance_fallback)) },
            confirmButton = {
                TextButton(onClick = { vm.save(library.remove(id)); deleting = null }) {
                    Text(stringResource(R.string.common_delete), color = AppColors.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleting = null }) {
                    Text(stringResource(R.string.common_cancel), color = AppColors.accent)
                }
            },
        )
    }
}

@Composable
internal fun Choice(label: String, selected: Boolean, onSelect: () -> Unit) {
    Row(Modifier.fillMaxWidth().selectable(selected, role = Role.RadioButton, onClick = onSelect)
        .heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
        RadioButton(selected, null, colors = RadioButtonDefaults.colors(selectedColor = AppColors.accent))
        Text(label, Modifier.padding(start = 12.dp))
    }
}

@Composable
private fun RowScope.ScopeTab(label: String, theme: String, selected: Boolean, onClick: () -> Unit) {
    Column(
        Modifier.weight(1f).clip(RoundedCornerShape(12.dp))
            .background(if (selected) AppColors.accent else AppColors.card)
            .selectable(selected, role = Role.Tab, onClick = onClick)
            .padding(12.dp),
    ) {
        Text(label, color = if (selected) AppColors.bottom else AppColors.secondaryText,
            style = MaterialTheme.typography.bodySmall)
        Text(theme, color = if (selected) AppColors.bottom else AppColors.text,
            style = MaterialTheme.typography.titleMedium)
    }
}
