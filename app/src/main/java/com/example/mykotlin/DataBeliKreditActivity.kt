package com.example.mykotlin

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONArray

class DataBeliKreditActivity : AppCompatActivity() {

    private lateinit var btnpaket: Button
    private lateinit var listView: ListView
    private val listKredit = ArrayList<String>()

    private val urlTampil = "http://192.168.18.12/penjualanlaptop/tampilkredit.php"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_data_kredit)

        btnpaket = findViewById(R.id.tomboltambah)
        listView = findViewById(R.id.listkredit)

        btnpaket.setOnClickListener {
            Toast.makeText(this, "Membuka form tambah kredit", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, TambahDataKreditActivity::class.java)
            startActivity(intent)
        }

        loadDataKredit()
    }

    override fun onResume() {
        super.onResume()
        loadDataKredit()
    }

    private fun loadDataKredit() {
        val request = StringRequest(
            Request.Method.GET, urlTampil,
            { response ->
                try {
                    val jsonArray = JSONArray(response)
                    listKredit.clear()
                    for (i in 0 until jsonArray.length()) {
                        val obj = jsonArray.getJSONObject(i)
                        val kode = obj.optString("kode_kredit", "")
                        val ktp = obj.optString("ktp", "")
                        val laptop = obj.optString("kode_laptop", "")
                        val tanggal = obj.optString("tanggal_kredit", "")

                        listKredit.add("$kode - $ktp - $laptop ($tanggal)")
                    }
                    val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, listKredit)
                    listView.adapter = adapter
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            },
            { error ->
                Log.e("Volley", error.toString())
            }
        )

        Volley.newRequestQueue(this).add(request)
    }
}
