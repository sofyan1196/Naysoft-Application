package com.example.printer

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import android.os.Build
import androidx.core.content.ContextCompat
import com.example.data.local.OpenBillWithItems
import com.example.data.local.PaymentMethod
import com.example.data.local.PricingMode
import com.example.data.local.ProductEntity
import com.example.data.local.ProductVariantEntity
import com.example.data.local.ShiftSessionEntity
import com.example.data.local.StoreSettingsEntity
import com.example.data.local.TransactionWithItems
import com.example.util.formatDateTime
import com.example.util.formatRupiah
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.util.UUID

data class PairedPrinterDevice(
    val name: String,
    val address: String
)

object EscPosPrinter {

    private val SPP_UUID: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")

    // Standard ESC/POS commands
    private val CMD_INIT = byteArrayOf(0x1B, 0x40)
    private val CMD_ALIGN_LEFT = byteArrayOf(0x1B, 0x61, 0x00)
    private val CMD_ALIGN_CENTER = byteArrayOf(0x1B, 0x61, 0x01)
    private val CMD_BOLD_ON = byteArrayOf(0x1B, 0x45, 0x01)
    private val CMD_BOLD_OFF = byteArrayOf(0x1B, 0x45, 0x00)
    private val CMD_SIZE_NORMAL = byteArrayOf(0x1D, 0x21, 0x00)
    private val CMD_SIZE_DOUBLE = byteArrayOf(0x1D, 0x21, 0x11)
    private val CMD_FEED_3 = byteArrayOf(0x1B, 0x64, 0x03)
    private val CMD_CUT = byteArrayOf(0x1D, 0x56, 0x42, 0x00)

