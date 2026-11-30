package com.example.mykotlin

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject
import java.util.HashMap

class TambahDataLaptopActivity : AppCompatActivity() {

    private lateinit var etkode: EditText
    private lateinit var etmerk: EditText
    private lateinit var ettype: EditText
    private lateinit var etwarna: EditText
    private lateinit var etharga: EditText
    private lateinit var btnsimpan: Button

    private val url = "http://192.168.18.12/penjualanlaptop/tambahlaptop.php"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tambah_laptop)

        etkode = findViewById(R.id.editkode)
        etmerk = findViewById(R.id.editmerek)
        ettype = findViewById(R.id.edittype)
        etwarna = findViewById(R.id.editwarna)
        etharga = findViewById(R.id.editharga)
        btnsimpan = findViewById(R.id.tombollaptop)

        btnsimpan.setOnClickListener {
            val kode = etkode.text.toString().trim()
            val merk = etmerk.text.toString().trim()
            val type = ettype.text.toString().trim()
            val warna = etwarna.text.toString().trim()
            val harga = etharga.text.toString().trim()

            if (kode.isEmpty() || merk.isEmpty() || type.isEmpty() || warna.isEmpty() || harga.isEmpty()) {
                Toast.makeText(this, "Harap isi semua data", Toast.LENGTH_LONG).show()
            } else {
                simpandata(kode, merk, type, warna, harga)
            }
        }
    }

    private fun simpandata(kode: String, merk: String, type: String, warna: String, harga: String) {
        val stringRequest = object : StringRequest(
            Method.POST, url,
            { response ->
                try {
                    val jsonObject = JSONObject(response)
                    val success = jsonObject.getBoolean("success")
                    val message = jsonObject.getString("message")

                    Toast.makeText(this, message, Toast.LENGTH_LONG).show()

                    if (success) {
                        finish()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    AlertDialog.Builder(this)
                        .setTitle("Respon Server (Bukan JSON)")
                        .setMessage(response)
                        .setPositiveButton("OK", null)
                        .show()
                }
            },
            { error ->
                var errorDetails = "Terjadi kesalahan pada server XAMPP (HTTP 500)."
                try {
                    if (error.networkResponse?.data != null) {
                        val body = String(error.networkResponse!!.data, Charsets.UTF_8)
                        if (body.isNotBlank()) {
                            errorDetails = body
                        }
                    }
                } catch (_: Exception) {}

                AlertDialog.Builder(this)
                    .setTitle("Detail Error Server (HTTP 500)")
                    .setMessage(errorDetails)
                    .setPositiveButton("OK", null)
                    .show()

                Log.e("Volley Error", error.toString())
            }
        ) {
            override fun getParams(): Map<String, String> {
                val params = HashMap<String, String>()
                params["kode_laptop"] = kode
                params["kode"] = kode
                params["id_laptop"] = kode
                params["merk"] = merk
                params["merek"] = merk
                params["type"] = type
                params["tipe"] = type
                params["warna"] = warna
                params["harga"] = harga
                params["foto"] = ""
                params["gambar"] = ""
                return params
            }
        }

        Volley.newRequestQueue(this).add(stringRequest)
    }
}
