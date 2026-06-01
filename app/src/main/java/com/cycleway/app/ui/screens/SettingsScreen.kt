package com.cycleway.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.cycleway.app.ui.theme.AccentOrange
import com.cycleway.app.ui.theme.Black
import com.cycleway.app.ui.theme.Black05
import com.cycleway.app.ui.theme.Grey55

@Composable
fun SettingsScreen(onBackClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Black)
    ) {
        TopAppBar(
            title = { Text("Settings", color = Color.White) },
            navigationIcon = {
                IconButton(onClick = onBackClick) {
                    Icon(Icons.Outlined.ArrowBack, "Back", tint = Color.White)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Black05)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Text(
                "SOUND & HAPTICS",
                style = MaterialTheme.typography.labelSmall,
                color = AccentOrange,
                modifier = Modifier.padding(top = 16.dp)
            )

            var soundEnabled by remember { mutableStateOf(true) }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Sound enabled", style = MaterialTheme.typography.bodyMedium, color = Color.White)
                    Text("Navigation sounds", style = MaterialTheme.typography.labelSmall, color = Grey55)
                }
                Switch(
                    checked = soundEnabled,
                    onCheckedChange = { soundEnabled = it }
                )
            }

            var vibrationEnabled by remember { mutableStateOf(true) }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Vibration enabled", style = MaterialTheme.typography.bodyMedium, color = Color.White)
                    Text("Navigation haptics", style = MaterialTheme.typography.labelSmall, color = Grey55)
                }
                Switch(
                    checked = vibrationEnabled,
                    onCheckedChange = { vibrationEnabled = it }
                )
            }

            Text(
                "POWER",
                style = MaterialTheme.typography.labelSmall,
                color = AccentOrange,
                modifier = Modifier.padding(top = 24.dp)
            )

            var batteryThreshold by remember { mutableStateOf(20) }
            Text(
                "Auto power saving below",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White,
                modifier = Modifier.padding(top = 16.dp)
            )
            Slider(
                value = batteryThreshold.toFloat(),
                onValueChange = { batteryThreshold = it.toInt() },
                valueRange = 5f..50f,
                steps = 8,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                "$batteryThreshold%",
                style = MaterialTheme.typography.bodySmall,
                color = Grey55
            )
        }
    }
}
