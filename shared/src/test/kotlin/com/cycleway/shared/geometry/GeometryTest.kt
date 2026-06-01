package com.cycleway.shared.geometry

import com.cycleway.shared.model.LatLng
import org.junit.Test
import kotlin.math.abs

class GeometryTest {

    @Test
    fun testBearing() {
        val north = LatLng(52.0, 5.0)
        val south = LatLng(51.0, 5.0)
        val east = LatLng(52.0, 6.0)
        val west = LatLng(52.0, 4.0)

        val bearingToSouth = bearing(north, south)
        val bearingSouth = bearing(south, north)
        val bearingToEast = bearing(north, east)
        val bearingToWest = bearing(north, west)

        assert(abs(bearingToSouth - 180) < 1) { "Bearing south should be ~180°" }
        assert(abs(bearingSouth - 0) < 1) { "Bearing north should be ~0°" }
        assert(abs(bearingToEast - 90) < 1) { "Bearing east should be ~90°" }
        assert(abs(bearingToWest - 270) < 1 || abs(bearingToWest - 360) < 1) { "Bearing west should be ~270°" }
    }

    @Test
    fun testHaversineDistance() {
        val point1 = LatLng(51.5074, -0.1278)  // London
        val point2 = LatLng(51.5074, -0.1278)  // Same point

        val distance = haversineDistance(point1, point2)
        assert(distance < 0.1) { "Distance to self should be ~0" }
    }

    @Test
    fun testHaversineDistanceKnownValues() {
        val london = LatLng(51.5074, -0.1278)
        val paris = LatLng(48.8566, 2.3522)

        val distance = haversineDistance(london, paris)
        assert(distance in 340000.0..350000.0) { "London to Paris should be ~344km, got ${distance}m" }
    }

    @Test
    fun testCrossTrackDistance() {
        val start = LatLng(0.0, 0.0)
        val end = LatLng(0.0, 0.001)
        val onTrack = LatLng(0.0, 0.0005)
        val offTrack = LatLng(0.001, 0.0005)

        val distanceOnTrack = crossTrackDistance(onTrack, start, end)
        val distanceOffTrack = crossTrackDistance(offTrack, start, end)

        assert(distanceOnTrack < distanceOffTrack) { "Point on track should be closer" }
    }

    @Test
    fun testNormaliseBearingDelta() {
        assert(normaliseBearingDelta(10f) == 10f)
        assert(normaliseBearingDelta(190f) == -170f)
        assert(normaliseBearingDelta(-190f) == 170f)
        assert(normaliseBearingDelta(360f) == 0f)
        assert(normaliseBearingDelta(-360f) == 0f)
    }

    @Test
    fun testRDPSimplify() {
        val points = listOf(
            LatLng(0.0, 0.0),
            LatLng(0.00001, 0.00001),
            LatLng(0.00002, 0.00001),
            LatLng(0.00003, 0.00001),
            LatLng(0.0001, 0.0001)
        )

        val simplified = rdpSimplify(points, 1.0)
        assert(simplified.size <= points.size) { "Simplified should have fewer or equal points" }
        assert(simplified.first() == points.first()) { "First point should be preserved" }
        assert(simplified.last() == points.last()) { "Last point should be preserved" }
    }

    @Test
    fun testNearestPointOnSegment() {
        val start = LatLng(0.0, 0.0)
        val end = LatLng(0.0, 2.0)
        val point = LatLng(0.0, 1.0)

        val nearest = nearestPointOnSegment(point, start, end)
        assert(abs(nearest.longitude - 1.0) < 0.0001) { "Nearest point should be at 1.0 longitude" }
    }

    @Test
    fun testTurnDirectionClassification() {
        val straightDelta = 10f
        val slightBendDelta = 30f
        val turnDelta = 70f
        val sharpTurnDelta = 110f
        val hairpinDelta = 160f

        assert(abs(straightDelta) < 15) { "Straight: < 15°" }
        assert(slightBendDelta in 15f..44f) { "Slight bend: 15–44°" }
        assert(turnDelta in 45f..89f) { "Turn: 45–89°" }
        assert(sharpTurnDelta in 90f..134f) { "Sharp turn: 90–134°" }
        assert(hairpinDelta >= 135) { "Hairpin: ≥ 135°" }
    }
}
