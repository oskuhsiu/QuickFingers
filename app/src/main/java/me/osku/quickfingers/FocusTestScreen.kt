package me.osku.quickfingers

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random
import me.osku.quickfingers.ui.theme.*

enum class GameState {
    IDLE,
    COUNTDOWN,
    WAITING,
    REACTION,
    RESULT,
    EARLY_CLICK
}

@Composable
fun FocusTestScreen(onGameEnd: (Map<String, String>) -> Unit, onBack: () -> Unit) {
    var gameState by remember { mutableStateOf(GameState.IDLE) }
    var boxColor by remember { mutableStateOf(Color.Gray) }
    var message by remember { mutableStateOf("Click the square to start") }
    var round by remember { mutableStateOf(0) }
    val totalRounds = 5
    var reactionTime by remember { mutableStateOf(0L) }
    val reactionTimes = remember { mutableListOf<Long>() }
    var earlyClicks by remember { mutableStateOf(0) }

    BackHandler(onBack = onBack)

    val coroutineScope = rememberCoroutineScope()
    var gameJob by remember { mutableStateOf<Job?>(null) }

    fun nextRound() {
        gameJob?.cancel()
        gameJob = coroutineScope.launch {
            if (round >= totalRounds) {
                val avg = reactionTimes.average().toLong()
                val min = reactionTimes.minOrNull() ?: 0
                val max = reactionTimes.maxOrNull() ?: 0
                val results = mapOf(
                    "Fastest Time" to "${min}ms",
                    "Slowest Time" to "${max}ms",
                    "Average Time" to "${avg}ms",
                    "Mistakes" to earlyClicks.toString()
                )
                onGameEnd(results)
                return@launch
            }
            round++
            gameState = GameState.COUNTDOWN

            if (round == 1) {
                message = "Get ready..."
                boxColor = Color.Gray
                delay(1000)
                message = "3"
                delay(1000)
                message = "2"
                delay(1000)
                message = "1"
                delay(1000)
            } else {
                boxColor = BrightRed
                message = ""
                delay(1000)
            }

            gameState = GameState.WAITING
            message = "Wait for green"
            boxColor = BrightRed
            val waitTime = Random.nextLong(2000, 5000)
            delay(waitTime)

            gameState = GameState.REACTION
            message = "Click!"
            boxColor = BrightGreen
            reactionTime = System.currentTimeMillis()
        }
    }

    fun startGame() {
        gameJob?.cancel()
        gameJob = coroutineScope.launch {
            reactionTimes.clear()
            round = 0
            earlyClicks = 0
            nextRound()
        }
    }

    fun handleEarlyClick() {
        earlyClicks++
        gameJob?.cancel()
        gameJob = coroutineScope.launch {
            gameState = GameState.EARLY_CLICK
            message = "Too early!"
            boxColor = BrightBlue
            delay(1500)
            nextRound()
        }
    }

    fun handleSuccessClick() {
        val clickTime = System.currentTimeMillis()
        val measuredTime = clickTime - reactionTime
        reactionTimes.add(measuredTime)
        gameJob?.cancel()
        gameJob = coroutineScope.launch {
            gameState = GameState.RESULT
            message = "${measuredTime}ms"
            delay(1500)
            nextRound()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SkyBlue)
            .clickable {
                when (gameState) {
                    GameState.IDLE -> startGame()
                    GameState.WAITING -> handleEarlyClick()
                    GameState.REACTION -> handleSuccessClick()
                    else -> {}
                }
            }
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = if (round > 0) "Round: $round/$totalRounds" else "", 
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = BrightPurple
        )
        Spacer(modifier = Modifier.height(20.dp))
        Box(
            modifier = Modifier
                .size(300.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(boxColor)
        )
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = message, 
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}