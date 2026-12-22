package com.example.pw21

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.pw21.ui.AnimLevel1
import com.example.pw21.ui.AnimLevel2
import com.example.pw21.ui.AnimLevel3
import com.example.pw21.ui.LevelSelector

private val AnimEmeraldPalette = lightColorScheme(
    primary = Color(0xFF00897B),
    secondary = Color(0xFFD84315),
    secondaryContainer = Color(0xFFE0F2F1)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = AnimEmeraldPalette) {
                var selectedLevel by remember { mutableStateOf(ComplexityLevel.BASIC) }
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    Column {
                        LevelSelector(selected = selectedLevel, onSelect = { selectedLevel = it })
                        when (selectedLevel) {
                            ComplexityLevel.BASIC -> AnimLevel1()
                            ComplexityLevel.MEDIUM -> AnimLevel2()
                            ComplexityLevel.ADVANCED -> AnimLevel3()
                        }
                    }
                }
            }
        }
    }
}