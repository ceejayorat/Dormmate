package com.example.dormmate

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class AddBillActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_bill)

        val ivBack = findViewById<ImageView>(R.id.ivBack)
        ivBack.setOnClickListener {
            finish()
        }

        val etBillName = findViewById<EditText>(R.id.etBillName)
        val etTotalAmount = findViewById<EditText>(R.id.etTotalAmount)
        val etDueDate = findViewById<EditText>(R.id.etDueDate)
        val btnAdd = findViewById<Button>(R.id.btnAddBill)

        btnAdd.setOnClickListener {
            val name = etBillName.text.toString().trim()
            val totalAmountStr = etTotalAmount.text.toString().trim()
            val dueDate = etDueDate.text.toString().trim()

            when {
                name.isEmpty() -> {
                    Toast.makeText(this, "Please enter bill name", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                totalAmountStr.isEmpty() -> {
                    Toast.makeText(this, "Please enter total amount", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                dueDate.isEmpty() -> {
                    Toast.makeText(this, "Please enter due date", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
            }

            val totalAmount = totalAmountStr.toDoubleOrNull()
            if (totalAmount == null || totalAmount <= 0) {
                Toast.makeText(this, "Please enter a valid total amount", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val prefs = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
            val existingJson = prefs.getString("shared_bills", "[]")
            val billsArray = JSONArray(existingJson)

            val newBill = JSONObject()
            newBill.put("id", UUID.randomUUID().toString())
            newBill.put("name", name)
            newBill.put("totalAmount", totalAmount)
            newBill.put("dueDate", dueDate)
            newBill.put("createdDate", SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date()))
            newBill.put("paid", false)

            billsArray.put(newBill)
            prefs.edit().putString("shared_bills", billsArray.toString()).apply()

            Toast.makeText(this, "Bill added", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}