package com.mybandhealth.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mybandhealth.app.AppViewModel
import com.mybandhealth.app.Util
import com.mybandhealth.app.data.Consultation
import com.mybandhealth.app.data.Status
import com.mybandhealth.app.data.User

/** Daftar konsultasi milik Personal Trainer/Dokter, difilter berdasarkan status. */
@Composable
fun ProviderConsultationList(
    vm: AppViewModel,
    user: User,
    title: String,
    statuses: Set<String>,
    emptyText: String,
    extra: @Composable ColumnScope.(Consultation) -> Unit
) {
    val list by remember(user.id) { vm.consultationsForProvider(user.id) }.collectAsState(emptyList())
    val users by vm.allUsers.collectAsState()
    val reseps by vm.allReseps.collectAsState()
    val filtered = list.filter { it.status in statuses }

    Screen {
        Heading(title)
        if (filtered.isEmpty()) Text(emptyText)
        filtered.forEach { c ->
            val name = users.firstOrNull { it.id == c.memberId }?.fullName ?: "-"
            ConsultationCard(c, "Member", name, reseps.filter { it.consultationId == c.id }) {
                this.extra(c)
            }
        }
    }
}

/** Tombol kontrol sesi: mulai, simulasi koneksi putus (Tertunda), selesai. */
@Composable
fun SessionControls(vm: AppViewModel, c: Consultation) {
    when (c.status) {
        Status.DIJADWALKAN, Status.TERTUNDA -> Button(
            onClick = { vm.setStatus(c.id, Status.BERLANGSUNG) },
            modifier = Modifier.fillMaxWidth()
        ) { Text(if (c.status == Status.TERTUNDA) "Lanjutkan sesi (koneksi pulih)" else "Mulai sesi konsultasi") }

        Status.BERLANGSUNG -> {
            Button(onClick = { vm.setStatus(c.id, Status.COMPLETED) }, modifier = Modifier.fillMaxWidth()) {
                Text("Selesai konsultasi")
            }
            OutlinedButton(onClick = { vm.setStatus(c.id, Status.TERTUNDA) }, modifier = Modifier.fillMaxWidth()) {
                Text("Simulasi koneksi terputus")
            }
        }
    }
}

/** Panel data kesehatan & rencana member, bisa dibuka/ditutup. */
@Composable
fun MemberDataToggle(vm: AppViewModel, memberId: Long) {
    var show by remember { mutableStateOf(false) }
    TextButton(onClick = { show = !show }) {
        Text(if (show) "Sembunyikan data kesehatan member" else "Lihat data kesehatan member")
    }
    if (show) {
        val health by remember(memberId) { vm.healthData(memberId) }.collectAsState(emptyList())
        val alerts by remember(memberId) { vm.alerts(memberId) }.collectAsState(emptyList())
        val plans by remember(memberId) { vm.plans(memberId) }.collectAsState(emptyList())
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Data band", fontWeight = FontWeight.Bold)
            if (health.isEmpty()) Text("Belum ada data band.", style = MaterialTheme.typography.bodySmall)
            health.take(5).forEach {
                Text("${Util.fmtDate(it.recordedAt)} — ${it.heartRate} bpm, ${it.caloriesBurned} kkal", style = MaterialTheme.typography.bodySmall)
            }
            alerts.firstOrNull()?.let {
                Text("Peringatan terakhir", fontWeight = FontWeight.Bold)
                Text("${it.possibleIllness} (${it.durationDays} hari)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }
            plans.firstOrNull()?.let {
                Text("Rencana terakhir: ${it.planType}", fontWeight = FontWeight.Bold)
                Text(it.workout, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
