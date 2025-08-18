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

data class GridCell(val id: Int, var owner: Int? = null, var isTarget: Boolean = false)

@Composable
fun GridWarScreen(onGameEnd: (Map<String, String>) -> Unit, onBack: () -> Unit) {
    val gridSize = 9
    var cells by remember { mutableStateOf(List(gridSize) { GridCell(it) }) }
    var player1Score by remember { mutableStateOf(0) }
    var player2Score by remember { mutableStateOf(0) }
    var currentRound by remember { mutableStateOf(0) }
    val totalRounds = 9
    var isRoundActive by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    var gameJob by remember { mutableStateOf<Job?>(null) }

    var playerInError by remember { mutableStateOf<Int?>(null) }
    var errorCellId by remember { mutableStateOf<Int?>(null) }

    BackHandler(onBack = onBack)

    fun startNewRound() {
        playerInError = null
        errorCellId = null
        if (currentRound >= totalRounds) {
            val winner = when {
                player1Score > player2Score -> "Player 1"
                player2Score > player1Score -> "Player 2"
                else -> "Draw"
            }
            val results = mapOf(
                "Winner" to winner,
                "Final Score" to "$player1Score : $player2Score"
            )
            onGameEnd(results)
            return
        }
        currentRound++
        isRoundActive = true
        val availableCells = cells.filter { it.owner == null }
        if (availableCells.isEmpty()) {
            // End game if no cells are available
            currentRound = totalRounds
            startNewRound()
            return
        }

        val targetCell = availableCells.random()
        cells = cells.map { if (it.id == targetCell.id) it.copy(isTarget = true) else it }

        gameJob = coroutineScope.launch {
            delay(Random.nextLong(1000, 3000))
            if (isRoundActive) {
                cells = cells.map { if (it.isTarget) it.copy(isTarget = false) else it } // Reset if no one clicks
                startNewRound()
            }
        }
    }

    fun onCellClick(cell: GridCell, player: Int) {
        if (!isRoundActive) return

        if (!cell.isTarget) { // Incorrect click (not the target cell)
            val otherPlayer = if (player == 1) 2 else 1
            val targetCell = cells.find { it.isTarget } ?: return
            
            playerInError = player
            errorCellId = cell.id

            cells = cells.map { 
                if (it.id == targetCell.id) it.copy(owner = otherPlayer, isTarget = false) else it
            }
            if (otherPlayer == 1) player1Score++ else player2Score++
            
            isRoundActive = false
            gameJob?.cancel()
            coroutineScope.launch { delay(1000); startNewRound() }
            return
        }

        // Correct click
        cells = cells.map { 
            if (it.id == cell.id) it.copy(owner = player, isTarget = false) else it
        }
        if (player == 1) player1Score++ else player2Score++
        isRoundActive = false
        gameJob?.cancel()
        coroutineScope.launch { delay(1000); startNewRound() }
    }

    LaunchedEffect(Unit) {
        startNewRound()
    }

    Column(Modifier.fillMaxSize()) {
        // Player 2
        PlayerGrid(Modifier.weight(1f).graphicsLayer(rotationZ = 180f), cells, player2Score, 2, playerInError, errorCellId, ::onCellClick)
        // Player 1
        PlayerGrid(Modifier.weight(1f), cells, player1Score, 1, playerInError, errorCellId, ::onCellClick)
    }
}

@Composable
fun PlayerGrid(
    modifier: Modifier,
    cells: List<GridCell>,
    score: Int,
    playerNum: Int,
    playerInError: Int?,
    errorCellId: Int?,
    onCellClick: (GridCell, Int) -> Unit
) {
    Column(modifier.background(if (playerNum == 1) Color.Blue.copy(alpha = 0.1f) else Color.Red.copy(alpha = 0.1f)), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Player $playerNum Score: $score", fontSize = 24.sp)
        BoxWithConstraints(modifier = Modifier.padding(16.dp).fillMaxSize()) {
            val numColumns = 3
            val numRows = 3
            val sizeByWidth = maxWidth / numColumns
            val sizeByHeight = maxHeight / numRows
            val cellSize = minOf(sizeByWidth, sizeByHeight)

            Column(modifier = Modifier.align(Alignment.Center)) {
                for (i in 0 until numRows) {
                    Row {
                        for (j in 0 until numColumns) {
                            val index = i * numColumns + j
                            if (index < cells.size) {
                                val cell = cells[index]
                                val backgroundColor = when {
                                    playerInError == playerNum && cell.id == errorCellId -> Color.Yellow // Error hint for the player who made the mistake
                                    cell.isTarget -> Color.Green
                                    cell.owner == 1 -> Color.Blue
                                    cell.owner == 2 -> Color.Red
                                    else -> Color.Gray
                                }
                                Box(
                                    modifier = Modifier
                                        .size(cellSize)
                                        .padding(4.dp)
                                        .background(backgroundColor)
                                        .border(1.dp, Color.Black)
                                        .clickable { onCellClick(cell, playerNum) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}