package com.example.mykotlin

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

class EditlaptopActivity : AppCompatActivity() {
private lateinit var edmerk: EditText
    private lateinit var edType: EditText
    private lateinit var edWarna: EditText
    private lateinit var edharga: EditText
    private lateinit var btnupdate: Button
    private lateinit var btnBatal: Button

    private var kodelaptop: String? = null
    private val urlEdit ="http://192.168.18.12/penjualanlaptop/editlaptop.php"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_data_laptop)

        edmerk = findViewById(R.id.editmerk)
        edType = findViewById(R.id.editType)
        edWarna = findViewById(R.id.editWarna)
        edharga = findViewById(R.id.editharga)
        btnupdate = findViewById(R.id.tombolupdate)
        btnBatal = findViewById(R.id.tombolbatal)

        val intent = intent
        kodelaptop = intent.getStringExtra("kode_laptop")

        edmerk.setText(intent.getStringExtra("merk"))
        edType.setText(intent.getStringExtra("type"))
        edWarna.setText(intent.getStringExtra("warna"))
        edharga.setText(intent.getStringExtra("harga"))

        btnupdate.setOnClickListener {
            val merk = edmerk.text.toString().trim()
            val type = edType.text.toString().trim()
            val warna = edWarna.text.toString().trim()
            val harga = edharga.text.toString().trim()

            if (merk.isEmpty() || type.isEmpty() || warna.isEmpty() || harga.isEmpty()) {
                Toast.makeText(this, "Semua field harus diisi", Toast.LENGTH_LONG).show()
            } else {
                updatedata(kodelaptop ?: "", merk, type, warna,harga)
            }
        }

        btnBatal.setOnClickListener {
            finish()
        }
    }
    private fun updatedata(id: String, merk: String, type: String, warna: String,harga: String) {
        CoroutineScope(Dispatchers.IO).launch {
            var result = "{\"status\":0,\"message\":\"error Update\"}"
            try {
                val url = URL(urlEdit)
                val conn = url.openConnection() as HttpURLConnection
                conn.requestMethod = "POST"
                conn.doOutput = true
                conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")

                val os = conn.outputStream
                val writer = BufferedWriter(OutputStreamWriter(os, "UTF-8"))
                val postData = "kode_laptop=" + URLEncoder.encode(id, "UTF-8") +
                        "&merk=" + URLEncoder.encode(merk, "UTF-8") +
                        "&type=" + URLEncoder.encode(type, "UTF-8") +
                        "&warna=" + URLEncoder.encode(warna, "UTF-8") +
                        "&harga=" + URLEncoder.encode(harga, "UTF-8")

                writer.write(postData)
                writer.flush()
                writer.close()
                os.close()

                val reader = BufferedReader(InputStreamReader(conn.inputStream))
                val sb = StringBuilder()
                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    sb.append(line)
                }
                reader.close()
                conn.disconnect()
                result = sb.toString()
            } catch (e: Exception) {
                e.printStackTrace()
            }

            withContext(Dispatchers.Main) {
                try {
                    val response = JSONObject(result)
                    val status = response.getInt("status")
                    val message = response.getString("message")

                    if (status == 1) {
                        Toast.makeText(this@EditlaptopActivity, "Update Berhasil", Toast.LENGTH_LONG).show()
                        setResult(RESULT_OK)
                        finish()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    Toast.makeText(this@EditlaptopActivity, "Response tidak valid", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
