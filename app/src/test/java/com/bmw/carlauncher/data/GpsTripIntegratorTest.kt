package com.bmw.carlauncher.data

import com.bmw.carlauncher.model.CockpitSettings
import com.bmw.carlauncher.model.CockpitUiState
import com.bmw.carlauncher.model.GpsTelemetry
import com.bmw.carlauncher.model.SpeedUnit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

class GpsTripIntegratorTest {

    private fun haversineMeters(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Float {
        val r = 6_371_000.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return (r * c).toFloat()
    }

    private fun newIntegrator() = GpsTripIntegrator(::haversineMeters)

    @Test
    fun `135 kmh for 10s with 50m accuracy accumulates 375m instead of 0`() {
        val integrator = newIntegrator()
        var state = GpsTelemetry()

        val start = buildSample(
            lat = 52.2297,
            lon = 21.0122,
            speedMs = 37.5f, // 135 km/h
            accuracyM = 50f,
            elapsedSec = 100L
        )
        state = integrator.integrate(start, state)

        val after10s = offsetNorth(start, meters = 375.0, speedMs = 37.5f, accuracyM = 50f, elapsedSec = 110L)
        state = integrator.integrate(after10s, state)

        assertEquals(135, state.displaySpeed(SpeedUnit.KMH))
        assertEquals(0.375, state.tripDistanceKm, 0.01)
        assertEquals(10L, state.tripMovingSeconds)

        val uiState = CockpitUiState(gps = state, settings = CockpitSettings(targetTripDistanceKm = 100.0))
        assertEquals(135f, uiState.averageMovingSpeedKmh(), 3.0f)
    }

    @Test
    fun `segments larger than 500m do not freeze distance anchor`() {
        val integrator = newIntegrator()
        var state = GpsTelemetry()

        val p0 = buildSample(52.2297, 21.0122, speedMs = 33.333f, accuracyM = 20f, elapsedSec = 10L)
        state = integrator.integrate(p0, state)

        // 700 m in 21 s (~120 km/h) -> previously froze lastTripLocation forever
        val p1 = offsetNorth(p0, meters = 700.0, speedMs = 33.333f, accuracyM = 20f, elapsedSec = 31L)
        state = integrator.integrate(p1, state)
        assertEquals(0.700, state.tripDistanceKm, 0.015)

        // Next 300 m in 9 s (~120 km/h) must continue accumulating
        val p2 = offsetNorth(p1, meters = 300.0, speedMs = 33.333f, accuracyM = 20f, elapsedSec = 40L)
        state = integrator.integrate(p2, state)
        assertEquals(1.000, state.tripDistanceKm, 0.02)
    }

    @Test
    fun `weak coordinate accuracy over 100m uses speed-time fallback without freezing`() {
        val integrator = newIntegrator()
        var state = GpsTelemetry()

        val p0 = buildSample(52.2297, 21.0122, speedMs = 25.0f, accuracyM = 150f, elapsedSec = 50L)
        state = integrator.integrate(p0, state)

        val p1 = buildSample(52.2297, 21.0122, speedMs = 25.0f, accuracyM = 150f, elapsedSec = 58L)
        state = integrator.integrate(p1, state)

        // 90 km/h for 8 s = 0.200 km
        assertEquals(90, state.displaySpeed(SpeedUnit.KMH))
        assertEquals(0.200, state.tripDistanceKm, 0.005)
        assertEquals(8L, state.tripMovingSeconds)
    }

    @Test
    fun `location without Doppler speed derives speed from displacement`() {
        val integrator = newIntegrator()
        var state = GpsTelemetry()

        val p0 = buildSample(52.2297, 21.0122, speedMs = null, accuracyM = 15f, elapsedSec = 200L)
        state = integrator.integrate(p0, state)

        val p1 = offsetNorth(p0, meters = 200.0, speedMs = null, accuracyM = 15f, elapsedSec = 210L)
        state = integrator.integrate(p1, state)

        // 200 m / 10 s = 20 m/s = 72 km/h
        assertEquals(72, state.displaySpeed(SpeedUnit.KMH))
        assertEquals(0.200, state.tripDistanceKm, 0.01)
    }

    @Test
    fun `stationary GPS jitter does not accumulate trip distance`() {
        val integrator = newIntegrator()
        var state = GpsTelemetry()

        val p0 = buildSample(52.2297, 21.0122, speedMs = 0f, accuracyM = 12f, elapsedSec = 300L)
        state = integrator.integrate(p0, state)

        val p1 = offsetNorth(p0, meters = 10.0, speedMs = 0f, accuracyM = 12f, elapsedSec = 305L)
        state = integrator.integrate(p1, state)

        assertEquals(0, state.displaySpeed(SpeedUnit.KMH))
        assertEquals(0.0, state.tripDistanceKm, 0.0001)
        assertEquals(0L, state.tripMovingSeconds)
    }

    @Test
    fun `reset clears distance, max speed, and moving seconds`() {
        val integrator = newIntegrator()
        var state = GpsTelemetry()

        val p0 = buildSample(52.2297, 21.0122, speedMs = 30f, accuracyM = 10f, elapsedSec = 400L)
        state = integrator.integrate(p0, state)
        val p1 = offsetNorth(p0, meters = 300.0, speedMs = 30f, accuracyM = 10f, elapsedSec = 410L)
        state = integrator.integrate(p1, state)

        assertTrue(state.tripDistanceKm > 0.25)
        state = integrator.reset(state)

        assertEquals(0.0, state.tripDistanceKm, 0.0001)
        assertEquals(0f, state.maxSpeedKmh, 0.0001f)
        assertEquals(0L, state.tripMovingSeconds)
    }

    private fun buildSample(
        lat: Double,
        lon: Double,
        speedMs: Float?,
        accuracyM: Float,
        elapsedSec: Long
    ): GpsFixSample = GpsFixSample(
        latitude = lat,
        longitude = lon,
        speedMetersPerSecond = speedMs,
        accuracyMeters = accuracyM,
        bearingDegrees = null,
        altitudeMeters = null,
        timestampNanos = elapsedSec * 1_000_000_000L
    )

    private fun offsetNorth(
        origin: GpsFixSample,
        meters: Double,
        speedMs: Float?,
        accuracyM: Float,
        elapsedSec: Long
    ): GpsFixSample {
        val deltaLat = meters / 111_194.9
        return buildSample(
            lat = origin.latitude + deltaLat,
            lon = origin.longitude,
            speedMs = speedMs,
            accuracyM = accuracyM,
            elapsedSec = elapsedSec
        )
    }
}
