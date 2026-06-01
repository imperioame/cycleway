package com.cycleway.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.cycleway.app.ui.theme.AccentOrange
import com.cycleway.app.ui.theme.BatteryFull
import com.cycleway.app.ui.theme.Black
import com.cycleway.app.ui.theme.Black05
import com.cycleway.app.ui.theme.Grey55
import com.cycleway.shared.geometry.haversineDistance
import com.cycleway.shared.model.ProcessedRoute
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.views.MapView

@Composable
fun RouteDetailScreen(
    route: ProcessedRoute,
    onStartNavigation: (ProcessedRoute) -> Unit,
    onBackClick: () -> Unit
) {
    val totalDistance = route.totalDistance / 1000
    val turnCount = route.turnEvents.size
    val estimatedDurationHours = (totalDistance / 20).toInt()
    val estimatedDurationMinutes = ((totalDistance % 20) / 20 * 60).toInt()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Black)
    ) {
        TopAppBar(
            title = {
                Text(
                    route.sourceFileName.take(20),
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White
                )
            },
            navigationIcon = {
                IconButton(onClick = onBackClick) {
                    Icon(
                        Icons.Outlined.ArrowBack,
                        "Back",
                        tint = Color.White
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Black05,
                titleContentColor = Color.White
            )
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
                .background(Black05)
        ) {
            AndroidView(
                factory = { context ->
                    MapView(context).apply {
                        setTileSource(TileSourceFactory.MAPNIK)
                        setMultiTouchControls(true)
                        controller.setZoom(14.0)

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
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            RouteStatRow("Total distance", "%.1f km".format(totalDistance))
            Spacer(modifier = Modifier.height(8.dp))
            RouteStatRow("Detected turns", turnCount.toString())
            Spacer(modifier = Modifier.height(8.dp))
            RouteStatRow(
                "Est. duration",
                "%dh %dm".format(estimatedDurationHours, estimatedDurationMinutes)
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = { onStartNavigation(route) },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .padding(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AccentOrange,
                contentColor = Black
            )
        ) {
            Text("Start Navigation")
        }
    }
}

@Composable
fun RouteStatRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            color = Grey55
        )
        Text(
            value,
            style = MaterialTheme.typography.displaySmall,
            color = Color.White
        )
    }
}
