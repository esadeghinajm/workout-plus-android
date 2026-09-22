package com.workoutplus.app.data.run

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
import android.util.Log
import androidx.core.content.ContextCompat
import com.workoutplus.app.data.local.entity.RunSession
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.max
import kotlin.math.min

data class RunState(
    val running: Boolean = false,
    val startTime: Long = 0L,
    val elapsedSec: Int = 0,
    val distanceMeters: Double = 0.0,
    val elevationGainM: Double = 0.0,
    val currentSpeedMps: Double = 0.0,
    val usedGps: Boolean = true,
    val gpsEnabled: Boolean = false,
    val manualDistanceMeters: Double = 0.0,
    val calories: Double = 0.0,
    val bodyweightKg: Double = 70.0,
    val hasWeight: Boolean = false,
) {
    /** Total distance — GPS plus anything typed in manually. */
    val totalDistanceMeters: Double get() = distanceMeters + manualDistanceMeters

    val paceSecPerKm: Double
        get() {
            val d = totalDistanceMeters
            return if (d > 5 && elapsedSec > 0) elapsedSec / (d / 1000.0) else 0.0
        }
}

@Serializable
private data class RunSnapshot(
    val startTime: Long,
    val distanceMeters: Double,
    val elevationGainM: Double,
    val manualDistanceMeters: Double,
    val usedGps: Boolean,
)

