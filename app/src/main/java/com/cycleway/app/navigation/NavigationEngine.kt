package com.cycleway.app.navigation

import com.cycleway.shared.geometry.*
import com.cycleway.shared.model.*
import kotlin.math.abs

class NavigationEngine(
    private val route: ProcessedRoute,
    private val intermediateMarkerDistanceKm: Int = 25
) {
    private var lastOnTrackCount = 0
    private var lastFreeRoamingCount = 0
    private var speedBuffer = mutableListOf<Double>()
    private var lastNavigationState: NavigationState = NavigationState.Idle
    private var lastComputedTrackIndex = 0

    companion object {
        const val ON_TRACK_THRESHOLD_M = 30.0
        const val HYSTERESIS_COUNT = 2
        const val MIN_SPEED_MS = 0.8
        const val PESSIMISM_FACTOR = 1.4
        const val SPEED_BUFFER_SECONDS = 60
        const val APPROACHING_DISTANCE_M = 2000.0
    }

    fun computeState(
        currentPosition: LatLng,
        currentSpeedMs: Double,
        timestamp: Long
    ): NavigationState {
        updateSpeedBuffer(currentSpeedMs, timestamp)

        val (trackIndex, crossTrack) = findNearestSegment(currentPosition)
        lastComputedTrackIndex = trackIndex

        val isOnTrack = evaluateOnTrack(crossTrack)

        val distanceToDestination = if (isOnTrack) {
            calculateDistanceAlongRoute(trackIndex, currentPosition)
        } else {
            haversineDistance(currentPosition, route.destination)
        }

        val isApproaching = distanceToDestination <= APPROACHING_DISTANCE_M

        val averageSpeed = speedBuffer.average()

        return if (distanceToDestination <= 30.0) {
            NavigationState.Arrived
        } else if (isApproaching && distanceToDestination <= 500.0) {
            NavigationState.Approaching(
                currentPosition = currentPosition,
                distanceToDestination = distanceToDestination,
                bearingToDestination = bearing(currentPosition, route.destination)
            )
        } else if (isOnTrack) {
            val nextTurn = findNextTurn(trackIndex)
            val distanceToNextTurn = if (nextTurn != null) {
                calculateDistanceAlongRoute(trackIndex, currentPosition, nextTurn.index)
            } else {
                0.0
            }

            val eta = if (averageSpeed > MIN_SPEED_MS) {
                (distanceToDestination / averageSpeed).toLong()
            } else {
                -1L
            }

            NavigationState.OnTrack(
                currentPosition = currentPosition,
                nextTurn = nextTurn,
                distanceToNextTurn = distanceToNextTurn,
                distanceToDestination = distanceToDestination,
                etaSeconds = eta,
                currentSpeed = currentSpeedMs,
                isApproaching = isApproaching
            )
        } else {
            val eta = if (averageSpeed > MIN_SPEED_MS) {
                ((distanceToDestination / averageSpeed) * PESSIMISM_FACTOR).toLong()
            } else {
                -1L
            }

            NavigationState.FreeRoaming(
                currentPosition = currentPosition,
                bearingToDestination = bearing(currentPosition, route.destination),
                distanceToDestination = distanceToDestination,
                pessimisticEtaSeconds = eta,
                isApproaching = isApproaching
            )
        }
    }

    private fun findNearestSegment(position: LatLng): Pair<Int, Double> {
        var minDistance = Double.MAX_VALUE
        var nearestIndex = 0

        for (i in 0 until route.trackPoints.size - 1) {
            val distance = crossTrackDistance(
                position,
                route.trackPoints[i],
                route.trackPoints[i + 1]
            )
            if (distance < minDistance) {
                minDistance = distance
                nearestIndex = i
            }
        }

        return Pair(nearestIndex, minDistance)
    }

    private fun evaluateOnTrack(crossTrack: Double): Boolean {
        val wasOnTrack = lastNavigationState is NavigationState.OnTrack

        return when {
            crossTrack <= ON_TRACK_THRESHOLD_M -> {
                lastFreeRoamingCount = 0
                lastOnTrackCount++
                lastOnTrackCount >= HYSTERESIS_COUNT
            }
            crossTrack > ON_TRACK_THRESHOLD_M -> {
                lastOnTrackCount = 0
                lastFreeRoamingCount++
                wasOnTrack && lastFreeRoamingCount < HYSTERESIS_COUNT
            }
            else -> wasOnTrack
        }
    }

    private fun findNextTurn(currentTrackIndex: Int): TurnEvent? {
        return route.turnEvents.firstOrNull { it.index > currentTrackIndex }
    }

    private fun calculateDistanceAlongRoute(
        fromIndex: Int,
        fromPosition: LatLng,
        toIndex: Int = route.trackPoints.size - 1
    ): Double {
        var distance = haversineDistance(fromPosition, route.trackPoints[fromIndex + 1])

        for (i in fromIndex + 1 until minOf(toIndex, route.trackPoints.size - 1)) {
            distance += haversineDistance(route.trackPoints[i], route.trackPoints[i + 1])
        }

        return distance
    }

    private fun updateSpeedBuffer(speedMs: Double, timestamp: Long) {
        if (speedMs >= MIN_SPEED_MS) {
            speedBuffer.add(speedMs)

            val cutoffTime = timestamp - (SPEED_BUFFER_SECONDS * 1000)
            speedBuffer.removeAll { it < MIN_SPEED_MS }

            if (speedBuffer.size > SPEED_BUFFER_SECONDS) {
                speedBuffer = speedBuffer.takeLast(SPEED_BUFFER_SECONDS).toMutableList()
            }
        }
    }
}
