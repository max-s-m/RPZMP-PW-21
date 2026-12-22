package com.example.pw21.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pw21.viewmodel.AnimatedVisualViewModel

@Composable
fun AnimLevel2(vm: AnimatedVisualViewModel = viewModel()) {
    val data by vm.telemetry.collectAsState()
    val showDetails by vm.showTrendDetails.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Середній: анімована шкала з пульсацією", style = MaterialTheme.typography.titleMedium)
        MultiApiPowerGauge(
            powerMw = data.currentPowerMw,
            previousMw = data.previousPowerMw,
            onTapGauge = { vm.toggleTrendDetails() },
            showDetails = showDetails
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { vm.pushRandomLoadImpulse() }, modifier = Modifier.weight(1f)) {
                Text("Нове навантаження")
            }
            OutlinedButton(onClick = { vm.pushCriticalOverload() }, modifier = Modifier.weight(1f)) {
                Text("Перевантаження")
            }
        }
    }
}