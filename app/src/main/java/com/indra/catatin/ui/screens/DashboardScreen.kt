package com.indra.catatin.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.indra.catatin.ui.theme.*
import com.indra.catatin.ui.viewmodel.*
import com.indra.catatin.util.FormatHelper
import com.indra.catatin.util.FinanceRules
import java.time.Instant
import java.time.YearMonth
import java.time.ZoneId
import kotlinx.coroutines.delay

private val chartColors = listOf(
    Color(0xFF2563EB), Color(0xFF16A34A), Color(0xFFF59E0B),
    Color(0xFFEA580C), Color(0xFF8B5CF6), Color(0xFF0D9488),
    Color(0xFFDB2777), Color(0xFF64748B)
)

@Composable
fun DashboardScreen(state: CatatinUiState, onAdd: () -> Unit, onDetail: (Long) -> Unit, onRiwayat: () -> Unit) {
    var bulan by remember { mutableStateOf(YearMonth.now()) }
    LaunchedEffect(Unit) { while (true) { bulan = YearMonth.now(); delay(30_000) } }
    val arusKas = remember(state.transaksiList, bulan) { FinanceRules.arusKas(state.transaksiList, bulan) }
    val pengeluaranKategori = remember(state.transaksiList, bulan) {
        val zone = ZoneId.systemDefault()
        state.transaksiList.asSequence()
            .filter { it.transaksi.jenis == PENGELUARAN }
            .filter {
                val date = Instant.ofEpochMilli(it.transaksi.tanggal).atZone(zone)
                YearMonth.from(date) == bulan
            }
            .groupBy { it.kategori.nama }
            .map { (nama, rows) -> nama to rows.sumOf { it.transaksi.nominal } }
            .sortedByDescending { it.second }
    }
    val totalPengeluaran = pengeluaranKategori.sumOf { it.second }
    Column(Modifier.fillMaxSize()) {
        PageHeader("Catat.in", "Ringkasan keuangan")
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 88.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Card(Modifier.fillMaxWidth(), shape = cardShape, colors = CardDefaults.cardColors(containerColor = EmeraldPrimary, contentColor = Color.White)) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Total saldo akumulasi", style = MaterialTheme.typography.bodyMedium)
                    Text(FormatHelper.formatRupiah(state.saldoSaatIni), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                }
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Arus kas", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                IconButton(onClick = { bulan = bulan.minusMonths(1) }) { Icon(Icons.Rounded.ChevronLeft, "Bulan sebelumnya") }
                Text(FormatHelper.formatBulanTahun(bulan), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                IconButton(onClick = { bulan = bulan.plusMonths(1) }) { Icon(Icons.Rounded.ChevronRight, "Bulan berikutnya") }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CashCard("Pemasukan", arusKas.pemasukan, PEMASUKAN, Modifier.weight(1f))
                CashCard("Pengeluaran", arusKas.pengeluaran, PENGELUARAN, Modifier.weight(1f))
            }
            ExpenseAnalytics(pengeluaranKategori, totalPengeluaran)
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Transaksi terbaru", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                if (state.transaksiList.isNotEmpty()) TextButton(onClick = onRiwayat) { Text("Lihat semua") }
            }
            if (state.transaksiList.isEmpty()) EmptyStateView(onAdd)
            else Panel(Modifier.fillMaxWidth()) {
                state.transaksiList.take(4).forEachIndexed { index, item ->
                    if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    TransactionRow(item, { onDetail(item.transaksi.id) })
                }
            }
        }
    }
}

@Composable
private fun ExpenseAnalytics(items: List<Pair<String, Long>>, total: Long) {
    Panel(Modifier.fillMaxWidth()) {
        Text("Analisis pengeluaran", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(4.dp))
        Text("Distribusi pengeluaran berdasarkan kategori pada bulan terpilih.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        if (items.isEmpty() || total <= 0L) {
            Spacer(Modifier.height(12.dp))
            Text("Belum ada pengeluaran pada bulan ini. Tambahkan transaksi untuk melihat pola pengeluaran.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
        } else {
            Spacer(Modifier.height(12.dp))
            Box(Modifier.fillMaxWidth().height(190.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.size(184.dp)) {
                    val stroke = 34.dp.toPx()
                    var start = -90f
                    items.forEachIndexed { index, item ->
                        val sweep = (item.second.toDouble() / total.toDouble() * 360.0).toFloat()
                        drawArc(
                            color = chartColors[index % chartColors.size],
                            startAngle = start,
                            sweepAngle = sweep,
                            useCenter = false,
                            topLeft = Offset(stroke / 2, stroke / 2),
                            size = androidx.compose.ui.geometry.Size(size.width - stroke, size.height - stroke),
                            style = Stroke(width = stroke, cap = StrokeCap.Butt)
                        )
                        start += sweep
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Total", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
                    Text(FormatHelper.formatRupiah(total), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                }
            }
            Spacer(Modifier.height(8.dp))
            items.forEachIndexed { index, item ->
                val share = item.second.toDouble() / total.toDouble() * 100.0
                Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(Modifier.size(10.dp), shape = MaterialTheme.shapes.small, color = chartColors[index % chartColors.size]) {}
                    Spacer(Modifier.width(8.dp))
                    Text(item.first, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                    Text("${"%.1f".format(java.util.Locale("id", "ID"), share)}%", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelMedium)
                    Spacer(Modifier.width(10.dp))
                    Text(FormatHelper.formatRupiah(item.second), fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodySmall)
                }
            }
            val highest = items.first()
            val share = highest.second.toDouble() / total.toDouble() * 100.0
            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            Spacer(Modifier.height(10.dp))
            Text("Insight", fontWeight = FontWeight.SemiBold)
            Text("Kategori ${highest.first} menjadi pengeluaran terbesar, sebesar ${"%.1f".format(java.util.Locale("id", "ID"), share)}% dari total pengeluaran bulan ini.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun CashCard(label: String, nominal: Long, jenis: String, modifier: Modifier) {
    Panel(modifier) {
        Surface(shape = cardShape, color = if (jenis == PEMASUKAN) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer) {
            Icon(if (jenis == PEMASUKAN) Icons.Rounded.ArrowDownward else Icons.Rounded.ArrowUpward, null, tint = jenisColor(jenis), modifier = Modifier.padding(8.dp).size(20.dp))
        }
        Spacer(Modifier.height(8.dp))
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        Text(FormatHelper.formatRupiah(nominal), color = jenisColor(jenis), fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.titleMedium)
    }
}
