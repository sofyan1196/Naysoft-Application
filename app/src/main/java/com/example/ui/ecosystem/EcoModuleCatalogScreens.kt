package com.example.ui.ecosystem

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Paid
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Storefront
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ecosystem.EcoCategoryEntity
import com.example.data.ecosystem.EcoPriceNoteEntity
import com.example.data.ecosystem.EcoProductEntity
import com.example.ui.pos.ModernElevatedCard
import com.example.ui.theme.JetBrainsMono
import com.example.util.formatRupiah
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EcoProductsScreen(
    moduleCode: String,
    products: List<EcoProductEntity>,
    categories: List<EcoCategoryEntity>,
    initialFilter: String? = null,
    onConsumeInitialFilter: () -> Unit = {},
    onSave: (EcoProductEntity, String) -> Unit,
    onDelete: (Long) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var filter by remember { mutableStateOf(initialFilter ?: "Semua") }
    var searchQuery by remember { mutableStateOf("") }
    var editing by remember { mutableStateOf<EcoProductEntity?>(null) }
    var showForm by remember { mutableStateOf(false) }
    val dateFmt = remember { SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag("id-ID")) }

    LaunchedEffect(initialFilter) {
        if (!initialFilter.isNullOrBlank()) {
            filter = initialFilter
            onConsumeInitialFilter()
        }
    }

    val lowCount = products.count { it.isLowStock }
    val lossCount = products.count { it.isLoss }
    val expCount = products.count { it.isNearExpiry() }

    val filtered = remember(products, filter, searchQuery) {
        val byFilter = when (filter) {
            "Stok Menipis" -> products.filter { it.isLowStock }
            "Jual Rugi" -> products.filter { it.isLoss }
            "Expired" -> products.filter { it.isNearExpiry() }
            else -> products
        }
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) byFilter
        else byFilter.filter {
            it.name.lowercase().contains(q) ||
                it.sku.lowercase().contains(q) ||
                it.categoryName.lowercase().contains(q)
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets.navigationBars,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { editing = null; showForm = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier.testTag("eco_products_add_fab")
            ) { Icon(Icons.Filled.Add, contentDescription = "Tambah Produk") }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            EcosystemModuleHeader(
                title = "Produk ${EcosystemMenuSpecs.moduleLabel(moduleCode).removePrefix("Naysoft ")}",
                subtitle = "Katalog mandiri khusus modul ini",
                icon = Icons.Filled.Storefront,
                onBack = onBack,
                stat1Label = "Total",
                stat1Value = "${products.size}",
                stat2Label = "Menipis",
                stat2Value = "$lowCount",
                stat3Label = "Jual Rugi",
                stat3Value = "$lossCount"
            )
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                placeholder = { Text("Cari nama, SKU, atau kategori...") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(listOf("Semua", "Stok Menipis", "Jual Rugi", "Expired")) { f ->
                    val count = when (f) {
                        "Stok Menipis" -> lowCount
                        "Jual Rugi" -> lossCount
                        "Expired" -> expCount
                        else -> products.size
                    }
                    FilterChip(
                        selected = filter == f,
                        onClick = { filter = f },
                        label = { Text("$f ($count)") }
                    )
                }
            }
            LazyColumn(
                contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 96.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (filtered.isEmpty()) {
                    item {
                        Text(
                            text = "Tidak ada produk yang cocok dengan filter.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 24.dp)
                        )
                    }
                } else {
                    items(filtered, key = { it.id }) { p ->
                        ModernElevatedCard(shape = RoundedCornerShape(18.dp), elevation = 2.dp) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(p.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text("${p.categoryName} • ${p.sku.ifBlank { "Tanpa SKU" }}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Row {
                                        IconButton(onClick = { editing = p; showForm = true }) {
                                            Icon(Icons.Filled.Edit, contentDescription = "Ubah", tint = MaterialTheme.colorScheme.primary)
                                        }
                                        IconButton(onClick = { onDelete(p.id) }) {
                                            Icon(Icons.Filled.Delete, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    if (p.isLoss) EcoStatusChip("Jual Rugi", Color(0xFFDC2626))
                                    if (p.isLowStock) EcoStatusChip("Stok Menipis", Color(0xFFD97706))
                                    if (p.isNearExpiry()) EcoStatusChip("Dekat Expired", Color(0xFFE11D48))
                                    if (!p.trackStock) EcoStatusChip("Tanpa Stok / Jasa", Color(0xFF0284C7))
                                }
                                p.expiryDateMillis?.let { exp ->
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "Expired: ${dateFmt.format(Date(exp))}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (p.isNearExpiry()) Color(0xFFE11D48) else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text("Modal", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(formatRupiah(p.costPrice), fontFamily = JetBrainsMono, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("Jual", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(formatRupiah(p.sellPrice), fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("Stok", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(
                                            if (p.trackStock) "${formatStockNumber(p.stockQty)} ${p.unit}" else "∞",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                    }
                                }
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
        var sku by remember(init) { mutableStateOf(init?.sku ?: "") }
        var cat by remember(init) { mutableStateOf(init?.categoryName ?: categories.firstOrNull()?.name ?: "Umum") }
        var cost by remember(init) { mutableStateOf((init?.costPrice ?: 0L).toString()) }
        var sell by remember(init) { mutableStateOf((init?.sellPrice ?: 0L).toString()) }
        var stock by remember(init) { mutableStateOf(formatStockNumber(init?.stockQty ?: 10.0)) }
        var minStock by remember(init) { mutableStateOf(formatStockNumber(init?.minStock ?: 5.0)) }
        var unit by remember(init) { mutableStateOf(init?.unit ?: "pcs") }
        var trackStock by remember(init) { mutableStateOf(init?.trackStock ?: true) }
        var expiryMs by remember(init) { mutableStateOf(init?.expiryDateMillis) }
        var showDatePicker by remember { mutableStateOf(false) }
        var priceNote by remember(init) { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showForm = false },
            title = { Text(if (init == null) "Tambah Produk" else "Edit Produk") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nama Produk / Jasa") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = sku, onValueChange = { sku = it }, label = { Text("SKU") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = unit, onValueChange = { unit = it }, label = { Text("Satuan") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = cat, onValueChange = { cat = it }, label = { Text("Kategori") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    if (categories.isNotEmpty()) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(categories, key = { it.id }) { c ->
                                FilterChip(
                                    selected = cat == c.name,
                                    onClick = { cat = c.name },
                                    label = { Text(c.name) }
                                )
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = cost,
                            onValueChange = { cost = it.filter(Char::isDigit) },
                            label = { Text("Modal (Rp)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = sell,
                            onValueChange = { sell = it.filter(Char::isDigit) },
                            label = { Text("Jual (Rp)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = trackStock, onCheckedChange = { trackStock = it })
                        Text("Lacak stok barang", style = MaterialTheme.typography.bodySmall)
                    }
                    if (trackStock) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = stock,
                                onValueChange = { stock = it },
                                label = { Text("Stok") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = minStock,
                                onValueChange = { minStock = it },
                                label = { Text("Stok Min.") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { showDatePicker = true },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.CalendarToday, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text(expiryMs?.let { "Exp: ${dateFmt.format(Date(it))}" } ?: "Set Tanggal Expired")
                        }
                        if (expiryMs != null) {
                            IconButton(onClick = { expiryMs = null }) {
                                Icon(Icons.Filled.Clear, contentDescription = "Hapus tanggal expired")
                            }
                        }
                    }
                    OutlinedTextField(value = priceNote, onValueChange = { priceNote = it }, label = { Text("Catatan harga (opsional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (name.isNotBlank()) {
                        onSave(
                            EcoProductEntity(
                                id = init?.id ?: 0L,
                                moduleCode = moduleCode,
                                name = name.trim(),
                                sku = sku.trim(),
                                categoryName = cat.ifBlank { "Umum" },
                                costPrice = cost.toLongOrNull() ?: 0L,
                                sellPrice = sell.toLongOrNull() ?: 0L,
                                stockQty = stock.replace(',', '.').toDoubleOrNull() ?: 0.0,
                                minStock = minStock.replace(',', '.').toDoubleOrNull() ?: 5.0,
                                unit = unit.ifBlank { "pcs" },
                                trackStock = trackStock,
                                expiryDateMillis = expiryMs
                            ),
                            priceNote
                        )
                        showForm = false
                    }
                }) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showForm = false }) { Text("Batal") } }
        )

        if (showDatePicker) {
            val pickerState = rememberDatePickerState(initialSelectedDateMillis = expiryMs ?: System.currentTimeMillis())
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    TextButton(onClick = {
                        expiryMs = pickerState.selectedDateMillis
                        showDatePicker = false
                    }) { Text("Pilih") }
                },
                dismissButton = {
                    TextButton(onClick = { showDatePicker = false }) { Text("Batal") }
                }
            ) {
                DatePicker(state = pickerState)
            }
        }
    }
}

@Composable
fun EcoCategoriesScreen(
    moduleCode: String,
    categories: List<EcoCategoryEntity>,
    onAdd: (String) -> Unit,
    onDelete: (Long) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var showAdd by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }

    Scaffold(
        contentWindowInsets = WindowInsets.navigationBars,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { name = ""; showAdd = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                shape = CircleShape
            ) { Icon(Icons.Filled.Add, contentDescription = "Tambah Kategori") }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            EcosystemModuleHeader(
                title = "Kategori",
                subtitle = EcosystemMenuSpecs.moduleLabel(moduleCode),
                icon = Icons.Filled.Category,
                onBack = onBack,
                stat1Label = "Total Kategori",
                stat1Value = "${categories.size}",
                stat2Label = "Modul",
                stat2Value = moduleCode,
                stat3Label = "Isolasi",
                stat3Value = "Mandiri"
            )
            LazyColumn(
                contentPadding = PaddingValues(16.dp, 14.dp, 16.dp, 96.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(categories, key = { it.id }) { c ->
                    ModernElevatedCard(shape = RoundedCornerShape(16.dp), elevation = 2.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(c.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            IconButton(onClick = { onDelete(c.id) }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAdd) {
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Tambah Kategori") },
            text = { OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nama Kategori") }, singleLine = true) },
            confirmButton = {
                Button(onClick = {
                    if (name.isNotBlank()) { onAdd(name); showAdd = false }
                }) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Batal") } }
        )
    }
}

@Composable
fun EcoStockScreen(
    moduleCode: String,
    products: List<EcoProductEntity>,
    initialLowOnly: Boolean = false,
    onConsumeInitialFilter: () -> Unit = {},
    onAdjust: (EcoProductEntity, Double) -> Unit,
    onSetStock: (EcoProductEntity, Double) -> Unit = { _, _ -> },
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var searchQuery by remember { mutableStateOf("") }
    var lowOnly by remember { mutableStateOf(initialLowOnly) }
    var setTarget by remember { mutableStateOf<EcoProductEntity?>(null) }

    LaunchedEffect(initialLowOnly) {
        if (initialLowOnly) {
            lowOnly = true
            onConsumeInitialFilter()
        }
    }

    val tracked = remember(products) { products.filter { it.trackStock } }
    val lowCount = tracked.count { it.isLowStock }
    val filtered = remember(tracked, searchQuery, lowOnly) {
        tracked.filter { p ->
            val matchFilter = !lowOnly || p.isLowStock
            val q = searchQuery.trim().lowercase()
            val matchQuery = q.isEmpty() || p.name.lowercase().contains(q) || p.sku.lowercase().contains(q)
            matchFilter && matchQuery
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        EcosystemModuleHeader(
            title = "Kelola Stok",
            subtitle = EcosystemMenuSpecs.moduleLabel(moduleCode),
            icon = Icons.Filled.Inventory2,
            onBack = onBack,
            stat1Label = "Item Stok",
            stat1Value = "${tracked.size}",
            stat2Label = "Menipis",
            stat2Value = "$lowCount",
            stat3Label = "Aman",
            stat3Value = "${tracked.size - lowCount}"
        )
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                placeholder = { Text("Cari produk atau SKU...") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !lowOnly,
                    onClick = { lowOnly = false },
                    label = { Text("Semua (${tracked.size})") }
                )
                FilterChip(
                    selected = lowOnly,
                    onClick = { lowOnly = true },
                    label = { Text("Menipis ($lowCount)") }
                )
            }
        }
        LazyColumn(
            contentPadding = PaddingValues(16.dp, 4.dp, 16.dp, 32.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (filtered.isEmpty()) {
                item {
                    Text(
                        text = if (lowOnly) "Tidak ada produk dengan stok menipis." else "Tidak ada item stok yang cocok.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 24.dp)
                    )
                }
            } else {
                items(filtered, key = { it.id }) { p ->
                    ModernElevatedCard(shape = RoundedCornerShape(18.dp), elevation = 2.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(p.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    "Min: ${formatStockNumber(p.minStock)} ${p.unit} • Ketuk angka untuk ubah",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (p.isLowStock) {
                                    Spacer(Modifier.height(4.dp))
                                    EcoStatusChip("Perlu Restok", Color(0xFFD97706))
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { onAdjust(p, -1.0) }) {
                                    Icon(Icons.Filled.Remove, contentDescription = "Kurangi Stok")
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clickable { setTarget = p }
                                ) {
                                    Text(
                                        text = formatStockNumber(p.stockQty),
                                        fontFamily = JetBrainsMono,
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.titleMedium,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                                IconButton(onClick = { onAdjust(p, 1.0) }) {
                                    Icon(Icons.Filled.Add, contentDescription = "Tambah Stok", tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    setTarget?.let { target ->
        var valueText by remember(target) { mutableStateOf(formatStockNumber(target.stockQty)) }
        AlertDialog(
            onDismissRequest = { setTarget = null },
            title = { Text("Atur Stok: ${target.name}") },
            text = {
                OutlinedTextField(
                    value = valueText,
                    onValueChange = { valueText = it },
                    label = { Text("Jumlah Stok (${target.unit})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    val v = valueText.replace(',', '.').toDoubleOrNull()
                    if (v != null && v >= 0.0) {
                        onSetStock(target, v)
                        setTarget = null
                    }
                }) { Text("Simpan") }
            },
            dismissButton = {
                TextButton(onClick = { setTarget = null }) { Text("Batal") }
            }
        )
    }
}

@Composable
fun EcoPriceNotesScreen(
    moduleCode: String,
    notes: List<EcoPriceNoteEntity>,
    onAddNote: (productName: String, oldCost: Long, newCost: Long, oldSell: Long, newSell: Long, note: String) -> Unit,
    onDeleteNote: (Long) -> Unit = {},
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var showAdd by remember { mutableStateOf(false) }
    val fmt = remember { SimpleDateFormat("dd MMM HH:mm", Locale.forLanguageTag("id-ID")) }

    Scaffold(
        contentWindowInsets = WindowInsets.navigationBars,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAdd = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                shape = CircleShape
            ) { Icon(Icons.Filled.Add, contentDescription = "Tambah Catatan Harga") }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            EcosystemModuleHeader(
                title = "Catatan Harga",
                subtitle = EcosystemMenuSpecs.moduleLabel(moduleCode),
                icon = Icons.Filled.Paid,
                onBack = onBack,
                stat1Label = "Total Catatan",
                stat1Value = "${notes.size}",
                stat2Label = "Modul",
                stat2Value = moduleCode,
                stat3Label = "Status",
                stat3Value = "Aktif"
            )
            LazyColumn(
                contentPadding = PaddingValues(16.dp, 14.dp, 16.dp, 96.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(notes, key = { it.id }) { n ->
                    ModernElevatedCard(shape = RoundedCornerShape(16.dp), elevation = 2.dp) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(n.productName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                                    Text(fmt.format(Date(n.createdAt)), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                IconButton(onClick = { onDeleteNote(n.id) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Hapus catatan", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text("Modal: ${formatRupiah(n.oldCost)} → ${formatRupiah(n.newCost)}", fontFamily = JetBrainsMono, fontSize = 12.sp)
                            Text("Jual: ${formatRupiah(n.oldSell)} → ${formatRupiah(n.newSell)}", fontFamily = JetBrainsMono, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                            if (n.note.isNotBlank()) {
                                Spacer(Modifier.height(4.dp))
                                Text(n.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAdd) {
        var prod by remember { mutableStateOf("") }
        var oldC by remember { mutableStateOf("0") }
        var newC by remember { mutableStateOf("0") }
        var oldS by remember { mutableStateOf("0") }
        var newS by remember { mutableStateOf("0") }
        var note by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Catatan Perubahan Harga") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(value = prod, onValueChange = { prod = it }, label = { Text("Nama Produk") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = oldC, onValueChange = { oldC = it.filter(Char::isDigit) }, label = { Text("Modal Lama") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = newC, onValueChange = { newC = it.filter(Char::isDigit) }, label = { Text("Modal Baru") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = oldS, onValueChange = { oldS = it.filter(Char::isDigit) }, label = { Text("Jual Lama") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = newS, onValueChange = { newS = it.filter(Char::isDigit) }, label = { Text("Jual Baru") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Alasan / Catatan") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (prod.isNotBlank()) {
                        onAddNote(prod, oldC.toLongOrNull() ?: 0L, newC.toLongOrNull() ?: 0L, oldS.toLongOrNull() ?: 0L, newS.toLongOrNull() ?: 0L, note)
                        showAdd = false
                    }
                }) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Batal") } }
        )
    }
}
