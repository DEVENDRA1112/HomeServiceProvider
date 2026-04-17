package com.example.project_hm

import android.os.Bundle

class ElectricianActivity : BaseCategoryActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        intent.putExtra("category", "Electrician")
        super.onCreate(savedInstanceState)
    }
}