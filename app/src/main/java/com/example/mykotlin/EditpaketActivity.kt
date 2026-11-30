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

class EditpaketActivity : AppCompatActivity() {

    private lateinit var edUangMuka: EditText
    private lateinit var edTenor: EditText
    private lateinit var edBungaCicilan: EditText
    private lateinit var btnupdate: Button
    private lateinit var btnBatal: Button
    private var kodepaket: String? = null

    private val urlEdit = "http://192.168.18.12/penjualanlaptop/editpaket.php"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_data_paket)

        edUangMuka = findViewById(R.id.editUangMuka)
        edTenor = findViewById(R.id.editTenor)
        edBungaCicilan = findViewById(R.id.editBungaCicilan)
        btnupdate = findViewById(R.id.tombolupdate)
        btnBatal = findViewById(R.id.tombolbatal)

        val intent = intent
        kodepaket = intent.getStringExtra("kode_paket")

        edUangMuka.setText(intent.getStringExtra("uang_muka"))
        edTenor.setText(intent.getStringExtra("tenor"))
        edBungaCicilan.setText(intent.getStringExtra("bunga_cicilan"))

        btnupdate.setOnClickListener {
            val uangMuka = edUangMuka.text.toString().trim()
            val tenor = edTenor.text.toString().trim()
            val bungaCicilan = edBungaCicilan.text.toString().trim()

            if (uangMuka.isEmpty() || tenor.isEmpty() || bungaCicilan.isEmpty()) {
                Toast.makeText(this, "Semua field harus diisi", Toast.LENGTH_LONG).show()
            } else {
                updateData(kodepaket ?: "", uangMuka, tenor, bungaCicilan)
            }
        }

        btnBatal.setOnClickListener {
            finish()
        }
    }

    private fun updateData(kode: String, uangMuka: String, tenor: String, bungaCicilan: String) {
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
                val postData = "kode_paket=" + URLEncoder.encode(kode, "UTF-8") +
                        "&uang_muka=" + URLEncoder.encode(uangMuka, "UTF-8") +
                        "&tenor=" + URLEncoder.encode(tenor, "UTF-8") +
                        "&bunga_cicilan=" + URLEncoder.encode(bungaCicilan, "UTF-8")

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
                        Toast.makeText(this@EditpaketActivity, "Update Berhasil", Toast.LENGTH_LONG).show()
                        setResult(RESULT_OK)
                        finish()
                    } else {
                        Toast.makeText(this@EditpaketActivity, message, Toast.LENGTH_LONG).show()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    Toast.makeText(this@EditpaketActivity, "Response tidak valid", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
