package me.osku.quickfingers

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random
import me.osku.quickfingers.ui.theme.*

enum class MoleState {
    INACTIVE,
    ACTIVE,
    TRAP,
    BONUS
}

data class Mole(val id: Int, var state: MoleState = MoleState.INACTIVE, var job: Job? = null)

@Composable
fun WhacAMoleScreen(onGameEnd: (Map<String, String>) -> Unit, onBack: () -> Unit) {
    val grid_4x5 = 20
    var score by remember { mutableStateOf(0) }
    var timeLeft by remember { mutableStateOf(60) }
    var moles by remember { mutableStateOf(List(grid_4x5) { Mole(it) }) }
    var isGameRunning by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    var hits by remember { mutableStateOf(0) }
    var misses by remember { mutableStateOf(0) }
    var greenMoles by remember { mutableStateOf(0) }
    var redMoles by remember { mutableStateOf(0) }
    var yellowMoles by remember { mutableStateOf(0) }

    BackHandler(onBack = onBack)

    fun startGame() {
        score = 0
        timeLeft = 60
        isGameRunning = true
        hits = 0
        misses = 0
        greenMoles = 0
        redMoles = 0
        yellowMoles = 0
        moles.forEach { it.job?.cancel() }
        moles = List(grid_4x5) { Mole(it) }

        // Timer
        coroutineScope.launch {
            while (timeLeft > 0 && isGameRunning) {
                delay(1000)
                timeLeft--
            }
            isGameRunning = false
            val accuracy = if (hits + misses > 0) {
                (hits.toFloat() / (hits + misses).toFloat() * 100).toInt()
            } else {
                0
            }
            val results = mapOf(
                "Final Score" to score.toString(),
                "Hits" to hits.toString(),
                "Misses" to misses.toString(),
                "Accuracy" to "$accuracy%",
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
                    val moleTypes = listOf(
                        MoleState.ACTIVE, MoleState.ACTIVE, MoleState.ACTIVE, MoleState.ACTIVE, MoleState.ACTIVE, MoleState.ACTIVE, MoleState.ACTIVE, MoleState.ACTIVE, MoleState.ACTIVE, // 45%
                        MoleState.TRAP, MoleState.TRAP, MoleState.TRAP, MoleState.TRAP, MoleState.TRAP, MoleState.TRAP, MoleState.TRAP, MoleState.TRAP, MoleState.TRAP, // 45%
                        MoleState.BONUS, MoleState.BONUS // 10%
                    )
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

    fun onMoleClick(mole: Mole) {
        if (!isGameRunning) return

        when (mole.state) {
            MoleState.ACTIVE -> {
                score += 100
                hits++
                mole.job?.cancel()
                moles = moles.map { if (it.id == mole.id) it.copy(state = MoleState.INACTIVE) else it }
            }
            MoleState.TRAP -> {
                score -= 200
                misses++
                mole.job?.cancel()
                moles = moles.map { if (it.id == mole.id) it.copy(state = MoleState.INACTIVE) else it }
            }
            MoleState.BONUS -> {
                score += 500
                hits++
                mole.job?.cancel()
                moles = moles.map { if (it.id == mole.id) it.copy(state = MoleState.INACTIVE) else it }
            }
            MoleState.INACTIVE -> {
                score -= 50
                misses++
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SkyBlue)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            Text(
                text = "Time: $timeLeft", 
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = BrightPurple
            )
            Text(
                text = "Score: $score", 
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = BrightPurple
            )
        }
        if (!isGameRunning) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "Click to Start", 
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrightRed,
                    modifier = Modifier
                        .clickable { startGame() }
                        .background(BrightYellow)
                        .padding(16.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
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
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                when (mole.state) {
                                                    MoleState.INACTIVE -> Color.Gray
                                                    MoleState.ACTIVE -> BrightGreen
                                                    MoleState.TRAP -> BrightRed
                                                    MoleState.BONUS -> BrightYellow
                                                }
                                            )
                                            .border(2.dp, Color.Black)
                                            .clickable { onMoleClick(mole) }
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
