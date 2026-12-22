package com.example.pw21.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pw21.viewmodel.AnimatedVisualViewModel

@Composable
fun AnimLevel1(vm: AnimatedVisualViewModel = viewModel()) {
    val data by vm.telemetry.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Базова анімація: індикатор нахилу (spring)", style = MaterialTheme.typography.titleMedium)
        SpringTiltBar(tiltX = data.tiltX, tiltY = data.tiltY)
        Text("Зміщення акселерометра: X=${String.format("%.2f", data.tiltX)} м/с²")
        Button(onClick = { vm.pushRandomLoadImpulse() }, modifier = Modifier.fillMaxWidth()) {
            Text("Імітувати зміну нахилу")
        }
    }
}