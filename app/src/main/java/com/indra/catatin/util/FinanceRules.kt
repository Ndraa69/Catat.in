package com.indra.catatin.util

import com.indra.catatin.data.local.entity.TransaksiDenganKategori
import com.indra.catatin.ui.viewmodel.PEMASUKAN
import com.indra.catatin.ui.viewmodel.PENGELUARAN
import java.time.YearMonth

data class ArusKas(val pemasukan: Long, val pengeluaran: Long)

/** Pure business rules shared by the reactive dashboard and history. */
object FinanceRules {
    fun arusKas(transaksi: List<TransaksiDenganKategori>, periode: YearMonth? = null): ArusKas {
        val data = if (periode == null) transaksi else transaksi.filter { FormatHelper.getYearMonth(it.transaksi.tanggal) == periode }
        return ArusKas(
            pemasukan = data.filter { it.transaksi.jenis == PEMASUKAN }.fold(0L) { sum, item -> Math.addExact(sum, item.transaksi.nominal) },
            pengeluaran = data.filter { it.transaksi.jenis == PENGELUARAN }.fold(0L) { sum, item -> Math.addExact(sum, item.transaksi.nominal) }
        )
    }

    fun saldo(saldoAwal: Long, arusKas: ArusKas): Long = Math.addExact(saldoAwal, Math.subtractExact(arusKas.pemasukan, arusKas.pengeluaran))

    fun filterRiwayat(data: List<TransaksiDenganKategori>, kataKunci: String = "", jenis: String? = null,
                       kategoriId: Long? = null, bulan: Int? = null, tahun: Int? = null): List<TransaksiDenganKategori> {
        val term = kataKunci.trim()
        return data.filter { item ->
            val t = item.transaksi
            val tanggal = FormatHelper.toLocalDate(t.tanggal)
            (term.isEmpty() || item.kategori.nama.contains(term, ignoreCase = true) || t.keterangan.orEmpty().contains(term, ignoreCase = true)) &&
                (jenis == null || t.jenis == jenis) && (kategoriId == null || t.kategoriId == kategoriId) &&
                (bulan == null || tanggal.monthValue == bulan) && (tahun == null || tanggal.year == tahun)
        }.sortedWith(compareByDescending<TransaksiDenganKategori> { it.transaksi.tanggal }.thenByDescending { it.transaksi.id })
    }
}
