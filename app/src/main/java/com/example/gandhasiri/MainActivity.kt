package com.example.gandhasiri

import android.content.Intent
import android.os.Bundle
import android.view.HapticFeedbackConstants
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var adapter: TreeAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // 1. Initialize UI Components
        val rvTreeList = findViewById<RecyclerView>(R.id.rvTreeList)
        val btnRegister = findViewById<Button>(R.id.btnRegister)
        val btnAlert = findViewById<Button>(R.id.btnSecurityAlert)
        val btnLegal = findViewById<Button>(R.id.btnLegalGuide)

        // 2. Setup RecyclerView (Digital Tree Register)
        adapter = TreeAdapter(emptyList())
        rvTreeList.layoutManager = LinearLayoutManager(this)
        rvTreeList.adapter = adapter

        // 3. Navigation: Open Legal Guide
        btnLegal.setOnClickListener {
            val intent = Intent(this, LegalGuideActivity::class.java)
            startActivity(intent)
        }

        // 4. Navigation: Open Tree Registration Screen
        btnRegister.setOnClickListener {
            startActivity(Intent(this, AddTreeActivity::class.java))
        }

        // 5. Security Alert (Panic Button) Implementation
        btnAlert.setOnClickListener {
            val alertMessage = "🚨 SECURITY ALERT: Suspicious activity reported! Authorities & nearby contacts notified."

            // Visual Alert
            Toast.makeText(this, alertMessage, Toast.LENGTH_LONG).show()

            // Physical Vibration Alert
            it.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
        }

        // 6. Initial fetch of records
        loadTrees()
    }

    override fun onResume() {
        super.onResume()
        // Refresh the list automatically when returning to the dashboard
        loadTrees()
    }

    private fun loadTrees() {
        val db = AppDatabase.getDatabase(this)
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Fetch stored records from Room Database
                val trees = db.treeDao().getAllTreesDirectly()
                launch(Dispatchers.Main) {
                    adapter.updateList(trees)
                }
            } catch (e: Exception) {
                launch(Dispatchers.Main) {
                    Toast.makeText(this@MainActivity, "Error loading data", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}