    fun hasBluetoothPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.BLUETOOTH_CONNECT
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun requiredPermissions(): Array<String> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            arrayOf(
                Manifest.permission.BLUETOOTH_CONNECT,
                Manifest.permission.BLUETOOTH_SCAN
            )
        } else {
            emptyArray()
        }
    }

    fun getAdapter(context: Context): BluetoothAdapter? {
        val manager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        return manager?.adapter
    }

    @SuppressLint("MissingPermission")
    fun listPairedPrinters(context: Context): Result<List<PairedPrinterDevice>> {
        if (!hasBluetoothPermission(context)) {
            return Result.failure(SecurityException("Izin Bluetooth belum diberikan."))
        }
        val adapter = getAdapter(context)
            ?: return Result.failure(IllegalStateException("Perangkat tidak mendukung Bluetooth."))
        if (!adapter.isEnabled) {
            return Result.failure(IllegalStateException("Aktifkan Bluetooth terlebih dahulu."))
        }
        return try {
            val devices = adapter.bondedDevices.orEmpty().map { dev ->
                PairedPrinterDevice(
                    name = dev.name ?: "Printer Bluetooth",
                    address = dev.address
                )
            }.sortedBy { it.name.lowercase() }
            Result.success(devices)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun lineChars(paperWidthMm: Int): Int = if (paperWidthMm >= 80) 48 else 32

    private fun twoColumns(left: String, right: String, width: Int): String {
        val maxLeft = (width - right.length - 1).coerceAtLeast(4)
        val trimmedLeft = if (left.length > maxLeft) left.take(maxLeft) else left
        val spaces = (width - trimmedLeft.length - right.length).coerceAtLeast(1)
        return trimmedLeft + " ".repeat(spaces) + right
    }

    private fun centerText(text: String, width: Int): String {
        if (text.length >= width) return text.take(width)
        val pad = (width - text.length) / 2
        return " ".repeat(pad) + text
    }

    private fun sanitizeAscii(text: String): String {
        return text.replace("•", "-").replace("—", "-").replace("–", "-")
    }

    private fun encodeLogoRasterBytes(context: Context?, logoUri: String?, paperWidthMm: Int): ByteArray? {
        if (context == null || logoUri.isNullOrBlank()) return null
        return try {
            val uri = Uri.parse(logoUri)
            val original = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream)
            } ?: return null

            val maxWidth = if (paperWidthMm >= 80) 240 else 160
            val scale = (maxWidth.toFloat() / original.width.toFloat()).coerceAtMost(1f)
            val rawW = (original.width * scale).toInt().coerceAtLeast(8)
            val targetW = ((rawW + 7) / 8) * 8 // multiple of 8 for GS v 0
            val targetH = (original.height * scale).toInt().coerceAtLeast(8).coerceAtMost(160)
            val scaled = Bitmap.createScaledBitmap(original, targetW, targetH, true)

            val widthBytes = targetW / 8
            val out = ByteArrayOutputStream()
            // GS v 0 m xL xH yL yH
            out.write(
                byteArrayOf(
                    0x1D, 0x76, 0x30, 0x00,
                    (widthBytes and 0xFF).toByte(),
                    ((widthBytes shr 8) and 0xFF).toByte(),
                    (targetH and 0xFF).toByte(),
                    ((targetH shr 8) and 0xFF).toByte()
                )
            )
            for (y in 0 until targetH) {
                for (bx in 0 until widthBytes) {
                    var b = 0
                    for (bit in 0 until 8) {
                        val px = scaled.getPixel(bx * 8 + bit, y)
                        val alpha = Color.alpha(px)
                        val lum = (Color.red(px) * 0.299 + Color.green(px) * 0.587 + Color.blue(px) * 0.114)
                        val isBlack = alpha > 80 && lum < 165
                        if (isBlack) b = b or (1 shl (7 - bit))
                    }
                    out.write(b)
                }
            }
            if (scaled != original) scaled.recycle()
            original.recycle()
            out.write('\n'.code)
            out.toByteArray()
        } catch (_: Exception) {
            null
        }
    }

    fun formatReceiptText(
        tx: TransactionWithItems,
        settings: StoreSettingsEntity
    ): String {
        val w = lineChars(settings.paperWidthMm)
        val div = "-".repeat(w)
        val t = tx.transaction
        val method = PaymentMethod.safeValueOf(t.paymentMethod)

        return buildString {
            appendLine(centerText(settings.storeName.uppercase(), w))
            if (settings.storeTagline.isNotBlank()) {
                appendLine(centerText(settings.storeTagline, w))
            }
            if (settings.storeAddress.isNotBlank()) {
                appendLine(centerText(settings.storeAddress, w))
            }
            if (settings.storePhone.isNotBlank()) {
                appendLine(centerText("Telp/WA: ${settings.storePhone}", w))
            }
            if (settings.storeInstagram.isNotBlank()) {
                appendLine(centerText("IG: ${settings.storeInstagram}", w))
            }
            appendLine(div)
            val revTag = if (t.revisedCount > 0) " [DIEDIT x${t.revisedCount}]" else ""
            appendLine("No: ${t.receiptNumber}$revTag".take(w))
            if (settings.showTimestamp) {
                appendLine(formatDateTime(t.timestamp).take(w))
            }
            if (settings.showCashier) {
                appendLine(twoColumns("Kasir: ${t.cashierName}", method.shortLabel, w))
            } else {
                appendLine(twoColumns("Metode", method.shortLabel, w))
            }
            if (t.tableLabel.isNotBlank()) {
                appendLine("Meja/Ref: ${t.tableLabel}".take(w))
            }
            if (t.pricingMode == PricingMode.WHOLESALE.name) {
                appendLine("Mode Harga: GROSIR".take(w))
            }
            if (settings.showCustomer && t.customerName.isNotBlank()) {
                appendLine("Pelanggan: ${t.customerName}".take(w))
            }
            appendLine(div)
            tx.items.forEach { item ->
                val title = if (item.variantName.isNotBlank()) "${item.productName} (${item.variantName})" else item.productName
                appendLine(title.take(w))
                if (settings.showSku && item.sku.isNotBlank()) {
                    appendLine("  SKU: ${item.sku}".take(w))
                }
                if (item.isFreeItem) {
                    appendLine(twoColumns("${item.quantity} x GRATIS (Promo)", "Rp 0", w))
                } else {
                    val qtyStr = "${item.quantity} x ${formatRupiah(item.unitSellPrice)}"
                    val lineTotal = formatRupiah(item.unitSellPrice * item.quantity)
                    appendLine(twoColumns(qtyStr, lineTotal, w))
                    if (item.priceTierNote.isNotBlank()) {
                        appendLine("  [${item.priceTierNote}]".take(w))
                    }
                }
                if (settings.showItemNote && item.note.isNotBlank()) {
                    appendLine("  * ${item.note}".take(w))
                }
            }
            appendLine(div)
            appendLine(twoColumns("Subtotal", formatRupiah(t.subtotal), w))
            if (t.discountAmount > 0L) {
                appendLine(twoColumns("Diskon", "-${formatRupiah(t.discountAmount)}", w))
            }
            if (t.taxAmount > 0L) {
                appendLine(twoColumns("Pajak (${settings.taxPercent.toInt()}%)", formatRupiah(t.taxAmount), w))
            }
            appendLine(twoColumns("TOTAL", formatRupiah(t.grandTotal), w))
            appendLine(div)
            when {
                method == PaymentMethod.CASH -> {
                    appendLine(twoColumns("Tunai", formatRupiah(t.cashReceived), w))
                    appendLine(twoColumns("Kembali", formatRupiah(t.changeAmount), w))
                }
                method == PaymentMethod.DEBT -> {
                    appendLine(twoColumns("Dibayar", formatRupiah(t.paidAmount), w))
                    appendLine(twoColumns("Sisa Kasbon", formatRupiah(t.debtBalance), w))
                }
                else -> {
                    appendLine(twoColumns("Bayar (${method.displayName})", formatRupiah(t.grandTotal), w))
                }
            }
            if (t.note.isNotBlank()) {
                appendLine(div)
                appendLine("Catatan: ${t.note}".take(w))
            }
            if (settings.showPaymentInfo && settings.paymentInfoText.isNotBlank()) {
                appendLine(div)
                settings.paymentInfoText.lines().forEach { line ->
                    if (line.isNotBlank()) appendLine(centerText(line.trim(), w))
                }
            }
            appendLine(div)
            settings.receiptFooter.lines().forEach { line ->
                if (line.isNotBlank()) appendLine(centerText(line.trim(), w))
            }
            appendLine(centerText("Powered by Naysoft Kasir", w))
        }.trimEnd()
    }

    fun encodeReceiptBytes(
        tx: TransactionWithItems,
        settings: StoreSettingsEntity,
        context: Context? = null
    ): ByteArray {
        val out = ByteArrayOutputStream()
        val w = lineChars(settings.paperWidthMm)
        val div = "-".repeat(w) + "\n"
        val t = tx.transaction
        val method = PaymentMethod.safeValueOf(t.paymentMethod)

        fun writeText(s: String) = out.write(sanitizeAscii(s).toByteArray(Charsets.ISO_8859_1))

        out.write(CMD_INIT)
        out.write(CMD_ALIGN_CENTER)

        if (settings.showLogo) {
            encodeLogoRasterBytes(context, settings.logoUri, settings.paperWidthMm)?.let {
                out.write(it)
            }
        }

        out.write(CMD_BOLD_ON)
        out.write(CMD_SIZE_DOUBLE)
        writeText("${settings.storeName.take(if (w >= 48) 24 else 16)}\n")
        out.write(CMD_SIZE_NORMAL)
        out.write(CMD_BOLD_OFF)
        if (settings.storeTagline.isNotBlank()) writeText("${settings.storeTagline}\n")
        if (settings.storeAddress.isNotBlank()) writeText("${settings.storeAddress}\n")
        if (settings.storePhone.isNotBlank()) writeText("Telp/WA: ${settings.storePhone}\n")
        if (settings.storeInstagram.isNotBlank()) writeText("IG: ${settings.storeInstagram}\n")

        out.write(CMD_ALIGN_LEFT)
        writeText(div)
        val revTag = if (t.revisedCount > 0) " [DIEDIT x${t.revisedCount}]" else ""
        writeText("No: ${t.receiptNumber}$revTag\n")
        if (settings.showTimestamp) writeText("${formatDateTime(t.timestamp)}\n")
        if (settings.showCashier) {
            writeText(twoColumns("Kasir: ${t.cashierName}", method.shortLabel, w) + "\n")
        } else {
            writeText(twoColumns("Metode", method.shortLabel, w) + "\n")
        }
        if (t.tableLabel.isNotBlank()) writeText("Meja/Ref: ${t.tableLabel}\n")
        if (t.pricingMode == PricingMode.WHOLESALE.name) {
            writeText("Mode Harga: GROSIR\n")
        }
        if (settings.showCustomer && t.customerName.isNotBlank()) {
            writeText("Pelanggan: ${t.customerName}\n")
        }
        writeText(div)

        tx.items.forEach { item ->
            val title = if (item.variantName.isNotBlank()) "${item.productName} (${item.variantName})" else item.productName
            writeText(title.take(w) + "\n")
            if (settings.showSku && item.sku.isNotBlank()) {
                writeText("  SKU: ${item.sku}\n".take(w + 1))
            }
            if (item.isFreeItem) {
                writeText(twoColumns("${item.quantity} x GRATIS (Promo)", "Rp 0", w) + "\n")
            } else {
                val qtyStr = "${item.quantity} x ${formatRupiah(item.unitSellPrice)}"
                val lineTotal = formatRupiah(item.unitSellPrice * item.quantity)
                writeText(twoColumns(qtyStr, lineTotal, w) + "\n")
                if (item.priceTierNote.isNotBlank()) {
                    writeText("  [${item.priceTierNote}]\n".take(w + 1))
                }
            }
            if (settings.showItemNote && item.note.isNotBlank()) {
                writeText("  * ${item.note}".take(w) + "\n")
            }
        }

        writeText(div)
        writeText(twoColumns("Subtotal", formatRupiah(t.subtotal), w) + "\n")
        if (t.discountAmount > 0L) {
            writeText(twoColumns("Diskon", "-${formatRupiah(t.discountAmount)}", w) + "\n")
        }
        if (t.taxAmount > 0L) {
            writeText(twoColumns("Pajak", formatRupiah(t.taxAmount), w) + "\n")
        }
        out.write(CMD_BOLD_ON)
        writeText(twoColumns("TOTAL", formatRupiah(t.grandTotal), w) + "\n")
        out.write(CMD_BOLD_OFF)
        writeText(div)

        when {
            method == PaymentMethod.CASH -> {
                writeText(twoColumns("Tunai", formatRupiah(t.cashReceived), w) + "\n")
                writeText(twoColumns("Kembali", formatRupiah(t.changeAmount), w) + "\n")
            }
            method == PaymentMethod.DEBT -> {
                writeText(twoColumns("Dibayar", formatRupiah(t.paidAmount), w) + "\n")
                writeText(twoColumns("Sisa Kasbon", formatRupiah(t.debtBalance), w) + "\n")
            }
            else -> {
                writeText(twoColumns("Bayar (${method.shortLabel})", formatRupiah(t.grandTotal), w) + "\n")
            }
        }

        if (t.note.isNotBlank()) {
            writeText(div)
            writeText("Catatan: ${t.note}\n".take(w + 1))
        }

        out.write(CMD_ALIGN_CENTER)
        if (settings.showPaymentInfo && settings.paymentInfoText.isNotBlank()) {
            writeText(div)
            settings.paymentInfoText.lines().forEach { line ->
                if (line.isNotBlank()) writeText("${line.trim()}\n")
            }
        }
        writeText(div)
        settings.receiptFooter.lines().forEach { line ->
            if (line.isNotBlank()) writeText("${line.trim()}\n")
        }
        writeText("Powered by Naysoft Kasir\n")
        out.write(CMD_FEED_3)
        out.write(CMD_CUT)
        return out.toByteArray()
    }

    fun formatOpenBillText(bill: OpenBillWithItems, settings: StoreSettingsEntity): String {
        val w = lineChars(settings.paperWidthMm)
        val div = "-".repeat(w)
        return buildString {
            appendLine(centerText(settings.storeName.uppercase(), w))
            appendLine(centerText("*** BILL SEMENTARA ***", w))
            appendLine(div)
            appendLine("Meja/Label: ${bill.bill.label}".take(w))
            if (bill.bill.customerName.isNotBlank()) {
                appendLine("Pelanggan : ${bill.bill.customerName}".take(w))
            }
            appendLine("Waktu     : ${formatDateTime(bill.bill.openedAt)}".take(w))
            appendLine(div)
            bill.items.forEach { item ->
                appendLine(item.productName.take(w))
                appendLine(
                    twoColumns(
                        "${item.quantity} x ${formatRupiah(item.unitSellPrice)}",
                        formatRupiah(item.unitSellPrice * item.quantity),
                        w
                    )
                )
                if (item.note.isNotBlank()) appendLine("  * ${item.note}".take(w))
            }
            appendLine(div)
            appendLine(twoColumns("ESTIMASI TOTAL", formatRupiah(bill.totalAmount), w))
            if (bill.bill.note.isNotBlank()) {
                appendLine(div)
                appendLine("Catatan: ${bill.bill.note}".take(w))
            }
            appendLine(div)
            appendLine(centerText("Belum dibayar / Open Bill", w))
        }.trimEnd()
    }

    fun encodeOpenBillBytes(bill: OpenBillWithItems, settings: StoreSettingsEntity): ByteArray {
        val out = ByteArrayOutputStream()
        fun writeText(s: String) = out.write(sanitizeAscii(s).toByteArray(Charsets.ISO_8859_1))
        out.write(CMD_INIT)
        out.write(CMD_ALIGN_LEFT)
        writeText(formatOpenBillText(bill, settings) + "\n")
        out.write(CMD_FEED_3)
        out.write(CMD_CUT)
        return out.toByteArray()
    }

    fun formatShiftReportText(shift: ShiftSessionEntity, settings: StoreSettingsEntity): String {
        val w = lineChars(settings.paperWidthMm)
        val div = "-".repeat(w)
        return buildString {
            appendLine(centerText(settings.storeName.uppercase(), w))
            appendLine(centerText("LAPORAN TUTUP KASIR (Z-REPORT)", w))
            appendLine(div)
            appendLine("Kasir  : ${shift.cashierName}".take(w))
            appendLine("Buka   : ${formatDateTime(shift.openedAt)}".take(w))
            shift.closedAt?.let { appendLine("Tutup  : ${formatDateTime(it)}".take(w)) }
            appendLine(div)
            appendLine(twoColumns("Modal Awal Laci", formatRupiah(shift.openingCash), w))
            appendLine(twoColumns("Penjualan Tunai", formatRupiah(shift.totalCashSales), w))
            appendLine(twoColumns("Pengeluaran Laci", "-${formatRupiah(shift.totalCashExpenses)}", w))
            appendLine(div)
            appendLine(twoColumns("Kas Seharusnya", formatRupiah(shift.expectedCash), w))
            if (shift.status == "CLOSED") {
                appendLine(twoColumns("Kas Aktual", formatRupiah(shift.actualCash), w))
                val diffLabel = when {
                    shift.cashDifference > 0 -> "Selisih (+Lebih)"
                    shift.cashDifference < 0 -> "Selisih (-Kurang)"
                    else -> "Selisih (Pas)"
                }
                appendLine(twoColumns(diffLabel, formatRupiah(shift.cashDifference), w))
            }
            appendLine(div)
            appendLine(twoColumns("Penj. Non-Tunai", formatRupiah(shift.totalNonCashSales), w))
            if (shift.note.isNotBlank()) {
                appendLine(div)
                appendLine("Catatan: ${shift.note}".take(w))
            }
            appendLine(div)
            appendLine(centerText("Powered by Naysoft Kasir", w))
        }.trimEnd()
    }

    fun encodeShiftReportBytes(shift: ShiftSessionEntity, settings: StoreSettingsEntity): ByteArray {
        val out = ByteArrayOutputStream()
        fun writeText(s: String) = out.write(sanitizeAscii(s).toByteArray(Charsets.ISO_8859_1))
        out.write(CMD_INIT)
        out.write(CMD_ALIGN_LEFT)
        writeText(formatShiftReportText(shift, settings) + "\n")
        out.write(CMD_FEED_3)
        out.write(CMD_CUT)
        return out.toByteArray()
    }

    fun encodeTestPrintBytes(settings: StoreSettingsEntity): ByteArray {
        val out = ByteArrayOutputStream()
        val w = lineChars(settings.paperWidthMm)
        fun writeText(s: String) = out.write(sanitizeAscii(s).toByteArray(Charsets.ISO_8859_1))

        out.write(CMD_INIT)
        out.write(CMD_ALIGN_CENTER)
        out.write(CMD_BOLD_ON)
        writeText("UJI CETAK PRINTER\n")
        writeText("NAYSOFT KASIR\n")
        out.write(CMD_BOLD_OFF)
        writeText("-".repeat(w) + "\n")
        writeText("Toko: ${settings.storeName}\n")
        writeText("Lebar Kertas: ${settings.paperWidthMm}mm ($w kolom)\n")
        writeText("Koneksi Bluetooth: OK!\n")
        writeText("-".repeat(w) + "\n")
        writeText("Siap digunakan untuk cetak struk.\n")
        out.write(CMD_FEED_3)
        out.write(CMD_CUT)
        return out.toByteArray()
    }

    fun formatLabelPreviewText(
        product: ProductEntity,
        variant: ProductVariantEntity?,
        storeName: String,
        showStoreName: Boolean,
        showWholesale: Boolean,
        showBarcode: Boolean,
        paperWidthMm: Int
    ): String {
        val w = lineChars(paperWidthMm)
        val title = if (variant != null) "${product.name} (${variant.name})" else product.name
        val sku = (variant?.sku?.takeIf { it.isNotBlank() } ?: product.sku).ifBlank { "NS-${product.id}" }
        val retail = variant?.sellPrice ?: product.sellPrice
        val wholesale = variant?.wholesalePrice?.takeIf { it > 0 } ?: product.wholesalePrice
        return buildString {
            if (showStoreName && storeName.isNotBlank()) appendLine(centerText(storeName.uppercase(), w))
            appendLine(centerText(title, w))
            appendLine(centerText(formatRupiah(retail) + " / ${product.unit}", w))
            if (showWholesale && wholesale > 0L) {
                appendLine(centerText("Grosir: ${formatRupiah(wholesale)}", w))
            }
            if (showBarcode) {
                appendLine(centerText("|| ||| || |||| |||", w))
                appendLine(centerText(sku, w))
            }
        }.trimEnd()
    }

    fun encodeLabelBytes(
        product: ProductEntity,
        variant: ProductVariantEntity?,
        storeName: String,
        showStoreName: Boolean,
        showWholesale: Boolean,
        showBarcode: Boolean,
        paperWidthMm: Int,
        copies: Int
    ): ByteArray {
        val out = ByteArrayOutputStream()
        val w = lineChars(paperWidthMm)
        fun writeText(s: String) = out.write(sanitizeAscii(s).toByteArray(Charsets.ISO_8859_1))

        val title = if (variant != null) "${product.name} (${variant.name})" else product.name
        val rawSku = (variant?.sku?.takeIf { it.isNotBlank() } ?: product.sku).ifBlank { "NS${product.id}" }
        // Keep ASCII printable chars for CODE128 Set B
        val barcodeData = rawSku.filter { it.code in 32..126 }.take(24).ifBlank { "NS${product.id}" }
        val retail = variant?.sellPrice ?: product.sellPrice
        val wholesale = variant?.wholesalePrice?.takeIf { it > 0 } ?: product.wholesalePrice

        val safeCopies = copies.coerceIn(1, 50)
        repeat(safeCopies) {
            out.write(CMD_INIT)
            out.write(CMD_ALIGN_CENTER)
            if (showStoreName && storeName.isNotBlank()) {
                writeText("${storeName.take(w)}\n")
            }
            out.write(CMD_BOLD_ON)
            writeText("${title.take(w)}\n")
            out.write(CMD_SIZE_DOUBLE)
            writeText("${formatRupiah(retail)}\n")
            out.write(CMD_SIZE_NORMAL)
            out.write(CMD_BOLD_OFF)
            writeText("/ ${product.unit}\n")
            if (showWholesale && wholesale > 0L) {
                writeText("Grosir: ${formatRupiah(wholesale)}\n")
            }
            if (showBarcode) {
                // GS h 60 (height), GS w 2 (width), GS H 2 (HRI below)
                out.write(byteArrayOf(0x1D, 0x68, 0x3C))
                out.write(byteArrayOf(0x1D, 0x77, 0x02))
                out.write(byteArrayOf(0x1D, 0x48, 0x02))
                // CODE128: GS k 73 len '{' 'B' data
                val payload = "{B$barcodeData".toByteArray(Charsets.ISO_8859_1)
                out.write(byteArrayOf(0x1D, 0x6B, 0x49, payload.size.toByte()))
                out.write(payload)
                writeText("\n")
            }
            writeText("-".repeat(w) + "\n")
            out.write(byteArrayOf(0x1B, 0x64, 0x02))
        }
        out.write(CMD_CUT)
        return out.toByteArray()
    }

    fun encodePlainTextReceiptBytes(receiptText: String): ByteArray {
        val out = ByteArrayOutputStream()
        out.write(CMD_INIT)
        out.write(CMD_ALIGN_LEFT)
        val clean = sanitizeAscii(receiptText)
        out.write(clean.toByteArray(Charsets.ISO_8859_1))
        if (!clean.endsWith("\n")) out.write("\n".toByteArray(Charsets.ISO_8859_1))
        out.write(CMD_FEED_3)
        out.write(CMD_CUT)
        return out.toByteArray()
    }

    @SuppressLint("MissingPermission")
    suspend fun sendBytes(
        context: Context,
        macAddress: String,
        bytes: ByteArray
    ): Result<Unit> = withContext(Dispatchers.IO) {
        if (!hasBluetoothPermission(context)) {
            return@withContext Result.failure(SecurityException("Izin Bluetooth belum diberikan."))
        }
        val adapter = getAdapter(context)
            ?: return@withContext Result.failure(IllegalStateException("Perangkat tidak mendukung Bluetooth."))
        if (!adapter.isEnabled) {
            return@withContext Result.failure(IllegalStateException("Bluetooth sedang nonaktif. Silakan aktifkan terlebih dahulu."))
        }
        try {
            val device = adapter.getRemoteDevice(macAddress)
            adapter.cancelDiscovery()
            device.createRfcommSocketToServiceRecord(SPP_UUID).use { socket ->
                socket.connect()
                socket.outputStream.use { stream ->
                    stream.write(bytes)
                    stream.flush()
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(
                IllegalStateException(
                    "Gagal terhubung ke printer ($macAddress). Pastikan printer menyala dan sudah di-pairing."
                )
            )
        }
    }
}
