package com.example.pw21.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pw21.viewmodel.AnimatedVisualViewModel
import com.example.pw21.viewmodel.DashboardColorTheme

@Composable
fun AnimLevel3(vm: AnimatedVisualViewModel = viewModel()) {
    val data by vm.telemetry.collectAsState()
    val isAuto by vm.isAutoStream.collectAsState()
    val theme by vm.themeOption.collectAsState()
    val scale by vm.chartScale.collectAsState()
    val showDetails by vm.showTrendDetails.collectAsState()

    Box(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier.widthIn(max = 560.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Просунутий: синхронізований анімований дашборд", style = MaterialTheme.typography.titleMedium)

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Автоматичний потік змін")
                Switch(checked = isAuto, onCheckedChange = { vm.toggleAutoStream() })
            }

            SynchronizedSensorVectorPanel(
                tiltX = data.tiltX,
                tiltY = data.tiltY,
                gyroRate = data.gyroRate,
                tempC = data.transformerTempC,
                accentColor = theme.primary,
                scale = scale
            )

            MultiApiPowerGauge(
                powerMw = data.currentPowerMw,
                previousMw = data.previousPowerMw,
                onTapGauge = { vm.toggleTrendDetails() },
                showDetails = showDetails
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                DashboardColorTheme.entries.forEach { opt ->
                    FilterChip(selected = theme == opt, onClick = { vm.setTheme(opt) }, label = { Text(opt.title) })
                }
            }

            Text("Масштаб векторного компаса: ${String.format("%.2fx", scale)}", style = MaterialTheme.typography.bodySmall)
            Slider(value = scale, onValueChange = { vm.setScale(it) }, valueRange = 0.75f..1.35f)

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { vm.pushRandomLoadImpulse() }, modifier = Modifier.weight(1f)) { Text("Імпульс") }
                OutlinedButton(onClick = { vm.pushCriticalOverload() }, modifier = Modifier.weight(1f)) { Text("Аварія") }
            }
        }
    }
}