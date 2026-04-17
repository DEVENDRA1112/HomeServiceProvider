package com.example.project_hm

import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore

class SimpleFirestoreTest : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var tvOutput: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val mainLayout = LinearLayout(this)
        mainLayout.orientation = LinearLayout.VERTICAL
        mainLayout.setPadding(20, 20, 20, 20)

        val title = TextView(this)
        title.text = "🔍 FIRESTORE FIELD DETECTOR"
        title.textSize = 20f
        title.setPadding(0, 0, 0, 20)
        mainLayout.addView(title)

        val btnTest = Button(this)
        btnTest.text = "SHOW ALL FIRESTORE FIELDS"
        btnTest.setOnClickListener { showFirestoreFields() }
        mainLayout.addView(btnTest)

        val scrollView = ScrollView(this)
        tvOutput = TextView(this)
        tvOutput.text = "Click button to see field names..."
        tvOutput.textSize = 14f
        tvOutput.setPadding(10, 10, 10, 10)
        tvOutput.setBackgroundColor(0xFFE0E0E0.toInt())
        scrollView.addView(tvOutput)
        mainLayout.addView(scrollView)

        setContentView(mainLayout)
        db = FirebaseFirestore.getInstance()
    }

    private fun showFirestoreFields() {
        tvOutput.text = "Loading...\n"

        db.collection("services")
            .limit(1)
            .get()
            .addOnSuccessListener { documents ->
                if (documents.isEmpty) {
                    appendText("❌ No services found in Firestore!")
                    appendText("\nPlease add a service first from provider app.")
                } else {
                    appendText("✅ FOUND SERVICE DATA!\n")
                    appendText("==========================")

                    for (document in documents) {
                        appendText("\nDocument ID: ${document.id}")
                        appendText("\nALL FIELDS IN YOUR FIRESTORE:")

                        val data = document.data
                        for ((key, value) in data) {
                            appendText("   📌 '$key' = $value")
                        }

                        appendText("\n==========================")
                        appendText("\n🎯 COPY THESE EXACT FIELD NAMES:")
                        appendText("\nUse these in your code:")
                        appendText("\n")

                        // Generate code suggestions
                        data.keys.forEach { fieldName ->
                            if (fieldName.contains("categor", ignoreCase = true)) {
                                appendText("category field: \"$fieldName\"")
                            }
                            if (fieldName.contains("name", ignoreCase = true) && !fieldName.contains("service", ignoreCase = true)) {
                                appendText("providerName field: \"$fieldName\"")
                            }
                            if (fieldName.contains("service", ignoreCase = true) && fieldName.contains("name", ignoreCase = true)) {
                                appendText("serviceName field: \"$fieldName\"")
                            }
                            if (fieldName.contains("price", ignoreCase = true) || fieldName.contains("cost", ignoreCase = true)) {
                                appendText("price field: \"$fieldName\"")
                            }
                        }
                    }
                }
            }
            .addOnFailureListener { e ->
                appendText("❌ ERROR: ${e.message}")
            }
    }

    private fun appendText(text: String) {
        tvOutput.text = tvOutput.text.toString() + "\n" + text
    }
}