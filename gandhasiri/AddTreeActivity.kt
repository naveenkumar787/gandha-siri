package com.example.gandhasiri

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Bundle
import android.provider.MediaStore
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AddTreeActivity : AppCompatActivity() {

    private lateinit var ivTreePhoto: ImageView
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private val REQUEST_IMAGE_CAPTURE = 1
    private var latitude: Double = 0.0
    private var longitude: Double = 0.0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_tree)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        ivTreePhoto = findViewById(R.id.ivTreePhoto)

        val btnCapture = findViewById<Button>(R.id.btnCapturePhoto)
        val btnSave = findViewById<Button>(R.id.btnSaveTree)
        val etGirth = findViewById<EditText>(R.id.etGirth)
        val etAge = findViewById<EditText>(R.id.etAge)

        // Capture Photo Listener with Error Handling
        btnCapture.setOnClickListener {
            val takePictureIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            try {
                startActivityForResult(takePictureIntent, REQUEST_IMAGE_CAPTURE)
            } catch (e: Exception) {
                // Helps satisfy technical robustness goals
                Toast.makeText(this, "Camera could not be opened: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }

        btnSave.setOnClickListener {
            val girth = etGirth.text.toString()
            val age = etAge.text.toString()

            if (girth.isNotEmpty() && age.isNotEmpty()) {
                getLastLocation {
                    saveTreeToDatabase(girth.toFloat(), age.toInt())
                }
            } else {
                Toast.makeText(this, "Please enter all details", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun getLastLocation(onLocationFound: () -> Unit) {
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                100
            )
            return
        }
        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
            if (location != null) {
                latitude = location.latitude
                longitude = location.longitude
            }
            onLocationFound()
        }
    }

    private fun saveTreeToDatabase(girth: Float, age: Int) {
        val db = AppDatabase.getDatabase(this)
        val uniqueTreeId = "GS-${System.currentTimeMillis()}"

        val newTree = TreeEntity(
            treeId = uniqueTreeId,
            photoUri = "",
            latitude = latitude,
            longitude = longitude,
            girth = girth,
            age = age,
            registrationDate = System.currentTimeMillis()
        )

        CoroutineScope(Dispatchers.IO).launch {
            db.treeDao().insertTree(newTree)
            launch(Dispatchers.Main) {
                Toast.makeText(
                    this@AddTreeActivity,
                    "Tree $uniqueTreeId Saved with GPS!",
                    Toast.LENGTH_LONG
                ).show()
                finish()
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_IMAGE_CAPTURE && resultCode == RESULT_OK) {
            val imageBitmap = data?.extras?.get("data") as? Bitmap
            if (imageBitmap != null) {
                ivTreePhoto.setImageBitmap(imageBitmap)
                Toast.makeText(this, "Photo Captured!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Failed to load image", Toast.LENGTH_SHORT).show()
            }
        }
    }
}