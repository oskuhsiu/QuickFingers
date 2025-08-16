package me.osku.quickfingers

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
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class MoleState {
    INACTIVE,
    ACTIVE,
    TRAP,
    BONUS
}

data class Mole(val id: Int, var state: MoleState = MoleState.INACTIVE, var job: Job? = null)

@Composable
fun WhacAMoleScreen(onGameEnd: (Map<String, String>) -> Unit) {
    val grid_4x5 = 20
    var score by remember { mutableStateOf(0) }
    var timeLeft by remember { mutableStateOf(60) }
    var moles by remember { mutableStateOf(List(grid_4x5) { Mole(it) }) }
    var isGameRunning by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    fun startGame() {
        score = 0
        timeLeft = 60
        isGameRunning = true
        moles.forEach { it.job?.cancel() }
        moles = List(grid_4x5) { Mole(it) }

        // Timer
        coroutineScope.launch {
            while (timeLeft > 0 && isGameRunning) {
                delay(1000)
                timeLeft--
            }
            isGameRunning = false
            val results = mapOf(
                "Final Score" to score.toString(),
                "Hits" to "0", // Placeholder
                "Misses" to "0", // Placeholder
                "Accuracy" to "0%" // Placeholder
            )
            onGameEnd(results)
        }

        // Mole generation
        coroutineScope.launch {
            while (isGameRunning) {
                val availableMoles = moles.filter { it.state == MoleState.INACTIVE }
                if (availableMoles.isNotEmpty()) {
                    val moleToActivate = availableMoles.random()
                    val moleType = MoleState.values().random()
                    val duration = when(moleType) {
                        MoleState.ACTIVE -> 1200L
                        MoleState.TRAP -> 1200L
                        MoleState.BONUS -> 500L
                        else -> 1200L
                    }
                    moleToActivate.state = moleType
                    moleToActivate.job = coroutineScope.launch {
                        delay(duration)
                        moleToActivate.state = MoleState.INACTIVE
                    }
                }
                val delayTime = when {
                    timeLeft > 40 -> Random.nextLong(500, 1000)
                    timeLeft > 20 -> Random.nextLong(300, 800)
                    else -> Random.nextLong(200, 500)
                }
                delay(delayTime)
            }
        }
    }

    fun onMoleClick(mole: Mole) {
        if (!isGameRunning) return

        when (mole.state) {
            MoleState.ACTIVE -> {
                score += 100
                mole.state = MoleState.INACTIVE
                mole.job?.cancel()
            }
            MoleState.TRAP -> {
                score -= 200
                mole.state = MoleState.INACTIVE
                mole.job?.cancel()
            }
            MoleState.BONUS -> {
                score += 500
                mole.state = MoleState.INACTIVE
                mole.job?.cancel()
            }
            MoleState.INACTIVE -> {
                score -= 50
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            Text(text = "Time: $timeLeft")
            Text(text = "Score: $score")
        }
        if (!isGameRunning) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(text = "Click to Start", modifier = Modifier.clickable { startGame() })
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                contentPadding = PaddingValues(8.dp)
            ) {
                items(moles.size) { index ->
                    val mole = moles[index]
                    Box(
                        modifier = Modifier
                            .padding(4.dp)
                            .aspectRatio(1f)
                            .background(
                                when (mole.state) {
                                    MoleState.INACTIVE -> Color.Gray
                                    MoleState.ACTIVE -> Color.Green
                                    MoleState.TRAP -> Color.Red
                                    MoleState.BONUS -> Color.Yellow
                                }
                            )
                            .border(1.dp, Color.Black)
                            .clickable { onMoleClick(mole) }
                    )
                }
            }
        }
    }
}
