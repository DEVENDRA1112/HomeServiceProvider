package com.example.project_hm

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.util.Patterns
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.database.FirebaseDatabase

class SignupActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var etName: EditText
    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var etConfirmPassword: EditText
    private lateinit var etPhone: EditText
    private lateinit var btnSignup: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var tvLogin: TextView

    private val TAG = "SignupActivity"
    private val DB_URL = "https://homeservice-eeee3-default-rtdb.firebaseio.com"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_signup)

        auth = FirebaseAuth.getInstance()

        initViews()
        setupClickListeners()
    }

    private fun initViews() {
        val tvTitle = findViewById<TextView>(R.id.tvTitle)
        tvTitle?.text = "Create Account"

        etName = findViewById(R.id.etName)
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        etConfirmPassword = findViewById(R.id.etConfirmPassword)
        etPhone = findViewById(R.id.etPhone)
        btnSignup = findViewById(R.id.btnSignup)
        progressBar = findViewById(R.id.progressBar)
        tvLogin = findViewById(R.id.tvLogin)
        progressBar.visibility = View.GONE
    }

    private fun setupClickListeners() {
        btnSignup.setOnClickListener {
            val name = etName.text.toString().trim()
            val email = etEmail.text.toString().trim().lowercase()
            val password = etPassword.text.toString()
            val confirmPassword = etConfirmPassword.text.toString()
            val phone = etPhone.text.toString().trim()

            if (validateInputs(name, email, password, confirmPassword, phone)) {
                performSignup(name, email, password, phone)
            }
        }

        tvLogin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    private fun validateInputs(
        name: String, email: String, password: String,
        confirmPassword: String, phone: String
    ): Boolean {
        if (name.isEmpty()) {
            etName.error = "Full name required"
            etName.requestFocus()
            return false
        }
        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.error = "Valid email required"
            etEmail.requestFocus()
            return false
        }
        if (password.length < 6) {
            etPassword.error = "Password must be at least 6 characters"
            etPassword.requestFocus()
            return false
        }
        if (password != confirmPassword) {
            etConfirmPassword.error = "Passwords do not match"
            etConfirmPassword.requestFocus()
            return false
        }
        return true
    }

    private fun performSignup(name: String, email: String, password: String, phone: String) {
        showProgress(true)
        auth.signOut()

        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val userId = auth.currentUser?.uid
                    if (userId != null) {
                        saveUserToDatabase(userId, name, email, phone)
                    }
                } else {
                    showProgress(false)
                    val errorMessage = when (task.exception) {
                        is FirebaseAuthUserCollisionException -> "Email already exists."
                        else -> task.exception?.message ?: "Signup failed"
                    }
                    Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show()
                }
            }
    }

    private fun saveUserToDatabase(userId: String, name: String, email: String, phone: String) {
        // Fixed: Explicit URL for connection stability
        val database = FirebaseDatabase.getInstance(DB_URL).getReference("Users")

        val user = mapOf(
            "uid" to userId,
            "name" to name,
            "email" to email,
            "phone" to phone,
            "role" to "customer",
            "createdAt" to System.currentTimeMillis(),
            "isActive" to true
        )

        database.child(userId).setValue(user)
            .addOnCompleteListener {
                auth.signOut()
                showProgress(false)
                Toast.makeText(this, "Account created! Please log in.", Toast.LENGTH_LONG).show()
                startActivity(Intent(this, LoginActivity::class.java).apply {
                    putExtra("EMAIL", email)
                })
                finish()
            }
    }

    private fun showProgress(show: Boolean) {
        progressBar.visibility = if (show) View.VISIBLE else View.GONE
        btnSignup.isEnabled = !show
    }
}