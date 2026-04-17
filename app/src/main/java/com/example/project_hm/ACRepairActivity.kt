package com.example.project_hm

import android.os.Bundle

class ACRepairActivity : BaseCategoryActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Pass the category name to the base activity
        intent.putExtra("category", "AC Repair")
        super.onCreate(savedInstanceState)
    }
}