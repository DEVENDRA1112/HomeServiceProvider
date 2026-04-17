package com.example.project_hm

import android.content.Context
import android.content.SharedPreferences
import com.google.firebase.auth.FirebaseAuth

class SessionManager(private val context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("UserPref", Context.MODE_PRIVATE)

    fun saveUser(user: User) {
        prefs.edit().apply {
            putString("uid", user.uid)
            putString("name", user.name)
            putString("email", user.email)
            putString("phone", user.phone)
            putString("address", user.address)
            putString("role", user.role)
            putString("gender", user.gender)
            putString("serviceTime", user.serviceTime)
            putString("serviceCategory", user.serviceCategory) // Add this
            putString("bio", user.bio)
            putLong("createdAt", user.createdAt)
            putBoolean("isActive", user.isActive)
            apply()
        }
    }


    /**
     * FIXED: Now cross-checks BOTH SharedPreferences AND FirebaseAuth.currentUser.
     * If Firebase has no current user but SharedPrefs still has stale data, we clear
     * the stale session and return false. This prevents the "logged out but still
     * treated as logged in" bug.
     */
    fun isLoggedIn(): Boolean {
        val firebaseUser = FirebaseAuth.getInstance().currentUser
        val storedUid = prefs.getString("uid", null)

        return if (firebaseUser != null && storedUid != null) {
            // Both Firebase and SharedPrefs agree — user is logged in
            true
        } else {
            // Mismatch — clear stale SharedPrefs to avoid zombie sessions
            if (storedUid != null) {
                clearSession()
            }
            false
        }
    }

    fun getRole(): String {
        return prefs.getString("role", "customer") ?: "customer"
    }

    fun getUser(): User? {
        val uid = prefs.getString("uid", null) ?: return null
        return User(
            uid = uid,
            name = prefs.getString("name", "") ?: "",
            email = prefs.getString("email", "") ?: "",
            phone = prefs.getString("phone", "") ?: "",
            address = prefs.getString("address", "") ?: "",
            role = prefs.getString("role", "customer") ?: "customer",
            gender = prefs.getString("gender", "Not Specified") ?: "Not Specified",
            serviceTime = prefs.getString("serviceTime", "Any Time") ?: "Any Time",
            serviceCategory = prefs.getString("serviceCategory", "") ?: "", // Add this
            bio = prefs.getString("bio", "") ?: "",
            createdAt = prefs.getLong("createdAt", System.currentTimeMillis()),
            isActive = prefs.getBoolean("isActive", true)
        )
    }

    fun clearSession() {
        prefs.edit().clear().apply()
    }
}