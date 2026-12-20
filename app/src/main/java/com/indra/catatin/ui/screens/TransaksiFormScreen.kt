package com.indra.catatin.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.indra.catatin.data.local.entity.TransaksiEntity
import com.indra.catatin.ui.theme.*
import com.indra.catatin.ui.viewmodel.*
import com.indra.catatin.util.FormatHelper
import java.time.Instant
import java.time.ZoneOffset
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransaksiFormScreen(transaksiId: Long?, state: CatatinUiState, model: CatatinViewModel, onBack: () -> Unit, onSaved: () -> Unit) {
    val existing = state.transaksiList.firstOrNull { it.transaksi.id == transaksiId }?.transaksi
    if (transaksiId != null && existing == null) {
        Column { PageHeader("Ubah Transaksi", onBack = onBack); EmptyStateView(text = "Transaksi tidak ditemukan") }
        return
    }
    var jenis by rememberSaveable(transaksiId) { mutableStateOf(existing?.jenis ?: PENGELUARAN) }
    var nominal by rememberSaveable(transaksiId) { mutableStateOf(existing?.nominal?.toString() ?: "") }
    var kategoriId by rememberSaveable(transaksiId) { mutableStateOf(existing?.kategoriId ?: -1L) }
    var tanggal by rememberSaveable(transaksiId) { mutableStateOf(existing?.tanggal ?: System.currentTimeMillis()) }
    var keterangan by rememberSaveable(transaksiId) { mutableStateOf(existing?.keterangan ?: "") }
    var showDate by rememberSaveable { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val kategoriPilihan = state.kategoriList.filter { it.jenis == jenis }
    val kategori = kategoriPilihan.firstOrNull { it.id == kategoriId }
    val angka = nominal.toLongOrNull()
    val nominalError = when {
        angka == null && nominal.isNotEmpty() -> "Nominal terlalu besar atau tidak valid."
        angka == null || angka <= 0 -> "Nominal harus lebih besar dari Rp 0."
        else -> null
    }
    val kategoriError = if (kategori == null) "Kategori wajib dipilih." else null
    Column(Modifier.fillMaxSize().imePadding()) {
        PageHeader(if (transaksiId == null) "Tambah Transaksi" else "Ubah Transaksi", onBack = onBack)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            JenisSelector(jenis) { value -> if (value != jenis && !busy) { jenis = value; kategoriId = -1L } }
            NominalField(nominal, { if (!busy) nominal = digitInput(it) }, error = nominalError)
            ChoiceField("Kategori", kategori?.nama ?: "Pilih kategori", kategoriPilihan.map { it.id.toString() to it.nama },
                { if (!busy) kategoriId = it.toLong() }, error = kategoriError)
            Column {
                Text("Tanggal", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(6.dp))
                OutlinedButton(onClick = { showDate = true }, enabled = !busy, modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSurface)) {
                    Text(FormatHelper.formatTanggalPendek(tanggal), Modifier.weight(1f))
                    Icon(Icons.Rounded.DateRange, "Pilih tanggal")
                }
            }
            OutlinedTextField(value = keterangan, onValueChange = { if (!busy) keterangan = it },
                modifier = Modifier.fillMaxWidth(), minLines = 3, label = { Text("Keterangan (opsional)") },
                shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
            message?.let { Text(it, color = RedExpense) }
            Spacer(Modifier.height(8.dp))
        }
        Button(
            enabled = nominalError == null && kategoriError == null && !busy,
            onClick = {
                val validAmount = angka ?: return@Button
                val validCategory = kategori ?: return@Button
                if (busy) return@Button
                busy = true; message = null
                val value = TransaksiEntity(id = transaksiId ?: 0L, jenis = jenis, nominal = validAmount,
                    kategoriId = validCategory.id, tanggal = tanggal, keterangan = keterangan)
                scope.launch {
                    performAction({ message = it; busy = false }) { model.simpanTransaksi(value); onSaved() }
                }
            },
            modifier = Modifier.fillMaxWidth().padding(16.dp).height(52.dp), shape = cardShape
        ) { Text(if (busy) "Menyimpan…" else "Simpan") }
    }
    if (showDate) {
        // DatePicker menyimpan tengah malam UTC; ubah melalui LocalDate agar tanggal tidak bergeser zona waktu.
        val initialUtc = FormatHelper.toLocalDate(tanggal).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val picker = rememberDatePickerState(initialSelectedDateMillis = initialUtc)
        DatePickerDialog(onDismissRequest = { showDate = false },
            confirmButton = { TextButton(onClick = {
                picker.selectedDateMillis?.let { millis ->
                    val date = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                    tanggal = FormatHelper.toEpochMillis(date)
                }
                showDate = false
            }, enabled = picker.selectedDateMillis != null) { Text("Pilih") } },
            dismissButton = { TextButton(onClick = { showDate = false }) { Text("Batal") } }
        ) { DatePicker(state = picker, showModeToggle = false) }
    }
}
