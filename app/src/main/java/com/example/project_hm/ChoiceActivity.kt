package com.example.project_hm

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class ChoiceActivity : AppCompatActivity() {

    private lateinit var btnUser: Button
    private lateinit var btnProvider: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        try {
            setContentView(R.layout.activity_choice)

            btnUser = findViewById(R.id.btnUser)
            btnProvider = findViewById(R.id.btnProvider)

            btnUser.setOnClickListener {
                startActivity(Intent(this, LoginActivity::class.java).putExtra("ROLE", "customer"))
                finish()
            }

            btnProvider.setOnClickListener {
                try {
                    val intent = Intent(this@ChoiceActivity, ProviderLoginActivity::class.java)
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
                    startActivity(intent)
                    finish()
                } catch (e: Exception) {
                    Toast.makeText(this@ChoiceActivity, "Failed opening Provider Login: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                    e.printStackTrace()
                }
            }
        } catch (e: Exception) {
            Toast.makeText(this, "Screen initialization failed: ${e.message}", Toast.LENGTH_LONG).show()
            e.printStackTrace()
        }
    }
}
