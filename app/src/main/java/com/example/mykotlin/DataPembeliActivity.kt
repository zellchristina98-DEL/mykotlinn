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

class DataPembeliActivity : AppCompatActivity() {

    private lateinit var listView: ListView
    private lateinit var btnTambah: Button
    
    private val itemList = ArrayList<String>()
    private val idList = ArrayList<String>()
    private val jsonList = ArrayList<JSONObject>()
    private lateinit var adapter: ArrayAdapter<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_data_pembeli)

        listView = findViewById(R.id.listpembeli)
        btnTambah = findViewById(R.id.tomboltambah)

        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, itemList)
        listView.adapter = adapter

        btnTambah.setOnClickListener {
            val intent = Intent(this, TambahDataPembeliActivity::class.java)
            startActivity(intent)
        }

        listView.setOnItemClickListener { _, _, position, _ ->
            if (position < jsonList.size) {
                val obj = jsonList[position]
                val ktp = obj.optString("ktp", obj.optString("nik", ""))
                val nama = obj.optString("nama_pembeli", obj.optString("nama", ""))
                val alamat = obj.optString("alamat_pembeli", obj.optString("alamat", ""))
                val telp = obj.optString("telp_pembeli", obj.optString("telp", obj.optString("no_hp", "")))

                val options = arrayOf("Edit Pembeli", "Hapus Pembeli")
                AlertDialog.Builder(this)
                    .setTitle("Pilih Aksi")
                    .setItems(options) { _, which ->
                        when (which) {
                            0 -> {
                                val intent = Intent(this, EditPembeliActivity::class.java).apply {
                                    putExtra("ktp", ktp)
                                    putExtra("nama_pembeli", nama)
                                    putExtra("alamat_pembeli", alamat)
                                    putExtra("telp_pembeli", telp)
                                }
                                startActivity(intent)
                            }
                            1 -> {
                                hapusPembeli(ktp)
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
                val url = URL("http://192.168.18.12/penjualanlaptop/tampilpembeli.php")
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

                        val ktp = obj.optString("ktp", obj.optString("nik", ""))
                        val namaPembeli = obj.optString("nama_pembeli", obj.optString("nama", ""))
                        val alamat = obj.optString("alamat_pembeli", obj.optString("alamat", ""))
                        val telp = obj.optString("telp_pembeli", obj.optString("telp", ""))

                        idList.add(ktp)

                        itemList.add(
                            "Nama\t" + namaPembeli +
                                    "\nAlamat\t" + alamat +
                                    "\nNo. Telp\t" + telp +
                                    "\nKTP\t" + ktp +
                                    "\n\n"
                        )
                    }

                    adapter.notifyDataSetChanged()

                } catch (e: Exception) {
                    e.printStackTrace()
                    Toast.makeText(
                        this@DataPembeliActivity,
                        "Gagal menampilkan data",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    private fun hapusPembeli(ktp: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val url = URL("http://192.168.18.12/penjualanlaptop/hapuspembeli.php")
                val conn = url.openConnection() as HttpURLConnection
                conn.requestMethod = "POST"
                conn.doOutput = true
                conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")

                val os = conn.outputStream
                val writer = BufferedWriter(OutputStreamWriter(os, "UTF-8"))
                val postData = "ktp=" + URLEncoder.encode(ktp, "UTF-8")
                writer.write(postData)
                writer.flush()
                writer.close()
                os.close()

                val reader = BufferedReader(InputStreamReader(conn.inputStream))
                reader.close()
                conn.disconnect()

                withContext(Dispatchers.Main) {
                    Toast.makeText(this@DataPembeliActivity, "Pembeli berhasil dihapus", Toast.LENGTH_SHORT).show()
                    tampildata()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@DataPembeliActivity, "Gagal menghapus pembeli", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
