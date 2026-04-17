package com.example.project_hm

data class ProviderModel(
    var uid: String? = null,
    var name: String = "",
    var service: String = "",
    var price: Double = 0.0,
    var phone: String = "",
    var email: String = "",
    var description: String = "",
    var address: String = "",
    var bio: String = "",
    var rating: Double = 0.0,
    var totalReviews: Int = 0
)