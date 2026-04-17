package com.example.project_hm

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore

class FirestoreDebugActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var tvDebugOutput: TextView
    private lateinit var btnCheckData: Button
    private lateinit var btnCheckCleaner: Button
    private lateinit var btnCheckRules: Button
    private lateinit var progressLayout: LinearLayout
    private val TAG = "FirestoreDebug"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Create a simple layout programmatically
        val mainLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 16, 16, 16)
        }

        // Title
        TextView(this).apply {
            text = "Firestore Debug Tool"
            textSize = 24f
            setPadding(0, 0, 0, 20)
            mainLayout.addView(this)
        }

        // Buttons Layout
        val buttonLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, 0, 0, 20)
        }

        // Check All Data Button
        btnCheckData = Button(this).apply {
            text = "Check All Services"
            setOnClickListener { checkAllServices() }
            buttonLayout.addView(this)
        }

        // Check Cleaner Button
        btnCheckCleaner = Button(this).apply {
            text = "Check Cleaner"
            setOnClickListener { checkCleanerServices() }
            buttonLayout.addView(this)
        }

        mainLayout.addView(buttonLayout)

        // Check Rules Button
        btnCheckRules = Button(this).apply {
            text = "Check Firestore Rules"
            setOnClickListener { checkFirestoreRules() }
            mainLayout.addView(this)
        }

        // Progress indicator
        progressLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            visibility = android.view.View.GONE
            setPadding(0, 20, 0, 20)

            val progressText = TextView(context).apply {
                text = "Loading... "
            }
            addView(progressText)
        }
        mainLayout.addView(progressLayout)

        // ScrollView for output
        val scrollView = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
        }

        // Output TextView
        tvDebugOutput = TextView(this).apply {
            textSize = 14f
            setPadding(10, 10, 10, 10)
            setBackgroundColor(0xFFF0F0F0.toInt())
        }

        scrollView.addView(tvDebugOutput)
        mainLayout.addView(scrollView)

        setContentView(mainLayout)

        // Initialize Firebase
        db = FirebaseFirestore.getInstance()

        // Initial check
        appendToOutput("Firestore Debug Tool Started")
        appendToOutput("-----------------------------")
    }

    private fun checkAllServices() {
        appendToOutput("\n📊 CHECKING ALL SERVICES...")
        showProgress(true)

        db.collection("services")
            .get()
            .addOnSuccessListener { documents ->
                showProgress(false)
                appendToOutput("✅ Query Successful!")
                appendToOutput("📁 Total documents found: ${documents.size()}")
                appendToOutput("-----------------------------")

                if (documents.isEmpty()) {
                    appendToOutput("❌ NO SERVICES FOUND in 'services' collection")
                    appendToOutput("\nPossible issues:")
                    appendToOutput("1. Collection name might be wrong")
                    appendToOutput("2. No data in Firestore")
                    appendToOutput("3. Firestore rules blocking read")
                } else {
                    var index = 1
                    for (document in documents) {
                        appendToOutput("\n--- SERVICE #$index ---")
                        appendToOutput("📄 Document ID: ${document.id}")

                        // Show all fields in the document
                        val data = document.data
                        for ((key, value) in data) {
                            appendToOutput("   $key: $value")
                        }

                        // Specifically check required fields
                        appendToOutput("\n   🔍 Required Fields Check:")
                        checkField(document, "category", "string")
                        checkField(document, "providerName", "string")
                        checkField(document, "serviceName", "string")
                        checkField(document, "price", "number")
                        checkField(document, "isAvailable", "boolean")

                        index++
                    }
                }
                appendToOutput("\n=============================")
            }
            .addOnFailureListener { exception ->
                showProgress(false)
                appendToOutput("❌ ERROR: ${exception.message}")
                appendToOutput("\n📝 Error Details:")
                appendToOutput(exception.toString())

                if (exception.message?.contains("PERMISSION_DENIED") == true) {
                    appendToOutput("\n🔴 FIRESTORE RULES BLOCKING ACCESS!")
                    appendToOutput("Go to Firebase Console → Firestore Database → Rules")
                    appendToOutput("Set rules to: allow read, write: if true;")
                }
            }
    }

    private fun checkCleanerServices() {
        appendToOutput("\n🧹 CHECKING CLEANER SERVICES...")
        showProgress(true)

        db.collection("services")
            .whereEqualTo("category", "Cleaner")
            .whereEqualTo("isAvailable", true)
            .get()
            .addOnSuccessListener { documents ->
                showProgress(false)
                appendToOutput("✅ Cleaner Query Successful!")
                appendToOutput("🧹 Cleaner services found: ${documents.size()}")
                appendToOutput("-----------------------------")

                if (documents.isEmpty()) {
                    appendToOutput("❌ NO CLEANER SERVICES FOUND")
                    appendToOutput("\nPossible issues:")
                    appendToOutput("1. No services with category='Cleaner'")
                    appendToOutput("2. Services exist but isAvailable=false")
                    appendToOutput("3. Category field name might be wrong (case sensitive)")
                } else {
                    var index = 1
                    for (document in documents) {
                        appendToOutput("\n--- CLEANER SERVICE #$index ---")
                        appendToOutput("Service: ${document.getString("serviceName")}")
                        appendToOutput("Provider: ${document.getString("providerName")}")
                        appendToOutput("Price: ${document.getDouble("price")}")
                        appendToOutput("Available: ${document.getBoolean("isAvailable")}")
                        index++
                    }
                }
            }
            .addOnFailureListener { exception ->
                showProgress(false)
                appendToOutput("❌ ERROR: ${exception.message}")
            }
    }

    private fun checkFirestoreRules() {
        appendToOutput("\n🔐 CHECKING FIRESTORE RULES...")
        showProgress(true)

        // Try to write a test document to check rules
        val testData = hashMapOf(
            "test" to "This is a test",
            "timestamp" to System.currentTimeMillis()
        )

        db.collection("rules_test")
            .add(testData)
            .addOnSuccessListener {
                showProgress(false)
                appendToOutput("✅ WRITE ACCESS: Allowed")
                appendToOutput("✅ READ ACCESS: Allowed (implied)")
                appendToOutput("\nYour Firestore rules allow read/write!")

                // Clean up test document
                it.delete()
            }
            .addOnFailureListener { exception ->
                showProgress(false)
                appendToOutput("❌ WRITE ACCESS: Denied")
                appendToOutput("Error: ${exception.message}")
                appendToOutput("\n🔴 FIRESTORE RULES ARE BLOCKING WRITES!")
                appendToOutput("\nTo fix, go to Firebase Console:")
                appendToOutput("1. Open your project")
                appendToOutput("2. Go to Firestore Database")
                appendToOutput("3. Click 'Rules' tab")
                appendToOutput("4. Replace with:")
                appendToOutput("\nrules_version = '2';")
                appendToOutput("service cloud.firestore {")
                appendToOutput("  match /databases/{database}/documents {")
                appendToOutput("    match /{document=**} {")
                appendToOutput("      allow read, write: if true;")
                appendToOutput("    }")
                appendToOutput("  }")
                appendToOutput("}")
            }
    }

    private fun checkField(document: com.google.firebase.firestore.DocumentSnapshot, fieldName: String, expectedType: String) {
        val value = document.get(fieldName)
        val status = when {
            value == null -> "❌ MISSING"
            expectedType == "string" && value is String -> "✅ OK (String)"
            expectedType == "number" && value is Number -> "✅ OK (Number)"
            expectedType == "boolean" && value is Boolean -> "✅ OK (Boolean)"
            else -> "⚠️ WRONG TYPE (found ${value.javaClass.simpleName})"
        }
        appendToOutput("      $fieldName: $status")
    }

    private fun showProgress(show: Boolean) {
        progressLayout.visibility = if (show) android.view.View.VISIBLE else android.view.View.GONE
    }

    private fun appendToOutput(text: String) {
        val currentText = tvDebugOutput.text.toString()
        tvDebugOutput.text = currentText + "\n" + text
        // Auto-scroll to bottom
        val scrollView = tvDebugOutput.parent.parent as? ScrollView
        scrollView?.post {
            scrollView.fullScroll(android.view.View.FOCUS_DOWN)
        }
        // Also log to Logcat
        Log.d(TAG, text)
    }
}