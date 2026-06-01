package com.cycleway.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.cycleway.app.ui.AppScreen
import com.cycleway.app.ui.AppViewModel
import com.cycleway.app.ui.screens.*
import com.cycleway.app.ui.theme.Black
import com.cycleway.app.ui.theme.CycleWayTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CycleWayTheme {
                val currentScreen = viewModel.currentScreen.collectAsState()
                val recentRoutes = viewModel.recentRoutes.collectAsState()
                val loadingMessage = viewModel.loadingMessage.collectAsState()
                val errorMessage = viewModel.errorMessage.collectAsState()
                val snackbarHostState = remember { SnackbarHostState() }

                LaunchedEffect(errorMessage.value) {
                    errorMessage.value?.let {
                        snackbarHostState.showSnackbar(it)
                        viewModel.dismissError()
                    }
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    when (val screen = currentScreen.value) {
                        is AppScreen.Home -> HomeScreen(
                            recentRoutes = recentRoutes.value,
                            onRouteSelected = { route ->
                                viewModel.navigateTo(AppScreen.RouteDetail(route))
                            },
                            onImportRoute = { fileName ->
                                viewModel.importRoute(fileName)
                            },
                            onSettingsClick = {
                                viewModel.navigateTo(AppScreen.Settings)
                            }
                        )
                        is AppScreen.RouteDetail -> RouteDetailScreen(
                            route = screen.route,
                            onStartNavigation = { route ->
                                viewModel.startNavigation(route)
                            },
                            onBackClick = {
                                viewModel.navigateTo(AppScreen.Home)
                            }
                        )
                        is AppScreen.Navigation -> NavigationScreen(
                            route = screen.route,
                            onStopClick = {
                                viewModel.stopNavigation()
                            }
                        )
                        is AppScreen.Settings -> SettingsScreen(
                            onBackClick = {
                                viewModel.navigateTo(AppScreen.Home)
                            }
                        )
                    }

                    if (loadingMessage.value != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Black.copy(alpha = 0.7f)),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }

                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }
            }
        }
    }
}
