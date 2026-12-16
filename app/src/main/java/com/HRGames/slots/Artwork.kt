package com.HRGames.slots

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.HRGames.HorseBasketball.R

internal val Symbol.art get() = when (this) {
    Symbol.Carrot -> R.drawable.reel_carrot
    Symbol.Helmet -> R.drawable.reel_helmet
    Symbol.Horseshoe -> R.drawable.reel_horseshoe
    Symbol.Trophy -> R.drawable.reel_trophy
    Symbol.Horse -> R.drawable.reel_horse
}

internal val Symbol.label get() = when (this) {
    Symbol.Carrot -> R.string.carrot
    Symbol.Helmet -> R.string.helmet
    Symbol.Horseshoe -> R.string.horseshoe
    Symbol.Trophy -> R.string.trophy
    Symbol.Horse -> R.string.mount
}

@Composable
internal fun Badge(symbol: Symbol, modifier: Modifier) {
    Image(painterResource(symbol.art), null, modifier)
}

@Composable
internal fun Backdrop() {
    Image(painterResource(R.drawable.circuit_backdrop), null,
        Modifier.fillMaxSize(), contentScale = ContentScale.FillBounds)
    Canvas(Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val center = Offset(w * .69f, h * .48f)
        drawRect(Brush.radialGradient(listOf(Color(0x9c2184ff), Color.Transparent), center, w * .63f))
        for (i in 0..1) {
            drawCircle(Color(0x30cee6ff), w * (.305f + i * .038f), center, style = Stroke(1.dp.toPx()))
        }
        for (i in 0..4) {
            val y = h * .54f + i * 7.dp.toPx()
            drawLine(Color(0x55c4dcff), Offset(0f, y), Offset(w * (.25f + i % 3 * .08f), y - w * .04f),
                strokeWidth = (if (i == 2) 3.dp else 1.dp).toPx())
        }
        for (i in 0 until 10) for (j in 0 until 3) {
            drawCircle(Color(0x528dc3ff), 1.15.dp.toPx(), Offset(w - (i + 1) * 7.dp.toPx(), (j + 1) * 7.dp.toPx()))
        }
    }
}

@Composable
internal fun Glint(modifier: Modifier) {
    Canvas(modifier) {
        val x = size.width / 2
        val y = size.height / 2
        translate(x, y) {
            val path = Path().apply {
                moveTo(0f, -y)
                quadraticTo(.1f*x, -.1f*y, x, 0f)
                quadraticTo(.1f*x, .1f*y, 0f, y)
                quadraticTo(-.1f*x, .1f*y, -x, 0f)
                quadraticTo(-.1f*x, -.1f*y, 0f, -y)
            }
            drawPath(path, Color(0xffffeb94))
        }
    }
}

@Composable
internal fun Rider(modifier: Modifier) {
    Image(painterResource(R.drawable.race_mount), null, modifier, contentScale = ContentScale.Fit)
}

@Composable
internal fun Cover() {
    BoxWithConstraints(Modifier.fillMaxSize().clip(RoundedCornerShape(topStart = 11.dp, topEnd = 11.dp))) {
        Backdrop()
        val w = maxWidth
        val h = maxHeight
        val scale = minOf(w, h)
        val type = minOf(w.value * .18f, h.value * .165f).toInt().coerceIn(24, 82)
        Column(Modifier.offset(w * .06f, h * .045f)) {
            Logo(type)
        }
        Badge(Symbol.Horseshoe, Modifier.align(Alignment.TopEnd).offset(-w * .09f, h * .105f)
            .size(scale * .19f).rotate(19f))
        Glint(Modifier.offset(w * .69f, h * .12f).size(scale * .05f))
        Glint(Modifier.offset(w * .90f, h * .24f).size(scale * .036f))
        Rider(Modifier.align(Alignment.Center).offset(w * .085f, h * .013f)
            .width(w * .78f).height(h * .48f))
        Cabinet(
            line = Line(Symbol.Trophy, Symbol.Horseshoe, Symbol.Horse),
            modifier = Modifier.align(Alignment.BottomCenter).offset(y = -h * .045f)
                .width(minOf(w * .71f, h * .67f)).height(h * .235f),
            mini = true
        )
    }
}

