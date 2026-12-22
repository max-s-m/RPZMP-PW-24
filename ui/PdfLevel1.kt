package com.example.pw24.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pw24.viewmodel.PdfReportViewModel

@Composable
fun PdfLevel1(vm: PdfReportViewModel = viewModel()) {
    val status by vm.statusMessage.collectAsState()
    val pages by vm.renderedPages.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Базовий PDF: текст і таблиця", style = MaterialTheme.typography.titleMedium)
        Button(onClick = { vm.buildBasicPdf() }, modifier = Modifier.fillMaxWidth()) {
            Text("Згенерувати базовий PDF-звіт")
        }
        Text(status, style = MaterialTheme.typography.bodySmall)
        pages.forEachIndexed { idx, bmp ->
            Text("Попередній перегляд (стор. ${idx + 1}):", style = MaterialTheme.typography.labelMedium)
            Image(bitmap = bmp.asImageBitmap(), contentDescription = null, modifier = Modifier.fillMaxWidth())
        }
    }
}