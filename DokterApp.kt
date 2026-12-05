package com.mybandhealth.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.mybandhealth.app.AppViewModel
import com.mybandhealth.app.data.Consultation
import com.mybandhealth.app.data.Status
import com.mybandhealth.app.data.User

@Composable
fun DokterApp(vm: AppViewModel, user: User) {
    var tab by remember { mutableStateOf(0) }
    AppScaffold(
        title = "MyBand Health • Dokter",
        tabs = listOf(
            "Jadwal" to Icons.Default.DateRange,
            "Diagnosis" to Icons.Default.Edit,
            "Profil" to Icons.Default.Person
        ),
        selected = tab,
        onSelect = { tab = it },
        onLogout = { vm.logout() }
    ) {
        when (tab) {
            // UC-8: melakukan konsultasi dengan member
            0 -> ProviderConsultationList(
                vm, user, "Jadwal Konsultasi Pasien",
                setOf(Status.DIJADWALKAN, Status.BERLANGSUNG, Status.TERTUNDA),
                "Belum ada jadwal konsultasi aktif."
            ) { c ->
                SessionControls(vm, c)
                MemberDataToggle(vm, c.memberId)
            }
            // UC-7 & UC-9: diagnosis dan resep obat
            1 -> ProviderConsultationList(
                vm, user, "Diagnosis & Resep Obat",
                setOf(Status.BERLANGSUNG, Status.COMPLETED),
                "Belum ada konsultasi yang bisa didiagnosis."
            ) { c ->
                DiagnosisButton(vm, c)
                ResepButton(vm, c)
            }
            else -> Column { Screen { Heading("Profil"); ProfileCard(user) } }
        }
    }
}

@Composable
private fun DiagnosisButton(vm: AppViewModel, c: Consultation) {
    var show by remember { mutableStateOf(false) }
    Button(onClick = { show = true }, modifier = Modifier.fillMaxWidth()) {
        Text(if (c.diagnosis.isBlank()) "Input Diagnosis" else "Ubah Diagnosis")
    }
    if (show) {
        var diag by remember { mutableStateOf(c.diagnosis) }
        var adv by remember { mutableStateOf(c.medicalAdvice) }
        var err by remember { mutableStateOf<String?>(null) }
        FormDialog(
            title = "Input Diagnosis",
            error = err,
            onDismiss = { show = false },
            onSave = { vm.saveDiagnosis(c.id, diag, adv) { e -> if (e == null) show = false else err = e } }
        ) {
            Field("Catatan diagnosis", diag, minLines = 3) { diag = it }
            Field("Saran medis / diet", adv, minLines = 2) { adv = it }
        }
    }
}

@Composable
private fun ResepButton(vm: AppViewModel, c: Consultation) {
    var show by remember { mutableStateOf(false) }
    OutlinedButton(onClick = { show = true }, modifier = Modifier.fillMaxWidth()) { Text("Input Resep Obat") }
    if (show) {
        var name by remember { mutableStateOf("") }
        var dose by remember { mutableStateOf("") }
        var rule by remember { mutableStateOf("") }
        var dur by remember { mutableStateOf("") }
        var err by remember { mutableStateOf<String?>(null) }
        FormDialog(
            title = "Input Resep Obat",
            error = err,
            onDismiss = { show = false },
            onSave = { vm.saveResep(c.id, name, dose, rule, dur) { e -> if (e == null) show = false else err = e } }
        ) {
            Field("Nama obat", name) { name = it }
            Field("Dosis", dose) { dose = it }
            Field("Aturan penggunaan", rule) { rule = it }
            Field("Durasi pemakaian", dur) { dur = it }
        }
    }
}
