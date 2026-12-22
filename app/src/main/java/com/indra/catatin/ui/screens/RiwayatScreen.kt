package com.indra.catatin.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.indra.catatin.ui.theme.*
import com.indra.catatin.ui.viewmodel.*
import com.indra.catatin.util.FormatHelper
import com.indra.catatin.util.FinanceRules
import java.time.LocalDate
import java.time.Month
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun RiwayatScreen(state: CatatinUiState, onDetail: (Long) -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    var jenis by rememberSaveable { mutableStateOf("SEMUA") }
    var kategoriId by rememberSaveable { mutableStateOf(-1L) }
    var bulan by rememberSaveable { mutableStateOf(0) }
    var tahun by rememberSaveable { mutableStateOf(0) }
    val now = LocalDate.now()
    val localeId = Locale.forLanguageTag("id-ID")
    val kategoriList = state.kategoriList.filter { jenis == "SEMUA" || it.jenis == jenis }
    val kategoriAktif = kategoriList.firstOrNull { it.id == kategoriId }
    val tahunList = (state.transaksiList.map { FormatHelper.toLocalDate(it.transaksi.tanggal).year } + now.year + listOf(tahun).filter { it > 0 }).distinct().sortedDescending()
    val filtered = remember(state.transaksiList, query, jenis, kategoriAktif, bulan, tahun) {
        FinanceRules.filterRiwayat(state.transaksiList, query, jenis.takeUnless { it == "SEMUA" },
            kategoriAktif?.id, bulan.takeIf { it > 0 }, tahun.takeIf { it > 0 })
    }
    val grouped = filtered.groupBy { FormatHelper.toLocalDate(it.transaksi.tanggal) }
    Column(Modifier.fillMaxSize()) {
        PageHeader("Riwayat Transaksi")
        LazyColumn(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                OutlinedTextField(value = query, onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("Cari kategori atau keterangan") },
                    leadingIcon = { Icon(Icons.Rounded.Search, null) }, shape = cardShape)
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("SEMUA" to "Semua", PEMASUKAN to "Pemasukan", PENGELUARAN to "Pengeluaran").forEach { (key, label) ->
                        FilterChip(selected = jenis == key, onClick = { jenis = key; kategoriId = -1L }, label = { Text(label) })
                    }
                }
                ChoiceField("Kategori", kategoriAktif?.nama ?: "Semua kategori",
                    listOf("-1" to "Semua kategori") + kategoriList.map { it.id.toString() to if (jenis == "SEMUA") "${it.nama} · ${jenisLabel(it.jenis)}" else it.nama },
                    { kategoriId = it.toLong() })
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ChoiceField("Bulan", if (bulan == 0) "Semua bulan" else Month.of(bulan).getDisplayName(TextStyle.FULL, localeId),
                        listOf("0" to "Semua bulan") + (1..12).map { it.toString() to Month.of(it).getDisplayName(TextStyle.FULL, localeId) },
                        { value -> bulan = value.toInt(); if (bulan != 0 && tahun == 0) tahun = now.year }, modifier = Modifier.weight(1f))
                    ChoiceField("Tahun", if (tahun == 0) "Semua tahun" else tahun.toString(),
                        listOf("0" to "Semua tahun") + tahunList.map { it.toString() to it.toString() },
                        { value -> tahun = value.toInt(); if (tahun == 0) bulan = 0 }, modifier = Modifier.weight(1f))
                }
            }
            if (grouped.isEmpty()) item { EmptyStateView(text = if (state.transaksiList.isEmpty()) "Belum ada transaksi" else "Tidak ada transaksi sesuai filter") }
            else grouped.forEach { (date, entries) ->
                item(key = "date-$date") { Text(FormatHelper.formatTanggalHeader(entries.first().transaksi.tanggal), fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium) }
                item(key = "group-$date") {
                    Panel(Modifier.fillMaxWidth()) {
                        entries.forEachIndexed { index, row ->
                            if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                            TransactionRow(row, { onDetail(row.transaksi.id) }, showDate = false)
                        }
                    }
                }
            }
        }
    }
}
