package com.example.pw24.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pw24.viewmodel.PdfReportViewModel

@Composable
fun PdfLevel2(vm: PdfReportViewModel = viewModel()) {
    val status by vm.statusMessage.collectAsState()
    val pages by vm.renderedPages.collectAsState()
    var name by remember { mutableStateOf("") }
    var power by remember { mutableStateOf("") }
    var voltage by remember { mutableStateOf("10.2") }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Середній PDF: стилі + динамічна діаграма", style = MaterialTheme.typography.titleMedium)
        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Новий вузол") }, modifier = Modifier.fillMaxWidth())
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = power, onValueChange = { power = it }, label = { Text("МВт") }, modifier = Modifier.weight(1f))
            OutlinedTextField(value = voltage, onValueChange = { voltage = it }, label = { Text("кВ") }, modifier = Modifier.weight(1f))
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { vm.addCustomMetric(name, power, voltage); name = ""; power = "" },
                modifier = Modifier.weight(1f)
            ) { Text("Додати в таблицю") }
            Button(onClick = { vm.buildStyledChartPdf() }, modifier = Modifier.weight(1f)) {
                Text("Створити PDF + Графік")
            }
        }
        Text(status, style = MaterialTheme.typography.bodySmall)
        pages.forEach { bmp ->
            Image(bitmap = bmp.asImageBitmap(), contentDescription = null, modifier = Modifier.fillMaxWidth())
        }
    }
}