package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(tableName = "vm_profiles")
@Serializable
data class VMProfile(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val androidVersion: String = "Android 14",
    val googleServices: String = "Google Play",
    
    // Identity
    val manufacturer: String = "Google",
    val brand: String = "google",
    val device: String = "husky",
    val model: String = "Pixel 8 Pro",
    val hardware: String = "tensor",
    val serial: String = "1234567890ABCDEF",
    val buildNumber: String = "UD1A.230803.041",
    
    // Anti-Detection
    val hideRoot: Boolean = true,
    val hideEmulator: Boolean = true,
    
    // Status
    val isRunning: Boolean = false,
    
    // Other fake config flags for UI
    val gpsSimulation: Boolean = false,
    val sensorSimulation: Boolean = false,
    val batterySimulation: Boolean = false,
    val networkSimulation: Boolean = false
)
