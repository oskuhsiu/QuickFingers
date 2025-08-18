
package me.osku.quickfingers

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

@Composable
fun ReactionDuelScreen(onGameEnd: (Map<String, String>) -> Unit, onBack: () -> Unit) {
    var player1Score by remember { mutableStateOf(0) }
    var player2Score by remember { mutableStateOf(0) }
    var roundWinner by remember { mutableStateOf<Int?>(null) }
    var centerColor by remember { mutableStateOf(Color.Red) }
    var isGameActive by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    var gameJob by remember { mutableStateOf<Job?>(null) }

    var player1BgColor by remember { mutableStateOf(Color.Blue.copy(alpha = 0.1f)) }
    val animatedPlayer1Bg by animateColorAsState(targetValue = player1BgColor, label = "Player 1 BG")

    var player2BgColor by remember { mutableStateOf(Color.Red.copy(alpha = 0.1f)) }
    val animatedPlayer2Bg by animateColorAsState(targetValue = player2BgColor, label = "Player 2 BG")

    BackHandler(onBack = onBack)

    fun startRound() {
        gameJob?.cancel()
        isGameActive = true
        roundWinner = null
        centerColor = Color.Red
        gameJob = coroutineScope.launch {
            delay(Random.nextLong(2000, 5000))
            if (isGameActive) {
                centerColor = Color.Green
            }
        }
    }

    LaunchedEffect(roundWinner) {
        if (roundWinner != null) {
            if (player1Score >= 3 || player2Score >= 3) {
                val winner = if (player1Score >= 3) 1 else 2
                val results = mapOf(
                    "Winner" to "Player $winner",
                    "Final Score" to "$player1Score : $player2Score"
                )
                onGameEnd(results)
            } else {
                // Result display phase
                isGameActive = false
                val winnerColor = if (roundWinner == 1) Color.Blue else Color.Red
                centerColor = winnerColor

                // Flash background
                launch {
                    val originalBg = if (roundWinner == 1) Color.Blue.copy(alpha = 0.1f) else Color.Red.copy(alpha = 0.1f)
                    val flashColor = winnerColor.copy(alpha = 0.5f)

                    if (roundWinner == 1) {
                        player1BgColor = flashColor
                        delay(200)
                        player1BgColor = originalBg
                        delay(100)
                        player1BgColor = flashColor
                        delay(200)
                        player1BgColor = originalBg
                    } else {
                        player2BgColor = flashColor
                        delay(200)
                        player2BgColor = originalBg
                        delay(100)
                        player2BgColor = flashColor
                        delay(200)
                        player2BgColor = originalBg
                    }
                }

                delay(2000) // 2-second result display
                startRound()
            }
        }
    }

    fun onPlayerClick(player: Int) {
        if (!isGameActive) return

        isGameActive = false // Lock input immediately
        gameJob?.cancel()

        if (centerColor == Color.Red) {
            // Early click, other player wins the round
            val winner = if (player == 1) 2 else 1
            if (winner == 1) player1Score++ else player2Score++
            roundWinner = winner
        } else {
            // Correct click
            if (player == 1) player1Score++ else player2Score++
            roundWinner = player
        }
    }

    LaunchedEffect(Unit) {
        startRound()
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Player 2 Area (Top, rotated)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(animatedPlayer2Bg)
                .graphicsLayer(rotationZ = 180f)
                .clickable(enabled = isGameActive) { onPlayerClick(2) },
            contentAlignment = Alignment.Center
        ) {
            Text("Player 2 Score: $player2Score", fontSize = 24.sp)
        }

        // Center Circle
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
                .background(centerColor),
            contentAlignment = Alignment.Center
        ) {
            if (roundWinner != null && (player1Score < 3 && player2Score < 3)) {
                Text("Player $roundWinner scores!", fontSize = 20.sp)
            }
        }

        // Player 1 Area (Bottom)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(animatedPlayer1Bg)
                .clickable(enabled = isGameActive) { onPlayerClick(1) },
            contentAlignment = Alignment.Center
        ) {
            Text("Player 1 Score: $player1Score", fontSize = 24.sp)
        }
    }
}
