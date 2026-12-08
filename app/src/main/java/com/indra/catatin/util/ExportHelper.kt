package com.indra.catatin.util

import com.indra.catatin.data.local.entity.TransaksiDenganKategori
import org.json.JSONArray
import org.json.JSONObject
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

object ExportHelper {

    private val isoDateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        .withZone(ZoneId.systemDefault())

    fun generateCsv(
        saldoAwal: Long,
        transaksiList: List<TransaksiDenganKategori>
    ): String {
        val sb = StringBuilder()
        sb.appendLine("Saldo Awal,$saldoAwal")
        sb.appendLine()
        sb.appendLine("ID,Tanggal,Jenis,Kategori,Nominal,Keterangan")

        for (item in transaksiList) {
            val t = item.transaksi
            val tanggalStr = isoDateFormatter.format(Instant.ofEpochMilli(t.tanggal))
            val kategoriEscaped = escapeCsv(item.kategori.nama)
            val ketEscaped = escapeCsv(t.keterangan ?: "")
            sb.appendLine("${t.id},$tanggalStr,${t.jenis},$kategoriEscaped,${t.nominal},$ketEscaped")
        }
        return sb.toString()
    }

    fun generateJson(
        saldoAwal: Long,
        transaksiList: List<TransaksiDenganKategori>
    ): String {
        val root = JSONObject().apply {
            put("aplikasi", "Catat.in")
            put("dieksportPada", Instant.now().toString())
            put("saldoAwal", saldoAwal)
        }

        val array = JSONArray()
        for (item in transaksiList) {
            val t = item.transaksi
            val obj = JSONObject().apply {
                put("id", t.id)
                put("tanggal", isoDateFormatter.format(Instant.ofEpochMilli(t.tanggal)))
                put("epochMillis", t.tanggal)
                put("jenis", t.jenis)
                put("kategori", item.kategori.nama)
                put("nominal", t.nominal)
                put("keterangan", t.keterangan ?: "")
            }
            array.put(obj)
        }
        root.put("transaksi", array)
        return root.toString(2)
    }

    private fun escapeCsv(value: String): String {
        val needsQuotes = value.contains(",") || value.contains("\"") || value.contains("\n")
        return if (needsQuotes) {
            "\"${value.replace("\"", "\"\"")}\""
        } else {
            value
        }
    }
}