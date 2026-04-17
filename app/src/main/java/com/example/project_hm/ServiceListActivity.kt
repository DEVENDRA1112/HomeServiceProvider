package com.example.project_hm

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.*

class ServiceListActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var tvNoServices: TextView
    private lateinit var spinnerCategory: Spinner
    private lateinit var btnFilter: Button
    private lateinit var adapter: ServiceAdapter
    private val servicesList = mutableListOf<Service>()
    private val allServicesList = mutableListOf<Service>()
    private lateinit var database: DatabaseReference
    private val categories = mutableListOf("All")

    private val DB_URL = "https://homeservice-eeee3-default-rtdb.firebaseio.com"
    private val TAG = "ServiceListActivity"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_service_list)

        initViews()
        setupToolbar()
        setupRecyclerView()
        setupSpinner()
        loadAllServices()

        btnFilter.setOnClickListener {
            filterServices()
        }
    }

    private fun initViews() {
        recyclerView = findViewById(R.id.recyclerView)
        progressBar = findViewById(R.id.progressBar)
        tvNoServices = findViewById(R.id.tvNoServices)
        spinnerCategory = findViewById(R.id.spinnerCategory)
        btnFilter = findViewById(R.id.btnFilter)
    }

    private fun setupToolbar() {
        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
    }

    private fun setupRecyclerView() {
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = ServiceAdapter { service ->
            val intent = Intent(this, ServiceDetailActivity::class.java).apply {
                putExtra("serviceId", service.id)
                putExtra("providerId", service.providerId)
                putExtra("providerName", service.providerName)
                putExtra("serviceName", service.serviceName)
                putExtra("price", service.price)
            }
            startActivity(intent)
        }
        recyclerView.adapter = adapter
    }

    private fun setupSpinner() {
        val categoryAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categories)
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerCategory.adapter = categoryAdapter
    }

    private fun loadAllServices() {
        progressBar.visibility = View.VISIBLE
        database = FirebaseDatabase.getInstance(DB_URL).getReference("services")

        database.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                progressBar.visibility = View.GONE
                servicesList.clear()
                allServicesList.clear()
                categories.clear()
                categories.add("All")

                for (serviceSnapshot in snapshot.children) {
                    try {
                        val service = Service(
                            id = serviceSnapshot.key ?: "",
                            providerId = serviceSnapshot.child("providerId").value?.toString() ?: "",
                            providerName = serviceSnapshot.child("providerName").value?.toString() ?: "",
                            category = serviceSnapshot.child("category").value?.toString() ?: "",
                            serviceName = serviceSnapshot.child("serviceName").value?.toString() ?: "",
                            description = serviceSnapshot.child("description").value?.toString() ?: "",
                            price = serviceSnapshot.child("price").value?.toString()?.toDoubleOrNull() ?: 0.0,
                            duration = serviceSnapshot.child("duration").value?.toString() ?: "",
                            available = serviceSnapshot.child("available").value as? Boolean ?: true,
                            rating = serviceSnapshot.child("rating").value?.toString()?.toDoubleOrNull() ?: 0.0,
                            totalReviews = serviceSnapshot.child("totalReviews").value?.toString()?.toIntOrNull() ?: 0,
                            serviceId = serviceSnapshot.child("serviceId").value?.toString() ?: "",
                            stability = serviceSnapshot.child("stability").value?.toString()?.toIntOrNull() ?: 0,
                            createdAt = serviceSnapshot.child("createdAt").value?.toString()?.toLongOrNull() ?: System.currentTimeMillis()
                        )

                        if (service.available) {
                            allServicesList.add(service)
                            if (!categories.contains(service.category)) {
                                categories.add(service.category)
                            }
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "Error parsing service: ${serviceSnapshot.key}", e)
                    }
                }

                // Update spinner with categories
                val categoryAdapter = ArrayAdapter(this@ServiceListActivity, android.R.layout.simple_spinner_item, categories)
                categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                spinnerCategory.adapter = categoryAdapter

                // Show all services initially
                servicesList.addAll(allServicesList)
                updateUI()
            }

            override fun onCancelled(error: DatabaseError) {
                progressBar.visibility = View.GONE
                Log.e(TAG, "Database error: ${error.message}")
                Toast.makeText(this@ServiceListActivity, "Failed to load services", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun filterServices() {
        val selectedCategory = spinnerCategory.selectedItem.toString()

        servicesList.clear()

        if (selectedCategory == "All") {
            servicesList.addAll(allServicesList)
        } else {
            servicesList.addAll(allServicesList.filter { it.category == selectedCategory })
        }

        updateUI()
    }

    private fun updateUI() {
        adapter.submitList(servicesList)

        if (servicesList.isEmpty()) {
            tvNoServices.visibility = View.VISIBLE
            recyclerView.visibility = View.GONE
        } else {
            tvNoServices.visibility = View.GONE
            recyclerView.visibility = View.VISIBLE
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}