package com.cycleway.shared.parser

import com.cycleway.shared.geometry.bearing
import com.cycleway.shared.geometry.haversineDistance
import com.cycleway.shared.geometry.normaliseBearingDelta
import com.cycleway.shared.geometry.rdpSimplify
import com.cycleway.shared.model.IntermediateMarker
import com.cycleway.shared.model.LatLng
import com.cycleway.shared.model.ProcessedRoute
import com.cycleway.shared.model.TurnDirection
import com.cycleway.shared.model.TurnEvent

class RouteProcessor {

    fun processRoute(
        trackPoints: List<LatLng>,
        sourceFileName: String,
        intermediateMarkerDistanceKm: Int = 25
    ): ProcessedRoute {
        require(trackPoints.size >= 2) { "Route must have at least 2 points" }

        val simplifiedPoints = rdpSimplify(trackPoints, 5.0)
        val turnEvents = detectTurns(simplifiedPoints)
        val totalDistance = calculateTotalDistance(simplifiedPoints)
        val intermediateMarkers = calculateIntermediateMarkers(
            simplifiedPoints,
            totalDistance,
            intermediateMarkerDistanceKm * 1000.0
        )

        return ProcessedRoute(
            trackPoints = simplifiedPoints,
            totalDistance = totalDistance,
            turnEvents = turnEvents,
            intermediateMarkers = intermediateMarkers,
            destination = simplifiedPoints.last(),
            sourceFileName = sourceFileName,
            startPoint = simplifiedPoints.first()
        )
    }

    private fun detectTurns(points: List<LatLng>): List<TurnEvent> {
        val turns = mutableListOf<TurnEvent>()
        var distanceFromStart = 0.0

        for (i in 1 until points.size - 1) {
            val prev = points[i - 1]
            val current = points[i]
            val next = points[i + 1]

            val incomingBearing = bearing(prev, current)
            val outgoingBearing = bearing(current, next)
            val angleDelta = normaliseBearingDelta(outgoingBearing - incomingBearing)

            val segmentDistance = haversineDistance(prev, current)
            distanceFromStart += segmentDistance

            val direction = classifyTurn(angleDelta)
            if (direction != TurnDirection.STRAIGHT && direction != TurnDirection.SLIGHT_LEFT && direction != TurnDirection.SLIGHT_RIGHT) {
                val (firstCueDistance, secondCueDistance) = getTurnCueDistances(angleDelta)
                val turn = TurnEvent(
                    index = i,
                    position = current,
                    angleDelta = angleDelta,
                    direction = direction.name,
                    distanceFromStart = distanceFromStart,
                    firstCueDistance = firstCueDistance,
                    secondCueDistance = secondCueDistance
                )
                turns.add(turn)
            }
        }

        return turns
    }

    private fun classifyTurn(angleDelta: Float): TurnDirection = when {
        angleDelta in -15f..15f -> TurnDirection.STRAIGHT
        angleDelta in 15f..44f -> TurnDirection.SLIGHT_RIGHT
        angleDelta in -44f..-15f -> TurnDirection.SLIGHT_LEFT
        angleDelta in 45f..89f -> TurnDirection.RIGHT
        angleDelta in -89f..-45f -> TurnDirection.LEFT
        angleDelta in 90f..134f -> TurnDirection.SHARP_RIGHT
        angleDelta in -134f..-90f -> TurnDirection.SHARP_LEFT
        angleDelta >= 135 -> TurnDirection.HAIRPIN_RIGHT
        angleDelta <= -135 -> TurnDirection.HAIRPIN_LEFT
        else -> TurnDirection.STRAIGHT
    }

    private fun getTurnCueDistances(angleDelta: Float): Pair<Double, Double> = when {
        angleDelta in 45f..89f || angleDelta in -89f..-45f -> Pair(300.0, 50.0)
        angleDelta in 90f..134f || angleDelta in -134f..-90f -> Pair(400.0, 60.0)
        angleDelta >= 135 || angleDelta <= -135 -> Pair(500.0, 80.0)
        else -> Pair(0.0, 0.0)
    }

    private fun calculateTotalDistance(points: List<LatLng>): Double {
        var total = 0.0
        for (i in 1 until points.size) {
            total += haversineDistance(points[i - 1], points[i])
        }
        return total
    }

    private fun calculateIntermediateMarkers(
        points: List<LatLng>,
        totalDistance: Double,
        intervalMetres: Double
    ): List<IntermediateMarker> {
        val markers = mutableListOf<IntermediateMarker>()
        var currentDistance = 0.0
        var nextMarkerDistance = intervalMetres

        for (i in 1 until points.size) {
            val segmentDistance = haversineDistance(points[i - 1], points[i])
            val segmentStart = currentDistance
            val segmentEnd = currentDistance + segmentDistance

            while (nextMarkerDistance in segmentStart..segmentEnd) {
                val fraction = (nextMarkerDistance - segmentStart) / segmentDistance
                val markerPoint = LatLng(
                    points[i - 1].latitude + fraction * (points[i].latitude - points[i - 1].latitude),
                    points[i - 1].longitude + fraction * (points[i].longitude - points[i - 1].longitude)
                )
                markers.add(
                    IntermediateMarker(
                        position = markerPoint,
                        distanceFromStart = nextMarkerDistance,
                        distanceToDestination = totalDistance - nextMarkerDistance
                    )
                )
                nextMarkerDistance += intervalMetres
            }

            currentDistance = segmentEnd
        }

        return markers
    }
}
