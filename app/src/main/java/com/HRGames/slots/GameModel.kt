package com.HRGames.slots

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import java.io.IOException

internal enum class Screen { Home, Rules, Records, Game, Results }

internal class GameModel(app: Application, private val saved: SavedStateHandle) : AndroidViewModel(app) {
    private val store = SessionStore(app)
    var screen by mutableStateOf(Screen.entries.find { it.name == saved.get<String>("slots_page") } ?: Screen.Home)
        private set
    var session by mutableStateOf<Session?>(null)
        private set
    var paused by mutableStateOf(screen == Screen.Game)
        private set
    var saving by mutableStateOf(false)
        private set
    var storageError by mutableStateOf(false)
        private set

    // Only the visual transition is transient. The stored session already includes the award.
    var previous by mutableStateOf<Line?>(null)
        private set
    val locked get() = saving || previous != null || paused || storageError || screen != Screen.Game

    init { load() }

    private fun load() {
        viewModelScope.launch {
            try {
                val state = store.read()
                session = state
                if (screen == Screen.Game && state.ended) open(Screen.Results)
                if (screen == Screen.Results && !state.ended) open(Screen.Home)
            } catch (_: IOException) {
                storageError = true
            }
        }
    }

    fun dismissError() {
        storageError = false
        if (session == null) load()
    }

    fun open(page: Screen) {
        if (saving) return
        previous = null
        paused = false
        screen = if (page == Screen.Game && session?.ended == true) Screen.Results else page
        saved["slots_page"] = screen.name
    }

    fun pause() {
        if (screen == Screen.Game) paused = true
    }

    fun resume() { paused = false }

    fun back() {
        when (screen) {
            Screen.Game -> paused = !paused
            Screen.Home -> Unit
            else -> open(Screen.Home)
        }
    }

    private fun commit(next: Session, onSaved: () -> Unit = {}) {
        if (saving || session == next) return
        saving = true
        viewModelScope.launch {
            try {
                store.save(next)
                session = next
                saving = false
                onSaved()
            } catch (_: IOException) {
                saving = false
                storageError = true
            }
        }
    }

    fun select(stake: Int) {
        if (locked) return
        session?.let { commit(it.select(stake)) }
    }

    fun roll() {
        val current = session ?: return
        if (locked || current.ended) return
        commit(current.play(Line.draw())) { previous = current.line }
    }

    fun finishRoll() {
        if (previous == null) return
        previous = null
        if (session?.ended == true) open(Screen.Results)
    }

    fun newGame() {
        val current = session ?: return
        if (screen == Screen.Results && current.ended) {
            commit(current.restart()) { open(Screen.Game) }
        }
    }
}
