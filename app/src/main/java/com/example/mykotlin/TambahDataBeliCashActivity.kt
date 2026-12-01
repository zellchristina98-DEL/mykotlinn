package com.example.mykotlin

import android.app.DatePickerDialog
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.AdapterView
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

class TambahDataBeliCashActivity : AppCompatActivity() {

    private lateinit var etKodeCash: EditText
    private lateinit var etTanggal: EditText
    private lateinit var etBayar: EditText
    private lateinit var spinnerktp: Spinner
    private lateinit var spinnerlaptop: Spinner
    private lateinit var btnSimpan: Button

    private val listPembeli = ArrayList<String>()
    private val listLaptop = ArrayList<String>()
    private val listKtpValue = ArrayList<String>()
    private val listLaptopValue = ArrayList<String>()
    private val jsonLaptopObjects = ArrayList<JSONObject>()

    private val urlTambah = "http://192.168.18.12/penjualanlaptop/tambahcash.php"
    private val urlPembeli = "http://192.168.18.12/penjualanlaptop/tampilpembeli.php"
    private val urlLaptop = "http://192.168.18.12/penjualanlaptop/tampillaptop.php"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tambah_data_belicash)

        etKodeCash = findViewById(R.id.editkodecash)
        etTanggal = findViewById(R.id.edittanggal)
        etBayar = findViewById(R.id.editbayar)
        spinnerktp = findViewById(R.id.spinnerktp)
        spinnerlaptop = findViewById(R.id.spinnerkodelaptop)
        btnSimpan = findViewById(R.id.tombolsimpan)

        loadPembeli()
        loadLaptop()

        etTanggal.setOnClickListener {
            showDatePicker()
        }

        spinnerlaptop.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                if (position >= 0 && position < jsonLaptopObjects.size) {
                    val obj = jsonLaptopObjects[position]
                    val harga = obj.optString("harga", "0")
                    etBayar.setText(harga)
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>) {}
        }

        btnSimpan.setOnClickListener {
            val kodeCash = etKodeCash.text.toString().trim()
            val tanggal = etTanggal.text.toString().trim()
            val bayar = etBayar.text.toString().trim()

            if (kodeCash.isEmpty() || tanggal.isEmpty() || bayar.isEmpty()) {
                Toast.makeText(this, "Harap isi semua data", Toast.LENGTH_SHORT).show()
            } else {
                val posPembeli = spinnerktp.selectedItemPosition
                val posLaptop = spinnerlaptop.selectedItemPosition

                if (listKtpValue.isEmpty() || listLaptopValue.isEmpty()) {
                    Toast.makeText(this, "Data pembeli atau laptop belum siap", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                val ktp = if (posPembeli >= 0 && posPembeli < listKtpValue.size) listKtpValue[posPembeli] else ""
                val kodeLaptop = if (posLaptop >= 0 && posLaptop < listLaptopValue.size) listLaptopValue[posLaptop] else ""

                simpanData(kodeCash, ktp, kodeLaptop, tanggal, bayar)
            }
        }
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        DatePickerDialog(this, { _, y1, m1, d1 ->
            val tanggal = String.format(Locale.getDefault(), "%04d-%02d-%02d", y1, m1 + 1, d1)
            etTanggal.setText(tanggal)
        }, year, month, day).show()
    }

    private fun loadPembeli() {
        val req = StringRequest(Request.Method.GET, urlPembeli, { response ->
            try {
                val arr = JSONArray(response)
                listPembeli.clear()
                listKtpValue.clear()
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val ktp = obj.optString("ktp", obj.optString("nik", ""))
                    val nama = obj.optString("nama_pembeli", obj.optString("nama", ""))

                    listPembeli.add("$ktp - $nama")
                    listKtpValue.add(ktp)
                }
                val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, listPembeli)
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                spinnerktp.adapter = adapter
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(this, "Error parsing KTP: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }, { error ->
            Log.e("volley", error.toString())
            Toast.makeText(this, "Ggapal memuat KTP", Toast.LENGTH_LONG).show()
        })

        Volley.newRequestQueue(this).add(req)
    }

    private fun loadLaptop() {
        val req = StringRequest(Request.Method.GET, urlLaptop, { response ->
            try {
                val arr = JSONArray(response)
                listLaptop.clear()
                listLaptopValue.clear()
                jsonLaptopObjects.clear()
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    jsonLaptopObjects.add(obj)
                    val kode = obj.optString("kode_laptop", obj.optString("id", ""))
                    val type = obj.optString("type", "")
                    val merk = obj.optString("merk", "")
                    val harga = obj.optString("harga", "0")

                    listLaptop.add("$kode - $merk ($type) [Rp $harga]")
                    listLaptopValue.add(kode)
                }
                val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, listLaptop)
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                spinnerlaptop.adapter = adapter

                if (jsonLaptopObjects.isNotEmpty()) {
                    etBayar.setText(jsonLaptopObjects[0].optString("harga", "0"))
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }, { error -> Log.e("volley", error.toString()) })

        Volley.newRequestQueue(this).add(req)
    }

    private fun simpanData(kodeCash: String, ktp: String, kodeLaptop: String, tanggal: String, bayar: String) {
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
                Toast.makeText(this, "Gagal menyimpan data!", Toast.LENGTH_SHORT).show()
                Log.e("Volley error", error.toString())
            }
        ) {
            override fun getParams(): Map<String, String> {
                val params = HashMap<String, String>()
                params["kode_cash"] = kodeCash
                params["id_cash"] = kodeCash
                params["ktp"] = ktp
                params["nik"] = ktp
                params["kode_laptop"] = kodeLaptop
                params["laptop"] = kodeLaptop
                params["cash_tgl"] = tanggal
                params["tanggal"] = tanggal
                params["tgl"] = tanggal
                params["cash_bayar"] = bayar
                params["bayar"] = bayar
                params["total"] = bayar
                return params
            }
        }
        Volley.newRequestQueue(this).add(stringRequest)
    }
}
