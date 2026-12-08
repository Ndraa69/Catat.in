package com.indra.catatin.data.local.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(
    tableName = "transaksi",
    foreignKeys = [
        ForeignKey(
            entity = KategoriEntity::class,
            parentColumns = ["id"],
            childColumns = ["kategoriId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [Index(value = ["kategoriId"])]
)
data class TransaksiEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val jenis: String, // "PEMASUKAN" atau "PENGELUARAN"
    val nominal: Long,
    val kategoriId: Long,
    val tanggal: Long, // Epoch milliseconds
    val keterangan: String? = null
)

data class TransaksiDenganKategori(
    @Embedded val transaksi: TransaksiEntity,
    @Relation(
        parentColumn = "kategoriId",
        entityColumn = "id"
    )
    val kategori: KategoriEntity
)