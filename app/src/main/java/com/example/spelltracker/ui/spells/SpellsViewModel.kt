package com.example.spelltracker.ui.spells

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.spelltracker.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class SpellsState(
    val isLoading: Boolean = true,
    val allSpells: List<Spell> = emptyList(),
    val classCounts: Map<String, Int> = emptyMap(),
    val subclasses: Map<String, Set<String>> = emptyMap(),
    val schools: Set<String> = emptySet(),
    val sources: Set<String> = emptySet(),
    val saves: Set<String> = emptySet(),
    val characterClasses: Set<String> = emptySet(),
    val preparedIds: Set<Long> = emptySet(),
    val showPreparedOnly: Boolean = false,
    val filters: SpellFilterState = SpellFilterState(),
    val draft: SpellFilterState? = null,
    val visibleSpells: List<Spell> = emptyList(),
    val previewCount: Int = 0,
    val allCount: Int = 0,
    val preparedCount: Int = 0,
) {
    fun matches(spell: Spell, criteria: SpellFilterState): Boolean =
        (!showPreparedOnly || spell.id in preparedIds) && ClassFilter.matches(spell, criteria)
}

class SpellsViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = SpellRepository(application)
    private val storage = SpellStorage.get(application)
    private val _state = MutableStateFlow(SpellsState())
    val state = _state.asStateFlow()

    init {
        repo.ensureInitialized()
        viewModelScope.launch {
            repo.initialized.first { it }
            val all = repo.getAll()
            val catalog = SpellsState(
                isLoading = false,
                allSpells = all,
                classCounts = all.flatMap { it.classes.csv() }.groupingBy { it }.eachCount(),
                subclasses = all.flatMap { it.subclassPairs() }
                    .groupBy({ it.first }, { it.second }).mapValues { it.value.toSortedSet() },
                schools = all.mapTo(mutableSetOf()) { it.school },
                sources = all.mapTo(mutableSetOf()) { it.source },
                saves = all.flatMapTo(mutableSetOf()) { it.saveKeys() },
            )
            combine(storage.prepared, storage.classLevels) { prepared, levels ->
                prepared to levels.filterValues { it > 0 }.keys.intersect(catalog.classCounts.keys)
            }.collect { (prepared, classes) ->
                _state.update { previous ->
                    val current = if (previous.isLoading) catalog else previous
                    current.copy(preparedIds = prepared, characterClasses = classes).refresh()
                }
            }
        }
    }

    private fun SpellsState.refresh(): SpellsState {
        val matching = allSpells.filter { ClassFilter.matches(it, filters) }
        val prepared = matching.filter { it.id in preparedIds }
        val visible = if (showPreparedOnly) prepared else matching
        return copy(
            visibleSpells = visible,
            allCount = matching.size,
            preparedCount = prepared.size,
            previewCount = if (draft == null) visible.size else allSpells.count { matches(it, draft) },
        )
    }

    fun setFilters(filters: SpellFilterState) =
        _state.update { it.copy(filters = filters).refresh() }

    fun setPreparedOnly(only: Boolean) =
        _state.update { it.copy(showPreparedOnly = only).refresh() }

    fun openFilters() = _state.update { it.copy(draft = it.filters, previewCount = it.visibleSpells.size) }

    fun editDraft(filters: SpellFilterState) = _state.update { state ->
        state.copy(draft = filters, previewCount = state.allSpells.count { state.matches(it, filters) })
    }

    fun cancelFilters() = _state.update { it.copy(draft = null, previewCount = it.visibleSpells.size) }

    fun applyFilters() = _state.update { it.copy(filters = it.draft ?: it.filters, draft = null).refresh() }

    fun togglePrepared(id: Long) = storage.setPrepared(id, !storage.isPrepared(id))
}
