package com.example.prog7312part2ui

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.prog7312part2ui.models.User
import com.example.prog7312part2ui.net.ApiClient
import com.example.prog7312part2ui.net.AuthApi
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.OAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SignUpActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private lateinit var googleSignInClient: GoogleSignInClient
    private val RC_GOOGLE_SIGN_UP = 9002

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.sign_up)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        val emailField = findViewById<EditText>(R.id.email_input)
        val usernameField = findViewById<EditText>(R.id.username_input)
        val passwordField = findViewById<EditText>(R.id.password_input)
        val googleButton = findViewById<ImageButton>(R.id.google_button)
        val githubButton = findViewById<ImageButton>(R.id.github_button)

        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .build()
        googleSignInClient = GoogleSignIn.getClient(this, gso)

        // Google Sign-Up
        googleButton.setOnClickListener {
            val signInIntent = googleSignInClient.signInIntent
            startActivityForResult(signInIntent, RC_GOOGLE_SIGN_UP)
        }

        // GitHub Sign-Up
        githubButton.setOnClickListener {
            signUpWithGitHub()
        }

        // Go back to SignIn
        findViewById<TextView>(R.id.account_link).setOnClickListener {
            finish()
        }

        // Email/Password Sign-Up button
        findViewById<Button>(R.id.sign_up_button).setOnClickListener {
            val email = emailField.text.toString().trim()
            val username = usernameField.text.toString().trim()
            val password = passwordField.text.toString().trim()

            if (!isValidEmail(email)) {
                emailField.error = "Enter a valid email"
                return@setOnClickListener
            }
            if (username.isEmpty()) {
                usernameField.error = "Enter a username"
                return@setOnClickListener
            }
            if (password.length < 6) {
                passwordField.error = "Password must be at least 6 characters"
                return@setOnClickListener
            }

            // FirebaseAuth Sign Up (unchanged)
            auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val uid = auth.currentUser?.uid ?: ""
                        val user = User(uid, email, username)

                        // Save user to Firestore (unchanged)
                        db.collection("users").document(uid).set(user)
                            .addOnSuccessListener {
                                // ADDITIVE: also register with your API (non-blocking)
                                registerWithApi(email, username, password)

                                Toast.makeText(this, "Account created!", Toast.LENGTH_SHORT).show()
                                startActivity(Intent(this, SignInActivity::class.java))
                                finish()
                            }
                            .addOnFailureListener { e ->
                                Toast.makeText(this, "Error saving user: ${e.message}", Toast.LENGTH_LONG).show()
                            }
                    } else {
                        Toast.makeText(this, "Error: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                    }
                }
        }
    }

    // Fire-and-forget API register. Does NOT change your Firebase flow.
    private fun registerWithApi(email: String, username: String, password: String) {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val api = ApiClient.retrofit(applicationContext).create(AuthApi::class.java)
                val resp = api.register(AuthApi.RegisterReq(email, username, password))
                if (!resp.isSuccessful) {
                    val err = resp.errorBody()?.string() ?: "HTTP ${resp.code()}"
                    withContext(Dispatchers.Main) {
                        Toast.makeText(this@SignUpActivity, "API register note: $err", Toast.LENGTH_SHORT).show()
                    }
                }
                // We do not need to store token here; SignInActivity will login and save JWT.
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@SignUpActivity, "API register note: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun isValidEmail(email: String): Boolean {
        return Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    /** GOOGLE SIGN-UP HANDLING **/
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == RC_GOOGLE_SIGN_UP) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(data)
            try {
                val account = task.getResult(ApiException::class.java)
                val idToken = account.idToken!!
                val credential = GoogleAuthProvider.getCredential(idToken, null)

                auth.signInWithCredential(credential)
                    .addOnCompleteListener { task2 ->
                        if (task2.isSuccessful) {
                            val user = auth.currentUser ?: return@addOnCompleteListener
                            val uid = user.uid
                            val email = user.email ?: ""
                            val username = user.displayName ?: "User"

                            val newUser = User(uid, email, username)
                            db.collection("users").document(uid).set(newUser)
                                .addOnSuccessListener {
                                    Toast.makeText(this, "Registered with Google!", Toast.LENGTH_SHORT).show()
                                    startActivity(Intent(this, DashboardActivity::class.java))
                                    finish()
                                }
                                .addOnFailureListener { e ->
                                    Toast.makeText(this, "Error saving user: ${e.message}", Toast.LENGTH_LONG).show()
                                }
                            // Note: skipping API register for social sign-up (API expects password).
                        } else {
                            Toast.makeText(this, "Google sign up failed: ${task2.exception?.message}", Toast.LENGTH_LONG).show()
                        }
                    }

            } catch (e: ApiException) {
                Toast.makeText(this, "Google sign up failed: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    /** GITHUB SIGN-UP HANDLING **/
    private fun signUpWithGitHub() {
        val provider = OAuthProvider.newBuilder("github.com")

        val pendingResultTask = auth.pendingAuthResult
        if (pendingResultTask != null) {
            // There's a pending GitHub sign-in
            pendingResultTask
                .addOnSuccessListener { authResult ->
                    handleGitHubSignUp(authResult.user)
                }
                .addOnFailureListener { e ->
                    Toast.makeText(this, "GitHub sign-up failed: ${e.message}", Toast.LENGTH_LONG).show()
                }
        } else {
            // Start new GitHub sign-in flow
            auth.startActivityForSignInWithProvider(this, provider.build())
                .addOnSuccessListener { authResult ->
                    handleGitHubSignUp(authResult.user)
                }
                .addOnFailureListener { e ->
                    Toast.makeText(this, "GitHub sign-up failed: ${e.message}", Toast.LENGTH_LONG).show()
                }
        }
    }

    private fun handleGitHubSignUp(user: FirebaseUser?) {
        if (user == null) return
        val uid = user.uid
        val email = user.email ?: ""
        val username = user.displayName ?: "GitHubUser"

        val newUser = User(uid, email, username)
        db.collection("users").document(uid).set(newUser)
            .addOnSuccessListener {
                Toast.makeText(this, "Registered with GitHub!", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, DashboardActivity::class.java))
                finish()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error saving user: ${e.message}", Toast.LENGTH_LONG).show()
            }
        // Note: skipping API register for social sign-up (API expects password).
    }
}
