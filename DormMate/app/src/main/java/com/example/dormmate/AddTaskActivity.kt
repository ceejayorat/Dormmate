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

class AddTaskActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_task)

        val ivBack = findViewById<ImageView>(R.id.ivBack)
        ivBack.setOnClickListener {
            finish()
        }

        val etTaskTitle = findViewById<EditText>(R.id.etTaskTitle)
        val etDescription = findViewById<EditText>(R.id.etDescription)
        val etAssignedTo = findViewById<EditText>(R.id.etAssignedTo)
        val etDueDate = findViewById<EditText>(R.id.etDueDate)
        val btnAdd = findViewById<Button>(R.id.btnAddTask)

        btnAdd.setOnClickListener {
            val title = etTaskTitle.text.toString().trim()
            val description = etDescription.text.toString().trim()
            val assignedTo = etAssignedTo.text.toString().trim()
            val dueDate = etDueDate.text.toString().trim()

            when {
                title.isEmpty() -> {
                    Toast.makeText(this, "Please enter task title", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                assignedTo.isEmpty() -> {
                    Toast.makeText(this, "Please enter who this task is assigned to", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                dueDate.isEmpty() -> {
                    Toast.makeText(this, "Please enter due date", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
            }

            val prefs = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
            val existingJson = prefs.getString("custom_tasks", "[]")
            val tasksArray = JSONArray(existingJson)

            val newTask = JSONObject()
            newTask.put("id", UUID.randomUUID().toString())
            newTask.put("title", title)
            newTask.put("description", description)
            newTask.put("assignedTo", assignedTo)
            newTask.put("dueDate", dueDate)
            newTask.put("createdDate", SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date()))
            newTask.put("completed", false)

            tasksArray.put(newTask)
            prefs.edit().putString("custom_tasks", tasksArray.toString()).apply()

            Toast.makeText(this, "Task added", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}