
package com.emniyet.yaziasistani

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import java.io.File

class MainActivity : AppCompatActivity() {

    private lateinit var layout: LinearLayout
    private var selectedFolder: File? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showHome()
    }

    private fun createLayout() {
        layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 28, 28, 28)
        }
        setContentView(layout)
    }

    private fun showHome() {
        selectedFolder = null
        createLayout()

        layout.addView(TextView(this).apply {
            text = "EMNİYET YAZI ASİSTANI"
            textSize = 23f
        })

        val nameInput = EditText(this).apply {
            hint = "Dosya / olay adı"
        }
        layout.addView(nameInput)

        layout.addView(Button(this).apply {
            text = "Yeni dosya oluştur"
            setOnClickListener {
                val name = nameInput.text.toString().trim()
                if (name.isBlank()) {
                    toast("Dosya adı girin")
                } else {
                    val safeName = name.replace(
                        Regex("[^A-Za-z0-9ğüşöçıİĞÜŞÖÇ_-]"), "_"
                    )
                    val folder = File(filesDir, safeName)
                    if (folder.exists()) {
                        toast("Bu dosya zaten mevcut")
                    } else {
                        folder.mkdirs()
                        toast("Dosya oluşturuldu")
                        showHome()
                    }
                }
            }
        })

        layout.addView(TextView(this).apply {
            text = "OLUŞTURULAN DOSYALAR"
            textSize = 19f
            setPadding(0, 20, 0, 10)
        })

        val folders = filesDir.listFiles()
            ?.filter { it.isDirectory }
            .orEmpty()

        if (folders.isEmpty()) {
            layout.addView(TextView(this).apply {
                text = "Henüz dosya oluşturulmadı."
            })
        }

        folders.forEach { folder ->
            layout.addView(Button(this).apply {
                text = "📁 ${folder.name}"
                setOnClickListener {
                    openFolder(folder)
                }
            })
        }
    }

    private fun openFolder(folder: File) {
        selectedFolder = folder
        createLayout()

        layout.addView(TextView(this).apply {
            text = "DOSYA: ${folder.name}"
            textSize = 22f
        })

        layout.addView(Button(this).apply {
            text = "← Dosya listesine dön"
            setOnClickListener { showHome() }
        })

        val note = EditText(this).apply {
            hint = "Dosya için not yazın"
            minLines = 3
            setText(
                File(folder, "notlar.txt").takeIf { it.exists() }
                    ?.readText() ?: ""
            )
        }
        layout.addView(note)

        layout.addView(Button(this).apply {
            text = "Notu kaydet"
            setOnClickListener {
                File(folder, "notlar.txt").writeText(note.text.toString())
                toast("Not kaydedildi")
            }
        })

        layout.addView(Button(this).apply {
            text = "PDF / Fotoğraf / Belge ekle"
            setOnClickListener {
                val pick = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE)
                    type = "*/*"
                }
                startActivityForResult(pick, PICK_DOCUMENT)
            }
        })

        layout.addView(TextView(this).apply {
            text = "DOSYADAKİ BELGELER"
            textSize = 19f
            setPadding(0, 20, 0, 10)
        })

        val documents = folder.listFiles()
            ?.filter {
                it.isFile && it.name != "notlar.txt"
            }.orEmpty()

        if (documents.isEmpty()) {
            layout.addView(TextView(this).apply {
                text = "Bu dosyada henüz belge yok."
            })
        }

        documents.forEach { document ->
            layout.addView(TextView(this).apply {
                text = "📄 ${document.name} (${document.length() / 1024} KB)"
                textSize = 16f
                setPadding(8, 12, 8, 12)
            })
        }
    }

    @Deprecated("Kept for compatibility")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == PICK_DOCUMENT &&
            resultCode == Activity.RESULT_OK
        ) {
            val uri: Uri = data?.data ?: return
            val folder = selectedFolder ?: return

            try {
                val originalName = contentResolver
                    .query(uri, null, null, null, null)
                    ?.use { cursor ->
                        val index = cursor.getColumnIndex(
                            OpenableColumns.DISPLAY_NAME
                        )
                        if (index >= 0 && cursor.moveToFirst())
                            cursor.getString(index)
                        else null
                    } ?: "belge_${System.currentTimeMillis()}"

                val safeName = File(originalName).name
                    .replace(Regex("[^A-Za-z0-9ğüşöçıİĞÜŞÖÇ._-]"), "_")

                val target = File(folder, safeName)

                contentResolver.openInputStream(uri)?.use { input ->
                    target.outputStream().use { output ->
                        input.copyTo(output)
                    }
                } ?: throw Exception("Belge okunamadı")

                toast("Belge eklendi")
                openFolder(folder)

            } catch (error: Exception) {
                toast("Belge eklenemedi: ${error.message}")
            }
        }
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    companion object {
        private const val PICK_DOCUMENT = 100
    }
}
