package com.mybandhealth.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    // ---- Users ----
    @Insert suspend fun insertUser(user: User): Long
    @Update suspend fun updateUser(user: User)
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1") suspend fun findByEmail(email: String): User?
    @Query("SELECT * FROM users WHERE id = :id LIMIT 1") suspend fun userById(id: Long): User?
    @Query("SELECT COUNT(*) FROM users") suspend fun userCount(): Int
    @Query("SELECT * FROM users") fun allUsers(): Flow<List<User>>
    @Query("SELECT * FROM users WHERE role = :role ORDER BY fullName") fun providers(role: String): Flow<List<User>>

    // ---- Band ----
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertBand(band: Band): Long
    @Query("SELECT * FROM band WHERE memberId = :memberId LIMIT 1") fun band(memberId: Long): Flow<Band?>
    @Query("SELECT * FROM band WHERE memberId = :memberId LIMIT 1") suspend fun bandOnce(memberId: Long): Band?

    // ---- Health data & alert ----
    @Insert suspend fun insertHealth(data: HealthData): Long
    @Query("SELECT * FROM health_data WHERE memberId = :memberId ORDER BY recordedAt DESC, id DESC LIMIT 30")
    fun healthData(memberId: Long): Flow<List<HealthData>>
    @Query("SELECT * FROM health_data WHERE memberId = :memberId ORDER BY recordedAt DESC, id DESC LIMIT :n")
    suspend fun lastHealth(memberId: Long, n: Int): List<HealthData>

    @Insert suspend fun insertAlert(alert: IllnessAlert): Long
    @Query("SELECT * FROM illness_alert WHERE memberId = :memberId ORDER BY createdAt DESC")
    fun alerts(memberId: Long): Flow<List<IllnessAlert>>
    @Query("SELECT * FROM illness_alert WHERE memberId = :memberId ORDER BY createdAt DESC LIMIT 1")
    suspend fun lastAlert(memberId: Long): IllnessAlert?

    // ---- Plan ----
    @Insert suspend fun insertPlan(plan: PersonalizedPlan): Long
    @Query("SELECT * FROM personalized_plan WHERE memberId = :memberId ORDER BY createdAt DESC")
    fun plans(memberId: Long): Flow<List<PersonalizedPlan>>

    // ---- Subscription ----
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertSubscription(sub: Subscription): Long
    @Query("SELECT * FROM subscription WHERE memberId = :memberId ORDER BY endDate DESC LIMIT 1")
    fun subscription(memberId: Long): Flow<Subscription?>
    @Query("SELECT * FROM subscription WHERE memberId = :memberId ORDER BY endDate DESC LIMIT 1")
    suspend fun subscriptionOnce(memberId: Long): Subscription?

    // ---- Consultation ----
    @Insert suspend fun insertConsultation(c: Consultation): Long
    @Update suspend fun updateConsultation(c: Consultation)
    @Query("SELECT * FROM consultations WHERE id = :id LIMIT 1") suspend fun consultationById(id: Long): Consultation?
    @Query("SELECT * FROM consultations WHERE memberId = :memberId ORDER BY id DESC")
    fun consultationsForMember(memberId: Long): Flow<List<Consultation>>
    @Query("SELECT * FROM consultations WHERE providerId = :providerId ORDER BY id DESC")
    fun consultationsForProvider(providerId: Long): Flow<List<Consultation>>
    @Query("SELECT COUNT(*) FROM consultations WHERE providerId = :providerId AND consultDate = :date AND consultTime = :time AND status != 'Completed'")
    suspend fun slotTaken(providerId: Long, date: String, time: String): Int

    // ---- Resep ----
    @Insert suspend fun insertResep(r: Resep): Long
    @Query("SELECT * FROM resep ORDER BY id DESC") fun allReseps(): Flow<List<Resep>>
}
