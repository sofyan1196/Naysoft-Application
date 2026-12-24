package com.example.ui.pos

import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.CategoryEntity
import com.example.data.local.ProductEntity
import com.example.data.local.ProductVariantEntity
import com.example.data.local.PromoRuleEntity
import com.example.data.local.PromoType
import com.example.data.local.StoreSettingsEntity
import com.example.printer.EscPosPrinter
import com.example.util.ExcelCsvHelper
import com.example.util.ImportParseResult
import com.example.util.ImportedProductRow
import com.example.util.formatRupiah

// ============================================================
// 1. CATEGORIES MANAGER
// ============================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoriesManagerScreen(
    categories: List<CategoryEntity>,
    products: List<ProductEntity>,
    onSaveCategory: (CategoryEntity) -> Unit,
    onDeleteCategory: (CategoryEntity) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var editing by remember { mutableStateOf<CategoryEntity?>(null) }
    var showForm by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Kelola Kategori") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { editing = null; showForm = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier.testTag("add_category_fab")
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Tambah kategori")
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 92.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(categories, key = { it.id }) { cat ->
                val prodCount = products.count { it.categoryId == cat.id }
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Icon(
                                imageVector = categoryIcon(cat.iconKey),
                                contentDescription = cat.name,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(cat.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("$prodCount produk", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = { editing = cat; showForm = true }) {
                            Icon(Icons.Filled.Edit, contentDescription = "Ubah kategori")
                        }
                        IconButton(onClick = { onDeleteCategory(cat) }) {
                            Icon(Icons.Filled.DeleteOutline, contentDescription = "Hapus kategori", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }

    if (showForm) {
        var name by remember { mutableStateOf(editing?.name.orEmpty()) }
        var iconKey by remember { mutableStateOf(editing?.iconKey ?: "food") }
        val iconOptions = listOf("food" to "Makanan", "drink" to "Minuman", "snack" to "Snack", "bundle" to "Paket", "grocery" to "Sembako", "service" to "Jasa")

        AlertDialog(
            onDismissRequest = { showForm = false },
            title = { Text(if (editing == null) "Kategori Baru" else "Edit Kategori") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Nama Kategori *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Pilih Ikon:", style = MaterialTheme.typography.labelMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(iconOptions) { (key, label) ->
                            FilterChip(
                                selected = iconKey == key,
                                onClick = { iconKey = key },
                                label = { Text(label) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.isNotBlank()) {
                            onSaveCategory(
                                CategoryEntity(
                                    id = editing?.id ?: 0L,
                                    name = name.trim(),
                                    iconKey = iconKey,
                                    sortOrder = editing?.sortOrder ?: (categories.size + 1)
                                )
                            )
                            showForm = false
                        }
                    },
                    shape = CircleShape
                ) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showForm = false }) { Text("Batal") } }
        )
    }
}

