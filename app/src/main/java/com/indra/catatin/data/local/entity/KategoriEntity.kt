package com.indra.catatin.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "kategori")
data class KategoriEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val nama: String,
    val jenis: String, // "PEMASUKAN" atau "PENGELUARAN"
    val ikon: String,
    val isBawaan: Boolean = false
)