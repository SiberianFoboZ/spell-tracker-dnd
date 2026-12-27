package com.example.spelltracker.ui.theme

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.spelltracker.data.SpellStorage
import com.example.spelltracker.data.ThemeLibrary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ThemeViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences("appearance", Context.MODE_PRIVATE)
    private val storage = SpellStorage.get(application)
    val heroId = storage.activeCharacterId
    val characters = storage.characters
    private val state = MutableStateFlow(ThemeLibrary.decode(prefs.all))
    val library = state.asStateFlow()

    init {
        viewModelScope.launch {
            characters.collect { heroes ->
                val current = state.value
                val ids = heroes.map { it.id }.toSet()
                save(current.copy(personal = current.personal.filterKeys { it in ids }))
            }
        }
    }

    fun save(next: ThemeLibrary) {
        if (next == state.value) return
        val editor = prefs.edit().clear()
        next.encode().forEach { (key, value) -> editor.putString(key, value) }
        editor.apply()
        state.value = next
    }
}
