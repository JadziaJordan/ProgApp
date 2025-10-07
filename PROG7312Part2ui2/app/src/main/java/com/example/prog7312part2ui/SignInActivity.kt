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
import com.example.prog7312part2ui.net.ApiClient
import com.example.prog7312part2ui.net.AuthApi
import com.example.prog7312part2ui.net.TokenStore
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

class SignInActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private lateinit var googleSignInClient: GoogleSignInClient
    private val RC_GOOGLE_SIGN_IN = 9001

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.sign_in)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        val emailField = findViewById<EditText>(R.id.email_input)
        val passwordField = findViewById<EditText>(R.id.password_input)
        val googleButton = findViewById<ImageButton>(R.id.google_button)
        val githubButton = findViewById<ImageButton>(R.id.github_button)

        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .build()
        googleSignInClient = GoogleSignIn.getClient(this, gso)

        googleButton.setOnClickListener {
            signInWithGoogle()
        }

        githubButton.setOnClickListener {
            signInWithGitHub()
        }

        // Sign Up link
        findViewById<TextView>(R.id.account_link).setOnClickListener {
            startActivity(Intent(this, SignUpActivity::class.java))
        }

        // Email/Password Sign-In button
        findViewById<Button>(R.id.sign_in_button).setOnClickListener {
            val email = emailField.text.toString().trim()
            val password = passwordField.text.toString().trim()

            if (!isValidEmail(email)) {
                emailField.error = "Enter a valid email"
                return@setOnClickListener
            }
            if (password.isEmpty()) {
                passwordField.error = "Enter password"
                return@setOnClickListener
            }

            auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        // --- ADDITIVE: also log into your API (non-blocking) and save JWT ---
                        loginWithApi(email, password)

                        Toast.makeText(this, "Welcome back!", Toast.LENGTH_SHORT).show()
                        startActivity(Intent(this, DashboardActivity::class.java))
                        finish()
                    } else {
                        Toast.makeText(this, "Error: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                    }
                }
        }
    }

    private fun loginWithApi(email: String, password: String) {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val api = ApiClient.retrofit(applicationContext).create(AuthApi::class.java)
                val resp = api.login(AuthApi.LoginReq(email, password))
                if (resp.isSuccessful) {
                    val token = resp.body()?.token
                    if (!token.isNullOrBlank()) {
                        withContext(Dispatchers.Main) {
                            TokenStore.save(this@SignInActivity, token)
                            // Optional: Toast.makeText(this@SignInActivity, "API token saved", Toast.LENGTH_SHORT).show()
                        }
                    }
                } else {
                    val err = resp.errorBody()?.string() ?: "HTTP ${resp.code()}"
                    withContext(Dispatchers.Main) {
                        // Informational only; does not change your Firebase flow
                        Toast.makeText(this@SignInActivity, "API login note: $err", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@SignInActivity, "API login note: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun isValidEmail(email: String): Boolean {
        return Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    /** GOOGLE LOGIN **/
    private fun signInWithGoogle() {
        val signInIntent = googleSignInClient.signInIntent
        startActivityForResult(signInIntent, RC_GOOGLE_SIGN_IN)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == RC_GOOGLE_SIGN_IN) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(data)
            try {
                val account = task.getResult(ApiException::class.java)
                firebaseAuthWithGoogle(account.idToken!!)
            } catch (e: ApiException) {
                Toast.makeText(this, "Google sign in failed: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun firebaseAuthWithGoogle(idToken: String) {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        auth.signInWithCredential(credential)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    val user = auth.currentUser
                    val uid = user?.uid ?: return@addOnCompleteListener

                    // Check if user exists in Firestore
                    db.collection("users").document(uid).get()
                        .addOnSuccessListener { document ->
                            if (document.exists()) {
                                Toast.makeText(this, "Welcome back!", Toast.LENGTH_SHORT).show()
                                startActivity(Intent(this, DashboardActivity::class.java))
                                finish()
                            } else {
                                auth.signOut()
                                Toast.makeText(
                                    this,
                                    "You must register first to sign in with Google",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                        .addOnFailureListener { e ->
                            auth.signOut()
                            Toast.makeText(this, "Error checking user: ${e.message}", Toast.LENGTH_LONG).show()
                        }
                } else {
                    Toast.makeText(this, "Authentication Failed: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                }
            }
    }

    /** GITHUB LOGIN **/
    private fun signInWithGitHub() {
        val provider = OAuthProvider.newBuilder("github.com")

        val pendingResultTask = auth.pendingAuthResult
        if (pendingResultTask != null) {
            // Handle pending GitHub login
            pendingResultTask
                .addOnSuccessListener { authResult ->
                    handleGitHubLogin(authResult.user)
                }
                .addOnFailureListener { e ->
                    Toast.makeText(this, "GitHub sign in failed: ${e.message}", Toast.LENGTH_LONG).show()
                }
        } else {
            // Start new GitHub login
            auth.startActivityForSignInWithProvider(this, provider.build())
                .addOnSuccessListener { authResult ->
                    handleGitHubLogin(authResult.user)
                }
                .addOnFailureListener { e ->
                    Toast.makeText(this, "GitHub sign in failed: ${e.message}", Toast.LENGTH_LONG).show()
                }
        }
    }

    private fun handleGitHubLogin(user: FirebaseUser?) {
        if (user == null) return

        val uid = user.uid

        // Check if user exists in Firestore
        db.collection("users").document(uid).get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    // User exists → allow login
                    Toast.makeText(this, "Welcome back!", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this, DashboardActivity::class.java))
                    finish()
                } else {
                    // User not registered → sign out and show error
                    auth.signOut()
                    Toast.makeText(
                        this,
                        "You must register first to sign in with GitHub",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
            .addOnFailureListener { e ->
                auth.signOut()
                Toast.makeText(this, "Error checking user: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }
}
