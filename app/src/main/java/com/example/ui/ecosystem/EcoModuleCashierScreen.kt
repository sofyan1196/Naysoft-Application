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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ecosystem.EcoCategoryEntity
import com.example.data.ecosystem.EcoCustomerEntity
import com.example.data.ecosystem.EcoModuleSettingsEntity
import com.example.data.ecosystem.EcoProductEntity
import com.example.data.ecosystem.EcoSaleLine
import com.example.data.ecosystem.EcoTransactionEntity
import com.example.ui.pos.ModernElevatedCard
import com.example.ui.pos.pressScaleClickable
import com.example.ui.theme.JetBrainsMono
import com.example.util.formatRupiah
import kotlin.math.roundToLong

private data class ManualCartItem(
    val uid: Long,
    val name: String,
    val price: Long,
    val qty: Int
)

@Composable
fun EcoModuleCashierScreen(
    moduleCode: String,
    categories: List<EcoCategoryEntity>,
    products: List<EcoProductEntity>,
    customers: List<EcoCustomerEntity>,
    moduleSettings: EcoModuleSettingsEntity? = null,
    printerMacAddress: String? = null,
    paperWidthMm: Int = 58,
    onCommitSale: (
        lines: List<EcoSaleLine>,
        customerName: String,
        paymentMethod: String,
        paidAmount: Long,
        note: String,
        discountAmount: Long,
        taxPercent: Double,
        onDone: (EcoTransactionEntity) -> Unit
    ) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var search by remember(moduleCode) { mutableStateOf("") }
    var selectedCategory by remember(moduleCode) { mutableStateOf("Semua") }
    val cart = remember(moduleCode) { mutableStateMapOf<Long, Int>() }
    val manualItems = remember(moduleCode) { mutableStateListOf<ManualCartItem>() }
    var showManualDialog by remember { mutableStateOf(false) }
    var showCheckout by remember { mutableStateOf(false) }
    var receiptTx by remember { mutableStateOf<EcoTransactionEntity?>(null) }

    val categoryNames = remember(categories, products) {
        val fromCats = categories.map { it.name }
        val fromProds = products.map { it.categoryName }.filter { it.isNotBlank() }
        listOf("Semua") + (fromCats + fromProds).distinct()
    }
    val effectiveCategory = if (selectedCategory in categoryNames) selectedCategory else "Semua"

    val filtered = remember(products, search, effectiveCategory) {
        val q = search.trim().lowercase()
        products.filter { p ->
            (effectiveCategory == "Semua" || p.categoryName == effectiveCategory) &&
                (q.isEmpty() || p.name.lowercase().contains(q) || p.sku.lowercase().contains(q))
        }
    }

    val productLines = remember(products, cart.toMap()) {
        products.mapNotNull { p ->
            val q = cart[p.id] ?: 0
            if (q > 0) EcoSaleLine(p, q) else null
        }
    }
    val manualLines = remember(manualItems.toList(), moduleCode) {
        manualItems.map { item ->
            EcoSaleLine(
                product = EcoProductEntity(
                    id = 0L,
                    moduleCode = moduleCode,
                    name = item.name,
                    sku = "MANUAL",
                    categoryName = "Manual",
                    costPrice = 0L,
                    sellPrice = item.price,
                    stockQty = 0.0,
                    trackStock = false,
                    unit = "item"
                ),
                qty = item.qty
            )
        }
    }
    val cartLines = remember(productLines, manualLines) { productLines + manualLines }
    val totalItems = cartLines.sumOf { it.qty }
    val totalPrice = cartLines.sumOf { it.product.sellPrice * it.qty }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(modifier = Modifier.fillMaxSize()) {
            EcosystemModuleHeader(
                title = "Kasir ${EcosystemMenuSpecs.moduleLabel(moduleCode).removePrefix("Naysoft ")}",
                subtitle = "Pilih produk atau tambah item manual untuk buat nota",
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
                placeholder = { Text("Cari produk, jasa, atau SKU...") },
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
                item {
                    AssistChip(
                        onClick = { showManualDialog = true },
                        label = { Text("+ Item Manual") },
                        leadingIcon = {
                            Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        modifier = Modifier.testTag("eco_cashier_add_manual_btn")
                    )
                }
                items(categoryNames) { cat ->
                    FilterChip(
                        selected = effectiveCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat) }
                    )
                }
            }
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 120.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                if (manualItems.isNotEmpty()) {
                    item(key = "manual_header") {
                        Text(
                            text = "Item Manual (${manualItems.size})",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    items(manualItems, key = { "manual_${it.uid}" }) { m ->
                        ModernElevatedCard(shape = RoundedCornerShape(14.dp), elevation = 1.dp) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(m.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "${m.qty} x ${formatRupiah(m.price)} = ${formatRupiah(m.price * m.qty)}",
                                        fontFamily = JetBrainsMono,
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                IconButton(onClick = { manualItems.removeAll { it.uid == m.uid } }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Hapus item manual", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }

                if (filtered.isEmpty()) {
                    item(key = "empty_products") {
                        ModernElevatedCard(shape = RoundedCornerShape(20.dp), elevation = 1.dp) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    Icons.Filled.PointOfSale,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(36.dp)
                                )
                                Text(
                                    text = if (products.isEmpty()) {
                                        "Belum ada produk di modul ini"
                                    } else {
                                        "Produk tidak ditemukan untuk filter ini"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "Tambahkan produk lewat menu Produk, atau buat nota cepat menggunakan Item Manual.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (search.isNotBlank() || effectiveCategory != "Semua") {
                                        OutlinedButton(onClick = {
                                            search = ""
                                            selectedCategory = "Semua"
                                        }) {
                                            Text("Reset Filter")
                                        }
                                    }
                                    Button(onClick = { showManualDialog = true }) {
                                        Text("+ Item Manual")
                                    }
                                }
                            }
                        }
                    }
                } else {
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
                                                    text = p.categoryName.ifBlank { "Umum" },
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
                    Text("Buat Nota →", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showManualDialog) {
        var name by remember { mutableStateOf("") }
        var priceText by remember { mutableStateOf("") }
        var qtyText by remember { mutableStateOf("1") }
        AlertDialog(
            onDismissRequest = { showManualDialog = false },
            title = { Text("Tambah Item Manual") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "Cocok untuk jasa tambahan, biaya khusus, atau barang yang belum masuk katalog.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Nama Item / Jasa") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { priceText = it.filter(Char::isDigit) },
                        label = { Text("Harga Satuan (Rp)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = qtyText,
                        onValueChange = { qtyText = it.filter(Char::isDigit) },
                        label = { Text("Jumlah") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = name.isNotBlank() && (priceText.toLongOrNull() ?: 0L) > 0L,
                    onClick = {
                        val qty = (qtyText.toIntOrNull() ?: 1).coerceAtLeast(1)
                        val price = priceText.toLongOrNull() ?: 0L
                        manualItems.add(
                            ManualCartItem(
                                uid = System.nanoTime(),
                                name = name.trim(),
                                price = price,
                                qty = qty
                            )
                        )
                        showManualDialog = false
                    }
                ) { Text("Masukkan") }
            },
            dismissButton = {
                TextButton(onClick = { showManualDialog = false }) { Text("Batal") }
            }
        )
    }

    if (showCheckout) {
        val taxPercent = (moduleSettings?.taxPercent ?: 0.0).coerceAtLeast(0.0)
        val initialTaxVal = if (taxPercent > 0.0) (totalPrice * (taxPercent / 100.0)).roundToLong() else 0L
        val initialGrandTotal = totalPrice + initialTaxVal
        var customerName by remember { mutableStateOf("Umum") }
        var paymentMethod by remember { mutableStateOf("Tunai") }
        var discountText by remember { mutableStateOf("") }
        var paidText by remember { mutableStateOf(initialGrandTotal.toString()) }
        var note by remember { mutableStateOf("") }

        val discountVal = (discountText.toLongOrNull() ?: 0L).coerceIn(0L, totalPrice)
        val afterDiscount = (totalPrice - discountVal).coerceAtLeast(0L)
        val taxVal = if (taxPercent > 0.0) (afterDiscount * (taxPercent / 100.0)).roundToLong() else 0L
        val grandTotal = afterDiscount + taxVal

        val paidVal = if (paymentMethod == "Tunai") {
            paidText.toLongOrNull() ?: 0L
        } else {
            grandTotal
        }
        val isCashSufficient = paymentMethod != "Tunai" || paidVal >= grandTotal
        val change = (paidVal - grandTotal).coerceAtLeast(0L)

        AlertDialog(
            onDismissRequest = { showCheckout = false },
            title = { Text("Konfirmasi & Buat Nota") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            cartLines.forEach { line ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        "${line.qty}x ${line.product.name}",
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        formatRupiah(line.product.sellPrice * line.qty),
                                        fontFamily = JetBrainsMono,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                            HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Subtotal", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(formatRupiah(totalPrice), fontFamily = JetBrainsMono, style = MaterialTheme.typography.bodySmall)
                            }
                            if (discountVal > 0L) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Diskon", style = MaterialTheme.typography.bodySmall, color = Color(0xFFDC2626))
                                    Text("- ${formatRupiah(discountVal)}", fontFamily = JetBrainsMono, style = MaterialTheme.typography.bodySmall, color = Color(0xFFDC2626))
                                }
                            }
                            if (taxVal > 0L) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Pajak (${taxPercent.toInt()}%)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("+ ${formatRupiah(taxVal)}", fontFamily = JetBrainsMono, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Total Bayar", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    formatRupiah(grandTotal),
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    Text("Metode Pembayaran", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("Tunai", "QRIS", "Transfer", "Debit")) { pm ->
                            FilterChip(
                                selected = paymentMethod == pm,
                                onClick = {
                                    paymentMethod = pm
                                    if (pm == "Tunai" && (paidText.toLongOrNull() ?: 0L) < grandTotal) {
                                        paidText = grandTotal.toString()
                                    }
                                },
                                label = { Text(pm) }
                            )
                        }
                    }

                    Text("Pelanggan", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    if (customers.isNotEmpty()) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            item {
                                FilterChip(
                                    selected = customerName == "Umum",
                                    onClick = { customerName = "Umum" },
                                    label = { Text("Umum") }
                                )
                            }
                            items(customers.take(8)) { c ->
                                FilterChip(
                                    selected = customerName == c.name,
                                    onClick = { customerName = c.name },
                                    label = { Text(c.name) }
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = customerName,
                        onValueChange = { customerName = it },
                        label = { Text("Nama di Nota") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = discountText,
                        onValueChange = { discountText = it.filter(Char::isDigit) },
                        label = { Text("Diskon (Rp, opsional)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (paymentMethod == "Tunai") {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            val presets = listOf(
                                "Uang Pas" to grandTotal,
                                "20rb" to 20_000L,
                                "50rb" to 50_000L,
                                "100rb" to 100_000L
                            ).filter { it.second >= grandTotal || it.first == "Uang Pas" }
                            items(presets) { (label, amt) ->
                                AssistChip(
                                    onClick = { paidText = amt.toString() },
                                    label = { Text(label) }
                                )
                            }
                        }
                        OutlinedTextField(
                            value = paidText,
                            onValueChange = { paidText = it.filter(Char::isDigit) },
                            label = { Text("Uang Diterima (Rp)") },
                            isError = !isCashSufficient,
                            supportingText = if (!isCashSufficient) {
                                { Text("Kurang ${formatRupiah(grandTotal - paidVal)}") }
                            } else null,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (isCashSufficient) {
                            Text(
                                text = "Kembalian: ${formatRupiah(change)}",
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF059669)
                            )
                        }
                    }

                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Catatan Nota (opsional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = isCashSufficient,
                    onClick = {
                        onCommitSale(
                            cartLines,
                            customerName,
                            paymentMethod,
                            paidVal,
                            note,
                            discountVal,
                            taxPercent
                        ) { tx ->
                            cart.clear()
                            manualItems.clear()
                            showCheckout = false
                            receiptTx = tx
                        }
                    },
                    modifier = Modifier.testTag("eco_cashier_submit_btn")
                ) { Text("Buat Nota") }
            },
            dismissButton = { TextButton(onClick = { showCheckout = false }) { Text("Batal") } }
        )
    }

    receiptTx?.let { tx ->
        EcoReceiptDialog(
            tx = tx,
            settings = moduleSettings,
            printerMacAddress = printerMacAddress,
            paperWidthMm = paperWidthMm,
            showSuccessBanner = true,
            onDismiss = { receiptTx = null }
        )
    }
}
