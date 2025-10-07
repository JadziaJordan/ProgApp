package com.example.prog7312part2ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.prog7312part2ui.models.Classroom
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ClassesActivity : AppCompatActivity() {

    private lateinit var classesRecyclerView: RecyclerView
    private lateinit var emptyStateContainer: LinearLayout
    private lateinit var addClassButton: FrameLayout
    private lateinit var fabAddClass: FrameLayout
    private lateinit var yearTitle: TextView
    private lateinit var prevYearBtn: ImageView
    private lateinit var nextYearBtn: ImageView
    private lateinit var menuIcon: ImageView
    private lateinit var appTitle: TextView

    private lateinit var menuComponent: MenuComponent

    private val classList = mutableListOf<Classroom>()
    private lateinit var adapter: ClassAdapter
    private var currentYear = 2025

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    companion object {
        const val ADD_CLASS_REQUEST = 1001
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_classes)

        // Initialize views
        classesRecyclerView = findViewById(R.id.classesRecyclerView)
        emptyStateContainer = findViewById(R.id.emptyStateContainer)
        addClassButton = findViewById(R.id.addClassButton)
        fabAddClass = findViewById(R.id.fabAddClass)
        yearTitle = findViewById(R.id.yearTitle)
        prevYearBtn = findViewById(R.id.prevYearBtn)
        nextYearBtn = findViewById(R.id.nextYearBtn)
        menuIcon = findViewById(R.id.menuIcon)
        menuComponent = findViewById(R.id.menu_component)

        // Setup RecyclerView
        adapter = ClassAdapter(classList)
        classesRecyclerView.layoutManager = GridLayoutManager(this, 2)
        classesRecyclerView.adapter = adapter

        // Floating/add button click listeners
        val openAddClassActivity = {
            val intent = Intent(this, AddClassActivity::class.java)
            intent.putExtra("CURRENT_YEAR", currentYear)
            startActivityForResult(intent, ADD_CLASS_REQUEST)
        }
        addClassButton.setOnClickListener { openAddClassActivity() }
        fabAddClass.setOnClickListener { openAddClassActivity() }

        // Year navigation
        prevYearBtn.setOnClickListener {
            currentYear--
            yearTitle.text = "Classroom $currentYear"
            loadClassesForYear(currentYear)
        }

        nextYearBtn.setOnClickListener {
            currentYear++
            yearTitle.text = "Classroom $currentYear"
            loadClassesForYear(currentYear)
        }

        // Setup menu
        setupMenu()

        // Setup navbar
        setupNavbar()

        // Initial load
        yearTitle.text = "Classroom $currentYear"
        loadClassesForYear(currentYear)
    }


    private fun setupMenu() {
        // Menu icon click
        menuIcon.setOnClickListener {
            menuComponent.openMenu()
        }

        // Menu item clicks
        menuComponent.onMenuItemClickListener = { menuItem ->
            when (menuItem) {
                MenuComponent.MenuItem.PROFILE -> {
                    val intent = Intent(this, BioActivity::class.java)
                    startActivity(intent)
                }
                MenuComponent.MenuItem.BOOKSHOP_MARKET -> {
                    // Navigate to Calendar/Dashboard
                    startActivity(Intent(this, MarketPlaceActivity::class.java))
                }
                MenuComponent.MenuItem.CALENDAR -> {
                    startActivity(Intent(this, DashboardActivity::class.java))
                }
                MenuComponent.MenuItem.CALCULATOR -> {
                    startActivity(Intent(this, CalculatorActivity::class.java))
                }
                MenuComponent.MenuItem.CLASSROOMS -> {
                    Toast.makeText(this, "Classrooms currently opened!", Toast.LENGTH_SHORT).show()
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

    private fun loadClassesForYear(year: Int) {
        val userId = auth.currentUser?.uid
        if (userId == null) {
            Toast.makeText(this, "Please sign in", Toast.LENGTH_SHORT).show()
            return
        }
        db.collection("users")
            .document(userId)
            .collection("classes")
            .whereEqualTo("year", year)
            .get()
            .addOnSuccessListener { snapshot ->
                classList.clear()
                for (doc in snapshot.documents) {
                    val classroom = Classroom(
                        title = doc.getString("title") ?: "",
                        teacher = doc.getString("teacher") ?: "",
                        location = doc.getString("location") ?: "",
                        description = doc.getString("description") ?: "",
                        isAllYear = doc.getBoolean("isAllYear") ?: false,
                        isRecurring = doc.getBoolean("isRecurring") ?: false,
                        semester = doc.getString("semester") ?: "",
                        attachmentUri = doc.getString("attachmentUri") ?: ""
                    )
                    classList.add(classroom)
                }
                adapter.notifyDataSetChanged()
                updateUI()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Failed to load classes: ${e.message}", Toast.LENGTH_SHORT).show()
                updateUI()
            }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == ADD_CLASS_REQUEST && resultCode == RESULT_OK) {
            loadClassesForYear(currentYear)
        }
    }

    private fun updateUI() {
        if (classList.isEmpty()) {
            emptyStateContainer.visibility = View.VISIBLE
            classesRecyclerView.visibility = View.GONE
            fabAddClass.visibility = View.GONE
        } else {
            emptyStateContainer.visibility = View.GONE
            classesRecyclerView.visibility = View.VISIBLE
            fabAddClass.visibility = View.VISIBLE
        }
    }

    private fun setupNavbar() {
        findViewById<FrameLayout>(R.id.nav_tasks).setOnClickListener {
            startActivity(Intent(this, AddTaskActivity::class.java))
        }

        findViewById<FrameLayout>(R.id.nav_calendar).setOnClickListener {
            startActivity(Intent(this, DashboardActivity::class.java))
        }

        findViewById<FrameLayout>(R.id.nav_marketplace).setOnClickListener {
            startActivity(Intent(this, MarketPlaceActivity::class.java))
        }
    }
}
