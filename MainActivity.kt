package com.mybandhealth.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mybandhealth.app.data.Role
import com.mybandhealth.app.ui.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val vm: AppViewModel = viewModel()
            val user by vm.user.collectAsState()
            val ready by vm.ready.collectAsState()
            MyBandTheme(user?.role) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    if (!ready) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                    } else {
                        val u = user
                        if (u == null) {
                            AuthScreen(vm)
                        } else when (u.role) {
                            Role.MEMBER -> MemberApp(vm, u)
                            Role.PT -> TrainerApp(vm, u)
                            Role.DOKTER -> DokterApp(vm, u)
                            else -> AuthScreen(vm)
                        }
                    }
                }
            }
        }
    }
}
