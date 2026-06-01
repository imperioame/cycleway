package com.cycleway.app.route

import android.content.Context
import com.cycleway.shared.model.ProcessedRoute
import com.cycleway.shared.parser.GpxParser
import com.cycleway.shared.parser.KmlParser
import com.cycleway.shared.parser.RouteProcessor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.File
import java.io.InputStream

class RouteRepository(private val context: Context) {

    private val routesDir = File(context.filesDir, "routes")
    private val gpxParser = GpxParser()
    private val kmlParser = KmlParser()
    private val routeProcessor = RouteProcessor()
    private val json = Json { ignoreUnknownKeys = true }

    init {
        routesDir.mkdirs()
    }

    suspend fun importRoute(inputStream: InputStream, fileName: String): Result<ProcessedRoute> =
        withContext(Dispatchers.Default) {
            try {
                val trackPoints = when {
                    fileName.endsWith(".gpx", ignoreCase = true) -> gpxParser.parse(inputStream).getOrThrow()
                    fileName.endsWith(".kml", ignoreCase = true) -> kmlParser.parse(inputStream).getOrThrow()
                    else -> return@withContext Result.failure(Exception("Unsupported file format"))
                }

                val processedRoute = routeProcessor.processRoute(trackPoints, fileName)
                persistRoute(processedRoute)
                Result.success(processedRoute)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    private fun persistRoute(route: ProcessedRoute) {
        val routeFile = File(routesDir, "${route.sourceFileName}.json")
        val json = json.encodeToString(ProcessedRoute.serializer(), route)
        routeFile.writeText(json)
    }

    suspend fun loadRoute(fileName: String): Result<ProcessedRoute> =
        withContext(Dispatchers.Default) {
            try {
                val routeFile = File(routesDir, "$fileName.json")
                if (!routeFile.exists()) {
                    return@withContext Result.failure(Exception("Route file not found"))
                }
                val json = routeFile.readText()
                val route = json.let { Json.decodeFromString(ProcessedRoute.serializer(), it) }
                Result.success(route)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun deleteRoute(fileName: String): Result<Unit> =
        withContext(Dispatchers.Default) {
            try {
                val routeFile = File(routesDir, "$fileName.json")
                if (routeFile.exists()) {
                    routeFile.delete()
                }
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun listRoutes(): List<ProcessedRoute> =
        withContext(Dispatchers.Default) {
            routesDir.listFiles()?.mapNotNull { file ->
                if (file.isFile && file.name.endsWith(".json")) {
                    try {
                        val json = file.readText()
                        Json.decodeFromString(ProcessedRoute.serializer(), json)
                    } catch (e: Exception) {
                        null
                    }
                } else {
                    null
                }
            } ?: emptyList()
        }
}
