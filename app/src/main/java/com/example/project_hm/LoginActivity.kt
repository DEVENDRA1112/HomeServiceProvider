package com.example.project_hm

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.util.Patterns
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class LoginActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var sessionManager: SessionManager
    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnLogin: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var tvSignup: TextView
    private lateinit var tvForgotPassword: TextView
    private lateinit var tvSwitchToProvider: TextView

    private val DB_URL = "https://homeservice-eeee3-default-rtdb.firebaseio.com"
    private val TAG = "LoginActivity"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        auth = FirebaseAuth.getInstance()
        sessionManager = SessionManager(this)

        initViews()
        setupClickListeners()
        
        // Auto-fill email if passed from Signup
        val intentEmail = intent.getStringExtra("EMAIL")
        if (!intentEmail.isNullOrEmpty()) {
            etEmail.setText(intentEmail)
        }
    }

    private fun initViews() {
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        btnLogin = findViewById(R.id.btnLogin)
        progressBar = findViewById(R.id.progressBar)
        tvSignup = findViewById(R.id.tvSignup)
        tvForgotPassword = findViewById(R.id.tvForgotPassword)
        tvSwitchToProvider = findViewById(R.id.tvSwitchToProvider)
        
        progressBar.visibility = View.GONE
    }

    private fun setupClickListeners() {
        btnLogin.setOnClickListener {
            val email = etEmail.text.toString().trim().lowercase()
            val password = etPassword.text.toString() // Removed .trim()

            if (validateInputs(email, password)) {
                performLogin(email, password)
            }
        }

        tvSignup.setOnClickListener {
            startActivity(Intent(this, SignupActivity::class.java))
        }

        tvForgotPassword.setOnClickListener {
            startActivity(Intent(this, ForgotPasswordActivity::class.java))
        }

        tvSwitchToProvider.setOnClickListener {
            startActivity(Intent(this, ProviderLoginActivity::class.java))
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

        auth.signInWithEmailAndPassword(email, pass)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val uid = auth.currentUser?.uid
                    if (uid != null) {
                        fetchUserData(uid)
                    } else {
                        showProgress(false)
                        Toast.makeText(this, "Login failed: No user ID", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    showProgress(false)
                    Toast.makeText(this, "Login failed: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                }
            }
    }

    private fun fetchUserData(uid: String) {
        val database = FirebaseDatabase.getInstance().getReference("Users").child(uid)
        
        database.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                showProgress(false)
                
                try {
                    if (snapshot.exists()) {
                        val name = snapshot.child("name").value?.toString() ?: "User"
                        val email = snapshot.child("email").value?.toString() ?: ""
                        val role = snapshot.child("role").value?.toString() ?: "customer"
                        val phone = snapshot.child("phone").value?.toString() ?: ""

                        // Check if this is actually a provider trying to login as customer
                        if (role.equals("provider", ignoreCase = true)) {
                            auth.signOut()
                            Toast.makeText(this@LoginActivity, "Please use Provider Login for this account", Toast.LENGTH_LONG).show()
                            return
                        }

                        val user = User(uid, name, email, role, phone)
                        sessionManager.saveUser(user)

                        Toast.makeText(this@LoginActivity, "Welcome, $name!", Toast.LENGTH_SHORT).show()
                        startActivity(Intent(this@LoginActivity, HomeActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        })
                        finish()
                    } else {
                        // User exists in Auth but not in Realtime DB (possible if Firestore was used previously)
                        Toast.makeText(this@LoginActivity, "Profile not found in database. Setting default.", Toast.LENGTH_SHORT).show()
                        val email = auth.currentUser?.email ?: ""
                        val user = User(uid, email.substringBefore("@"), email, "customer", "")
                        sessionManager.saveUser(user)
                        startActivity(Intent(this@LoginActivity, HomeActivity::class.java))
                        finish()
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error parsing user data after login", e)
                    Toast.makeText(this@LoginActivity, "Error loading profile", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onCancelled(error: DatabaseError) {
                showProgress(false)
                Log.e(TAG, "Database error during login fetch: ${error.message}")
                Toast.makeText(this@LoginActivity, "Database error: ${error.message}", Toast.LENGTH_LONG).show()
            }
        })
    }

    private fun showProgress(show: Boolean) {
        progressBar.visibility = if (show) View.VISIBLE else View.GONE
        btnLogin.isEnabled = !show
    }
}