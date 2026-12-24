package com.example.ui.ecosystem

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ecosystem.EcoCategoryEntity
import com.example.data.ecosystem.EcoCustomerEntity
import com.example.data.ecosystem.EcoProductEntity
import com.example.data.ecosystem.EcoSaleLine
import com.example.data.ecosystem.EcoTransactionEntity
import com.example.ui.pos.ModernElevatedCard
import com.example.ui.pos.pressScaleClickable
import com.example.ui.theme.JetBrainsMono
import com.example.util.formatRupiah

@Composable
fun EcoModuleCashierScreen(
    moduleCode: String,
    categories: List<EcoCategoryEntity>,
    products: List<EcoProductEntity>,
    customers: List<EcoCustomerEntity>,
    onCommitSale: (
        lines: List<EcoSaleLine>,
        customerName: String,
        paymentMethod: String,
        paidAmount: Long,
        note: String,
        onDone: (EcoTransactionEntity) -> Unit
    ) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var search by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Semua") }
    val cart = remember { mutableStateMapOf<Long, Int>() }
    var showCheckout by remember { mutableStateOf(false) }
    var receiptTx by remember { mutableStateOf<EcoTransactionEntity?>(null) }

    val categoryNames = remember(categories) { listOf("Semua") + categories.map { it.name }.distinct() }
    val filtered = remember(products, search, selectedCategory) {
        val q = search.trim().lowercase()
        products.filter { p ->
            (selectedCategory == "Semua" || p.categoryName == selectedCategory) &&
                (q.isEmpty() || p.name.lowercase().contains(q) || p.sku.lowercase().contains(q))
        }
    }

    val cartLines = remember(products, cart.toMap()) {
        products.mapNotNull { p ->
            val q = cart[p.id] ?: 0
            if (q > 0) EcoSaleLine(p, q) else null
        }
    }
    val totalItems = cartLines.sumOf { it.qty }
    val totalPrice = cartLines.sumOf { it.product.sellPrice * it.qty }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(modifier = Modifier.fillMaxSize()) {
            EcosystemModuleHeader(
                title = "Kasir ${EcosystemMenuSpecs.moduleLabel(moduleCode).removePrefix("Naysoft ")}",
                subtitle = "Transaksi & potong stok khusus modul ini",
                icon = Icons.Filled.PointOfSale,
                onBack = onBack,
                stat1Label = "Produk",
                stat1Value = "${products.size}",
                stat2Label = "Keranjang",
                stat2Value = "$totalItems item",
                stat3Label = "Subtotal",
                stat3Value = formatRupiah(totalPrice)
            )
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Cari produk atau jasa...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (search.isNotEmpty()) {
                        IconButton(onClick = { search = "" }) {
                            Icon(Icons.Filled.Close, contentDescription = "Bersihkan")
                        }
                    }
                },
                singleLine = true,
                shape = CircleShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                items(categoryNames) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat) }
                    )
                }
            }
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 110.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(filtered.chunked(2), key = { it.joinToString("-") { p -> p.id.toString() } }) { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        pair.forEach { p ->
                            val qty = cart[p.id] ?: 0
                            ModernElevatedCard(
                                shape = RoundedCornerShape(18.dp),
                                elevation = 2.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .pressScaleClickable { cart[p.id] = qty + 1 }
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = MaterialTheme.colorScheme.primaryContainer
                                        ) {
                                            Text(
                                                text = p.categoryName,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                            )
                                        }
                                        if (qty > 0) {
                                            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary) {
                                                Text(
                                                    text = "x$qty",
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White,
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = p.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 2,
                                        minLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (p.trackStock) "Stok: ${formatStockNumber(p.stockQty)} ${p.unit}" else "Jasa / Tanpa Stok",
                                        fontSize = 10.sp,
                                        color = if (p.isLowStock) Color(0xFFDC2626) else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = formatRupiah(p.sellPrice),
                                        fontFamily = JetBrainsMono,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    if (qty > 0) {
                                        Spacer(Modifier.height(6.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            IconButton(
                                                onClick = {
                                                    if (qty <= 1) cart.remove(p.id) else cart[p.id] = qty - 1
                                                }
                                            ) {
                                                Icon(Icons.Filled.Remove, contentDescription = "Kurangi", modifier = Modifier.size(18.dp))
                                            }
                                            Text("$qty", fontWeight = FontWeight.Bold)
                                            IconButton(onClick = { cart[p.id] = qty + 1 }) {
                                                Icon(Icons.Filled.Add, contentDescription = "Tambah", modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }

        if (totalItems > 0) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.primary,
                shadowElevation = 8.dp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .clickable { showCheckout = true }
                    .testTag("eco_cashier_checkout_bar")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.ShoppingCart, contentDescription = null, tint = Color.White)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("$totalItems item dipilih", color = Color.White.copy(alpha = 0.85f), fontSize = 11.sp)
                            Text(formatRupiah(totalPrice), fontFamily = JetBrainsMono, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                    }
                    Text("Bayar →", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showCheckout) {
        var customerName by remember { mutableStateOf("Umum") }
        var paymentMethod by remember { mutableStateOf("Tunai") }
        var paidText by remember { mutableStateOf(totalPrice.toString()) }
        var note by remember { mutableStateOf("") }
        val paidVal = paidText.toLongOrNull() ?: totalPrice
        val change = (paidVal - totalPrice).coerceAtLeast(0L)

        AlertDialog(
            onDismissRequest = { showCheckout = false },
            title = { Text("Konfirmasi Pembayaran") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Total: ${formatRupiah(totalPrice)}",
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("Tunai", "QRIS", "Transfer", "Debit")) { pm ->
                            FilterChip(
                                selected = paymentMethod == pm,
                                onClick = { paymentMethod = pm },
                                label = { Text(pm) }
                            )
                        }
                    }
                    if (customers.isNotEmpty()) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            item {
                                FilterChip(
                                    selected = customerName == "Umum",
                                    onClick = { customerName = "Umum" },
                                    label = { Text("Umum") }
                                )
                            }
                            items(customers.take(6)) { c ->
                                FilterChip(
                                    selected = customerName == c.name,
                                    onClick = { customerName = c.name },
                                    label = { Text(c.name) }
                                )
                            }
                        }
                    }
                    if (paymentMethod == "Tunai") {
                        OutlinedTextField(
                            value = paidText,
                            onValueChange = { paidText = it.filter(Char::isDigit) },
                            label = { Text("Uang Diterima (Rp)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = "Kembalian: ${formatRupiah(change)}",
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF059669)
                        )
                    }
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Catatan (opsional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onCommitSale(cartLines, customerName, paymentMethod, paidVal, note) { tx ->
                        cart.clear()
                        showCheckout = false
                        receiptTx = tx
                    }
                }) { Text("Simpan & Cetak") }
            },
            dismissButton = { TextButton(onClick = { showCheckout = false }) { Text("Batal") } }
        )
    }

    receiptTx?.let { tx ->
        AlertDialog(
            onDismissRequest = { receiptTx = null },
            icon = { Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Color(0xFF059669), modifier = Modifier.size(38.dp)) },
            title = { Text("Transaksi Berhasil") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("No. Nota: ${tx.receiptNo}", fontWeight = FontWeight.Bold)
                    Text("Pelanggan: ${tx.customerName}")
                    Text("Item: ${tx.itemsSummary}", style = MaterialTheme.typography.bodySmall)
                    Text("Metode: ${tx.paymentMethod}")
                    Text("Total: ${formatRupiah(tx.totalAmount)}", fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            },
            confirmButton = {
                Button(onClick = { receiptTx = null }) { Text("Selesai") }
            }
        )
    }
}
