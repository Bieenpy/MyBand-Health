package com.mybandhealth.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mybandhealth.app.AppViewModel
import com.mybandhealth.app.Util
import com.mybandhealth.app.data.Role

@Composable
fun AuthScreen(vm: AppViewModel) {
    var registerMode by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var role by remember { mutableStateOf(Role.MEMBER) }
    var bodyType by remember { mutableStateOf("") }
    var license by remember { mutableStateOf("") }
    var msg by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }

    Screen {
        Spacer(Modifier.height(24.dp))
        Text("MyBand Health", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary)
        Text(if (registerMode) "Buat akun baru" else "Masuk ke akun Anda")

        if (registerMode) {
            Text("Daftar sebagai")
            ChoiceRow(listOf(Role.MEMBER, Role.PT, Role.DOKTER), role, { roleLabel(it) }) { role = it }
            Field("Nama lengkap", name) { name = it }
        }
        Field("Email", email) { email = it }
        Field("Password", pass, password = true) { pass = it }

        if (registerMode) {
            if (role == Role.MEMBER) {
                Text("Tipe tubuh")
                ChoiceRow(Util.bodyTypes, bodyType.ifBlank { null }, { it }) { bodyType = it }
            } else {
                Field("Nomor lisensi (STR/SIP/sertifikat)", license) { license = it }
            }
        }

        Msg(msg, isError)

        Button(
            onClick = {
                if (registerMode) {
                    vm.register(name, email, pass, role, bodyType, license) { err ->
                        if (err == null) {
                            registerMode = false
                            pass = ""
                            msg = "Registrasi berhasil. Silakan masuk."
                            isError = false
                        } else {
                            msg = err; isError = true
                        }
                    }
                } else {
                    vm.login(email, pass) { err ->
                        if (err != null) { msg = err; isError = true }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text(if (registerMode) "Daftar" else "Masuk") }

        TextButton(onClick = { registerMode = !registerMode; msg = null }) {
            Text(if (registerMode) "Sudah punya akun? Masuk" else "Belum punya akun? Daftar")
        }

        if (!registerMode) {
            InfoCard("Akun demo") {
                Text("Member: member@mybandhealth.com / member123")
                Text("Personal Trainer: budi.pt@mybandhealth.com / pt12345")
                Text("Dokter: andi.dokter@mybandhealth.com / dokter123")
            }
        }
    }
}
