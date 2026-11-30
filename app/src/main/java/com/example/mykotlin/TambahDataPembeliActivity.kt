package com.example.mykotlin

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject
import java.util.HashMap

class TambahDataPembeliActivity : AppCompatActivity() {

    private lateinit var etktp: EditText
    private lateinit var etnama: EditText
    private lateinit var etalamat: EditText
    private lateinit var ettelp: EditText
    private lateinit var btnsimpan: Button

    private val url = "http://192.168.18.12/penjualanlaptop/tambahpembeli.php"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tambah_data_pembeli)

        etktp = findViewById(R.id.editktp)
        etnama = findViewById(R.id.editnama)
        etalamat = findViewById(R.id.editalamat)
        ettelp = findViewById(R.id.editnohp)
        btnsimpan = findViewById(R.id.tombolsimpan)

        btnsimpan.setOnClickListener {
            val ktp = etktp.text.toString().trim()
            val nama = etnama.text.toString().trim()
            val alamat = etalamat.text.toString().trim()
            val telp = ettelp.text.toString().trim()

            if (ktp.isEmpty() || nama.isEmpty() || alamat.isEmpty() || telp.isEmpty()) {
                Toast.makeText(this, "Harap isi semua data", Toast.LENGTH_LONG).show()
            } else {
                simpandata(ktp, nama, alamat, telp)
            }
        }
    }

    private fun simpandata(ktp: String, nama: String, alamat: String, telp: String) {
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
                } catch (_: Exception) {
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
                params["ktp"] = ktp
                params["nik"] = ktp
                params["nama_pembeli"] = nama
                params["nama"] = nama
                params["alamat_pembeli"] = alamat
                params["alamat"] = alamat
                params["telp_pembeli"] = telp
                params["telp"] = telp
                params["no_hp"] = telp
                params["nohp"] = telp
                return params
            }
        }

        Volley.newRequestQueue(this).add(stringRequest)
    }
}
