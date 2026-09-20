package com.example.mycar

import android.database.sqlite.SQLiteDatabase
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    private lateinit var dbrw: SQLiteDatabase
    private val items = ArrayList<String>()
    private lateinit var adapter: ArrayAdapter<String>

    private lateinit var edBrand: EditText
    private lateinit var edModel: EditText
    private lateinit var edYear: EditText
    private lateinit var edPrice: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        edBrand = findViewById(R.id.edBrand)
        edModel = findViewById(R.id.edModel)
        edYear = findViewById(R.id.edYear)
        edPrice = findViewById(R.id.edPrice)

        dbrw = MyDBHelper(this).writableDatabase
        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, items)
        findViewById<ListView>(R.id.listView).adapter = adapter

        setListener()
    }

    override fun onDestroy() {
        super.onDestroy()
        dbrw.close()
    }

    private fun setListener() {
        // 1. 新增：4 個欄位皆需填寫
        findViewById<Button>(R.id.btnInsert).setOnClickListener {
            val brand = edBrand.text.toString().trim()
            val model = edModel.text.toString().trim()
            val yearStr = edYear.text.toString().trim()
            val priceStr = edPrice.text.toString().trim()

            if (brand.isEmpty() || model.isEmpty() || yearStr.isEmpty() || priceStr.isEmpty()) {
                showToast("廠牌、車型、年份、價格請勿留空")
                return@setOnClickListener
            }

            try {
                val year = yearStr.toInt()
                val price = priceStr.toInt()
                dbrw.execSQL(
                    "INSERT INTO carTable(brand, model, year, price) VALUES(?, ?, ?, ?)",
                    arrayOf(brand, model, year, price)
                )
                showToast("新增成功：$brand $model")
                cleanEditText()
                queryCars("") // 新增後順便刷新列表
            } catch (e: Exception) {
                showToast("新增失敗（可能廠牌已存在）：${e.message}")
            }
        }

        // 2. 修改：依廠牌(Primary Key)更新車型、年份、價格
        findViewById<Button>(R.id.btnUpdate).setOnClickListener {
            val brand = edBrand.text.toString().trim()
            val model = edModel.text.toString().trim()
            val yearStr = edYear.text.toString().trim()
            val priceStr = edPrice.text.toString().trim()

            if (brand.isEmpty() || model.isEmpty() || yearStr.isEmpty() || priceStr.isEmpty()) {
                showToast("請輸入欲修改的廠牌與新的車型、年份、價格")
                return@setOnClickListener
            }

            try {
                val year = yearStr.toInt()
                val price = priceStr.toInt()
                dbrw.execSQL(
                    "UPDATE carTable SET model = ?, year = ?, price = ? WHERE brand = ?",
                    arrayOf(model, year, price, brand)
                )
                showToast("已更新廠牌：$brand")
                cleanEditText()
                queryCars("")
            } catch (e: Exception) {
                showToast("修改失敗：${e.message}")
            }
        }

        // 3. 刪除：依廠牌刪除紀錄
        findViewById<Button>(R.id.btnDelete).setOnClickListener {
            val brand = edBrand.text.toString().trim()
            if (brand.isEmpty()) {
                showToast("請輸入欲刪除的廠牌")
                return@setOnClickListener
            }

            try {
                dbrw.execSQL("DELETE FROM carTable WHERE brand = ?", arrayOf(brand))
                showToast("已刪除廠牌：$brand")
                cleanEditText()
                queryCars("")
            } catch (e: Exception) {
                showToast("刪除失敗：${e.message}")
            }
        }

        // 4. 查詢：若廠牌為空查全部；有輸入廠牌則模糊/條件查詢
        findViewById<Button>(R.id.btnQuery).setOnClickListener {
            val brand = edBrand.text.toString().trim()
            queryCars(brand)
        }
    }

    private fun queryCars(brandFilter: String) {
        val cursor = if (brandFilter.isEmpty()) {
            dbrw.rawQuery("SELECT brand, model, year, price FROM carTable", null)
        } else {
            dbrw.rawQuery(
                "SELECT brand, model, year, price FROM carTable WHERE brand LIKE ?",
                arrayOf("%$brandFilter%")
            )
        }

        items.clear()
        if (cursor.moveToFirst()) {
            do {
                val brand = cursor.getString(0)
                val model = cursor.getString(1)
                val year = cursor.getInt(2)
                val price = cursor.getInt(3)
                items.add("廠牌: $brand | 車型: $model | 年份: $year | 價格: $$price")
            } while (cursor.moveToNext())
        }
        showToast("共有 ${cursor.count} 筆車輛資料")
        adapter.notifyDataSetChanged()
        cursor.close()
    }

    private fun showToast(text: String) {
        Toast.makeText(this, text, Toast.LENGTH_LONG).show()
    }

    private fun cleanEditText() {
        edBrand.setText("")
        edModel.setText("")
        edYear.setText("")
        edPrice.setText("")
    }
}