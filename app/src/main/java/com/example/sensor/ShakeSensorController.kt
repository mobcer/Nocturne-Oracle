package com.example.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlin.math.sqrt

/**
 * Standard permission-free accelerometer shake detector using SensorManager.
 * Emits continuous tilt/jolt impulses for gelatinous orb wobble physics
 * and shake delta readings for triggering the oracle reveal.
 */
class ShakeSensorController(
    context: Context,
    private val onShakeImpulse: (x: Float, y: Float, intensity: Float) -> Unit
) : SensorEventListener {

    private val sensorManager =
        context.applicationContext.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val accelerometer: Sensor? =
        sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private var isRegistered = false
    private val gravity = FloatArray(3)
    private var gravityInitialized = false
    private var lastEventMs = 0L

    fun start() {
        if (isRegistered || accelerometer == null) return
        gravityInitialized = false
        lastEventMs = 0L
        sensorManager?.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_GAME)
        isRegistered = true
    }

    fun stop() {
        if (!isRegistered) return
        sensorManager?.unregisterListener(this)
        isRegistered = false
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type != Sensor.TYPE_ACCELEROMETER) return

        val ax = event.values[0]
        val ay = event.values[1]
        val az = event.values[2]

        if (!gravityInitialized) {
            gravity[0] = ax
            gravity[1] = ay
            gravity[2] = az
            gravityInitialized = true
            return
        }

        // Low-pass isolate gravity, high-pass isolate linear acceleration
        val alpha = 0.8f
        gravity[0] = alpha * gravity[0] + (1f - alpha) * ax
        gravity[1] = alpha * gravity[1] + (1f - alpha) * ay
        gravity[2] = alpha * gravity[2] + (1f - alpha) * az

        val lx = ax - gravity[0]
        val ly = ay - gravity[1]
        val lz = az - gravity[2]

        val magnitude = sqrt(lx * lx + ly * ly + lz * lz)
        if (magnitude < 2.2f) return

        val now = System.currentTimeMillis()
        if (now - lastEventMs < 40L) return
        lastEventMs = now

        val normalizedIntensity = ((magnitude - 2.2f) / 11f).coerceIn(0f, 1.5f)
        onShakeImpulse(
            (lx / 10f).coerceIn(-1.5f, 1.5f),
            (-ly / 10f).coerceIn(-1.5f, 1.5f),
            normalizedIntensity
        )
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // No-op
    }
}
