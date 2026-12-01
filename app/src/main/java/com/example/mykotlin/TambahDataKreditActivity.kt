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

    private val jsonLaptopObjects = ArrayList<JSONObject>()
    private val jsonPaketObjects = ArrayList<JSONObject>()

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

        val spinnerListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                autoCalculateKredit()
            }
            override fun onNothingSelected(parent: AdapterView<*>) {}
        }

        spinnerLaptop.onItemSelectedListener = spinnerListener
        spinnerPaket.onItemSelectedListener = spinnerListener

        btnsimpan.setOnClickListener {
            val kodeKredit = etKodeKredit.text.toString().trim()
            val ktp = spinnerKtp.selectedItem?.toString()?.split(" ")?.get(0) ?: ""
            val paket = spinnerPaket.selectedItem?.toString()?.split(" ")?.get(0) ?: ""
            val laptop = spinnerLaptop.selectedItem?.toString()?.split(" ")?.get(0) ?: ""
            val tanggal = etTanggal.text.toString().trim()
            val bayar = etBayar.text.toString().trim()

            if (kodeKredit.isEmpty() || tanggal.isEmpty() || bayar.isEmpty()) {
                Toast.makeText(this, "Harap isi semua data", Toast.LENGTH_LONG).show()
            } else {
                simpandata(kodeKredit, ktp, paket, laptop, tanggal, bayar)
            }
        }
    }

    private fun autoCalculateKredit() {
        val lapPos = spinnerLaptop.selectedItemPosition
        val pktPos = spinnerPaket.selectedItemPosition

        var hargaLaptop = 0.0
        var uangMuka = 0.0
        var tenor = 12.0
        var bunga = 0.0

        if (lapPos >= 0 && lapPos < jsonLaptopObjects.size) {
            hargaLaptop = jsonLaptopObjects[lapPos].optDouble("harga", 0.0)
        }
        if (pktPos >= 0 && pktPos < jsonPaketObjects.size) {
            val pktObj = jsonPaketObjects[pktPos]
            uangMuka = pktObj.optDouble("uang_muka", 0.0)
            tenor = pktObj.optDouble("tenor", 12.0).let { if (it <= 0.0) 12.0 else it }
            bunga = pktObj.optDouble("bunga_cicilan", 0.0)
        }

        val pokok = maxOf(0.0, hargaLaptop - uangMuka)
        val totalBunga = pokok * (bunga / 100.0)
        val totalKredit = pokok + totalBunga
        val cicilanPerBulan = if (tenor > 0) totalKredit / tenor else totalKredit

        if (cicilanPerBulan > 0) {
            etBayar.setText(cicilanPerBulan.toLong().toString())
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
                jsonPaketObjects.clear()
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    jsonPaketObjects.add(obj)
                    val kode = obj.optString("kode_paket", obj.optString("id", ""))
                    val dp = obj.optString("uang_muka", "0")
                    val tenor = obj.optString("tenor", "1")
                    listPaket.add("$kode (DP: Rp $dp, Tenor: $tenor bln)")
                }
                spinnerPaket.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, listPaket)
                autoCalculateKredit()
            } catch (_: Exception) {}
        }, { error -> Log.e("Volley", error.toString()) })
        Volley.newRequestQueue(this).add(req)
    }

    private fun loadLaptop() {
        val req = StringRequest(Request.Method.GET, urlLaptop, { response ->
            try {
                val arr = JSONArray(response)
                listLaptop.clear()
                jsonLaptopObjects.clear()
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    jsonLaptopObjects.add(obj)
                    val kode = obj.optString("kode_laptop", obj.optString("id", ""))
                    val merk = obj.optString("merk", obj.optString("nama", ""))
                    val harga = obj.optString("harga", "0")
                    listLaptop.add("$kode - $merk (Rp $harga)")
                }
                spinnerLaptop.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, listLaptop)
                autoCalculateKredit()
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
                return params
            }
        }
        Volley.newRequestQueue(this).add(stringRequest)
    }
}
