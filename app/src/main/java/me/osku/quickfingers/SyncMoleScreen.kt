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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

@Composable
fun SyncMoleScreen(onGameEnd: (Map<String, String>) -> Unit, onBack: () -> Unit) {
    val grid_4x5 = 20
    var player1Score by remember { mutableStateOf(0) }
    var player2Score by remember { mutableStateOf(0) }
    var timeLeft by remember { mutableStateOf(60) }
    var moles by remember { mutableStateOf(List(grid_4x5) { Mole(it) }) }
    var isGameRunning by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    var p1Hits by remember { mutableStateOf(0) }
    var p1Misses by remember { mutableStateOf(0) }
    var p2Hits by remember { mutableStateOf(0) }
    var p2Misses by remember { mutableStateOf(0) }
    var greenMoles by remember { mutableStateOf(0) }
    var redMoles by remember { mutableStateOf(0) }
    var yellowMoles by remember { mutableStateOf(0) }

    BackHandler(onBack = onBack)

    fun startGame() {
        player1Score = 0
        player2Score = 0
        timeLeft = 60
        isGameRunning = true
        p1Hits = 0
        p1Misses = 0
        p2Hits = 0
        p2Misses = 0
        greenMoles = 0
        redMoles = 0
        yellowMoles = 0
        moles.forEach { it.job?.cancel() }
        moles = List(grid_4x5) { Mole(it) }
        val moleTypes = listOf(
            MoleState.ACTIVE, MoleState.ACTIVE, MoleState.ACTIVE, MoleState.ACTIVE, MoleState.ACTIVE, MoleState.ACTIVE, MoleState.ACTIVE, MoleState.ACTIVE, MoleState.ACTIVE, // 45%
            MoleState.TRAP, MoleState.TRAP, MoleState.TRAP, MoleState.TRAP, MoleState.TRAP, MoleState.TRAP, MoleState.TRAP, MoleState.TRAP, MoleState.TRAP, // 45%
            MoleState.BONUS, MoleState.BONUS // 10%
        )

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
            val p1Accuracy = if (p1Hits + p1Misses > 0) (p1Hits.toFloat() / (p1Hits + p1Misses).toFloat() * 100).toInt() else 0
            val p2Accuracy = if (p2Hits + p2Misses > 0) (p2Hits.toFloat() / (p2Hits + p2Misses).toFloat() * 100).toInt() else 0
            val results = mapOf(
                "Winner" to winner,
                "Player 1 Score" to player1Score.toString(),
                "Player 2 Score" to player2Score.toString(),
                "Player 1 Hits" to p1Hits.toString(),
                "Player 1 Misses" to p1Misses.toString(),
                "Player 1 Accuracy" to "$p1Accuracy%",
                "Player 2 Hits" to p2Hits.toString(),
                "Player 2 Misses" to p2Misses.toString(),
                "Player 2 Accuracy" to "$p2Accuracy%",
                "Green Moles" to greenMoles.toString(),
                "Red Moles" to redMoles.toString(),
                "Yellow Moles" to yellowMoles.toString()
            )
            onGameEnd(results)
        }

        // Mole generation
        coroutineScope.launch {
            while (isGameRunning) {
                val availableMoles = moles.filter { it.state == MoleState.INACTIVE }
                if (availableMoles.isNotEmpty()) {
                    val moleToActivate = availableMoles.random()
                    val moleType = moleTypes.random()
                    when (moleType) {
                        MoleState.ACTIVE -> greenMoles++
                        MoleState.TRAP -> redMoles++
                        MoleState.BONUS -> yellowMoles++
                        else -> {}
                    }
                    val duration = when(moleType) {
                        MoleState.ACTIVE -> 1200L
                        MoleState.TRAP -> 1200L
                        MoleState.BONUS -> 500L
                        else -> 1200L
                    }
                    moles = moles.map { 
                        if (it.id == moleToActivate.id) {
                            val job = coroutineScope.launch {
                                delay(duration)
                                if(isGameRunning) {
                                    moles = moles.map { m -> 
                                        if (m.id == moleToActivate.id) m.copy(state = MoleState.INACTIVE) else m 
                                    }
                                }
                            }
                            it.copy(state = moleType, job = job)
                        } else { 
                            it 
                        }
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

        val scoreChange: Int
        when (mole.state) {
            MoleState.ACTIVE -> {
                scoreChange = 100
                if (player == 1) p1Hits++ else p2Hits++
            }
            MoleState.TRAP -> {
                scoreChange = -200
                if (player == 1) p1Misses++ else p2Misses++
            }
            MoleState.BONUS -> {
                scoreChange = 500
                if (player == 1) p1Hits++ else p2Hits++
            }
            MoleState.INACTIVE -> {
                scoreChange = -50
                if (player == 1) p1Misses++ else p2Misses++
            }
        }

        if (player == 1) {
            player1Score += scoreChange
        } else {
            player2Score += scoreChange
        }

        if(mole.state != MoleState.INACTIVE) {
            mole.job?.cancel()
            moles = moles.map { if (it.id == mole.id) it.copy(state = MoleState.INACTIVE) else it }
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
            Text(text = "Time: $timeLeft", fontSize = 24.sp)
            Text(text = "Score: $score", fontSize = 24.sp)
        }
        if (!isGameRunning) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(text = "Click to Start", fontSize = 24.sp, modifier = Modifier.clickable { startGame() })
            }
        } else {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val numColumns = 4
                val numRows = 5
                val sizeByWidth = maxWidth / numColumns
                val sizeByHeight = maxHeight / numRows
                val cellSize = minOf(sizeByWidth, sizeByHeight)

                Column(modifier = Modifier.align(Alignment.Center)) {
                    for (i in 0 until numRows) {
                        Row {
                            for (j in 0 until numColumns) {
                                val index = i * numColumns + j
                                if (index < moles.size) {
                                    val mole = moles[index]
                                    Box(
                                        modifier = Modifier
                                            .size(cellSize)
                                            .padding(4.dp)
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
            }
        }
    }
}