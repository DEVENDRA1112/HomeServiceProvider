package com.example.project_hm

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class HomeActivity : AppCompatActivity() {

    private lateinit var sessionManager: SessionManager
    private lateinit var tvWelcome: TextView
    private lateinit var btnProfile: View
    private lateinit var btnCleaner: View
    private lateinit var btnMechanic: View
    private lateinit var btnElectrician: View
    private lateinit var btnCarpenter: View
    private lateinit var btnACRepair: View
    private lateinit var btnPlumber: View

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        sessionManager = SessionManager(this)

        initViews()
        loadUserData()
        setupClickListeners()
    }

    private fun initViews() {
        tvWelcome = findViewById(R.id.tvWelcome)
        btnProfile = findViewById(R.id.btnProfile)
        btnCleaner = findViewById(R.id.btnCleaner)
        btnMechanic = findViewById(R.id.btnMechanic)
        btnElectrician = findViewById(R.id.btnElectrician)
        btnCarpenter = findViewById(R.id.btnCarpenter)
        btnACRepair = findViewById(R.id.btnACRepair)
        btnPlumber = findViewById(R.id.btnPlumber)
    }

    private fun loadUserData() {
        val user = sessionManager.getUser()
        tvWelcome.text = "Welcome, ${user?.name ?: "Customer"}!"
    }

    private fun navigate(cls: Class<*>) {
        try {
            startActivity(Intent(this, cls))
        } catch (e: Exception) {
            Toast.makeText(this, "Cannot open screen: ${e.message}", Toast.LENGTH_SHORT).show()
            e.printStackTrace()
        }
    }

    private fun setupClickListeners() {
        btnProfile.setOnClickListener { navigate(UserProfileActivity::class.java) }
        btnCleaner.setOnClickListener { navigate(CleanerActivity::class.java) }
        btnMechanic.setOnClickListener { navigate(MechanicActivity::class.java) }
        btnElectrician.setOnClickListener { navigate(ElectricianActivity::class.java) }
        btnCarpenter.setOnClickListener { navigate(CarpenterActivity::class.java) }
        btnACRepair.setOnClickListener { navigate(ACRepairActivity::class.java) }
        btnPlumber.setOnClickListener { navigate(PlumberActivity::class.java) }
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