package com.cycleway.shared.geometry

import com.cycleway.shared.model.LatLng
import kotlin.math.*

const val EARTH_RADIUS_M = 6371000.0

fun bearing(from: LatLng, to: LatLng): Float {
    val lat1 = Math.toRadians(from.latitude)
    val lon1 = Math.toRadians(from.longitude)
    val lat2 = Math.toRadians(to.latitude)
    val lon2 = Math.toRadians(to.longitude)

    val y = sin(lon2 - lon1) * cos(lat2)
    val x = cos(lat1) * sin(lat2) - sin(lat1) * cos(lat2) * cos(lon2 - lon1)
    val bearing = atan2(y, x)

    return (Math.toDegrees(bearing).toFloat() + 360) % 360
}

fun haversineDistance(from: LatLng, to: LatLng): Double {
    val lat1 = Math.toRadians(from.latitude)
    val lon1 = Math.toRadians(from.longitude)
    val lat2 = Math.toRadians(to.latitude)
    val lon2 = Math.toRadians(to.longitude)

    val dLat = lat2 - lat1
    val dLon = lon2 - lon1

    val a = sin(dLat / 2).pow(2) + cos(lat1) * cos(lat2) * sin(dLon / 2).pow(2)
    val c = 2 * atan2(sqrt(a), sqrt(1 - a))

    return EARTH_RADIUS_M * c
}

fun crossTrackDistance(p: LatLng, a: LatLng, b: LatLng): Double {
    val lat1 = Math.toRadians(a.latitude)
    val lon1 = Math.toRadians(a.longitude)
    val lat2 = Math.toRadians(b.latitude)
    val lon2 = Math.toRadians(b.longitude)
    val lat3 = Math.toRadians(p.latitude)
    val lon3 = Math.toRadians(p.longitude)

    val d13 = haversineDistance(a, p)
    val bearing13 = Math.toRadians(bearing(a, p).toDouble())
    val bearing12 = Math.toRadians(bearing(a, b).toDouble())

    val dXt = asin(sin(d13 / EARTH_RADIUS_M) * sin(bearing13 - bearing12))
    return abs(EARTH_RADIUS_M * dXt)
}

fun nearestPointOnSegment(p: LatLng, a: LatLng, b: LatLng): LatLng {
    val d = haversineDistance(a, b)
    if (d == 0.0) return a

    val t = ((p.latitude - a.latitude) * (b.latitude - a.latitude) +
             (p.longitude - a.longitude) * (b.longitude - a.longitude)) / (d * d)
    val t0 = t.coerceIn(0.0, 1.0)

    return LatLng(
        a.latitude + t0 * (b.latitude - a.latitude),
        a.longitude + t0 * (b.longitude - a.longitude)
    )
}

fun normaliseBearingDelta(delta: Float): Float {
    var d = delta
    while (d > 180) d -= 360
    while (d < -180) d += 360
    return d
}

fun rdpSimplify(points: List<LatLng>, epsilon: Double): List<LatLng> {
    if (points.size < 3) return points

    var dmax = 0.0
    var index = 0

    for (i in 1 until points.size - 1) {
        val d = crossTrackDistance(points[i], points[0], points[points.size - 1])
        if (d > dmax) {
            index = i
            dmax = d
        }
    }

    return if (dmax > epsilon) {
        val rec1 = rdpSimplify(points.subList(0, index + 1), epsilon)
        val rec2 = rdpSimplify(points.subList(index, points.size), epsilon)
        rec1.dropLast(1) + rec2
    } else {
        listOf(points[0], points[points.size - 1])
    }
}
