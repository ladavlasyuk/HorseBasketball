package com.HRGames.slots

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.*
import com.HRGames.HorseBasketball.R
import java.util.Locale

internal val Navy = Color(0xff071a51)
internal val Panel = Color(0xff102b77)
internal val Gold = Color(0xffffbd3e)
internal val Mist = Color(0xffb4c9ff)
internal val Edge = Color.White.copy(alpha = .23f)
private val condensed = FontFamily(android.graphics.Typeface.create("sans-serif-condensed", android.graphics.Typeface.BOLD))
private val slanted = FontFamily(android.graphics.Typeface.create("sans-serif-condensed", android.graphics.Typeface.BOLD_ITALIC))

@Composable
internal fun Label(
    value: String, size: Int, modifier: Modifier = Modifier, color: Color = Color.White,
    heavy: Boolean = false, italic: Boolean = false
) {
    Text(value, modifier, color = color, fontSize = size.sp, lineHeight = (size * 1.14f).sp,
        fontFamily = if (heavy && italic) slanted else if (heavy) condensed else FontFamily.SansSerif,
        fontWeight = if (heavy) FontWeight.Black else FontWeight.SemiBold,
        fontStyle = if (italic) FontStyle.Italic else FontStyle.Normal)
}

@Composable
internal fun Kicker(id: Int) {
    Text(stringResource(id).uppercase(Locale.US), color = Mist, fontSize = 11.sp,
        fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
}

@Composable
internal fun Logo(size: Int) {
    // Scale the wordmark with the cover artwork.
    val type = with(LocalDensity.current) { size.dp.toSp() }
    val style = TextStyle(fontSize = type, fontWeight = FontWeight.Black, fontFamily = slanted,
        fontStyle = FontStyle.Italic, letterSpacing = (-.035).em, lineHeight = type * .94f,
        shadow = Shadow(Navy, Offset(2f, size * .12f), 1f))
    Text(stringResource(R.string.horse), color = Color.White, style = style)
    Text(stringResource(R.string.slots), color = Gold, style = style, modifier = Modifier.offset(y = (-size * .18f).dp))
}

@Composable
internal fun Action(id: Int, primary: Boolean = false, enabled: Boolean = true, onClick: () -> Unit) {
    val shape = if (primary) RoundedCornerShape(50) else RoundedCornerShape(10.dp)
    Box(Modifier.fillMaxWidth().heightIn(min = if (primary) 56.dp else 50.dp).clip(shape)
        .background(if (primary) Color(0xff3538cc) else Panel)
        .border(1.dp, if (primary) Color(0xffa9beff) else Edge, shape)
        .clickable(enabled = enabled, role = Role.Button, onClick = onClick)) {
        if (primary) Image(painterResource(R.drawable.primary_action_plate), null, Modifier.matchParentSize(),
            contentScale = ContentScale.FillBounds)
        Row(Modifier.fillMaxWidth().align(Alignment.Center).padding(horizontal = 16.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Label(stringResource(id), if (primary) 21 else 18, heavy = true)
            Label(if (primary) "▶" else "›", if (primary) 18 else 26,
                color = if (primary) Gold else Mist, heavy = true)
        }
    }
}

@Composable
internal fun Counter(tokens: Long, win: Int) {
    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
            Kicker(R.string.tokens)
            Label(tokens.toString(), 28, color = Gold, heavy = true, italic = true)
        }
        Box(Modifier.height(32.dp).width(1.dp).background(Edge))
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
            Kicker(R.string.last_win)
            Label(win.toString(), 28, heavy = true, italic = true)
        }
    }
}

@Composable
internal fun HorseSlots(game: GameModel, showPolicy: () -> Unit) {
    BackHandler(enabled = game.screen != Screen.Home) { game.back() }
    val shape = RoundedCornerShape(14.dp)
    val state = game.session
    Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Color(0xff1448cd), Navy)))
        .windowInsetsPadding(WindowInsets.displayCutout).padding(9.dp), contentAlignment = Alignment.Center) {
        Box(Modifier.widthIn(max = 600.dp).fillMaxSize().clip(shape).background(Navy)
            .border(2.dp, Color(0xffebf1ff), shape).padding(2.dp)) {
            when {
                game.storageError -> Column(Modifier.align(Alignment.Center).padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Label(stringResource(R.string.storage_error), 15)
                    Action(if (state == null) R.string.retry else R.string.ok, true, onClick = game::dismissError)
                }
                state == null -> CircularProgressIndicator(Modifier.align(Alignment.Center), color = Gold)
                game.screen == Screen.Home -> Home(game, state, showPolicy)
                game.screen == Screen.Game -> Table(game, state)
                game.screen == Screen.Rules -> Page(R.string.rules, game) { Rules(game) }
                else -> Scores(game, state)
            }
        }
    }
}

