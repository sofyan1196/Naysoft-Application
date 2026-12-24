package com.example.ui.pos

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BakeryDining
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.local.OpenBillWithItems
import com.example.data.local.PaymentMethod
import com.example.data.local.ProductEntity
import com.example.data.local.ShiftSessionEntity
import com.example.data.local.StoreSettingsEntity
import com.example.data.local.TransactionStatus
import com.example.data.local.TransactionWithItems
import com.example.printer.EscPosPrinter
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.PayCash
import com.example.ui.theme.PayDana
import com.example.ui.theme.PayDebt
import com.example.ui.theme.PayGopay
import com.example.ui.theme.PayOvo
import com.example.ui.theme.PayQris
import com.example.ui.theme.PayShopeePay
import com.example.ui.theme.PayTransfer
import com.example.util.formatDateTime
import com.example.util.formatRupiah
import com.example.util.resolveProductDrawable
import com.example.util.sendWhatsAppMessage

fun categoryIcon(iconKey: String): ImageVector = when (iconKey) {
    "all" -> Icons.Filled.GridView
    "food" -> Icons.Filled.Restaurant
    "drink" -> Icons.Filled.LocalCafe
    "snack" -> Icons.Filled.BakeryDining
    "bundle" -> Icons.Filled.Fastfood
    "grocery" -> Icons.Filled.ShoppingBag
    "service" -> Icons.Filled.Edit
    else -> Icons.Filled.ShoppingBag
}

fun paymentBrandColor(method: PaymentMethod): Color = when (method) {
    PaymentMethod.CASH -> PayCash
    PaymentMethod.QRIS -> PayQris
    PaymentMethod.GOPAY -> PayGopay
    PaymentMethod.DANA -> PayDana
    PaymentMethod.OVO -> PayOvo
    PaymentMethod.SHOPEEPAY -> PayShopeePay
    PaymentMethod.TRANSFER -> PayTransfer
    PaymentMethod.DEBT -> PayDebt
}

