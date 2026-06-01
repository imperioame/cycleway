package com.cycleway.app.service

import android.app.Service
import android.content.Intent
import android.location.Location
import android.os.Build
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.cycleway.app.MainActivity
import com.cycleway.app.R
import com.cycleway.app.navigation.NavigationEngine
import com.cycleway.shared.model.LatLng
import com.cycleway.shared.model.NavigationState
import com.cycleway.shared.model.ProcessedRoute
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.Priority
import com.google.android.gms.location.internal.SettingsData
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class NavigationForegroundService : Service() {

    @Inject
    lateinit var fusedLocationClient: FusedLocationProviderClient

    private lateinit var navigationEngine: NavigationEngine
    private lateinit var currentRoute: ProcessedRoute
    private lateinit var wakeLock: PowerManager.WakeLock
    private var powerSavingMode = false

    private val _navigationState = MutableStateFlow<NavigationState>(NavigationState.Idle)
    val navigationState: StateFlow<NavigationState> = _navigationState

    private val scope = CoroutineScope(Dispatchers.Main)

    private val locationCallback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {
            val location = result.lastLocation ?: return
            scope.launch {
                val state = navigationEngine.computeState(
                    LatLng(location.latitude, location.longitude),
                    location.speed.toDouble(),
                    System.currentTimeMillis()
                )
                _navigationState.value = state

                if (state is NavigationState.Arrived) {
                    stopSelf()
                } else {
                    updateNotification(state)
                }
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        acquireWakeLock()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        currentRoute = intent?.getParcelableExtra("route") as? ProcessedRoute ?: return START_NOT_STICKY
        navigationEngine = NavigationEngine(currentRoute)

        startForeground(NOTIFICATION_ID, createNotification("Starting..."))
        startLocationUpdates()

        return START_STICKY
    }

    private fun startLocationUpdates() {
        val locationRequest = if (powerSavingMode) {
            LocationRequest.Builder(Priority.PRIORITY_BALANCED_POWER_ACCURACY, 10000L)
                .setMinUpdateDistanceMeters(20f)
                .setWaitForAccurateLocation(false)
                .build()
        } else {
            LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 3000L)
                .setMinUpdateDistanceMeters(10f)
                .setWaitForAccurateLocation(false)
                .build()
        }

        try {
            fusedLocationClient.requestLocationUpdates(
                locationRequest,
                locationCallback,
                Looper.getMainLooper()
            )
        } catch (e: SecurityException) {
            stopSelf()
        }
    }

    private fun createNotification(message: String) =
        NotificationCompat.Builder(this, "cycleway_navigation")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("CycleWay")
            .setContentText(message)
            .setOngoing(true)
            .setContentIntent(
                android.app.PendingIntent.getActivity(
                    this, 0,
                    Intent(this, MainActivity::class.java),
                    android.app.PendingIntent.FLAG_UPDATE_CURRENT or
                    (if (Build.VERSION.SDK_INT >= 31) android.app.PendingIntent.FLAG_IMMUTABLE else 0)
                )
            )
            .build()

    private fun updateNotification(state: NavigationState) {
        val message = when (state) {
            is NavigationState.OnTrack -> "%.1f km to go".format(state.distanceToDestination / 1000)
            is NavigationState.FreeRoaming -> "%.1f km (off track)".format(state.distanceToDestination / 1000)
            is NavigationState.Approaching -> "%.0f m".format(state.distanceToDestination)
            NavigationState.Arrived -> "Arrived!"
            else -> "Navigating..."
        }
        ServiceCompat.startForeground(this, NOTIFICATION_ID, createNotification(message), 0)
    }

    private fun acquireWakeLock() {
        val powerManager = getSystemService(POWER_SERVICE) as PowerManager
        wakeLock = powerManager.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK,
            "CycleWay::NavigationWakeLock"
        )
        wakeLock.acquire(24 * 60 * 60 * 1000) // Max 24 hours
    }

    override fun onDestroy() {
        fusedLocationClient.removeLocationUpdates(locationCallback)
        if (wakeLock.isHeld) wakeLock.release()
        scope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val NOTIFICATION_ID = 1001
    }
}
