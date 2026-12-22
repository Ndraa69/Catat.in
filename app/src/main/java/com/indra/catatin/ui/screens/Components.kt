package com.indra.catatin.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.indra.catatin.data.local.entity.KategoriEntity
import com.indra.catatin.data.local.entity.TransaksiDenganKategori
import com.indra.catatin.ui.theme.*
import com.indra.catatin.ui.viewmodel.PEMASUKAN
import com.indra.catatin.ui.viewmodel.PENGELUARAN
import com.indra.catatin.util.CategoryIconMapper
import com.indra.catatin.util.FormatHelper
import com.indra.catatin.util.ThousandSeparatorVisualTransformation
import kotlinx.coroutines.CancellationException

internal val cardShape = RoundedCornerShape(16.dp)
internal fun jenisLabel(jenis: String) = if (jenis == PEMASUKAN) "Pemasukan" else "Pengeluaran"
internal fun jenisColor(jenis: String) = if (jenis == PEMASUKAN) EmeraldDark else RedExpense
internal fun digitInput(value: String): String = value.filter { it in '0'..'9' }
internal suspend fun performAction(onError: (String) -> Unit, action: suspend () -> Unit) {
    try { action() } catch (ex: CancellationException) { throw ex }
    catch (ex: Exception) { onError(ex.message ?: "Terjadi kesalahan. Silakan coba lagi.") }
}

@Composable
internal fun PageHeader(title: String, subtitle: String? = null, onBack: (() -> Unit)? = null, end: (@Composable () -> Unit)? = null) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        if (onBack != null) IconButton(onClick = onBack) { Icon(Icons.Rounded.ArrowBack, "Kembali") }
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        end?.invoke()
    }
}

@Composable
internal fun Panel(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Card(modifier = modifier, shape = cardShape, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(16.dp), content = content)
    }
}

@Composable
internal fun CategoryBadge(kategori: KategoriEntity) {
    Surface(shape = RoundedCornerShape(12.dp), color = if (kategori.jenis == PEMASUKAN) EmeraldLightContainer else RedLightContainer) {
        Box(Modifier.size(42.dp), contentAlignment = Alignment.Center) {
            Icon(CategoryIconMapper.getIcon(kategori.ikon), contentDescription = null, tint = jenisColor(kategori.jenis))
        }
    }
}

@Composable
internal fun TransactionRow(item: TransaksiDenganKategori, onClick: () -> Unit, showDate: Boolean = true) {
    val t = item.transaksi
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        CategoryBadge(item.kategori)
        Column(Modifier.weight(1f)) {
            Text(item.kategori.nama, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
            val sub = listOfNotNull(if (showDate) FormatHelper.formatTanggalPendek(t.tanggal) else null, t.keterangan).joinToString(" · ")
            if (sub.isNotBlank()) Text(sub, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Text((if (t.jenis == PEMASUKAN) "+" else "−") + FormatHelper.formatRupiah(t.nominal),
            color = jenisColor(t.jenis), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun JenisSelector(jenis: String, onChange: (String) -> Unit) {
    val items = listOf(PENGELUARAN, PEMASUKAN)
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        items.forEachIndexed { index, item ->
            SegmentedButton(
                selected = jenis == item,
                onClick = { onChange(item) },
                shape = SegmentedButtonDefaults.itemShape(index, items.size),
                label = { Text(jenisLabel(item)) }
            )
        }
    }
}

@Composable
internal fun ChoiceField(label: String, selected: String, options: List<Pair<String, String>>, onSelect: (String) -> Unit, error: String? = null, modifier: Modifier = Modifier) {
    var expanded by remember { mutableStateOf(false) }
    Column(modifier.fillMaxWidth()) {
        Text(label, style = MaterialTheme.typography.labelLarge)
        Spacer(Modifier.height(6.dp))
        Box {
            OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, if (error != null) RedExpense else MaterialTheme.colorScheme.outline)) {
                Text(selected, Modifier.weight(1f), maxLines = 2, overflow = TextOverflow.Ellipsis)
                Icon(Icons.Rounded.KeyboardArrowDown, "Buka pilihan")
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }, modifier = Modifier.heightIn(max = 320.dp)) {
                options.forEach { (value, text) ->
                    DropdownMenuItem(text = { Text(text) }, onClick = { expanded = false; onSelect(value) })
                }
            }
        }
        if (error != null) Text(error, color = RedExpense, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(start = 12.dp, top = 4.dp))
    }
}

@Composable
internal fun NominalField(value: String, onValueChange: (String) -> Unit, label: String = "Nominal", error: String? = null, modifier: Modifier = Modifier) {
    OutlinedTextField(value = value, onValueChange = onValueChange, modifier = modifier.fillMaxWidth(),
        label = { Text(label) }, prefix = { Text("Rp ") }, singleLine = true,
        visualTransformation = ThousandSeparatorVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        isError = error != null, supportingText = if (error != null) ({ Text(error) }) else null,
        shape = RoundedCornerShape(12.dp))
}

@Composable
internal fun EmptyStateView(onAdd: (() -> Unit)? = null, text: String = "Belum ada transaksi") {
    Panel(Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(Icons.Rounded.AccountBalanceWallet, null, tint = EmeraldPrimary, modifier = Modifier.size(44.dp))
            Text(text, fontWeight = FontWeight.SemiBold)
            if (onAdd != null) {
                Text("Mulai catat pemasukan atau pengeluaran pertamamu.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                Button(onClick = onAdd) { Text("Catat transaksi pertama") }
            }
        }
    }
}
