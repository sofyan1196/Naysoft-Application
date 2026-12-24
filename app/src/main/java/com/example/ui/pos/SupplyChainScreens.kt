package com.example.ui.pos

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.CanvasItemEntity
import com.example.data.local.CanvasSessionWithItems
import com.example.data.local.ConsignmentEntity
import com.example.data.local.CustomerEntity
import com.example.data.local.PreOrderItemEntity
import com.example.data.local.PreOrderStatus
import com.example.data.local.PreOrderWithItems
import com.example.data.local.ProductEntity
import com.example.data.local.SupplierEntity
import com.example.data.local.SupplierPurchaseItemEntity
import com.example.data.local.SupplierPurchaseWithItems
import com.example.util.formatDateOnly
import com.example.util.formatDateTime
import com.example.util.formatRupiah
import com.example.util.sendWhatsAppMessage

// ============================================================
// 1. SUPPLIERS & PURCHASES (Pembelian Stok Masuk)
// ============================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SuppliersAndPurchasesScreen(
    suppliers: List<SupplierEntity>,
    purchases: List<SupplierPurchaseWithItems>,
    products: List<ProductEntity>,
    onSaveSupplier: (SupplierEntity) -> Unit,
    onDeleteSupplier: (SupplierEntity) -> Unit,
    onRecordPurchase: (SupplierEntity, List<SupplierPurchaseItemEntity>, Long, String) -> Unit,
    onMarkPaid: (SupplierPurchaseWithItems) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var selectedTab by remember { mutableIntStateOf(0) }
    var showSupplierDialog by remember { mutableStateOf(false) }
    var editingSupplier by remember { mutableStateOf<SupplierEntity?>(null) }
    var showPurchaseDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pembelian & Supplier") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (selectedTab == 0) showPurchaseDialog = true
                    else { editingSupplier = null; showSupplierDialog = true }
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier.testTag("supplier_fab")
            ) { Icon(Icons.Filled.Add, contentDescription = "Tambah") }
        },
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Pembelian (${purchases.size})") })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Supplier (${suppliers.size})") })
            }
            if (selectedTab == 0) {
                LazyColumn(contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 92.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (purchases.isEmpty()) {
                        item { Text("Belum ada riwayat pembelian stok.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    }
                    items(purchases, key = { it.purchase.id }) { record ->
                        val p = record.purchase
                        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text(p.invoiceNumber, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    MiniBadge(
                                        text = if (p.status == "PAID") "Lunas" else "Tempo/Hutang",
                                        bg = if (p.status == "PAID") MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.secondaryContainer,
                                        fg = if (p.status == "PAID") MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                                Text("${p.supplierName} • ${formatDateTime(p.timestamp)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                record.items.forEach { it ->
                                    Text("• ${it.productName}: ${it.quantity} x ${formatRupiah(it.unitCost)}", style = MaterialTheme.typography.bodySmall)
                                }
                                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text("Total: ${formatRupiah(p.totalAmount)}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    if (p.status != "PAID") {
                                        TextButton(onClick = { onMarkPaid(record) }) { Text("Tandai Lunas") }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                LazyColumn(contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 92.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(suppliers, key = { it.id }) { s ->
                        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                            Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(s.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    if (s.phone.isNotBlank()) Text("Telp/WA: ${s.phone}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                    if (s.address.isNotBlank()) Text(s.address, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                TextButton(onClick = { editingSupplier = s; showSupplierDialog = true }) { Text("Edit") }
                                IconButton(onClick = { onDeleteSupplier(s) }) {
                                    Icon(Icons.Filled.DeleteOutline, contentDescription = "Hapus supplier", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSupplierDialog) {
        var name by remember { mutableStateOf(editingSupplier?.name.orEmpty()) }
        var phone by remember { mutableStateOf(editingSupplier?.phone.orEmpty()) }
        var address by remember { mutableStateOf(editingSupplier?.address.orEmpty()) }
        AlertDialog(
            onDismissRequest = { showSupplierDialog = false },
            title = { Text(if (editingSupplier == null) "Supplier Baru" else "Edit Supplier") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nama Supplier *") }, singleLine = true)
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("No. Telepon / WA") }, singleLine = true)
                    OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Alamat") }, maxLines = 2)
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (name.isNotBlank()) {
                        onSaveSupplier(SupplierEntity(id = editingSupplier?.id ?: 0L, name = name.trim(), phone = phone.trim(), address = address.trim()))
                        showSupplierDialog = false
                    }
                }, shape = CircleShape) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showSupplierDialog = false }) { Text("Batal") } }
        )
    }

    if (showPurchaseDialog) {
        var selectedSup by remember { mutableStateOf(suppliers.firstOrNull()) }
        var selectedProd by remember { mutableStateOf(products.firstOrNull { it.trackStock && !it.isBundle }) }
        var qty by remember { mutableStateOf("10") }
        var unitCost by remember { mutableStateOf(selectedProd?.costPrice?.toString().orEmpty()) }
        var paidText by remember { mutableStateOf("") }
        var note by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showPurchaseDialog = false },
            title = { Text("Catat Pembelian Stok Masuk") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (suppliers.isEmpty()) {
                        Text("Tambahkan supplier terlebih dahulu di tab Supplier.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    } else {
                        Text("Pilih Supplier:", style = MaterialTheme.typography.labelSmall)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(suppliers, key = { it.id }) { s ->
                                FilterChip(selected = selectedSup?.id == s.id, onClick = { selectedSup = s }, label = { Text(s.name, maxLines = 1) })
                            }
                        }
                        Text("Pilih Produk:", style = MaterialTheme.typography.labelSmall)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(products.filter { it.trackStock && !it.isBundle }, key = { it.id }) { p ->
                                FilterChip(
                                    selected = selectedProd?.id == p.id,
                                    onClick = { selectedProd = p; unitCost = p.costPrice.toString() },
                                    label = { Text(p.name, maxLines = 1) }
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = qty, onValueChange = { qty = it.filter { c -> c.isDigit() } }, label = { Text("Qty") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(0.6f))
                            OutlinedTextField(value = unitCost, onValueChange = { unitCost = it.filter { c -> c.isDigit() } }, label = { Text("Harga Beli") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                        }
                        val estTotal = (qty.toIntOrNull() ?: 0) * (unitCost.toLongOrNull() ?: 0L)
                        Text("Total Tagihan: ${formatRupiah(estTotal)}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        OutlinedTextField(value = paidText, onValueChange = { paidText = it.filter { c -> c.isDigit() } }, label = { Text("Dibayar (kosong = lunas)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                        OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Catatan PO") }, singleLine = true)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val sup = selectedSup ?: return@Button
                        val prod = selectedProd ?: return@Button
                        val q = qty.toIntOrNull() ?: 0
                        val c = unitCost.toLongOrNull() ?: 0L
                        if (q > 0 && c >= 0L) {
                            val total = q * c
                            val paid = if (paidText.isBlank()) total else (paidText.toLongOrNull() ?: 0L)
                            onRecordPurchase(sup, listOf(SupplierPurchaseItemEntity(purchaseId = 0, productId = prod.id, productName = prod.name, quantity = q, unitCost = c)), paid, note)
                            showPurchaseDialog = false
                        }
                    },
                    enabled = suppliers.isNotEmpty() && selectedProd != null,
                    shape = CircleShape
                ) { Text("Simpan & Tambah Stok") }
            },
            dismissButton = { TextButton(onClick = { showPurchaseDialog = false }) { Text("Batal") } }
        )
    }
}

// ============================================================
// 2. PRE-ORDERS (PO Barang Pelanggan + DP)
// ============================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PreOrdersScreen(
    storeName: String,
    preOrders: List<PreOrderWithItems>,
    products: List<ProductEntity>,
    customers: List<CustomerEntity>,
    onSavePreOrder: (String, String, Long?, List<PreOrderItemEntity>, Long, Long?, String) -> Unit,
    onUpdateStatus: (Long, PreOrderStatus) -> Unit,
    onConvertToCart: (PreOrderWithItems) -> Unit,
    onDeletePreOrder: (Long) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    var showCreate by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pre-Order (PO) Barang") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showCreate = true }, containerColor = MaterialTheme.colorScheme.primary, contentColor = Color.White, shape = CircleShape) {
                Icon(Icons.Filled.Add, contentDescription = "Buat Pre-Order")
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 92.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(preOrders, key = { it.preOrder.id }) { record ->
                val po = record.preOrder
                val st = PreOrderStatus.safeValueOf(po.status)
                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("${po.poNumber} • ${po.customerName}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            MiniBadge(
                                text = st.label,
                                bg = when (st) {
                                    PreOrderStatus.READY -> MaterialTheme.colorScheme.tertiaryContainer
                                    PreOrderStatus.COMPLETED -> MaterialTheme.colorScheme.primaryContainer
                                    PreOrderStatus.CANCELLED -> MaterialTheme.colorScheme.errorContainer
                                    else -> MaterialTheme.colorScheme.secondaryContainer
                                },
                                fg = when (st) {
                                    PreOrderStatus.READY -> MaterialTheme.colorScheme.onTertiaryContainer
                                    PreOrderStatus.COMPLETED -> MaterialTheme.colorScheme.onPrimaryContainer
                                    PreOrderStatus.CANCELLED -> MaterialTheme.colorScheme.onErrorContainer
                                    else -> MaterialTheme.colorScheme.onSecondaryContainer
                                }
                            )
                        }
                        record.items.forEach { it -> Text("• ${it.quantity}x ${it.productName} (${formatRupiah(it.unitSellPrice)})", style = MaterialTheme.typography.bodySmall) }
                        Text("Total: ${formatRupiah(po.totalAmount)} • DP: ${formatRupiah(po.dpAmount)} • Sisa: ${formatRupiah(po.remainingBalance)}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                        po.dueDateMillis?.let { Text("Estimasi Ambil: ${formatDateOnly(it)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            if (st == PreOrderStatus.WAITING) {
                                OutlinedButton(onClick = { onUpdateStatus(po.id, PreOrderStatus.READY) }, shape = CircleShape, modifier = Modifier.weight(1f).height(48.dp)) { Text("Tandai Siap", fontSize = 12.sp) }
                            }
                            if (st == PreOrderStatus.WAITING || st == PreOrderStatus.READY) {
                                Button(onClick = { onConvertToCart(record) }, shape = CircleShape, modifier = Modifier.weight(1f).height(48.dp)) { Text("Bayar di Kasir", fontSize = 12.sp) }
                            }
                            IconButton(onClick = {
                                val msg = "Halo ${po.customerName}, info Pre-Order ${po.poNumber} dari $storeName:\nStatus: ${st.label}\nSisa pembayaran: ${formatRupiah(po.remainingBalance)}"
                                sendWhatsAppMessage(context, po.customerPhone, msg)
                            }) { Icon(Icons.Filled.Send, contentDescription = "Kirim WA", tint = Color(0xFF1F9D55)) }
                            IconButton(onClick = { onDeletePreOrder(po.id) }) { Icon(Icons.Filled.DeleteOutline, contentDescription = "Hapus PO", tint = MaterialTheme.colorScheme.error) }
                        }
                    }
                }
            }
        }
    }

    if (showCreate) {
        var custName by remember { mutableStateOf("") }
        var custPhone by remember { mutableStateOf("") }
        var selectedCustId by remember { mutableStateOf<Long?>(null) }
        var selectedProd by remember { mutableStateOf(products.firstOrNull()) }
        var qty by remember { mutableStateOf("1") }
        var dp by remember { mutableStateOf("0") }
        var note by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showCreate = false },
            title = { Text("Buat Pre-Order Baru") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (customers.isNotEmpty()) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(customers, key = { it.id }) { c ->
                                FilterChip(selected = selectedCustId == c.id, onClick = { selectedCustId = c.id; custName = c.name; custPhone = c.phone }, label = { Text(c.name) })
                            }
                        }
                    }
                    OutlinedTextField(value = custName, onValueChange = { custName = it }, label = { Text("Nama Pemesan *") }, singleLine = true)
                    OutlinedTextField(value = custPhone, onValueChange = { custPhone = it }, label = { Text("No. WA") }, singleLine = true)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(products, key = { it.id }) { p ->
                            FilterChip(selected = selectedProd?.id == p.id, onClick = { selectedProd = p }, label = { Text(p.name, maxLines = 1) })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = qty, onValueChange = { qty = it.filter { c -> c.isDigit() } }, label = { Text("Qty") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(0.6f))
                        OutlinedTextField(value = dp, onValueChange = { dp = it.filter { c -> c.isDigit() } }, label = { Text("DP (Rp)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Catatan") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    val prod = selectedProd ?: return@Button
                    val q = qty.toIntOrNull()?.coerceAtLeast(1) ?: 1
                    if (custName.isNotBlank()) {
                        onSavePreOrder(
                            custName, custPhone, selectedCustId,
                            listOf(PreOrderItemEntity(preOrderId = 0, productId = prod.id, productName = prod.name, sku = prod.sku, unitSellPrice = prod.sellPrice, unitCostPrice = prod.costPrice, quantity = q)),
                            dp.toLongOrNull() ?: 0L,
                            System.currentTimeMillis() + 3 * 86_400_000L,
                            note
                        )
                        showCreate = false
                    }
                }, shape = CircleShape) { Text("Simpan PO") }
            },
            dismissButton = { TextButton(onClick = { showCreate = false }) { Text("Batal") } }
        )
    }
}

