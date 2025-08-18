
package me.osku.quickfingers

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.Job
import kotlin.random.Random

private enum class DistractionGameState {
    IDLE,
    PLAYING,
    FINISHED
}

@Composable
fun DistractionFocusScreen(onGameEnd: (Map<String, String>) -> Unit, onBack: () -> Unit) {
    var gameState by remember { mutableStateOf(DistractionGameState.IDLE) }
    val cellColors = remember { mutableStateListOf<Color>().apply { addAll(List(9) { Color.LightGray }) } }
    var message by remember { mutableStateOf("點擊任意處開始") }
    var startTime by remember { mutableStateOf(0L) }
    val coroutineScope = rememberCoroutineScope()

    BackHandler(onBack = onBack)

    fun startGame() {
        gameState = DistractionGameState.PLAYING
        message = "等待中間的格子變成綠色"
        cellColors[4] = Color.Red
    }

    fun finishGame(success: Boolean, time: Long? = null) {
        if (gameState == DistractionGameState.PLAYING) {
            gameState = DistractionGameState.FINISHED
            val results = if (success) {
                mapOf(
                    "Result" to "Success!",
                    "Reaction Time" to "${time}ms"
                )
            } else {
                mapOf(
                    "Result" to "Failure!",
                    "Reason" to message
                )
            }
            onGameEnd(results)
        }
    }

    LaunchedEffect(gameState) {
        if (gameState == DistractionGameState.PLAYING) {
            // Main game loop
            while (gameState == DistractionGameState.PLAYING) {
                delay(3000)
                if (gameState != DistractionGameState.PLAYING) break

                // Reset previous green cell if it wasn't the center one
                val previousGreen = cellColors.indexOf(Color.Green)
                if (previousGreen != -1 && previousGreen != 4) {
                    cellColors[previousGreen] = Color.LightGray
                }

                val indexToChange = Random.nextInt(0, 9)
                cellColors[indexToChange] = Color.Green

                if (indexToChange == 4) {
                    // Center turned green, start the clock
                    startTime = System.currentTimeMillis()
                    // Set a 3-second timeout to click the center
                    delay(3000)
                    if (gameState == DistractionGameState.PLAYING && cellColors[4] == Color.Green) {
                        message = "反應太慢！"
                        finishGame(false)
                    }
                } else {
                    // Distractor turned green, turn it back after a bit
                    delay(800)
                    if (gameState == DistractionGameState.PLAYING && cellColors[indexToChange] == Color.Green) {
                        cellColors[indexToChange] = Color.LightGray
                    }
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF2C2C2C))
            .clickable(enabled = gameState == DistractionGameState.IDLE) {
                startGame()
            },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = message,
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(32.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            BoxWithConstraints {
                val size = minOf(maxWidth, maxHeight) * 0.8f
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.size(size)
                ) {
                    items(9) { index ->
                        Box(
                            modifier = Modifier
                                .aspectRatio(1f)
                                .padding(4.dp)
                                .border(2.dp, Color.DarkGray)
                                .background(cellColors[index])
                                .clickable {
                                    when (gameState) {
                                        DistractionGameState.IDLE -> startGame()
                                        DistractionGameState.PLAYING -> {
                                            if (index == 4) { // Center cell
                                                if (cellColors[index] == Color.Green) {
                                                    val reactionTime =
                                                        System.currentTimeMillis() - startTime
                                                    message = "成功！"
                                                    finishGame(true, reactionTime)
                                                } else {
                                                    message = "太早點擊！"
                                                    finishGame(false)
                                                }
                                            } else { // Distractor cell
                                                message = "點錯格子了！"
                                                finishGame(false)
                                            }
                                        }
                                        DistractionGameState.FINISHED -> {}
                                    }
                                }
                        )
                    }
                }
            }
        }
    }
}
