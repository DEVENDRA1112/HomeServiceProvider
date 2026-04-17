package com.example.project_hm

import android.os.Bundle

class CarpenterActivity : BaseCategoryActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        intent.putExtra("category", "Carpenter")
        super.onCreate(savedInstanceState)
    }
}