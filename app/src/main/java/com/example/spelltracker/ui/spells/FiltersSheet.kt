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
import com.example.spelltracker.nameRes
import com.example.spelltracker.ui.theme.AppColors
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalFocusManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun FiltersSheet(
    state: SpellsState,
    draft: SpellFilterState,
    edit: (SpellFilterState) -> Unit,
    cancel: () -> Unit,
    apply: () -> Unit,
) {
    var page by rememberSaveable { mutableStateOf<Category?>(null) }
    val sheet = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = cancel,
        sheetState = sheet,
        properties = ModalBottomSheetProperties(shouldDismissOnBackPress = false),
        containerColor = AppColors.bottom,
        contentColor = AppColors.text,
        dragHandle = { BottomSheetDefaults.DragHandle(color = AppColors.muted) },
    ) {
        val focus = LocalFocusManager.current
        val view = LocalView.current
        val overviewScroll = rememberScrollState()
        fun goBack() {
            focus.clearFocus()
            if (page == null) cancel() else page = null
        }
        BackHandler { goBack() }
        Column(Modifier.fillMaxWidth().fillMaxHeight(.93f).padding(horizontal = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (page != null) {
                    IconButton(onClick = ::goBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.common_back))
                    }
                }
                Text(
                    stringResource(page?.title ?: R.string.spells_filter_button),
                    style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f),
                )
                TextButton(onClick = {
                    edit(page?.let { draft.clear(it, state) } ?: draft.reset())
                    view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                }) {
                    Text(stringResource(R.string.book_reset), color = AppColors.accent)
                }
                IconButton(onClick = cancel) {
                    Icon(Icons.Filled.Close, stringResource(R.string.common_close))
                }
            }
            AnimatedContent(
                targetState = page, modifier = Modifier.weight(1f).fillMaxWidth(),
                transitionSpec = {
                    val direction = if (targetState == null) -1 else 1
                    (slideInHorizontally(tween(180)) { it * direction / 5 } + fadeIn(tween(180))) togetherWith
                        fadeOut(tween(100))
                }, label = "filterPage",
            ) { section ->
                if (section == null) {
                    Overview(state, draft, overviewScroll, edit) { page = it }
                } else {
                    Picker(section, state, draft, edit)
                }
            }
            HorizontalDivider(color = AppColors.outline)
            val count = state.previewCount
            Row(
                Modifier.fillMaxWidth().padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (page != null || count == 0) {
                    Text(
                        if (count == 0) stringResource(R.string.book_try_other) else stringResource(R.string.book_matches, count),
                        Modifier.weight(1f).semantics { liveRegion = LiveRegionMode.Polite },
                        style = MaterialTheme.typography.bodyMedium, color = if (count == 0) AppColors.error else AppColors.secondaryText,
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Button(
                    onClick = {
                        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                        if (page == null) apply() else goBack()
                    },
                    modifier = (if (page == null && count > 0) Modifier.fillMaxWidth() else Modifier).heightIn(min = 48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.accent, contentColor = AppColors.bottom),
                ) {
                    Text(if (page == null) stringResource(R.string.book_show, count) else stringResource(R.string.book_done),
                        fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun Overview(
    state: SpellsState, draft: SpellFilterState, scroll: ScrollState,
    edit: (SpellFilterState) -> Unit, open: (Category) -> Unit,
) {
    val tags = selectedTags(draft, state)
    var expanded by rememberSaveable { mutableStateOf<Category?>(null) }
    val shape = RoundedCornerShape(16.dp)
    Column(Modifier.verticalScroll(scroll).padding(vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(Modifier.clip(shape).background(AppColors.card)) {
            CategoryRow(Category.Classes, tags) { open(Category.Classes) }
            if (draft.classIds.any { it in state.subclasses }) {
                CategoryRow(Category.Subclasses, tags) { open(Category.Subclasses) }
            }
            CategoryRow(Category.Schools, tags) { open(Category.Schools) }
        }
        TriRow(stringResource(R.string.spells_filter_section_concentration), draft.concentration, R.string.book_any_f) {
            edit(draft.copy(concentration = it))
        }
        TriRow(stringResource(R.string.spells_filter_section_ritual), draft.ritual, R.string.book_any_m) {
            edit(draft.copy(ritual = it))
        }
        Text(stringResource(R.string.book_extra), style = MaterialTheme.typography.titleMedium, color = AppColors.cream)
        Column(Modifier.clip(shape).background(AppColors.card)) {
            for (category in listOf(Category.Components, Category.Saves)) {
                if (category == Category.Saves && state.saves.isEmpty()) continue
                val showing = expanded == category
                CategoryRow(category, tags, showing) { expanded = if (showing) null else category }
                AnimatedVisibility(showing, enter = fadeIn(tween(160)), exit = fadeOut(tween(80))) {
                    val requester = remember { BringIntoViewRequester() }
                    LaunchedEffect(showing) {
                        if (showing) {
                            withFrameNanos { }
                            requester.bringIntoView()
                        }
                    }
                    Column(Modifier.bringIntoViewRequester(requester)) {
                        if (category == Category.Components) {
                            Text(stringResource(R.string.book_need_all), Modifier.padding(horizontal = 14.dp),
                                color = AppColors.secondaryText, style = MaterialTheme.typography.bodySmall)
                            for (flag in ComponentFlag.entries) {
                                Option(componentName(flag), flag in draft.requiredComponents) {
                                    edit(draft.copy(requiredComponents = draft.requiredComponents.toggle(flag)))
                                }
                            }
                        } else {
                            for (pair in SpellMenuConfig.SAVING_THROWS.map { it.key }.filter { it in state.saves }.chunked(2)) {
                                Row {
                                    for (save in pair) {
                                        Box(Modifier.weight(1f)) {
                                            Option(saveName(save), save in draft.savingThrows, compact = true) {
                                                edit(draft.copy(savingThrows = draft.savingThrows.toggle(save)))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            CategoryRow(Category.Sources, tags) { open(Category.Sources) }
        }
    }
}

@Composable
private fun CategoryRow(category: Category, tags: List<Tag>, expanded: Boolean? = null, onClick: () -> Unit) {
    val choices = tags.filter { it.category == category }
    val summary = when (choices.size) {
        0 -> stringResource(R.string.spells_filter_chip_all)
        1 -> choices.first().title
        else -> stringResource(R.string.book_more_selected, choices.first().title, choices.size - 1)
    }
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).heightIn(min = 52.dp).padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val icon = when (category) {
            Category.Classes -> Icons.Filled.Person
            Category.Subclasses -> Icons.Filled.AccountTree
            Category.Schools -> Icons.Filled.AutoAwesome
            Category.Components -> Icons.Filled.Category
            Category.Saves -> Icons.Filled.Shield
            Category.Sources -> Icons.Filled.AutoStories
        }
        Icon(icon, null, Modifier.size(19.dp), tint = AppColors.highlight)
        Spacer(Modifier.width(10.dp))
        Text(stringResource(category.title), Modifier.weight(1.35f), style = MaterialTheme.typography.bodyMedium)
        Text(summary, Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis,
            textAlign = androidx.compose.ui.text.style.TextAlign.End, style = MaterialTheme.typography.bodySmall,
            color = if (choices.isEmpty()) AppColors.secondaryText else AppColors.accent)
        Icon(when (expanded) {
            null -> Icons.AutoMirrored.Filled.KeyboardArrowRight
            true -> Icons.Filled.KeyboardArrowUp
            false -> Icons.Filled.KeyboardArrowDown
        }, null, tint = AppColors.secondaryText)
    }
}

@Composable
private fun TriRow(title: String, value: TriState, anyLabel: Int, select: (TriState) -> Unit) {
    Column {
        Text(title, style = MaterialTheme.typography.bodyMedium, color = AppColors.text)
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth().background(AppColors.card, RoundedCornerShape(14.dp)).padding(3.dp)) {
            for (choice in listOf(TriState.ANY, TriState.YES, TriState.NO)) {
                val (text, description) = when (choice) {
                    TriState.ANY -> anyLabel to R.string.book_any
                    TriState.YES -> R.string.tri_state_YES to R.string.book_yes
                    TriState.NO -> R.string.tri_state_NO to R.string.book_no
                }
                Choice(stringResource(text), choice == value, stringResource(description, title), Modifier.weight(1f)) {
                    select(choice)
                }
            }
        }
    }
}

@Composable
private fun Picker(
    category: Category, state: SpellsState, draft: SpellFilterState,
    edit: (SpellFilterState) -> Unit,
) {
    var query by rememberSaveable { mutableStateOf("") }
    val shape = RoundedCornerShape(14.dp)
    Column {
        if (category == Category.Subclasses) {
            OutlinedTextField(
                value = query, onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                singleLine = true, shape = shape,
                leadingIcon = { Icon(Icons.Filled.Search, null) },
                placeholder = { Text(stringResource(R.string.book_find_subclass)) },
            )
        }
        if (category == Category.Classes) {
            val ids = state.characterClasses
            val names = buildList { for (id in ids) add(className(id)) }.joinToString(", ")
            Row(
                Modifier.fillMaxWidth().padding(vertical = 8.dp).clip(shape).background(AppColors.raised)
                    .clickable(enabled = ids.isNotEmpty()) { edit(draft.withClasses(ids, state.subclasses)) }
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Filled.Person, null, tint = if (ids.isEmpty()) AppColors.secondaryText else AppColors.accent)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(stringResource(R.string.book_my_classes), color = if (ids.isEmpty()) AppColors.secondaryText else AppColors.accent, fontWeight = FontWeight.Bold)
                    Text(names.ifBlank { stringResource(R.string.book_no_classes) },
                        style = MaterialTheme.typography.bodySmall, color = AppColors.secondaryText)
                }
            }
        }
        LazyColumn(Modifier.fillMaxWidth().weight(1f)) {
            when (category) {
                Category.Classes -> items(Classes.ALL.filter { it.id in state.classCounts }) { info ->
                    Option(stringResource(info.nameRes()), info.id in draft.classIds, state.classCounts[info.id].toString()) {
                        edit(draft.withClasses(draft.classIds.toggle(info.id), state.subclasses))
                    }
                }
                Category.Schools -> items(state.schools.sorted()) { key ->
                    Option(schoolName(key), key in draft.schools) {
                        edit(draft.copy(schools = draft.schools.toggle(key).unlessAll(state.schools)))
                    }
                }
                Category.Sources -> items(SpellMenuConfig.SOURCE_GROUPS.flatMap { it.sources }.filter { it.key in state.sources }) { source ->
                    Option(stringResource(source.tooltipRes), source.key in draft.sources, stringResource(source.labelRes)) {
                        edit(draft.copy(sources = draft.sources.toggle(source.key).unlessAll(state.sources)))
                    }
                }
                Category.Subclasses -> {
                    var any = false
                    for (id in draft.classIds) {
                        val names = state.subclasses[id].orEmpty().filter { it.contains(query.trim(), ignoreCase = true) }
                        if (names.isEmpty()) continue
                        any = true
                        item {
                            Text(className(id), Modifier.padding(vertical = 8.dp), color = AppColors.accent,
                                style = MaterialTheme.typography.titleMedium)
                        }
                        items(names) { name ->
                            Option(name, name in draft.subclassNames) {
                                edit(draft.copy(subclassNames = draft.subclassNames.toggle(name)))
                            }
                        }
                    }
                    if (!any) item { Text(stringResource(R.string.book_try_other), color = AppColors.secondaryText) }
                }
                else -> Unit
            }
        }
    }
}

@Composable
private fun Option(
    name: String, checked: Boolean, detail: String? = null, compact: Boolean = false, toggle: () -> Unit,
) {
    val view = LocalView.current
    val bg by animateColorAsState(if (checked) AppColors.accent.copy(alpha = .09f) else androidx.compose.ui.graphics.Color.Transparent,
        tween(140), label = "checkedOption")
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(bg)
            .toggleable(checked, role = Role.Checkbox) {
                toggle()
                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
            }.heightIn(min = 48.dp).padding(horizontal = if (compact) 6.dp else 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked, null, colors = CheckboxDefaults.colors(
            checkedColor = AppColors.accent, uncheckedColor = AppColors.muted, checkmarkColor = AppColors.bottom,
        ))
        Spacer(Modifier.width(if (compact) 6.dp else 12.dp))
        Text(name, Modifier.weight(1f), style = if (compact) MaterialTheme.typography.bodySmall else MaterialTheme.typography.bodyMedium,
            color = if (checked) AppColors.accent else AppColors.text)
        if (detail != null) Text(detail, Modifier.padding(start = 6.dp), color = AppColors.secondaryText, style = MaterialTheme.typography.labelMedium)
    }
}
