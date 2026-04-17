package com.example.project_hm

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import java.util.Calendar
import java.util.Locale

class BookingActivity : AppCompatActivity() {

    private var selectedTime: String? = null
    private lateinit var auth: FirebaseAuth
    private lateinit var slots: List<Button>

    private val DB_URL = "https://homeservice-eeee3-default-rtdb.firebaseio.com"
    private val TAG = "BookingActivity"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_booking)

        auth = FirebaseAuth.getInstance()

        val tvCleanerName = findViewById<TextView>(R.id.tvCleanerName)
        val dateField     = findViewById<EditText>(R.id.dateField)
        val btnBack       = findViewById<ImageView>(R.id.btnBack)
        val btnConfirm    = findViewById<Button>(R.id.btnConfirm)
        val etComment     = findViewById<EditText>(R.id.etComment)

        val slot1 = findViewById<Button>(R.id.slot1)
        val slot2 = findViewById<Button>(R.id.slot2)
        val slot3 = findViewById<Button>(R.id.slot3)
        val slot4 = findViewById<Button>(R.id.slot4)
        slots = listOf(slot1, slot2, slot3, slot4)

        // Receive from previous screen
        val providerName  = intent.getStringExtra("providerName") ?: "Service Provider"
        val providerUid   = intent.getStringExtra("providerId")   ?: ""
        val serviceId     = intent.getStringExtra("serviceId")    ?: ""
        val serviceName   = intent.getStringExtra("serviceName")  ?: "Service"
        val servicePrice  = intent.getDoubleExtra("price", 0.0)

        tvCleanerName.text = providerName

        btnBack.setOnClickListener { finish() }

        // Date picker
        dateField.setOnClickListener {
            val calendar = Calendar.getInstance()
            DatePickerDialog(
                this,
                { _, year, month, day ->
                    val date = String.format(Locale.getDefault(), "%02d/%02d/%04d", day, month + 1, year)
                    dateField.setText(date)
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        // Time slot selection
        slots.forEach { slot ->
            slot.setOnClickListener {
                slots.forEach {
                    it.setBackgroundResource(R.drawable.time_slot_unselected)
                    it.setTextColor(resources.getColor(android.R.color.black, null))
                }
                slot.setBackgroundResource(R.drawable.time_slot_selected)
                slot.setTextColor(resources.getColor(android.R.color.white, null))
                selectedTime = slot.text.toString()
            }
        }

        btnConfirm.setOnClickListener {
            val date    = dateField.text.toString()
            val comment = etComment.text.toString().trim()

            if (date.isEmpty()) {
                Toast.makeText(this, "Please select a date", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (selectedTime == null) {
                Toast.makeText(this, "Please select a time slot", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            saveBooking(providerName, providerUid, serviceId, serviceName, servicePrice, date, comment)
        }
    }

    private fun saveBooking(
        providerName : String,
        providerUid  : String,
        serviceId    : String,
        serviceName  : String,
        price        : Double,
        date         : String,
        comment      : String
    ) {
        val userId = auth.currentUser?.uid ?: run {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show()
            return
        }

        val database = FirebaseDatabase.getInstance(DB_URL)
        val userRef = database.getReference("Users").child(userId)

        btnConfirmEnabled(false)

        userRef.get().addOnSuccessListener { snapshot ->
            val userName = snapshot.child("name").value?.toString() ?: "Customer"
            val userAddress = snapshot.child("address").value?.toString() ?: "Address not provided"

            val bookingRef = database.getReference("Bookings").push()
            val bookingId = bookingRef.key ?: ""

            // Create booking with EXACT field names matching your database structure
            val booking = mapOf(
                "id"           to bookingId,
                "userID"       to userId,
                "username"     to userName,
                "address"      to userAddress,
                "providerId"   to providerUid,
                "providerName" to providerName,
                "serviceId"    to serviceId,
                "service"      to serviceName,
                "date"         to date,
                "timeSlot"     to selectedTime!!,
                "comment"      to comment,
                "status"       to "pending",
                "price"        to price.toString(),
                "createdAt"    to System.currentTimeMillis()
            )

            bookingRef.setValue(booking)
                .addOnSuccessListener {
                    Toast.makeText(this, "Booking request sent!", Toast.LENGTH_LONG).show()
                    val intent = Intent(this, BookingConfirmActivity::class.java).apply {
                        putExtra("providerName", providerName)
                        putExtra("service",      serviceName)
                        putExtra("date",         date)
                        putExtra("time",         selectedTime)
                    }
                    startActivity(intent)
                    finish()
                }
                .addOnFailureListener { e ->
                    btnConfirmEnabled(true)
                    Toast.makeText(this, "Failed: ${e.message}", Toast.LENGTH_SHORT).show()
                    Log.e(TAG, "Booking save failed", e)
                }

        }.addOnFailureListener { e ->
            btnConfirmEnabled(true)
            Toast.makeText(this, "Could not fetch user info", Toast.LENGTH_SHORT).show()
            Log.e(TAG, "User fetch failed", e)
        }
    }

    private fun btnConfirmEnabled(enabled: Boolean) {
        val btn = findViewById<Button>(R.id.btnConfirm)
        btn.isEnabled = enabled
        btn.text = if (enabled) "Confirm Booking" else "Processing..."
    }
}