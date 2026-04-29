package com.example.lectorvozpdf.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lectorvozpdf.tts.TTSManager
import com.example.lectorvozpdf.utils.PdfUtils
import com.example.lectorvozpdf.viewmodel.PdfViewModel

@Composable
fun PdfReaderScreen(vm: PdfViewModel = viewModel()) {

    val context = LocalContext.current
    val tts = remember { TTSManager(context) }

    var fileName by remember { mutableStateOf("") }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {

            // 🔥 Obtener nombre del archivo
            fileName = PdfUtils.getFileName(context, it)

            val pages = PdfUtils.extractTextByPages(context, it)
            vm.setPages(pages)
            tts.speak(vm.getCurrentText())
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Button(onClick = {
            launcher.launch(arrayOf("application/pdf"))
        }) {
            Text("Seleccionar PDF")
        }

        if (fileName.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Archivo: $fileName",
                style = MaterialTheme.typography.bodyLarge
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text("Página actual: ${vm.currentPage.value + 1}")

        Spacer(modifier = Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {

            Button(onClick = {
                vm.togglePause()
                if (vm.isPaused.value) {
                    tts.pause()
                } else {
                    tts.resume(vm.getCurrentText())
                }
            }) {
                Text(if (vm.isPaused.value) "Reanudar" else "Pausar")
            }

            Button(onClick = {
                vm.goToStart()
                tts.speak(vm.getCurrentText())
            }) {
                Text("Inicio")
            }

            Button(onClick = {
                vm.nextPage()
                tts.speak(vm.getCurrentText())
            }) {
                Text("Siguiente")
            }
        }
    }
}