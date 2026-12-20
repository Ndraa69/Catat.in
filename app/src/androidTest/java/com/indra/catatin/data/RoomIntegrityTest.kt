package com.indra.catatin.data

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.indra.catatin.data.local.CatatinDatabase
import com.indra.catatin.data.local.entity.KategoriEntity
import com.indra.catatin.data.local.entity.TransaksiEntity
import com.indra.catatin.ui.viewmodel.PEMASUKAN
import com.indra.catatin.ui.viewmodel.PENGELUARAN
import com.indra.catatin.util.ExportHelper
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RoomIntegrityTest {
    private lateinit var db: CatatinDatabase
    @Before fun open() {
        db = Room.inMemoryDatabaseBuilder(InstrumentationRegistry.getInstrumentation().targetContext, CatatinDatabase::class.java).build()
    }
    @After fun close() { db.close() }

    @Test fun migrateCustomCategoriesByTransactionType() = runBlocking {
        for (jenis in listOf(PEMASUKAN, PENGELUARAN)) {
            val fallbackId = db.kategoriDao().insertKategori(KategoriEntity(nama = "Lainnya", jenis = jenis, ikon = "category", isBawaan = true))
            val customId = db.kategoriDao().insertKategori(KategoriEntity(nama = "Kustom", jenis = jenis, ikon = "category"))
            val target = requireNotNull(db.kategoriDao().getKategoriById(customId))
            val txId = db.transaksiDao().insertTransaksi(TransaksiEntity(jenis = jenis, nominal = 20_000L, kategoriId = customId, tanggal = 1L, keterangan = "uji"))
            db.kategoriDao().hapusKategoriKustomDenganMigrasi(target)
            assertNull(db.kategoriDao().getKategoriById(customId))
            val tx = db.transaksiDao().getAllTransaksiOnce().first { it.transaksi.id == txId }
            assertEquals(fallbackId, tx.transaksi.kategoriId)
            assertEquals(jenis, tx.kategori.jenis)
            assertEquals(20_000L, tx.transaksi.nominal)
        }
    }

    @Test fun protectBuiltInAndReflectRenamedCategory() = runBlocking {
        val fallbackId = db.kategoriDao().insertKategori(KategoriEntity(nama = "Lainnya", jenis = PENGELUARAN, ikon = "category", isBawaan = true))
        val original = requireNotNull(db.kategoriDao().getKategoriById(fallbackId))
        try { db.kategoriDao().hapusKategoriKustomDenganMigrasi(original); fail("Built-in must not be deleted") }
        catch (_: IllegalArgumentException) { }
        assertNotNull(db.kategoriDao().getKategoriById(fallbackId))
        val id = db.kategoriDao().insertKategori(KategoriEntity(nama = "Lama", jenis = PENGELUARAN, ikon = "category"))
        db.transaksiDao().insertTransaksi(TransaksiEntity(jenis = PENGELUARAN, nominal = 25_000L, kategoriId = id, tanggal = 1L, keterangan = "Catatan, \"uji\""))
        db.kategoriDao().updateKategori(requireNotNull(db.kategoriDao().getKategoriById(id)).copy(nama = "Baru"))
        val rows = db.transaksiDao().getAllTransaksiOnce()
        assertEquals("Baru", rows.single().kategori.nama)
        assertTrue(ExportHelper.generateCsv(100_000L, rows).contains("\"Catatan, \"\"uji\"\"\""))
        assertEquals(25_000L, JSONObject(ExportHelper.generateJson(100_000L, rows)).getJSONArray("transaksi").getJSONObject(0).getLong("nominal"))
    }
}
