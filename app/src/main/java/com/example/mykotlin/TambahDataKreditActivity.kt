package com.example.mykotlin

import android.app.DatePickerDialog
import android.os.Bundle
import android.util.Log
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar
import java.util.HashMap
import java.util.Locale

class TambahDataKreditActivity : AppCompatActivity() {

    private lateinit var etKodeKredit: EditText
    private lateinit var spinnerKtp: Spinner
    private lateinit var spinnerPaket: Spinner
    private lateinit var spinnerLaptop: Spinner
    private lateinit var etTanggal: EditText
    private lateinit var etBayar: EditText
    private lateinit var btnsimpan: Button

    private val listKtp = ArrayList<String>()
    private val listPaket = ArrayList<String>()
    private val listLaptop = ArrayList<String>()

    private val urlTambah = "http://192.168.18.12/penjualanlaptop/tambahkredit.php"
    private val urlPembeli = "http://192.168.18.12/penjualanlaptop/tampilpembeli.php"
    private val urlPaket = "http://192.168.18.12/penjualanlaptop/tampilpaket.php"
    private val urlLaptop = "http://192.168.18.12/penjualanlaptop/tampillaptop.php"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tambah_kredit)

        etKodeKredit = findViewById(R.id.editkodekredit)
        spinnerKtp = findViewById(R.id.spinnerktp)
        spinnerPaket = findViewById(R.id.spinnerpaket)
        spinnerLaptop = findViewById(R.id.spinnerlaptop)
        etTanggal = findViewById(R.id.edittanggal)
        etBayar = findViewById(R.id.editbayar)
        btnsimpan = findViewById(R.id.tombolsimpan)

        loadPembeli()
        loadPaket()
        loadLaptop()

        etTanggal.setOnClickListener {
            val c = Calendar.getInstance()
            val year = c.get(Calendar.YEAR)
            val month = c.get(Calendar.MONTH)
            val day = c.get(Calendar.DAY_OF_MONTH)

            DatePickerDialog(this, { _, y, m, d ->
                val dateStr = String.format(Locale.getDefault(), "%04d-%02d-%02d", y, m + 1, d)
                etTanggal.setText(dateStr)
            }, year, month, day).show()
        }

        btnsimpan.setOnClickListener {
            val kodeKredit = etKodeKredit.text.toString().trim()
            val ktp = spinnerKtp.selectedItem?.toString() ?: ""
            val paket = spinnerPaket.selectedItem?.toString() ?: ""
            val laptop = spinnerLaptop.selectedItem?.toString() ?: ""
            val tanggal = etTanggal.text.toString().trim()
            val bayar = etBayar.text.toString().trim()

            if (kodeKredit.isEmpty() || tanggal.isEmpty() || bayar.isEmpty()) {
                Toast.makeText(this, "Harap isi semua data", Toast.LENGTH_LONG).show()
            } else {
                simpandata(kodeKredit, ktp, paket, laptop, tanggal, bayar)
            }
        }
    }

    private fun loadPembeli() {
        val req = StringRequest(Request.Method.GET, urlPembeli, { response ->
            try {
                val arr = JSONArray(response)
                listKtp.clear()
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    listKtp.add(obj.optString("ktp", obj.optString("nik", "")))
                }
                spinnerKtp.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, listKtp)
            } catch (_: Exception) {}
        }, { error -> Log.e("Volley", error.toString()) })
        Volley.newRequestQueue(this).add(req)
    }

    private fun loadPaket() {
        val req = StringRequest(Request.Method.GET, urlPaket, { response ->
            try {
                val arr = JSONArray(response)
                listPaket.clear()
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    listPaket.add(obj.optString("kode_paket", obj.optString("id", "")))
                }
                spinnerPaket.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, listPaket)
            } catch (_: Exception) {}
        }, { error -> Log.e("Volley", error.toString()) })
        Volley.newRequestQueue(this).add(req)
    }

    private fun loadLaptop() {
        val req = StringRequest(Request.Method.GET, urlLaptop, { response ->
            try {
                val arr = JSONArray(response)
                listLaptop.clear()
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    listLaptop.add(obj.optString("kode_laptop", obj.optString("id", "")))
                }
                spinnerLaptop.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, listLaptop)
            } catch (_: Exception) {}
        }, { error -> Log.e("Volley", error.toString()) })
        Volley.newRequestQueue(this).add(req)
    }

    private fun simpandata(kode: String, ktp: String, paket: String, laptop: String, tanggal: String, bayar: String) {
        val stringRequest = object : StringRequest(
            Method.POST, urlTambah,
            { response ->
                try {
                    val jsonObject = JSONObject(response.trim())
                    val success = jsonObject.optBoolean("success", false) || jsonObject.optInt("status", 0) == 1
                    val message = jsonObject.optString("message", response)

                    Toast.makeText(this, message, Toast.LENGTH_LONG).show()
                    if (success) {
                        finish()
                    }
                } catch (_: Exception) {
                    AlertDialog.Builder(this)
                        .setTitle("Respon Server")
                        .setMessage(response)
                        .setPositiveButton("OK", null)
                        .show()
                }
            },
            { error ->
                Toast.makeText(this, "Gagal terhubung ke server", Toast.LENGTH_SHORT).show()
                Log.e("Volley error", error.toString())
            }
        ) {
            override fun getParams(): Map<String, String> {
                val params = HashMap<String, String>()
                params["kode_kredit"] = kode
                params["id_kredit"] = kode
                params["ktp"] = ktp
                params["nik"] = ktp
                params["kode_paket"] = paket
                params["paket"] = paket
                params["kode_laptop"] = laptop
                params["laptop"] = laptop
                params["tanggal_kredit"] = tanggal
                params["tanggal"] = tanggal
                params["tgl"] = tanggal
                params["bayar_kredit"] = bayar
                params["bayar"] = bayar
                params["tenor"] = "1"
                params["cicilan"] = bayar
                params["totalcicil"] = bayar
                params["path_ktp"] = ""
                params["path_Slip"] = ""
                return params
            }
        }
        Volley.newRequestQueue(this).add(stringRequest)
    }
}