@Singleton
class RunTracker @Inject constructor(@ApplicationContext private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private val snapshotFile = File(context.filesDir, "active-run.json")
    private val locationManager =
        context.getSystemService(Context.LOCATION_SERVICE) as LocationManager

    private val _state = MutableStateFlow(RunState())
    val state: StateFlow<RunState> = _state.asStateFlow()

    private var lastLocation: Location? = null
    private var lastAltitude: Double? = null
    private var tickJob: Job? = null

    private val listener = object : LocationListener {
        override fun onLocationChanged(location: Location) {
            onNewLocation(location)
        }

        override fun onProviderEnabled(provider: String) {}
        override fun onProviderDisabled(provider: String) {}
        @Deprecated("Deprecated in Java")
        override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
    }

    fun start(useGps: Boolean, bodyweightKg: Double?, hasWeight: Boolean) {
        val now = System.currentTimeMillis()
        _state.value = RunState(
            running = true,
            startTime = now,
            usedGps = useGps,
            bodyweightKg = bodyweightKg ?: 70.0,
            hasWeight = hasWeight,
        )
        lastLocation = null
        lastAltitude = null
        startTicker()
        if (useGps) startLocation()
        persist()
        RunNotification.start(context, _state.value)
    }

    fun setManualDistance(meters: Double) {
        _state.value = _state.value.copy(manualDistanceMeters = meters.coerceAtLeast(0.0))
        recomputeCalories()
        persist()
    }

    fun cancel() {
        stopEverything()
        _state.value = RunState()
        clearSnapshot()
        RunNotification.stop(context)
    }

    /** Stops tracking and returns the finished session, or null if too short. */
    fun finish(): RunSession? {
        val s = _state.value
        if (!s.running) return null
        val end = System.currentTimeMillis()
        stopEverything()
        val duration = ((end - s.startTime) / 1000).toInt()
        val session = RunSession(
            id = UUID.randomUUID().toString(),
            startDate = s.startTime,
            endDate = end,
            distanceMeters = s.totalDistanceMeters,
            durationSec = duration,
            elevationGainM = s.elevationGainM,
            calories = s.calories,
            usedGps = s.usedGps,
        )
        _state.value = RunState()
        clearSnapshot()
        RunNotification.stop(context)
        return session
    }

    // MARK: GPS

    @SuppressLint("MissingPermission")
    private fun startLocation() {
        if (!hasLocationPermission()) {
            _state.value = _state.value.copy(gpsEnabled = false)
            return
        }
        try {
            val providers = buildList {
                if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) add(LocationManager.GPS_PROVIDER)
                if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) add(LocationManager.NETWORK_PROVIDER)
            }
            if (providers.isEmpty()) {
                _state.value = _state.value.copy(gpsEnabled = false)
                return
            }
            _state.value = _state.value.copy(gpsEnabled = true)
            providers.forEach { provider ->
                locationManager.requestLocationUpdates(provider, 1000L, 1f, listener, Looper.getMainLooper())
            }
        } catch (e: SecurityException) {
            Log.e("RunTracker", "Location permission: ${e.message}")
            _state.value = _state.value.copy(gpsEnabled = false)
        } catch (e: Exception) {
            _state.value = _state.value.copy(gpsEnabled = false)
        }
    }

    private fun stopLocation() {
        try {
            locationManager.removeUpdates(listener)
        } catch (e: Exception) {
            // ignore
        }
    }

    private fun hasLocationPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

    private fun onNewLocation(location: Location) {
        val s = _state.value
        if (!s.running) return
        val previous = lastLocation
        if (previous == null) {
            lastLocation = location
            lastAltitude = location.altitude
            return
        }
        val delta = haversineMeters(previous.latitude, previous.longitude, location.latitude, location.longitude)
        // Ignore GPS jitter (teleports) and sub-metre noise.
        if (delta in 0.5..100.0) {
            val gain = elevationGain(location.altitude)
            _state.value = _state.value.copy(
                distanceMeters = s.distanceMeters + delta,
                elevationGainM = s.elevationGainM + gain,
                currentSpeedMps = if (location.hasSpeed()) location.speed.toDouble() else s.currentSpeedMps,
            )
        }
        lastLocation = location
        recomputeCalories()
    }

    private fun elevationGain(altitude: Double): Double {
        val last = lastAltitude
        lastAltitude = altitude
        if (last == null) return 0.0
        val diff = altitude - last
        return if (diff > 1.0) diff else 0.0
    }

    // MARK: Timer + calories

    private fun startTicker() {
        tickJob?.cancel()
        tickJob = scope.launch {
            while (true) {
                delay(1000)
                val s = _state.value
                if (!s.running) break
                val elapsed = ((System.currentTimeMillis() - s.startTime) / 1000).toInt()
                _state.value = s.copy(elapsedSec = elapsed)
                recomputeCalories()
                RunNotification.update(context, _state.value)
            }
        }
    }

    private fun recomputeCalories() {
        val s = _state.value
        val minutes = s.elapsedSec / 60.0
        if (minutes <= 0.0) return
        val distance = s.totalDistanceMeters
        val speedMps = if (s.elapsedSec > 0) distance / s.elapsedSec else 0.0
        val clamped = min(max(speedMps, 0.0), 12.0)
        val speedMPerMin = clamped * 60.0
        val grade = if (distance > 50) (s.elevationGainM / distance).coerceIn(0.0, 0.2) else 0.0
        val vo2 = if (clamped < 1.8) {
            0.1 * speedMPerMin + 1.8 * speedMPerMin * grade + 3.5   // walking
        } else {
            0.2 * speedMPerMin + 0.9 * speedMPerMin * grade + 3.5   // running
        }
        val met = max(vo2 / 3.5, 1.0)
        val kcalPerMin = (met - 1.0) * 3.5 * s.bodyweightKg / 200.0
        _state.value = s.copy(calories = max(kcalPerMin * minutes, 0.0))
    }

    // MARK: Snapshot

    private fun persist() {
        val s = _state.value
        if (!s.running) return
        try {
            snapshotFile.writeText(
                json.encodeToString(
                    RunSnapshot(s.startTime, s.distanceMeters, s.elevationGainM, s.manualDistanceMeters, s.usedGps)
                )
            )
        } catch (e: Exception) {
            // ignore
        }
    }

    fun clearSnapshot() {
        try {
            if (snapshotFile.exists()) snapshotFile.delete()
        } catch (e: Exception) {
            // ignore
        }
    }

    fun pendingSnapshot(): Boolean = snapshotFile.exists()

    fun hasActiveRun(): Boolean = _state.value.running

    private fun stopEverything() {
        tickJob?.cancel()
        tickJob = null
        stopLocation()
        RunNotification.stop(context)
    }

    companion object {
        fun haversineMeters(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
            val r = 6371000.0
            val dLat = Math.toRadians(lat2 - lat1)
            val dLon = Math.toRadians(lon2 - lon1)
            val a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                Math.sin(dLon / 2) * Math.sin(dLon / 2)
            return r * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
        }
    }
}
