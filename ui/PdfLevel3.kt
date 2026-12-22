package com.example.pw24.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pw24.viewmodel.PdfReportViewModel

@Composable
fun PdfLevel3(vm: PdfReportViewModel = viewModel()) {
    val status by vm.statusMessage.collectAsState()
    val isGenerating by vm.isGenerating.collectAsState()
    val pages by vm.renderedPages.collectAsState()

    var title by remember { mutableStateOf("Звіт чергового зміни ПС-17") }
    var engineer by remember { mutableStateOf("Коваленко О.І.") }
    var notes by remember { mutableStateOf("Рекомендується контроль охолодження Т1 у пікові години.") }

    Box(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(modifier = Modifier.widthIn(max = 560.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Просунутий: багатосторінковий PDF-звіт", style = MaterialTheme.typography.titleMedium)

            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Заголовок звіту") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = engineer, onValueChange = { engineer = it }, label = { Text("Відповідальний інженер") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Висновки до звіту") }, modifier = Modifier.fillMaxWidth())

            Button(
                onClick = { vm.buildMultiPagePdf(title, engineer, notes) },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isGenerating
            ) { Text("Асинхронно згенерувати 2-сторінковий PDF") }

            if (isGenerating) CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            Text(status, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)

            pages.forEachIndexed { idx, bmp ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Сторінка ${idx + 1} з ${pages.size}", style = MaterialTheme.typography.labelMedium)
                        Image(bitmap = bmp.asImageBitmap(), contentDescription = null, modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        }
    }
}