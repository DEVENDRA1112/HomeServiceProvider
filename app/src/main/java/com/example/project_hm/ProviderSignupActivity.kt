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
import com.google.firebase.database.*

class ProviderSignupActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var progressBar: ProgressBar
    private lateinit var btnSignup: Button
    private lateinit var businessNameEt: EditText
    private lateinit var emailEt: EditText
    private lateinit var phoneEt: EditText
    private lateinit var passwordEt: EditText
    private lateinit var confirmPasswordEt: EditText
    private lateinit var addressEt: EditText
    private lateinit var tvLogin: TextView
    private lateinit var tvCustomerSignup: TextView

    private val TAG = "ProviderSignup"
    // Use the default instance which is automatically configured by google-services.json
    private lateinit var database: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_provider_signup)

        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance().getReference("providers")
        
        initializeViews()
        setupClickListeners()
    }

    private fun initializeViews() {
        businessNameEt = findViewById(R.id.etBusinessName)
        emailEt = findViewById(R.id.etEmail)
        phoneEt = findViewById(R.id.etPhone)
        passwordEt = findViewById(R.id.etPassword)
        confirmPasswordEt = findViewById(R.id.etConfirmPassword)
        addressEt = findViewById(R.id.etAddress)
        btnSignup = findViewById(R.id.btnSignup)
        tvLogin = findViewById(R.id.tvLogin)
        tvCustomerSignup = findViewById(R.id.tvCustomerSignup)
        progressBar = findViewById(R.id.progressBar)
        progressBar.visibility = View.GONE
    }

    private fun setupClickListeners() {
        findViewById<ImageView>(R.id.btnBack)?.setOnClickListener { finish() }

        btnSignup.setOnClickListener {
            val businessName = businessNameEt.text.toString().trim()
            val email = emailEt.text.toString().trim().lowercase()
            val phone = phoneEt.text.toString().trim()
            val password = passwordEt.text.toString()
            val confirmPassword = confirmPasswordEt.text.toString()
            val address = addressEt.text.toString().trim()

            if (validateInputs(businessName, email, phone, password, confirmPassword, address)) {
                registerProvider(businessName, email, phone, password, address)
            }
        }

        tvLogin.setOnClickListener {
            startActivity(Intent(this, ProviderLoginActivity::class.java))
            finish()
        }

        tvCustomerSignup.setOnClickListener {
            startActivity(Intent(this, SignupActivity::class.java))
            finish()
        }
    }

    private fun validateInputs(
        businessName: String, email: String, phone: String,
        password: String, confirmPassword: String, address: String
    ): Boolean {
        if (businessName.isEmpty()) {
            businessNameEt.error = "Business name required"
            return false
        }
        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailEt.error = "Valid email required"
            return false
        }
        if (phone.isEmpty() || phone.length < 10) {
            phoneEt.error = "Valid phone number required"
            return false
        }
        if (password.length < 6) {
            passwordEt.error = "Password must be at least 6 characters"
            return false
        }
        if (password != confirmPassword) {
            confirmPasswordEt.error = "Passwords do not match"
            return false
        }
        if (address.isEmpty()) {
            addressEt.error = "Address required"
            return false
        }
        return true
    }

    private fun registerProvider(
        businessName: String, email: String, phone: String,
        password: String, address: String
    ) {
        showProgress(true)
        
        // Ensure we are signed out before creating a new account
        auth.signOut()

        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val userId = auth.currentUser?.uid
                    if (userId != null) {
                        val providerData = ProviderModel(
                            uid = userId,
                            name = businessName,
                            phone = phone,
                            email = email,
                            address = address,
                            bio = "Professional Service Provider"
                        )
                        saveProviderToDatabase(userId, providerData, email)
                    }
                } else {
                    showProgress(false)
                    val errorMessage = when (task.exception) {
                        is FirebaseAuthUserCollisionException -> "Email already registered."
                        else -> task.exception?.message ?: "Registration failed"
                    }
                    Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show()
                }
            }
    }

    private fun saveProviderToDatabase(userId: String, providerData: ProviderModel, email: String) {
        database.child(userId).setValue(providerData)
            .addOnSuccessListener {
                auth.signOut() // Sign out so they have to login properly
                showProgress(false)
                Toast.makeText(this, "Account created! Please login.", Toast.LENGTH_LONG).show()
                startActivity(Intent(this, ProviderLoginActivity::class.java).apply {
                    putExtra("EMAIL", email)
                })
                finish()
            }
            .addOnFailureListener { e ->
                showProgress(false)
                Toast.makeText(this, "Database error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun showProgress(show: Boolean) {
        progressBar.visibility = if (show) View.VISIBLE else View.GONE
        btnSignup.isEnabled = !show
    }
}