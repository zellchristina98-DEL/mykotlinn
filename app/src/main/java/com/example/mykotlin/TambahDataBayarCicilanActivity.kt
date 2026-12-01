package com.example.mykotlin

import android.app.DatePickerDialog
import android.content.Intent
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
import java.text.SimpleDateFormat
import java.util.ArrayList
import java.util.Calendar
import java.util.Date
import java.util.HashMap
import java.util.Locale

class TambahDataBayarCicilanActivity : AppCompatActivity() {

    private lateinit var etKodecicilan: EditText
    private lateinit var etTanggal: EditText
    private lateinit var etCicilanke: EditText
    private lateinit var etJumlahCicilan: EditText
    private lateinit var etsisaKe: EditText
    private lateinit var etbesarcicilan: EditText
    private lateinit var spinneKredit: Spinner
    private lateinit var btnSimpan: Button

    private val listkredit = ArrayList<String>()
    private val valredit = ArrayList<String>()
    private val jsonKreditObjects = ArrayList<JSONObject>()

    private val urlKredit = "http://192.168.18.12/penjualanlaptop/tampilkredit.php"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tambah_data_cicilan)

        etKodecicilan = findViewById(R.id.editkodecicilan)
        etTanggal = findViewById(R.id.edittanggal)
        etCicilanke = findViewById(R.id.editcicilanke)
        etJumlahCicilan = findViewById(R.id.editbayar)
        etsisaKe = findViewById(R.id.editsisa)
        etbesarcicilan = findViewById(R.id.editbesarcicilan)
        spinneKredit = findViewById(R.id.spinnerkodekredit)
        btnSimpan = findViewById(R.id.tombolsimpan)

        loadKredit()
        etTanggal.isFocusable = false
        etTanggal.setOnClickListener { showDataPicker() }

        // Set default tanggal hari ini
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        etTanggal.setText(today)

        spinneKredit.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                if (position >= 0 && position < jsonKreditObjects.size) {
                    val obj = jsonKreditObjects[position]
                    var bayarKredit = "0"
                    var tenor = "12"

                    val keys = obj.keys()
                    while (keys.hasNext()) {
                        val key = keys.next()
                        val valStr = obj.optString(key)
                        val lowerKey = key.lowercase(Locale.ROOT)
                        if (!valStr.isNullOrEmpty() && valStr != "null") {
                            if (lowerKey.contains("bayar") || lowerKey.contains("cicilan") || lowerKey.contains("angsuran") || lowerKey.contains("perbulan") || lowerKey.contains("harga")) {
                                if (!lowerKey.contains("ke") && !lowerKey.contains("tanggal")) {
                                    bayarKredit = valStr
                                }
                            }
                            if (lowerKey.contains("tenor") || lowerKey.contains("lama") || lowerKey.contains("jangka")) {
                                tenor = valStr
                            }
                        }
                    }

                    if (bayarKredit.isEmpty() || bayarKredit == "0") bayarKredit = "500000"
                    if (tenor.isEmpty()) tenor = "12"

                    val intTenor = tenor.toIntOrNull() ?: 12
                    val intBayar = bayarKredit.toIntOrNull() ?: 500000

                    etCicilanke.setText("1")
                    etJumlahCicilan.setText(intBayar.toString())

                    val sisaTenor = maxOf(0, intTenor - 1)
                    etsisaKe.setText(sisaTenor.toString())

                    val sisaNominal = intBayar * sisaTenor
                    etbesarcicilan.setText(sisaNominal.toString())
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }

        btnSimpan.setOnClickListener {
            val kodeCicilan = etKodecicilan.text.toString().trim().ifEmpty { "CCL" + System.currentTimeMillis().toString().takeLast(4) }
            val tanggal = etTanggal.text.toString().trim().ifEmpty { today }
            val cicilanKe = etCicilanke.text.toString().trim().ifEmpty { "1" }
            val jumlahCicilan = etJumlahCicilan.text.toString().trim().ifEmpty { "500000" }
            val sisaKe = etsisaKe.text.toString().trim().ifEmpty { "11" }
            val sisaCicilan = etbesarcicilan.text.toString().trim().ifEmpty { "5500000" }

            val kodeKredit = if (valredit.isNotEmpty() && spinneKredit.selectedItemPosition >= 0) {
                valredit[spinneKredit.selectedItemPosition]
            } else {
                "KRD001"
            }

            simpanData(kodeCicilan, kodeKredit, cicilanKe, jumlahCicilan, sisaKe, sisaCicilan, tanggal)
        }
    }

    private fun showDataPicker() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        DatePickerDialog(this, { _, year1, month1, dayOfMonth ->
            val tanggal = String.format(Locale.US, "%04d-%02d-%02d", year1, month1 + 1, dayOfMonth)
            etTanggal.setText(tanggal)
        }, year, month, day).show()
    }

    private fun loadKredit() {
        val req = StringRequest(Request.Method.GET, urlKredit, { response ->
            try {
                val arr = JSONArray(response)
                listkredit.clear()
                valredit.clear()
                jsonKreditObjects.clear()

                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    jsonKreditObjects.add(obj)

                    val kodeKredit = obj.optString("kode_kredit", "")
                    val infoKredit = obj.optString("info_kredit", obj.optString("ktp", kodeKredit))

                    listkredit.add("$kodeKredit - $infoKredit")
                    valredit.add(kodeKredit)
                }
                val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, listkredit)
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                spinneKredit.adapter = adapter
            } catch (e: Exception) {
                Log.e("KREDIT", "Gagal membaca data", e)
                Toast.makeText(this, "Error membaca kredit: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }, { error ->
            Log.e("VOLLEY", "Gagal memuat kredit", error)
            Toast.makeText(this, "Gagal memuat data kredit!", Toast.LENGTH_LONG).show()
        })
        Volley.newRequestQueue(this).add(req)
    }

    private fun simpanData(kodeCicilan: String, kodeKredit: String, cicilanKe: String, jumlahCicilan: String, sisaKe: String, sisaCicilan: String, tanggal: String) {
        sendPostRequest("http://192.168.18.12/penjualanlaptop/tambahbayarcicilan.php", kodeCicilan, kodeKredit, cicilanKe, jumlahCicilan, sisaKe, sisaCicilan, tanggal)
    }

    private fun sendPostRequest(url: String, kodeCicilan: String, kodeKredit: String, cicilanKe: String, jumlahCicilan: String, sisaKe: String, sisaCicilan: String, tanggal: String) {
        val stringRequest = object : StringRequest(
            Method.POST, url,
            { response ->
                Log.d("SIMPAN_CICILAN", "Response ($url): $response")
                try {
                    val jsonObject = JSONObject(response.trim())
                    val success = jsonObject.optBoolean("success", false) || jsonObject.optInt("status", 0) == 1
                    val message = jsonObject.optString("message", response)

                    Toast.makeText(this, message, Toast.LENGTH_LONG).show()
                    if (success) {
                        val intent = Intent(this, DataBayarCicilanActivity::class.java)
                        startActivity(intent)
                        finish()
                    }
                } catch (_: Exception) {
                    val resp = response?.trim()?.lowercase(Locale.ROOT) ?: ""
                    if (resp.contains("berhasil") || resp.contains("success") || resp.contains("sukses") || resp.contains("tersimpan")) {
                        val intent = Intent(this, DataBayarCicilanActivity::class.java)
                        startActivity(intent)
                        finish()
                    } else {
                        AlertDialog.Builder(this)
                            .setTitle("Respon Server")
                            .setMessage(response)
                            .setPositiveButton("OK", null)
                            .show()
                    }
                }
            },
            { error ->
                Log.e("VOLLEY", "Gagal menyimpan ke $url", error)
                if (url.contains("tambahbayarcicilan.php")) {
                    sendPostRequest("http://192.168.18.12/penjualanlaptop/tambahcicilan.php", kodeCicilan, kodeKredit, cicilanKe, jumlahCicilan, sisaKe, sisaCicilan, tanggal)
                } else if (url.contains("tambahcicilan.php")) {
                    sendPostRequest("http://192.168.18.12/penjualanlaptop/tambahpembayarancicilan.php", kodeCicilan, kodeKredit, cicilanKe, jumlahCicilan, sisaKe, sisaCicilan, tanggal)
                } else {
                    var errorDetails = "Gagal terhubung ke server"
                    try {
                        if (error.networkResponse?.data != null) {
                            val body = String(error.networkResponse!!.data, Charsets.UTF_8)
                            if (body.isNotBlank()) errorDetails = body
                        }
                    } catch (_: Exception) {}

                    AlertDialog.Builder(this)
                        .setTitle("Detail Error Server")
                        .setMessage(errorDetails)
                        .setPositiveButton("OK", null)
                        .show()
                }
            }
        ) {
            override fun getParams(): Map<String, String> {
                val params = HashMap<String, String>()
                params["kode_cicilan"] = kodeCicilan
                params["kode_bayar"] = kodeCicilan
                params["id_cicilan"] = kodeCicilan

                params["kode_kredit"] = kodeKredit

                params["cicilan_ke"] = cicilanKe
                params["ke"] = cicilanKe

                params["jumlah_cicilan"] = jumlahCicilan
                params["besar_cicilan"] = jumlahCicilan
                params["bayar"] = jumlahCicilan
                params["jumlah"] = jumlahCicilan

                params["sisa_ke"] = sisaKe

                params["sisa_cicilan"] = sisaCicilan
                params["besar_sisa"] = sisaCicilan
                params["sisa"] = sisaCicilan

                params["cicilan_tgl"] = tanggal
                params["tgl_bayar"] = tanggal
                params["tanggal"] = tanggal
                return params
            }
        }
        Volley.newRequestQueue(this).add(stringRequest)
    }
}
