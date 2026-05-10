package com.example.gandhasiri

import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class LegalGuideActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_legal_guide)

        // Find the back button we added in the XML
        val btnBack = findViewById<Button>(R.id.btnBackToDashboard)
        btnBack.setOnClickListener {
            finish() // This closes the guide and returns to the Dashboard
        }
    }
}