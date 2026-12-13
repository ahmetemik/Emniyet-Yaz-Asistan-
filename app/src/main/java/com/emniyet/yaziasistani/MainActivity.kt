package com.emniyet.yaziasistani

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.io.File

class MainActivity : AppCompatActivity() {
    private lateinit var filesView: TextView
    private var selectedFolder: File? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 28, 28, 28)
        }

        layout.addView(TextView(this).apply {
            text = "EMNİYET YAZI ASİSTANI"
            textSize = 23f
        })

        val folderName = EditText(this).apply {
            hint = "Dosya / olay adı"
        }
        layout.addView(folderName)

        layout.addView(Button(this).apply {
            text = "Yeni dosya oluştur"
            setOnClickListener {
                val name = folderName.text.toString().trim()
                if (name.isBlank()) {
                    toast("Önce dosya adı girin")
                } else {
                    val safeName = name.replace(Regex("[^A-Za-z0-9ğüşöçıİĞÜŞÖÇ_-]"), "_")
                    selectedFolder = File(filesDir, safeName).apply { mkdirs() }
                    folderName.text.clear()
                    refreshFiles()
                    toast("Dosya oluşturuldu")
                }
            }
        })

        val note = EditText(this).apply {
            hint = "Seçili dosya için not"
            minLines = 3
        }
        layout.addView(note)

        layout.addView(Button(this).apply {
            text = "Notu kaydet"
            setOnClickListener {
                val folder = selectedFolder
                if (folder == null) {
                    toast("Önce bir dosya oluşturun")
                } else {
                    File(folder, "notlar.txt").appendText(note.text.toString() + "\n")
                    note.text.clear()
                    toast("Not kaydedildi")
                }
            }
        })

        layout.addView(Button(this).apply {
            text = "PDF / fotoğraf / belge ekle"
            setOnClickListener {
                if (selectedFolder == null) {
                    toast("Önce bir dosya oluşturun")
                } else {
                    val pick = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                        addCategory(Intent.CATEGORY_OPENABLE)
                        type = "*/*"
                    }
                    startActivityForResult(pick, PICK_DOCUMENT)
                }
            }
        })

        layout.addView(TextView(this).apply {
            text = "Oluşturulan dosyalar"
            textSize = 18f
        })
        filesView = TextView(this)
        layout.addView(filesView)

        setContentView(layout)
        refreshFiles()
    }

    @Deprecated("Kept for compatibility with the starter project")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == PICK_DOCUMENT && resultCode == Activity.RESULT_OK) {
            val uri: Uri = data?.data ?: return
            val folder = selectedFolder ?: return
            try {
                val displayName = uri.lastPathSegment?.substringAfterLast('/')?.takeIf { it.isNotBlank() }
                    ?: "belge_${System.currentTimeMillis()}"
                val target = File(folder, displayName)
                contentResolver.openInputStream(uri)?.use { input ->
                    target.outputStream().use { output -> input.copyTo(output) }
                }
                toast("Belge eklendi")
            } catch (error: Exception) {
                toast("Belge eklenemedi: ${error.message}")
            }
        }
    }

    private fun refreshFiles() {
        val names = filesDir.listFiles()?.filter { it.isDirectory }?.map { it.name }.orEmpty()
        filesView.text = if (names.isEmpty()) "Henüz dosya oluşturulmadı." else names.joinToString("\n")
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    companion object {
        private const val PICK_DOCUMENT = 100
    }
}
