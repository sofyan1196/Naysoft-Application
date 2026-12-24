package com.example.ui.ecosystem

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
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
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ecosystem.EcoConsignmentEntity
import com.example.data.ecosystem.EcoCustomerEntity
import com.example.data.ecosystem.EcoEmployeeEntity
import com.example.data.ecosystem.EcoExpenseEntity
import com.example.data.ecosystem.EcoModuleSettingsEntity
import com.example.data.ecosystem.EcoOrderEntity
import com.example.data.ecosystem.EcoProductEntity
import com.example.data.ecosystem.EcoPurchaseEntity
import com.example.data.ecosystem.EcoSupplierEntity
import com.example.data.ecosystem.EcoTransactionEntity
import com.example.ui.pos.ModernElevatedCard
import com.example.ui.theme.JetBrainsMono
import com.example.util.formatRupiah
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun EcoCustomersScreen(
    moduleCode: String,
    customers: List<EcoCustomerEntity>,
    onSave: (EcoCustomerEntity) -> Unit,
    onDelete: (Long) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var editing by remember { mutableStateOf<EcoCustomerEntity?>(null) }
    var showForm by remember { mutableStateOf(false) }
    val totalDebt = customers.sumOf { it.debtAmount }

    Scaffold(
        contentWindowInsets = WindowInsets.navigationBars,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { editing = null; showForm = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                shape = CircleShape
            ) { Icon(Icons.Filled.Add, contentDescription = "Tambah Pelanggan") }
        }
    ) { pad ->
        Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(bottom = pad.calculateBottomPadding())) {
            EcosystemModuleHeader(
                title = "Pelanggan",
                subtitle = EcosystemMenuSpecs.moduleLabel(moduleCode),
                icon = Icons.Filled.Group,
                onBack = onBack,
                stat1Label = "Pelanggan",
                stat1Value = "${customers.size}",
                stat2Label = "Piutang",
                stat2Value = formatRupiah(totalDebt),
                stat3Label = "Modul",
                stat3Value = moduleCode
            )
            LazyColumn(contentPadding = PaddingValues(16.dp, 14.dp, 16.dp, 96.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(customers, key = { it.id }) { c ->
                    ModernElevatedCard(shape = RoundedCornerShape(16.dp), elevation = 2.dp) {
                        Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(c.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                                if (c.phone.isNotBlank()) Text(c.phone, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                if (c.note.isNotBlank()) Text(c.note, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                if (c.debtAmount > 0L) {
                                    Spacer(Modifier.height(4.dp))
                                    EcoStatusChip("Piutang ${formatRupiah(c.debtAmount)}", Color(0xFFDC2626))
                                }
                            }
                            Row {
                                IconButton(onClick = { editing = c; showForm = true }) { Icon(Icons.Filled.Edit, contentDescription = "Ubah", tint = MaterialTheme.colorScheme.primary) }
                                IconButton(onClick = { onDelete(c.id) }) { Icon(Icons.Filled.Delete, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error) }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showForm) {
        val init = editing
        var name by remember(init) { mutableStateOf(init?.name ?: "") }
        var phone by remember(init) { mutableStateOf(init?.phone ?: "") }
        var note by remember(init) { mutableStateOf(init?.note ?: "") }
        var debt by remember(init) { mutableStateOf((init?.debtAmount ?: 0L).toString()) }
        AlertDialog(
            onDismissRequest = { showForm = false },
            title = { Text(if (init == null) "Tambah Pelanggan" else "Edit Pelanggan") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nama") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("No. WhatsApp") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = debt, onValueChange = { debt = it.filter(Char::isDigit) }, label = { Text("Piutang (Rp)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Catatan") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (name.isNotBlank()) {
                        onSave(
                            EcoCustomerEntity(
                                id = init?.id ?: 0L,
                                moduleCode = moduleCode,
                                name = name.trim(),
                                phone = phone.trim(),
                                note = note.trim(),
                                debtAmount = debt.toLongOrNull() ?: 0L,
                                createdAt = init?.createdAt ?: System.currentTimeMillis()
                            )
                        )
                        showForm = false
                    }
                }) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showForm = false }) { Text("Batal") } }
        )
    }
}

@Composable
fun EcoSuppliersScreen(
    moduleCode: String,
    suppliers: List<EcoSupplierEntity>,
    onSave: (EcoSupplierEntity) -> Unit,
    onDelete: (Long) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var editing by remember { mutableStateOf<EcoSupplierEntity?>(null) }
    var showForm by remember { mutableStateOf(false) }

    Scaffold(
        contentWindowInsets = WindowInsets.navigationBars,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { editing = null; showForm = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                shape = CircleShape
            ) { Icon(Icons.Filled.Add, contentDescription = "Tambah Supplier") }
        }
    ) { pad ->
        Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(bottom = pad.calculateBottomPadding())) {
            EcosystemModuleHeader(
                title = "Supplier",
                subtitle = EcosystemMenuSpecs.moduleLabel(moduleCode),
                icon = Icons.Filled.LocalShipping,
                onBack = onBack,
                stat1Label = "Total",
                stat1Value = "${suppliers.size}",
                stat2Label = "Modul",
                stat2Value = moduleCode,
                stat3Label = "Data",
                stat3Value = "Mandiri"
            )
            LazyColumn(contentPadding = PaddingValues(16.dp, 14.dp, 16.dp, 96.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(suppliers, key = { it.id }) { s ->
                    ModernElevatedCard(shape = RoundedCornerShape(16.dp), elevation = 2.dp) {
                        Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(s.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                                if (s.phone.isNotBlank()) Text(s.phone, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                if (s.address.isNotBlank()) Text(s.address, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                if (s.note.isNotBlank()) Text(s.note, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Row {
                                IconButton(onClick = { editing = s; showForm = true }) { Icon(Icons.Filled.Edit, contentDescription = "Ubah", tint = MaterialTheme.colorScheme.primary) }
                                IconButton(onClick = { onDelete(s.id) }) { Icon(Icons.Filled.Delete, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error) }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showForm) {
        val init = editing
        var name by remember(init) { mutableStateOf(init?.name ?: "") }
        var phone by remember(init) { mutableStateOf(init?.phone ?: "") }
        var addr by remember(init) { mutableStateOf(init?.address ?: "") }
        var note by remember(init) { mutableStateOf(init?.note ?: "") }
        AlertDialog(
            onDismissRequest = { showForm = false },
            title = { Text(if (init == null) "Tambah Supplier" else "Edit Supplier") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nama Supplier") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Telepon / WA") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = addr, onValueChange = { addr = it }, label = { Text("Alamat") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Catatan") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (name.isNotBlank()) {
                        onSave(
                            EcoSupplierEntity(
                                id = init?.id ?: 0L,
                                moduleCode = moduleCode,
                                name = name.trim(),
                                phone = phone.trim(),
                                address = addr.trim(),
                                note = note.trim()
                            )
                        )
                        showForm = false
                    }
                }) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showForm = false }) { Text("Batal") } }
        )
    }
}

@Composable
fun EcoPurchasesScreen(
    moduleCode: String,
    purchases: List<EcoPurchaseEntity>,
    suppliers: List<EcoSupplierEntity>,
    products: List<EcoProductEntity>,
    onRecord: (supplierName: String, product: EcoProductEntity?, productName: String, qty: Double, unitCost: Long, note: String, asExpense: Boolean) -> Unit,
    onDelete: (Long) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var showAdd by remember { mutableStateOf(false) }
    val totalSpent = purchases.sumOf { it.totalCost }

    Scaffold(
        contentWindowInsets = WindowInsets.navigationBars,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAdd = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                shape = CircleShape
            ) { Icon(Icons.Filled.Add, contentDescription = "Catat Pembelian") }
        }
    ) { pad ->
        Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(bottom = pad.calculateBottomPadding())) {
            EcosystemModuleHeader(
                title = "Pembelian Supplier",
                subtitle = EcosystemMenuSpecs.moduleLabel(moduleCode),
                icon = Icons.Filled.PointOfSale,
                onBack = onBack,
                stat1Label = "Total Nota",
                stat1Value = "${purchases.size}",
                stat2Label = "Total Belanja",
                stat2Value = formatRupiah(totalSpent),
                stat3Label = "Modul",
                stat3Value = moduleCode
            )
            LazyColumn(contentPadding = PaddingValues(16.dp, 14.dp, 16.dp, 96.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(purchases, key = { it.id }) { p ->
                    ModernElevatedCard(shape = RoundedCornerShape(16.dp), elevation = 2.dp) {
                        Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(p.productName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                                Text("${p.supplierName} • ${formatStockNumber(p.qty)} x ${formatRupiah(p.unitCost)}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(formatRupiah(p.totalCost), fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                            IconButton(onClick = { onDelete(p.id) }) { Icon(Icons.Filled.Delete, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error) }
                        }
                    }
                }
            }
        }
    }

    if (showAdd) {
        var sup by remember { mutableStateOf(suppliers.firstOrNull()?.name ?: "") }
        var selectedProduct by remember { mutableStateOf(products.firstOrNull { it.trackStock }) }
        var customName by remember { mutableStateOf(selectedProduct?.name ?: "") }
        var qty by remember { mutableStateOf("10") }
        var unitCost by remember { mutableStateOf((selectedProduct?.costPrice ?: 10000L).toString()) }
        var note by remember { mutableStateOf("") }
        var asExpense by remember { mutableStateOf(true) }

        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Catat Pembelian Stok") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = sup, onValueChange = { sup = it }, label = { Text("Supplier") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    if (suppliers.isNotEmpty()) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(suppliers, key = { it.id }) { s ->
                                FilterChip(
                                    selected = sup == s.name,
                                    onClick = { sup = s.name },
                                    label = { Text(s.name.take(16)) }
                                )
                            }
                        }
                    }
                    if (products.any { it.trackStock }) {
                        Text("Pilih produk untuk tambah stok otomatis:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(products.filter { it.trackStock }, key = { it.id }) { prod ->
                                FilterChip(
                                    selected = selectedProduct?.id == prod.id,
                                    onClick = {
                                        selectedProduct = prod
                                        customName = prod.name
                                        unitCost = prod.costPrice.toString()
                                    },
                                    label = { Text(prod.name.take(16)) }
                                )
                            }
                        }
                    }
                    OutlinedTextField(value = customName, onValueChange = { customName = it }, label = { Text("Nama Barang") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = qty, onValueChange = { qty = it }, label = { Text("Qty") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = unitCost, onValueChange = { unitCost = it.filter(Char::isDigit) }, label = { Text("Harga/unit") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Catatan (opsional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = asExpense, onCheckedChange = { asExpense = it })
                        Text("Catat otomatis ke Pengeluaran", style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val q = qty.replace(',', '.').toDoubleOrNull() ?: 0.0
                    if (q > 0.0 && customName.isNotBlank()) {
                        onRecord(sup, selectedProduct, customName, q, unitCost.toLongOrNull() ?: 0L, note, asExpense)
                        showAdd = false
                    }
                }) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Batal") } }
        )
    }
}

@Composable
fun EcoConsignmentsScreen(
    moduleCode: String,
    itemsList: List<EcoConsignmentEntity>,
    onSave: (EcoConsignmentEntity) -> Unit,
    onAddSold: (EcoConsignmentEntity, Int) -> Unit,
    onToggleSettled: (EcoConsignmentEntity) -> Unit,
    onDelete: (Long) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var editing by remember { mutableStateOf<EcoConsignmentEntity?>(null) }
    var showForm by remember { mutableStateOf(false) }
    val pendingPay = itemsList.filter { !it.settled }.sumOf { it.payableAmount }

    Scaffold(
        contentWindowInsets = WindowInsets.navigationBars,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { editing = null; showForm = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                shape = CircleShape
            ) { Icon(Icons.Filled.Add, contentDescription = "Tambah Titipan") }
        }
    ) { pad ->
        Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(bottom = pad.calculateBottomPadding())) {
            EcosystemModuleHeader(
                title = "Konsinyasi",
                subtitle = EcosystemMenuSpecs.moduleLabel(moduleCode),
                icon = Icons.Filled.Handshake,
                onBack = onBack,
                stat1Label = "Titipan",
                stat1Value = "${itemsList.size}",
                stat2Label = "Belum Setor",
                stat2Value = formatRupiah(pendingPay),
                stat3Label = "Modul",
                stat3Value = moduleCode
            )
            LazyColumn(contentPadding = PaddingValues(16.dp, 14.dp, 16.dp, 96.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(itemsList, key = { it.id }) { c ->
                    ModernElevatedCard(shape = RoundedCornerShape(16.dp), elevation = 2.dp) {
                        Column(Modifier.padding(14.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(c.productName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                                    Text("Penitip: ${c.ownerName}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                EcoStatusChip(
                                    text = if (c.settled) "Lunas Setor" else "Belum Setor",
                                    tint = if (c.settled) Color(0xFF059669) else Color(0xFFD97706)
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text("Terjual: ${c.soldQty}/${c.initialQty} • Sisa: ${c.remainingQty} • Setor: ${formatRupiah(c.payableAmount)}", fontSize = 12.sp, fontFamily = JetBrainsMono)
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                OutlinedButton(onClick = { onAddSold(c, 1) }, modifier = Modifier.weight(1f)) { Text("+1 Terjual") }
                                Button(onClick = { onToggleSettled(c) }, modifier = Modifier.weight(1f)) { Text(if (c.settled) "Batal Lunas" else "Setor") }
                                IconButton(onClick = { editing = c; showForm = true }) { Icon(Icons.Filled.Edit, contentDescription = "Ubah", tint = MaterialTheme.colorScheme.primary) }
                                IconButton(onClick = { onDelete(c.id) }) { Icon(Icons.Filled.Delete, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error) }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showForm) {
        val init = editing
        var owner by remember(init) { mutableStateOf(init?.ownerName ?: "") }
        var prod by remember(init) { mutableStateOf(init?.productName ?: "") }
        var qty by remember(init) { mutableStateOf((init?.initialQty ?: 10).toString()) }
        var cost by remember(init) { mutableStateOf((init?.costPrice ?: 10000L).toString()) }
        var sell by remember(init) { mutableStateOf((init?.sellPrice ?: 15000L).toString()) }
        AlertDialog(
            onDismissRequest = { showForm = false },
            title = { Text(if (init == null) "Tambah Konsinyasi" else "Edit Konsinyasi") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = owner, onValueChange = { owner = it }, label = { Text("Nama Penitip") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = prod, onValueChange = { prod = it }, label = { Text("Nama Produk") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = qty, onValueChange = { qty = it.filter(Char::isDigit) }, label = { Text("Jumlah Titip") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = cost, onValueChange = { cost = it.filter(Char::isDigit) }, label = { Text("Harga Setor") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = sell, onValueChange = { sell = it.filter(Char::isDigit) }, label = { Text("Harga Jual") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (prod.isNotBlank()) {
                        onSave(
                            EcoConsignmentEntity(
                                id = init?.id ?: 0L,
                                moduleCode = moduleCode,
                                ownerName = owner.ifBlank { "Penitip" },
                                productName = prod.trim(),
                                initialQty = qty.toIntOrNull() ?: 10,
                                soldQty = init?.soldQty ?: 0,
                                costPrice = cost.toLongOrNull() ?: 0L,
                                sellPrice = sell.toLongOrNull() ?: 0L,
                                settled = init?.settled ?: false,
                                createdAt = init?.createdAt ?: System.currentTimeMillis()
                            )
                        )
                        showForm = false
                    }
                }) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showForm = false }) { Text("Batal") } }
        )
    }
}

@Composable
fun EcoExpensesScreen(
    moduleCode: String,
    expenses: List<EcoExpenseEntity>,
    onAdd: (category: String, desc: String, amount: Long) -> Unit,
    onSave: (EcoExpenseEntity) -> Unit = { onAdd(it.category, it.description, it.amount) },
    onDelete: (Long) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var editing by remember { mutableStateOf<EcoExpenseEntity?>(null) }
    var showForm by remember { mutableStateOf(false) }
    val total = expenses.sumOf { it.amount }
    val fmt = remember { SimpleDateFormat("dd MMM HH:mm", Locale.forLanguageTag("id-ID")) }

    Scaffold(
        contentWindowInsets = WindowInsets.navigationBars,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { editing = null; showForm = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                shape = CircleShape
            ) { Icon(Icons.Filled.Add, contentDescription = "Tambah Pengeluaran") }
        }
    ) { pad ->
        Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(bottom = pad.calculateBottomPadding())) {
            EcosystemModuleHeader(
                title = "Pengeluaran",
                subtitle = EcosystemMenuSpecs.moduleLabel(moduleCode),
                icon = Icons.Filled.AccountBalanceWallet,
                onBack = onBack,
                stat1Label = "Catatan",
                stat1Value = "${expenses.size}",
                stat2Label = "Total",
                stat2Value = formatRupiah(total),
                stat3Label = "Modul",
                stat3Value = moduleCode
            )
            LazyColumn(contentPadding = PaddingValues(16.dp, 14.dp, 16.dp, 96.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(expenses, key = { it.id }) { e ->
                    ModernElevatedCard(shape = RoundedCornerShape(16.dp), elevation = 2.dp) {
                        Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(e.description, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                                Text("${e.category} • ${fmt.format(Date(e.createdAt))}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(formatRupiah(e.amount), fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, color = Color(0xFFDC2626))
                            }
                            Row {
                                IconButton(onClick = { editing = e; showForm = true }) { Icon(Icons.Filled.Edit, contentDescription = "Ubah", tint = MaterialTheme.colorScheme.primary) }
                                IconButton(onClick = { onDelete(e.id) }) { Icon(Icons.Filled.Delete, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error) }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showForm) {
        val init = editing
        var cat by remember(init) { mutableStateOf(init?.category ?: "Operasional") }
        var desc by remember(init) { mutableStateOf(init?.description ?: "") }
        var amt by remember(init) { mutableStateOf(init?.amount?.takeIf { it > 0 }?.toString() ?: "") }
        AlertDialog(
            onDismissRequest = { showForm = false },
            title = { Text(if (init == null) "Catat Pengeluaran" else "Edit Pengeluaran") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = cat, onValueChange = { cat = it }, label = { Text("Kategori") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Keterangan") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = amt, onValueChange = { amt = it.filter(Char::isDigit) }, label = { Text("Nominal (Rp)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    val v = amt.toLongOrNull() ?: 0L
                    if (desc.isNotBlank() && v > 0L) {
                        if (init == null) {
                            onAdd(cat, desc, v)
                        } else {
                            onSave(init.copy(category = cat.ifBlank { "Operasional" }, description = desc.trim(), amount = v))
                        }
                        showForm = false
                    }
                }) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showForm = false }) { Text("Batal") } }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EcoOrdersScreen(
    moduleCode: String,
    orders: List<EcoOrderEntity>,
    onSave: (EcoOrderEntity) -> Unit,
    onAdvance: (EcoOrderEntity) -> Unit,
    onDelete: (Long) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var editing by remember { mutableStateOf<EcoOrderEntity?>(null) }
    var showForm by remember { mutableStateOf(false) }
    val pending = orders.count { it.status != "DONE" }
    val dateFmt = remember { SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag("id-ID")) }

    Scaffold(
        contentWindowInsets = WindowInsets.navigationBars,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { editing = null; showForm = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                shape = CircleShape
            ) { Icon(Icons.Filled.Add, contentDescription = "Tambah Pesanan") }
        }
    ) { pad ->
        Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(bottom = pad.calculateBottomPadding())) {
            EcosystemModuleHeader(
                title = "Pre-Order & Pesanan",
                subtitle = EcosystemMenuSpecs.moduleLabel(moduleCode),
                icon = Icons.Filled.ShoppingBag,
                onBack = onBack,
                stat1Label = "Total",
                stat1Value = "${orders.size}",
                stat2Label = "Aktif",
                stat2Value = "$pending",
                stat3Label = "Modul",
                stat3Value = moduleCode
            )
            LazyColumn(contentPadding = PaddingValues(16.dp, 14.dp, 16.dp, 96.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(orders, key = { it.id }) { o ->
                    ModernElevatedCard(shape = RoundedCornerShape(16.dp), elevation = 2.dp) {
                        Column(Modifier.padding(14.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column(Modifier.weight(1f)) {
                                    Text("${o.orderNo} • ${o.customerName}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                                    if (o.customerPhone.isNotBlank()) Text(o.customerPhone, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(o.itemsSummary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("Ambil: ${dateFmt.format(Date(o.pickupDateMillis))}", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                                }
                                EcoStatusChip(
                                    text = when (o.status) { "READY" -> "Siap Ambil"; "DONE" -> "Selesai"; else -> "Diproses" },
                                    tint = when (o.status) { "READY" -> Color(0xFF059669); "DONE" -> Color(0xFF64748B); else -> Color(0xFFD97706) }
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text("Total: ${formatRupiah(o.totalAmount)} • DP: ${formatRupiah(o.dpAmount)}", fontFamily = JetBrainsMono, fontSize = 12.sp)
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                if (o.status != "DONE") {
                                    Button(onClick = { onAdvance(o) }, modifier = Modifier.weight(1f)) {
                                        Text(if (o.status == "PENDING") "Tandai Siap" else "Selesaikan")
                                    }
                                } else {
                                    Spacer(Modifier.weight(1f))
                                }
                                IconButton(onClick = { editing = o; showForm = true }) { Icon(Icons.Filled.Edit, contentDescription = "Ubah", tint = MaterialTheme.colorScheme.primary) }
                                IconButton(onClick = { onDelete(o.id) }) { Icon(Icons.Filled.Delete, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error) }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showForm) {
        val init = editing
        var cust by remember(init) { mutableStateOf(init?.customerName ?: "") }
        var phone by remember(init) { mutableStateOf(init?.customerPhone ?: "") }
        var itemsText by remember(init) { mutableStateOf(init?.itemsSummary ?: "") }
        var total by remember(init) { mutableStateOf(init?.totalAmount?.takeIf { it > 0 }?.toString() ?: "") }
        var dp by remember(init) { mutableStateOf((init?.dpAmount ?: 0L).toString()) }
        var pickupMs by remember(init) { mutableLongStateOf(init?.pickupDateMillis ?: (System.currentTimeMillis() + 86_400_000L)) }
        var showDatePicker by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showForm = false },
            title = { Text(if (init == null) "Tambah Pre-Order" else "Edit ${init.orderNo}") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = cust, onValueChange = { cust = it }, label = { Text("Nama Pemesan") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("No. HP (opsional)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = itemsText, onValueChange = { itemsText = it }, label = { Text("Detail Pesanan") }, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = total, onValueChange = { total = it.filter(Char::isDigit) }, label = { Text("Total (Rp)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = dp, onValueChange = { dp = it.filter(Char::isDigit) }, label = { Text("DP (Rp)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                    }
                    OutlinedButton(onClick = { showDatePicker = true }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Filled.CalendarToday, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Tanggal Ambil: ${dateFmt.format(Date(pickupMs))}")
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (cust.isNotBlank() && itemsText.isNotBlank()) {
                        onSave(
                            EcoOrderEntity(
                                id = init?.id ?: 0L,
                                moduleCode = moduleCode,
                                orderNo = init?.orderNo ?: "",
                                customerName = cust.trim(),
                                customerPhone = phone.trim(),
                                itemsSummary = itemsText.trim(),
                                totalAmount = total.toLongOrNull() ?: 0L,
                                dpAmount = dp.toLongOrNull() ?: 0L,
                                pickupDateMillis = pickupMs,
                                status = init?.status ?: "PENDING",
                                createdAt = init?.createdAt ?: System.currentTimeMillis()
                            )
                        )
                        showForm = false
                    }
                }) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showForm = false }) { Text("Batal") } }
        )

        if (showDatePicker) {
            val pickerState = rememberDatePickerState(initialSelectedDateMillis = pickupMs)
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    TextButton(onClick = {
                        pickerState.selectedDateMillis?.let { pickupMs = it }
                        showDatePicker = false
                    }) { Text("Pilih") }
                },
                dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Batal") } }
            ) {
                DatePicker(state = pickerState)
            }
        }
    }
}

@Composable
fun EcoEmployeesScreen(
    moduleCode: String,
    employees: List<EcoEmployeeEntity>,
    onSave: (EcoEmployeeEntity) -> Unit,
    onToggleShift: (EcoEmployeeEntity) -> Unit,
    onDelete: (Long) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var editing by remember { mutableStateOf<EcoEmployeeEntity?>(null) }
    var showForm by remember { mutableStateOf(false) }

    Scaffold(
        contentWindowInsets = WindowInsets.navigationBars,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { editing = null; showForm = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                shape = CircleShape
            ) { Icon(Icons.Filled.Add, contentDescription = "Tambah Karyawan") }
        }
    ) { pad ->
        Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(bottom = pad.calculateBottomPadding())) {
            EcosystemModuleHeader(
                title = "Karyawan & Shift",
                subtitle = EcosystemMenuSpecs.moduleLabel(moduleCode),
                icon = Icons.Filled.Badge,
                onBack = onBack,
                stat1Label = "Total",
                stat1Value = "${employees.size}",
                stat2Label = "Shift ON",
                stat2Value = "${employees.count { it.shiftActive }}",
                stat3Label = "Modul",
                stat3Value = moduleCode
            )
            LazyColumn(contentPadding = PaddingValues(16.dp, 14.dp, 16.dp, 96.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(employees, key = { it.id }) { e ->
                    ModernElevatedCard(shape = RoundedCornerShape(16.dp), elevation = 2.dp) {
                        Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(e.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                                Text("${e.role}${if (e.commissionPercent > 0) " • Komisi ${e.commissionPercent}%" else ""}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                if (e.phone.isNotBlank()) Text(e.phone, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(checked = e.shiftActive, onCheckedChange = { onToggleShift(e) })
                            IconButton(onClick = { editing = e; showForm = true }) { Icon(Icons.Filled.Edit, contentDescription = "Ubah", tint = MaterialTheme.colorScheme.primary) }
                            IconButton(onClick = { onDelete(e.id) }) { Icon(Icons.Filled.Delete, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error) }
                        }
                    }
                }
            }
        }
    }

    if (showForm) {
        val init = editing
        var name by remember(init) { mutableStateOf(init?.name ?: "") }
        var role by remember(init) { mutableStateOf(init?.role ?: "Staf") }
        var phone by remember(init) { mutableStateOf(init?.phone ?: "") }
        var comm by remember(init) { mutableStateOf((init?.commissionPercent ?: 0).toString()) }
        AlertDialog(
            onDismissRequest = { showForm = false },
            title = { Text(if (init == null) "Tambah Karyawan" else "Edit Karyawan") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nama") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = role, onValueChange = { role = it }, label = { Text("Jabatan / Peran") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("No. HP (opsional)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = comm, onValueChange = { comm = it.filter(Char::isDigit) }, label = { Text("Komisi (%)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (name.isNotBlank()) {
                        onSave(
                            EcoEmployeeEntity(
                                id = init?.id ?: 0L,
                                moduleCode = moduleCode,
                                name = name.trim(),
                                role = role.ifBlank { "Staf" },
                                phone = phone.trim(),
                                commissionPercent = comm.toIntOrNull() ?: 0,
                                shiftActive = init?.shiftActive ?: true
                            )
                        )
                        showForm = false
                    }
                }) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showForm = false }) { Text("Batal") } }
        )
    }
}

@Composable
fun EcoHistoryScreen(
    moduleCode: String,
    transactions: List<EcoTransactionEntity>,
    moduleSettings: EcoModuleSettingsEntity? = null,
    printerMacAddress: String? = null,
    paperWidthMm: Int = 58,
    onDelete: (Long) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val fmt = remember { SimpleDateFormat("dd MMM HH:mm", Locale.forLanguageTag("id-ID")) }
    val totalRev = transactions.sumOf { it.totalAmount }
    var selectedReceipt by remember { mutableStateOf<EcoTransactionEntity?>(null) }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).navigationBarsPadding()) {
        EcosystemModuleHeader(
            title = "Riwayat & Nota",
            subtitle = EcosystemMenuSpecs.moduleLabel(moduleCode),
            icon = Icons.Filled.History,
            onBack = onBack,
            stat1Label = "Transaksi",
            stat1Value = "${transactions.size}",
            stat2Label = "Omzet",
            stat2Value = formatRupiah(totalRev),
            stat3Label = "Modul",
            stat3Value = moduleCode
        )
        LazyColumn(contentPadding = PaddingValues(16.dp, 14.dp, 16.dp, 32.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (transactions.isEmpty()) {
                item {
                    ModernElevatedCard(shape = RoundedCornerShape(18.dp), elevation = 1.dp) {
                        Column(
                            Modifier.fillMaxWidth().padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("Belum ada nota transaksi", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                            Text(
                                "Buka menu Kasir untuk membuat transaksi dan mencetak nota.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            items(transactions, key = { it.id }) { tx ->
                ModernElevatedCard(
                    shape = RoundedCornerShape(16.dp),
                    elevation = 2.dp,
                    modifier = Modifier.pressScaleClickable { selectedReceipt = tx }
                ) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                        Column(Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(tx.receiptNo, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                                EcoStatusChip(tx.paymentMethod, MaterialTheme.colorScheme.primary)
                            }
                            Text("${tx.customerName} • ${fmt.format(Date(tx.createdAt))}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(4.dp))
                            Text(tx.itemsSummary, style = MaterialTheme.typography.bodySmall)
                            Spacer(Modifier.height(6.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(formatRupiah(tx.totalAmount), fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                TextButton(onClick = { selectedReceipt = tx }) {
                                    Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = null, modifier = Modifier.width(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Nota", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        IconButton(onClick = { onDelete(tx.id) }) { Icon(Icons.Filled.Delete, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error) }
                    }
                }
            }
        }
    }

    selectedReceipt?.let { tx ->
        EcoReceiptDialog(
            tx = tx,
            settings = moduleSettings,
            printerMacAddress = printerMacAddress,
            paperWidthMm = paperWidthMm,
            onDismiss = { selectedReceipt = null }
        )
    }
}

@Composable
fun EcoReportsScreen(
    moduleCode: String,
    transactions: List<EcoTransactionEntity>,
    expenses: List<EcoExpenseEntity>,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val revenue = transactions.sumOf { it.totalAmount }
    val cogs = transactions.sumOf { it.totalCost }
    val grossProfit = revenue - cogs
    val expenseTotal = expenses.sumOf { it.amount }
    val netProfit = grossProfit - expenseTotal
    val byMethod = remember(transactions) { transactions.groupBy { it.paymentMethod }.mapValues { it.value.sumOf { t -> t.totalAmount } } }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).navigationBarsPadding()) {
        EcosystemModuleHeader(
            title = "Laporan Keuangan",
            subtitle = EcosystemMenuSpecs.moduleLabel(moduleCode),
            icon = Icons.AutoMirrored.Filled.ReceiptLong,
            onBack = onBack,
            stat1Label = "Omzet",
            stat1Value = formatRupiah(revenue),
            stat2Label = "Biaya",
            stat2Value = formatRupiah(expenseTotal),
            stat3Label = "Laba Bersih",
            stat3Value = formatRupiah(netProfit)
        )
        LazyColumn(contentPadding = PaddingValues(16.dp, 14.dp, 16.dp, 32.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                ModernElevatedCard(shape = RoundedCornerShape(20.dp), elevation = 3.dp) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Ringkasan Laba Rugi", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        ReportRow("Total Omzet (${transactions.size} transaksi)", formatRupiah(revenue), MaterialTheme.colorScheme.onSurface)
                        ReportRow("Total Modal / HPP", "- ${formatRupiah(cogs)}", MaterialTheme.colorScheme.onSurfaceVariant)
                        ReportRow("Laba Kotor", formatRupiah(grossProfit), Color(0xFF059669))
                        ReportRow("Pengeluaran Operasional", "- ${formatRupiah(expenseTotal)}", Color(0xFFDC2626))
                        ReportRow("Laba Bersih", formatRupiah(netProfit), MaterialTheme.colorScheme.primary)
                    }
                }
            }
            if (byMethod.isNotEmpty()) {
                item {
                    ModernElevatedCard(shape = RoundedCornerShape(20.dp), elevation = 2.dp) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Per Metode Pembayaran", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            byMethod.forEach { (method, total) ->
                                ReportRow(method, formatRupiah(total), MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReportRow(label: String, value: String, valueColor: Color) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, color = valueColor)
    }
}

@Composable
fun EcoModuleSettingsScreen(
    moduleCode: String,
    settings: EcoModuleSettingsEntity?,
    onSave: (EcoModuleSettingsEntity) -> Unit,
    onOpenAccountProfile: () -> Unit,
    onBackToHub: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var storeName by remember(settings) { mutableStateOf(settings?.storeName ?: EcosystemMenuSpecs.moduleLabel(moduleCode)) }
    var address by remember(settings) { mutableStateOf(settings?.address ?: "") }
    var phone by remember(settings) { mutableStateOf(settings?.phone ?: "") }
    var footer by remember(settings) { mutableStateOf(settings?.receiptFooter ?: "Terima kasih atas kunjungan Anda!") }
    var tax by remember(settings) { mutableStateOf((settings?.taxPercent ?: 0.0).toString()) }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).navigationBarsPadding()) {
        EcosystemModuleHeader(
            title = "Pengaturan Modul",
            subtitle = EcosystemMenuSpecs.moduleLabel(moduleCode),
            icon = Icons.Filled.Settings,
            onBack = onBack,
            stat1Label = "Kode",
            stat1Value = moduleCode,
            stat2Label = "Isolasi",
            stat2Value = "100%",
            stat3Label = "Cloud",
            stat3Value = "Siap"
        )
        LazyColumn(contentPadding = PaddingValues(16.dp, 14.dp, 16.dp, 32.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                ModernElevatedCard(shape = RoundedCornerShape(20.dp), elevation = 2.dp) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Identitas Usaha Modul", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        OutlinedTextField(value = storeName, onValueChange = { storeName = it }, label = { Text("Nama Usaha") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Alamat") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("No. WhatsApp / Telepon") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = footer, onValueChange = { footer = it }, label = { Text("Pesan Footer Struk") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = tax, onValueChange = { tax = it }, label = { Text("Pajak (%)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        Button(
                            onClick = {
                                onSave(
                                    EcoModuleSettingsEntity(
                                        moduleCode = moduleCode,
                                        storeName = storeName.ifBlank { EcosystemMenuSpecs.moduleLabel(moduleCode) },
                                        address = address.trim(),
                                        phone = phone.trim(),
                                        receiptFooter = footer.trim(),
                                        taxPercent = tax.toDoubleOrNull() ?: 0.0
                                    )
                                )
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Simpan Pengaturan") }
                    }
                }
            }
            item {
                ModernElevatedCard(shape = RoundedCornerShape(20.dp), elevation = 2.dp) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Akun & Ekosistem", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        OutlinedButton(onClick = onOpenAccountProfile, modifier = Modifier.fillMaxWidth()) { Text("Cloud, Lisensi & Profil Akun") }
                        OutlinedButton(onClick = onBackToHub, modifier = Modifier.fillMaxWidth()) { Text("Kembali ke Pilihan 8 Aplikasi") }
                    }
                }
            }
        }
    }
}
