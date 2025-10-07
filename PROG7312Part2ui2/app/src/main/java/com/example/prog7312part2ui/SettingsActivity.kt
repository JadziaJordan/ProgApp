package com.example.prog7312part2ui

import android.content.Intent
import android.os.Bundle
import android.view.WindowManager
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat
import com.google.firebase.auth.FirebaseAuth

class SettingsActivity : AppCompatActivity() {

    private lateinit var brightnessSlider: SeekBar
    private lateinit var reminderLayout: LinearLayout
    private lateinit var menuComponent: MenuComponent
    private lateinit var menuIcon: ImageView
    private val auth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        // Initialize views
        menuIcon = findViewById(R.id.menuIcon)
        menuComponent = findViewById(R.id.menu_component)
        brightnessSlider = findViewById(R.id.brightness_slider)
        reminderLayout = findViewById(R.id.reminder_layout)

        // Setup menu and navbar
        setupMenu()
        setupNavbar()

        // Setup brightness slider
        setupBrightnessSlider()

        // Setup toggles
        setupToggles()

        // Setup language spinner
        setupLanguageSpinner()
    }

    private fun setupBrightnessSlider() {
        brightnessSlider.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                val brightness = progress.toFloat() / 100
                val layoutParams = window.attributes
                layoutParams.screenBrightness = brightness
                window.attributes = layoutParams
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
    }

    private fun setupToggles() {
        val pushToggle = findViewById<SwitchCompat>(R.id.switch_notifications)
        val locationToggle = findViewById<SwitchCompat>(R.id.switch_location)
        val reminderToggle = findViewById<SwitchCompat>(R.id.switch_task_reminders)
        val newsletterToggle = findViewById<SwitchCompat>(R.id.switch_newsletter)
        val dataSaverToggle = findViewById<SwitchCompat>(R.id.switch_data_saver)
        val fingerprintToggle = findViewById<SwitchCompat>(R.id.switch_fingerprint)
        val privacyToggle = findViewById<SwitchCompat>(R.id.switch_privacy)

        // Task reminders - show/hide time picker
        reminderToggle.setOnCheckedChangeListener { _, isChecked ->
            reminderLayout.visibility = if (isChecked) LinearLayout.VISIBLE else LinearLayout.GONE
            showToast("Task Reminders ${if (isChecked) "Enabled" else "Disabled"}")
        }

        // Other toggles
        pushToggle.setOnCheckedChangeListener { _, isChecked ->
            showToast("Push Notifications ${if (isChecked) "Enabled" else "Disabled"}")
        }

        locationToggle.setOnCheckedChangeListener { _, isChecked ->
            showToast("Location Sharing ${if (isChecked) "Enabled" else "Disabled"}")
        }

        newsletterToggle.setOnCheckedChangeListener { _, isChecked ->
            showToast("Newsletter Subscription ${if (isChecked) "Enabled" else "Disabled"}")
        }

        dataSaverToggle.setOnCheckedChangeListener { _, isChecked ->
            showToast("Data Saver ${if (isChecked) "Enabled" else "Disabled"}")
        }

        fingerprintToggle.setOnCheckedChangeListener { _, isChecked ->
            showToast("Fingerprint Login ${if (isChecked) "Enabled" else "Disabled"}")
        }

        privacyToggle.setOnCheckedChangeListener { _, isChecked ->
            showToast("Privacy Mode ${if (isChecked) "Enabled" else "Disabled"}")
        }
    }

    private fun setupLanguageSpinner() {
        val languageSpinner = findViewById<Spinner>(R.id.language_spinner)
        val languages = arrayOf("English", "IsiZulu", "Afrikaans")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, languages)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        languageSpinner.adapter = adapter

        languageSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: android.view.View?, position: Int, id: Long) {
                val selectedLanguage = languages[position]
                showToast("Language: $selectedLanguage")
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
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
                    startActivity(Intent(this, CalculatorActivity::class.java))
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
                    Toast.makeText(this, "You're already on Settings!", Toast.LENGTH_SHORT).show()
                }
                MenuComponent.MenuItem.SIGN_OUT -> {
                    signOut()
                }
            }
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

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun signOut() {
        auth.signOut()
        Toast.makeText(this, "Signed out successfully", Toast.LENGTH_SHORT).show()
        val intent = Intent(this, SignInActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}