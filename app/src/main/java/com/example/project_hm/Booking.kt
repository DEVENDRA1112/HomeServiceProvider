package com.example.project_hm

data class Booking(
    val id: String = "",
    val userID: String = "",           // Note: matches database field
    val username: String = "Customer",  // Note: matches database field
    val providerId: String = "",
    val providerName: String = "Service Provider",
    val serviceId: String = "",
    val service: String = "",           // Note: matches database field
    val address: String = "",
    val date: String = "",
    val timeSlot: String = "",          // Note: matches database field
    val comment: String = "",           // Note: matches database field
    val status: String = "pending",
    val price: String = "0",            // Note: stored as string in your DB
    val createdAt: Long = System.currentTimeMillis()
) {
    // Helper method to get price as Double
    fun getPriceAsDouble(): Double = price.toDoubleOrNull() ?: 0.0
}