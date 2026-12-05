package com.mybandhealth.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.mybandhealth.app.data.ConsultType
import com.mybandhealth.app.data.Consultation
import com.mybandhealth.app.data.Resep
import com.mybandhealth.app.data.Role
import com.mybandhealth.app.data.User

@Composable
fun MyBandTheme(role: String?, content: @Composable () -> Unit) {
    val primary = when (role) {
        Role.PT -> Color(0xFFEA580C)      // oranye untuk Personal Trainer
        Role.DOKTER -> Color(0xFF2563EB)  // biru untuk Dokter
        else -> Color(0xFF0F766E)         // hijau-teal untuk Member
    }
    MaterialTheme(
        colorScheme = lightColorScheme(primary = primary, secondary = primary, tertiary = primary),
        content = content
    )
}

fun roleLabel(role: String) = when (role) {
    Role.PT -> "Personal Trainer"
    Role.DOKTER -> "Dokter"
    else -> "Member"
}

@Composable
fun Screen(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        content = content
    )
}

@Composable
fun Heading(text: String) = Text(text, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)

@Composable
fun InfoCard(title: String? = null, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (title != null) Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            content()
        }
    }
}

@Composable
fun StatusChip(status: String) {
    val color = when (status) {
        "Terhubung", "Aktif", "Completed" -> Color(0xFF15803D)
        "Berlangsung" -> Color(0xFF2563EB)
        "Tertunda", "Terputus", "Kedaluwarsa" -> Color(0xFFB91C1C)
        "Dijadwalkan" -> Color(0xFFB45309)
        else -> Color(0xFF475569)
    }
    Surface(color = color.copy(alpha = 0.15f), shape = RoundedCornerShape(50)) {
        Text(status, Modifier.padding(horizontal = 10.dp, vertical = 4.dp), color = color,
            style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun Field(label: String, value: String, password: Boolean = false, minLines: Int = 1, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = minLines == 1,
        minLines = minLines,
        visualTransformation = if (password) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = if (password) KeyboardType.Password else KeyboardType.Text)
    )
}

@Composable
fun <T> ChoiceRow(options: List<T>, selected: T?, label: (T) -> String, onSelect: (T) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(options) { o ->
            FilterChip(selected = o == selected, onClick = { onSelect(o) }, label = { Text(label(o)) })
        }
    }
}

@Composable
fun Msg(text: String?, isError: Boolean) {
    if (text != null) {
        Text(text, color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppScaffold(
    title: String,
    tabs: List<Pair<String, ImageVector>>,
    selected: Int,
    onSelect: (Int) -> Unit,
    onLogout: () -> Unit,
    content: @Composable () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White
                ),
                actions = { TextButton(onClick = onLogout) { Text("Keluar", color = Color.White) } }
            )
        },
        bottomBar = {
            NavigationBar {
                tabs.forEachIndexed { i, (label, icon) ->
                    NavigationBarItem(
                        selected = selected == i,
                        onClick = { onSelect(i) },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label) }
                    )
                }
            }
        }
    ) { pad -> Box(Modifier.padding(pad).fillMaxSize()) { content() } }
}

@Composable
fun FormDialog(title: String, error: String?, onDismiss: () -> Unit, onSave: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                content()
                if (error != null) Text(error, color = MaterialTheme.colorScheme.error)
            }
        },
        confirmButton = { Button(onClick = onSave) { Text("Simpan") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

@Composable
fun ConsultationCard(
    c: Consultation,
    otherLabel: String,
    otherName: String,
    reseps: List<Resep>,
    actions: @Composable ColumnScope.() -> Unit = {}
) {
    InfoCard {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(if (c.consultType == ConsultType.PT) "Konsultasi Personal Trainer" else "Konsultasi Dokter", fontWeight = FontWeight.Bold)
            StatusChip(c.status)
        }
        Text("$otherLabel: $otherName")
        Text("Jadwal: ${c.consultDate} • ${c.consultTime}")
        if (c.purpose.isNotBlank()) Text("Tujuan: ${c.purpose}")
        if (c.healthCondition.isNotBlank()) {
            HorizontalDivider()
            Text("Hasil konsultasi", fontWeight = FontWeight.Bold)
            Text("Kondisi kesehatan: ${c.healthCondition}")
            Text("Perkembangan: ${c.progress}")
            Text("Saran latihan: ${c.advice}")
        }
        if (c.diagnosis.isNotBlank()) {
            HorizontalDivider()
            Text("Diagnosis", fontWeight = FontWeight.Bold)
            Text(c.diagnosis)
            Text("Saran medis/diet: ${c.medicalAdvice}")
        }
        if (reseps.isNotEmpty()) {
            HorizontalDivider()
            Text("Resep obat", fontWeight = FontWeight.Bold)
            reseps.forEach { Text("• ${it.medicineName} — ${it.dose}, ${it.usageRule}, selama ${it.duration}") }
        }
        actions()
    }
}

@Composable
fun ProfileCard(user: User) {
    InfoCard("Profil") {
        Text("Nama: ${user.fullName}")
        Text("Email: ${user.email}")
        Text("Peran: ${roleLabel(user.role)}")
        if (user.licenseNumber.isNotBlank()) Text("Nomor lisensi: ${user.licenseNumber}")
        if (user.bodyType.isNotBlank()) Text("Tipe tubuh: ${user.bodyType}")
        if (user.bodyGoal.isNotBlank()) Text("Target tubuh: ${user.bodyGoal}")
    }
}
