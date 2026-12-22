package com.indra.catatin.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.indra.catatin.ui.theme.*
import com.indra.catatin.ui.viewmodel.*
import com.indra.catatin.util.FormatHelper
import kotlinx.coroutines.launch

@Composable
fun DetailTransaksiScreen(id: Long, state: CatatinUiState, model: CatatinViewModel, onBack: () -> Unit, onEdit: () -> Unit) {
    val item = state.transaksiList.firstOrNull { it.transaksi.id == id }
    var confirm by rememberSaveable { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    Column(Modifier.fillMaxSize()) {
        PageHeader("Detail Transaksi", onBack = onBack)
        if (item == null) { Column(Modifier.padding(16.dp)) { EmptyStateView(text = "Transaksi tidak ditemukan") }; return }
        val t = item.transaksi
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Panel(Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CategoryBadge(item.kategori)
                    Text(jenisLabel(t.jenis), color = jenisColor(t.jenis), style = MaterialTheme.typography.bodyMedium)
                    Text((if (t.jenis == PEMASUKAN) "+" else "−") + FormatHelper.formatRupiah(t.nominal), color = jenisColor(t.jenis), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.headlineMedium)
                }
            }
            Panel(Modifier.fillMaxWidth()) {
                DetailField("Jenis", jenisLabel(t.jenis))
                HorizontalDivider(color = MaterialTheme.colorScheme.outline, modifier = Modifier.padding(vertical = 12.dp))
                DetailField("Kategori", item.kategori.nama)
                HorizontalDivider(color = MaterialTheme.colorScheme.outline, modifier = Modifier.padding(vertical = 12.dp))
                DetailField("Tanggal", FormatHelper.formatTanggalPendek(t.tanggal))
                HorizontalDivider(color = MaterialTheme.colorScheme.outline, modifier = Modifier.padding(vertical = 12.dp))
                DetailField("Keterangan", t.keterangan ?: "—")
            }
            message?.let { Text(it, color = RedExpense) }
        }
        Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = { confirm = true }, enabled = !busy, modifier = Modifier.weight(1f).height(50.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = RedExpense)) { Text("Hapus") }
            Button(onClick = onEdit, enabled = !busy, modifier = Modifier.weight(1f).height(50.dp)) { Text("Ubah") }
        }
        if (confirm) AlertDialog(onDismissRequest = { if (!busy) confirm = false }, title = { Text("Hapus transaksi?") },
            text = { Text("Transaksi akan dihapus permanen dan ringkasan saldo dihitung ulang.") },
            confirmButton = { TextButton(enabled = !busy, onClick = {
                if (busy) return@TextButton
                busy = true; message = null
                scope.launch { performAction({ message = it; busy = false; confirm = false }) { model.hapusTransaksi(t); confirm = false; onBack() } }
            }) { Text("Hapus", color = RedExpense) } },
            dismissButton = { TextButton(enabled = !busy, onClick = { confirm = false }) { Text("Batal") } })
    }
}

@Composable
private fun DetailField(label: String, value: String) {
    Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Spacer(Modifier.height(4.dp))
    Text(value, fontWeight = FontWeight.Medium)
}
