package com.example.pw24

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
import com.example.pw24.ui.LevelSelector
import com.example.pw24.ui.PdfLevel1
import com.example.pw24.ui.PdfLevel2
import com.example.pw24.ui.PdfLevel3

private val PdfReportBluePalette = lightColorScheme(
    primary = Color(0xFF0D47A1),
    secondary = Color(0xFF00897B)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = PdfReportBluePalette) {
                var selectedLevel by remember { mutableStateOf(ComplexityLevel.BASIC) }
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    Column {
                        LevelSelector(selected = selectedLevel, onSelect = { selectedLevel = it })
                        when (selectedLevel) {
                            ComplexityLevel.BASIC -> PdfLevel1()
                            ComplexityLevel.MEDIUM -> PdfLevel2()
                            ComplexityLevel.ADVANCED -> PdfLevel3()
                        }
                    }
                }
            }
        }
    }
}