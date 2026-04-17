package com.example.project_hm

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class ProviderProfileActivity : AppCompatActivity() {

    private lateinit var tvEmail: TextView
    private lateinit var etBusinessName: EditText
    private lateinit var etPhone: EditText
    private lateinit var etAddress: EditText
    private lateinit var etBio: EditText
    private lateinit var btnUpdate: View
    private lateinit var btnLogout: TextView
    private lateinit var navHome: LinearLayout
    private lateinit var navHistory: LinearLayout
    private var progressBar: ProgressBar? = null

    private lateinit var auth: FirebaseAuth
    private lateinit var database: DatabaseReference
    private var providerId: String? = null
    private val TAG = "ProviderProfile"
    private val DB_URL = "https://homeservice-eeee3-default-rtdb.firebaseio.com"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_provider_profile)

        auth = FirebaseAuth.getInstance()
        providerId = auth.currentUser?.uid

        if (providerId == null) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, ProviderLoginActivity::class.java))
            finish()
            return
        }

        // Fixed: Use explicit DB_URL to avoid connection issues
        database = FirebaseDatabase.getInstance(DB_URL).getReference("providers")

        initViews()
        loadProfile()
        setupClickListeners()
        setupBottomNav()
    }

    private fun initViews() {
        findViewById<ImageView>(R.id.btnBack)?.setOnClickListener { finish() }
        tvEmail = findViewById(R.id.tvEmail)
        etBusinessName = findViewById(R.id.etBusinessName)
        etPhone = findViewById(R.id.etPhone)
        etAddress = findViewById(R.id.etAddress)
        etBio = findViewById(R.id.etBio)
        btnUpdate = findViewById(R.id.btnUpdate)
        btnLogout = findViewById(R.id.btnLogout)
        navHome = findViewById(R.id.navHome)
        navHistory = findViewById(R.id.navHistory)
        progressBar = findViewById(R.id.progressBar)
    }

    private fun setupBottomNav() {
        navHome.setOnClickListener {
            startActivity(Intent(this, ProviderHomeActivity::class.java))
            finish()
        }
        navHistory.setOnClickListener {
            startActivity(Intent(this, ProviderBookingsActivity::class.java))
            finish()
        }
    }

    private fun loadProfile() {
        progressBar?.visibility = View.VISIBLE
        
        // Timeout Failsafe for profile
        val handler = android.os.Handler(android.os.Looper.getMainLooper())
        val runnable = Runnable {
            if (!isFinishing && !isDestroyed && progressBar?.visibility == View.VISIBLE) {
                progressBar?.visibility = View.GONE
                Toast.makeText(this, "Profile loading slow. Check internet.", Toast.LENGTH_LONG).show()
            }
        }
        handler.postDelayed(runnable, 10000)

        database.child(providerId!!).addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (isFinishing || isDestroyed) return
                handler.removeCallbacks(runnable)
                progressBar?.visibility = View.GONE
                
                try {
                   if (snapshot.exists()) {
                        val provider = snapshot.getValue(ProviderModel::class.java)
                        if (provider != null) {
                            tvEmail.text = provider.email.ifEmpty { auth.currentUser?.email ?: "" }
                            etBusinessName.setText(provider.name)
                            etPhone.setText(provider.phone)
                            etAddress.setText(provider.address)
                            etBio.setText(provider.bio)
                        }
                   } else {
                       tvEmail.text = auth.currentUser?.email ?: ""
                       Log.d(TAG, "Profile data not found for UID: $providerId")
                   }
                } catch (e: Exception) {
                    Log.e(TAG, "Error parsing profile", e)
                }
            }

            override fun onCancelled(error: DatabaseError) {
                if (isFinishing || isDestroyed) return
                handler.removeCallbacks(runnable)
                progressBar?.visibility = View.GONE
                Log.e(TAG, "Database error: ${error.message}")
            }
        })
    }

    private fun setupClickListeners() {
        btnUpdate.setOnClickListener { updateProfile() }
        btnLogout.setOnClickListener { logout() }
    }

    private fun updateProfile() {
        val businessName = etBusinessName.text.toString().trim()
        val phone = etPhone.text.toString().trim()
        val address = etAddress.text.toString().trim()
        val bio = etBio.text.toString().trim()

        if (businessName.isEmpty() || phone.isEmpty()) {
            Toast.makeText(this, "Name and Phone are required", Toast.LENGTH_SHORT).show()
            return
        }

        showLoading(true)
        val updates = HashMap<String, Any>()
        updates["name"] = businessName
        updates["phone"] = phone
        updates["address"] = address
        updates["bio"] = bio

        database.child(providerId!!).updateChildren(updates)
            .addOnSuccessListener {
                showLoading(false)
                Toast.makeText(this, "Profile updated successfully!", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                showLoading(false)
                Toast.makeText(this, "Update failed: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun logout() {
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Logout")
            .setMessage("Are you sure you want to logout?")
            .setPositiveButton("Yes") { _, _ ->
                auth.signOut()
                SessionManager(this).clearSession()
                val intent = Intent(this, ChoiceActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
            .setNegativeButton("No", null)
            .show()
    }
    
    private fun showLoading(show: Boolean) {
        progressBar?.visibility = if (show) View.VISIBLE else View.GONE
        btnUpdate.isEnabled = !show
    }
}