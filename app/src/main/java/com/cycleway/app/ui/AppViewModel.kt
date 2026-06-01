package com.cycleway.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cycleway.app.route.RouteRepository
import com.cycleway.app.settings.MobileSettingsRepository
import com.cycleway.shared.model.ProcessedRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class AppScreen {
    object Home : AppScreen()
    data class RouteDetail(val route: ProcessedRoute) : AppScreen()
    data class Navigation(val route: ProcessedRoute) : AppScreen()
    object Settings : AppScreen()
}

@HiltViewModel
class AppViewModel @Inject constructor(
    private val routeRepository: RouteRepository,
    private val settingsRepository: MobileSettingsRepository
) : ViewModel() {

    private val _currentScreen = MutableStateFlow<AppScreen>(AppScreen.Home)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _recentRoutes = MutableStateFlow<List<ProcessedRoute>>(emptyList())
    val recentRoutes: StateFlow<List<ProcessedRoute>> = _recentRoutes.asStateFlow()

    private val _loadingMessage = MutableStateFlow<String?>(null)
    val loadingMessage: StateFlow<String?> = _loadingMessage.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        loadRecentRoutes()
    }

    fun navigateTo(screen: AppScreen) {
        _currentScreen.value = screen
    }

    fun importRoute(uri: String) {
        viewModelScope.launch {
            _loadingMessage.value = "Importing route..."
            try {
                // File import would be handled via ContentResolver
                // This is a placeholder for the actual import logic
                loadRecentRoutes()
                _loadingMessage.value = null
            } catch (e: Exception) {
                _errorMessage.value = "Failed to import: ${e.message}"
                _loadingMessage.value = null
            }
        }
    }

    fun startNavigation(route: ProcessedRoute) {
        _currentScreen.value = AppScreen.Navigation(route)
    }

    fun stopNavigation() {
        _currentScreen.value = AppScreen.Home
    }

    fun dismissError() {
        _errorMessage.value = null
    }

    private fun loadRecentRoutes() {
        viewModelScope.launch {
            try {
                val routes = routeRepository.listRoutes()
                _recentRoutes.value = routes.sortedByDescending { it.sourceFileName }
            } catch (e: Exception) {
                _errorMessage.value = "Failed to load routes: ${e.message}"
            }
        }
    }
}
