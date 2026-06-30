package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scai_config")
data class SCAIConfigEntity(
    @PrimaryKey val id: Int = 0,
    val wakeWord: String = "Hey SCAI",
    val voiceName: String = "Kore",
    
    // Mock permissions
    val overlayPermission: Boolean = true,
    val screenRecordingPermission: Boolean = true,
    val micPermission: Boolean = true,
    val locationPermission: Boolean = false,
    
    // Learned preferences
    val homeAddress: String = "123 Main St, Springfield",
    val officeAddress: String = "456 Corporate Blvd, Tech City",
    val favoriteRestaurant: String = "Gourmet Pizza Co.",
    val favoriteDeliveryApp: String = "DoorDash",
    val preferredPaymentMethod: String = "Credit Card (Visa *4321)",
    
    // Security triggers
    val privacyModeEnabled: Boolean = true,
    val paymentProtectionEnabled: Boolean = true,
    val biometricVerificationRequired: Boolean = true
)

@Entity(tableName = "scai_task_log")
data class SCAITaskLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val taskName: String,
    val inputCommand: String,
    val timestamp: Long = System.currentTimeMillis(),
    val status: String, // "COMPLETED", "HALTED_PAYMENT", "HALTED_PRIVACY", "FAILED"
    val stepsCompleted: String, // Comma or newline separated list of steps
    val securityAlerts: String = "" // Description of security interventions, e.g., "Stopped at UberEats Checkout for authorization"
)

@Entity(tableName = "scai_memory")
data class SCAIMemoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val category: String, // e.g. "Favorite App", "Favorite Contact", "Location", "Music Preference", "Daily Routine", "Website", "Transport"
    val keyName: String,
    val valueText: String
)
