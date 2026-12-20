package com.indra.catatin.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.indra.catatin.ui.theme.*
import com.indra.catatin.ui.viewmodel.*
import com.indra.catatin.util.FormatHelper
import com.indra.catatin.util.FinanceRules
import java.time.YearMonth
import kotlinx.coroutines.delay

@Composable
fun DashboardScreen(state: CatatinUiState, onAdd: () -> Unit, onDetail: (Long) -> Unit, onRiwayat: () -> Unit) {
    var bulan by remember { mutableStateOf(YearMonth.now()) }
    LaunchedEffect(Unit) { while (true) { bulan = YearMonth.now(); delay(30_000) } }
    val arusKas = remember(state.transaksiList, bulan) { FinanceRules.arusKas(state.transaksiList, bulan) }
    Column(Modifier.fillMaxSize()) {
        PageHeader("Catat.in", "Ringkasan keuangan")
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 88.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Card(Modifier.fillMaxWidth(), shape = cardShape, colors = CardDefaults.cardColors(containerColor = EmeraldPrimary, contentColor = Color.White)) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Total saldo akumulasi", style = MaterialTheme.typography.bodyMedium)
                    Text(FormatHelper.formatRupiah(state.saldoSaatIni), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text("Saldo berdasarkan catatan lokal, bukan saldo rekening bank.", style = MaterialTheme.typography.bodySmall)
                }
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Arus kas bulan ini", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text(FormatHelper.formatBulanTahun(bulan), color = TextSecondary, style = MaterialTheme.typography.bodySmall)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CashCard("Pemasukan", arusKas.pemasukan, PEMASUKAN, Modifier.weight(1f))
                CashCard("Pengeluaran", arusKas.pengeluaran, PENGELUARAN, Modifier.weight(1f))
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Transaksi terbaru", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                if (state.transaksiList.isNotEmpty()) TextButton(onClick = onRiwayat) { Text("Lihat semua") }
            }
            if (state.transaksiList.isEmpty()) EmptyStateView(onAdd)
            else Panel(Modifier.fillMaxWidth()) {
                state.transaksiList.take(4).forEachIndexed { index, item ->
                    if (index > 0) HorizontalDivider(color = BorderSubtle)
                    TransactionRow(item, { onDetail(item.transaksi.id) })
                }
            }
        }
    }
}

@Composable
private fun CashCard(label: String, nominal: Long, jenis: String, modifier: Modifier) {
    Panel(modifier) {
        Surface(shape = cardShape, color = if (jenis == PEMASUKAN) EmeraldLightContainer else RedLightContainer) {
            Icon(if (jenis == PEMASUKAN) Icons.Rounded.ArrowDownward else Icons.Rounded.ArrowUpward, null, tint = jenisColor(jenis), modifier = Modifier.padding(8.dp).size(20.dp))
        }
        Spacer(Modifier.height(8.dp))
        Text(label, color = TextSecondary, style = MaterialTheme.typography.bodySmall)
        Text(FormatHelper.formatRupiah(nominal), color = jenisColor(jenis), fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.titleMedium)
    }
}
