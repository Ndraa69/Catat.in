package com.indra.catatin.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.indra.catatin.ui.theme.*
import com.indra.catatin.ui.viewmodel.*
import com.indra.catatin.util.ExportHelper
import com.indra.catatin.util.FormatHelper
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun PengaturanScreen(state: CatatinUiState, model: CatatinViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    var showSaldo by rememberSaveable { mutableStateOf(false) }
    var saldoInput by rememberSaveable { mutableStateOf("") }
    var busySaldo by remember { mutableStateOf(false) }
    var exportBusy by remember { mutableStateOf(false) }
    var saldoError by remember { mutableStateOf<String?>(null) }
    val version = remember(context) { context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "1.0" }

    fun writeExport(uri: Uri?, json: Boolean) {
        if (uri == null) { exportBusy = false; scope.launch { snackbar.showSnackbar("Ekspor dibatalkan.") }; return }
        exportBusy = true
        val saldo = state.saldoAwal
        scope.launch {
            try {
                performAction({ exportBusy = false; scope.launch { snackbar.showSnackbar("Ekspor gagal: $it") } }) {
                    val data = model.getAllTransaksiUntukExport()
                    withContext(Dispatchers.IO) {
                        val contents = if (json) ExportHelper.generateJson(saldo, data) else ExportHelper.generateCsv(saldo, data)
                        val output = requireNotNull(context.contentResolver.openOutputStream(uri, "wt")) { "File tidak dapat dibuka." }
                        output.bufferedWriter(Charsets.UTF_8).use { it.write(contents) }
                    }
                    exportBusy = false
                    snackbar.showSnackbar("Data berhasil diekspor.")
                }
            } finally { exportBusy = false }
        }
    }
    val csvLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { writeExport(it, false) }
    val jsonLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { writeExport(it, true) }
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            PageHeader("Pengaturan")
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp).padding(bottom = 72.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Panel(Modifier.fillMaxWidth()) {
                    Text("Saldo Awal", fontWeight = FontWeight.SemiBold)
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(FormatHelper.formatRupiah(state.saldoAwal), style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold)
                        IconButton(onClick = { saldoInput = state.saldoAwal.toString(); saldoError = null; showSaldo = true }) { Icon(Icons.Rounded.Edit, "Ubah saldo awal") }
                    }
                }
                Panel(Modifier.fillMaxWidth()) {
                    Text("Tampilan Aplikasi", fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(6.dp))
                    Text("Pilih tema yang nyaman digunakan. Pilihan akan disimpan di perangkat.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(if (state.darkMode) "Mode gelap" else "Mode terang", fontWeight = FontWeight.Medium)
                            Text(if (state.darkMode) "Latar gelap untuk penggunaan minim cahaya." else "Latar terang dengan tampilan bersih.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                        }
                        Switch(checked = state.darkMode, onCheckedChange = { enabled ->
                            scope.launch { performAction({ scope.launch { snackbar.showSnackbar("Gagal mengubah tema: $it") } }) { model.updateDarkMode(enabled) } }
                        })
                    }
                }
                Panel(Modifier.fillMaxWidth()) {
                    Text("Ekspor Data Transaksi", fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(8.dp))
                    Text("Simpan cadangan transaksi ke folder Downloads atau penyimpanan internal perangkat.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(16.dp))
                    OutlinedButton(onClick = {
                        exportBusy = true
                        try { csvLauncher.launch("Catatin-${LocalDate.now()}.csv") } catch (e: Exception) { exportBusy = false; scope.launch { snackbar.showSnackbar("Pemilih file tidak tersedia.") } }
                    }, enabled = !exportBusy, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Rounded.Download, null); Spacer(Modifier.width(8.dp)); Text("Ekspor CSV") }
                    OutlinedButton(onClick = {
                        exportBusy = true
                        try { jsonLauncher.launch("Catatin-${LocalDate.now()}.json") } catch (e: Exception) { exportBusy = false; scope.launch { snackbar.showSnackbar("Pemilih file tidak tersedia.") } }
                    }, enabled = !exportBusy, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Rounded.Download, null); Spacer(Modifier.width(8.dp)); Text("Ekspor JSON") }
                }
                Panel(Modifier.fillMaxWidth()) {
                    Text("Tentang Catat.in", fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(8.dp))
                    Text("Versi $version", style = MaterialTheme.typography.bodyMedium)
                    Text("Seluruh data disimpan secara lokal pada perangkat. Aplikasi dapat digunakan tanpa internet.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter).padding(8.dp))
    }
    if (showSaldo) {
        val amount = saldoInput.toLongOrNull()
        AlertDialog(onDismissRequest = { if (!busySaldo) showSaldo = false }, title = { Text("Ubah Saldo Awal") },
            text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                NominalField(saldoInput, { if (!busySaldo) saldoInput = digitInput(it) }, label = "Saldo Awal", error = if (amount == null) "Masukkan saldo awal yang valid." else null)
                saldoError?.let { Text(it, color = RedExpense) }
            } },
            confirmButton = { TextButton(enabled = amount != null && !busySaldo, onClick = {
                val value = amount ?: return@TextButton
                busySaldo = true; saldoError = null
                scope.launch { performAction({ saldoError = it; busySaldo = false }) {
                    model.updateSaldoAwal(value); showSaldo = false; busySaldo = false; snackbar.showSnackbar("Saldo awal diperbarui.")
                } }
            }) { Text("Simpan") } },
            dismissButton = { TextButton(enabled = !busySaldo, onClick = { showSaldo = false }) { Text("Batal") } })
    }
}
