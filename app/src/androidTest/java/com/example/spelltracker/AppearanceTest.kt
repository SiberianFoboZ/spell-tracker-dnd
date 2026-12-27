package com.example.spelltracker

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.semantics.SemanticsActions
import androidx.lifecycle.ViewModelProvider
import com.example.spelltracker.data.SpellStorage
import com.example.spelltracker.data.ThemeColors
import com.example.spelltracker.data.ThemeLibrary
import com.example.spelltracker.ui.theme.ThemeViewModel
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class AppearanceTest {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()

    private fun text(id: Int) = ui.onNodeWithText(ui.activity.getString(id))

    @Test fun selectClassThemeAndPreviewCopy() {
        val vm = ui.runOnIdle { ViewModelProvider(ui.activity)[ThemeViewModel::class.java] }
        val old = vm.library.value
        try {
            ui.runOnIdle { vm.save(ThemeLibrary()) }
            ui.onNodeWithContentDescription(ui.activity.getString(R.string.settings_open_content_description))
                .performClick()
            text(R.string.appearance_title).performClick()
            ui.onNode(hasScrollToIndexAction()).performScrollToKey("mystic")
            text(R.string.appearance_mystic).performScrollTo().performClick()
            ui.runOnIdle { assertEquals("mystic", vm.library.value.global) }
            ui.onNodeWithTag("edit-theme-mystic").performScrollTo().performClick()
            text(R.string.appearance_new).assertIsDisplayed()
            text(R.string.appearance_hex).assertTextContains("2D303A")
            text(R.string.appearance_auto).assertDoesNotExist()
        } finally {
            ui.runOnIdle { vm.save(old) }
        }
    }

    private fun createFromAmethyst() {
        ui.onNode(hasScrollToIndexAction()).performScrollToKey("amethyst")
        ui.onNodeWithTag("edit-theme-amethyst").performScrollTo().performClick()
    }

    @Test fun editCancelSaveAndSwitchCharacters() {
        val vm = ui.runOnIdle { ViewModelProvider(ui.activity)[ThemeViewModel::class.java] }
        val old = vm.library.value
        val storage = SpellStorage.get(ui.activity)
        val previous = checkNotNull(storage.activeCharacterId.value)
        val hero = ui.runOnIdle {
            vm.save(ThemeLibrary())
            storage.addCharacter("Theme Test")
        }
        try {
            ui.onNodeWithContentDescription(ui.activity.getString(R.string.settings_open_content_description))
                .performClick()
            text(R.string.appearance_title).performClick()
            text(R.string.appearance_forest).performScrollTo().performClick()
            createFromAmethyst()
            text(R.string.appearance_name).performTextInput("Custom test")
            text(R.string.appearance_hex).performTextReplacement("FFFFFF")
            text(R.string.appearance_auto).assertExists()
            text(R.string.common_cancel).performScrollTo().performSemanticsAction(SemanticsActions.OnClick)
            text(R.string.appearance_title).assertIsDisplayed()
            ui.runOnIdle { assertEquals(ThemeLibrary(global = "forest"), vm.library.value) }
            ui.onNodeWithText(ui.activity.getString(R.string.appearance_hero,
                storage.characters.value.first { it.id == previous }.name), substring = true)
                .performScrollTo().performClick()
            createFromAmethyst()
            text(R.string.appearance_name).performTextInput("Custom test")
            text(R.string.appearance_hex).performTextReplacement("123456")
            text(R.string.common_save).performScrollTo().performSemanticsAction(SemanticsActions.OnClick)
            ui.runOnIdle {
                assertEquals(0x123456, vm.library.value.active(previous).top)
                storage.setActiveCharacter(hero.id)
            }
            ui.runOnIdle {
                assertEquals(ThemeColors.presets["forest"], vm.library.value.active(vm.heroId.value))
                storage.setActiveCharacter(previous)
            }
            ui.runOnIdle { assertEquals(0x123456, vm.library.value.active(vm.heroId.value).top) }
            val delete = ui.activity.getString(R.string.common_delete)
            ui.onNode(hasScrollToIndexAction()).performScrollToNode(hasText(delete))
            text(R.string.common_delete).performScrollTo().performClick()
            ui.onNode(hasText(delete) and hasAnyAncestor(isDialog())).performClick()
            ui.runOnIdle {
                assertEquals(ThemeLibrary(global = "forest"), vm.library.value)
            }
        } finally {
            ui.runOnIdle {
                storage.setActiveCharacter(previous)
                storage.deleteCharacter(hero.id)
                vm.save(old)
            }
        }
    }
}
