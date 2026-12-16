package com.HRGames.slots

import androidx.datastore.preferences.core.mutablePreferencesOf
import com.HRGames.slots.Symbol.*
import org.junit.Assert.*
import org.junit.Test

class SlotsTest {
    private val miss = Line(Carrot, Horse, Trophy)
    private val triple = Line(Horse, Horse, Horse)

    @Test fun allLinesPayThePublishedAmountForEachStake() {
        val payouts = mapOf(Carrot to 5, Helmet to 8, Horseshoe to 10, Trophy to 15, Horse to 20)
        assertEquals(payouts.keys, Symbol.entries.toSet())
        for (stake in listOf(1, 5, 10)) {
            val initial = Session().select(stake)
            var misses = 0
            var pairs = 0
            var triples = 0
            for (a in Symbol.entries) for (b in Symbol.entries) for (c in Symbol.entries) {
                val counts = listOf(a, b, c).groupingBy { it }.eachCount()
                val multiplier = when (counts.size) {
                    1 -> { triples++; payouts.getValue(a) }
                    2 -> { pairs++; 1 }
                    else -> { misses++; 0 }
                }
                val line = Line(a, b, c)
                val result = initial.play(line)
                val award = multiplier * stake
                assertEquals(counts.keys.firstOrNull { counts.getValue(it) >= 2 }, line.match)
                assertEquals(award, result.lastWin)
                assertEquals(100L - stake + award, result.tokens)
                assertEquals(1L, result.turns)
                assertEquals(if (award > 0) 1L else 0L, result.wins)
                assertEquals(result.wins, result.roundWins)
                assertEquals(maxOf(100L, result.tokens), result.peak)
                assertEquals(award, result.biggestWin)
            }
            assertEquals(listOf(60, 60, 5), listOf(misses, pairs, triples))
        }
    }

    @Test fun unaffordableOrInvalidStakesAreRejected() {
        val low = Session(tokens = 3)
        listOf(-1, 0, 2, 5, 10).forEach { assertSame(low, low.select(it)) }
        val invalid = Session(tokens = 3, stake = 5)
        assertSame(invalid, invalid.play(triple))
        val afterLoss = Session(tokens = 16, stake = 10).play(miss)
        assertEquals(6L, afterLoss.tokens)
        assertEquals(5, afterLoss.stake)
        assertEquals(1, afterLoss.play(miss).stake)
    }

    @Test fun lastTokenCanWinOrEndTheSession() {
        val last = Session(tokens = 1)
        assertEquals(20L, last.play(triple).tokens)
        assertEquals(1L, last.play(Line(Trophy, Horse, Trophy)).tokens)
        val empty = last.play(miss)
        assertTrue(empty.ended)
        assertSame(empty, empty.play(triple))
        assertSame(last, last.restart())
    }

    @Test fun newGameRetainsOnlyRecords() {
        var state = Session(stake = 10).play(triple)
        repeat(29) { state = state.play(miss) }
        assertTrue(state.ended)
        assertEquals(30L, state.turns)
        assertEquals(1L, state.roundWins)
        assertEquals(200, state.roundBest)
        assertEquals(Session(peak = 290, biggestWin = 200, wins = 1), state.restart())
    }

    @Test fun storageRestoresResultsWithoutReplayingATurn() {
        val data = mutablePreferencesOf()
        assertEquals(Session(), data.toSession())
        val state = Session().select(5).play(miss).play(triple).select(10)
        data.write(state)
        repeat(3) { assertEquals(state, data.toSession()) }
        val empty = Session(tokens = 1).play(miss)
        data.write(empty)
        assertEquals(empty, data.toSession())
    }
}
