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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

@Composable
fun SyncMoleScreen(onGameEnd: (Map<String, String>) -> Unit) {
    val grid_4x5 = 20
    var player1Score by remember { mutableStateOf(0) }
    var player2Score by remember { mutableStateOf(0) }
    var timeLeft by remember { mutableStateOf(60) }
    var moles by remember { mutableStateOf(List(grid_4x5) { Mole(it) }) }
    var isGameRunning by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    fun startGame() {
        player1Score = 0
        player2Score = 0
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
            val winner = when {
                player1Score > player2Score -> "Player 1"
                player2Score > player1Score -> "Player 2"
                else -> "Draw"
            }
            val results = mapOf(
                "Winner" to winner,
                "Player 1 Score" to player1Score.toString(),
                "Player 2 Score" to player2Score.toString()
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

    fun onMoleClick(mole: Mole, player: Int) {
        if (!isGameRunning) return

        val scoreChange = when (mole.state) {
            MoleState.ACTIVE -> 100
            MoleState.TRAP -> -200
            MoleState.BONUS -> 500
            MoleState.INACTIVE -> -50
        }

        if (player == 1) {
            player1Score += scoreChange
        } else {
            player2Score += scoreChange
        }

        if(mole.state != MoleState.INACTIVE) {
            mole.state = MoleState.INACTIVE
            mole.job?.cancel()
        }
    }

    Column(Modifier.fillMaxSize()) {
        PlayerMoleGrid(Modifier.weight(1f).graphicsLayer(rotationZ = 180f), moles, timeLeft, player2Score, 2, ::onMoleClick, isGameRunning, ::startGame)
        PlayerMoleGrid(Modifier.weight(1f), moles, timeLeft, player1Score, 1, ::onMoleClick, isGameRunning, ::startGame)
    }
}

@Composable
fun PlayerMoleGrid(
    modifier: Modifier,
    moles: List<Mole>,
    timeLeft: Int,
    score: Int,
    playerNum: Int,
    onMoleClick: (Mole, Int) -> Unit,
    isGameRunning: Boolean,
    startGame: () -> Unit
) {
    Column(
        modifier.background(if (playerNum == 1) Color.Blue.copy(alpha = 0.1f) else Color.Red.copy(alpha = 0.1f)),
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
                            .clickable { onMoleClick(mole, playerNum) }
                    )
                }
            }
        }
    }
}
