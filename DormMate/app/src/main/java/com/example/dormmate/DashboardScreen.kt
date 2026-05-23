package com.example.dormmate

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.example.dormmate.screens.login.Login
import org.json.JSONArray
import org.json.JSONObject

class DashboardScreen : AppCompatActivity() {

    private lateinit var prefs: SharedPreferences
    private lateinit var tvMyTasks: TextView
    private lateinit var tvCompleted: TextView
    private lateinit var taskContainer: LinearLayout
    private lateinit var expensesContainer: LinearLayout
    private lateinit var billsContainer: LinearLayout
    private lateinit var tvAddTask: TextView
    private lateinit var tvAddBill: TextView
    private lateinit var tvAddExpense: TextView
    private var showingCompleted = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard_screen)

        prefs = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)

        val ivBack = findViewById<ImageView>(R.id.ivBack)
        ivBack.setOnClickListener {
            val intent = Intent(this, Login::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }

        val username = intent.getStringExtra("USERNAME")
        val tvWelcome = findViewById<TextView>(R.id.tvWelcome)
        if (!username.isNullOrEmpty()) {
            tvWelcome.text = "Welcome, $username"
        }

        val tvProfile = findViewById<TextView>(R.id.tvProfile)
        tvProfile.setOnClickListener {
            startActivity(Intent(this, ProfileScreen::class.java))
        }

        tvMyTasks = findViewById(R.id.tvMyTasks)
        tvCompleted = findViewById(R.id.tvCompleted)
        taskContainer = findViewById(R.id.taskContainer)
        expensesContainer = findViewById(R.id.expensesContainer)
        billsContainer = findViewById(R.id.billsContainer)
        tvAddTask = findViewById(R.id.tvAddTask)
        tvAddBill = findViewById(R.id.tvAddBill)
        tvAddExpense = findViewById(R.id.tvAddExpense)

        tvMyTasks.setOnClickListener {
            showingCompleted = false
            updateTabStyle()
            refreshAllContent()
        }

        tvCompleted.setOnClickListener {
            showingCompleted = true
            updateTabStyle()
            refreshAllContent()
        }

        tvAddTask.setOnClickListener {
            startActivity(Intent(this, AddTaskActivity::class.java))
        }

        tvAddBill.setOnClickListener {
            startActivity(Intent(this, AddBillActivity::class.java))
        }

        tvAddExpense.setOnClickListener {
            startActivity(Intent(this, AddExpenseActivity::class.java))
        }

        updateTabStyle()
        refreshAllContent()
    }

    override fun onResume() {
        super.onResume()
        refreshAllContent()
    }

    private fun refreshAllContent() {
        try {
            loadTasks()
            loadExpenses()
            loadBills()
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Error refreshing data", Toast.LENGTH_SHORT).show()
        }
    }

    private fun updateTabStyle() {
        if (showingCompleted) {
            tvMyTasks.setBackgroundResource(R.drawable.tab_unselected_background)
            tvMyTasks.setTextColor(getColor(android.R.color.black))
            tvCompleted.setBackgroundResource(R.drawable.tab_selected_background)
            tvCompleted.setTextColor(getColor(android.R.color.white))
            tvAddTask.visibility = View.GONE
            tvAddExpense.visibility = View.GONE
            tvAddBill.visibility = View.GONE
        } else {
            tvMyTasks.setBackgroundResource(R.drawable.tab_selected_background)
            tvMyTasks.setTextColor(getColor(android.R.color.white))
            tvCompleted.setBackgroundResource(R.drawable.tab_unselected_background)
            tvCompleted.setTextColor(getColor(android.R.color.black))
            tvAddTask.visibility = View.VISIBLE
            tvAddExpense.visibility = View.VISIBLE
            tvAddBill.visibility = View.VISIBLE
        }
    }

    private fun loadTasks() {
        taskContainer.removeAllViews()

        // Load static tasks (Sweep Floor, Wash Dishes)
        val sweepCompleted = prefs.getBoolean("task_sweep_completed", false)
        val washCompleted = prefs.getBoolean("task_wash_completed", false)

        val showSweep = if (showingCompleted) sweepCompleted else !sweepCompleted
        val showWash = if (showingCompleted) washCompleted else !washCompleted

        if (showSweep) {
            val taskView = createStaticTaskCard(
                "Sweep Floor",
                "Monday",
                "Assigned to: Mark",
                "task_sweep_completed"
            )
            taskContainer.addView(taskView)
        }

        if (showWash) {
            val taskView = createStaticTaskCard(
                "Wash Dishes",
                "Today",
                "Reminder: Wash Dishes",
                "task_wash_completed"
            )
            taskContainer.addView(taskView)
        }

        // Load custom tasks from JSON
        val tasksJson = prefs.getString("custom_tasks", "[]")
        val tasksArray = JSONArray(tasksJson)

        for (i in 0 until tasksArray.length()) {
            val task = tasksArray.getJSONObject(i)
            val isCompleted = task.optBoolean("completed", false)
            if (isCompleted == showingCompleted) {
                val taskView = createCustomTaskCard(task)
                taskContainer.addView(taskView)
            }
        }

        if (taskContainer.childCount == 0) {
            val emptyText = TextView(this)
            emptyText.text = if (showingCompleted) "No completed tasks" else "No pending tasks"
            emptyText.gravity = android.view.Gravity.CENTER
            emptyText.setPadding(32, 32, 32, 32)
            emptyText.setTextColor(getColor(android.R.color.darker_gray))
            taskContainer.addView(emptyText)
        }
    }

    private fun createStaticTaskCard(title: String, day: String, detail: String, prefKey: String): View {
        val inflater = LayoutInflater.from(this)
        val card = inflater.inflate(R.layout.card_task, null) as CardView

        val tvTitle = card.findViewById<TextView>(R.id.tvTaskTitle)
        val tvDueDate = card.findViewById<TextView>(R.id.tvTaskDueDate)
        val tvDetail = card.findViewById<TextView>(R.id.tvTaskDetail)
        val tvAssigned = card.findViewById<TextView>(R.id.tvTaskAssigned)
        val btnDone = card.findViewById<Button>(R.id.btnTaskDone)

        tvTitle.text = title
        tvDueDate.text = day
        tvDetail.text = detail
        tvAssigned.visibility = View.GONE

        val isCompleted = prefs.getBoolean(prefKey, false)
        if (isCompleted) {
            btnDone.isEnabled = false
            btnDone.text = "Completed"
        } else {
            btnDone.isEnabled = true
            btnDone.text = "Mark as Done"
        }

        btnDone.setOnClickListener {
            prefs.edit().putBoolean(prefKey, true).apply()
            Toast.makeText(this, "$title completed!", Toast.LENGTH_SHORT).show()
            refreshAllContent()
        }

        return card
    }

    private fun createCustomTaskCard(task: JSONObject): View {
        val inflater = LayoutInflater.from(this)
        val card = inflater.inflate(R.layout.card_task, null) as CardView

        val tvTitle = card.findViewById<TextView>(R.id.tvTaskTitle)
        val tvDueDate = card.findViewById<TextView>(R.id.tvTaskDueDate)
        val tvDetail = card.findViewById<TextView>(R.id.tvTaskDetail)
        val tvAssigned = card.findViewById<TextView>(R.id.tvTaskAssigned)
        val btnDone = card.findViewById<Button>(R.id.btnTaskDone)

        tvTitle.text = task.optString("title", "Untitled")
        tvDueDate.text = "Due: ${task.optString("dueDate", "No date")}"
        tvDetail.text = task.optString("description", "")
        tvAssigned.text = "Assigned to: ${task.optString("assignedTo", "Unknown")}"
        tvAssigned.visibility = View.VISIBLE

        val isCompleted = task.optBoolean("completed", false)
        if (isCompleted) {
            btnDone.isEnabled = false
            btnDone.text = "Completed"
        } else {
            btnDone.isEnabled = true
            btnDone.text = "Mark as Done"
        }

        btnDone.setOnClickListener {
            markCustomTaskCompleted(task.getString("id"))
        }

        return card
    }

    private fun markCustomTaskCompleted(taskId: String) {
        val tasksJson = prefs.getString("custom_tasks", "[]")
        val tasksArray = JSONArray(tasksJson)
        for (i in 0 until tasksArray.length()) {
            val task = tasksArray.getJSONObject(i)
            if (task.getString("id") == taskId) {
                task.put("completed", true)
                break
            }
        }
        prefs.edit().putString("custom_tasks", tasksArray.toString()).apply()
        refreshAllContent()
        Toast.makeText(this, "Task completed!", Toast.LENGTH_SHORT).show()
    }

    // Expenses and Bills methods remain the same as before (with safe parsing)
    private fun loadExpenses() {
        expensesContainer.removeAllViews()
        val expensesJson = prefs.getString("shared_expenses", "[]")
        val expensesArray = JSONArray(expensesJson)

        var hasItems = false
        for (i in 0 until expensesArray.length()) {
            try {
                val expense = expensesArray.getJSONObject(i)
                val isCompleted = expense.optBoolean("completed", false)
                if (isCompleted == showingCompleted) {
                    val expenseView = createExpenseCard(expense)
                    expensesContainer.addView(expenseView)
                    hasItems = true
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        if (!hasItems) {
            val emptyText = TextView(this)
            emptyText.text = if (showingCompleted) "No paid expenses" else "No pending expenses"
            emptyText.gravity = android.view.Gravity.CENTER
            emptyText.setPadding(32, 32, 32, 32)
            emptyText.setTextColor(getColor(android.R.color.darker_gray))
            expensesContainer.addView(emptyText)
        }
    }

    private fun createExpenseCard(expense: JSONObject): View {
        val inflater = LayoutInflater.from(this)
        val card = inflater.inflate(R.layout.card_expense, null) as CardView

        val tvName = card.findViewById<TextView>(R.id.tvExpenseName)
        val tvAmount = card.findViewById<TextView>(R.id.tvExpenseAmount)
        val tvDueDate = card.findViewById<TextView>(R.id.tvExpenseDueDate)
        val tvCreatedDate = card.findViewById<TextView>(R.id.tvExpenseCreatedDate)
        val btnMarkDone = card.findViewById<Button>(R.id.btnExpenseDone)

        tvName.text = expense.optString("name", "Unknown")
        val amount = expense.optDouble("amount", 0.0)
        tvAmount.text = String.format("₱%.2f", amount)
        tvDueDate.text = "Due: ${expense.optString("dueDate", "No date")}"
        tvCreatedDate.text = "Added: ${expense.optString("createdDate", "Unknown")}"

        val isCompleted = expense.optBoolean("completed", false)
        if (isCompleted) {
            btnMarkDone.isEnabled = false
            btnMarkDone.text = "Paid"
        } else {
            btnMarkDone.isEnabled = true
            btnMarkDone.text = "Mark as Paid"
        }

        btnMarkDone.setOnClickListener {
            markExpenseCompleted(expense.getString("id"))
        }

        return card
    }

    private fun markExpenseCompleted(expenseId: String) {
        val expensesJson = prefs.getString("shared_expenses", "[]")
        val expensesArray = JSONArray(expensesJson)
        for (i in 0 until expensesArray.length()) {
            val expense = expensesArray.getJSONObject(i)
            if (expense.getString("id") == expenseId) {
                expense.put("completed", true)
                break
            }
        }
        prefs.edit().putString("shared_expenses", expensesArray.toString()).apply()
        refreshAllContent()
        Toast.makeText(this, "Expense marked as paid", Toast.LENGTH_SHORT).show()
    }

    private fun loadBills() {
        billsContainer.removeAllViews()
        val billsJson = prefs.getString("shared_bills", "[]")
        val billsArray = JSONArray(billsJson)

        var hasItems = false
        for (i in 0 until billsArray.length()) {
            try {
                val bill = billsArray.getJSONObject(i)
                val isPaid = bill.optBoolean("paid", false)
                if (isPaid == showingCompleted) {
                    val billView = createBillCard(bill)
                    billsContainer.addView(billView)
                    hasItems = true
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        if (!hasItems) {
            val emptyText = TextView(this)
            emptyText.text = if (showingCompleted) "No paid bills" else "No pending bills"
            emptyText.gravity = android.view.Gravity.CENTER
            emptyText.setPadding(32, 32, 32, 32)
            emptyText.setTextColor(getColor(android.R.color.darker_gray))
            billsContainer.addView(emptyText)
        }
    }

    private fun createBillCard(bill: JSONObject): View {
        val inflater = LayoutInflater.from(this)
        val card = inflater.inflate(R.layout.card_bill, null) as CardView

        val tvName = card.findViewById<TextView>(R.id.tvBillName)
        val tvTotalAmount = card.findViewById<TextView>(R.id.tvBillTotalAmount)
        val tvDueDate = card.findViewById<TextView>(R.id.tvBillDueDate)
        val tvCreatedDate = card.findViewById<TextView>(R.id.tvBillCreatedDate)
        val btnPaid = card.findViewById<Button>(R.id.btnBillPaid)

        tvName.text = bill.optString("name", "Unknown Bill")
        val totalAmount = bill.optDouble("totalAmount", 0.0)
        tvTotalAmount.text = String.format("₱%.2f", totalAmount)
        tvDueDate.text = "Due: ${bill.optString("dueDate", "No due date")}"
        tvCreatedDate.text = "Added: ${bill.optString("createdDate", "Unknown")}"

        val isPaid = bill.optBoolean("paid", false)
        if (isPaid) {
            btnPaid.isEnabled = false
            btnPaid.text = "Paid"
        } else {
            btnPaid.isEnabled = true
            btnPaid.text = "Mark as Paid"
        }

        btnPaid.setOnClickListener {
            markBillPaid(bill.getString("id"))
        }

        return card
    }

    private fun markBillPaid(billId: String) {
        val billsJson = prefs.getString("shared_bills", "[]")
        val billsArray = JSONArray(billsJson)
        for (i in 0 until billsArray.length()) {
            val bill = billsArray.getJSONObject(i)
            if (bill.getString("id") == billId) {
                bill.put("paid", true)
                break
            }
        }
        prefs.edit().putString("shared_bills", billsArray.toString()).apply()
        refreshAllContent()
        Toast.makeText(this, "Bill marked as paid", Toast.LENGTH_SHORT).show()
    }
}