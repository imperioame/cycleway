package com.cycleway.app.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.cycleway.app.ui.theme.AccentOrange
import com.cycleway.app.ui.theme.Black
import com.cycleway.app.ui.theme.Black05
import com.cycleway.app.ui.theme.Grey55
import com.cycleway.shared.model.ProcessedRoute

@Composable
fun HomeScreen(
    recentRoutes: List<ProcessedRoute>,
    onRouteSelected: (ProcessedRoute) -> Unit,
    onImportRoute: (String) -> Unit,
    onSettingsClick: () -> Unit
) {
    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val fileName = uri.lastPathSegment ?: "route"
            onImportRoute(fileName)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Black)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(40.dp))

        Text(
            "CycleWay",
            style = MaterialTheme.typography.headlineLarge,
            color = Color.White
        )

        Spacer(modifier = Modifier.height(8.dp))

        Divider(
            modifier = Modifier
                .width(40.dp)
                .height(2.dp),
            color = AccentOrange
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            "No route loaded",
            style = MaterialTheme.typography.bodyMedium,
            color = Grey55
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                importLauncher.launch(arrayOf("application/gpx+xml", "application/vnd.google-earth.kml+xml"))
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AccentOrange,
                contentColor = Black
            ),
            shape = MaterialTheme.shapes.large
        ) {
            Icon(Icons.Outlined.FolderOpen, "Import", modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Import GPX / KML")
        }

        Spacer(modifier = Modifier.height(40.dp))

        if (recentRoutes.isNotEmpty()) {
            Text(
                "Recent routes",
                style = MaterialTheme.typography.labelSmall,
                color = Grey55,
                modifier = Modifier.align(Alignment.Start)
            )

            Spacer(modifier = Modifier.height(12.dp))

            recentRoutes.take(5).forEach { route ->
                RouteCard(
                    route = route,
                    onClick = { onRouteSelected(route) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onSettingsClick() }
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Outlined.Settings,
                "Settings",
                tint = Grey55,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                "Settings",
                style = MaterialTheme.typography.bodySmall,
                color = Grey55
            )
        }
    }
}

@Composable
fun RouteCard(
    route: ProcessedRoute,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clickable { onClick() }
            .padding(vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = Black05)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    route.sourceFileName,
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Imported today",
                    style = MaterialTheme.typography.labelSmall,
                    color = Grey55
                )
            }
            Text(
                "%.1f km".format(route.totalDistance / 1000),
                style = MaterialTheme.typography.displaySmall,
                color = AccentOrange,
                textAlign = TextAlign.End
            )
        }
    }
}
