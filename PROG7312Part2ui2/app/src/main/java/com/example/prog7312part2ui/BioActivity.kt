package com.example.prog7312part2ui

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.util.Base64
import android.widget.*
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.prog7312part2ui.models.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.io.ByteArrayOutputStream

class BioActivity : AppCompatActivity() {

    private lateinit var menuIcon: ImageView
    private lateinit var menuComponent: MenuComponent
    private lateinit var imgProfile: ImageView
    private lateinit var etName: EditText
    private lateinit var etSurname: EditText
    private lateinit var etEmail: EditText
    private lateinit var etPhone: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnEdit: FrameLayout
    private lateinit var btnText: TextView
    private lateinit var avatarContainer: FrameLayout

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private var isEditMode = false
    private var selectedImageUri: Uri? = null
    private var currentProfileImageUrl: String? = null

    private lateinit var pickImageLauncher: ActivityResultLauncher<Intent>
    private lateinit var takePictureLauncher: ActivityResultLauncher<Intent>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_bio)

        // Initialize views
        menuIcon = findViewById(R.id.menuIcon)
        menuComponent = findViewById(R.id.menu_component)
        imgProfile = findViewById(R.id.imgProfile)
        etName = findViewById(R.id.etName)
        etSurname = findViewById(R.id.etSurname)
        etEmail = findViewById(R.id.etEmail)
        etPhone = findViewById(R.id.etPhone)
        etPassword = findViewById(R.id.etPassword)
        btnEdit = findViewById(R.id.btnEdit)
        btnText = findViewById(R.id.btnText)
        avatarContainer = findViewById(R.id.avatarContainer)

        // Setup image pickers
        setupImagePickers()

        // Setup menu and navbar
        setupMenu()
        setupNavbar()

        // Load user data
        loadUserData()

        // Edit/Save button click
        btnEdit.setOnClickListener {
            if (isEditMode) {
                saveProfile()
            } else {
                enableEditMode()
            }
        }

        // Avatar click (only works in edit mode)
        avatarContainer.setOnClickListener {
            if (isEditMode) {
                showImagePickerDialog()
            }
        }
    }

    private fun setupImagePickers() {
        // Gallery picker
        pickImageLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                selectedImageUri = result.data?.data
                selectedImageUri?.let {
                    imgProfile.setImageURI(it)
                }
            }
        }

        // Camera picker
        takePictureLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val imageBitmap = result.data?.extras?.get("data") as? Bitmap
                imageBitmap?.let {
                    imgProfile.setImageBitmap(it)
                    // Convert bitmap to URI for later use
                    selectedImageUri = getImageUriFromBitmap(it)
                }
            }
        }
    }

    private fun getImageUriFromBitmap(bitmap: Bitmap): Uri {
        val bytes = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, bytes)
        val path = MediaStore.Images.Media.insertImage(
            contentResolver,
            bitmap,
            "Profile_${System.currentTimeMillis()}",
            null
        )
        return Uri.parse(path)
    }

    private fun showImagePickerDialog() {
        val options = if (currentProfileImageUrl.isNullOrEmpty()) {
            arrayOf("Take Photo", "Choose from Gallery", "Cancel")
        } else {
            arrayOf("Take Photo", "Choose from Gallery", "Remove Photo", "Cancel")
        }

        AlertDialog.Builder(this)
            .setTitle("Profile Picture")
            .setItems(options) { dialog, which ->
                when (options[which]) {
                    "Take Photo" -> openCamera()
                    "Choose from Gallery" -> openGallery()
                    "Remove Photo" -> removeProfilePhoto()
                    "Cancel" -> dialog.dismiss()
                }
            }
            .show()
    }

    private fun openCamera() {
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        takePictureLauncher.launch(intent)
    }

    private fun openGallery() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        pickImageLauncher.launch(intent)
    }

    private fun removeProfilePhoto() {
        selectedImageUri = null
        currentProfileImageUrl = ""
        imgProfile.setImageResource(R.mipmap.ic_avatar_circle)
    }

    private fun loadUserData() {
        val userId = auth.currentUser?.uid ?: return

        db.collection("users").document(userId)
            .get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    val user = document.toObject(User::class.java)
                    user?.let {
                        etName.setText(it.firstName)
                        etSurname.setText(it.surname)
                        etEmail.setText(it.email)
                        etPhone.setText(it.phone)
                        currentProfileImageUrl = it.profileImageUrl

                        // Load profile image
                        if (it.profileImageUrl.isNotEmpty()) {
                            Glide.with(this)
                                .load(it.profileImageUrl)
                                .placeholder(R.mipmap.ic_avatar_circle)
                                .into(imgProfile)
                        }
                    }
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to load profile", Toast.LENGTH_SHORT).show()
            }
    }

    private fun enableEditMode() {
        isEditMode = true
        btnText.text = "Save"

        // Enable all fields
        etName.isEnabled = true
        etSurname.isEnabled = true
        etPhone.isEnabled = true
        etPassword.isEnabled = true

        Toast.makeText(this, "Edit mode enabled", Toast.LENGTH_SHORT).show()
    }

    private fun saveProfile() {
        val userId = auth.currentUser?.uid ?: return

        val firstName = etName.text.toString().trim()
        val surname = etSurname.text.toString().trim()
        val phone = etPhone.text.toString().trim()
        val password = etPassword.text.toString().trim()

        // Validate
        if (firstName.isEmpty() || surname.isEmpty()) {
            Toast.makeText(this, "Please fill in name fields", Toast.LENGTH_SHORT).show()
            return
        }

        if (selectedImageUri != null) {
            convertImageToBase64(selectedImageUri!!) { base64Image ->
                updateUserProfile(userId, firstName, surname, phone, password, base64Image)
            }
        } else {
            updateUserProfile(userId, firstName, surname, phone, password, currentProfileImageUrl ?: "")
        }
    }

    private fun convertImageToBase64(uri: Uri, callback: (String) -> Unit) {
        try {
            val bitmap = MediaStore.Images.Media.getBitmap(contentResolver, uri)
            val byteArrayOutputStream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 80, byteArrayOutputStream)
            val byteArray = byteArrayOutputStream.toByteArray()
            val base64String = "data:image/jpeg;base64," + Base64.encodeToString(byteArray, Base64.DEFAULT)
            callback(base64String)
        } catch (e: Exception) {
            Toast.makeText(this, "Failed to process image", Toast.LENGTH_SHORT).show()
            callback("")
        }
    }

    private fun updateUserProfile(
        userId: String,
        firstName: String,
        surname: String,
        phone: String,
        password: String,
        imageUrl: String
    ) {
        val updates = hashMapOf<String, Any>(
            "firstName" to firstName,
            "surname" to surname,
            "phone" to phone,
            "profileImageUrl" to imageUrl
        )

        db.collection("users").document(userId)
            .update(updates)
            .addOnSuccessListener {
                // Update password if changed
                if (password.isNotEmpty()) {
                    auth.currentUser?.updatePassword(password)
                        ?.addOnSuccessListener {
                            finishSaving()
                        }
                        ?.addOnFailureListener {
                            Toast.makeText(
                                this,
                                "Profile updated but password change failed",
                                Toast.LENGTH_SHORT
                            ).show()
                            finishSaving()
                        }
                } else {
                    finishSaving()
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to update profile", Toast.LENGTH_SHORT).show()
            }
    }

    private fun finishSaving() {
        isEditMode = false
        btnText.text = "Edit Profile"

        // Disable fields
        etName.isEnabled = false
        etSurname.isEnabled = false
        etPhone.isEnabled = false
        etPassword.isEnabled = false
        etPassword.setText("")

        Toast.makeText(this, "Profile updated successfully!", Toast.LENGTH_SHORT).show()
        loadUserData()
    }

    private fun setupMenu() {
        menuIcon.setOnClickListener {
            menuComponent.openMenu()
        }

        menuComponent.onMenuItemClickListener = { menuItem ->
            when (menuItem) {
                MenuComponent.MenuItem.PROFILE -> {
                    Toast.makeText(this, "You're already on Profile!", Toast.LENGTH_SHORT).show()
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
                    startActivity(Intent(this, SettingsActivity::class.java))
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

    private fun signOut() {
        auth.signOut()
        Toast.makeText(this, "Signed out successfully", Toast.LENGTH_SHORT).show()
        val intent = Intent(this, SignInActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}