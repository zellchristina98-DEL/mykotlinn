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

class EditPembeliActivity : AppCompatActivity() {

    private lateinit var edNamaPembeli: EditText
    private lateinit var edAlamatPembeli: EditText
    private lateinit var edTelpPembeli: EditText
    private lateinit var btnupdate: Button
    private lateinit var btnBatal: Button
    private var ktp: String? = null

    private val urlEdit = "http://192.168.18.12/penjualanlaptop/editpembeli.php"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_data_pembeli)

        edNamaPembeli = findViewById(R.id.editNamaPembeli)
        edAlamatPembeli = findViewById(R.id.editAlamatPembeli)
        edTelpPembeli = findViewById(R.id.editTelpPembeli)
        btnupdate = findViewById(R.id.tombolupdate)
        btnBatal = findViewById(R.id.tombolbatal)

        val intent = intent
        ktp = intent.getStringExtra("ktp")

        edNamaPembeli.setText(intent.getStringExtra("nama_pembeli"))
        edAlamatPembeli.setText(intent.getStringExtra("alamat_pembeli"))
        edTelpPembeli.setText(intent.getStringExtra("telp_pembeli"))

        btnupdate.setOnClickListener {
            val namaPembeli = edNamaPembeli.text.toString().trim()
            val alamatPembeli = edAlamatPembeli.text.toString().trim()
            val telpPembeli = edTelpPembeli.text.toString().trim()

            if (namaPembeli.isEmpty() || alamatPembeli.isEmpty() || telpPembeli.isEmpty()) {
                Toast.makeText(this, "Semua field harus diisi", Toast.LENGTH_LONG).show()
            } else {
                updateData(ktp ?: "", namaPembeli, alamatPembeli, telpPembeli)
            }
        }

        btnBatal.setOnClickListener {
            finish()
        }
    }

    private fun updateData(idKtp: String, namaPembeli: String, alamatPembeli: String, telpPembeli: String) {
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
                val postData = "ktp=" + URLEncoder.encode(idKtp, "UTF-8") +
                        "&nama_pembeli=" + URLEncoder.encode(namaPembeli, "UTF-8") +
                        "&alamat_pembeli=" + URLEncoder.encode(alamatPembeli, "UTF-8") +
                        "&telp_pembeli=" + URLEncoder.encode(telpPembeli, "UTF-8")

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
                        Toast.makeText(this@EditPembeliActivity, "Update Berhasil", Toast.LENGTH_LONG).show()
                        setResult(RESULT_OK)
                        finish()
                    } else {
                        Toast.makeText(this@EditPembeliActivity, message, Toast.LENGTH_LONG).show()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    Toast.makeText(this@EditPembeliActivity, "Response tidak valid", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
