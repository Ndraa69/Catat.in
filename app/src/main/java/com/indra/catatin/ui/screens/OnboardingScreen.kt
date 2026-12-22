package com.indra.catatin.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.indra.catatin.R
import com.indra.catatin.ui.theme.*
import com.indra.catatin.ui.viewmodel.CatatinViewModel
import kotlinx.coroutines.launch

@Composable
fun OnboardingScreen(model: CatatinViewModel) {
    var saldo by rememberSaveable { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val parsed = saldo.toLongOrNull()
    val error = if (saldo.isNotEmpty() && parsed == null) "Saldo awal tidak valid." else null
    fun save(value: Long) {
        if (busy) return
        busy = true
        message = null
        scope.launch {
            performAction({ message = it; busy = false }) { model.simpanOnboarding(value) }
        }
    }
    Column(Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.height(28.dp))
        Image(
            painter = painterResource(id = R.drawable.green_wallet_logo),
            contentDescription = "Logo Catat.in",
            modifier = Modifier.size(112.dp),
            contentScale = ContentScale.Fit
        )
        Spacer(Modifier.height(18.dp))
        Text("Selamat datang di Catat.in", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text("Catat pemasukan dan pengeluaran, lalu pantau saldo berdasarkan catatan lokalmu.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(28.dp))
        Panel(Modifier.fillMaxWidth()) {
            Text("Saldo Awal", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            Text("Masukkan saldo yang kamu miliki saat mulai menggunakan Catat.in.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(16.dp))
            NominalField(saldo, { saldo = digitInput(it) }, label = "Saldo Awal", error = error)
        }
        Spacer(Modifier.height(24.dp))
        message?.let { Text(it, color = RedExpense) }
        Button(onClick = { save(parsed ?: 0L) }, enabled = !busy && parsed != null, modifier = Modifier.fillMaxWidth().height(50.dp)) { Text("Mulai mencatat") }
        TextButton(onClick = { save(0L) }, enabled = !busy) { Text("Lewati (Rp 0)") }
    }
}