// ============================================================
// 3. CONSIGNMENT (Barang Titipan & Setor)
// ============================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConsignmentScreen(
    storeName: String,
    consignments: List<ConsignmentEntity>,
    products: List<ProductEntity>,
    onSaveConsignment: (ConsignmentEntity) -> Unit,
    onUpdateProgress: (ConsignmentEntity, Int, Int) -> Unit,
    onSettle: (ConsignmentEntity) -> Unit,
    onDelete: (ConsignmentEntity) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    var showCreate by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Barang Konsinyasi (Titipan)") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showCreate = true }, containerColor = MaterialTheme.colorScheme.primary, contentColor = Color.White, shape = CircleShape) {
                Icon(Icons.Filled.Add, contentDescription = "Catat titipan")
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 92.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(consignments, key = { it.id }) { item ->
                val isSettled = item.status == "SETTLED"
                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.productName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("Penitip: ${item.supplierName}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            MiniBadge(
                                text = if (isSettled) "Sudah Disetor" else "Aktif",
                                bg = if (isSettled) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer,
                                fg = if (isSettled) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                        Text("Titip: ${item.qtyConsigned} • Terjual: ${item.qtySold} • Retur: ${item.qtyReturned} • Sisa: ${item.remainingQty}", style = MaterialTheme.typography.bodySmall)
                        Text("Setor Penitip: ${formatRupiah(item.totalPayable)} • Komisi Toko: ${formatRupiah(item.storeCommission)}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            if (!isSettled) {
                                OutlinedButton(onClick = { onUpdateProgress(item, item.qtySold + 1, item.qtyReturned) }, shape = CircleShape, modifier = Modifier.weight(1f).height(48.dp), enabled = item.remainingQty > 0) { Text("+1 Laku", fontSize = 12.sp) }
                                Button(onClick = { onSettle(item) }, shape = CircleShape, modifier = Modifier.weight(1f).height(48.dp)) { Text("Setor Lunas", fontSize = 12.sp) }
                            }
                            IconButton(onClick = {
                                val msg = "Laporan Konsinyasi $storeName\nProduk: ${item.productName}\nTitip: ${item.qtyConsigned} | Laku: ${item.qtySold} | Sisa: ${item.remainingQty}\nTotal Setoran: ${formatRupiah(item.totalPayable)}"
                                sendWhatsAppMessage(context, item.supplierPhone, msg)
                            }) { Icon(Icons.Filled.Send, contentDescription = "Kirim laporan WA", tint = Color(0xFF1F9D55)) }
                            IconButton(onClick = { onDelete(item) }) { Icon(Icons.Filled.DeleteOutline, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error) }
                        }
                    }
                }
            }
        }
    }

    if (showCreate) {
        var supName by remember { mutableStateOf("") }
        var supPhone by remember { mutableStateOf("") }
        var selectedProd by remember { mutableStateOf(products.firstOrNull { it.trackStock && !it.isBundle }) }
        var qty by remember { mutableStateOf("20") }
        var cost by remember { mutableStateOf(selectedProd?.costPrice?.toString().orEmpty()) }
        AlertDialog(
            onDismissRequest = { showCreate = false },
            title = { Text("Catat Barang Konsinyasi") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = supName, onValueChange = { supName = it }, label = { Text("Nama Penitip / Mitra *") }, singleLine = true)
                    OutlinedTextField(value = supPhone, onValueChange = { supPhone = it }, label = { Text("No. WA Penitip") }, singleLine = true)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(products.filter { it.trackStock && !it.isBundle }, key = { it.id }) { p ->
                            FilterChip(selected = selectedProd?.id == p.id, onClick = { selectedProd = p; cost = p.costPrice.toString() }, label = { Text(p.name, maxLines = 1) })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = qty, onValueChange = { qty = it.filter { c -> c.isDigit() } }, label = { Text("Qty Titip") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(0.7f))
                        OutlinedTextField(value = cost, onValueChange = { cost = it.filter { c -> c.isDigit() } }, label = { Text("Harga Setor") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val prod = selectedProd ?: return@Button
                    val q = qty.toIntOrNull() ?: 0
                    val c = cost.toLongOrNull() ?: 0L
                    if (supName.isNotBlank() && q > 0) {
                        onSaveConsignment(ConsignmentEntity(supplierName = supName.trim(), supplierPhone = supPhone.trim(), productId = prod.id, productName = prod.name, qtyConsigned = q, costPerUnit = c, sellPerUnit = prod.sellPrice))
                        showCreate = false
                    }
                }, shape = CircleShape) { Text("Simpan & Tambah Stok") }
            },
            dismissButton = { TextButton(onClick = { showCreate = false }) { Text("Batal") } }
        )
    }
}

