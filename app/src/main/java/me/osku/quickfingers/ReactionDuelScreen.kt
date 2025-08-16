package me.osku.quickfingers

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
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

@Composable
fun ReactionDuelScreen(onGameEnd: (Map<String, String>) -> Unit) {
    var player1Score by remember { mutableStateOf(0) }
    var player2Score by remember { mutableStateOf(0) }
    var winner by remember { mutableStateOf<Int?>(null) }
    var centerColor by remember { mutableStateOf(Color.Red) }
    var isGameActive by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    var gameJob by remember { mutableStateOf<Job?>(null) }

    fun startRound() {
        gameJob?.cancel()
        isGameActive = true
        winner = null
        centerColor = Color.Red
        gameJob = coroutineScope.launch {
            delay(Random.nextLong(2000, 5000))
            if (isGameActive) {
                centerColor = Color.Green
            }
        }
    }

    fun onPlayerClick(player: Int) {
        if (!isGameActive) return

        if (centerColor == Color.Red) {
            // Early click, other player wins the round
            if (player == 1) player2Score++ else player1Score++
        } else {
            // Correct click
            if (player == 1) player1Score++ else player2Score++
        }
        isGameActive = false

        if (player1Score >= 3 || player2Score >= 3) {
            winner = if (player1Score >= 3) 1 else 2
            val results = mapOf(
                "Winner" to "Player $winner",
                "Final Score" to "$player1Score : $player2Score"
            )
            onGameEnd(results)
        } else {
            // Start next round after a delay
            coroutineScope.launch {
                delay(1500)
                startRound()
            }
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
                .background(Color.Red.copy(alpha = 0.1f))
                .graphicsLayer(rotationZ = 180f)
                .clickable { onPlayerClick(2) },
            contentAlignment = Alignment.Center
        ) {
            Text("Player 2 Score: $player2Score")
        }

        // Center Circle
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
                .background(centerColor),
            contentAlignment = Alignment.Center
        ) {
            if (winner != null) {
                Text("Player $winner Wins!")
            }
        }

        // Player 1 Area (Bottom)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(Color.Blue.copy(alpha = 0.1f))
                .clickable { onPlayerClick(1) },
            contentAlignment = Alignment.Center
        ) {
            Text("Player 1 Score: $player1Score")
        }
    }
}
