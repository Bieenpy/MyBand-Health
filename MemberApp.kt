package com.mybandhealth.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mybandhealth.app.AppViewModel
import com.mybandhealth.app.Util
import com.mybandhealth.app.data.ConsultType
import com.mybandhealth.app.data.Role
import com.mybandhealth.app.data.User

@Composable
fun MemberApp(vm: AppViewModel, user: User) {
    var tab by remember { mutableStateOf(0) }
    AppScaffold(
        title = "MyBand Health • Member",
        tabs = listOf(
            "Beranda" to Icons.Default.Home,
            "Rencana" to Icons.Default.Star,
            "Konsultasi" to Icons.Default.DateRange,
            "Profil" to Icons.Default.Person
        ),
        selected = tab,
        onSelect = { tab = it },
        onLogout = { vm.logout() }
    ) {
        when (tab) {
            0 -> HomeTab(vm, user)
            1 -> PlanTab(vm, user)
            2 -> ConsultTab(vm, user)
            else -> ProfileTab(vm, user)
        }
    }
}

// ============ Beranda: Band, data kesehatan, IllnessAlert ============
@Composable
private fun HomeTab(vm: AppViewModel, user: User) {
    val band by remember(user.id) { vm.band(user.id) }.collectAsState(null)
    val health by remember(user.id) { vm.healthData(user.id) }.collectAsState(emptyList())
    val alerts by remember(user.id) { vm.alerts(user.id) }.collectAsState(emptyList())
    var msg by remember { mutableStateOf<String?>(null) }
    val status = band?.connectionStatus ?: "Dibuat"

    Screen {
        Heading("Halo, ${user.fullName}")

        InfoCard("MyBand") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Status koneksi")
                StatusChip(status)
            }
            if (status == "Terhubung") {
                OutlinedButton(onClick = { vm.disconnectBand(user.id) }, modifier = Modifier.fillMaxWidth()) { Text("Putuskan koneksi") }
            } else {
                Button(onClick = { vm.connectBand(user.id) }, modifier = Modifier.fillMaxWidth()) { Text("Hubungkan band ke aplikasi") }
            }
            Button(onClick = { vm.sync(user.id, false) { msg = it } }, modifier = Modifier.fillMaxWidth()) { Text("Sinkronkan data") }
            OutlinedButton(onClick = { vm.sync(user.id, true) { msg = it } }, modifier = Modifier.fillMaxWidth()) {
                Text("Simulasi data tidak normal (demo)")
            }
            Msg(msg, false)
        }

        InfoCard("Data kesehatan terbaru") {
            val latest = health.firstOrNull()
            if (latest == null) {
                Text("Belum ada data. Hubungkan band lalu sinkronkan data.")
            } else {
                Text("${latest.heartRate} bpm", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text("Kalori terbakar: ${latest.caloriesBurned} kkal")
                Text("Direkam: ${Util.fmtDate(latest.recordedAt)}", style = MaterialTheme.typography.bodySmall)
                if (health.size > 1) {
                    HorizontalDivider()
                    Text("Riwayat", fontWeight = FontWeight.Bold)
                    health.drop(1).take(5).forEach {
                        Text("${Util.fmtDate(it.recordedAt)} — ${it.heartRate} bpm, ${it.caloriesBurned} kkal", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        Text("Peringatan kesehatan", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        if (alerts.isEmpty()) Text("Tidak ada peringatan.")
        alerts.take(3).forEach { a ->
            InfoCard {
                Text(a.possibleIllness, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                Text("Terdeteksi selama ${a.durationDays} hari")
                Text(a.recommendation)
                Text("${Util.fmtDate(a.createdAt)} • Bukan diagnosis medis.", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

// ============ Rencana Workout & Diet (UC-3) ============
private data class Draft(val goal: String, val days: Int, val workout: String, val diet: String)

@Composable
private fun PlanTab(vm: AppViewModel, user: User) {
    val plans by remember(user.id) { vm.plans(user.id) }.collectAsState(emptyList())
    var goal by remember { mutableStateOf<String?>(null) }
    var level by remember { mutableStateOf<String?>(null) }
    var pref by remember { mutableStateOf<String?>(null) }
    var days by remember { mutableStateOf(3) }
    var draft by remember { mutableStateOf<Draft?>(null) }
    var msg by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }

    Screen {
        Heading("Rencana Workout & Diet")
        InfoCard("Set Goal") {
            Text("Target")
            ChoiceRow(Util.goals, goal, { it }) { goal = it }
            Text("Level latihan")
            ChoiceRow(Util.levels, level, { it }) { level = it }
            Text("Hari latihan per minggu")
            ChoiceRow(listOf(2, 3, 4, 5, 6), days, { "$it hari" }) { days = it }
            Text("Preferensi diet")
            ChoiceRow(Util.dietPrefs, pref, { it }) { pref = it }
            Button(
                onClick = {
                    val g = goal; val l = level; val p = pref
                    if (g == null || l == null || p == null) {
                        msg = "Data tidak lengkap. Pilih target, level, dan preferensi diet."; isError = true
                    } else {
                        val (w, d) = Util.generatePlan(g, l, days, p)
                        draft = Draft(g, days, w, d)
                        msg = null
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Buat Rekomendasi") }
            Msg(msg, isError)
        }

        draft?.let { d ->
            InfoCard("Draft Rencana: ${d.goal}") {
                Text("Workout", fontWeight = FontWeight.Bold)
                Text(d.workout)
                Text("Diet", fontWeight = FontWeight.Bold)
                Text(d.diet)
                Button(
                    onClick = {
                        vm.savePlan(user.id, d.goal, d.days, d.workout, d.diet) {
                            msg = "Rencana berhasil disimpan."; isError = false; draft = null
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Simpan Rencana") }
            }
        }

        Text("Rencana tersimpan", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        if (plans.isEmpty()) Text("Belum ada rencana tersimpan.")
        plans.forEach { p ->
            InfoCard("${p.planType} • ${p.schedule}") {
                Text(Util.fmtDate(p.createdAt), style = MaterialTheme.typography.bodySmall)
                Text("Workout", fontWeight = FontWeight.Bold)
                Text(p.workout)
                Text("Diet", fontWeight = FontWeight.Bold)
                Text(p.diet)
            }
        }
    }
}

// ============ Jadwal Konsultasi PT / Dokter (UC-2, UC-4) ============
@Composable
private fun ConsultTab(vm: AppViewModel, user: User) {
    var type by remember { mutableStateOf(ConsultType.PT) }
    val providerRole = if (type == ConsultType.PT) Role.PT else Role.DOKTER
    val providers by remember(providerRole) { vm.providers(providerRole) }.collectAsState(emptyList())
    var providerId by remember(type) { mutableStateOf<Long?>(null) }
    var date by remember { mutableStateOf<String?>(null) }
    var time by remember { mutableStateOf<String?>(null) }
    var purpose by remember { mutableStateOf("") }
    var msg by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }

    val history by remember(user.id) { vm.consultationsForMember(user.id) }.collectAsState(emptyList())
    val users by vm.allUsers.collectAsState()
    val reseps by vm.allReseps.collectAsState()
    val chosen = providers.firstOrNull { it.id == providerId }

    Screen {
        Heading("Jadwal Konsultasi")
        InfoCard("Buat Jadwal") {
            Text("Jenis konsultasi")
            ChoiceRow(listOf(ConsultType.PT, ConsultType.DOKTER), type,
                { if (it == ConsultType.PT) "Personal Trainer" else "Dokter" }) { type = it }
            Text(if (type == ConsultType.PT) "Pilih Personal Trainer" else "Pilih Dokter")
            ChoiceRow(providers, chosen, { it.fullName }) { providerId = it.id }
            Text("Tanggal")
            ChoiceRow(Util.next7Days(), date, { it }) { date = it }
            Text("Jam")
            ChoiceRow(Util.timeSlots, time, { it }) { time = it }
            Field(if (type == ConsultType.DOKTER) "Tujuan konsultasi (wajib)" else "Tujuan konsultasi (opsional)", purpose, minLines = 2) { purpose = it }

            if (chosen != null || date != null || time != null) {
                HorizontalDivider()
                Text("Ringkasan", fontWeight = FontWeight.Bold)
                Text("${chosen?.fullName ?: "-"} • ${date ?: "-"} • ${time ?: "-"}")
            }
            Button(
                onClick = {
                    vm.book(user.id, type, providerId, date, time, purpose) { err ->
                        if (err == null) {
                            msg = "Jadwal berhasil dibuat."; isError = false
                            date = null; time = null; purpose = ""
                        } else {
                            msg = err; isError = true
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Konfirmasi Buat Jadwal") }
            Msg(msg, isError)
        }

        Text("Riwayat konsultasi", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        if (history.isEmpty()) Text("Belum ada konsultasi.")
        history.forEach { c ->
            val name = users.firstOrNull { it.id == c.providerId }?.fullName ?: "-"
            ConsultationCard(c, if (c.consultType == ConsultType.PT) "Personal Trainer" else "Dokter", name,
                reseps.filter { it.consultationId == c.id })
        }
    }
}

// ============ Profil & Langganan ============
@Composable
private fun ProfileTab(vm: AppViewModel, user: User) {
    val sub by remember(user.id) { vm.subscription(user.id) }.collectAsState(null)
    val s = sub
    val active = s != null && s.endDate > System.currentTimeMillis()
    Screen {
        Heading("Profil")
        ProfileCard(user)
        InfoCard("Langganan") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Status")
                StatusChip(if (active) "Aktif" else "Kedaluwarsa")
            }
            if (s != null) Text("Berlaku sampai ${Util.fmtDay(s.endDate)}")
            Button(onClick = { vm.extendSubscription(user.id) }, modifier = Modifier.fillMaxWidth()) {
                Text(if (active) "Perpanjang 30 hari" else "Aktifkan kembali (30 hari)")
            }
        }
    }
}