// ============================================================
// 2. PROMO MANAGER (Tebus Murah, Beli X Gratis Y, Diskon Massal)
// ============================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PromoManagerScreen(
    promoRules: List<PromoRuleEntity>,
    products: List<ProductEntity>,
    categories: List<CategoryEntity>,
    onSavePromo: (PromoRuleEntity) -> Unit,
    onDeletePromo: (PromoRuleEntity) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var editing by remember { mutableStateOf<PromoRuleEntity?>(null) }
    var showForm by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Promo & Diskon Massal") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { editing = null; showForm = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier.testTag("add_promo_fab")
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Tambah promo")
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 92.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (promoRules.isEmpty()) {
                item {
                    Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Filled.LocalOffer, contentDescription = null, modifier = Modifier.size(36.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(8.dp))
                            Text("Belum ada aturan promo", style = MaterialTheme.typography.titleSmall)
                            Text("Buat promo Tebus Murah, Beli X Gratis Y, atau Diskon Massal.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            items(promoRules, key = { it.id }) { rule ->
                val pType = PromoType.safeValueOf(rule.type)
                val summary = when (pType) {
                    PromoType.REDEEM_CHEAP -> "Min. belanja ${formatRupiah(rule.minSpend)} → tebus ${rule.targetProductName} seharga ${formatRupiah(rule.specialPrice)}"
                    PromoType.BUY_X_GET_Y -> "Beli ${rule.buyQty} ${rule.targetProductName} gratis ${rule.freeQty}"
                    PromoType.BULK_DISCOUNT -> {
                        val disc = if (rule.discountPercent > 0) "${rule.discountPercent.toInt()}%" else formatRupiah(rule.discountNominal)
                        val scope = when {
                            rule.targetCategoryId != null -> categories.firstOrNull { it.id == rule.targetCategoryId }?.name ?: "Kategori"
                            rule.targetProductId != null -> rule.targetProductName
                            else -> "Semua Produk"
                        }
                        "Diskon $disc untuk $scope (min. ${formatRupiah(rule.minSpend)})"
                    }
                }
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                MiniBadge(pType.label, MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
                                Spacer(Modifier.height(4.dp))
                                Text(rule.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(
                                checked = rule.active,
                                onCheckedChange = { onSavePromo(rule.copy(active = it)) }
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            TextButton(onClick = { editing = rule; showForm = true }) { Text("Edit") }
                            TextButton(onClick = { onDeletePromo(rule) }) { Text("Hapus", color = MaterialTheme.colorScheme.error) }
                        }
                    }
                }
            }
        }
    }

    if (showForm) {
        var name by remember { mutableStateOf(editing?.name.orEmpty()) }
        var type by remember { mutableStateOf(editing?.let { PromoType.safeValueOf(it.type) } ?: PromoType.BUY_X_GET_Y) }
        var targetProductId by remember { mutableStateOf(editing?.targetProductId ?: products.firstOrNull()?.id) }
        var targetCategoryId by remember { mutableStateOf(editing?.targetCategoryId) }
        var minSpend by remember { mutableStateOf(editing?.minSpend?.takeIf { it > 0 }?.toString().orEmpty()) }
        var buyQty by remember { mutableStateOf(editing?.buyQty?.takeIf { it > 0 }?.toString() ?: "2") }
        var freeQty by remember { mutableStateOf(editing?.freeQty?.takeIf { it > 0 }?.toString() ?: "1") }
        var specialPrice by remember { mutableStateOf(editing?.specialPrice?.takeIf { it > 0 }?.toString().orEmpty()) }
        var discPercent by remember { mutableStateOf(editing?.discountPercent?.takeIf { it > 0 }?.toInt()?.toString().orEmpty()) }
        var discNominal by remember { mutableStateOf(editing?.discountNominal?.takeIf { it > 0 }?.toString().orEmpty()) }

        AlertDialog(
            onDismissRequest = { showForm = false },
            title = { Text(if (editing == null) "Tambah Promo" else "Edit Promo") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nama Promo *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(PromoType.entries) { t ->
                            FilterChip(selected = type == t, onClick = { type = t }, label = { Text(t.label, fontSize = 11.sp) })
                        }
                    }
                    when (type) {
                        PromoType.REDEEM_CHEAP -> {
                            Text("Pilih Produk Tebus Murah:", style = MaterialTheme.typography.labelSmall)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(products, key = { it.id }) { p ->
                                    FilterChip(selected = targetProductId == p.id, onClick = { targetProductId = p.id }, label = { Text(p.name, maxLines = 1) })
                                }
                            }
                            OutlinedTextField(value = minSpend, onValueChange = { minSpend = it.filter { c -> c.isDigit() } }, label = { Text("Min. Belanja (Rp)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                            OutlinedTextField(value = specialPrice, onValueChange = { specialPrice = it.filter { c -> c.isDigit() } }, label = { Text("Harga Tebus Spesial (Rp)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                        }
                        PromoType.BUY_X_GET_Y -> {
                            Text("Pilih Produk Promo:", style = MaterialTheme.typography.labelSmall)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(products, key = { it.id }) { p ->
                                    FilterChip(selected = targetProductId == p.id, onClick = { targetProductId = p.id }, label = { Text(p.name, maxLines = 1) })
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(value = buyQty, onValueChange = { buyQty = it.filter { c -> c.isDigit() } }, label = { Text("Beli (X)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                                OutlinedTextField(value = freeQty, onValueChange = { freeQty = it.filter { c -> c.isDigit() } }, label = { Text("Gratis (Y)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                            }
                        }
                        PromoType.BULK_DISCOUNT -> {
                            Text("Target Kategori (kosong = Semua):", style = MaterialTheme.typography.labelSmall)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                item { FilterChip(selected = targetCategoryId == null, onClick = { targetCategoryId = null }, label = { Text("Semua") }) }
                                items(categories, key = { it.id }) { c ->
                                    FilterChip(selected = targetCategoryId == c.id, onClick = { targetCategoryId = c.id }, label = { Text(c.name) })
                                }
                            }
                            OutlinedTextField(value = minSpend, onValueChange = { minSpend = it.filter { c -> c.isDigit() } }, label = { Text("Min. Belanja (Rp)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(value = discPercent, onValueChange = { discPercent = it.filter { c -> c.isDigit() } }, label = { Text("Diskon (%)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                                OutlinedTextField(value = discNominal, onValueChange = { discNominal = it.filter { c -> c.isDigit() } }, label = { Text("Atau Rp") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.isBlank()) return@Button
                        val prod = products.firstOrNull { it.id == targetProductId }
                        onSavePromo(
                            PromoRuleEntity(
                                id = editing?.id ?: 0L,
                                name = name.trim(),
                                type = type.name,
                                targetProductId = if (type == PromoType.BULK_DISCOUNT) null else targetProductId,
                                targetProductName = if (type == PromoType.BULK_DISCOUNT) "" else prod?.name.orEmpty(),
                                targetCategoryId = if (type == PromoType.BULK_DISCOUNT) targetCategoryId else null,
                                minSpend = minSpend.toLongOrNull() ?: 0L,
                                buyQty = buyQty.toIntOrNull() ?: 0,
                                freeQty = freeQty.toIntOrNull() ?: 0,
                                specialPrice = specialPrice.toLongOrNull() ?: 0L,
                                discountPercent = discPercent.toDoubleOrNull() ?: 0.0,
                                discountNominal = discNominal.toLongOrNull() ?: 0L,
                                active = editing?.active ?: true
                            )
                        )
                        showForm = false
                    },
                    shape = CircleShape
                ) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showForm = false }) { Text("Batal") } }
        )
    }
}

// ============================================================
// 3. LABEL PRINTER (Harga & Barcode CODE128 Thermal)
// ============================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LabelPrinterScreen(
    settings: StoreSettingsEntity,
    products: List<ProductEntity>,
    variants: List<ProductVariantEntity>,
    isPrinting: Boolean,
    onPrintLabel: (ProductEntity, ProductVariantEntity?, Boolean, Boolean, Boolean, Int) -> Unit,
    onOpenPrinterSettings: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var selectedProduct by remember(products) { mutableStateOf(products.firstOrNull()) }
    var selectedVariant by remember { mutableStateOf<ProductVariantEntity?>(null) }
    var showStoreName by remember { mutableStateOf(true) }
    var showWholesale by remember { mutableStateOf(true) }
    var showBarcode by remember { mutableStateOf(true) }
    var copies by remember { mutableIntStateOf(1) }

    val prodVariants = remember(selectedProduct, variants) {
        selectedProduct?.let { p -> variants.filter { it.productId == p.id } }.orEmpty()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Cetak Label Harga & Barcode") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Pilih Produk", style = MaterialTheme.typography.titleMedium)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(products, key = { it.id }) { p ->
                    FilterChip(
                        selected = selectedProduct?.id == p.id,
                        onClick = { selectedProduct = p; selectedVariant = null },
                        label = { Text(p.name, maxLines = 1) }
                    )
                }
            }
            if (prodVariants.isNotEmpty()) {
                Text("Pilih Varian (opsional)", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(selected = selectedVariant == null, onClick = { selectedVariant = null }, label = { Text("Induk") })
                    }
                    items(prodVariants, key = { it.id }) { v ->
                        FilterChip(selected = selectedVariant?.id == v.id, onClick = { selectedVariant = v }, label = { Text(v.name) })
                    }
                }
            }

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Tampilkan Nama Toko", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = showStoreName, onCheckedChange = { showStoreName = it })
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Tampilkan Harga Grosir", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = showWholesale, onCheckedChange = { showWholesale = it })
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Cetak Barcode (CODE128)", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = showBarcode, onCheckedChange = { showBarcode = it })
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Jumlah Salinan Label", style = MaterialTheme.typography.bodyMedium)
                        QuantityStepper(
                            quantity = copies,
                            onDecrement = { if (copies > 1) copies-- },
                            onIncrement = { if (copies < 50) copies++ },
                            canIncrement = copies < 50
                        )
                    }
                }
            }

            selectedProduct?.let { prod ->
                val previewText = remember(prod, selectedVariant, showStoreName, showWholesale, showBarcode, settings) {
                    EscPosPrinter.formatLabelPreviewText(
                        product = prod,
                        variant = selectedVariant,
                        storeName = settings.storeName,
                        showStoreName = showStoreName,
                        showWholesale = showWholesale,
                        showBarcode = showBarcode,
                        paperWidthMm = settings.paperWidthMm
                    )
                }
                Text("Pratinjau Label Thermal (${settings.paperWidthMm}mm)", style = MaterialTheme.typography.titleSmall)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        ThermalPaperCard(paperWidthMm = settings.paperWidthMm, receiptText = previewText)
                    }
                }

                if (settings.printerMacAddress.isNullOrBlank()) {
                    OutlinedButton(onClick = onOpenPrinterSettings, shape = CircleShape, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                        Text("Atur Printer Bluetooth Terlebih Dahulu")
                    }
                }
                Button(
                    onClick = { onPrintLabel(prod, selectedVariant, showStoreName, showWholesale, showBarcode, copies) },
                    enabled = !isPrinting,
                    shape = CircleShape,
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("print_label_button")
                ) {
                    Icon(Icons.Filled.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(if (isPrinting) "Mencetak..." else "Cetak $copies Label Barcode")
                }
            }
        }
    }
}

