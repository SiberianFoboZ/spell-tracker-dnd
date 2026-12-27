package com.example.spelltracker

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.espresso.Espresso.pressBack
import com.example.spelltracker.data.SpellStorage
import com.example.spelltracker.data.HitDiceState
import com.example.spelltracker.data.CustomSlot
import com.example.spelltracker.data.DieType
import com.example.spelltracker.data.RestType
import org.junit.Rule
import org.junit.Test

class NavigationTest {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()

    private fun text(id: Int) = ui.onNodeWithText(ui.activity.getString(id))
    private fun icon(id: Int) = ui.onNodeWithContentDescription(ui.activity.getString(id))

    @Test
    fun backReturnsToResourcesWithoutReplayingTabHistory() {
        text(R.string.nav_resources).assertIsSelected()
        text(R.string.nav_health).performClick()
        text(R.string.nav_book).performClick()
        text(R.string.nav_book).assertIsSelected()
        text(R.string.rest_title).assertDoesNotExist()
        icon(R.string.settings_open_content_description).performClick()
        text(R.string.settings_title).assertIsDisplayed()
        pressBack()
        text(R.string.nav_book).assertIsSelected()
        pressBack()
        text(R.string.nav_resources).assertIsSelected()
    }

    @Test
    fun swipeStopsAtEdgesAndCharacterSheetKeepsCurrentTab() {
        ui.onRoot().performTouchInput { swipeRight() }
        text(R.string.nav_resources).assertIsSelected()
        ui.onRoot().performTouchInput { swipeLeft() }
        text(R.string.nav_health).assertIsSelected()
        icon(R.string.characters_title).performClick()
        text(R.string.characters_create_fab_content_description).assertIsDisplayed()
        pressBack()
        text(R.string.nav_health).assertIsSelected()
        ui.onRoot().performTouchInput { swipeLeft() }
        ui.onRoot().performTouchInput { swipeLeft() }
        text(R.string.nav_book).assertIsSelected()
    }

    @Test
    fun switchingCharacterKeepsHealthOpen() {
        val storage = SpellStorage.get(ui.activity)
        val previous = checkNotNull(storage.activeCharacterId.value)
        val hero = ui.runOnIdle { storage.addCharacter("NavTest Hero") }
        try {
            text(R.string.nav_health).performClick()
            icon(R.string.characters_title).performClick()
            ui.onNodeWithText(hero.name).performClick()
            text(R.string.nav_health).assertIsSelected()
            ui.onNodeWithText(hero.name).assertIsDisplayed()
            ui.runOnIdle { check(storage.activeCharacterId.value == hero.id) }
        } finally {
            ui.runOnIdle {
                storage.setActiveCharacter(previous)
                storage.deleteCharacter(hero.id)
            }
        }
    }

    @Test
    fun bookKeepsSearchAfterDetailAndTabChange() {
        text(R.string.nav_book).performClick()
        ui.waitUntil(15000) { ui.onAllNodes(hasSetTextAction()).fetchSemanticsNodes().isNotEmpty() }
        val query = "кислот"
        ui.onNode(hasSetTextAction()).performTextInput(query)
        ui.onNodeWithText("Брызги кислоты").performClick()
        icon(R.string.common_back).performClick()
        text(R.string.nav_book).assertIsSelected()
        text(R.string.nav_resources).performClick()
        text(R.string.nav_book).performClick()
        ui.onNode(hasSetTextAction()).assertTextContains(query)
    }

    @Test
    fun shortRestRestoresPactWithOrWithoutDice() {
        val storage = SpellStorage.get(ui.activity)
        val previous = checkNotNull(storage.activeCharacterId.value)
        val hero = ui.runOnIdle { storage.addCharacter("Rest Hero") }
        try {
            ui.runOnIdle {
                storage.setActiveCharacter(hero.id)
                storage.setClassLevel("warlock", 3)
                storage.setMaxHp(20)
                storage.setCurrentHp(5)
                storage.updateHitDice(HitDiceState(total = 2))
                storage.usePactSlot()
                check(storage.usedPactSlots.value == 1)
            }
            text(R.string.nav_health).performClick()
            text(R.string.rest_title).performClick()
            text(R.string.rest_short_title).performClick()
            text(R.string.rest_no_dice).performClick()
            ui.runOnIdle {
                check(storage.usedPactSlots.value == 0)
                check(storage.hpAndHitDice.value.hitDice.spent == 0)
                storage.usePactSlot()
            }
            text(R.string.nav_resources).performClick()
            text(R.string.rest_title).performClick()
            text(R.string.rest_short_title).performClick()
            text(R.string.rest_with_dice).performClick()
            text(R.string.hit_dice_roll_button).performClick()
            text(R.string.hit_dice_apply).performClick()
            ui.runOnIdle {
                check(storage.usedPactSlots.value == 0)
                check(storage.hpAndHitDice.value.hitDice.spent == 1)
                check(storage.hpAndHitDice.value.hp.currentHp > 5)
            }
        } finally {
            ui.runOnIdle {
                storage.setActiveCharacter(previous)
                storage.deleteCharacter(hero.id)
            }
        }
    }

