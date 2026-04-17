package com.example.project_hm

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.firestore.FirebaseFirestore

class ManageServicesActivity : AppCompatActivity() {

    private lateinit var etServiceName: EditText
    private lateinit var etDescription: EditText
    private lateinit var etPrice: EditText
    private lateinit var etDuration: EditText
    private lateinit var btnSave: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var spinnerCategory: Spinner
    private lateinit var toolbar: Toolbar
    
    private val auth = FirebaseAuth.getInstance()
    private val DB_URL = "https://homeservice-eeee3-default-rtdb.firebaseio.com"
    private val TAG = "ManageServices"

    private val categories = arrayOf(
        "Select Category",
        "Cleaner",
        "Mechanic",
        "Electrician",
        "Carpenter",
        "AC Repair",
        "Plumber"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_manage_services)

        initViews()
        setupSpinner()
        setupClickListeners()
    }

    private fun initViews() {
        toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }

        etServiceName = findViewById(R.id.etServiceName)
        etDescription = findViewById(R.id.etDescription)
        etPrice = findViewById(R.id.etPrice)
        etDuration = findViewById(R.id.etDuration)
        
        // Fixed: ID was btnSaveService in XML but referred as btnSave in Kotlin
        btnSave = findViewById(R.id.btnSaveService)
        
        progressBar = findViewById(R.id.progressBar)
        spinnerCategory = findViewById(R.id.spinnerCategory)
    }

    private fun setupSpinner() {
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categories)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerCategory.adapter = adapter
    }

    private fun setupClickListeners() {
        btnSave.setOnClickListener { validateAndSave() }
    }

    private fun validateAndSave() {
        val name = etServiceName.text.toString().trim()
        val desc = etDescription.text.toString().trim()
        val price = etPrice.text.toString().trim()
        val duration = etDuration.text.toString().trim()
        val category = spinnerCategory.selectedItem.toString()

        if (category == "Select Category") {
            Toast.makeText(this, "Please select a category", Toast.LENGTH_SHORT).show()
            return
        }
        if (name.isEmpty() || price.isEmpty()) {
            Toast.makeText(this, "Name and price are required", Toast.LENGTH_SHORT).show()
            return
        }

        saveService(name, desc, price.toDoubleOrNull() ?: 0.0, duration, category)
    }

    private fun saveService(name: String, desc: String, price: Double, duration: String, category: String) {
        val providerId = auth.currentUser?.uid ?: return
        showProgress(true)

        val rtdb = FirebaseDatabase.getInstance(DB_URL).getReference("services")
        val serviceId = rtdb.push().key ?: ""

        val providerName = SessionManager(this).getUser()?.name ?: "Service Provider"

        val serviceMap = mapOf(
            "id" to serviceId,
            "providerId" to providerId,
            "providerName" to providerName,
            "category" to category,
            "serviceName" to name,
            "description" to desc,
            "price" to price,
            "duration" to duration,
            "available" to true,
            "rating" to 5.0,
            "totalReviews" to 0,
            "createdAt" to System.currentTimeMillis()
        )

        rtdb.child(serviceId).setValue(serviceMap)
            .addOnSuccessListener {
                showProgress(false)
                Toast.makeText(this, "Service listed successfully!", Toast.LENGTH_LONG).show()
                
                try {
                    FirebaseFirestore.getInstance().collection("services").document(serviceId).set(serviceMap)
                } catch (e: Exception) {
                    Log.w(TAG, "Firestore backup failed")
                }

                finish()
            }
            .addOnFailureListener { e ->
                showProgress(false)
                Log.e(TAG, "Save Failed", e)
                Toast.makeText(this, "Failed to list service: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun showProgress(show: Boolean) {
        progressBar.visibility = if (show) View.VISIBLE else View.GONE
        btnSave.isEnabled = !show
        btnSave.text = if (show) "Listing..." else "Save Service"
    }
}