package com.example.prog7312part2ui

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.google.firebase.auth.FirebaseAuth

class CalculatorActivity : AppCompatActivity() {

    private lateinit var assignmentsContainer: LinearLayout
    private lateinit var addAssignmentBtn: TextView
    private lateinit var calculateBtn: FrameLayout
    private lateinit var desiredMarkInput: EditText
    private lateinit var totalWeightText: TextView
    private lateinit var resultContainer: LinearLayout
    private lateinit var requiredMarkText: TextView
    private lateinit var calculationDetails: TextView
    private lateinit var tableHeader: LinearLayout
    private lateinit var infoButton: ImageView
    private lateinit var menuComponent: MenuComponent
    private lateinit var menuIcon: ImageView
    private val auth = FirebaseAuth.getInstance()

    private var assignmentCount = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_calculator)

        initializeViews()
        setupClickListeners()
        setupNavbar()
        showHowItWorksDialog()
        setupMenu()
    }

    private fun initializeViews() {
        assignmentsContainer = findViewById(R.id.assignmentsContainer)
        addAssignmentBtn = findViewById(R.id.addAssignmentBtn)
        calculateBtn = findViewById(R.id.calculateBtn)
        desiredMarkInput = findViewById(R.id.desiredMarkInput)
        totalWeightText = findViewById(R.id.totalWeightText)
        resultContainer = findViewById(R.id.resultContainer)
        requiredMarkText = findViewById(R.id.requiredMarkText)
        calculationDetails = findViewById(R.id.calculationDetails)
        tableHeader = findViewById(R.id.tableHeader)
        infoButton = findViewById(R.id.infoButton)
        menuIcon = findViewById(R.id.menuIcon)
        menuComponent = findViewById(R.id.menu_component)
    }

    private fun setupClickListeners() {
        addAssignmentBtn.setOnClickListener {
            addAssignmentRow()
        }

        calculateBtn.setOnClickListener {
            calculateRequiredMark()
        }

        infoButton.setOnClickListener {
            showHowItWorksDialog()
        }
    }

    private fun setupMenu() {
        menuIcon.setOnClickListener {
            menuComponent.openMenu()
        }

        menuComponent.onMenuItemClickListener = { menuItem ->
            when (menuItem) {
                MenuComponent.MenuItem.PROFILE -> {
                    startActivity(Intent(this, BioActivity::class.java))
                }
                MenuComponent.MenuItem.BOOKSHOP_MARKET -> {
                    startActivity(Intent(this, MarketPlaceActivity::class.java))
                }
                MenuComponent.MenuItem.CALENDAR -> {
                    startActivity(Intent(this, DashboardActivity::class.java))
                }
                MenuComponent.MenuItem.CALCULATOR -> {
                    Toast.makeText(this, "Currently on Calculator page", Toast.LENGTH_SHORT).show()
                }
                MenuComponent.MenuItem.CLASSROOMS -> {
                    startActivity(Intent(this, ClassesActivity::class.java))
                }
                MenuComponent.MenuItem.STUDY_HALL -> {
                    Toast.makeText(this, "Study Hall coming soon", Toast.LENGTH_SHORT).show()
                }
                MenuComponent.MenuItem.STUDYHIVE_NEWS -> {
                    startActivity(Intent(this, NewsletterActivity::class.java))
                }
                MenuComponent.MenuItem.SETTINGS -> {
                    startActivity(Intent(this, SettingsActivity::class.java))
                }
                MenuComponent.MenuItem.SIGN_OUT -> {
                    signOut()
                }
            }
        }
    }

    private fun signOut() {
        auth.signOut()
        Toast.makeText(this, "Signed out successfully", Toast.LENGTH_SHORT).show()
        val intent = Intent(this, SignInActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    private fun setupNavbar() {
        findViewById<FrameLayout>(R.id.nav_tasks).setOnClickListener {
            val intent = Intent(this, AddTaskActivity::class.java)
            startActivity(intent)
        }

        findViewById<FrameLayout>(R.id.nav_calendar).setOnClickListener {
            val intent = Intent(this, DashboardActivity::class.java)
            startActivity(intent)
        }

        findViewById<FrameLayout>(R.id.nav_marketplace).setOnClickListener {
            val intent = Intent(this, MarketPlaceActivity::class.java)
            startActivity(intent)
        }
    }

    private fun addAssignmentRow() {
        val assignmentView = LayoutInflater.from(this)
            .inflate(R.layout.item_assignment, assignmentsContainer, false)

        val assignmentName = assignmentView.findViewById<EditText>(R.id.assignmentName)
        val weightInput = assignmentView.findViewById<EditText>(R.id.weightInput)
        val markInput = assignmentView.findViewById<EditText>(R.id.markInput)
        val deleteButton = assignmentView.findViewById<ImageButton>(R.id.deleteButton)

        // Set default name
        assignmentCount++
        assignmentName.setText("Assignment $assignmentCount")

        // Add text watcher for weight input to update total
        weightInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                updateTotalWeight()
            }
        })

        deleteButton.setOnClickListener {
            assignmentsContainer.removeView(assignmentView)
            updateTotalWeight()
            if (assignmentsContainer.childCount == 0) {
                tableHeader.visibility = View.GONE
            }
        }

        assignmentsContainer.addView(assignmentView)
        tableHeader.visibility = View.VISIBLE
        updateTotalWeight()
    }

    private fun updateTotalWeight() {
        var totalWeight = 0.0
        for (i in 0 until assignmentsContainer.childCount) {
            val assignmentView = assignmentsContainer.getChildAt(i)
            val weightInput = assignmentView.findViewById<EditText>(R.id.weightInput)
            val weightText = weightInput.text.toString()

            if (weightText.isNotEmpty()) {
                totalWeight += weightText.toDoubleOrNull() ?: 0.0
            }
        }

        totalWeightText.text = "Total Weight: ${String.format("%.1f", totalWeight)}%"

        // Change color based on total weight
        when {
            totalWeight > 100 -> totalWeightText.setTextColor(resources.getColor(android.R.color.holo_red_dark, theme))
            totalWeight == 100.0 -> totalWeightText.setTextColor(resources.getColor(android.R.color.holo_green_dark, theme))
            else -> totalWeightText.setTextColor(resources.getColor(android.R.color.holo_blue_dark, theme))
        }
    }

    private fun calculateRequiredMark() {
        // Validate desired mark
        val desiredMarkText = desiredMarkInput.text.toString()
        if (desiredMarkText.isEmpty()) {
            showError("Please enter your desired final mark")
            return
        }

        val desiredMark = desiredMarkText.toDoubleOrNull()
        if (desiredMark == null || desiredMark < 0 || desiredMark > 100) {
            showError("Please enter a valid desired mark between 0 and 100")
            return
        }

        // Validate assignments
        if (assignmentsContainer.childCount == 0) {
            showError("Please add at least one assignment")
            return
        }

        val assignments = mutableListOf<Assignment>()
        var totalWeight = 0.0
        var completedWeight = 0.0
        var weightedSum = 0.0

        // Collect assignment data
        for (i in 0 until assignmentsContainer.childCount) {
            val assignmentView = assignmentsContainer.getChildAt(i)
            val nameInput = assignmentView.findViewById<EditText>(R.id.assignmentName)
            val weightInput = assignmentView.findViewById<EditText>(R.id.weightInput)
            val markInput = assignmentView.findViewById<EditText>(R.id.markInput)

            val name = nameInput.text.toString().takeIf { it.isNotEmpty() } ?: "Assignment ${i + 1}"
            val weightText = weightInput.text.toString()
            val markText = markInput.text.toString()

            // Validate weight
            if (weightText.isEmpty()) {
                showError("Please enter weight for all assignments")
                weightInput.requestFocus()
                return
            }

            val weight = weightText.toDoubleOrNull()
            if (weight == null || weight <= 0) {
                showError("Please enter valid positive weights")
                weightInput.requestFocus()
                return
            }

            val mark = if (markText.isNotEmpty()) markText.toDoubleOrNull() else null
            if (mark != null && (mark < 0 || mark > 100)) {
                showError("Marks must be between 0 and 100")
                markInput.requestFocus()
                return
            }

            assignments.add(Assignment(name, weight, mark))
            totalWeight += weight

            if (mark != null) {
                completedWeight += weight
                weightedSum += mark * weight / 100
            }
        }

        // Validate total weight
        if (totalWeight != 100.0) {
            showError("Total weight must equal 100%. Current total: ${String.format("%.1f", totalWeight)}%")
            return
        }

        // Calculate required mark
        val remainingWeight = 100.0 - completedWeight

        if (remainingWeight <= 0) {
            // All assignments are completed
            val finalGrade = weightedSum
            showFinalResult(finalGrade, desiredMark)
            return
        }

        val requiredWeightedMark = desiredMark - weightedSum
        val requiredMark = (requiredWeightedMark / remainingWeight) * 100

        // Check if calculation is possible
        if (requiredMark > 100) {
            showError("It's not possible to reach your desired mark with the remaining weights.\n\n" +
                    "Your current weighted average is ${String.format("%.1f", weightedSum)}%.\n" +
                    "Even with 100% on all remaining assignments (${String.format("%.1f", remainingWeight)}% weight), " +
                    "the maximum you can achieve is ${String.format("%.1f", weightedSum + remainingWeight)}%.")
            resultContainer.visibility = View.GONE
            return
        }

        if (requiredMark < 0) {
            showError("You've already exceeded your desired mark!\n\n" +
                    "Your current weighted average is ${String.format("%.1f", weightedSum)}%.")
            resultContainer.visibility = View.GONE
            return
        }

        // Show result
        showRequiredMarkResult(requiredMark, completedWeight, remainingWeight, weightedSum)
    }

    private fun showRequiredMarkResult(requiredMark: Double, completedWeight: Double, remainingWeight: Double, currentAverage: Double) {
        requiredMarkText.text = "${String.format("%.1f", requiredMark)}%"

        val details = "Current average: ${String.format("%.1f", currentAverage)}%\n" +
                "Completed: ${String.format("%.1f", completedWeight)}% | Remaining: ${String.format("%.1f", remainingWeight)}%"

        calculationDetails.text = details

        // Color code based on difficulty
        when {
            requiredMark >= 90 -> requiredMarkText.setTextColor(resources.getColor(android.R.color.holo_red_dark, theme))
            requiredMark >= 80 -> requiredMarkText.setTextColor(resources.getColor(android.R.color.holo_orange_dark, theme))
            requiredMark >= 70 -> requiredMarkText.setTextColor(resources.getColor(android.R.color.holo_green_dark, theme))
            else -> requiredMarkText.setTextColor(resources.getColor(android.R.color.holo_blue_dark, theme))
        }

        resultContainer.visibility = View.VISIBLE
    }

    private fun showFinalResult(finalGrade: Double, desiredMark: Double) {
        requiredMarkText.text = "${String.format("%.1f", finalGrade)}%"

        val achievement = if (finalGrade >= desiredMark) "✓ Goal Achieved!" else "✗ Goal Not Met"
        calculationDetails.text = "Final Grade: ${String.format("%.1f", finalGrade)}%\n$achievement"

        // Color based on whether goal was achieved
        if (finalGrade >= desiredMark) {
            requiredMarkText.setTextColor(resources.getColor(android.R.color.holo_green_dark, theme))
        } else {
            requiredMarkText.setTextColor(resources.getColor(android.R.color.holo_red_dark, theme))
        }

        resultContainer.visibility = View.VISIBLE
    }

    private fun showError(message: String) {
        AlertDialog.Builder(this)
            .setTitle("Calculation Error")
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show()
    }

    private fun showHowItWorksDialog() {
        val message = """
            How to use the Grade Calculator:
            
            1. Enter your desired final mark (e.g., 75)
            
            2. Click "+ Add Assignment" to add your course assignments
            
            3. For each assignment:
               • Enter a name (optional)
               • Enter the weight (%) it contributes to your final grade
               • Enter your mark (%) if you've completed it (leave blank if not)
            
            4. Ensure the total weight equals 100%
            
            5. Click "Calculate" to see what mark you need on remaining assignments to reach your goal
            
            Note: If the calculation is impossible, you'll see an error message explaining why.
        """.trimIndent()

        AlertDialog.Builder(this)
            .setTitle("How It Works")
            .setMessage(message)
            .setPositiveButton("Got It", null)
            .show()
    }

    data class Assignment(
        val name: String,
        val weight: Double,
        val mark: Double?
    )
}