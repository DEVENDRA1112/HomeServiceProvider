package com.example.project_hm

import android.os.Bundle

class MechanicActivity : BaseCategoryActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        intent.putExtra("category", "Mechanic")
        super.onCreate(savedInstanceState)
    }
}