package me.osku.quickfingers

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import me.osku.quickfingers.ui.theme.QuickFingersTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContent {
            QuickFingersTheme {
                AppContent()
            }
        }
    }
}

@Composable
fun AppContent() {
    var gameMode by remember { mutableStateOf<GameMode?>(null) }
    var results by remember { mutableStateOf<Map<String, String>?>(null) }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        val currentResults = results
        val currentGameMode = gameMode
        if (currentResults != null) {
            ResultScreen(
                results = currentResults,
                onRematch = { 
                    results = null 
                    // Here you might want to restart the same game mode
                    // For now, it just goes back to the game selection screen
                },
                onChangeMode = { 
                    results = null
                    gameMode = null 
                } 
            )
        } else if (currentGameMode == null) {
            MainScreen { selectedMode -> gameMode = selectedMode }
        } else {
            when (currentGameMode) {
                GameMode.FOCUS_TEST -> FocusTestScreen { gameResults -> results = gameResults }
                GameMode.WHAC_A_MOLE -> WhacAMoleScreen { gameResults -> results = gameResults }
                GameMode.REACTION_DUEL -> ReactionDuelScreen { gameResults -> results = gameResults }
                GameMode.GRID_WAR -> GridWarScreen { gameResults -> results = gameResults }
                GameMode.SYNC_MOLE -> SyncMoleScreen { gameResults -> results = gameResults }
            }
        }
    }
}