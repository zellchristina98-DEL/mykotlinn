package com.example.mykotlin

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

class DataBayarCicilanActivity : AppCompatActivity() {

    private lateinit var listView: ListView
    private lateinit var btnTambah: Button

    private val itemList = ArrayList<String>()
    private val idList = ArrayList<String>()
    private lateinit var adapter: ArrayAdapter<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_data_pembayaran_cicilan)

        listView = findViewById(R.id.listbayarcicilan)
        btnTambah = findViewById(R.id.tomboltambah)

        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, itemList)
        listView.adapter = adapter

        btnTambah.setOnClickListener {
            val intent = Intent(this, TambahDataBayarCicilanActivity::class.java)
            startActivity(intent)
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
                val url = URL("http://192.168.18.12/penjualanlaptop/tampilcicilan.php")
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

                    for (i in 0 until jsonArray.length()) {
                        val obj = jsonArray.getJSONObject(i)
                        val keys = obj.keys()
                        val sb = StringBuilder()
                        var primaryId = ""

                        while (keys.hasNext()) {
                            val key = keys.next()
                            val value = obj.optString(key, "")
                            if (primaryId.isEmpty() && (key.contains("id", ignoreCase = true) || key.contains("kode", ignoreCase = true))) {
                                primaryId = value
                            }
                            val formattedKey = key.replace('_', ' ').replaceFirstChar { 
                                if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() 
                            }
                            sb.append("$formattedKey: $value\n")
                        }

                        if (primaryId.isEmpty()) primaryId = i.toString()
                        idList.add(primaryId)
                        itemList.add(sb.toString().trim() + "\n\n")
                    }
                    adapter.notifyDataSetChanged()
                } catch (e: Exception) {
                    e.printStackTrace()
                    Toast.makeText(this@DataBayarCicilanActivity, "Gagal menampilkan data cicilan", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
