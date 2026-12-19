package com.example.spelltracker.data

import org.junit.Assert.*
import org.junit.Test

class ClassFilterTest {
    private val spell = Spell(
        id = 1L, name = "Сигнал тревоги", nameEng = "Alarm", source = "PHB", sourceGroup = "OFFICAL",
        level = 1, school = "ABJURATION", ritual = true, concentration = false,
        timecast = "", distance = "", duration = "", componentV = true, componentS = true,
        componentM = true, materialConsumed = false, materialDesc = "", descriptionHtml = "",
        upperLevel = "", url = "", classes = "wizard,ranger,artificer", subclasses = "Клятва Смотрителей,Заводная Душа",
        subclassParents = "paladin,sorcerer", races = "", savingThrows = "",
    )

    @Test fun subclassCanGrantSpellsOutsideBaseList() {
        val f = SpellFilterState(classIds = setOf("sorcerer"))
        assertFalse(ClassFilter.matches(spell, f))
        assertTrue(ClassFilter.matches(spell, f.copy(subclassNames = setOf("Заводная Душа"))))
        assertFalse(ClassFilter.matches(spell, f.copy(subclassNames = setOf("Клятва Смотрителей"))))
    }

    @Test fun clearingParentsRemovesOnlyIncompatibleSubclasses() {
        val index = mapOf("paladin" to setOf("Клятва Смотрителей"), "sorcerer" to setOf("Заводная Душа"))
        val f = SpellFilterState(classIds = index.keys, subclassNames = index.values.flatten().toSet())
        assertEquals(index["sorcerer"], f.withClasses(setOf("sorcerer"), index).subclassNames)
        assertFalse(f.withClasses(emptySet(), index).hasAny)
    }

    @Test fun resetKeepsSearchAndDropsAllConstraints() {
        val f = SpellFilterState(level = 4, sources = setOf("TCE"), schools = setOf("EVOCATION"),
            concentration = TriState.YES, search = "  СИГНАЛ ")
        assertFalse(ClassFilter.matches(spell, f))
        assertEquals(SpellFilterState(search = f.search), f.reset())
        assertTrue(ClassFilter.matches(spell, f.reset()))
    }

    @Test fun componentsRequireAllSelectedFlags() {
        val f = SpellFilterState(requiredComponents = setOf(ComponentFlag.V, ComponentFlag.S))
        assertTrue(ClassFilter.matches(spell, f))
        assertFalse(ClassFilter.matches(spell, f.copy(requiredComponents = f.requiredComponents + ComponentFlag.RC)))
    }

    @Test fun normalizedSavingThrowsMatchAnySelectedAbility() {
        val f = SpellFilterState(savingThrows = setOf("Телосложение", "Сила"))
        assertTrue(ClassFilter.matches(spell.copy(savingThrows = "Мудрости,Силы"), f))
        assertTrue(ClassFilter.matches(spell.copy(savingThrows = "Телосложения или в"), f))
        assertFalse(ClassFilter.matches(spell.copy(savingThrows = "Интеллекта,Ловкости"), f))
    }

    @Test fun noPartialClassOrSubclassMatches() {
        assertFalse(ClassFilter.matches(spell, SpellFilterState(classIds = setOf("art"))))
        assertFalse(ClassFilter.matches(spell, SpellFilterState(classIds = setOf("sorcerer"), subclassNames = setOf("Душа"))))
    }
}
