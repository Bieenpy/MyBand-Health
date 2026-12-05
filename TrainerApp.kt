package com.mybandhealth.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.fillMaxWidth
import com.mybandhealth.app.AppViewModel
import com.mybandhealth.app.data.Consultation
import com.mybandhealth.app.data.Status
import com.mybandhealth.app.data.User

@Composable
fun TrainerApp(vm: AppViewModel, user: User) {
    var tab by remember { mutableStateOf(0) }
    AppScaffold(
        title = "MyBand Health • Personal Trainer",
        tabs = listOf(
            "Jadwal" to Icons.Default.DateRange,
            "Hasil" to Icons.Default.Edit,
            "Profil" to Icons.Default.Person
        ),
        selected = tab,
        onSelect = { tab = it },
        onLogout = { vm.logout() }
    ) {
        when (tab) {
            // UC-5: melakukan konsultasi dengan member
            0 -> ProviderConsultationList(
                vm, user, "Jadwal Konsultasi Member",
                setOf(Status.DIJADWALKAN, Status.BERLANGSUNG, Status.TERTUNDA),
                "Belum ada jadwal konsultasi aktif."
            ) { c ->
                SessionControls(vm, c)
                MemberDataToggle(vm, c.memberId)
            }
            // UC-6: mencatat hasil konsultasi
            1 -> ProviderConsultationList(
                vm, user, "Hasil Konsultasi Member",
                setOf(Status.BERLANGSUNG, Status.COMPLETED),
                "Belum ada konsultasi yang bisa dicatat hasilnya."
            ) { c -> ResultButton(vm, c) }
            else -> Column {
                Screen { Heading("Profil"); ProfileCard(user) }
            }
        }
    }
}

@Composable
private fun ResultButton(vm: AppViewModel, c: Consultation) {
    var show by remember { mutableStateOf(false) }
    Button(onClick = { show = true }, modifier = Modifier.fillMaxWidth()) {
        Text(if (c.healthCondition.isBlank()) "Catat Hasil Konsultasi" else "Ubah Hasil Konsultasi")
    }
    if (show) {
        var cond by remember { mutableStateOf(c.healthCondition) }
        var prog by remember { mutableStateOf(c.progress) }
        var adv by remember { mutableStateOf(c.advice) }
        var err by remember { mutableStateOf<String?>(null) }
        FormDialog(
            title = "Catat Hasil Konsultasi",
            error = err,
            onDismiss = { show = false },
            onSave = { vm.saveResult(c.id, cond, prog, adv) { e -> if (e == null) show = false else err = e } }
        ) {
            Field("Kondisi kesehatan", cond, minLines = 2) { cond = it }
            Field("Perkembangan", prog, minLines = 2) { prog = it }
            Field("Saran latihan", adv, minLines = 2) { adv = it }
        }
    }
}
