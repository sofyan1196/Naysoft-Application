package com.example.ui.ecosystem

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ecosystem.EcoModuleSettingsEntity
import com.example.data.ecosystem.EcoTransactionEntity
import com.example.printer.EscPosPrinter
import com.example.ui.theme.JetBrainsMono
import com.example.util.formatDateTime
import com.example.util.formatRupiah
import com.example.util.sendWhatsAppMessage
import com.example.util.sharePlainText
import kotlinx.coroutines.launch

fun buildEcoReceiptText(
    tx: EcoTransactionEntity,
    settings: EcoModuleSettingsEntity?,
    paperWidthMm: Int = 58
): String {
    val w = if (paperWidthMm >= 80) 48 else 32
    val divider = "-".repeat(w)
    val eqDivider = "=".repeat(w)

    fun center(text: String): String {
        if (text.length >= w) return text.take(w)
        val pad = (w - text.length) / 2
        return " ".repeat(pad) + text
    }

    fun twoCol(left: String, right: String): String {
        val maxLeft = (w - right.length - 1).coerceAtLeast(4)
        val l = if (left.length > maxLeft) left.take(maxLeft) else left
        val gap = (w - l.length - right.length).coerceAtLeast(1)
        return l + " ".repeat(gap) + right
    }

    val storeName = settings?.storeName?.takeIf { it.isNotBlank() }
        ?: EcosystemMenuSpecs.moduleLabel(tx.moduleCode)
    val address = settings?.address?.trim().orEmpty()
    val phone = settings?.phone?.trim().orEmpty()
    val footer = settings?.receiptFooter?.trim().takeUnless { it.isNullOrBlank() }
        ?: "Terima kasih atas kunjungan Anda!"

    val change = (tx.paidAmount - tx.totalAmount).coerceAtLeast(0L)
    val items = tx.itemsSummary.split(",").map { it.trim() }.filter { it.isNotEmpty() }

    return buildString {
        appendLine(center(storeName))
        if (address.isNotBlank()) appendLine(center(address))
        if (phone.isNotBlank()) appendLine(center("Telp: $phone"))
        appendLine(eqDivider)
        appendLine(twoCol("No. Nota", tx.receiptNo))
        appendLine(twoCol("Tanggal", formatDateTime(tx.createdAt).replace("•", "")))
        appendLine(twoCol("Pelanggan", tx.customerName))
        appendLine(twoCol("Bayar", tx.paymentMethod))
        appendLine(divider)
        if (items.isEmpty()) {
            appendLine(tx.itemsSummary)
        } else {
            items.forEach { line -> appendLine(line) }
        }
        appendLine(divider)
        appendLine(twoCol("TOTAL", formatRupiah(tx.totalAmount)))
        appendLine(twoCol("Diterima", formatRupiah(tx.paidAmount)))
        appendLine(twoCol("Kembalian", formatRupiah(change)))
        if (tx.note.isNotBlank()) {
            appendLine(divider)
            appendLine("Catatan: ${tx.note}")
        }
        appendLine(eqDivider)
        appendLine(center(footer))
    }
}

@Composable
fun EcoReceiptDialog(
    tx: EcoTransactionEntity,
    settings: EcoModuleSettingsEntity?,
    printerMacAddress: String? = null,
    paperWidthMm: Int = 58,
    showSuccessBanner: Boolean = false,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isPrinting by remember { mutableStateOf(false) }

    val receiptText = remember(tx, settings, paperWidthMm) {
        buildEcoReceiptText(tx = tx, settings = settings, paperWidthMm = paperWidthMm)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = if (showSuccessBanner) {
            {
                Icon(
                    Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = Color(0xFF059669),
                    modifier = Modifier.size(38.dp)
                )
            }
        } else null,
        title = {
            Text(
                text = if (showSuccessBanner) "Nota Berhasil Dibuat" else "Nota ${tx.receiptNo}",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = receiptText,
                        fontFamily = JetBrainsMono,
                        fontSize = 11.sp,
                        lineHeight = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceContainerLow)
                            .padding(12.dp)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            sendWhatsAppMessage(context, null, receiptText)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("eco_receipt_wa_btn")
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("WA", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = {
                            sharePlainText(context, "Nota ${tx.receiptNo}", receiptText)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("eco_receipt_share_btn")
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Bagi", maxLines = 1)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            cb?.setPrimaryClip(ClipData.newPlainText("Nota ${tx.receiptNo}", receiptText))
                            Toast.makeText(context, "Teks nota disalin", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("eco_receipt_copy_btn")
                    ) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Salin", maxLines = 1)
                    }
                    Button(
                        enabled = !isPrinting,
                        onClick = {
                            val mac = printerMacAddress?.takeIf { it.isNotBlank() }
                            if (mac == null) {
                                Toast.makeText(
                                    context,
                                    "Printer Bluetooth belum dipilih. Atur di menu POS > Pengaturan Printer, atau gunakan tombol WA/Bagi.",
                                    Toast.LENGTH_LONG
                                ).show()
                                return@Button
                            }
                            isPrinting = true
                            scope.launch {
                                val res = EscPosPrinter.sendBytes(
                                    context = context,
                                    macAddress = mac,
                                    bytes = EscPosPrinter.encodePlainTextReceiptBytes(receiptText)
                                )
                                isPrinting = false
                                res.onSuccess {
                                    Toast.makeText(context, "Nota ${tx.receiptNo} terkirim ke printer", Toast.LENGTH_SHORT).show()
                                }.onFailure { err ->
                                    Toast.makeText(context, err.message ?: "Gagal mencetak nota", Toast.LENGTH_LONG).show()
                                }
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("eco_receipt_print_btn")
                    ) {
                        Icon(Icons.Filled.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (isPrinting) "Cetak..." else "Cetak", maxLines = 1)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Selesai", fontWeight = FontWeight.Bold)
            }
        }
    )
}
