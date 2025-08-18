package me.osku.quickfingers

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ResultScreen(
    results: Map<String, String>,
    onRematch: () -> Unit,
    onChangeMode: () -> Unit
) {
    BackHandler(onBack = onChangeMode)

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Results", fontSize = 32.sp, modifier = Modifier.padding(bottom = 16.dp))
        results.forEach { (key, value) ->
            Text("$key: $value", fontSize = 20.sp)
        }
        Button(onClick = onRematch, modifier = Modifier.padding(top = 16.dp)) {
            Text("Rematch", fontSize = 18.sp)
        }
        Button(onClick = onChangeMode) {
            Text("Change Mode", fontSize = 18.sp)
        }
    }
}
