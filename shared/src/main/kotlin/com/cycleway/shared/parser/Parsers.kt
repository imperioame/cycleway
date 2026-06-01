package com.cycleway.shared.parser

import com.cycleway.shared.model.LatLng
import java.io.InputStream

class GpxParser {
    fun parse(inputStream: InputStream): Result<List<LatLng>> = try {
        val points = mutableListOf<LatLng>()
        val xmlPullParser = org.xmlpull.v1.XmlPullParserFactory.newInstance().newPullParser()
        xmlPullParser.setInput(inputStream, "UTF-8")

        var eventType = xmlPullParser.eventType
        while (eventType != org.xmlpull.v1.XmlPullParser.END_DOCUMENT) {
            when {
                eventType == org.xmlpull.v1.XmlPullParser.START_TAG &&
                (xmlPullParser.name == "trkpt" || xmlPullParser.name == "rtept") -> {
                    val lat = xmlPullParser.getAttributeValue(null, "lat")?.toDoubleOrNull()
                    val lon = xmlPullParser.getAttributeValue(null, "lon")?.toDoubleOrNull()
                    if (lat != null && lon != null) {
                        points.add(LatLng(lat, lon))
                    }
                }
            }
            eventType = xmlPullParser.next()
        }

        when {
            points.isEmpty() -> Result.failure(Exception("No track data found"))
            points.size < 2 -> Result.failure(Exception("Route must contain at least 2 points"))
            else -> Result.success(points)
        }
    } catch (e: Exception) {
        Result.failure(Exception("Failed to parse GPX file: ${e.message}"))
    }
}

class KmlParser {
    fun parse(inputStream: InputStream): Result<List<LatLng>> = try {
        val points = mutableListOf<LatLng>()
        val xmlPullParser = org.xmlpull.v1.XmlPullParserFactory.newInstance().newPullParser()
        xmlPullParser.setInput(inputStream, "UTF-8")

        var eventType = xmlPullParser.eventType
        var inCoordinates = false

        while (eventType != org.xmlpull.v1.XmlPullParser.END_DOCUMENT) {
            when {
                eventType == org.xmlpull.v1.XmlPullParser.START_TAG &&
                xmlPullParser.name == "coordinates" -> {
                    inCoordinates = true
                }
                eventType == org.xmlpull.v1.XmlPullParser.TEXT && inCoordinates -> {
                    val text = xmlPullParser.text.trim()
                    text.split(Regex("\\s+")).forEach { coord ->
                        val parts = coord.split(",")
                        if (parts.size >= 2) {
                            val lon = parts[0].toDoubleOrNull()
                            val lat = parts[1].toDoubleOrNull()
                            if (lat != null && lon != null) {
                                points.add(LatLng(lat, lon))
                            }
                        }
                    }
                    inCoordinates = false
                }
                eventType == org.xmlpull.v1.XmlPullParser.END_TAG &&
                xmlPullParser.name == "coordinates" -> {
                    inCoordinates = false
                }
            }
            eventType = xmlPullParser.next()
        }

        when {
            points.isEmpty() -> Result.failure(Exception("No track data found"))
            points.size < 2 -> Result.failure(Exception("Route must contain at least 2 points"))
            else -> Result.success(points)
        }
    } catch (e: Exception) {
        Result.failure(Exception("Failed to parse KML file: ${e.message}"))
    }
}