// ============================================================
// 4. CANVASSING (Sales Keliling / Rute)
// ============================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CanvassingScreen(
    sessions: List<CanvasSessionWithItems>,
    products: List<ProductEntity>,
    onStartSession: (String, String, String, List<CanvasItemEntity>) -> Unit,
    onCloseSession: (Long, Map<Long, Int>, Long, Long, String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var showStart by remember { mutableStateOf(false) }
    var closingSession by remember { mutableStateOf<CanvasSessionWithItems?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Kanvas / Sales Keliling") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showStart = true }, containerColor = MaterialTheme.colorScheme.primary, contentColor = Color.White, shape = CircleShape) {
                Icon(Icons.Filled.Add, contentDescription = "Mulai sesi kanvas")
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 92.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(sessions, key = { it.session.id }) { rec ->
                val s = rec.session
                val isOpen = s.status == "OPEN"
                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(s.salesmanName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("Rute: ${s.routeName} • ${formatDateTime(s.openedAt)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            MiniBadge(
                                text = if (isOpen) "Jalan / Aktif" else "Selesai",
                                bg = if (isOpen) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.primaryContainer,
                                fg = if (isOpen) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        rec.items.forEach { it ->
                            Text("• ${it.productName}: Bawa ${it.qtyTaken} | Laku ${it.qtySold} | Sisa ${it.qtyReturned}", style = MaterialTheme.typography.bodySmall)
                        }
                        if (!isOpen) {
                            Text("Setoran Tunai: ${formatRupiah(s.cashCollected)} • Non-Tunai: ${formatRupiah(s.nonCashCollected)}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        } else {
                            Button(onClick = { closingSession = rec }, shape = CircleShape, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                                Text("Tutup Sesi & Retur Sisa Stok")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showStart) {
        var salesman by remember { mutableStateOf("") }
        var route by remember { mutableStateOf("") }
        var selectedProd by remember { mutableStateOf(products.firstOrNull { it.trackStock && !it.isBundle }) }
        var qty by remember { mutableStateOf("10") }
        AlertDialog(
            onDismissRequest = { showStart = false },
            title = { Text("Mulai Sesi Kanvas") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = salesman, onValueChange = { salesman = it }, label = { Text("Nama Salesman *") }, singleLine = true)
                    OutlinedTextField(value = route, onValueChange = { route = it }, label = { Text("Rute / Wilayah *") }, singleLine = true)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(products.filter { it.trackStock && !it.isBundle }, key = { it.id }) { p ->
                            FilterChip(selected = selectedProd?.id == p.id, onClick = { selectedProd = p }, label = { Text("${p.name} (${p.stock})", maxLines = 1) })
                        }
                    }
                    OutlinedTextField(value = qty, onValueChange = { qty = it.filter { c -> c.isDigit() } }, label = { Text("Jumlah Dibawa") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    val prod = selectedProd ?: return@Button
                    val q = qty.toIntOrNull() ?: 0
                    if (salesman.isNotBlank() && route.isNotBlank() && q > 0) {
                        onStartSession(salesman, route, "", listOf(CanvasItemEntity(sessionId = 0, productId = prod.id, productName = prod.name, unitSellPrice = prod.sellPrice, qtyTaken = q)))
                        showStart = false
                    }
                }, shape = CircleShape) { Text("Mulai Kanvas") }
            },
            dismissButton = { TextButton(onClick = { showStart = false }) { Text("Batal") } }
        )
    }

    closingSession?.let { rec ->
        val soldMap = remember(rec.session.id) {
            mutableStateMapOf<Long, String>().apply { rec.items.forEach { put(it.id, it.qtyTaken.toString()) } }
        }
        var cashText by remember { mutableStateOf("") }
        var nonCashText by remember { mutableStateOf("0") }
        AlertDialog(
            onDismissRequest = { closingSession = null },
            title = { Text("Tutup Sesi ${rec.session.salesmanName}") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Masukkan jumlah terjual per produk. Sisa otomatis kembali ke stok toko.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    rec.items.forEach { item ->
                        OutlinedTextField(
                            value = soldMap[item.id].orEmpty(),
                            onValueChange = { soldMap[item.id] = it.filter { c -> c.isDigit() } },
                            label = { Text("${item.productName} (Bawa ${item.qtyTaken})") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )
                    }
                    OutlinedTextField(value = cashText, onValueChange = { cashText = it.filter { c -> c.isDigit() } }, label = { Text("Setoran Tunai (Rp)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                    OutlinedTextField(value = nonCashText, onValueChange = { nonCashText = it.filter { c -> c.isDigit() } }, label = { Text("Setoran Non-Tunai (Rp)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    val intMap = rec.items.associate { it.id to (soldMap[it.id]?.toIntOrNull() ?: 0) }
                    onCloseSession(rec.session.id, intMap, cashText.toLongOrNull() ?: 0L, nonCashText.toLongOrNull() ?: 0L, "")
                    closingSession = null
                }, shape = CircleShape) { Text("Selesaikan & Retur") }
            },
            dismissButton = { TextButton(onClick = { closingSession = null }) { Text("Batal") } }
        )
    }
}
