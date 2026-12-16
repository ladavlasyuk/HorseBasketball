package com.HRGames.slots

import kotlin.random.Random

internal enum class Symbol(val multiplier: Int) {
    Carrot(5), Helmet(8), Horseshoe(10), Trophy(15), Horse(20)
}

internal val stakes = listOf(1, 5, 10)

internal data class Line(val left: Symbol, val center: Symbol, val right: Symbol) {
    val symbols = listOf(left, center, right)
    val match = when {
        left == center || left == right -> left
        center == right -> center
        else -> null
    }
    val multiplier = when {
        match == null -> 0
        left == center && center == right -> left.multiplier
        else -> 1
    }

    companion object {
        fun draw(random: Random = Random.Default): Line {
            fun pick() = Symbol.entries.random(random)
            return Line(pick(), pick(), pick())
        }
    }
}

internal data class Session(
    val tokens: Long = 100,
    val stake: Int = 1,
    val line: Line = Line(Symbol.Horseshoe, Symbol.Horse, Symbol.Trophy),
    val lastWin: Int = 0,
    val turns: Long = 0,
    val roundWins: Long = 0,
    val roundBest: Int = 0,
    val peak: Long = 100,
    val biggestWin: Int = 0,
    val wins: Long = 0
) {
    val ended get() = tokens == 0L

    fun select(value: Int): Session =
        if (value in stakes && value <= tokens) copy(stake = value) else this

    fun play(result: Line): Session {
        if (stake !in stakes || tokens < stake) return this
        val award = stake * result.multiplier
        val balance = tokens - stake + award
        val won = if (award > 0) 1 else 0
        return copy(
            tokens = balance,
            stake = if (balance >= stake) stake else stakes.lastOrNull { it <= balance } ?: 1,
            line = result,
            lastWin = award,
            turns = turns + 1,
            roundWins = roundWins + won,
            roundBest = maxOf(roundBest, award),
            peak = maxOf(peak, balance),
            biggestWin = maxOf(biggestWin, award),
            wins = wins + won
        )
    }

    fun restart(): Session =
        if (ended) Session(peak = peak, biggestWin = biggestWin, wins = wins) else this
}
