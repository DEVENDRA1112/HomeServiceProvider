package com.example.project_hm

import android.os.Bundle

class PlumberActivity : BaseCategoryActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        intent.putExtra("category", "Plumber")
        super.onCreate(savedInstanceState)
    }
}