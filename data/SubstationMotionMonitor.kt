package com.example.pw21.data

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.sqrt

data class DynamicTelemetryState(
    val tiltX: Float = 0f,
    val tiltY: Float = 0f,
    val gyroRate: Float = 0f,
    val currentPowerMw: Float = 24.0f,
    val previousPowerMw: Float = 24.0f,
    val transformerTempC: Float = 54.0f
)

/**
 * Постачальник сенсорних даних (акселерометр + гіроскоп) та модельованих
 * кіберфізичних показників підстанції для плавної візуалізації в Compose.
 */
class SubstationMotionMonitor(context: Context) : SensorEventListener {
    private val manager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val accel = manager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val gyro = manager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)

    private val _telemetry = MutableStateFlow(DynamicTelemetryState())
    val telemetry: StateFlow<DynamicTelemetryState> = _telemetry.asStateFlow()

    fun register() {
        accel?.let { manager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI) }
        gyro?.let { manager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI) }
    }

    fun unregister() {
        manager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        event ?: return
        val cur = _telemetry.value
        when (event.sensor.type) {
            Sensor.TYPE_ACCELEROMETER -> {
                val x = event.values[0]; val y = event.values[1]
                if (!x.isFinite() || !y.isFinite()) return
                _telemetry.value = cur.copy(tiltX = x, tiltY = y)
            }
            Sensor.TYPE_GYROSCOPE -> {
                val gx = event.values[0]; val gy = event.values[1]; val gz = event.values[2]
                val rate = sqrt(gx * gx + gy * gy + gz * gz)
                if (!rate.isFinite()) return
                _telemetry.value = cur.copy(gyroRate = rate)
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    fun updateLoadStep(newPowerMw: Float, newTempC: Float, simulatedTiltX: Float, simulatedGyro: Float) {
        val cur = _telemetry.value
        _telemetry.value = cur.copy(
            previousPowerMw = cur.currentPowerMw,
            currentPowerMw = newPowerMw,
            transformerTempC = newTempC,
            tiltX = simulatedTiltX,
            gyroRate = simulatedGyro
        )
    }
}