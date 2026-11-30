package com.example.mykotlin

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject
import java.util.HashMap

class TambahDataPaketActivity : AppCompatActivity() {

    private lateinit var etKode: EditText
    private lateinit var etDp: EditText
    private lateinit var etTenor: EditText
    private lateinit var etBunga: EditText
    private lateinit var btnSimpan: Button

    private val url = "http://192.168.18.12/penjualanlaptop/tambahpaket.php"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tambah_paket)

        etKode = findViewById(R.id.editkodepaket)
        etDp = findViewById(R.id.editdp)
        etTenor = findViewById(R.id.editlamatenor)
        etBunga = findViewById(R.id.editbunga)
        btnSimpan = findViewById(R.id.tombolsimpan)

        btnSimpan.setOnClickListener {
            val kode = etKode.text.toString().trim()
            val dp = etDp.text.toString().trim()
            val tenor = etTenor.text.toString().trim()
            val bunga = etBunga.text.toString().trim()

            if (kode.isEmpty() || dp.isEmpty() || tenor.isEmpty() || bunga.isEmpty()) {
                Toast.makeText(this, "Harap isi semua data", Toast.LENGTH_LONG).show()
            } else {
                simpandata(kode, dp, tenor, bunga)
            }
        }
    }

    private fun simpandata(kode: String, dp: String, tenor: String, bunga: String) {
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
                    Toast.makeText(this, "Respon: $response", Toast.LENGTH_LONG).show()
                }
            },
            { error ->
                Toast.makeText(this, "Gagal terhubung ke server: ${error.message}", Toast.LENGTH_LONG).show()
            }
        ) {
            override fun getParams(): Map<String, String> {
                val params = HashMap<String, String>()
                params["kode_paket"] = kode
                params["uang_muka"] = dp
                params["tenor"] = tenor
                params["bunga_cicilan"] = bunga
                return params
            }
        }
        Volley.newRequestQueue(this).add(stringRequest)
    }
}
