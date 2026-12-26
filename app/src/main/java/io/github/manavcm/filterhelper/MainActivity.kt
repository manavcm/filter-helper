package io.github.manavcm.filterhelper

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import io.github.manavcm.filterhelper.ask.AskScreen
import io.github.manavcm.filterhelper.filter.*
import io.github.manavcm.filterhelper.ui.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var asking by rememberSaveable { mutableStateOf(false) }
            var saved by rememberSaveable { mutableStateOf(listOf(0, 0, 5, 0, 0)) }
            val sample = Sample(Liquid.entries[saved[0]], Purpose.entries[saved[1]], saved[2], saved[3] == 1, saved[4] == 1)
            // light symbols on the dark top of Find, dark ones on Ask
            LaunchedEffect(asking) {
                enableEdgeToEdge(statusBarStyle = if (asking) SystemBarStyle.light(0, 0) else SystemBarStyle.dark(0))
            }
            BackHandler(asking) { asking = false }
            FilterHelperTheme {
                Column(Modifier.fillMaxSize().background(Look.Paper)) {
                    Box(Modifier.weight(1f)) {
                        if (asking) AskScreen(question(sample), sample)
                        else FindScreen(sample, { saved = listOf(it.liquid.ordinal, it.purpose.ordinal, it.volumeMl, if (it.protein) 1 else 0, if (it.cloudy) 1 else 0) }) { asking = true }
                    }
                    Row(Modifier.fillMaxWidth().background(Look.Card).windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal)).padding(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Tab("Find", !asking) { asking = false }
                        Tab("Ask", asking) { asking = true }
                    }
                }
            }
        }
    }
}

@Composable
private fun RowScope.Tab(name: String, on: Boolean, onClick: () -> Unit) = Box(
    Modifier.weight(1f).heightIn(min = 48.dp).clip(RoundedCornerShape(14.dp)).background(if (on) Color(0xFFE1EFEC) else Color.Transparent)
        .selectable(on, role = Role.Tab, onClick = onClick),
    contentAlignment = Alignment.Center,
) { Text(name, style = MaterialTheme.typography.labelLarge, color = if (on) Look.Water else Look.Soft) }
