package com.HRGames.slots

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.HRGames.HorseBasketball.R
import kotlin.math.roundToInt

@Composable
internal fun Table(game: GameModel, state: Session) {
    val from = game.previous
    val timer = remember(from) { Animatable(0f) }
    LaunchedEffect(from, game.paused) {
        if (from != null && !game.paused) {
            timer.animateTo(DURATION.toFloat(), tween(DURATION - timer.value.toInt(), easing = LinearEasing))
            game.finishRoll()
        }
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val minHeight = with(LocalDensity.current) { 215.sp.toDp() } + 225.dp
        val compact = maxHeight < 540.dp
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).height(maxOf(minHeight, maxHeight))) {
            Header(game)
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                Backdrop()
                val height = maxHeight
                val width = maxWidth
                val cabinetHeight = minOf(height * .47f, width * .50f)
                val space = height - cabinetHeight - 14.dp
                Rider(Modifier.align(Alignment.TopCenter).width(width * .85f).height(space).padding(vertical = 3.dp))
                Badge(Symbol.Horseshoe, Modifier.align(Alignment.TopStart).offset(width * .055f, space * .15f)
                    .size(minOf(width * .14f, space * .30f)).rotate(-22f))
                Glint(Modifier.offset(width * .23f, space * .17f).size(12.dp))
                Glint(Modifier.offset(width * .88f, space * .30f).size(20.dp))
                Glint(Modifier.offset(width * .91f, space * .51f).size(10.dp))
                Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(horizontal = 11.dp)
                    .padding(bottom = 14.dp).height(cabinetHeight)) {
                    Cabinet(state.line, Modifier.fillMaxSize(), from, if (from == null) Float.MAX_VALUE else timer.value)
                }
            }
            Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp).padding(bottom = if (compact) 9.dp else 16.dp),
                verticalArrangement = Arrangement.spacedBy(if (compact) 5.dp else 10.dp)) {
                ResultStrip(state, if (from == null) Float.MAX_VALUE else timer.value)
                Stakes(state, !game.locked, game::select)
                val shape = RoundedCornerShape(50)
                Box(Modifier.fillMaxWidth().heightIn(min = if (compact) 54.dp else 64.dp).alpha(if (game.locked) .6f else 1f)
                    .clip(shape).background(Panel).border(1.dp, Mist, shape)
                    .clickable(enabled = !game.locked, role = Role.Button, onClick = game::roll),
                    contentAlignment = Alignment.Center) {
                    Image(painterResource(R.drawable.primary_action_plate), null, Modifier.matchParentSize(),
                        contentScale = ContentScale.FillBounds)
                    Label(stringResource(R.string.roll), 29, heavy = true, italic = true)
                }
            }
        }
        if (game.paused) PauseMenu(game)
    }
}

@Composable
private fun Header(game: GameModel) {
    Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 5.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Badge(Symbol.Horseshoe, Modifier.size(25.dp).rotate(-10f))
        Spacer(Modifier.width(10.dp))
        Label(stringResource(R.string.horse), 22, heavy = true, italic = true)
        Spacer(Modifier.width(5.dp))
        Label(stringResource(R.string.slots), 22, color = Gold, heavy = true, italic = true)
        Spacer(Modifier.weight(1f))
        val pause = stringResource(R.string.pause)
        Box(Modifier.size(48.dp).clip(RoundedCornerShape(9.dp)).background(Panel)
            .semantics { contentDescription = pause }.clickable(role = Role.Button, onClick = game::pause),
            contentAlignment = Alignment.Center) {
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                repeat(2) { Box(Modifier.size(5.dp, 19.dp).background(Color.White, RoundedCornerShape(1.dp))) }
            }
        }
    }
}

@Composable
private fun ResultStrip(state: Session, elapsed: Float) {
    val revealed = elapsed >= REVEAL
    val label = when {
        !revealed -> stringResource(R.string.rolling)
        state.turns == 0L -> stringResource(R.string.ready)
        state.lastWin == 0 -> stringResource(R.string.no_match)
        state.line.multiplier == 1 -> stringResource(R.string.pair, state.lastWin)
        else -> stringResource(R.string.triple, state.lastWin)
    }
    val total = ((elapsed - REVEAL) / 490f).coerceIn(0f, 1f)
    val win = (state.lastWin * total).roundToInt()
    Column {
        Box(Modifier.fillMaxWidth().heightIn(min = 41.dp).semantics { liveRegion = LiveRegionMode.Polite },
            contentAlignment = Alignment.Center) {
            Label(label, 17, color = if (revealed && state.lastWin > 0) Gold else Color.White,
                heavy = true, italic = true)
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(Edge))
        Counter(state.tokens - state.lastWin + win, win)
    }
}

@Composable
private fun Stakes(state: Session, enabled: Boolean, select: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth().selectableGroup(), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(9.dp)) {
        Kicker(R.string.stake)
        stakes.forEach { stake ->
            val selected = state.stake == stake
            val available = stake <= state.tokens
            val shape = RoundedCornerShape(9.dp)
            Box(Modifier.weight(1f).heightIn(min = 48.dp).alpha(if (available) 1f else .4f)
                .clip(shape).background(if (selected) Gold else Panel).border(1.dp, Edge, shape)
                .selectable(selected, enabled = enabled && available, role = Role.RadioButton) { select(stake) },
                contentAlignment = Alignment.Center) {
                Label(stake.toString(), 20, color = if (selected) Navy else Color.White, heavy = true)
            }
        }
    }
}

@Composable
private fun PauseMenu(game: GameModel) {
    Box(Modifier.fillMaxSize().background(Navy.copy(alpha = .96f)), contentAlignment = Alignment.Center) {
        Column(Modifier.widthIn(max = 320.dp).fillMaxWidth().verticalScroll(rememberScrollState()).padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(13.dp)) {
            Badge(Symbol.Helmet, Modifier.size(90.dp))
            Label(stringResource(R.string.paused), 30, color = Gold, heavy = true, italic = true)
            Action(R.string.resume, true, onClick = game::resume)
            Action(R.string.home, enabled = !game.saving) { game.open(Screen.Home) }
        }
    }
}
