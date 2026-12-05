package com.mybandhealth.app.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

object Role {
    const val MEMBER = "MEMBER"
    const val PT = "PERSONAL_TRAINER"
    const val DOKTER = "DOKTER"
}

object ConsultType {
    const val PT = "PT"
    const val DOKTER = "DOKTER"
}

object Status {
    const val DIJADWALKAN = "Dijadwalkan"
    const val BERLANGSUNG = "Berlangsung"
    const val TERTUNDA = "Tertunda"
    const val COMPLETED = "Completed"
}

/** Satu tabel akun untuk Member, PersonalTrainer, dan Dokter (dibedakan lewat kolom role). */
@Entity(tableName = "users", indices = [Index(value = ["email"], unique = true)])
data class User(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fullName: String,
    val email: String,
    val password: String, // SHA-256
    val role: String,
    val bodyType: String = "",      // Member
    val bodyGoal: String = "",      // Member
    val licenseNumber: String = ""  // PersonalTrainer / Dokter
)

@Entity(tableName = "band")
data class Band(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val memberId: Long,
    val connectionStatus: String // Dibuat | Terhubung | Terputus
)

@Entity(tableName = "health_data")
data class HealthData(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val memberId: Long,
    val heartRate: Int,
    val caloriesBurned: Int,
    val recordedAt: Long
)

@Entity(tableName = "illness_alert")
data class IllnessAlert(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val memberId: Long,
    val possibleIllness: String,
    val durationDays: Int,
    val recommendation: String,
    val createdAt: Long
)

@Entity(tableName = "personalized_plan")
data class PersonalizedPlan(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val memberId: Long,
    val planType: String,
    val schedule: String,
    val workout: String,
    val diet: String,
    val createdAt: Long
)

@Entity(tableName = "subscription")
data class Subscription(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val memberId: Long,
    val startDate: Long,
    val endDate: Long,
    val status: String // Aktif | Kedaluwarsa
)

@Entity(tableName = "consultations")
data class Consultation(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val memberId: Long,
    val providerId: Long,           // id Personal Trainer atau Dokter
    val consultType: String,        // ConsultType
    val consultDate: String,        // yyyy-MM-dd
    val consultTime: String,        // HH:mm
    val purpose: String = "",
    val status: String = Status.DIJADWALKAN,
    // Hasil konsultasi (UC-6, Personal Trainer)
    val healthCondition: String = "",
    val progress: String = "",
    val advice: String = "",
    // Diagnosis (UC-7, Dokter)
    val diagnosis: String = "",
    val medicalAdvice: String = ""
)

@Entity(tableName = "resep")
data class Resep(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val consultationId: Long,
    val medicineName: String,
    val dose: String,
    val usageRule: String,
    val duration: String
)