// ============================================================
// 4. IMPORT / EXPORT EXCEL (.xlsx) & CSV
// ============================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImportExportScreen(
    products: List<ProductEntity>,
    categories: List<CategoryEntity>,
    onImportRows: (List<ImportedProductRow>, (Int) -> Unit) -> Unit,
    onPostMessage: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    var parseResult by remember { mutableStateOf<ImportParseResult?>(null) }
    var pickedFileName by remember { mutableStateOf("") }

    val openDocLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            val fileName = queryFileName(context, uri) ?: "produk.csv"
            pickedFileName = fileName
            parseResult = ExcelCsvHelper.parseImportFile(context, uri, fileName)
        }
    }

    val saveTemplateXlsx = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    ) { uri ->
        uri?.let {
            context.contentResolver.openOutputStream(it)?.use { os -> ExcelCsvHelper.writeTemplateXlsx(os) }
            onPostMessage("Template Excel (.xlsx) berhasil disimpan!")
        }
    }

    val saveTemplateCsv = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        uri?.let {
            context.contentResolver.openOutputStream(it)?.use { os -> ExcelCsvHelper.writeTemplateCsv(os) }
            onPostMessage("Template CSV berhasil disimpan!")
        }
    }

    val exportXlsx = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    ) { uri ->
        uri?.let {
            context.contentResolver.openOutputStream(it)?.use { os ->
                ExcelCsvHelper.writeProductsXlsx(os, products, categories)
            }
            onPostMessage("${products.size} produk diekspor ke Excel (.xlsx)!")
        }
    }

    val exportCsv = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        uri?.let {
            context.contentResolver.openOutputStream(it)?.use { os ->
                ExcelCsvHelper.writeProductsCsv(os, products, categories)
            }
            onPostMessage("${products.size} produk diekspor ke CSV!")
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Import & Export Excel / CSV") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("1. Unduh Template Contoh", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            "Kolom didukung: Nama, SKU, Kategori, Harga Jual, Harga Grosir, Harga Modal, Stok, Stok Minimum, Satuan, Tanpa Stok (YA/TIDAK), Kadaluarsa (YYYY-MM-DD), Catatan Harga.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { saveTemplateXlsx.launch("template_produk_naysoft.xlsx") },
                                shape = CircleShape,
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Template .XLSX", fontSize = 12.sp)
                            }
                            OutlinedButton(
                                onClick = { saveTemplateCsv.launch("template_produk_naysoft.csv") },
                                shape = CircleShape,
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Template .CSV", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("2. Pilih File untuk Diimpor", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Button(
                            onClick = {
                                openDocLauncher.launch(
                                    arrayOf(
                                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                                        "text/csv",
                                        "text/comma-separated-values",
                                        "text/plain",
                                        "*/*"
                                    )
                                )
                            },
                            shape = CircleShape,
                            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("pick_import_file_button")
                        ) {
                            Icon(Icons.Filled.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Pilih File Excel (.xlsx) / CSV")
                        }
                        if (pickedFileName.isNotBlank()) {
                            Text("File terpilih: $pickedFileName", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }

            parseResult?.let { result ->
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Pratinjau Import: ${result.rows.size} produk valid", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            if (result.errors.isNotEmpty()) {
                                Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.errorContainer) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text("${result.errors.size} baris dilewati:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onErrorContainer)
                                        result.errors.take(4).forEach {
                                            Text("• $it", fontSize = 11.sp, color = MaterialTheme.colorScheme.onErrorContainer)
                                        }
                                    }
                                }
                            }
                            result.rows.take(5).forEach { r ->
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${r.name} (${r.sku})", style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                    Text(formatRupiah(r.sellPrice), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                }
                            }
                            if (result.rows.size > 5) {
                                Text("... dan ${result.rows.size - 5} produk lainnya", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (result.rows.isNotEmpty()) {
                                Button(
                                    onClick = {
                                        onImportRows(result.rows) {
                                            parseResult = null
                                            pickedFileName = ""
                                        }
                                    },
                                    shape = CircleShape,
                                    modifier = Modifier.fillMaxWidth().height(50.dp)
                                ) { Text("Konfirmasi Import ${result.rows.size} Produk") }
                            }
                        }
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("3. Ekspor Katalog Saat Ini (${products.size} produk)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { exportXlsx.launch("katalog_naysoft.xlsx") },
                                shape = CircleShape,
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) { Text("Ekspor .XLSX", fontSize = 12.sp) }
                            OutlinedButton(
                                onClick = { exportCsv.launch("katalog_naysoft.csv") },
                                shape = CircleShape,
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) { Text("Ekspor .CSV", fontSize = 12.sp) }
                        }
                    }
                }
            }
        }
    }
}

private fun queryFileName(context: android.content.Context, uri: Uri): String? {
    return try {
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (idx >= 0 && cursor.moveToFirst()) cursor.getString(idx) else null
        }
    } catch (_: Exception) {
        null
    }
}
