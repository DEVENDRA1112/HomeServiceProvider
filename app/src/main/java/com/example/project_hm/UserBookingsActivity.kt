package com.example.project_hm

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class UserBookingsActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var tvNoBookings: TextView
    private lateinit var adapter: BookingAdapter
    private val bookingsList = mutableListOf<Booking>()
    private lateinit var database: DatabaseReference
    private lateinit var auth: FirebaseAuth
    
    private lateinit var btnBack: ImageView
    private lateinit var navHome: LinearLayout
    private lateinit var navProfile: LinearLayout

    private val DB_URL = "https://homeservice-eeee3-default-rtdb.firebaseio.com"
    private val TAG = "UserBookingsActivity"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_bookings)

        auth = FirebaseAuth.getInstance()
        // Use default reference to avoid explicit URL mismatches if rules are not set
        database = FirebaseDatabase.getInstance().reference

        initViews()
        setupClickListeners()
        setupRecyclerView()
        loadUserBookings()
    }

    private fun initViews() {
        recyclerView = findViewById(R.id.recyclerView)
        progressBar = findViewById(R.id.progressBar)
        tvNoBookings = findViewById(R.id.tvNoBookings)
        btnBack = findViewById(R.id.btnBack)
        navHome = findViewById(R.id.navHome)
        navProfile = findViewById(R.id.navProfile)
    }

    private fun setupClickListeners() {
        btnBack.setOnClickListener {
            finish()
        }

        navHome.setOnClickListener {
            val intent = Intent(this, HomeActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            finish()
        }

        navProfile.setOnClickListener {
            val intent = Intent(this, UserProfileActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            finish()
        }
    }

    private fun setupRecyclerView() {
        recyclerView.layoutManager = LinearLayoutManager(this)
        // Set isProviderSide to false for user side
        adapter = BookingAdapter(bookingsList, false) { booking, action ->
            if (action == "cancel" && booking.status.lowercase() == "pending") {
                cancelBooking(booking)
            }
        }
        recyclerView.adapter = adapter
    }

    private fun loadUserBookings() {
        val userId = auth.currentUser?.uid
        if (userId == null) {
            Log.e(TAG, "User ID is null, returning to ChoiceActivity")
            Toast.makeText(this, "Session expired. Please login again.", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, ChoiceActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
            return
        }

        progressBar.visibility = View.VISIBLE

        database.child("Bookings")
            .orderByChild("userID")
            .equalTo(userId)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    progressBar.visibility = View.GONE
                    bookingsList.clear()

                    if (snapshot.exists()) {
                        for (bookingSnapshot in snapshot.children) {
                            try {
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
                                    status = bookingSnapshot.child("status").value?.toString() ?: "pending",
                                    price = bookingSnapshot.child("price").value?.toString() ?: "0",
                                    createdAt = bookingSnapshot.child("createdAt").value?.toString()?.toLongOrNull() ?: 0
                                )
                                bookingsList.add(booking)
                            } catch (e: Exception) {
                                Log.e(TAG, "Error parsing booking: ${bookingSnapshot.key}", e)
                            }
                        }
                    }

                    bookingsList.sortByDescending { it.createdAt }
                    adapter.updateList(bookingsList)

                    if (bookingsList.isEmpty()) {
                        tvNoBookings.visibility = View.VISIBLE
                        recyclerView.visibility = View.GONE
                    } else {
                        tvNoBookings.visibility = View.GONE
                        recyclerView.visibility = View.VISIBLE
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    progressBar.visibility = View.GONE
                    Log.e(TAG, "Database error: ${error.message}")
                    Toast.makeText(this@UserBookingsActivity, "Failed to load bookings", Toast.LENGTH_SHORT).show()
                }
            })
    }

    private fun cancelBooking(booking: Booking) {
        database.child("Bookings").child(booking.id).child("status").setValue("cancelled")
            .addOnSuccessListener {
                Toast.makeText(this, "Booking cancelled", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Failed to cancel: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}