    @Test
    fun restRequiresConfirmationOnBothTabs() {
        for (tab in listOf(R.string.nav_resources, R.string.nav_health)) {
            text(tab).performClick()
            text(R.string.rest_title).performClick()
            text(R.string.rest_long_confirm_body).performClick()
            text(R.string.rest_long_confirm_title).assertIsDisplayed()
            text(R.string.common_cancel).performClick()
            text(tab).assertIsSelected()
            text(R.string.rest_title).performClick()
            text(R.string.rest_short_confirm_body).performClick()
            text(R.string.rest_short_confirm_title).assertIsDisplayed()
            text(R.string.common_cancel).performClick()
        }
    }

    private fun withHero(test: (SpellStorage) -> Unit) {
        val storage = SpellStorage.get(ui.activity)
        val previous = checkNotNull(storage.activeCharacterId.value)
        val hero = ui.runOnIdle {
            storage.addCharacter("Resource Hero").also { storage.setActiveCharacter(it.id) }
        }
        try {
            test(storage)
        } finally {
            ui.runOnIdle {
                storage.setActiveCharacter(previous)
                storage.deleteCharacter(hero.id)
            }
        }
    }

    private fun action(id: Int, value: Any) =
        ui.onNodeWithContentDescription(ui.activity.getString(id, value))

    @Test
    fun levelDraftAndLocalUndo() = withHero { storage ->
        ui.runOnIdle {
            storage.applyClassLevels(mapOf("wizard" to 5, "warlock" to 3))
            storage.useSlot(1)
            storage.usePactSlot()
        }
        icon(R.string.manage_levels).performClick()
        val wizard = ui.activity.getString(R.string.class_wizard)
        val input = ui.onNode(hasSetTextAction() and hasContentDescription(wizard))
        input.performTextClearance()
        input.performTextReplacement("6")
        text(R.string.apply_levels).performClick()
        ui.runOnIdle {
            check(storage.getClassLevel("wizard") == 6)
            check(storage.getSlotUsed(1) == 1)
        }
        val name = ui.activity.getString(R.string.home_section_spell_slots) + " I"
        action(R.string.restore_one, name).performClick()
        ui.runOnIdle {
            check(storage.getSlotUsed(1) == 0)
            check(storage.usedPactSlots.value == 1)
        }
        action(R.string.spend_one, name).performClick()
        ui.runOnIdle { check(storage.getSlotUsed(1) == 1) }
    }

    @Test
    fun customResourceCanBeRestoredFromEmpty() = withHero { storage ->
        val name = "Inspiration"
        ui.runOnIdle {
            storage.addCustomSlot(CustomSlot(42, name, 1, 0, DieType.STAR, RestType.SHORT))
        }
        val spend = action(R.string.spend_one, name)
        val restore = action(R.string.restore_one, name)
        restore.assertIsNotEnabled()
        spend.performClick()
        spend.assertIsNotEnabled()
        restore.performClick()
        spend.assertIsEnabled()
        ui.runOnIdle { check(storage.customSlots.value.single().used == 0) }
    }

    @Test
    fun damageUsesTemporaryHpBeforeCurrentHp() = withHero { storage ->
        ui.runOnIdle { storage.editHp(20, 18, 3) }
        text(R.string.nav_health).performClick()
        action(R.string.hp_damage_amount, 5).performClick()
        ui.runOnIdle {
            check(storage.hpAndHitDice.value.hp.currentHp == 16)
            check(storage.hpAndHitDice.value.hp.tempHp == 0)
        }
        action(R.string.hp_heal_amount, 5).performClick()
        ui.runOnIdle { check(storage.hpAndHitDice.value.hp.currentHp == 20) }
    }

    @Test
    fun preparedSpellAndClearSearch() = withHero { storage ->
        text(R.string.nav_book).performClick()
        ui.waitUntil(15000) { ui.onAllNodes(hasSetTextAction()).fetchSemanticsNodes().isNotEmpty() }
        ui.onNode(hasSetTextAction()).performTextInput("кислот")
        val name = "Брызги кислоты"
        action(R.string.prepare_spell, name).performClick()
        action(R.string.unprepare_spell, name).assertIsOn()
        icon(R.string.clear_search).performClick()
        icon(R.string.clear_search).assertDoesNotExist()
        icon(R.string.spells_prepared_action_only_prepared).performClick()
        ui.onNodeWithText(name).assertIsDisplayed()
        action(R.string.unprepare_spell, name).performClick()
        ui.runOnIdle { check(storage.prepared.value.isEmpty()) }
    }

    @Test
    fun lowHealthWarningTracksActualHp() = withHero { storage ->
        ui.runOnIdle { storage.editHp(20, 6, 0) }
        text(R.string.nav_health).performClick()
        text(R.string.low_hp).assertDoesNotExist()
        action(R.string.hp_damage_amount, 1).performClick()
        text(R.string.low_hp).assertIsDisplayed()
        action(R.string.hp_damage_amount, 5).performClick()
        text(R.string.no_hp).assertIsDisplayed()
        action(R.string.hp_damage_amount, 1).assertIsNotEnabled()
        action(R.string.hp_heal_amount, 1).performClick()
        text(R.string.low_hp).assertIsDisplayed()
    }
}
