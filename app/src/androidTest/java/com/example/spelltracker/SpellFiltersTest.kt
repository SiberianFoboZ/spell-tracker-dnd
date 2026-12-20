package com.example.spelltracker

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.espresso.Espresso.pressBack
import com.example.spelltracker.data.SpellStorage
import org.junit.Rule
import org.junit.Test

class SpellFiltersTest {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()

    private fun label(id: Int, vararg args: Any) = ui.activity.getString(id, *args)
    private fun text(id: Int, vararg args: Any) = ui.onNodeWithText(label(id, *args))
    private fun icon(id: Int, vararg args: Any) = ui.onNodeWithContentDescription(label(id, *args))
    private fun openBook() {
        text(R.string.nav_book).performClick()
        ui.waitUntil(15000) { ui.onAllNodes(hasSetTextAction()).fetchSemanticsNodes().isNotEmpty() }
    }

    @Test
    fun previewMatchesListAndTagsCanBeRemoved() {
        openBook()
        text(R.string.book_all, 487).assertIsDisplayed()
        icon(R.string.spells_filter_chip_level, "III").performClick()
        icon(R.string.spells_filter_button).performClick()
        text(R.string.book_classes).performClick()
        text(R.string.class_wizard).performClick()
        text(R.string.book_matches, 49).assertIsDisplayed()
        pressBack()
        icon(R.string.book_no, label(R.string.spells_filter_section_concentration)).performClick()
        text(R.string.book_show, 24).performClick()
        text(R.string.book_all, 24).assertIsDisplayed()
        icon(R.string.book_remove, label(R.string.book_no_concentration)).performClick()
        text(R.string.book_all, 49).assertIsDisplayed()
        icon(R.string.spells_filter_chip_level, "III").performClick()
        text(R.string.book_all, 324).assertIsDisplayed()
        icon(R.string.book_remove, label(R.string.class_wizard)).performClick()
        text(R.string.book_all, 487).assertIsDisplayed()
    }

    @Test
    fun cancelLeavesListUntouchedAndResetKeepsQuery() {
        openBook()
        icon(R.string.spells_filter_button).performClick()
        text(R.string.book_sources).performScrollTo().performClick()
        text(R.string.source_PHB_label).performClick()
        text(R.string.book_done).performClick()
        icon(R.string.common_close).performClick()
        text(R.string.book_all, 487).assertIsDisplayed()
        ui.onNode(hasSetTextAction()).performTextInput("кислот")
        icon(R.string.spells_filter_button).performClick()
        text(R.string.book_schools).performClick()
        text(R.string.school_DIVINATION).performClick()
        text(R.string.book_reset).performClick()
        text(R.string.book_done).performClick()
        text(R.string.book_reset).performClick()
        text(R.string.book_show, 2).performClick()
        ui.onNode(hasSetTextAction()).assertTextContains("кислот")
        ui.onNodeWithText("Брызги кислоты").assertIsDisplayed()
    }

    @Test
    fun characterShortcutSubclassSearchAndParentRemoval() {
        val storage = SpellStorage.get(ui.activity)
        val previous = checkNotNull(storage.activeCharacterId.value)
        val hero = ui.runOnIdle {
            storage.addCharacter("Filter Hero").also {
                storage.setActiveCharacter(it.id)
                storage.applyClassLevels(mapOf("sorcerer" to 4, "wizard" to 2))
            }
        }
        try {
            openBook()
            icon(R.string.spells_filter_button).performClick()
            text(R.string.book_classes).performClick()
            text(R.string.book_my_classes).performClick()
            text(R.string.class_wizard).assertIsOn()
            text(R.string.class_sorcerer).assertIsOn()
            text(R.string.book_done).performClick()
            text(R.string.book_subclasses).performClick()
            ui.onAllNodes(hasSetTextAction()).onLast().performTextInput("Завод")
            ui.onNodeWithText("Заводная Душа").performClick()
            text(R.string.book_done).performClick()
            text(R.string.book_show, 10).performClick()
            text(R.string.book_all, 10).assertIsDisplayed()
            icon(R.string.book_remove, label(R.string.class_sorcerer)).performClick()
            text(R.string.book_all, 324).assertIsDisplayed()
            icon(R.string.book_remove, "Заводная Душа").assertDoesNotExist()
        } finally {
            ui.runOnIdle {
                storage.setActiveCharacter(previous)
                storage.deleteCharacter(hero.id)
            }
        }
    }

    @Test
    fun expandedCriteriaAndNoResultsCanBeReset() {
        val storage = SpellStorage.get(ui.activity)
        val previous = checkNotNull(storage.activeCharacterId.value)
        val hero = ui.runOnIdle {
            storage.addCharacter("Empty Book").also { storage.setActiveCharacter(it.id) }
        }
        try {
            checkExpandedFilters()
        } finally {
            ui.runOnIdle {
                storage.setActiveCharacter(previous)
                storage.deleteCharacter(hero.id)
            }
        }
    }

    private fun checkExpandedFilters() {
        openBook()
        icon(R.string.spells_filter_button).performClick()
        text(R.string.book_components).performScrollTo().performClick()
        text(R.string.book_consumed).performScrollTo().performClick()
        text(R.string.book_saves).performScrollTo().performClick()
        text(R.string.saving_throw_CHA).performScrollTo().performClick()
        text(R.string.book_reset).performClick()
        text(R.string.book_show, 487).performClick()
        icon(R.string.spells_prepared_action_only_prepared).performClick()
        icon(R.string.spells_filter_button).performClick()
        text(R.string.book_try_other).assertIsDisplayed()
        pressBack()
        text(R.string.spells_empty_no_prepared).assertIsDisplayed()
        icon(R.string.spells_prepared_action_show_all).performClick()
        text(R.string.book_all, 487).assertIsDisplayed()
    }
}
