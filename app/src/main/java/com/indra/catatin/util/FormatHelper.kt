package com.indra.catatin.util

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import java.text.NumberFormat
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

object FormatHelper {

    private val localeId: Locale = Locale.forLanguageTag("id-ID")
    private val zoneId: ZoneId = ZoneId.systemDefault()

    private val tanggalLengkapFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy", localeId)
    private val tanggalHeaderFormatter = DateTimeFormatter.ofPattern("EEEE, dd MMM yyyy", localeId)
    private val bulanTahunFormatter = DateTimeFormatter.ofPattern("MMMM yyyy", localeId)

    /**
     * Memformat angka Long menjadi format Rupiah lokal tanpa desimal, contoh: "Rp 25.000"
     */
    fun formatRupiah(nominal: Long): String {
        val formatter = NumberFormat.getNumberInstance(localeId).apply {
            maximumFractionDigits = 0
            minimumFractionDigits = 0
        }
        val prefix = if (nominal < 0) "-Rp " else "Rp "
        return prefix + formatter.format(kotlin.math.abs(nominal))
    }

    /**
     * Memformat angka tanpa simbol Rp, contoh: "25.000"
     */
    fun formatAngkaRibuan(nominal: Long): String {
        val formatter = NumberFormat.getNumberInstance(localeId).apply {
            maximumFractionDigits = 0
            minimumFractionDigits = 0
        }
        return formatter.format(nominal)
    }

    fun formatTanggalPendek(epochMillis: Long): String {
        val date = Instant.ofEpochMilli(epochMillis).atZone(zoneId).toLocalDate()
        return date.format(tanggalLengkapFormatter)
    }

    fun formatTanggalHeader(epochMillis: Long): String {
        val date = Instant.ofEpochMilli(epochMillis).atZone(zoneId).toLocalDate()
        val hariIni = LocalDate.now(zoneId)
        return when (date) {
            hariIni -> "Hari Ini • ${date.format(tanggalLengkapFormatter)}"
            hariIni.minusDays(1) -> "Kemarin • ${date.format(tanggalLengkapFormatter)}"
            else -> date.format(tanggalHeaderFormatter)
        }
    }

    fun formatBulanTahun(yearMonth: YearMonth): String {
        return yearMonth.format(bulanTahunFormatter)
    }

    fun toLocalDate(epochMillis: Long): LocalDate {
        return Instant.ofEpochMilli(epochMillis).atZone(zoneId).toLocalDate()
    }

    fun toEpochMillis(localDate: LocalDate): Long {
        return localDate.atStartOfDay(zoneId).toInstant().toEpochMilli()
    }

    fun getYearMonth(epochMillis: Long): YearMonth {
        val date = toLocalDate(epochMillis)
        return YearMonth.of(date.year, date.month)
    }
}

/**
 * VisualTransformation untuk menyisipkan pemisah titik ribuan otomatis saat mengetik nominal
 * (contoh: "25000" ditampilkan sebagai "25.000" tanpa mengubah nilai digit aslinya).
 */
class ThousandSeparatorVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val digits = text.text
        if (digits.isEmpty()) {
            return TransformedText(AnnotatedString(""), OffsetMapping.Identity)
        }

        val sb = StringBuilder()
        val origToTrans = IntArray(digits.length + 1)
        val transToOrigList = mutableListOf<Int>()

        for (i in digits.indices) {
            origToTrans[i] = sb.length
            val remaining = digits.length - i
            if (i > 0 && remaining % 3 == 0) {
                sb.append('.')
                transToOrigList.add(i)
            }
            sb.append(digits[i])
            transToOrigList.add(i)
        }
        origToTrans[digits.length] = sb.length
        transToOrigList.add(digits.length)

        val formatted = sb.toString()
        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                return origToTrans[offset.coerceIn(0, digits.length)]
            }

            override fun transformedToOriginal(offset: Int): Int {
                return transToOrigList[offset.coerceIn(0, formatted.length)]
            }
        }

        return TransformedText(AnnotatedString(formatted), offsetMapping)
    }
}