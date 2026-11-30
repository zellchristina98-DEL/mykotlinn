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

class DatalaptopActivity : AppCompatActivity() {
    private lateinit var listView: ListView
    private lateinit var btnTambah: Button

    private val itemList = ArrayList<String>()
    private val idList = ArrayList<String>()
    private val jsonList = ArrayList<JSONObject>()
    private lateinit var adapter: ArrayAdapter<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_data_laptop)

        listView = findViewById(R.id.listmobil)
        btnTambah = findViewById(R.id.tomboldata)

        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, itemList)
        listView.adapter = adapter

        btnTambah.setOnClickListener {
            val intent = Intent(this, TambahDataLaptopActivity::class.java)
            startActivity(intent)
        }

        listView.setOnItemClickListener { _, _, position, _ ->
            if (position < jsonList.size) {
                val selectedObj = jsonList[position]
                val kode = selectedObj.optString("kode_laptop", selectedObj.optString("id", ""))
                val merk = selectedObj.optString("merk", selectedObj.optString("merk_laptop", selectedObj.optString("nama", "")))
                val type = selectedObj.optString("type", selectedObj.optString("tipe", ""))
                val warna = selectedObj.optString("warna", "")
                val harga = selectedObj.optString("harga", "")

                val options = arrayOf("Edit Laptop", "Hapus Laptop")
                AlertDialog.Builder(this)
                    .setTitle("Pilih Aksi")
                    .setItems(options) { _, which ->
                        when (which) {
                            0 -> {
                                val intent = Intent(this, EditlaptopActivity::class.java).apply {
                                    putExtra("kode_laptop", kode)
                                    putExtra("merk", merk)
                                    putExtra("type", type)
                                    putExtra("warna", warna)
                                    putExtra("harga", harga)
                                }
                                startActivity(intent)
                            }
                            1 -> {
                                hapusLaptop(kode)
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
                val url = URL("http://192.168.18.12/penjualanlaptop/tampillaptop.php")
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

                        val id = obj.optString("kode_laptop", obj.optString("id_laptop", obj.optString("id", "")))
                        val merk = obj.optString("merk", obj.optString("merk_laptop", obj.optString("nama_laptop", obj.optString("nama", ""))))
                        val type = obj.optString("type", obj.optString("tipe", ""))
                        val warna = obj.optString("warna", "")
                        val harga = obj.optString("harga", "")

                        idList.add(id)
                        itemList.add("Laptop: $merk ($type)\nWarna: $warna\nHarga: Rp $harga\nKode: $id\n")
                    }
                    adapter.notifyDataSetChanged()
                } catch (e: Exception) {
                    e.printStackTrace()
                    Toast.makeText(this@DatalaptopActivity, "Gagal menampilkan data laptop", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun hapusLaptop(kode: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val url = URL("http://192.168.18.12/penjualanlaptop/hapuslaptop.php")
                val conn = url.openConnection() as HttpURLConnection
                conn.requestMethod = "POST"
                conn.doOutput = true
                conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")

                val os = conn.outputStream
                val writer = BufferedWriter(OutputStreamWriter(os, "UTF-8"))
                val postData = "kode_laptop=" + URLEncoder.encode(kode, "UTF-8")
                writer.write(postData)
                writer.flush()
                writer.close()
                os.close()

                val reader = BufferedReader(InputStreamReader(conn.inputStream))
                val readerSb = StringBuilder()
                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    readerSb.append(line)
                }
                reader.close()
                conn.disconnect()

                withContext(Dispatchers.Main) {
                    Toast.makeText(this@DatalaptopActivity, "Data berhasil dihapus", Toast.LENGTH_SHORT).show()
                    tampildata()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@DatalaptopActivity, "Gagal menghapus data", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
