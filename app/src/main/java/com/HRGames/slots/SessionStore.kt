package com.HRGames.slots

import android.content.Context
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

private val Context.sessionData by preferencesDataStore(name = "horse_slots")

internal class SessionStore(context: Context) {
    private val data = context.applicationContext.sessionData
    suspend fun read() = data.data.first().toSession()

    suspend fun save(session: Session) {
        data.edit { it.write(session) }
    }
}

private val balance = longPreferencesKey("tokens")
private val selected = intPreferencesKey("stake")
private val row = stringPreferencesKey("line")
private val award = intPreferencesKey("last_win")
private val played = longPreferencesKey("turns")
private val successes = longPreferencesKey("round_wins")
private val best = intPreferencesKey("round_best")
private val high = longPreferencesKey("peak")
private val maximum = intPreferencesKey("biggest_win")
private val victories = longPreferencesKey("wins")

internal fun MutablePreferences.write(session: Session) {
    this[balance] = session.tokens
    this[selected] = session.stake
    this[row] = session.line.symbols.joinToString(",") { it.name }
    this[award] = session.lastWin
    this[played] = session.turns
    this[successes] = session.roundWins
    this[best] = session.roundBest
    this[high] = session.peak
    this[maximum] = session.biggestWin
    this[victories] = session.wins
}

internal fun Preferences.toSession(): Session {
    val symbols = this[row]?.split(",")?.mapNotNull { name ->
        Symbol.entries.find { it.name == name }
    }
    val line = if (symbols?.size == 3) Line(symbols[0], symbols[1], symbols[2]) else Session().line
    return Session(
        tokens = this[balance] ?: 100, line = line, lastWin = this[award] ?: 0,
        turns = this[played] ?: 0, roundWins = this[successes] ?: 0, roundBest = this[best] ?: 0,
        peak = this[high] ?: 100, biggestWin = this[maximum] ?: 0, wins = this[victories] ?: 0
    ).select(this[selected] ?: 1)
}
