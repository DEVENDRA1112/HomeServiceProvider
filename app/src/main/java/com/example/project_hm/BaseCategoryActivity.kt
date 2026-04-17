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

open class BaseCategoryActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var tvNoServices: TextView
    private lateinit var adapter: ServiceAdapter
    private val servicesList = mutableListOf<Service>()
    private lateinit var database: DatabaseReference
    private var category: String = ""

    private val DB_URL = "https://homeservice-eeee3-default-rtdb.firebaseio.com"
    private val TAG = "BaseCategoryActivity"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_base_category)

        category = intent.getStringExtra("category") ?: ""

        Log.d(TAG, "Category received: $category")

        if (category.isEmpty()) {
            Toast.makeText(this, "Invalid category", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        supportActionBar?.title = category
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        initViews()
        setupRecyclerView()
        loadServices()
    }

    private fun initViews() {
        recyclerView = findViewById(R.id.recyclerView)
        progressBar = findViewById(R.id.progressBar)
        tvNoServices = findViewById(R.id.tvNoServices)

        // Show progress bar initially
        progressBar.visibility = View.VISIBLE
    }

    private fun setupRecyclerView() {
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = ServiceAdapter { service ->
            Log.d(TAG, "Service clicked: ${service.serviceName}")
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

    private fun loadServices() {
        database = FirebaseDatabase.getInstance(DB_URL).getReference("services")

        Log.d(TAG, "Loading services for category: $category")

        // First, let's get all services to see what's available
        database.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                Log.d(TAG, "Total services in database: ${snapshot.childrenCount}")

                // Log all categories found
                val categories = mutableSetOf<String>()
                for (serviceSnapshot in snapshot.children) {
                    val cat = serviceSnapshot.child("category").value?.toString() ?: "No category"
                    categories.add(cat)
                    Log.d(TAG, "Found service: ${serviceSnapshot.child("serviceName").value} - Category: $cat")
                }
                Log.d(TAG, "All categories in DB: $categories")
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e(TAG, "Error reading services: ${error.message}")
            }
        })

        // Now query for specific category
        database.orderByChild("category").equalTo(category)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    progressBar.visibility = View.GONE
                    servicesList.clear()

                    Log.d(TAG, "Found ${snapshot.childrenCount} services for category: $category")

                    if (snapshot.childrenCount == 0L) {
                        Log.w(TAG, "No services found for category: $category")
                        tvNoServices.text = "No services available in $category category"
                        tvNoServices.visibility = View.VISIBLE
                        recyclerView.visibility = View.GONE
                        return
                    }

                    for (serviceSnapshot in snapshot.children) {
                        try {
                            Log.d(TAG, "Processing service: ${serviceSnapshot.key}")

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

                            Log.d(TAG, "Service loaded: ${service.serviceName} by ${service.providerName}, Available: ${service.available}")

                            if (service.available) {
                                servicesList.add(service)
                            } else {
                                Log.d(TAG, "Service not available: ${service.serviceName}")
                            }
                        } catch (e: Exception) {
                            Log.e(TAG, "Error parsing service: ${serviceSnapshot.key}", e)
                        }
                    }

                    adapter.submitList(servicesList)

                    if (servicesList.isEmpty()) {
                        tvNoServices.text = if (snapshot.childrenCount > 0)
                            "Services found but none are available"
                        else
                            "No services available in $category category"
                        tvNoServices.visibility = View.VISIBLE
                        recyclerView.visibility = View.GONE
                    } else {
                        tvNoServices.visibility = View.GONE
                        recyclerView.visibility = View.VISIBLE
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    progressBar.visibility = View.GONE
                    Log.e(TAG, "Database error: ${error.message}")
                    Toast.makeText(this@BaseCategoryActivity, "Failed to load services: ${error.message}", Toast.LENGTH_SHORT).show()
                }
            })
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}