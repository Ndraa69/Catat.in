package com.indra.catatin.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.indra.catatin.data.local.CatatinDatabase
import com.indra.catatin.data.local.dao.KategoriDao
import com.indra.catatin.data.local.dao.TransaksiDao
import com.indra.catatin.data.local.entity.KategoriEntity
import com.indra.catatin.data.local.entity.TransaksiDenganKategori
import com.indra.catatin.data.local.entity.TransaksiEntity
import com.indra.catatin.data.preferences.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CatatinUiState(
    val isLoading: Boolean = true,
    val sudahOnboarding: Boolean = false,
    val saldoAwal: Long = 0L,
    val totalPemasukan: Long = 0L,
    val totalPengeluaran: Long = 0L,
    val saldoSaatIni: Long = 0L,
    val transaksiList: List<TransaksiDenganKategori> = emptyList(),
    val kategoriList: List<KategoriEntity> = emptyList()
)

class CatatinViewModel(
    private val transaksiDao: TransaksiDao,
    private val kategoriDao: KategoriDao,
    private val userPrefs: UserPreferencesRepository
) : ViewModel() {

    val uiState: StateFlow<CatatinUiState> = combine(
        userPrefs.sudahOnboardingFlow,
        userPrefs.saldoAwalFlow,
        transaksiDao.getAllTransaksiDenganKategori(),
        kategoriDao.getAllKategori()
    ) { sudahOnboarding, saldoAwal, transaksiList, kategoriList ->
        val totalPemasukan = transaksiList
            .filter { it.transaksi.jenis == "PEMASUKAN" }
            .sumOf { it.transaksi.nominal }

        val totalPengeluaran = transaksiList
            .filter { it.transaksi.jenis == "PENGELUARAN" }
            .sumOf { it.transaksi.nominal }

        val saldoSaatIni = saldoAwal + totalPemasukan - totalPengeluaran

        CatatinUiState(
            isLoading = false,
            sudahOnboarding = sudahOnboarding,
            saldoAwal = saldoAwal,
            totalPemasukan = totalPemasukan,
            totalPengeluaran = totalPengeluaran,
            saldoSaatIni = saldoSaatIni,
            transaksiList = transaksiList,
            kategoriList = kategoriList
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CatatinUiState()
    )

    fun getTransaksiById(id: Long): Flow<TransaksiDenganKategori?> {
        return transaksiDao.getTransaksiById(id)
    }

    fun simpanOnboarding(saldoAwal: Long) {
        viewModelScope.launch {
            userPrefs.simpanOnboarding(saldoAwal)
        }
    }

    fun updateSaldoAwal(saldoBaru: Long) {
        viewModelScope.launch {
            userPrefs.updateSaldoAwal(saldoBaru)
        }
    }

    fun tambahTransaksi(
        jenis: String,
        nominal: Long,
        kategoriId: Long,
        tanggal: Long,
        keterangan: String?
    ) {
        viewModelScope.launch {
            transaksiDao.insertTransaksi(
                TransaksiEntity(
                    jenis = jenis,
                    nominal = nominal,
                    kategoriId = kategoriId,
                    tanggal = tanggal,
                    keterangan = keterangan?.trim()?.ifBlank { null }
                )
            )
        }
    }

    fun updateTransaksi(transaksi: TransaksiEntity) {
        viewModelScope.launch {
            transaksiDao.updateTransaksi(
                transaksi.copy(
                    keterangan = transaksi.keterangan?.trim()?.ifBlank { null }
                )
            )
        }
    }

    fun hapusTransaksi(transaksi: TransaksiEntity) {
        viewModelScope.launch {
            transaksiDao.deleteTransaksi(transaksi)
        }
    }

    fun tambahKategori(nama: String, jenis: String, ikon: String) {
        viewModelScope.launch {
            kategoriDao.insertKategori(
                KategoriEntity(
                    nama = nama.trim(),
                    jenis = jenis,
                    ikon = ikon,
                    isBawaan = false
                )
            )
        }
    }

    fun updateKategori(kategori: KategoriEntity) {
        viewModelScope.launch {
            if (!kategori.isBawaan) {
                kategoriDao.updateKategori(
                    kategori.copy(nama = kategori.nama.trim())
                )
            }
        }
    }

    fun hapusKategoriKustom(kategori: KategoriEntity) {
        viewModelScope.launch {
            kategoriDao.hapusKategoriKustomDenganMigrasi(kategori)
        }
    }

    suspend fun getAllTransaksiUntukExport(): List<TransaksiDenganKategori> {
        return transaksiDao.getAllTransaksiOnce()
    }
}

class CatatinViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CatatinViewModel::class.java)) {
            val appContext = context.applicationContext
            val database = CatatinDatabase.getDatabase(appContext)
            val userPrefs = UserPreferencesRepository(appContext)
            return CatatinViewModel(
                transaksiDao = database.transaksiDao(),
                kategoriDao = database.kategoriDao(),
                userPrefs = userPrefs
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}