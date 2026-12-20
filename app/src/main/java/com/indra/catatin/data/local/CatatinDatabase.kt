package com.indra.catatin.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.indra.catatin.data.local.dao.KategoriDao
import com.indra.catatin.data.local.dao.TransaksiDao
import com.indra.catatin.data.local.entity.KategoriEntity
import com.indra.catatin.data.local.entity.TransaksiEntity

@Database(
    entities = [KategoriEntity::class, TransaksiEntity::class],
    version = 1,
    exportSchema = false
)
abstract class CatatinDatabase : RoomDatabase() {

    abstract fun kategoriDao(): KategoriDao
    abstract fun transaksiDao(): TransaksiDao

    companion object {
        @Volatile
        private var INSTANCE: CatatinDatabase? = null

        fun getDatabase(context: Context): CatatinDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE?.let { return@synchronized it }
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    CatatinDatabase::class.java,
                    "catatin_database"
                )
                    .addCallback(DatabaseCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback : Callback() {
            override fun onOpen(db: SupportSQLiteDatabase) {
                super.onOpen(db)
                // Isi sinkron sebelum DAO membaca data; juga melengkapi instalasi lama yang kosong.
                db.beginTransaction()
                try {
                    populateKategoriBawaan(db)
                    db.setTransactionSuccessful()
                } finally {
                    db.endTransaction()
                }
            }
        }

        // Daftar yang telah ada di commit pengguna; masih provisional sampai riset pengguna selesai.
        private fun populateKategoriBawaan(db: SupportSQLiteDatabase) {
            val daftarBawaan = listOf(
                // Kategori Pengeluaran Bawaan
                KategoriEntity(nama = "Makanan & Minuman", jenis = "PENGELUARAN", ikon = "restaurant", isBawaan = true),
                KategoriEntity(nama = "Transportasi", jenis = "PENGELUARAN", ikon = "directions_bus", isBawaan = true),
                KategoriEntity(nama = "Belanja", jenis = "PENGELUARAN", ikon = "shopping_bag", isBawaan = true),
                KategoriEntity(nama = "Tagihan & Pulsa", jenis = "PENGELUARAN", ikon = "receipt_long", isBawaan = true),
                KategoriEntity(nama = "Hiburan", jenis = "PENGELUARAN", ikon = "movie", isBawaan = true),
                KategoriEntity(nama = "Lainnya", jenis = "PENGELUARAN", ikon = "category", isBawaan = true),

                // Kategori Pemasukan Bawaan
                KategoriEntity(nama = "Uang Saku / Gaji", jenis = "PEMASUKAN", ikon = "payments", isBawaan = true),
                KategoriEntity(nama = "Beasiswa / Bonus", jenis = "PEMASUKAN", ikon = "card_giftcard", isBawaan = true),
                KategoriEntity(nama = "Usaha / Freelance", jenis = "PEMASUKAN", ikon = "work", isBawaan = true),
                KategoriEntity(nama = "Lainnya", jenis = "PEMASUKAN", ikon = "category", isBawaan = true)
            )
            daftarBawaan.forEach { kategori ->
                db.execSQL(
                    "INSERT INTO kategori (nama, jenis, ikon, isBawaan) " +
                        "SELECT ?, ?, ?, 1 WHERE NOT EXISTS " +
                        "(SELECT 1 FROM kategori WHERE nama = ? AND jenis = ? AND isBawaan = 1)",
                    arrayOf(kategori.nama, kategori.jenis, kategori.ikon, kategori.nama, kategori.jenis)
                )
            }
        }
    }
}