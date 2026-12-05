package com.mybandhealth.app

import android.app.Application
import android.content.Context
import android.util.Patterns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mybandhealth.app.data.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.random.Random

class AppViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = AppDatabase.get(app).dao()
    private val prefs = app.getSharedPreferences("session", Context.MODE_PRIVATE)

    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> = _user
    private val _ready = MutableStateFlow(false)
    val ready: StateFlow<Boolean> = _ready

    val allUsers: StateFlow<List<User>> =
        dao.allUsers().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val allReseps: StateFlow<List<Resep>> =
        dao.allReseps().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val day = 24L * 60 * 60 * 1000

    init {
        viewModelScope.launch {
            seed()
            val id = prefs.getLong("uid", -1)
            if (id > 0) _user.value = dao.userById(id)
            _ready.value = true
        }
    }

    // ---------------- Seed data demo ----------------
    private suspend fun seed() {
        if (dao.userCount() > 0) return
        dao.insertUser(User(fullName = "Budi Santoso", email = "budi.pt@mybandhealth.com", password = Util.hash("pt12345"), role = Role.PT, licenseNumber = "PT-0001"))
        dao.insertUser(User(fullName = "Sari Dewi", email = "sari.pt@mybandhealth.com", password = Util.hash("pt12345"), role = Role.PT, licenseNumber = "PT-0002"))
        dao.insertUser(User(fullName = "dr. Andi Wijaya", email = "andi.dokter@mybandhealth.com", password = Util.hash("dokter123"), role = Role.DOKTER, licenseNumber = "SIP-1001"))
        dao.insertUser(User(fullName = "dr. Maya Lestari", email = "maya.dokter@mybandhealth.com", password = Util.hash("dokter123"), role = Role.DOKTER, licenseNumber = "SIP-1002"))
        val mid = dao.insertUser(User(fullName = "Demo Member", email = "member@mybandhealth.com", password = Util.hash("member123"), role = Role.MEMBER, bodyType = "Mesomorph"))
        createMemberDefaults(mid)
    }

    private suspend fun createMemberDefaults(memberId: Long) {
        dao.insertBand(Band(memberId = memberId, connectionStatus = "Dibuat"))
        val now = System.currentTimeMillis()
        dao.insertSubscription(Subscription(memberId = memberId, startDate = now, endDate = now + 30 * day, status = "Aktif"))
    }

    // ---------------- Auth (UC-1) ----------------
    /** onDone(null) = sukses, selain itu pesan error. */
    fun register(name: String, email: String, pass: String, role: String, bodyType: String, license: String, onDone: (String?) -> Unit) {
        viewModelScope.launch {
            val e = email.trim().lowercase()
            when {
                name.isBlank() || e.isBlank() || pass.isBlank() -> onDone("Data tidak lengkap. Lengkapi semua field.")
                !Patterns.EMAIL_ADDRESS.matcher(e).matches() -> onDone("Format email tidak valid.")
                pass.length < 6 -> onDone("Password minimal 6 karakter.")
                role == Role.MEMBER && bodyType.isBlank() -> onDone("Pilih tipe tubuh.")
                role != Role.MEMBER && license.isBlank() -> onDone("Nomor lisensi wajib diisi.")
                dao.findByEmail(e) != null -> onDone("Email sudah terdaftar.")
                else -> {
                    val id = dao.insertUser(
                        User(fullName = name.trim(), email = e, password = Util.hash(pass), role = role,
                            bodyType = if (role == Role.MEMBER) bodyType else "",
                            licenseNumber = if (role == Role.MEMBER) "" else license.trim())
                    )
                    if (role == Role.MEMBER) createMemberDefaults(id)
                    onDone(null)
                }
            }
        }
    }

    fun login(email: String, pass: String, onDone: (String?) -> Unit) {
        viewModelScope.launch {
            val u = dao.findByEmail(email.trim().lowercase())
            if (u == null || u.password != Util.hash(pass)) {
                onDone("Email atau password salah.")
            } else {
                prefs.edit().putLong("uid", u.id).apply()
                _user.value = u
                onDone(null)
            }
        }
    }

    fun logout() {
        prefs.edit().remove("uid").apply()
        _user.value = null
    }

    // ---------------- Member: Band, data kesehatan, alert ----------------
    fun band(memberId: Long) = dao.band(memberId)
    fun healthData(memberId: Long) = dao.healthData(memberId)
    fun alerts(memberId: Long) = dao.alerts(memberId)

    fun connectBand(memberId: Long) {
        viewModelScope.launch {
            val b = dao.bandOnce(memberId) ?: Band(memberId = memberId, connectionStatus = "Dibuat")
            dao.insertBand(b.copy(connectionStatus = "Terhubung"))
        }
    }

    fun disconnectBand(memberId: Long) {
        viewModelScope.launch {
            val b = dao.bandOnce(memberId) ?: return@launch
            dao.insertBand(b.copy(connectionStatus = "Terputus"))
        }
    }

    /** syncData() + detectChange() + createIllnessAlert(). abnormal = simulasi detak jantung tinggi. */
    fun sync(memberId: Long, abnormal: Boolean, onDone: (String) -> Unit) {
        viewModelScope.launch {
            val b = dao.bandOnce(memberId)
            if (b == null || b.connectionStatus != "Terhubung") {
                onDone("Band belum terhubung. Hubungkan band terlebih dahulu.")
                return@launch
            }
            val now = System.currentTimeMillis()
            val hr = if (abnormal) Random.nextInt(105, 130) else Random.nextInt(62, 95)
            dao.insertHealth(HealthData(memberId = memberId, heartRate = hr, caloriesBurned = Random.nextInt(40, 300), recordedAt = now))

            val last = dao.lastHealth(memberId, 3)
            val changed = last.size >= 3 && last.all { it.heartRate >= 100 }
            if (changed) {
                val prev = dao.lastAlert(memberId)
                if (prev == null || now - prev.createdAt > 10 * 60 * 1000) {
                    val days = last.map { it.recordedAt / day }.distinct().size
                    dao.insertAlert(
                        IllnessAlert(
                            memberId = memberId,
                            possibleIllness = "Kemungkinan demam, infeksi, atau kelelahan berlebih (detak jantung tinggi berulang)",
                            durationDays = days,
                            recommendation = "Istirahat, perbanyak minum air putih, dan segera buat jadwal konsultasi dokter atau kunjungi rumah sakit terdekat.",
                            createdAt = now
                        )
                    )
                    onDone("Sinkronisasi selesai. Perubahan terdeteksi: peringatan kesehatan dibuat.")
                    return@launch
                }
            }
            onDone("Sinkronisasi selesai. Detak jantung $hr bpm.")
        }
    }

    // ---------------- Member: Rencana workout & diet (UC-3) ----------------
    fun plans(memberId: Long) = dao.plans(memberId)

    fun savePlan(memberId: Long, goal: String, days: Int, workout: String, diet: String, onDone: () -> Unit) {
        viewModelScope.launch {
            dao.insertPlan(PersonalizedPlan(memberId = memberId, planType = goal, schedule = "$days hari latihan / minggu",
                workout = workout, diet = diet, createdAt = System.currentTimeMillis()))
            dao.userById(memberId)?.let {
                val updated = it.copy(bodyGoal = goal)
                dao.updateUser(updated)
                if (_user.value?.id == memberId) _user.value = updated
            }
            onDone()
        }
    }

    // ---------------- Member: Langganan ----------------
    fun subscription(memberId: Long) = dao.subscription(memberId)

    fun extendSubscription(memberId: Long) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val cur = dao.subscriptionOnce(memberId)
            val base = if (cur != null && cur.endDate > now) cur.endDate else now
            dao.insertSubscription(
                Subscription(id = cur?.id ?: 0, memberId = memberId, startDate = cur?.startDate ?: now,
                    endDate = base + 30 * day, status = "Aktif")
            )
        }
    }

    // ---------------- Konsultasi (UC-2, UC-4) ----------------
    fun providers(role: String) = dao.providers(role)
    fun consultationsForMember(memberId: Long) = dao.consultationsForMember(memberId)
    fun consultationsForProvider(providerId: Long) = dao.consultationsForProvider(providerId)

    fun book(memberId: Long, type: String, providerId: Long?, date: String?, time: String?, purpose: String, onDone: (String?) -> Unit) {
        viewModelScope.launch {
            if (providerId == null || date == null || time == null) {
                onDone("Jadwal belum lengkap. Pilih penyedia, tanggal, dan jam."); return@launch
            }
            if (type == ConsultType.DOKTER && purpose.isBlank()) {
                onDone("Tujuan konsultasi wajib diisi."); return@launch
            }
            val sub = dao.subscriptionOnce(memberId)
            if (sub == null || sub.endDate < System.currentTimeMillis()) {
                onDone("Langganan tidak aktif. Perpanjang langganan di tab Profil."); return@launch
            }
            if (dao.slotTaken(providerId, date, time) > 0) {
                onDone("Jadwal sudah terisi. Pilih jam lain."); return@launch
            }
            dao.insertConsultation(
                Consultation(memberId = memberId, providerId = providerId, consultType = type, consultDate = date,
                    consultTime = time, purpose = purpose.ifBlank { "Konsultasi latihan" }, status = Status.DIJADWALKAN)
            )
            onDone(null)
        }
    }

    // ---------------- Personal Trainer & Dokter: sesi konsultasi (UC-5, UC-8) ----------------
    fun setStatus(consultationId: Long, status: String) {
        viewModelScope.launch {
            val cur = dao.consultationById(consultationId) ?: return@launch
            dao.updateConsultation(cur.copy(status = status))
        }
    }

    // UC-6: hasil konsultasi Personal Trainer
    fun saveResult(consultationId: Long, condition: String, progress: String, advice: String, onDone: (String?) -> Unit) {
        viewModelScope.launch {
            val cur = dao.consultationById(consultationId)
            when {
                cur == null -> onDone("Data konsultasi tidak ditemukan.")
                cur.status != Status.BERLANGSUNG && cur.status != Status.COMPLETED -> onDone("Mulai konsultasi terlebih dahulu.")
                condition.isBlank() || progress.isBlank() || advice.isBlank() -> onDone("Data hasil konsultasi belum lengkap.")
                else -> {
                    dao.updateConsultation(cur.copy(healthCondition = condition.trim(), progress = progress.trim(), advice = advice.trim()))
                    onDone(null)
                }
            }
        }
    }

    // UC-7: diagnosis Dokter
    fun saveDiagnosis(consultationId: Long, diagnosis: String, medicalAdvice: String, onDone: (String?) -> Unit) {
        viewModelScope.launch {
            val cur = dao.consultationById(consultationId)
            when {
                cur == null -> onDone("Data konsultasi tidak ditemukan.")
                cur.status != Status.BERLANGSUNG && cur.status != Status.COMPLETED -> onDone("Mulai konsultasi terlebih dahulu.")
                diagnosis.isBlank() || medicalAdvice.isBlank() -> onDone("Diagnosis dan saran medis wajib diisi.")
                else -> {
                    dao.updateConsultation(cur.copy(diagnosis = diagnosis.trim(), medicalAdvice = medicalAdvice.trim()))
                    onDone(null)
                }
            }
        }
    }

    // UC-9: resep obat Dokter
    fun saveResep(consultationId: Long, name: String, dose: String, rule: String, duration: String, onDone: (String?) -> Unit) {
        viewModelScope.launch {
            val cur = dao.consultationById(consultationId)
            when {
                cur == null -> onDone("Data konsultasi tidak ditemukan.")
                cur.diagnosis.isBlank() -> onDone("Isi diagnosis terlebih dahulu sebelum membuat resep.")
                name.isBlank() || dose.isBlank() || rule.isBlank() || duration.isBlank() -> onDone("Data resep belum lengkap.")
                else -> {
                    dao.insertResep(Resep(consultationId = consultationId, medicineName = name.trim(), dose = dose.trim(),
                        usageRule = rule.trim(), duration = duration.trim()))
                    onDone(null)
                }
            }
        }
    }
}
