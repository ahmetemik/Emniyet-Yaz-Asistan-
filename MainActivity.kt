package com.emniyet.yaziasistani

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {
    private lateinit var list: LinearLayout
    private val records = mutableListOf<JSONObject>()
    private val pickCode = 42
    private var selectedRecordId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        loadRecords()
        render()
    }

    private fun render() {
        val scroll = ScrollView(this)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 28, 28, 28)
        }
        scroll.addView(root)
        setContentView(scroll)

        val title = TextView(this).apply {
            text = "EMNİYET YAZI ASİSTANI"
            textSize = 22f
            setTextColor(0xFF17365D.toInt())
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, 18)
        }
        root.addView(title)

        val subtitle = TextView(this).apply {
            text = "Olay dosyalarını ve belgelerini cihazınızda düzenleyin."
            textSize = 14f
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 18)
        }
        root.addView(subtitle)

        val create = Button(this).apply {
            text = "＋ Yeni olay dosyası oluştur"
            setOnClickListener { createRecordDialog() }
        }
        root.addView(create, match())

        list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(list)
        refreshList()
    }

    private fun createRecordDialog() {
        val input = EditText(this).apply { hint = "Dosya / olay adı" }
        AlertDialog.Builder(this)
            .setTitle("Yeni olay dosyası")
            .setView(input)
            .setNegativeButton("İptal", null)
            .setPositiveButton("Oluştur") { _, _ ->
                val name = input.text.toString().trim()
                if (name.isNotEmpty()) {
                    val id = System.currentTimeMillis().toString()
                    val dir = File(filesDir, "kayitlar/$id")
                    dir.mkdirs()
                    records.add(JSONObject().put("id", id).put("name", name)
                        .put("date", SimpleDateFormat("dd.MM.yyyy HH:mm", Locale("tr")).format(Date())))
                    saveRecords()
                    selectedRecordId = id
                    refreshList()
                    openRecord(records.last())
                } else toast("Dosya adı boş olamaz.")
            }.show()
    }

    private fun refreshList() {
        list.removeAllViews()
        if (records.isEmpty()) {
            list.addView(TextView(this).apply {
                text = "Henüz kayıt yok. Yeni olay dosyası oluşturarak başlayın."
                textSize = 15f
                setPadding(4, 24, 4, 24)
            })
        }
        records.asReversed().forEach { record ->
            val b = Button(this).apply {
                text = "${record.optString("name")}\n${record.optString("date")}"
                isAllCaps = false
                setOnClickListener { selectedRecordId = record.optString("id"); openRecord(record) }
            }
            list.addView(b, match())
        }
    }

    private fun openRecord(record: JSONObject) {
        val id = record.optString("id")
        val dir = File(filesDir, "kayitlar/$id").apply { mkdirs() }
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(0, 12, 0, 12) }
        box.addView(TextView(this).apply {
            text = "DOSYA: ${record.optString("name")}"
            textSize = 18f
            setTextColor(0xFF17365D.toInt())
        })
        val note = EditText(this).apply {
            hint = "Olay bilgisi / ifade / yazı taslağı..."
            minLines = 4
            gravity = Gravity.TOP
            setText(File(dir, "not.txt").takeIf { it.exists() }?.readText() ?: "")
        }
        box.addView(note, match())
        box.addView(Button(this).apply {
            text = "Notu kaydet"
            setOnClickListener {
                File(dir, "not.txt").writeText(note.text.toString())
                toast("Not cihazınıza kaydedildi.")
            }
        }, match())
        box.addView(Button(this).apply {
            text = "Belge / fotoğraf / PDF ekle"
            setOnClickListener {
                val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE)
                    type = "*/*"
                    putExtra(Intent.EXTRA_MIME_TYPES, arrayOf("application/pdf", "image/*"))
                }
                startActivityForResult(intent, pickCode)
            }
        }, match())
        val files = dir.listFiles()?.filter { it.name != "not.txt" }.orEmpty()
        box.addView(TextView(this).apply {
            text = if (files.isEmpty()) "Bu dosyaya henüz belge eklenmedi."
            else "Eklenen belgeler:\n" + files.joinToString("\n") { "• ${it.name}" }
            setPadding(0, 12, 0, 12)
        })
        AlertDialog.Builder(this).setTitle("Olay dosyası").setView(box)
            .setPositiveButton("Kapat", null).show()
    }

    @Deprecated("Deprecated in Android")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == pickCode && resultCode == Activity.RESULT_OK) {
            val uri: Uri = data?.data ?: return
            val id = selectedRecordId ?: return
            try {
                val dir = File(filesDir, "kayitlar/$id").apply { mkdirs() }
                val name = queryName(uri).replace(Regex("[^A-Za-z0-9._-]"), "_")
                val target = File(dir, "${System.currentTimeMillis()}_$name")
                contentResolver.openInputStream(uri)?.use { input ->
                    target.outputStream().use { output -> input.copyTo(output) }
                }
                toast("Belge dosyaya eklendi.")
            } catch (e: Exception) {
                toast("Belge eklenemedi: ${e.localizedMessage}")
            }
        }
    }

    private fun queryName(uri: Uri): String {
        var name = uri.lastPathSegment ?: "belge"
        contentResolver.query(uri, null, null, null, null)?.use { c ->
            val index = c.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
            if (index >= 0 && c.moveToFirst()) name = c.getString(index) ?: name
        }
        return name
    }

    private fun loadRecords() {
        val f = File(filesDir, "kayitlar/index.json")
        if (f.exists()) {
            val arr = JSONArray(f.readText())
            for (i in 0 until arr.length()) records.add(arr.getJSONObject(i))
        }
    }

    private fun saveRecords() {
        val dir = File(filesDir, "kayitlar").apply { mkdirs() }
        val arr = JSONArray()
        records.forEach { arr.put(it) }
        File(dir, "index.json").writeText(arr.toString())
    }

    private fun match() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
    ).apply { bottomMargin = 12 }

    private fun toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_LONG).show()
}
