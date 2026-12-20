package com.indra.catatin.util

import com.indra.catatin.data.local.entity.KategoriEntity
import com.indra.catatin.data.local.entity.TransaksiDenganKategori
import com.indra.catatin.data.local.entity.TransaksiEntity
import com.indra.catatin.ui.viewmodel.PEMASUKAN
import com.indra.catatin.ui.viewmodel.PENGELUARAN
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class FinanceRulesTest {
    private fun row(id: Long, jenis: String, nominal: Long, day: String, kategori: String, note: String? = null): TransaksiDenganKategori {
        val category = KategoriEntity(id, kategori, jenis, "category")
        val transaksi = TransaksiEntity(id, jenis, nominal, id, FormatHelper.toEpochMillis(LocalDate.parse(day)), note)
        return TransaksiDenganKategori(transaksi, category)
    }
    private val data = listOf(
        row(1, PEMASUKAN, 850_000, "2026-12-19", "Uang Saku"),
        row(2, PENGELUARAN, 25_000, "2026-12-20", "Makanan", "Makan siang"),
        row(3, PENGELUARAN, 10_000, "2026-11-01", "Transportasi"),
        row(4, PENGELUARAN, 50_000, "2025-12-01", "Tagihan")
    )
    @Test fun accumulatedBalanceAndMonthlyTotals() {
        assertEquals(1_265_000L, FinanceRules.saldo(500_000L, FinanceRules.arusKas(data)))
        assertEquals(ArusKas(850_000L, 25_000L), FinanceRules.arusKas(data, YearMonth.of(2026, 12)))
    }
    @Test fun filtersMonthYearAndQuery() {
        assertEquals(listOf(2L, 1L), FinanceRules.filterRiwayat(data, bulan = 12, tahun = 2026).map { it.transaksi.id })
        assertEquals(listOf(4L), FinanceRules.filterRiwayat(data, jenis = PENGELUARAN, bulan = 12, tahun = 2025).map { it.transaksi.id })
        assertEquals(listOf(2L), FinanceRules.filterRiwayat(data, "SIANG").map { it.transaksi.id })
        assertEquals(listOf(2L), FinanceRules.filterRiwayat(data, "makanan", kategoriId = 2L).map { it.transaksi.id })
    }
    @Test fun localRupiahFormatting() {
        assertEquals("Rp 25.000", FormatHelper.formatRupiah(25_000L))
        assertEquals("-Rp 1.000", FormatHelper.formatRupiah(-1_000L))
        assertEquals("Rp 0", FormatHelper.formatRupiah(0L))
    }
}
