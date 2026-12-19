package com.example.spelltracker.ui.nav

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.spelltracker.R
import com.example.spelltracker.ui.characters.classSummary
import com.example.spelltracker.ui.characters.CharacterSwitcherSheet
import com.example.spelltracker.ui.characters.CharactersViewModel
import com.example.spelltracker.ui.home.HomeScreen
import com.example.spelltracker.ui.home.HomeViewModel
import com.example.spelltracker.ui.hp.HpScreen
import com.example.spelltracker.ui.hp.HpViewModel
import com.example.spelltracker.ui.spells.SpellsScreen
import com.example.spelltracker.ui.theme.AppColors
import kotlinx.coroutines.launch

private enum class Tab(val label: Int, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Resources(R.string.nav_resources, Icons.Filled.AutoAwesome),
    Health(R.string.nav_health, Icons.Filled.Favorite),
    Book(R.string.nav_book, Icons.Filled.AutoStories),
}

@Composable
fun MainScreen(
    onOpenSettings: () -> Unit,
    onOpenSpell: (Long) -> Unit,
    onEditCustomSlot: (Long) -> Unit,
) {
    val characters: CharactersViewModel = viewModel()
    val home: HomeViewModel = viewModel()
    val hp: HpViewModel = viewModel()
    val pager = rememberPagerState { Tab.entries.size }
    val scope = rememberCoroutineScope()
    val focus = LocalFocusManager.current
    val snackbar = remember { SnackbarHostState() }
    var switching by remember { mutableStateOf(false) }
    var resting by remember { mutableStateOf(false) }

    BackHandler(enabled = pager.currentPage != 0) {
        scope.launch { pager.animateScrollToPage(0) }
    }
    LaunchedEffect(pager.currentPage) { focus.clearFocus() }

    Scaffold(
        containerColor = AppColors.BgDark,
        contentColor = AppColors.TextWhite,
        topBar = {
            val state by home.state.collectAsState()
            CharacterBar(characters, state.classLevels, { switching = true }, onOpenSettings)
        },
        snackbarHost = {
            SnackbarHost(snackbar) {
                Snackbar(snackbarData = it, containerColor = AppColors.CardBgLighter, contentColor = AppColors.Gold)
            }
        },
        bottomBar = {
            Column {
                if (pager.currentPage != Tab.Book.ordinal) {
                    OutlinedButton(
                        onClick = { resting = true },
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = AppColors.Gold),
                        border = androidx.compose.foundation.BorderStroke(1.dp, AppColors.GoldDeep),
                    ) {
                        Icon(Icons.Filled.Bed, null)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.rest_title))
                    }
                }
                NavigationBar(containerColor = AppColors.BgPurpleDeep) {
                    Tab.entries.forEach { tab ->
                        NavigationBarItem(
                            selected = pager.currentPage == tab.ordinal,
                            onClick = { scope.launch { pager.animateScrollToPage(tab.ordinal) } },
                            icon = { Icon(tab.icon, null) },
                            label = { Text(stringResource(tab.label)) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = AppColors.BgDark,
                                selectedTextColor = AppColors.Gold,
                                indicatorColor = AppColors.Gold,
                                unselectedIconColor = AppColors.TextGrey,
                                unselectedTextColor = AppColors.TextGrey,
                            ),
                        )
                    }
                }
            }
        },
    ) { padding ->
        HorizontalPager(
            state = pager,
            modifier = Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).imePadding(),
        ) { page ->
            when (Tab.entries[page]) {
                Tab.Resources -> HomeScreen(home, onEditCustomSlot)
                Tab.Health -> HpScreen(hp)
                Tab.Book -> SpellsScreen(viewModel(), onOpenSpell)
            }
        }
    }

    if (switching) CharacterSwitcherSheet(characters) { switching = false }
    RestFeedback(home, hp, snackbar)
    if (resting) RestSheet(home, hp) { resting = false }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CharacterBar(
    characters: CharactersViewModel,
    levels: Map<String, Int>,
    onSwitch: () -> Unit,
    onSettings: () -> Unit,
) {
    val list by characters.characters.collectAsState()
    val activeId by characters.activeCharacterId.collectAsState()
    val name = list.find { it.id == activeId }?.name.orEmpty()
    val classes = classSummary(levels)
    TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(containerColor = AppColors.BgPurpleDeep),
        title = {
            Row(
                Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable(
                    onClickLabel = stringResource(R.string.characters_title),
                    onClick = onSwitch,
                ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Filled.Person, stringResource(R.string.characters_title), tint = AppColors.Gold)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f, fill = false)) {
                    Text(
                        name.ifBlank { stringResource(R.string.characters_default_name) },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold, color = AppColors.TextWhite,
                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        classes.ifEmpty { stringResource(R.string.characters_title) },
                        style = MaterialTheme.typography.bodySmall, color = AppColors.TextGrey,
                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                    )
                }
                Icon(Icons.Filled.KeyboardArrowDown, null, tint = AppColors.Gold)
            }
        },
        actions = {
            IconButton(onClick = onSettings) {
                Icon(Icons.Filled.Settings, stringResource(R.string.settings_open_content_description), tint = AppColors.TextWhite)
            }
        },
    )
}
