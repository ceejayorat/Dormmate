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

class AddExpenseActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_expense)

        val ivBack = findViewById<ImageView>(R.id.ivBack)
        ivBack.setOnClickListener {
            finish()
        }

        val etExpenseName = findViewById<EditText>(R.id.etExpenseName)
        val etAmount = findViewById<EditText>(R.id.etAmount)
        val etDueDate = findViewById<EditText>(R.id.etDueDate)
        val btnAdd = findViewById<Button>(R.id.btnAddExpense)

        btnAdd.setOnClickListener {
            val name = etExpenseName.text.toString().trim()
            val amountStr = etAmount.text.toString().trim()
            val dueDate = etDueDate.text.toString().trim()

            if (name.isEmpty() || amountStr.isEmpty() || dueDate.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val amount = amountStr.toDoubleOrNull()
            if (amount == null || amount <= 0) {
                Toast.makeText(this, "Please enter a valid amount", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val prefs = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
            val existingJson = prefs.getString("shared_expenses", "[]")
            val expensesArray = JSONArray(existingJson)

            val newExpense = JSONObject()
            newExpense.put("id", UUID.randomUUID().toString())
            newExpense.put("name", name)
            newExpense.put("amount", amount)
            newExpense.put("dueDate", dueDate)
            newExpense.put("createdDate", SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date()))
            newExpense.put("completed", false)

            expensesArray.put(newExpense)
            prefs.edit().putString("shared_expenses", expensesArray.toString()).apply()

            Toast.makeText(this, "Expense added", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}