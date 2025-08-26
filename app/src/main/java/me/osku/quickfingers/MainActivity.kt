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
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import me.osku.quickfingers.ui.theme.QuickFingersTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        hideSystemUI()
        setContent {
            QuickFingersTheme {
                AppContent()
            }
        }
    }

    private fun hideSystemUI() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.systemBars())
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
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
                GameMode.FOCUS_TEST -> FocusTestScreen(onGameEnd = { gameResults -> results = gameResults }, onBack = { gameMode = null })
                GameMode.WHAC_A_MOLE -> WhacAMoleScreen(onGameEnd = { gameResults -> results = gameResults }, onBack = { gameMode = null })
                GameMode.DISTRACTION_FOCUS -> DistractionFocusScreen(onGameEnd = { gameResults -> results = gameResults }, onBack = { gameMode = null })
                GameMode.REACTION_DUEL -> ReactionDuelScreen(onGameEnd = { gameResults -> results = gameResults }, onBack = { gameMode = null })
                GameMode.GRID_WAR -> GridWarScreen(onGameEnd = { gameResults -> results = gameResults }, onBack = { gameMode = null })
                GameMode.SYNC_MOLE -> SyncMoleScreen(onGameEnd = { gameResults -> results = gameResults }, onBack = { gameMode = null })
            }
        }
    }
}