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

class ProviderBookingsActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var tvNoBookings: TextView
    private lateinit var navHome: LinearLayout
    private lateinit var navProfile: LinearLayout

    private lateinit var database: DatabaseReference
    private lateinit var auth: FirebaseAuth
    private val bookingsList = mutableListOf<Booking>()
    private lateinit var adapter: BookingAdapter

    private val TAG = "ProviderHistory"
    private val DB_URL = "https://homeservice-eeee3-default-rtdb.firebaseio.com"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_provider_bookings)

        auth = FirebaseAuth.getInstance()
        // Use the explicit URL to ensure connection stability
        database = FirebaseDatabase.getInstance(DB_URL).reference

        initViews()
        setupBottomNav()
        setupRecyclerView()
        loadBookings()
    }

    private fun initViews() {
        recyclerView = findViewById(R.id.recyclerView)
        progressBar = findViewById(R.id.progressBar)
        tvNoBookings = findViewById(R.id.tvNoBookings)
        navHome = findViewById(R.id.navHome)
        navProfile = findViewById(R.id.navProfile)
    }

    private fun setupBottomNav() {
        navHome.setOnClickListener {
            startActivity(Intent(this, ProviderHomeActivity::class.java))
            finish()
        }

        navProfile.setOnClickListener {
            startActivity(Intent(this, ProviderProfileActivity::class.java))
            finish()
        }
    }

    private fun setupRecyclerView() {
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = BookingAdapter(bookingsList, false) { booking, action ->
            if (action == "complete") updateBookingStatus(booking, "completed")
        }
        recyclerView.adapter = adapter
    }

    private fun loadBookings() {
        val providerId = auth.currentUser?.uid ?: return
        progressBar.visibility = View.VISIBLE
        tvNoBookings.visibility = View.GONE

        database.child("Bookings")
            .orderByChild("providerId")
            .equalTo(providerId)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    progressBar.visibility = View.GONE
                    bookingsList.clear()

                    if (!snapshot.exists()) {
                        tvNoBookings.visibility = View.VISIBLE
                        tvNoBookings.text = "No history found"
                        return
                    }

                    for (bookingSnapshot in snapshot.children) {
                        val status = bookingSnapshot.child("status").value?.toString() ?: ""
                        if (status == "completed" || status == "cancelled") {
                            val booking = Booking(
                                id = bookingSnapshot.key ?: "",
                                service = bookingSnapshot.child("service").value?.toString() ?: "",
                                username = bookingSnapshot.child("username").value?.toString() ?: "Customer",
                                address = bookingSnapshot.child("address").value?.toString() ?: "",
                                date = bookingSnapshot.child("date").value?.toString() ?: "",
                                timeSlot = bookingSnapshot.child("timeSlot").value?.toString() ?: "",
                                status = status,
                                price = bookingSnapshot.child("price").value?.toString() ?: "0"
                            )
                            bookingsList.add(booking)
                        }
                    }
                    adapter.updateList(bookingsList)
                    tvNoBookings.visibility = if (bookingsList.isEmpty()) View.VISIBLE else View.GONE
                }

                override fun onCancelled(error: DatabaseError) {
                    progressBar.visibility = View.GONE
                    Log.e(TAG, "DB Error: ${error.message}")
                }
            })
    }

    private fun updateBookingStatus(booking: Booking, newStatus: String) {
        database.child("Bookings").child(booking.id).child("status").setValue(newStatus)
    }
}