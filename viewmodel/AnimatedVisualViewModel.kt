package com.example.pw21.viewmodel

import android.app.Application
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.pw21.data.DynamicTelemetryState
import com.example.pw21.data.SubstationMotionMonitor
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class DashboardColorTheme(val title: String, val primary: Color) {
    EMERALD("Смарагдовий", Color(0xFF00897B)),
    COBALT("Кобальтовий", Color(0xFF1565C0)),
    CRIMSON("Багряний", Color(0xFFC62828))
}

class AnimatedVisualViewModel(application: Application) : AndroidViewModel(application) {
    private val monitor = SubstationMotionMonitor(application)
    val telemetry: StateFlow<DynamicTelemetryState> = monitor.telemetry

    private val _isAutoStream = MutableStateFlow(false)
    val isAutoStream: StateFlow<Boolean> = _isAutoStream.asStateFlow()

    private val _themeOption = MutableStateFlow(DashboardColorTheme.EMERALD)
    val themeOption: StateFlow<DashboardColorTheme> = _themeOption.asStateFlow()

    private val _chartScale = MutableStateFlow(1.0f)
    val chartScale: StateFlow<Float> = _chartScale.asStateFlow()

    private val _showTrendDetails = MutableStateFlow(false)
    val showTrendDetails: StateFlow<Boolean> = _showTrendDetails.asStateFlow()

    init {
        monitor.register()
        viewModelScope.launch {
            while (true) {
                delay(1800)
                if (_isAutoStream.value) {
                    pushRandomLoadImpulse()
                }
            }
        }
    }

    fun toggleAutoStream() { _isAutoStream.value = !_isAutoStream.value }
    fun setTheme(option: DashboardColorTheme) { _themeOption.value = option }
    fun setScale(scale: Float) { _chartScale.value = scale.coerceIn(0.75f, 1.35f) }
    fun toggleTrendDetails() { _showTrendDetails.value = !_showTrendDetails.value }

    fun pushRandomLoadImpulse() {
        val power = 14f + Random.nextFloat() * 34f
        val temp = 42f + (power * 0.68f)
        val tiltX = -6f + Random.nextFloat() * 12f
        val gyro = Random.nextFloat() * 4.5f
        monitor.updateLoadStep(power, temp, tiltX, gyro)
    }

    fun pushCriticalOverload() {
        monitor.updateLoadStep(newPowerMw = 46.5f, newTempC = 82.0f, simulatedTiltX = 7.5f, simulatedGyro = 4.2f)
    }

    override fun onCleared() {
        super.onCleared()
        monitor.unregister()
    }
}