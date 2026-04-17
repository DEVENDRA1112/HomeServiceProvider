package com.example.project_hm

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        Handler(Looper.getMainLooper()).postDelayed({
            val sessionManager = SessionManager(this)

            // FIX: isLoggedIn() now cross-checks BOTH SharedPreferences AND FirebaseAuth.currentUser.
            // Before this fix, a stale SharedPrefs session (after token expiry or crash) would route
            // the user to Home without a valid Firebase session, causing all Firebase calls to fail.
            if (sessionManager.isLoggedIn()) {
                val role = sessionManager.getRole()
                val intent = if (role == "provider") {
                    Intent(this, ProviderHomeActivity::class.java)
                } else {
                    Intent(this, HomeActivity::class.java)
                }
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
            } else {
                startActivity(Intent(this, ChoiceActivity::class.java))
            }
            finish()
        }, 1500)
    }
}