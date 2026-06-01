package com.cycleway.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.StopCircle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.cycleway.app.ui.theme.AccentOrange
import com.cycleway.app.ui.theme.Black
import com.cycleway.app.ui.theme.Black05
import com.cycleway.app.ui.theme.Grey55
import com.cycleway.shared.model.ProcessedRoute
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.views.MapView

@Composable
fun NavigationScreen(
    route: ProcessedRoute,
    onStopClick: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(
            factory = { context ->
                MapView(context).apply {
                    setTileSource(TileSourceFactory.MAPNIK)
                    setMultiTouchControls(true)
                    controller.setZoom(16.0)

                    val centerPoint = route.startPoint
                    controller.setCenter(
                        org.osmdroid.util.GeoPoint(
                            centerPoint.latitude,
                            centerPoint.longitude
                        )
                    )
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            TopNavigationPanel()
            BottomNavigationPanel(route, onStopClick)
        }
    }
}

@Composable
fun TopNavigationPanel() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(8.dp),
        colors = CardDefaults.cardColors(containerColor = Black05)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "On track",
                style = MaterialTheme.typography.titleSmall,
                color = Color.White
            )
            IconButton(onClick = {}) {
                Icon(
                    Icons.Outlined.StopCircle,
                    "Stop",
                    tint = Grey55,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
fun BottomNavigationPanel(route: ProcessedRoute, onStopClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .padding(8.dp),
        colors = CardDefaults.cardColors(containerColor = Black05)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    "%.1f km".format(route.totalDistance / 1000),
                    style = MaterialTheme.typography.displaySmall,
                    color = Color.White
                )
                Text("Distance", style = MaterialTheme.typography.labelSmall, color = Grey55)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    "~1h 30m",
                    style = MaterialTheme.typography.displaySmall,
                    color = Color.White
                )
                Text("ETA", style = MaterialTheme.typography.labelSmall, color = Grey55)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    "0 km/h",
                    style = MaterialTheme.typography.bodySmall,
                    color = Grey55
                )
                Text("Speed", style = MaterialTheme.typography.labelSmall, color = Grey55)
            }
        }
    }
}
