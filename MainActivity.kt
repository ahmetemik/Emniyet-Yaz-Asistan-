package com.emniyetyaziasistani

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.documentfile.provider.DocumentFile
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions

data class LocalDocument(
    val name: String,
    val uri: Uri,
    val category: String,
    val extractedText: String = ""
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AppScreen() }
    }

    @Composable
    private fun AppScreen() {
        var documents by remember { mutableStateOf(listOf<LocalDocument>()) }
        var cases by remember { mutableStateOf(listOf("TCK 191", "TCK 188")) }
        var selectedCase by remember { mutableStateOf("TCK 191") }
        var status by remember { mutableStateOf("Belgeler cihazında işlenir. Henüz resmî yazı üretimi için taslak sürümdür.") }
        var newCaseName by remember { mutableStateOf("") }
        var showNewCase by remember { mutableStateOf(false) }

        val picker = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.OpenMultipleDocuments()
        ) { uris ->
            uris.forEach { uri ->
                try {
                    contentResolver.takePersistableUriPermission(
                        uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                } catch (_: Exception) {}
                val name = DocumentFile.fromSingleUri(this, uri)?.name ?: "Belge"
                val doc = LocalDocument(name, uri, selectedCase)
                documents = documents + doc
                runOcr(uri) { text ->
                    documents = documents.map {
                        if (it.uri == uri) it.copy(extractedText = text) else it
                    }
                    status = if (text.isBlank()) "$name: Metin okunamadı; daha net görüntü deneyin."
                    else "$name tarandı. Metin çıkarıldı; sınıflandırmayı kontrol edin."
                }
            }
        }

        MaterialTheme {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text("EMNİYET YAZI ASİSTANI") },
                        actions = { Icon(Icons.Default.Description, contentDescription = null) }
                    )
                },
                floatingActionButton = {
                    FloatingActionButton(onClick = { picker.launch(arrayOf("image/*", "application/pdf", "application/vnd.openxmlformats-officedocument.wordprocessingml.document")) }) {
                        Icon(Icons.Default.Add, contentDescription = "Belge ekle")
                    }
                }
            ) { padding ->
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Card {
                            Column(Modifier.padding(16.dp)) {
                                Text("Yerel belge çalışma alanı", style = MaterialTheme.typography.titleLarge)
                                Spacer(Modifier.height(6.dp))
                                Text("Fotoğraf, PDF veya Word belgesi seç. Uygulama fotoğraflardaki metni cihaz üzerinde OCR ile okumayı dener.")
                                Spacer(Modifier.height(10.dp))
                                Text(status, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                    item {
                        Text("Soruşturma dosyası", style = MaterialTheme.typography.titleMedium)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            var expanded by remember { mutableStateOf(false) }
                            Box {
                                OutlinedButton(onClick = { expanded = true }) {
                                    Icon(Icons.Default.Folder, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text(selectedCase)
                                }
                                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                    cases.forEach { item ->
                                        DropdownMenuItem(text = { Text(item) }, onClick = {
                                            selectedCase = item; expanded = false
                                        })
                                    }
                                }
                            }
                            Spacer(Modifier.width(8.dp))
                            OutlinedButton(onClick = { showNewCase = true }) { Text("Yeni dosya") }
                        }
                    }
                    item {
                        Text("Belge arşivi (${documents.size})", style = MaterialTheme.typography.titleMedium)
                    }
                    if (documents.isEmpty()) {
                        item {
                            Card {
                                Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Default.PhotoCamera, contentDescription = null)
                                    Text("Henüz belge eklenmedi")
                                    Text("Sağ alttaki + düğmesine dokunarak belge seç.", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                    items(documents) { doc ->
                        Card {
                            Column(Modifier.padding(12.dp)) {
                                Text(doc.name, style = MaterialTheme.typography.titleSmall)
                                Text("Dosya: ${doc.category}", style = MaterialTheme.typography.bodySmall)
                                Text(
                                    if (doc.extractedText.isBlank()) "Metin taranıyor veya PDF/Word metin çıkarımı bu prototipte desteklenmiyor."
                                    else doc.extractedText.take(450),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                            Column(Modifier.padding(14.dp)) {
                                Text("Sonraki geliştirme", style = MaterialTheme.typography.titleSmall)
                                Text("Şablon eşleştirme, çoklu yazı üretimi, DOCX/PDF çıktı, şifreli yerel veritabanı ve kullanıcı onay ekranı sonraki sürümlerde eklenecek.")
                            }
                        }
                    }
                }
            }
        }

        if (showNewCase) {
            AlertDialog(
                onDismissRequest = { showNewCase = false },
                title = { Text("Yeni soruşturma dosyası") },
                text = {
                    OutlinedTextField(
                        value = newCaseName,
                        onValueChange = { newCaseName = it },
                        label = { Text("Örn. TCK 191") },
                        singleLine = true
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        val name = newCaseName.trim()
                        if (name.isNotEmpty()) {
                            if (!cases.contains(name)) cases = cases + name
                            selectedCase = name
                            newCaseName = ""
                            showNewCase = false
                        }
                    }) { Text("Oluştur") }
                },
                dismissButton = { TextButton(onClick = { showNewCase = false }) { Text("Vazgeç") } }
            )
        }
    }

    private fun runOcr(uri: Uri, onResult: (String) -> Unit) {
        try {
            val image = InputImage.fromFilePath(this, uri)
            val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
            recognizer.process(image)
                .addOnSuccessListener { result -> onResult(result.text) }
                .addOnFailureListener { onResult("") }
                .addOnCompleteListener { recognizer.close() }
        } catch (_: Exception) {
            onResult("")
        }
    }
}
