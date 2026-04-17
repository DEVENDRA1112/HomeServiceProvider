package com.example.project_hm

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class UserProfileActivity : AppCompatActivity() {

    private lateinit var sessionManager: SessionManager
    private lateinit var database: DatabaseReference
    private lateinit var tvName: TextView
    private lateinit var tvEmail: TextView
    private lateinit var tvPhone: TextView
    private lateinit var tvAddress: TextView
    private lateinit var tvGender: TextView
    private lateinit var tvServiceTime: TextView
    private lateinit var tvBio: TextView
    private lateinit var btnMyBookings: View
    private lateinit var btnEditProfile: View
    private lateinit var btnLogout: View

    // Bottom navigation views
    private lateinit var navHome: View
    private lateinit var navSearch: View
    private lateinit var navUser: View

    private val DB_URL = "https://homeservice-eeee3-default-rtdb.firebaseio.com"
    private val TAG = "UserProfile"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_profile)

        try {
            sessionManager = SessionManager(this)
            database = FirebaseDatabase.getInstance(DB_URL).getReference("Users")

            initViews()
            setupClickListeners()
            setupBottomNavigation()
            loadUserData()
        } catch (e: Exception) {
            Toast.makeText(this, "Profile screen error: ${e.message}", Toast.LENGTH_LONG).show()
            Log.e(TAG, "onCreate error", e)
        }
    }

    override fun onResume() {
        super.onResume()
        // Refresh data when returning from EditProfileActivity
        Log.d(TAG, "onResume - Refreshing user data")
        loadUserData()
        // Update bottom navigation highlight
        updateBottomNavigationSelection(R.id.navUser)
    }

    private fun initViews() {
        tvName = findViewById(R.id.tvName)
        tvEmail = findViewById(R.id.tvEmail)
        tvPhone = findViewById(R.id.tvPhone)
        tvAddress = findViewById(R.id.tvAddress)
        tvGender = findViewById(R.id.tvGender)
        tvServiceTime = findViewById(R.id.tvServiceTime)
        tvBio = findViewById(R.id.tvBio)
        btnMyBookings = findViewById(R.id.btnMyBookings)
        btnEditProfile = findViewById(R.id.btnEditProfile)
        btnLogout = findViewById(R.id.btnLogout)

        // Bottom navigation views
        navHome = findViewById(R.id.navHome)
        //navSearch = findViewById(R.id.navSearch)
        navUser = findViewById(R.id.navUser)
    }

    private fun setupBottomNavigation() {
        // Home tab click listener
        navHome.setOnClickListener {
            navigateToHome()
        }

        // Search tab click listener


        // User tab click listener (already on profile, but we can refresh)
        navUser.setOnClickListener {
            // Already on profile, just refresh data
            loadUserData()
            Toast.makeText(this, "Profile refreshed", Toast.LENGTH_SHORT).show()
        }
    }

    private fun navigateToHome() {
        // Check user role to navigate to appropriate home screen
        val userRole = sessionManager.getRole()
        val intent = when (userRole) {
            "provider" -> Intent(this, ProviderHomeActivity::class.java)
            else -> Intent(this, HomeActivity::class.java) // Default to user home
        }
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
        startActivity(intent)
        finish()
    }



    private fun updateBottomNavigationSelection(selectedId: Int) {
        // Reset all tabs to inactive state
        resetTabStyles()

        // Set the selected tab to active state
        when (selectedId) {
            R.id.navHome -> {
                val homeLayout = findViewById<View>(R.id.navHome)
                val homeText = homeLayout.findViewById<TextView>(R.id.tvHomeText)
                homeText?.let {
                    it.setTextColor(getColor(R.color.primary))
                    it.isSelected = true
                }
            }

            R.id.navUser -> {
                val userLayout = findViewById<View>(R.id.navUser)
                val userText = userLayout.findViewById<TextView>(R.id.tvUserText)
                userText?.let {
                    it.setTextColor(getColor(R.color.primary))
                    it.isSelected = true
                }
            }
        }
    }

    private fun resetTabStyles() {
        // Reset Home tab
        val homeLayout = findViewById<View>(R.id.navHome)
        val homeText = homeLayout.findViewById<TextView>(R.id.tvHomeText)
        homeText?.let {
            it.setTextColor(getColor(R.color.gray))
            it.isSelected = false
        }

        // Reset Search tab


        // Reset User tab
        val userLayout = findViewById<View>(R.id.navUser)
        val userText = userLayout.findViewById<TextView>(R.id.tvUserText)
        userText?.let {
            it.setTextColor(getColor(R.color.gray))
            it.isSelected = false
        }
    }

    private fun loadUserData() {
        val userId = FirebaseAuth.getInstance().currentUser?.uid
        Log.d(TAG, "Loading user data for UID: $userId")

        if (userId == null) {
            Log.e(TAG, "No user logged in")
            Toast.makeText(this, "Please log in again", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, ChoiceActivity::class.java))
            finish()
            return
        }

        // First show cached data if available
        val cachedUser = sessionManager.getUser()
        if (cachedUser != null && cachedUser.uid == userId) {
            Log.d(TAG, "Showing cached user: ${cachedUser.name}")
            displayUser(cachedUser)
        }

        // Always fetch fresh data from Firebase
        database.child(userId).addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                try {
                    if (snapshot.exists()) {
                        Log.d(TAG, "Fresh data received from Firebase")
                        val name = snapshot.child("name").value?.toString() ?: ""
                        val email = snapshot.child("email").value?.toString() ?: ""
                        val phone = snapshot.child("phone").value?.toString() ?: "Not Provided"
                        val address = snapshot.child("address").value?.toString() ?: "Not Provided"
                        val gender = snapshot.child("gender").value?.toString() ?: "Not Specified"
                        val serviceTime = snapshot.child("serviceTime").value?.toString() ?: "Any Time"
                        val bio = snapshot.child("bio").value?.toString() ?: ""
                        val role = snapshot.child("role").value?.toString() ?: "customer"

                        val updatedUser = User(
                            uid = userId,
                            name = name,
                            email = email,
                            role = role,
                            phone = phone,
                            address = address,
                            gender = gender,
                            serviceTime = serviceTime,
                            bio = bio
                        )

                        // Update session with fresh data
                        sessionManager.saveUser(updatedUser)
                        displayUser(updatedUser)

                        Log.d(TAG, "User data updated - Name: $name, Gender: $gender")
                    } else {
                        Log.w(TAG, "User data not found in Firebase")
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error parsing user data in profile", e)
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Log.w(TAG, "Firebase fetch cancelled: ${error.message}")
            }
        })
    }

    private fun displayUser(user: User) {
        tvName.text = user.name.ifEmpty { "Not Set" }
        tvEmail.text = user.email.ifEmpty { "Not Set" }
        tvPhone.text = user.phone.ifEmpty { "Not Provided" }
        tvAddress.text = user.address.ifEmpty { "Not Provided" }
        tvGender.text = user.gender.ifEmpty { "Not Specified" }
        tvServiceTime.text = user.serviceTime.ifEmpty { "Any Time" }
        tvBio.text = if (user.bio.isNotEmpty()) user.bio else "Not provided"

        Log.d(TAG, "Displayed user: ${user.name}, Gender: ${user.gender}")
    }

    private fun setupClickListeners() {
        btnMyBookings.setOnClickListener {
            startActivity(Intent(this, UserBookingsActivity::class.java))
        }

        btnEditProfile.setOnClickListener {
            startActivity(Intent(this, EditProfileActivity::class.java))
        }

        btnLogout.setOnClickListener {
            logout()
        }
    }

    private fun logout() {
        FirebaseAuth.getInstance().signOut()
        sessionManager.clearSession()
        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show()
        startActivity(Intent(this, ChoiceActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        })
        finish()
    }
}