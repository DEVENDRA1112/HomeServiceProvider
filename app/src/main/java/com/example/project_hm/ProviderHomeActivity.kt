package com.example.project_hm

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class ProviderHomeActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var tvNoBookings: TextView
    private lateinit var navHistory: LinearLayout
    private lateinit var navProfile: LinearLayout
    private lateinit var btnManageServices: View

    private lateinit var auth: FirebaseAuth
    private lateinit var database: DatabaseReference
    private var providerId: String? = null

    private val bookingsList = mutableListOf<Booking>()
    private lateinit var adapter: BookingAdapter

    private val TAG = "ProviderHome"
    private val DB_URL = "https://homeservice-eeee3-default-rtdb.firebaseio.com"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_provider_home)

        auth = FirebaseAuth.getInstance()
        providerId = auth.currentUser?.uid

        if (providerId == null) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, ChoiceActivity::class.java))
            finish()
            return
        }

        // Use the explicit URL to ensure it matches your new database exactly
        database = FirebaseDatabase.getInstance(DB_URL).reference

        initViews()
        setupBottomNav()
        setupRecyclerView()
        loadPendingBookings()
    }

    private fun initViews() {
        recyclerView = findViewById(R.id.recyclerViewPendingBookings)
        progressBar = findViewById(R.id.progressBar)
        tvNoBookings = findViewById(R.id.tvNoBookings)
        navHistory = findViewById(R.id.navHistory)
        navProfile = findViewById(R.id.navProfile)
        btnManageServices = findViewById(R.id.btnManageServices)
        
        btnManageServices.setOnClickListener {
            startActivity(Intent(this, ManageServicesActivity::class.java))
        }
    }

    private fun setupBottomNav() {
        navHistory.setOnClickListener {
            startActivity(Intent(this, ProviderBookingsActivity::class.java))
        }

        navProfile.setOnClickListener {
            startActivity(Intent(this, ProviderProfileActivity::class.java))
        }
    }

    private fun setupRecyclerView() {
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = BookingAdapter(bookingsList, true) { booking, action ->
            when (action) {
                "accept" -> updateBookingStatus(booking, "accepted")
                "reject" -> updateBookingStatus(booking, "cancelled")
                "start" -> updateBookingStatus(booking, "in_progress")
                "complete" -> updateBookingStatus(booking, "completed")
            }
        }
        recyclerView.adapter = adapter
    }

    private fun loadPendingBookings() {
        progressBar.visibility = View.VISIBLE
        tvNoBookings.visibility = View.GONE

        // Listen for database connection state
        val connectedRef = FirebaseDatabase.getInstance(DB_URL).getReference(".info/connected")
        connectedRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val connected = snapshot.getValue(Boolean::class.java) ?: false
                if (connected) {
                    Log.d(TAG, "Database connected")
                } else {
                    Log.d(TAG, "Database not connected")
                }
            }
            override fun onCancelled(error: DatabaseError) {}
        })

        database.child("Bookings")
            .orderByChild("providerId")
            .equalTo(providerId)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    progressBar.visibility = View.GONE
                    bookingsList.clear()

                    if (!snapshot.exists()) {
                        tvNoBookings.visibility = View.VISIBLE
                        recyclerView.visibility = View.GONE
                        tvNoBookings.text = "No pending bookings"
                        return
                    }

                    try {
                        for (bookingSnapshot in snapshot.children) {
                            val status = bookingSnapshot.child("status").value?.toString() ?: "pending"
                            if (status == "pending" || status == "accepted" || status == "in_progress") {
                                val booking = Booking(
                                    id = bookingSnapshot.key ?: "",
                                    userID = bookingSnapshot.child("userID").value?.toString() ?: "",
                                    username = bookingSnapshot.child("username").value?.toString() ?: "Customer",
                                    providerId = bookingSnapshot.child("providerId").value?.toString() ?: "",
                                    providerName = bookingSnapshot.child("providerName").value?.toString() ?: "",
                                    serviceId = bookingSnapshot.child("serviceId").value?.toString() ?: "",
                                    service = bookingSnapshot.child("service").value?.toString() ?: "",
                                    address = bookingSnapshot.child("address").value?.toString() ?: "",
                                    date = bookingSnapshot.child("date").value?.toString() ?: "",
                                    timeSlot = bookingSnapshot.child("timeSlot").value?.toString() ?: "",
                                    comment = bookingSnapshot.child("comment").value?.toString() ?: "",
                                    status = status,
                                    price = bookingSnapshot.child("price").value?.toString() ?: "0",
                                    createdAt = bookingSnapshot.child("createdAt").value?.toString()?.toLongOrNull() ?: 0
                                )
                                bookingsList.add(booking)
                            }
                        }

                        bookingsList.sortByDescending { it.createdAt }
                        adapter.updateList(bookingsList)

                        if (bookingsList.isEmpty()) {
                            tvNoBookings.visibility = View.VISIBLE
                            recyclerView.visibility = View.GONE
                            tvNoBookings.text = "No pending bookings"
                        } else {
                            tvNoBookings.visibility = View.GONE
                            recyclerView.visibility = View.VISIBLE
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "Error parsing bookings", e)
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    progressBar.visibility = View.GONE
                    tvNoBookings.visibility = View.VISIBLE
                    tvNoBookings.text = "Error: ${error.message}"
                    Log.e(TAG, "Database error: ${error.message}")
                }
            })
    }

    private fun updateBookingStatus(booking: Booking, newStatus: String) {
        database.child("Bookings").child(booking.id).child("status").setValue(newStatus)
            .addOnSuccessListener {
                Toast.makeText(this, "Status updated to $newStatus", Toast.LENGTH_SHORT).show()
            }
    }
}