@Composable
private fun Home(game: GameModel, state: Session, showPolicy: () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val minHeight = with(LocalDensity.current) { 220.sp.toDp() } + 220.dp
        val compact = maxHeight < 540.dp
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).height(maxOf(minHeight, maxHeight))) {
            Box(Modifier.fillMaxWidth().weight(1f)) { Cover() }
            Column(Modifier.padding(horizontal = 18.dp).padding(top = if (compact) 2.dp else 8.dp),
                verticalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 9.dp)) {
                Counter(state.tokens, state.lastWin)
                Action(R.string.play, true) { game.open(Screen.Game) }
                Action(R.string.rules) { game.open(Screen.Rules) }
                Action(R.string.records) { game.open(Screen.Records) }
                Box(Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    .clickable(role = Role.Button, onClick = showPolicy), contentAlignment = Alignment.Center) {
                    Label(stringResource(R.string.courtside_privacy_policy), 15, color = Gold, heavy = true)
                }
            }
        }
    }
}

@Composable
private fun Page(title: Int, game: GameModel, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            val home = stringResource(R.string.home)
            Box(Modifier.size(48.dp).semantics { contentDescription = home }
                .clickable(role = Role.Button) { game.open(Screen.Home) }, contentAlignment = Alignment.Center) {
                Label("‹", 35, color = Gold, heavy = true)
            }
            Label(stringResource(title), 27, heavy = true, italic = true, modifier = Modifier.weight(1f))
            Badge(Symbol.Horseshoe, Modifier.size(26.dp))
        }
        Divider()
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
    }
}

@Composable
private fun Divider() = Box(Modifier.fillMaxWidth().height(1.dp).background(Edge))

@Composable
private fun Rules(game: GameModel) {
    listOf(R.string.rule_one, R.string.rule_two, R.string.rule_three).forEachIndexed { index, id ->
        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Label("0${index + 1}", 18, color = Gold, heavy = true, italic = true)
            Label(stringResource(id), 15)
        }
    }
    Spacer(Modifier.height(2.dp))
    Kicker(R.string.awards)
    Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(12.dp)).padding(horizontal = 12.dp)) {
        AwardRow(Symbol.Horseshoe, 2, R.string.any_pair, 1)
        for (symbol in Symbol.entries) {
            Divider()
            AwardRow(symbol, 3, symbol.label, symbol.multiplier)
        }
    }
    Label(stringResource(R.string.free_game), 14, color = Mist)
    Action(R.string.play, true) { game.open(Screen.Game) }
}

@Composable
private fun AwardRow(symbol: Symbol, count: Int, id: Int, multiplier: Int) {
    Row(Modifier.fillMaxWidth().heightIn(min = 45.dp).padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Row(Modifier.width(100.dp), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            repeat(count) { Badge(symbol, Modifier.size(28.dp)) }
        }
        Label(stringResource(id), 15, modifier = Modifier.weight(1f))
        Label("×$multiplier", 19, color = Gold, heavy = true, italic = true)
    }
}

@Composable
private fun Scores(game: GameModel, state: Session) {
    val records = game.screen == Screen.Records
    Page(if (records) R.string.records else R.string.results, game) {
        Box(Modifier.fillMaxWidth().aspectRatio(1.65f).clip(RoundedCornerShape(11.dp))) {
            Backdrop()
            Badge(if (records) Symbol.Trophy else Symbol.Horse,
                Modifier.align(Alignment.Center).fillMaxHeight(.77f).aspectRatio(1f))
            Glint(Modifier.align(Alignment.Center).offset(76.dp, (-42).dp).size(20.dp))
        }
        if (!records) {
            Label(stringResource(R.string.ended), 26, color = Gold, heavy = true, italic = true)
            Label(stringResource(R.string.refill), 15, color = Mist)
        }
        val stats = if (records) listOf(
            R.string.peak to state.peak,
            R.string.biggest to state.biggestWin,
            R.string.wins to state.wins
        ) else listOf(
            R.string.turns to state.turns,
            R.string.biggest to state.roundBest,
            R.string.wins to state.roundWins
        )
        stats.forEach { (id, value) ->
            Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                Label(stringResource(id), 16, color = Mist, modifier = Modifier.weight(1f))
                Label(value.toString(), 21, heavy = true)
            }
            Divider()
        }
        Action(if (records) R.string.play else R.string.again, true, !game.saving) {
            if (records) game.open(Screen.Game) else game.newGame()
        }
        if (!records) Action(R.string.home, enabled = !game.saving) { game.open(Screen.Home) }
    }
}
