package com.indra.catatin.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.room.withTransaction
import com.indra.catatin.data.local.CatatinDatabase
import com.indra.catatin.data.local.entity.KategoriEntity
import com.indra.catatin.data.local.entity.TransaksiDenganKategori
import com.indra.catatin.data.local.entity.TransaksiEntity
import com.indra.catatin.data.preferences.UserPreferencesRepository
import com.indra.catatin.util.FinanceRules
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn

const val PEMASUKAN = "PEMASUKAN"
const val PENGELUARAN = "PENGELUARAN"

data class CatatinUiState(
    val isLoading: Boolean = true,
    val sudahOnboarding: Boolean = false,
    val darkMode: Boolean = false,
    val saldoAwal: Long = 0L,
    val totalPemasukan: Long = 0L,
    val totalPengeluaran: Long = 0L,
    val saldoSaatIni: Long = 0L,
    val transaksiList: List<TransaksiDenganKategori> = emptyList(),
    val kategoriList: List<KategoriEntity> = emptyList()
)

class CatatinViewModel(
    private val database: CatatinDatabase,
    private val userPrefs: UserPreferencesRepository
) : ViewModel() {
    private val transaksiDao = database.transaksiDao()
    private val kategoriDao = database.kategoriDao()

    val uiState: StateFlow<CatatinUiState> = combine(
        userPrefs.preferencesFlow,
        transaksiDao.getAllTransaksiDenganKategori(),
        kategoriDao.getAllKategori()
    ) { prefs, transaksiList, kategoriList ->
        val arusKas = FinanceRules.arusKas(transaksiList)
        CatatinUiState(
            isLoading = false,
            sudahOnboarding = prefs.sudahOnboarding,
            darkMode = prefs.darkMode,
            saldoAwal = prefs.saldoAwal,
            totalPemasukan = arusKas.pemasukan,
            totalPengeluaran = arusKas.pengeluaran,
            saldoSaatIni = FinanceRules.saldo(prefs.saldoAwal, arusKas),
            transaksiList = transaksiList,
            kategoriList = kategoriList
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CatatinUiState())

    fun getTransaksiById(id: Long): Flow<TransaksiDenganKategori?> = transaksiDao.getTransaksiById(id)

    // Suspend agar UI baru berpindah setelah operasi berhasil, bukan sebelum database selesai menyimpan.
    suspend fun simpanOnboarding(saldoAwal: Long) = userPrefs.simpanOnboarding(saldoAwal)
    suspend fun updateDarkMode(enabled: Boolean) = userPrefs.updateDarkMode(enabled)
    suspend fun updateSaldoAwal(saldoBaru: Long) {
        validateBalance(saldoBaru, transaksiDao.getAllTransaksiOnce())
        userPrefs.updateSaldoAwal(saldoBaru)
    }

    private fun validateBalance(saldoAwal: Long, rows: List<TransaksiDenganKategori>) {
        try {
            FinanceRules.saldo(saldoAwal, FinanceRules.arusKas(rows))
        } catch (_: ArithmeticException) {
            throw IllegalArgumentException("Total saldo atau arus kas melampaui batas nilai yang didukung.")
        }
    }

    suspend fun simpanTransaksi(transaksi: TransaksiEntity) = database.withTransaction {
        require(transaksi.nominal > 0) { "Nominal harus lebih besar dari Rp 0." }
        require(transaksi.jenis == PEMASUKAN || transaksi.jenis == PENGELUARAN) { "Jenis transaksi tidak valid." }
        val kategori = requireNotNull(kategoriDao.getKategoriById(transaksi.kategoriId)) { "Kategori tidak ditemukan." }
        require(kategori.jenis == transaksi.jenis) { "Kategori harus sesuai jenis transaksi." }
        val data = transaksi.copy(keterangan = transaksi.keterangan?.trim()?.ifBlank { null })
        val saldoAwal = userPrefs.preferencesFlow.first().saldoAwal
        val candidate = transaksiDao.getAllTransaksiOnce().filterNot { it.transaksi.id == data.id } + TransaksiDenganKategori(data, kategori)
        validateBalance(saldoAwal, candidate)
        if (data.id == 0L) transaksiDao.insertTransaksi(data)
        else check(transaksiDao.updateTransaksi(data) == 1) { "Transaksi tidak ditemukan." }
        Unit
    }

    suspend fun hapusTransaksi(transaksi: TransaksiEntity) = database.withTransaction {
        val saldoAwal = userPrefs.preferencesFlow.first().saldoAwal
        validateBalance(saldoAwal, transaksiDao.getAllTransaksiOnce().filterNot { it.transaksi.id == transaksi.id })
        check(transaksiDao.deleteTransaksi(transaksi) == 1) { "Transaksi tidak ditemukan." }
    }

    suspend fun tambahKategori(nama: String, jenis: String, ikon: String = "category") {
        require(nama.isNotBlank()) { "Nama kategori wajib diisi." }
        require(jenis == PEMASUKAN || jenis == PENGELUARAN) { "Jenis tidak valid." }
        kategoriDao.insertKategori(KategoriEntity(nama = nama.trim(), jenis = jenis, ikon = ikon, isBawaan = false))
    }

    suspend fun updateKategori(kategori: KategoriEntity) = database.withTransaction {
        val aktual = requireNotNull(kategoriDao.getKategoriById(kategori.id)) { "Kategori tidak ditemukan." }
        require(!aktual.isBawaan) { "Kategori bawaan tidak dapat diubah." }
        require(kategori.nama.isNotBlank()) { "Nama kategori wajib diisi." }
        kategoriDao.updateKategori(aktual.copy(nama = kategori.nama.trim()))
    }

    suspend fun hapusKategoriKustom(kategori: KategoriEntity) = kategoriDao.hapusKategoriKustomDenganMigrasi(kategori)

    suspend fun getAllTransaksiUntukExport(): List<TransaksiDenganKategori> = transaksiDao.getAllTransaksiOnce()
}

class CatatinViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CatatinViewModel::class.java)) {
            val appContext = context.applicationContext
            return CatatinViewModel(CatatinDatabase.getDatabase(appContext), UserPreferencesRepository(appContext)) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
