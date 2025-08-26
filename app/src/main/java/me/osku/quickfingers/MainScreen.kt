package me.osku.quickfingers

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.osku.quickfingers.ui.theme.*

@Composable
fun MainScreen(onModeSelected: (GameMode) -> Unit) {
    val gameModes = GameMode.values().toList()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SkyBlue)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Quick Fingers",
            fontSize = 48.sp,
            fontWeight = FontWeight.Bold,
            color = BrightPurple
        )
        Spacer(modifier = Modifier.height(32.dp))
        BoxWithConstraints {
            val cardSize = minOf(maxWidth / 2, maxHeight / 3)
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(8.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(gameModes) { gameMode ->
                    GameModeCard(gameMode = gameMode, modifier = Modifier.size(cardSize), onClick = { onModeSelected(gameMode) })
                }
            }
        }
    }
}

@Composable
fun GameModeCard(gameMode: GameMode, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val (color, name) = when (gameMode) {
        GameMode.FOCUS_TEST -> Pair(BrightYellow, "Focus Test")
        GameMode.WHAC_A_MOLE -> Pair(BrightGreen, "Whac-A-Mole")
        GameMode.REACTION_DUEL -> Pair(BrightRed, "Reaction Duel")
        GameMode.GRID_WAR -> Pair(BrightBlue, "Grid War")
        GameMode.SYNC_MOLE -> Pair(BrightPurple, "Sync Mole")
        GameMode.DISTRACTION_FOCUS -> Pair(Coral, "Distraction Focus")
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(color)
            .clickable(onClick = onClick)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = name,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            textAlign = TextAlign.Center
        )
    }
}

enum class GameMode {
    FOCUS_TEST,
    WHAC_A_MOLE,
    DISTRACTION_FOCUS,
    REACTION_DUEL,
    GRID_WAR,
    SYNC_MOLE
}
