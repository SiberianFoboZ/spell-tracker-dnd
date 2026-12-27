package com.example.spelltracker.ui.nav

import android.app.Activity
import com.example.spelltracker.ui.theme.ThemeViewModel
import com.example.spelltracker.ui.settings.AppearanceScreen
import android.app.Application
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.spelltracker.LocaleStorage
import com.example.spelltracker.ui.customslot.EditCustomSlotScreen
import com.example.spelltracker.ui.customslot.EditCustomSlotViewModel
import com.example.spelltracker.ui.detail.SpellDetailScreen
import com.example.spelltracker.ui.detail.SpellDetailViewModel
import com.example.spelltracker.ui.settings.SettingsScreen

@Composable
fun AppNavigation(themes: ThemeViewModel) {
    val nav = rememberNavController()
    val context = LocalContext.current
    val application = context.applicationContext as Application

    NavHost(
        navController = nav,
        startDestination = Routes.HOME,
        enterTransition = {
            slideInHorizontally(
                initialOffsetX = { fullWidth -> fullWidth },
                animationSpec = tween(durationMillis = 300),
            ) + fadeIn(animationSpec = tween(durationMillis = 300))
        },
        exitTransition = {
            slideOutHorizontally(
                targetOffsetX = { fullWidth -> -fullWidth },
                animationSpec = tween(durationMillis = 300),
            ) + fadeOut(animationSpec = tween(durationMillis = 300))
        },
        popEnterTransition = {
            slideInHorizontally(
                initialOffsetX = { fullWidth -> -fullWidth },
                animationSpec = tween(durationMillis = 300),
            ) + fadeIn(animationSpec = tween(durationMillis = 300))
        },
        popExitTransition = {
            slideOutHorizontally(
                targetOffsetX = { fullWidth -> fullWidth },
                animationSpec = tween(durationMillis = 300),
            ) + fadeOut(animationSpec = tween(durationMillis = 300))
        },
    ) {
        composable(Routes.HOME) {
            MainScreen(
                onOpenSettings = { nav.navigate(Routes.SETTINGS) },
                onOpenSpell = { nav.navigate(Routes.spell(it)) },
                onEditCustomSlot = { nav.navigate(Routes.customSlotEdit(it)) },
            )
        }

        composable(Routes.APPEARANCE) {
            AppearanceScreen(themes, onBack = { nav.popBackStack() })
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(
                onAppearance = { nav.navigate(Routes.APPEARANCE) },
                currentTag = currentLocaleTag(context),
                onLanguageSelected = { tag ->
                    LocaleStorage.setTag(context, tag)
                    // Без recreate() Compose-дерево остаётся на старой локали —
                    // переключение визуально не работает до следующего запуска.
                    context.findActivity()?.recreate()
                },
                onBack = { nav.popBackStack() },
            )
        }

        composable(
            route = Routes.SPELL_DETAIL_PATTERN,
            arguments = listOf(navArgument("id") { type = NavType.LongType }),
        ) { backStack ->
            val spellId = backStack.arguments?.getLong("id") ?: 0L
            val factory = SpellDetailViewModel.Factory(application, spellId)
            val vm: SpellDetailViewModel = viewModel(factory = factory)
            SpellDetailScreen(
                viewModel = vm,
                onBack = { nav.popBackStack() },
            )
        }

        composable(
            route = Routes.CUSTOM_SLOT_EDIT_PATTERN,
            arguments = listOf(navArgument("id") { type = NavType.LongType }),
        ) { backStack ->
            val slotId = backStack.arguments?.getLong("id") ?: 0L
            val factory = EditCustomSlotViewModel.Factory(application, slotId)
            val vm: EditCustomSlotViewModel = viewModel(factory = factory)
            EditCustomSlotScreen(
                viewModel = vm,
                onBack = { nav.popBackStack() },
            )
        }
    }
}

/** Константы маршрутов в одном месте, чтобы не было опечаток. */
object Routes {
    const val APPEARANCE               = "appearance"
    const val HOME                     = "home"
    const val SPELL_DETAIL_PATTERN     = "spell/{id}"
    const val CUSTOM_SLOT_EDIT_PATTERN = "customslot/{id}"
    const val SETTINGS                 = "settings"

    fun spell(id: Long): String = "spell/$id"

    /** Этап 20: маршрут на экран редактирования пользовательской ячейки. */
    fun customSlotEdit(id: Long): String = "customslot/$id"
}

/**
 * Текущий per-app locale tag ("ru" / "en" / null если пользователь не выбирал).
 *
 * Читаем из [LocaleStorage] — собственный SharedPreferences, потому что
 * `AppCompatDelegate.getApplicationLocales` на `ComponentActivity` тихо
 * возвращает пустой список (`sContext == null`).
 *
 * Используется в SettingsScreen для подсветки активного radio-пункта.
 */
private fun currentLocaleTag(context: Context): String =
    LocaleStorage.getTag(context) ?: ""

/**
 * Достаём Activity из произвольного [Context] (LocalContext.current
 * может быть ContextWrapper). Нужно для [Activity.recreate] после
 * смены локали в SettingsScreen.
 */
private fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