private val rim = Brush.verticalGradient(listOf(
    Color(0xfffff5b2), Gold, Color(0xffcc610b), Gold, Color(0xffffe377), Color(0xffb35107)
))
private val reelShade = Brush.verticalGradient(listOf(
    Color(0xffadbfe8), Color(0xfff0f6ff), Color.White, Color(0xfff3f7ff), Color(0xff9aafe1)
))
private val prizeShade = Brush.verticalGradient(listOf(
    Gold, Color(0xfffff4b0), Color.White, Color(0xfffff4b0), Gold
))

@Composable
internal fun Cabinet(
    line: Line, modifier: Modifier,
    from: Line? = null, elapsed: Float = Float.MAX_VALUE, mini: Boolean = false
) {
    // Keep each sprite loaded as the visible symbols change during a turn.
    val art = Symbol.entries.map { painterResource(it.art) }
    val inset = if (mini) 3.dp else 5.dp
    val border = if (mini) 10.dp else 17.dp
    val inner = RoundedCornerShape(border - inset)
    val rail = if (mini) 6.dp else 12.dp
    Box(modifier.background(rim, RoundedCornerShape(border)).padding(inset)
        .background(Navy, inner).clip(inner)) {
        Canvas(Modifier.matchParentSize()) {
            val radius = if (mini) 1.2.dp.toPx() else 2.4.dp.toPx()
            val n = if (mini) 13 else 17
            for (i in 0 until n) {
                val x = (i + 1f) * size.width / (n + 1)
                val lit = from == null || elapsed >= REVEAL || (i + (elapsed / 85).toInt()) % 3 != 0
                val y = rail.toPx() / 2
                val color = if (lit) Color(0xffffdf7b) else Panel
                drawCircle(color, radius, Offset(x, y))
                drawCircle(color, radius, Offset(x, size.height - y))
            }
        }
        Row(Modifier.fillMaxSize().padding(horizontal = inset, vertical = rail),
            horizontalArrangement = Arrangement.spacedBy(inset)) {
            line.symbols.forEachIndexed { index, symbol ->
                val win = !mini && elapsed >= REVEAL && symbol == line.match
                val shape = RoundedCornerShape(if (mini) 5.dp else 9.dp)
                Box(Modifier.weight(1f).fillMaxHeight().clip(shape)
                    .background(if (win) prizeShade else reelShade)
                    .then(if (win) Modifier.border(3.dp, Gold, shape) else Modifier),
                    contentAlignment = Alignment.Center) {
                    Reel(art, symbol, from?.symbols?.get(index), index, elapsed, win)
                }
            }
        }
    }
}

internal const val REVEAL = 1530f
internal const val DURATION = 2130

@Composable
private fun Reel(art: List<Painter>, symbol: Symbol, from: Symbol?, index: Int, elapsed: Float, win: Boolean) {
    val duration = 970f + 280f * index
    val progress = (elapsed / duration).coerceIn(0f, 1f)
    if (from == null || progress >= 1f) {
        val pulse = if (win) kotlin.math.sin(((elapsed - REVEAL) / 600f).coerceIn(0f, 1f) * Math.PI).toFloat() else 0f
        Image(art[symbol.ordinal], stringResource(symbol.label),
            Modifier.fillMaxSize(.84f + pulse * .10f))
    } else {
        val count = Symbol.entries.size
        val steps = count * 2 + index * 2
        val position = androidx.compose.animation.core.FastOutSlowInEasing.transform(progress) * steps
        val current = position.toInt()
        val offset = position - current
        for (i in current..current + 1) {
            val face = when (i) {
                0 -> from
                steps -> symbol
                else -> Symbol.entries[(from.ordinal + i) % count]
            }
            Image(art[face.ordinal], null, Modifier.fillMaxSize(.84f).graphicsLayer {
                translationY = (offset - (i - current)) * size.height / .84f
            })
        }
    }
}
