package com.indra.catatin.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.indra.catatin.data.local.entity.KategoriEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface KategoriDao {

    @Query("SELECT * FROM kategori ORDER BY isBawaan DESC, nama ASC")
    fun getAllKategori(): Flow<List<KategoriEntity>>

    @Query("SELECT * FROM kategori WHERE jenis = :jenis ORDER BY isBawaan DESC, nama ASC")
    fun getKategoriByJenis(jenis: String): Flow<List<KategoriEntity>>

    @Query("SELECT id FROM kategori WHERE nama = 'Lainnya' AND jenis = :jenis AND isBawaan = 1 LIMIT 1")
    suspend fun getKategoriLainnyaId(jenis: String): Long?

    @Query("SELECT * FROM kategori WHERE id = :id LIMIT 1")
    suspend fun getKategoriById(id: Long): KategoriEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertKategori(kategori: KategoriEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(kategoriList: List<KategoriEntity>)

    @Update
    suspend fun updateKategori(kategori: KategoriEntity)

    @Query("DELETE FROM kategori WHERE id = :id AND isBawaan = 0")
    suspend fun deleteKategoriKustomById(id: Long): Int

    @Query("UPDATE transaksi SET kategoriId = :kategoriTujuanId WHERE kategoriId = :kategoriLamaId")
    suspend fun pindahkanTransaksiKeKategori(kategoriLamaId: Long, kategoriTujuanId: Long)

    @Transaction
    suspend fun hapusKategoriKustomDenganMigrasi(kategori: KategoriEntity) {
        val aktual = requireNotNull(getKategoriById(kategori.id)) { "Kategori tidak ditemukan." }
        require(!aktual.isBawaan) { "Kategori bawaan tidak dapat dihapus." }
        val lainnyaId = requireNotNull(getKategoriLainnyaId(aktual.jenis)) { "Kategori Lainnya tidak tersedia." }
        pindahkanTransaksiKeKategori(
            kategoriLamaId = aktual.id,
            kategoriTujuanId = lainnyaId
        )
        check(deleteKategoriKustomById(aktual.id) == 1)
    }
}