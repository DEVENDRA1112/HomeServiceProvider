package com.example.project_hm

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import com.google.firebase.FirebaseApp

class ProjectHmApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        
        // Force Light Mode to ensure backgrounds stay white as requested
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)

        if (FirebaseApp.getApps(this).isEmpty()) {
            FirebaseApp.initializeApp(this)
        }
    }
}
