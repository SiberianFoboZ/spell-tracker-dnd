package com.example.spelltracker.ui.spells

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.spelltracker.R
import com.example.spelltracker.data.*
import com.example.spelltracker.nameRes

internal enum class Category(val title: Int) {
    Classes(R.string.book_classes),
    Subclasses(R.string.book_subclasses),
    Schools(R.string.book_schools),
    Sources(R.string.book_sources),
    Components(R.string.book_components),
    Saves(R.string.book_saves),
}

internal fun <T> Set<T>.toggle(value: T) = if (value in this) this - value else this + value

internal fun <T> Set<T>.unlessAll(options: Set<T>) = if (this == options) emptySet() else this

internal fun SpellFilterState.clear(category: Category, state: SpellsState) = when (category) {
    Category.Classes -> withClasses(emptySet(), state.subclasses)
    Category.Subclasses -> copy(subclassNames = emptySet())
    Category.Schools -> copy(schools = emptySet())
    Category.Sources -> copy(sources = emptySet())
    Category.Components -> copy(requiredComponents = emptySet())
    Category.Saves -> copy(savingThrows = emptySet())
}

internal data class Tag(val title: String, val removed: SpellFilterState, val category: Category? = null)

@Composable
internal fun className(id: String) = Classes.BY_ID[id]?.let { stringResource(it.nameRes()) } ?: id

@Composable
internal fun schoolName(id: String) =
    SpellMenuConfig.SCHOOLS.find { it.key == id }?.let { stringResource(it.labelRes) } ?: id

@Composable
internal fun saveName(id: String) =
    SpellMenuConfig.SAVING_THROWS.find { it.key == id }?.let { stringResource(it.labelRes) } ?: id

@Composable
internal fun componentName(flag: ComponentFlag) = stringResource(when (flag) {
    ComponentFlag.V -> R.string.book_verbal
    ComponentFlag.S -> R.string.book_somatic
    ComponentFlag.M -> R.string.book_material
    ComponentFlag.RC -> R.string.book_consumed
})

@Composable
internal fun selectedTags(f: SpellFilterState, state: SpellsState): List<Tag> = buildList {
    for (id in f.classIds) add(Tag(className(id), f.withClasses(f.classIds - id, state.subclasses), Category.Classes))
    for (name in f.subclassNames) add(Tag(name, f.copy(subclassNames = f.subclassNames - name), Category.Subclasses))
    for (school in f.schools) add(Tag(schoolName(school), f.copy(schools = f.schools - school), Category.Schools))
    for (key in f.sources) add(Tag(key, f.copy(sources = f.sources - key), Category.Sources))
    for (key in f.savingThrows) add(Tag(saveName(key), f.copy(savingThrows = f.savingThrows - key), Category.Saves))
    for (flag in f.requiredComponents) {
        add(Tag(componentName(flag), f.copy(requiredComponents = f.requiredComponents - flag), Category.Components))
    }
    if (f.concentration != TriState.ANY) {
        val label = if (f.concentration == TriState.NO) R.string.book_no_concentration else R.string.spells_filter_section_concentration
        add(Tag(stringResource(label), f.copy(concentration = TriState.ANY)))
    }
    if (f.ritual != TriState.ANY) {
        val label = if (f.ritual == TriState.NO) R.string.book_no_ritual else R.string.spells_filter_section_ritual
        add(Tag(stringResource(label), f.copy(ritual = TriState.ANY)))
    }
}
