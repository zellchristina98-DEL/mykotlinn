package com.example.mykotlin

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

class DataPaketActivity : AppCompatActivity() {

    private lateinit var listView: ListView
    private lateinit var btnTambah: Button

    private val itemList = ArrayList<String>()
    private val idList = ArrayList<String>()
    private val jsonList = ArrayList<JSONObject>()
    private lateinit var adapter: ArrayAdapter<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_data_paket)

        listView = findViewById(R.id.listpaket)
        btnTambah = findViewById(R.id.tomboltambah)

        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, itemList)
        listView.adapter = adapter

        btnTambah.setOnClickListener {
            val intent = Intent(this, TambahDataPaketActivity::class.java)
            startActivity(intent)
        }

        listView.setOnItemClickListener { _, _, position, _ ->
            if (position < jsonList.size) {
                val obj = jsonList[position]
                val kode = obj.optString("kode_paket", obj.optString("id", ""))
                val uangMuka = obj.optString("uang_muka", obj.optString("dp", ""))
                val tenor = obj.optString("tenor", "")
                val bunga = obj.optString("bunga_cicilan", obj.optString("bunga", ""))

                val options = arrayOf("Edit Paket", "Hapus Paket")
                AlertDialog.Builder(this)
                    .setTitle("Pilih Aksi")
                    .setItems(options) { _, which ->
                        when (which) {
                            0 -> {
                                val intent = Intent(this, EditpaketActivity::class.java).apply {
                                    putExtra("kode_paket", kode)
                                    putExtra("uang_muka", uangMuka)
                                    putExtra("tenor", tenor)
                                    putExtra("bunga_cicilan", bunga)
                                }
                                startActivity(intent)
                            }
                            1 -> {
                                hapusPaket(kode)
                            }
                        }
                    }
                    .show()
            }
        }

        tampildata()
    }

    override fun onResume() {
        super.onResume()
        tampildata()
    }

    private fun tampildata() {
        CoroutineScope(Dispatchers.IO).launch {
            val result = StringBuilder()
            try {
                val url = URL("http://192.168.18.12/penjualanlaptop/tampilpaket.php")
                val conn = url.openConnection() as HttpURLConnection
                conn.requestMethod = "GET"

                val reader = BufferedReader(InputStreamReader(conn.inputStream))
                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    result.append(line)
                }
                reader.close()
                conn.disconnect()
            } catch (e: Exception) {
                e.printStackTrace()
            }

            withContext(Dispatchers.Main) {
                try {
                    val jsonArray = JSONArray(result.toString())
                    itemList.clear()
                    idList.clear()
                    jsonList.clear()

                    for (i in 0 until jsonArray.length()) {
                        val obj = jsonArray.getJSONObject(i)
                        jsonList.add(obj)

                        val id = obj.optString("kode_paket", obj.optString("id_paket", obj.optString("id", "")))
                        val uangMuka = obj.optString("uang_muka", obj.optString("nama_paket", ""))
                        val tenor = obj.optString("tenor", "")
                        val bunga = obj.optString("bunga_cicilan", "")

                        idList.add(id)
                        itemList.add("Kode Paket: $id\nDP: $uangMuka\nTenor: $tenor\nBunga: $bunga%\n\n")
                    }
                    adapter.notifyDataSetChanged()
                } catch (e: Exception) {
                    e.printStackTrace()
                    Toast.makeText(this@DataPaketActivity, "Gagal menampilkan data paket", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun hapusPaket(kode: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val url = URL("http://192.168.18.12/penjualanlaptop/hapuspaket.php")
                val conn = url.openConnection() as HttpURLConnection
                conn.requestMethod = "POST"
                conn.doOutput = true
                conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")

                val os = conn.outputStream
                val writer = BufferedWriter(OutputStreamWriter(os, "UTF-8"))
                val postData = "kode_paket=" + URLEncoder.encode(kode, "UTF-8")
                writer.write(postData)
                writer.flush()
                writer.close()
                os.close()

                val reader = BufferedReader(InputStreamReader(conn.inputStream))
                reader.close()
                conn.disconnect()

                withContext(Dispatchers.Main) {
                    Toast.makeText(this@DataPaketActivity, "Paket berhasil dihapus", Toast.LENGTH_SHORT).show()
                    tampildata()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@DataPaketActivity, "Gagal menghapus paket", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
