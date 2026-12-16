package com.HRGames.slots

import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import com.HRGames.HorseBasketball.MainActivity
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.*
import org.junit.Test

class SessionTest {
    private val store = SessionStore(InstrumentationRegistry.getInstrumentation().targetContext)

    private fun withSession(start: Session, check: suspend () -> Unit) = runBlocking {
        val original = store.read()
        try {
            store.save(start)
            check()
        } finally {
            store.save(original)
        }
    }

    private fun ActivityScenario<MainActivity>.withGame(action: GameModel.() -> Unit) {
        onActivity { action(ViewModelProvider(it)[GameModel::class.java]) }
    }

    private suspend fun ActivityScenario<MainActivity>.awaitState(condition: GameModel.() -> Boolean) {
        withTimeout(8000) {
            var ready = false
            while (!ready) {
                withGame { ready = condition() }
                if (!ready) delay(25)
            }
        }
    }

    @Test fun rapidTapsAndPauseOnlySettleOnce() = withSession(Session()) {
        ActivityScenario.launch(MainActivity::class.java).use { screen ->
            screen.awaitState { session != null }
            screen.withGame {
                open(Screen.Game)
                select(10)
            }
            screen.awaitState { !saving }
            screen.withGame {
                repeat(10) { roll() }
                pause()
            }
            screen.awaitState { previous != null }
            screen.withGame {
                assertTrue(paused)
                repeat(10) { roll() }
                select(5)
                resume()
                roll()
                assertEquals(1L, session!!.turns)
                assertEquals(10, session!!.stake)
            }
            screen.awaitState { !locked }
            val saved = store.read()
            assertEquals(1L, saved.turns)
            assertEquals(90L + saved.lastWin, saved.tokens)
            screen.withGame { assertEquals(saved, session) }
        }
    }

    @Test fun closeDuringTurnAndReopenKeepsTheSameResult() = withSession(Session(stake = 5)) {
        ActivityScenario.launch(MainActivity::class.java).use { screen ->
            screen.awaitState { session != null }
            screen.withGame {
                open(Screen.Game)
                roll()
                pause()
            }
            screen.awaitState { previous != null }
        }
        val saved = store.read()
        assertEquals(1L, saved.turns)
        assertEquals(95L + saved.lastWin, saved.tokens)
        ActivityScenario.launch(MainActivity::class.java).use { screen ->
            screen.awaitState { session != null }
            screen.withGame {
                open(Screen.Game)
                assertEquals(saved, session)
                assertNull(previous)
                assertFalse(locked)
            }
        }
    }

    @Test fun zeroBalanceOffersOneFreeRestartAndKeepsRecords() =
        withSession(Session(tokens = 0, turns = 30, peak = 290, wins = 3, biggestWin = 200)) {
            ActivityScenario.launch(MainActivity::class.java).use { screen ->
                screen.awaitState { session != null }
                screen.withGame {
                    open(Screen.Game)
                    assertEquals(Screen.Results, this.screen)
                    repeat(5) { newGame() }
                }
                screen.awaitState { this.screen == Screen.Game && !saving }
                val reset = Session(peak = 290, wins = 3, biggestWin = 200)
                screen.withGame { assertEquals(reset, session) }
                assertEquals(reset, store.read())
            }
        }
}
