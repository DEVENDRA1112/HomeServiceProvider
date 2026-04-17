package com.example.project_hm

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar

class BookServiceActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_book_service)

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        toolbar.title = "Book Service"
        toolbar.setNavigationOnClickListener { finish() }

        // Get data from intent
        val serviceName = intent.getStringExtra("serviceName") ?: ""
        val providerName = intent.getStringExtra("providerName") ?: ""
        val price = intent.getDoubleExtra("price", 0.0)
        val duration = intent.getStringExtra("duration") ?: ""
        val description = intent.getStringExtra("description") ?: ""

        // Display service details
        findViewById<TextView>(R.id.tvServiceName).text = serviceName
        findViewById<TextView>(R.id.tvProviderName).text = "Provider: $providerName"
        findViewById<TextView>(R.id.tvPrice).text = "Price: $$price"
        findViewById<TextView>(R.id.tvDuration).text = "Duration: $duration"
        findViewById<TextView>(R.id.tvDescription).text = description

        // Book button
        findViewById<Button>(R.id.btnConfirmBooking).setOnClickListener {
            Toast.makeText(this, "Booking confirmed for $serviceName", Toast.LENGTH_LONG).show()
            finish()
        }
    }

    override fun onOptionsItemSelected(item: android.view.MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            finish()
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}