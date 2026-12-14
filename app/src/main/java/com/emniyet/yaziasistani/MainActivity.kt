
package com.emniyet.yaziasistani

import android.app.Activity
import android.app.AlertDialog
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.view.Gravity
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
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

        val scroll = ScrollView(this)
        scroll.addView(layout)
        setContentView(scroll)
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
                    } else if (folder.mkdirs()) {
                        toast("Dosya oluşturuldu")
                        showHome()
                    } else {
                        toast("Dosya oluşturulamadı")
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
                try {
                    File(folder, "notlar.txt").writeText(
                        note.text.toString()
                    )
                    toast("Not kaydedildi")
                } catch (e: Exception) {
                    toast("Not kaydedilemedi")
                }
            }
        })

        layout.addView(Button(this).apply {
            text = "Her türlü belgeyi ekle"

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
            }
            .orEmpty()

        if (documents.isEmpty()) {
            layout.addView(TextView(this).apply {
                text = "Bu dosyada henüz belge yok."
            })
        }

        documents.forEach { document ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }

            val openButton = Button(this).apply {
                text = "📄 ${document.name}"
                textSize = 13f
                isAllCaps = false
                layoutParams = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f
                )

                setOnClickListener {
                    openDocument(document)
                }
            }

            val deleteButton = Button(this).apply {
                text = "Sil"
                setOnClickListener {
                    AlertDialog.Builder(this@MainActivity)
                        .setTitle("Belge silinsin mi?")
                        .setMessage(document.name)
                        .setNegativeButton("Vazgeç", null)
                        .setPositiveButton("Sil") { _, _ ->
                            if (document.delete()) {
                                toast("Belge silindi")
                                openFolder(folder)
                            } else {
                                toast("Belge silinemedi")
                            }
                        }
                        .show()
                }
            }

            row.addView(openButton)
            row.addView(deleteButton)
            layout.addView(row)
        }
    }

    private fun openDocument(file: File) {
        try {
            val uri = FileProvider.getUriForFile(
                this,
                "$packageName.fileprovider",
                file
            )

            val extension = file.extension.lowercase()

            val mimeType = when (extension) {
                "pdf" -> "application/pdf"

                "jpg", "jpeg" -> "image/jpeg"
                "png" -> "image/png"
                "gif" -> "image/gif"
                "bmp" -> "image/bmp"
                "webp" -> "image/webp"
                "tif", "tiff" -> "image/tiff"

                "doc" -> "application/msword"
                "docx" ->
                    "application/vnd.openxmlformats-officedocument.wordprocessingml.document"

                "xls" -> "application/vnd.ms-excel"
                "xlsx" ->
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"

                "csv" -> "text/csv"

                "ppt" -> "application/vnd.ms-powerpoint"
                "pptx" ->
                    "application/vnd.openxmlformats-officedocument.presentationml.presentation"

                "txt" -> "text/plain"
                "rtf" -> "application/rtf"

                else -> "*/*"
            }

            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, mimeType)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            startActivity(
                Intent.createChooser(intent, "Belgeyi aç")
            )

        } catch (e: ActivityNotFoundException) {
            toast("Bu dosyayı açabilecek uygulama bulunamadı.")
        } catch (e: Exception) {
            toast("Belge açılamadı: ${e.message}")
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

                        if (index >= 0 && cursor.moveToFirst()) {
                            cursor.getString(index)
                        } else null
                    } ?: "belge_${System.currentTimeMillis()}"

                val safeName = File(originalName).name.replace(
                    Regex("[^A-Za-z0-9ğüşöçıİĞÜŞÖÇ._-]"), "_"
                ).ifBlank {
                    "belge_${System.currentTimeMillis()}"
                }

                var target = File(folder, safeName)

                if (target.exists()) {
                    val base = target.nameWithoutExtension
                    val ext = target.extension
                    val suffix = System.currentTimeMillis()

                    val newName = if (ext.isNotBlank()) {
                        "${base}_$suffix.$ext"
                    } else {
                        "${base}_$suffix"
                    }

                    target = File(folder, newName)
                }

                contentResolver.openInputStream(uri)?.use { input ->
                    target.outputStream().use { output ->
                        input.copyTo(output)
                    }
                } ?: throw Exception("Belge okunamadı")

                toast("Belge eklendi")
                openFolder(folder)

            } catch (e: Exception) {
                toast("Belge eklenemedi: ${e.message}")
            }
        }
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    companion object {
        private const val PICK_DOCUMENT = 100
    }
}
