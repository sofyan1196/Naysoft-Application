package com.example.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.annotation.DrawableRes
import com.example.R
import com.example.data.local.TransactionWithItems
import java.net.URLEncoder
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val idLocale = Locale.forLanguageTag("id-ID")
private val rupiahFormat = NumberFormat.getNumberInstance(idLocale)

fun formatRupiah(amount: Long): String {
    val prefix = if (amount < 0) "-Rp " else "Rp "
    return "$prefix${rupiahFormat.format(kotlin.math.abs(amount))}"
}

fun formatNumber(value: Long): String = rupiahFormat.format(value)

fun formatDateTime(millis: Long): String {
    val fmt = SimpleDateFormat("dd MMM yyyy • HH:mm", idLocale)
    return fmt.format(Date(millis))
}

fun formatDateOnly(millis: Long): String {
    val fmt = SimpleDateFormat("dd MMM yyyy", idLocale)
    return fmt.format(Date(millis))
}

fun formatTimeOnly(millis: Long): String {
    val fmt = SimpleDateFormat("HH:mm", idLocale)
    return fmt.format(Date(millis))
}

fun formatDayShort(millis: Long): String {
    val fmt = SimpleDateFormat("EEE", idLocale)
    return fmt.format(Date(millis))
}

@DrawableRes
fun resolveProductDrawable(imageKey: String): Int? = when (imageKey) {
    "nasi_goreng" -> R.drawable.img_food_nasi_goreng
    "kopi_susu" -> R.drawable.img_drink_kopi_susu
    "hero_warung" -> R.drawable.img_hero_warung
    else -> null
}

fun normalizeIndonesianPhone(raw: String): String {
    val digits = raw.filter { it.isDigit() }
    if (digits.isBlank()) return ""
    return when {
        digits.startsWith("62") -> digits
        digits.startsWith("0") -> "62${digits.drop(1)}"
        digits.startsWith("8") -> "62$digits"
        else -> digits
    }
}

fun sharePlainText(context: Context, title: String, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, title)
        putExtra(Intent.EXTRA_TEXT, text)
    }
    try {
        context.startActivity(Intent.createChooser(intent, title))
    } catch (_: Exception) {
        Toast.makeText(context, "Tidak ada aplikasi berbagi yang tersedia.", Toast.LENGTH_SHORT).show()
    }
}

fun sendWhatsAppMessage(context: Context, phone: String?, text: String) {
    val normalized = normalizeIndonesianPhone(phone.orEmpty())
    val encoded = try {
        URLEncoder.encode(text, "UTF-8")
    } catch (_: Exception) {
        Uri.encode(text)
    }
    val url = if (normalized.isNotBlank()) {
        "https://wa.me/$normalized?text=$encoded"
    } else {
        "https://api.whatsapp.com/send?text=$encoded"
    }
    val waIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
    try {
        context.startActivity(waIntent)
    } catch (_: ActivityNotFoundException) {
        sharePlainText(context, "Kirim Nota", text)
    } catch (_: Exception) {
        sharePlainText(context, "Kirim Nota", text)
    }
}

fun buildSalesReportText(
    storeName: String,
    periodLabel: String,
    grossRevenue: Long,
    grossProfit: Long,
    totalExpenses: Long = 0L,
    netProfit: Long = grossProfit - totalExpenses,
    txCount: Int,
    avgTicket: Long,
    activeDebtTotal: Long = 0L,
    byMethod: List<Pair<String, Long>>,
    topProducts: List<Pair<String, Int>>
): String {
    return buildString {
        appendLine("LAPORAN PENJUALAN - $storeName")
        appendLine("Periode: $periodLabel")
        appendLine("================================")
        appendLine("Omzet Penjualan : ${formatRupiah(grossRevenue)}")
        appendLine("Laba Kotor      : ${formatRupiah(grossProfit)}")
        appendLine("Pengeluaran     : ${formatRupiah(totalExpenses)}")
        appendLine("Laba Bersih     : ${formatRupiah(netProfit)}")
        appendLine("Jumlah Transaksi: $txCount struk")
        appendLine("Rata-rata Order : ${formatRupiah(avgTicket)}")
        if (activeDebtTotal > 0L) {
            appendLine("Kasbon Aktif    : ${formatRupiah(activeDebtTotal)}")
        }
        appendLine()
        appendLine("Rincian Metode Bayar:")
        byMethod.forEach { (label, total) ->
            appendLine("- $label: ${formatRupiah(total)}")
        }
        if (topProducts.isNotEmpty()) {
            appendLine()
            appendLine("Produk Terlaris:")
            topProducts.take(5).forEachIndexed { i, (name, qty) ->
                appendLine("${i + 1}. $name ($qty terjual)")
            }
        }
        appendLine()
        appendLine("Dicetak oleh Naysoft Kasir")
    }
}

fun buildCsvReport(transactions: List<TransactionWithItems>): String {
    val header = "No Struk,Waktu,Status,Metode,Pelanggan,Meja,Subtotal,Diskon,Pajak,Total,Laba,Sisa Kasbon,Revisi"
    val fmt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
    val rows = transactions.map { record ->
        val tx = record.transaction
        val profit = (tx.grandTotal - tx.totalCost).coerceAtLeast(0L)
        val cust = tx.customerName.replace(",", " ")
        val table = tx.tableLabel.replace(",", " ")
        "${tx.receiptNumber},${fmt.format(Date(tx.timestamp))},${tx.status},${tx.paymentMethod},$cust,$table,${tx.subtotal},${tx.discountAmount},${tx.taxAmount},${tx.grandTotal},$profit,${tx.debtBalance},${tx.revisedCount}"
    }
    return (listOf(header) + rows).joinToString("\n")
}
