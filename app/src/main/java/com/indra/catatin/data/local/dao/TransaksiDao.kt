package com.indra.catatin.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.indra.catatin.data.local.entity.TransaksiDenganKategori
import com.indra.catatin.data.local.entity.TransaksiEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TransaksiDao {

    @Transaction
    @Query("SELECT * FROM transaksi ORDER BY tanggal DESC, id DESC")
    fun getAllTransaksiDenganKategori(): Flow<List<TransaksiDenganKategori>>

    @Transaction
    @Query("SELECT * FROM transaksi WHERE id = :id LIMIT 1")
    fun getTransaksiById(id: Long): Flow<TransaksiDenganKategori?>

    @Transaction
    @Query("SELECT * FROM transaksi ORDER BY tanggal DESC, id DESC")
    suspend fun getAllTransaksiOnce(): List<TransaksiDenganKategori>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaksi(transaksi: TransaksiEntity): Long

    @Update
    suspend fun updateTransaksi(transaksi: TransaksiEntity)

    @Delete
    suspend fun deleteTransaksi(transaksi: TransaksiEntity)
}