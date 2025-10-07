package com.example.prog7312part2ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat
import com.example.prog7312part2ui.models.Classroom
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class AddClassActivity : AppCompatActivity() {

    private lateinit var titleInput: EditText
    private lateinit var teacherInput: EditText
    private lateinit var locationInput: EditText
    private lateinit var descriptionInput: EditText
    private lateinit var allYearSwitch: SwitchCompat
    private lateinit var recurringSwitch: SwitchCompat
    private lateinit var semesterContainer: LinearLayout
    private lateinit var firstSemesterBtn: TextView
    private lateinit var secondSemesterBtn: TextView
    private lateinit var attachTimetableBtn: LinearLayout
    private lateinit var saveBtn: FrameLayout
    private lateinit var cancelBtn: FrameLayout

    private var isFirstSemester = true
    private var attachedFileUri: Uri? = null
    private lateinit var pickFileLauncher: ActivityResultLauncher<Array<String>>

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_class)

        titleInput = findViewById(R.id.titleInput)
        teacherInput = findViewById(R.id.teacherInput)
        locationInput = findViewById(R.id.locationInput)
        descriptionInput = findViewById(R.id.descriptionInput)
        allYearSwitch = findViewById(R.id.allYearSwitch)
        recurringSwitch = findViewById(R.id.recurringSwitch)
        semesterContainer = findViewById(R.id.semesterContainer)
        firstSemesterBtn = findViewById(R.id.firstSemesterBtn)
        secondSemesterBtn = findViewById(R.id.secondSemesterBtn)
        attachTimetableBtn = findViewById(R.id.attachTimetableBtn)
        saveBtn = findViewById(R.id.saveBtn)
        cancelBtn = findViewById(R.id.cancelBtn)

        allYearSwitch.isChecked = true
        semesterContainer.visibility = View.GONE

        pickFileLauncher = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
            if (uri != null) {
                attachedFileUri = uri
                contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                Toast.makeText(this, "File attached successfully!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "No file selected", Toast.LENGTH_SHORT).show()
            }
        }

        allYearSwitch.setOnCheckedChangeListener { _, isChecked ->
            semesterContainer.visibility = if (isChecked) View.GONE else View.VISIBLE
        }

        firstSemesterBtn.setOnClickListener {
            isFirstSemester = true
            firstSemesterBtn.setBackgroundResource(R.drawable.semester_btn_selected)
            secondSemesterBtn.setBackgroundResource(R.drawable.semester_btn_unselected)
        }

        secondSemesterBtn.setOnClickListener {
            isFirstSemester = false
            firstSemesterBtn.setBackgroundResource(R.drawable.semester_btn_unselected)
            secondSemesterBtn.setBackgroundResource(R.drawable.semester_btn_selected)
        }

        attachTimetableBtn.setOnClickListener {
            pickFileLauncher.launch(arrayOf("*/*"))
        }

        saveBtn.setOnClickListener { saveClassToFirebase() }
        cancelBtn.setOnClickListener { finish() }
    }

    private fun saveClassToFirebase() {
        val title = titleInput.text.toString().trim()
        val teacher = teacherInput.text.toString().trim()
        val location = locationInput.text.toString().trim()
        val description = descriptionInput.text.toString().trim()
        val allYear = allYearSwitch.isChecked
        val recurring = recurringSwitch.isChecked

        if (title.isEmpty()) {
            Toast.makeText(this, "Please enter a class title", Toast.LENGTH_SHORT).show()
            return
        }

        val semester = when {
            allYear -> "All Year"
            isFirstSemester -> "First Semester"
            else -> "Second Semester"
        }

        val currentUser = auth.currentUser
        if (currentUser == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show()
            return
        }

        // Get current year from intent or use default
        val currentYear = intent.getIntExtra("CURRENT_YEAR", 2025)

        val classData = hashMapOf(
            "title" to title,
            "teacher" to teacher,
            "location" to location,
            "description" to description,
            "isAllYear" to allYear,
            "isRecurring" to recurring,
            "semester" to semester,
            "attachmentUri" to (attachedFileUri?.toString() ?: ""),
            "year" to currentYear
        )

        db.collection("users")
            .document(currentUser.uid)
            .collection("classes")
            .add(classData)
            .addOnSuccessListener {
                Toast.makeText(this, "Class saved successfully!", Toast.LENGTH_SHORT).show()
                setResult(RESULT_OK)  // Signal success
                finish()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error saving class: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}

