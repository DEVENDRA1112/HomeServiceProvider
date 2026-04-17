package com.example.project_hm

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class EditProfileActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var database: DatabaseReference
    private lateinit var sessionManager: SessionManager

    private lateinit var etName: EditText
    private lateinit var etEmail: EditText
    private lateinit var etPhone: EditText
    private lateinit var etAddress: EditText
    private lateinit var spinnerGender: Spinner
    private lateinit var spinnerServiceTime: Spinner
    private lateinit var etBio: EditText
    private lateinit var btnSave: Button
    private lateinit var btnCancel: Button
    private lateinit var progressBar: ProgressBar

    private var currentUser: User? = null
    private var isActivityDestroyed = false

    companion object {
        private const val TAG = "EditProfile"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_profile)

        auth = FirebaseAuth.getInstance()
        val DB_URL = "https://homeservice-eeee3-default-rtdb.firebaseio.com"
        database = FirebaseDatabase.getInstance(DB_URL).getReference("Users")
        sessionManager = SessionManager(this)

        initializeViews()
        setupSpinners()
        loadUserData()
        setupClickListeners()

        Log.d(TAG, "EditProfileActivity created")
    }

    override fun onDestroy() {
        super.onDestroy()
        isActivityDestroyed = true
    }

    private fun initializeViews() {
        etName = findViewById(R.id.etName)
        etEmail = findViewById(R.id.etEmail)
        etPhone = findViewById(R.id.etPhone)
        etAddress = findViewById(R.id.etAddress)
        spinnerGender = findViewById(R.id.spinnerGender)
        spinnerServiceTime = findViewById(R.id.spinnerServiceTime)
        etBio = findViewById(R.id.etBio)
        btnSave = findViewById(R.id.btnSave)
        btnCancel = findViewById(R.id.btnCancel)
        progressBar = findViewById(R.id.progressBar)

        progressBar.visibility = android.view.View.GONE

        // Make email field non-editable
        etEmail.isEnabled = false
        etEmail.isFocusable = false
        etEmail.isClickable = false
    }

    private fun setupSpinners() {
        // Gender Spinner
        val genders = arrayOf("Not Specified", "Male", "Female", "Other")
        val genderAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, genders)
        genderAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerGender.adapter = genderAdapter

        // Service Time Spinner
        val serviceTimes = arrayOf("Any Time", "Morning", "Afternoon", "Evening", "Night")
        val timeAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, serviceTimes)
        timeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerServiceTime.adapter = timeAdapter
    }

    private fun loadUserData() {
        val userId = auth.currentUser?.uid
        Log.d(TAG, "Loading user data for UID: $userId")

        if (userId == null) {
            Log.e(TAG, "User not logged in")
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        showProgress(true)

        // First try to get from SessionManager (fast)
        val sessionUser = sessionManager.getUser()
        if (sessionUser != null && sessionUser.uid == userId) {
            Log.d(TAG, "Found user in session: ${sessionUser.name}")
            currentUser = sessionUser
            displayUserData(sessionUser)
            showProgress(false)
        }

        // Always fetch fresh data from Firebase to ensure we have latest
        database.child(userId).addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (isActivityDestroyed) return

                Log.d(TAG, "Firebase data snapshot exists: ${snapshot.exists()}")

                if (snapshot.exists()) {
                    try {
                        val name = snapshot.child("name").value?.toString() ?: ""
                        val email = snapshot.child("email").value?.toString() ?: ""
                        val phone = snapshot.child("phone").value?.toString() ?: ""
                        val address = snapshot.child("address").value?.toString() ?: ""
                        val gender = snapshot.child("gender").value?.toString() ?: "Not Specified"
                        val serviceTime = snapshot.child("serviceTime").value?.toString() ?: "Any Time"
                        val bio = snapshot.child("bio").value?.toString() ?: ""
                        val role = snapshot.child("role").value?.toString() ?: "customer"
                        val createdAt = snapshot.child("createdAt").value?.toString()?.toLongOrNull() ?: System.currentTimeMillis()
                        val isActive = snapshot.child("isActive").value?.toString()?.toBoolean() ?: true

                        currentUser = User(
                            uid = userId,
                            name = name,
                            email = email,
                            phone = phone,
                            address = address,
                            gender = gender,
                            serviceTime = serviceTime,
                            bio = bio,
                            role = role,
                            createdAt = createdAt,
                            isActive = isActive
                        )

                        Log.d(TAG, "Loaded user from Firebase: $name, $email")
                        displayUserData(currentUser!!)

                        // Update session with latest data
                        sessionManager.saveUser(currentUser!!)

                    } catch (e: Exception) {
                        Log.e(TAG, "Error parsing user data", e)
                        Toast.makeText(this@EditProfileActivity, "Error loading user data", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Log.e(TAG, "User data not found in Firebase for UID: $userId")
                    Toast.makeText(this@EditProfileActivity, "User data not found. Please contact support.", Toast.LENGTH_LONG).show()
                }

                showProgress(false)
            }

            override fun onCancelled(error: DatabaseError) {
                if (isActivityDestroyed) return
                Log.e(TAG, "Firebase error: ${error.message}")
                showProgress(false)
                Toast.makeText(this@EditProfileActivity, "Error loading data: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun displayUserData(user: User) {
        etName.setText(user.name)
        etEmail.setText(user.email)
        etPhone.setText(user.phone)
        etAddress.setText(user.address)
        etBio.setText(user.bio)

        // Set gender spinner selection
        val genderPosition = when (user.gender.lowercase()) {
            "male" -> 1
            "female" -> 2
            "other" -> 3
            else -> 0
        }
        spinnerGender.setSelection(genderPosition)

        // Set service time spinner selection
        val timePosition = when (user.serviceTime.lowercase()) {
            "morning" -> 1
            "afternoon" -> 2
            "evening" -> 3
            "night" -> 4
            else -> 0
        }
        spinnerServiceTime.setSelection(timePosition)

        Log.d(TAG, "Displayed user data: Gender=${user.gender}, ServiceTime=${user.serviceTime}")
    }

    private fun setupClickListeners() {
        btnSave.setOnClickListener {
            saveProfile()
        }

        btnCancel.setOnClickListener {
            finish()
        }
    }

    private fun saveProfile() {
        val userId = auth.currentUser?.uid
        if (userId == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val name = etName.text.toString().trim()
        val phone = etPhone.text.toString().trim()
        val address = etAddress.text.toString().trim()
        val gender = spinnerGender.selectedItem.toString()
        val serviceTime = spinnerServiceTime.selectedItem.toString()
        val bio = etBio.text.toString().trim()

        // Validation
        if (name.isEmpty()) {
            etName.error = "Name is required"
            etName.requestFocus()
            return
        }

        if (phone.isEmpty()) {
            etPhone.error = "Phone number is required"
            etPhone.requestFocus()
            return
        }

        showProgress(true)
        Log.d(TAG, "Saving profile for user: $userId")
        Log.d(TAG, "Data to save - Name: $name, Phone: $phone, Gender: $gender, ServiceTime: $serviceTime")

        // Create updated user object
        val updatedUser = User(
            uid = userId,
            name = name,
            email = currentUser?.email ?: "",
            phone = phone,
            address = address,
            gender = gender,
            serviceTime = serviceTime,
            bio = bio,
            role = currentUser?.role ?: "customer",
            createdAt = currentUser?.createdAt ?: System.currentTimeMillis(),
            isActive = true
        )

        // Save to Firebase
        database.child(userId).setValue(updatedUser)
            .addOnSuccessListener {
                Log.d(TAG, "Successfully saved to Firebase")
                if (isActivityDestroyed) return@addOnSuccessListener

                // Update SessionManager
                sessionManager.saveUser(updatedUser)

                // Verify session was updated
                val savedUser = sessionManager.getUser()
                Log.d(TAG, "Session updated - User: ${savedUser?.name}")

                showProgress(false)
                Toast.makeText(this, "Profile updated successfully!", Toast.LENGTH_LONG).show()

                // Navigate back to profile with clear flags
                val intent = Intent(this, UserProfileActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
                startActivity(intent)
                finish()
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Error saving to Firebase", e)
                if (isActivityDestroyed) return@addOnFailureListener
                showProgress(false)
                Toast.makeText(this, "Error updating profile: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun showProgress(show: Boolean) {
        if (isActivityDestroyed) return

        if (show) {
            progressBar.visibility = android.view.View.VISIBLE
            btnSave.isEnabled = false
            btnCancel.isEnabled = false
            btnSave.text = ""
        } else {
            progressBar.visibility = android.view.View.GONE
            btnSave.isEnabled = true
            btnCancel.isEnabled = true
            btnSave.text = "Save Changes"
        }
    }
}