@Composable
fun ProductThumbnail(
    product: ProductEntity,
    size: Dp = 76.dp,
    cornerRadius: Dp = 14.dp
) {
    val shape = RoundedCornerShape(cornerRadius)
    val drawableRes = resolveProductDrawable(product.imageKey)

    Box(
        modifier = Modifier
            .size(size)
            .clip(shape)
            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)),
        contentAlignment = Alignment.Center
    ) {
        when {
            !product.customImageUri.isNullOrBlank() -> {
                AsyncImage(
                    model = product.customImageUri,
                    contentDescription = product.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            drawableRes != null -> {
                Image(
                    painter = painterResource(id = drawableRes),
                    contentDescription = product.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            else -> {
                val icon = when {
                    product.imageKey.contains("drink") -> Icons.Filled.LocalCafe
                    product.imageKey.contains("snack") -> Icons.Filled.BakeryDining
                    else -> Icons.Filled.Restaurant
                }
                Icon(
                    imageVector = icon,
                    contentDescription = product.name,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(size * 0.44f)
                )
            }
        }
    }
}

@Composable
fun StockStatusBadge(stock: Int, minStock: Int) {
    val (bg, fg, label) = when {
        stock <= 0 -> Triple(
            MaterialTheme.colorScheme.errorContainer,
            MaterialTheme.colorScheme.onErrorContainer,
            "Habis"
        )
        stock <= minStock -> Triple(
            MaterialTheme.colorScheme.secondaryContainer,
            MaterialTheme.colorScheme.onSecondaryContainer,
            "Menipis ($stock)"
        )
        else -> Triple(
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.onPrimaryContainer,
            "$stock tersedia"
        )
    }
    Surface(shape = CircleShape, color = bg) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun QuantityStepper(
    quantity: Int,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    canIncrement: Boolean = true
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(
            onClick = onDecrement,
            modifier = Modifier.testTag("stepper_minus_button")
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Remove,
                    contentDescription = "Kurangi jumlah",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        AnimatedMoneyText(
            text = "$quantity",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.widthIn(min = 24.dp)
        )
        IconButton(
            onClick = onIncrement,
            enabled = canIncrement,
            modifier = Modifier.testTag("stepper_plus_button")
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(
                        if (canIncrement) {
                            androidx.compose.ui.graphics.Brush.linearGradient(
                                listOf(com.example.ui.theme.EmeraldDeep, com.example.ui.theme.TealPrimary)
                            )
                        } else {
                            androidx.compose.ui.graphics.Brush.linearGradient(
                                listOf(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.surfaceVariant)
                            )
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "Tambah jumlah",
                    tint = if (canIncrement) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
fun CartFloatingBar(
    itemCount: Int,
    subtotal: Long,
    labelPrefix: String = "Bayar",
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    EmeraldHeroBox(
        shape = CircleShape,
        modifier = modifier
            .fillMaxWidth()
            .pressScaleClickable(pressedScale = 0.97f, onClick = onClick)
            .testTag("floating_cart_bar")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = "$itemCount item",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                AnimatedMoneyText(
                    text = formatRupiah(subtotal),
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
            Surface(
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.22f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = labelPrefix,
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White
                    )
                    Spacer(Modifier.width(5.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Lanjut ke pembayaran",
                        tint = com.example.ui.theme.TealGlow,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductOrderBottomSheet(
    product: ProductEntity,
    initialQty: Int,
    initialNote: String,
    allowStockOverflow: Boolean = false,
    onDismiss: () -> Unit,
    onSave: (Int, String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var qty by remember(product.id) { mutableIntStateOf(if (initialQty > 0) initialQty else 1) }
    var note by remember(product.id) { mutableStateOf(initialNote) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ProductThumbnail(product = product, size = 72.dp)
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = product.name,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${formatRupiah(product.sellPrice)} / ${product.unit}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(4.dp))
                    StockStatusBadge(stock = product.stock, minStock = product.minStock)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Tutup")
                }
            }

            if (product.description.isNotBlank()) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = product.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Jumlah Pesanan", style = MaterialTheme.typography.titleMedium)
                QuantityStepper(
                    quantity = qty,
                    onDecrement = { if (qty > 0) qty-- },
                    onIncrement = { if (allowStockOverflow || qty < product.stock) qty++ },
                    canIncrement = allowStockOverflow || qty < product.stock
                )
            }

            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Catatan tambahan (opsional)") },
                placeholder = { Text("Misal: pedas sedang, tanpa es, bungkus") },
                shape = RoundedCornerShape(14.dp),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("product_note_input")
            )

            Spacer(Modifier.height(20.dp))
            Button(
                onClick = { onSave(qty, note) },
                shape = CircleShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("sheet_add_cart_button")
            ) {
                val label = if (qty <= 0) {
                    "Hapus dari Keranjang"
                } else {
                    "Tambahkan • ${formatRupiah(product.sellPrice * qty)}"
                }
                Text(label, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
fun ThermalReceiptDialog(
    transaction: TransactionWithItems,
    settings: StoreSettingsEntity,
    isPrinting: Boolean,
    showSuccessBanner: Boolean = false,
    onPrint: () -> Unit,
    onEdit: (() -> Unit)? = null,
    onVoid: ((String) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var previewWidthMm by remember { mutableIntStateOf(settings.paperWidthMm) }
    var showVoidConfirm by remember { mutableStateOf(false) }
    var voidReason by remember { mutableStateOf("") }

    val receiptSettings = settings.copy(paperWidthMm = previewWidthMm)
    val receiptText = remember(transaction, previewWidthMm, settings) {
        EscPosPrinter.formatReceiptText(transaction, receiptSettings)
    }
    val t = transaction.transaction
    val isVoid = t.status == TransactionStatus.VOID.name

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .widthIn(max = 460.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = if (showSuccessBanner) Icons.Filled.CheckCircle else Icons.Outlined.ReceiptLong,
                            contentDescription = null,
                            tint = if (isVoid) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                text = when {
                                    showSuccessBanner -> "Pembayaran Berhasil"
                                    isVoid -> "Struk Dibatalkan"
                                    else -> "Pratinjau Struk Thermal"
                                },
                                style = MaterialTheme.typography.titleLarge
                            )
                            if (t.revisedCount > 0) {
                                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.secondaryContainer) {
                                    Text(
                                        text = "Diedit ${t.revisedCount}x",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Tutup struk")
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(58, 80).forEach { mm ->
                        val selected = previewWidthMm == mm
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clickable { previewWidthMm = mm },
                            shape = CircleShape,
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLowest,
                            border = BorderStroke(
                                1.dp,
                                if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                            )
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "Kertas ${mm}mm",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(6.dp))

                ThermalPaperCard(
                    paperWidthMm = previewWidthMm,
                    receiptText = receiptText,
                    logoUri = if (settings.showLogo) settings.logoUri else null
                )

                Spacer(Modifier.height(14.dp))

                Button(
                    onClick = onPrint,
                    enabled = !isPrinting,
                    shape = CircleShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("print_receipt_button")
                ) {
                    Icon(Icons.Filled.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isPrinting) "Mencetak..." else "Cetak Bluetooth (${previewWidthMm}mm)",
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                Spacer(Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            sendWhatsAppMessage(context, t.customerPhone.ifBlank { null }, receiptText)
                        },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1F9D55)),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("send_whatsapp_receipt_button")
                    ) {
                        Icon(Icons.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Kirim WA", fontSize = 13.sp)
                    }
                    OutlinedButton(
                        onClick = { sharePlainText(context, "Struk ${t.receiptNumber}", receiptText) },
                        shape = CircleShape,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("share_receipt_button")
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Bagikan", fontSize = 13.sp)
                    }
                }

                if (!isVoid && (onEdit != null || onVoid != null)) {
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (onEdit != null) {
                            OutlinedButton(
                                onClick = onEdit,
                                shape = CircleShape,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("edit_receipt_button")
                            ) {
                                Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Edit Nota")
                            }
                        }
                        if (onVoid != null) {
                            OutlinedButton(
                                onClick = { showVoidConfirm = true },
                                shape = CircleShape,
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("void_receipt_button")
                            ) {
                                Icon(Icons.Filled.DeleteOutline, contentDescription = "Batalkan transaksi", modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Void")
                            }
                        }
                    }
                }

                if (showVoidConfirm && onVoid != null) {
                    Spacer(Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                "Batalkan transaksi & kembalikan stok?",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Spacer(Modifier.height(6.dp))
                            OutlinedTextField(
                                value = voidReason,
                                onValueChange = { voidReason = it },
                                label = { Text("Alasan batal (opsional)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(onClick = { showVoidConfirm = false }) {
                                    Text("Tutup")
                                }
                                Button(
                                    onClick = { onVoid(voidReason) },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                                    shape = CircleShape
                                ) {
                                    Text("Ya, Batalkan")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ThermalPaperCard(
    paperWidthMm: Int,
    receiptText: String,
    logoUri: String? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(if (paperWidthMm >= 80) 1f else 0.92f)
    ) {
        SerratedEdge(isTop = true, color = Color.White)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (!logoUri.isNullOrBlank()) {
                AsyncImage(
                    model = logoUri,
                    contentDescription = "Logo toko pada struk",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(8.dp))
                )
                Spacer(Modifier.height(6.dp))
            }
            Text(
                text = receiptText,
                fontFamily = JetBrainsMono,
                fontSize = if (paperWidthMm >= 80) 9.5.sp else 11.sp,
                lineHeight = if (paperWidthMm >= 80) 14.sp else 16.sp,
                color = Color(0xFF1F2626),
                modifier = Modifier.fillMaxWidth()
            )
        }
        SerratedEdge(isTop = false, color = Color.White)
    }
}

@Composable
fun ShiftZReportDialog(
    shift: ShiftSessionEntity,
    settings: StoreSettingsEntity,
    isPrinting: Boolean,
    onPrint: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val text = remember(shift, settings) { EscPosPrinter.formatShiftReportText(shift, settings) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .widthIn(max = 460.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Laporan Tutup Kasir (Z-Report)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Tutup laporan shift")
                    }
                }
                Spacer(Modifier.height(8.dp))
                ThermalPaperCard(paperWidthMm = settings.paperWidthMm, receiptText = text)
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = onPrint,
                    enabled = !isPrinting,
                    shape = CircleShape,
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Icon(Icons.Filled.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(if (isPrinting) "Mencetak..." else "Cetak Z-Report")
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { sharePlainText(context, "Z-Report ${shift.cashierName}", text) },
                    shape = CircleShape,
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Bagikan Laporan")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OpenBillsBottomSheet(
    bills: List<OpenBillWithItems>,
    onLoadBill: (OpenBillWithItems) -> Unit,
    onPrintBill: (OpenBillWithItems) -> Unit,
    onDeleteBill: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(bottom = 26.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Open Bill / Pesanan Tersimpan", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "${bills.size} pesanan menunggu pembayaran",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Tutup daftar open bill")
                }
            }
            Spacer(Modifier.height(10.dp))
            if (bills.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "Belum ada pesanan tersimpan. Gunakan tombol \"Simpan Bill\" di halaman Checkout untuk menahan pesanan meja.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth().height(340.dp)
                ) {
                    items(bills, key = { it.bill.id }) { bill ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(bill.bill.label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text(
                                            "${bill.totalItems} item • ${formatDateTime(bill.bill.openedAt)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        if (bill.bill.customerName.isNotBlank()) {
                                            Text(
                                                "Pelanggan: ${bill.bill.customerName}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                    Text(
                                        formatRupiah(bill.totalAmount),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = { onLoadBill(bill) },
                                        shape = CircleShape,
                                        modifier = Modifier.weight(1f).height(48.dp)
                                    ) {
                                        Text("Buka di Kasir")
                                    }
                                    OutlinedButton(
                                        onClick = { onPrintBill(bill) },
                                        shape = CircleShape,
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Icon(Icons.Filled.Print, contentDescription = "Cetak bill sementara", modifier = Modifier.size(18.dp))
                                    }
                                    IconButton(onClick = { onDeleteBill(bill.bill.id) }) {
                                        Icon(Icons.Filled.DeleteOutline, contentDescription = "Hapus bill", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SerratedEdge(isTop: Boolean, color: Color) {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(8.dp)
    ) {
        val toothW = 18f
        val count = (size.width / toothW).toInt().coerceAtLeast(4)
        val step = size.width / count
        val path = Path()
        if (isTop) {
            path.moveTo(0f, size.height)
            for (i in 0 until count) {
                val x = i * step
                path.lineTo(x + step / 2f, 0f)
                path.lineTo(x + step, size.height)
            }
            path.close()
        } else {
            path.moveTo(0f, 0f)
            for (i in 0 until count) {
                val x = i * step
                path.lineTo(x + step / 2f, size.height)
                path.lineTo(x + step, 0f)
            }
            path.close()
        }
        drawPath(path, color = color)
    }
}

fun sharePlainText(context: Context, subject: String, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "Bagikan melalui"))
}
