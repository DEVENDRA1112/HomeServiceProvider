package com.example.project_hm

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.util.Patterns
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.database.*

class ProviderLoginActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var sessionManager: SessionManager
    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnLogin: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var tvSignup: TextView
    private lateinit var tvCustomerLogin: TextView

    private val DB_URL = "https://homeservice-eeee3-default-rtdb.firebaseio.com"
    private val TAG = "ProviderLogin"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_provider_login)

        auth = FirebaseAuth.getInstance()
        sessionManager = SessionManager(this)

        initViews()
        setupClickListeners()

        val intentEmail = intent.getStringExtra("EMAIL")
        if (!intentEmail.isNullOrEmpty()) {
            etEmail.setText(intentEmail)
            Log.d(TAG, "Email pre-filled: $intentEmail")
        }

        if (auth.currentUser != null) {
            Log.d(TAG, "Already logged in as: ${auth.currentUser?.email}")
            checkUserRole(auth.currentUser?.uid)
        }
    }

    private fun checkUserRole(uid: String?) {
        if (uid == null) return

        val database = FirebaseDatabase.getInstance(DB_URL).getReference("providers").child(uid)
        database.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.exists()) {
                    val provider = snapshot.getValue(ProviderModel::class.java)
                    if (provider != null) {
                        // Already logged in as provider, go to home
                        val user = User(
                            uid = uid,
                            name = provider.name,
                            email = provider.email,
                            role = "provider",
                            phone = provider.phone,
                            address = ""
                        )
                        sessionManager.saveUser(user)
                        startActivity(Intent(this@ProviderLoginActivity, ProviderHomeActivity::class.java))
                        finish()
                    }
                }
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun initViews() {
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        btnLogin = findViewById(R.id.btnLogin)
        progressBar = findViewById(R.id.progressBar)
        tvSignup = findViewById(R.id.tvSignup)
        tvCustomerLogin = findViewById(R.id.tvCustomerLogin)
        progressBar.visibility = View.GONE
    }

    private fun setupClickListeners() {
        btnLogin.setOnClickListener {
            val email = etEmail.text.toString().trim().lowercase()
            val password = etPassword.text.toString().trim()

            if (validateInputs(email, password)) {
                performLogin(email, password)
            }
        }

        tvSignup.setOnClickListener {
            startActivity(Intent(this, ProviderSignupActivity::class.java))
        }

        tvCustomerLogin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
        }
    }

    private fun validateInputs(email: String, pass: String): Boolean {
        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.error = "Enter a valid email"
            return false
        }
        if (pass.isEmpty() || pass.length < 6) {
            etPassword.error = "Password must be at least 6 characters"
            return false
        }
        return true
    }

    private fun performLogin(email: String, pass: String) {
        showProgress(true)
        Log.d(TAG, "Attempting login for: $email")

        auth.signInWithEmailAndPassword(email, pass)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val uid = auth.currentUser?.uid
                    Log.d(TAG, "✅ Login successful! UID: $uid")

                    if (uid != null) {
                        fetchProviderData(uid)
                    } else {
                        showProgress(false)
                        Toast.makeText(this, "Login failed: No user ID", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    showProgress(false)
                    val exception = task.exception
                    Log.e(TAG, "❌ Login failed: ${exception?.message}")

                    val errorMessage = when (exception) {
                        is FirebaseAuthInvalidUserException ->
                            "No account found with this email. Please sign up first."
                        is FirebaseAuthInvalidCredentialsException ->
                            "Incorrect password. Please try again."
                        else -> "Login failed: ${exception?.message ?: "Check your email and password"}"
                    }
                    Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show()
                }
            }
    }

    private fun fetchProviderData(uid: String) {
        val database = FirebaseDatabase.getInstance(DB_URL).getReference("providers").child(uid)

        database.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                showProgress(false)

                try {
                    if (snapshot.exists()) {
                        val provider = snapshot.getValue(ProviderModel::class.java)

                        if (provider != null) {
                            val user = User(
                                uid = uid,
                                name = provider.name,
                                email = provider.email,
                                role = "provider",
                                phone = provider.phone,
                                address = ""
                            )
                            sessionManager.saveUser(user)

                            Toast.makeText(this@ProviderLoginActivity, "Welcome, ${provider.name}!", Toast.LENGTH_SHORT).show()

                            startActivity(Intent(this@ProviderLoginActivity, ProviderHomeActivity::class.java).apply {
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                            })
                            finish()
                        } else {
                            Log.e(TAG, "Failed to parse provider data")
                            Toast.makeText(this@ProviderLoginActivity, "Error loading profile", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        Log.e(TAG, "Provider data not found")
                        Toast.makeText(this@ProviderLoginActivity,
                            "Profile not found. Please sign up.",
                            Toast.LENGTH_LONG).show()
                        auth.signOut()
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error: ${e.message}")
                    Toast.makeText(this@ProviderLoginActivity, "Error loading profile", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onCancelled(error: DatabaseError) {
                showProgress(false)
                Log.e(TAG, "Database error: ${error.message}")
                Toast.makeText(this@ProviderLoginActivity, "Database error: ${error.message}", Toast.LENGTH_LONG).show()
            }
        })
    }

    private fun showProgress(show: Boolean) {
        progressBar.visibility = if (show) View.VISIBLE else View.GONE
        btnLogin.isEnabled = !show
    }
}