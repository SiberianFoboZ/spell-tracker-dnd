package com.example.spelltracker.data

import org.junit.Assert.*
import org.junit.Test

class ThemeLibraryTest {
    @Test fun tenClassThemesCoverEveryCasterAndSurviveReload() {
        val expected = Classes.ALL.map { if (it.isThirdCaster) "mystic" else it.id }.toSet()
        assertEquals(expected, ThemeColors.classPresets.keys)
        assertEquals(10, ThemeColors.classPresets.values.distinct().size)
        for ((id, colors) in ThemeColors.classPresets) {
            val library = ThemeLibrary(global = id, personal = mapOf(7L to id))
            val restored = ThemeLibrary.decode(library.encode())
            assertEquals(library, restored)
            assertEquals(colors, restored.active(7L))
            assertEquals(colors, restored.active(null))
        }
    }

    private val saved = SavedTheme("Лес, ночью", ThemeColors(0, 1, 2, 0xff00ff, 0xffffff))
    private val library = ThemeLibrary("night", mapOf(4L to "forest", 5L to "night"), mapOf("night" to saved))

    @Test fun legacyInstallUsesAmethyst() {
        assertEquals(ThemeColors.amethyst, ThemeLibrary.decode(emptyMap<String, String>()).active(null))
    }

    @Test fun preservesColorsNamesAndAssignments() {
        assertEquals(library, ThemeLibrary.decode(library.encode()))
    }

    @Test fun changingGlobalKeepsPersonalChoice() {
        val changed = library.copy(global = "midnight")
        assertEquals(ThemeColors.presets["forest"], changed.active(4L))
        assertEquals(saved.colors, changed.active(5L))
        assertEquals(ThemeColors.presets["midnight"], changed.active(6L))
    }

    @Test fun deletingSharedStyleRestoresDefaults() {
        val changed = library.remove("night")
        assertEquals(ThemeColors.amethyst, changed.active(5L))
        assertEquals(mapOf(4L to "forest"), changed.personal)
        assertTrue(changed.custom.isEmpty())
        assertEquals(changed, changed.remove("forest"))
    }

    @Test fun brokenEntryDoesNotDiscardOtherHeroes() {
        val recovered = ThemeLibrary.decode(library.encode() + ("style.night" to "invalid"))
        assertEquals(ThemeColors.amethyst, recovered.active(5L))
        assertEquals(ThemeColors.presets["forest"], recovered.active(4L))
        assertFalse(recovered.personal.containsKey(5L))
    }

    @Test fun invalidColorsAreRejected() {
        for (invalid in listOf("", "ff", "gggggg", "-00001", "1234567")) {
            assertNull(ThemeColors.parse(List(5) { invalid }))
        }
    }
}
