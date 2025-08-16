package me.osku.quickfingers

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun MainScreen(onModeSelected: (GameMode) -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Button(onClick = { onModeSelected(GameMode.FOCUS_TEST) }, modifier = Modifier.padding(8.dp)) {
            Text("Focus Test")
        }
        Button(onClick = { onModeSelected(GameMode.WHAC_A_MOLE) }, modifier = Modifier.padding(8.dp)) {
            Text("Whac-A-Mole")
        }
        Button(onClick = { onModeSelected(GameMode.REACTION_DUEL) }, modifier = Modifier.padding(8.dp)) {
            Text("Reaction Duel")
        }
        Button(onClick = { onModeSelected(GameMode.GRID_WAR) }, modifier = Modifier.padding(8.dp)) {
            Text("Grid War")
        }
        Button(onClick = { onModeSelected(GameMode.SYNC_MOLE) }, modifier = Modifier.padding(8.dp)) {
            Text("Synchronized Mole")
        }
    }
}

enum class GameMode {
    FOCUS_TEST,
    WHAC_A_MOLE,
    REACTION_DUEL,
    GRID_WAR,
    SYNC_MOLE
}
