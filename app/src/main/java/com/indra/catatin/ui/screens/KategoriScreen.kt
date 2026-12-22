package com.indra.catatin.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.indra.catatin.data.local.entity.KategoriEntity
import com.indra.catatin.ui.theme.*
import com.indra.catatin.ui.viewmodel.*
import com.indra.catatin.util.FormatHelper
import kotlinx.coroutines.launch

@Composable
fun KategoriScreen(state: CatatinUiState, model: CatatinViewModel, onTransaksiClick: (Long) -> Unit) {
    var jenis by rememberSaveable { mutableStateOf(PENGELUARAN) }
    var editId by rememberSaveable { mutableStateOf<Long?>(null) }
    var showForm by rememberSaveable { mutableStateOf(false) }
    var nama by rememberSaveable { mutableStateOf("") }
    var deleteId by rememberSaveable { mutableStateOf<Long?>(null) }
    var selectedCategoryId by rememberSaveable { mutableStateOf<Long?>(null) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val list = state.kategoriList.filter { it.jenis == jenis }
    val totals = remember(state.transaksiList) { state.transaksiList.groupBy { it.transaksi.kategoriId }.mapValues { (_, value) -> value.sumOf { it.transaksi.nominal } } }
    val editing = state.kategoriList.firstOrNull { it.id == editId }
    val deleting = state.kategoriList.firstOrNull { it.id == deleteId }
    val selectedCategory = state.kategoriList.firstOrNull { it.id == selectedCategoryId }

    if (selectedCategory != null) {
        val categoryTransactions = state.transaksiList.filter { it.transaksi.kategoriId == selectedCategory.id }
        val categoryTotal = categoryTransactions.sumOf { it.transaksi.nominal }
        Column(Modifier.fillMaxSize()) {
            PageHeader(
                title = selectedCategory.nama,
                subtitle = "Rincian ${jenisLabel(selectedCategory.jenis).lowercase()}",
                onBack = { selectedCategoryId = null }
            )
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Panel(Modifier.fillMaxWidth()) {
                        Text("Total ${jenisLabel(selectedCategory.jenis).lowercase()}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            FormatHelper.formatRupiah(categoryTotal),
                            color = jenisColor(selectedCategory.jenis),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text("${categoryTransactions.size} transaksi", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                    }
                }
                if (categoryTransactions.isEmpty()) {
                    item { EmptyStateView(text = "Belum ada transaksi pada kategori ini") }
                } else {
                    items(categoryTransactions, key = { it.transaksi.id }) { item ->
                        Panel(Modifier.fillMaxWidth()) {
                            TransactionRow(item = item, onClick = { onTransaksiClick(item.transaksi.id) })
                        }
                    }
                }
            }
        }
        return
    }

    Column(Modifier.fillMaxSize()) {
        PageHeader("Kelola Kategori", end = {
            Button(onClick = { editId = null; nama = ""; showForm = true; message = null }, enabled = !busy) {
                Icon(Icons.Rounded.Add, null, Modifier.size(18.dp)); Spacer(Modifier.width(4.dp)); Text("Tambah")
            }
        })
        TabRow(selectedTabIndex = if (jenis == PENGELUARAN) 0 else 1, containerColor = MaterialTheme.colorScheme.surface) {
            Tab(selected = jenis == PENGELUARAN, onClick = { jenis = PENGELUARAN }, text = { Text("Pengeluaran") })
            Tab(selected = jenis == PEMASUKAN, onClick = { jenis = PEMASUKAN }, text = { Text("Pemasukan") })
        }
        message?.let { if (!showForm && deleteId == null) Text(it, color = RedExpense, modifier = Modifier.padding(16.dp)) }
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (list.isEmpty()) item { EmptyStateView(text = "Belum ada kategori") }
            items(list, key = { it.id }) { kategori ->
                Panel(Modifier.fillMaxWidth().clickable { selectedCategoryId = kategori.id }) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        CategoryBadge(kategori)
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(kategori.nama, fontWeight = FontWeight.SemiBold)
                            Text(FormatHelper.formatRupiah(totals[kategori.id] ?: 0L), color = jenisColor(kategori.jenis), style = MaterialTheme.typography.bodyMedium)
                        }
                        if (!kategori.isBawaan) {
                            IconButton(onClick = { editId = kategori.id; nama = kategori.nama; showForm = true; message = null }, enabled = !busy) { Icon(Icons.Rounded.Edit, "Ubah ${kategori.nama}") }
                            IconButton(onClick = { deleteId = kategori.id; message = null }, enabled = !busy) { Icon(Icons.Rounded.DeleteOutline, "Hapus ${kategori.nama}", tint = RedExpense) }
                        }
                    }
                }
            }
        }
    }
    if (showForm) {
        AlertDialog(onDismissRequest = { if (!busy) { showForm = false; message = null } },
            title = { Text(if (editId == null) "Tambah Kategori" else "Ubah Kategori") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(jenisLabel(editing?.jenis ?: jenis), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    OutlinedTextField(value = nama, onValueChange = { if (!busy) nama = it }, singleLine = true,
                        label = { Text("Nama kategori") }, isError = nama.isBlank(),
                        supportingText = if (nama.isBlank()) ({ Text("Nama kategori wajib diisi.") }) else null)
                    message?.let { Text(it, color = RedExpense) }
                }
            },
            confirmButton = { TextButton(enabled = nama.isNotBlank() && !busy && (editId == null || editing != null), onClick = {
                busy = true; message = null
                val name = nama
                val target = editing
                val targetJenis = jenis
                scope.launch {
                    performAction({ message = it; busy = false }) {
                        if (target == null) model.tambahKategori(name, targetJenis) else model.updateKategori(target.copy(nama = name))
                        showForm = false; busy = false
                    }
                }
            }) { Text("Simpan") } },
            dismissButton = { TextButton(onClick = { showForm = false; message = null }, enabled = !busy) { Text("Batal") } })
    }
    if (deleting != null) AlertDialog(onDismissRequest = { if (!busy) { deleteId = null; message = null } },
        title = { Text("Hapus kategori?") },
        text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Kategori '${deleting.nama}' akan dihapus. Transaksi terkait dipindahkan ke kategori Lainnya (${jenisLabel(deleting.jenis)}).")
            message?.let { Text(it, color = RedExpense) }
        } },
        confirmButton = { TextButton(enabled = !busy, onClick = {
            busy = true; message = null
            scope.launch { performAction({ message = it; busy = false }) { model.hapusKategoriKustom(deleting); deleteId = null; busy = false } }
        }) { Text("Hapus", color = RedExpense) } },
        dismissButton = { TextButton(enabled = !busy, onClick = { deleteId = null; message = null }) { Text("Batal") } })
}
