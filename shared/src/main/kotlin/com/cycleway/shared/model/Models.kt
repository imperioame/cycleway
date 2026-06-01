package com.cycleway.shared.model

import kotlinx.serialization.Serializable

data class LatLng(val latitude: Double, val longitude: Double)

enum class TurnDirection {
    LEFT, SLIGHT_LEFT, RIGHT, SLIGHT_RIGHT, SHARP_LEFT, SHARP_RIGHT, HAIRPIN_LEFT, HAIRPIN_RIGHT, STRAIGHT, U_TURN
}

@Serializable
data class TurnEvent(
    val index: Int,
    val position: LatLng,
    val angleDelta: Float,
    val direction: String,
    val distanceFromStart: Double,
    val firstCueDistance: Double = 0.0,
    val secondCueDistance: Double = 0.0,
    var firstCueFired: Boolean = false,
    var secondCueFired: Boolean = false
)

@Serializable
data class IntermediateMarker(
    val position: LatLng,
    val distanceFromStart: Double,
    val distanceToDestination: Double
)

@Serializable
data class ProcessedRoute(
    val trackPoints: List<LatLng>,
    val totalDistance: Double,
    val turnEvents: List<TurnEvent>,
    val intermediateMarkers: List<IntermediateMarker>,
    val destination: LatLng,
    val sourceFileName: String,
    val startPoint: LatLng = trackPoints.firstOrNull() ?: LatLng(0.0, 0.0)
)

@Serializable
data class Waypoint(
    val latLng: LatLng,
    val name: String = "",
    val description: String = ""
)

@Serializable
data class Route(
    val name: String,
    val waypoints: List<Waypoint>,
    val distance: Double = 0.0
)

@Serializable
data class TurnEventData(
    val direction: String,
    val distanceMetres: Double,
    val angleDelta: Float
)

@Serializable
data class NavigationStateJson(
    val type: String,
    val position: Map<String, Double>?,
    val bearingToDestination: Float?,
    val distanceToDestination: Double?,
    val nextTurn: TurnEventData?,
    val etaSeconds: Long?,
    val isEtaPessimistic: Boolean?,
    val currentSpeedMs: Double?,
    val isApproaching: Boolean?,
    val timestamp: Long?
)

sealed class NavigationState {
    object Idle : NavigationState()
    data class OnTrack(
        val currentPosition: LatLng,
        val nextTurn: TurnEvent? = null,
        val distanceToNextTurn: Double = 0.0,
        val distanceToDestination: Double = 0.0,
        val etaSeconds: Long = -1L,
        val currentSpeed: Double = 0.0,
        val isApproaching: Boolean = false
    ) : NavigationState()
    data class FreeRoaming(
        val currentPosition: LatLng,
        val bearingToDestination: Float = 0f,
        val distanceToDestination: Double = 0.0,
        val pessimisticEtaSeconds: Long = -1L,
        val isApproaching: Boolean = false
    ) : NavigationState()
    data class Approaching(
        val currentPosition: LatLng,
        val distanceToDestination: Double = 0.0,
        val bearingToDestination: Float = 0f
    ) : NavigationState()
    object Arrived : NavigationState()
}

@Serializable
data class WeatherData(
    val temperatureCelsius: Float,
    val wmoCode: Int,
    val fetchedAtMs: Long
)
