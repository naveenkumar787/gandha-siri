package com.example.gandhasiri

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tree_table")
data class TreeEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val treeId: String,       // Required Unique Tree ID [cite: 41]
    val photoUri: String,     // Store tree photo [cite: 42]
    val latitude: Double,     // GPS location [cite: 42]
    val longitude: Double,    // GPS location [cite: 42]
    val girth: Float,         // Girth details [cite: 42]
    val age: Int,
    val registrationDate: Long
)