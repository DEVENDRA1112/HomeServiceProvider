package com.example.project_hm

data class Service(
    val id: String = "",
    val providerId: String = "",
    val providerName: String = "",
    val category: String = "",
    val serviceName: String = "",
    val description: String = "",
    val price: Double = 0.0,
    val duration: String = "",
    val available: Boolean = true,
    val rating: Double = 0.0,
    val totalReviews: Int = 0,
    val serviceId: String = "",
    val stability: Int = 0,
    val createdAt: Long = System.currentTimeMillis()  // Make sure this line exists
) {
    fun getDisplayName(): String = serviceName
    fun getFormattedPrice(): String = "₹$price"
}