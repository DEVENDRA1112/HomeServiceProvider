package com.example.project_hm

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import java.util.Calendar

class ServiceDetailActivity : AppCompatActivity() {

    private lateinit var tvServiceName: TextView
    private lateinit var tvProviderName: TextView
    private lateinit var tvPrice: TextView
    private lateinit var tvDuration: TextView
    private lateinit var tvDescription: TextView
    private lateinit var etAddress: EditText
    private lateinit var etDate: EditText
    private lateinit var etTime: EditText
    private lateinit var etNotes: EditText
    private lateinit var btnBookNow: Button
    private lateinit var progressBar: ProgressBar

    private lateinit var auth: FirebaseAuth
    private lateinit var database: DatabaseReference
    private var serviceId: String = ""
    private var selectedDate: String = ""
    private var selectedTime: String = ""

    private val DB_URL = "https://homeservice-eeee3-default-rtdb.firebaseio.com"
    private val TAG = "ServiceDetailActivity"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_service_detail)

        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance(DB_URL).reference

        serviceId = intent.getStringExtra("serviceId") ?: ""

        if (serviceId.isEmpty()) {
            Toast.makeText(this, "Invalid service", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        initViews()
        setupDateAndTimePickers()
        loadServiceDetails()

        btnBookNow.setOnClickListener {
            bookService()
        }
    }

    private fun initViews() {
        tvServiceName = findViewById(R.id.tvServiceName)
        tvProviderName = findViewById(R.id.tvProviderName)
        tvPrice = findViewById(R.id.tvPrice)
        tvDuration = findViewById(R.id.tvDuration)
        tvDescription = findViewById(R.id.tvDescription)
        etAddress = findViewById(R.id.etAddress)
        etDate = findViewById(R.id.etDate)
        etTime = findViewById(R.id.etTime)
        etNotes = findViewById(R.id.etNotes)
        btnBookNow = findViewById(R.id.btnBookNow)
        progressBar = findViewById(R.id.progressBar)

        // Set up toolbar
        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
    }

    private fun setupDateAndTimePickers() {
        etDate.setOnClickListener {
            showDatePicker()
        }

        etTime.setOnClickListener {
            showTimePicker()
        }
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                selectedDate = String.format("%02d/%02d/%04d", dayOfMonth, month + 1, year)
                etDate.setText(selectedDate)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun showTimePicker() {
        val calendar = Calendar.getInstance()
        TimePickerDialog(
            this,
            { _, hourOfDay, minute ->
                val hour = if (hourOfDay > 12) hourOfDay - 12 else hourOfDay
                val ampm = if (hourOfDay >= 12) "PM" else "AM"
                selectedTime = String.format("%02d:%02d %s", hour, minute, ampm)
                etTime.setText(selectedTime)
            },
            calendar.get(Calendar.HOUR_OF_DAY),
            calendar.get(Calendar.MINUTE),
            false
        ).show()
    }

    private fun loadServiceDetails() {
        progressBar.visibility = View.VISIBLE
        database.child("services").child(serviceId)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    progressBar.visibility = View.GONE

                    if (snapshot.exists()) {
                        try {
                            val service = Service(
                                id = snapshot.key ?: "",
                                providerId = snapshot.child("providerId").value?.toString() ?: "",
                                providerName = snapshot.child("providerName").value?.toString() ?: "",
                                category = snapshot.child("category").value?.toString() ?: "",
                                serviceName = snapshot.child("serviceName").value?.toString() ?: "",
                                description = snapshot.child("description").value?.toString() ?: "",
                                price = snapshot.child("price").value?.toString()?.toDoubleOrNull() ?: 0.0,
                                duration = snapshot.child("duration").value?.toString() ?: "",
                                available = snapshot.child("available").value as? Boolean ?: true,
                                rating = snapshot.child("rating").value?.toString()?.toDoubleOrNull() ?: 0.0,
                                totalReviews = snapshot.child("totalReviews").value?.toString()?.toIntOrNull() ?: 0,
                                serviceId = snapshot.child("serviceId").value?.toString() ?: "",
                                stability = snapshot.child("stability").value?.toString()?.toIntOrNull() ?: 0,
                                createdAt = snapshot.child("createdAt").value?.toString()?.toLongOrNull() ?: System.currentTimeMillis()
                            )

                            displayServiceDetails(service)

                            if (!service.available) {
                                btnBookNow.isEnabled = false
                                btnBookNow.text = "Not Available"
                            }
                        } catch (e: Exception) {
                            Log.e(TAG, "Error parsing service", e)
                            Toast.makeText(this@ServiceDetailActivity, "Error loading service details", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        Toast.makeText(this@ServiceDetailActivity, "Service not found", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    progressBar.visibility = View.GONE
                    Log.e(TAG, "Database error: ${error.message}")
                    Toast.makeText(this@ServiceDetailActivity, "Failed to load service details", Toast.LENGTH_SHORT).show()
                }
            })
    }

    private fun displayServiceDetails(service: Service) {
        tvServiceName.text = service.serviceName
        tvProviderName.text = service.providerName
        tvPrice.text = "₹${service.price}"
        tvDuration.text = "${service.duration} hours"
        tvDescription.text = service.description.ifEmpty { "No description available" }
    }

    private fun bookService() {
        val userId = auth.currentUser?.uid
        if (userId == null) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, LoginActivity::class.java))
            return
        }

        val address = etAddress.text.toString().trim()
        if (address.isEmpty()) {
            Toast.makeText(this, "Please enter service address", Toast.LENGTH_SHORT).show()
            return
        }

        if (selectedDate.isEmpty()) {
            Toast.makeText(this, "Please select date", Toast.LENGTH_SHORT).show()
            return
        }

        if (selectedTime.isEmpty()) {
            Toast.makeText(this, "Please select time", Toast.LENGTH_SHORT).show()
            return
        }

        progressBar.visibility = View.VISIBLE
        btnBookNow.isEnabled = false

        // Get user details
        database.child("Users").child(userId).get()
            .addOnSuccessListener { userSnapshot ->
                val userName = userSnapshot.child("name").value?.toString() ?: "Customer"
                val serviceName = tvServiceName.text.toString()
                val providerName = tvProviderName.text.toString()
                val providerId = intent.getStringExtra("providerId") ?: ""

                val bookingRef = database.child("Bookings").push()
                val bookingId = bookingRef.key ?: ""

                val booking = mapOf(
                    "id" to bookingId,
                    "userID" to userId,
                    "username" to userName,
                    "address" to address,
                    "providerId" to providerId,
                    "providerName" to providerName,
                    "serviceId" to serviceId,
                    "service" to serviceName,
                    "date" to selectedDate,
                    "timeSlot" to selectedTime,
                    "comment" to etNotes.text.toString().trim(),
                    "status" to "pending",
                    "price" to tvPrice.text.toString().replace("₹", ""),
                    "createdAt" to System.currentTimeMillis()
                )

                bookingRef.setValue(booking)
                    .addOnSuccessListener {
                        progressBar.visibility = View.GONE
                        Toast.makeText(this, "Booking request sent successfully!", Toast.LENGTH_LONG).show()
                        finish()
                    }
                    .addOnFailureListener { e ->
                        progressBar.visibility = View.GONE
                        btnBookNow.isEnabled = true
                        Toast.makeText(this, "Failed to book: ${e.message}", Toast.LENGTH_SHORT).show()
                        Log.e(TAG, "Booking failed", e)
                    }
            }
            .addOnFailureListener { e ->
                progressBar.visibility = View.GONE
                btnBookNow.isEnabled = true
                Toast.makeText(this, "Failed to get user info", Toast.LENGTH_SHORT).show()
                Log.e(TAG, "User fetch failed", e)
            }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}