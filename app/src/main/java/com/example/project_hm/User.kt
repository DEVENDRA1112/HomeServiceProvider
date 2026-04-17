package com.example.project_hm

data class User(
    var uid: String = "",
    var name: String = "",
    var email: String = "",
    var phone: String = "",
    var address: String = "",
    var gender: String = "Not Specified",
    var serviceTime: String = "Any Time",
    var bio: String = "",
    var role: String = "customer",
    var serviceCategory: String = "",
    var createdAt: Long = System.currentTimeMillis(),
    var isActive: Boolean = true
)