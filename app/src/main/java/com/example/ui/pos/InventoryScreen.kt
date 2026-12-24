package com.example.ui.pos

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.BundleComponentEntity
import com.example.data.local.CategoryEntity
import com.example.data.local.PriceHistoryEntity
import com.example.data.local.PriceTierEntity
import com.example.data.local.ProductEntity
import com.example.data.local.ProductVariantEntity
import com.example.data.local.StockMovementType
import com.example.util.formatDateOnly
import com.example.util.formatDateTime
import com.example.util.formatRupiah
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class InventoryFilter(val label: String) {
    ALL("Semua"),
    LOW_STOCK("Stok Menipis"),
    NEAR_EXPIRY("Expired"),
    LOSS("Jual Rugi"),
    BUNDLE("Paket"),
    NO_STOCK("Tanpa Stok")
}

@Composable
fun InventoryScreen(
    categories: List<CategoryEntity>,
    products: List<ProductEntity>,
    variants: List<ProductVariantEntity> = emptyList(),
    bundleComponents: List<BundleComponentEntity> = emptyList(),
    priceTiers: List<PriceTierEntity> = emptyList(),
    priceHistory: List<PriceHistoryEntity> = emptyList(),
    prefillSkuForCreate: String? = null,
    onConsumePrefillSku: () -> Unit = {},
    initialFilterName: String? = null,
    onConsumeInitialFilter: () -> Unit = {},
    onSaveProductFull: (ProductEntity, List<ProductVariantEntity>, List<BundleComponentEntity>, List<PriceTierEntity>, String) -> Unit,
    onDeleteProduct: (ProductEntity) -> Unit,
    onAdjustStock: (ProductEntity, Int, StockMovementType, String) -> Unit,
    onAddCategory: (String) -> Unit,
    onOpenImportExport: () -> Unit = {}
) {
    var search by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<Long?>(null) }
    var activeFilter by remember { mutableStateOf(InventoryFilter.ALL) }

    LaunchedEffect(initialFilterName) {
        if (!initialFilterName.isNullOrBlank()) {
            InventoryFilter.entries.firstOrNull { it.name == initialFilterName }?.let {
                activeFilter = it
            }
            onConsumeInitialFilter()
        }
    }

    var editingProduct by remember { mutableStateOf<ProductEntity?>(null) }
    var showCreateForm by remember(prefillSkuForCreate) { mutableStateOf(!prefillSkuForCreate.isNullOrBlank()) }
    var stockAdjustProduct by remember { mutableStateOf<ProductEntity?>(null) }
    var showAddCategoryDialog by remember { mutableStateOf(false) }
    var newCategoryName by remember { mutableStateOf("") }

    val lowStockCount = remember(products) { products.count { it.isLowStock } }
    val nearExpiryCount = remember(products) { products.count { it.isNearExpiry } }
    val lossCount = remember(products) { products.count { it.costPrice > 0L && it.sellPrice < it.costPrice } }
    val assetValue = remember(products) {
        products.filter { it.trackStock && !it.isBundle }.sumOf { it.costPrice * it.stock.coerceAtLeast(0) }
    }
    val variantsByProd = remember(variants) { variants.groupBy { it.productId } }
    val tiersByProd = remember(priceTiers) { priceTiers.groupBy { it.productId } }
    val bundlesByProd = remember(bundleComponents) { bundleComponents.groupBy { it.bundleProductId } }

    val filtered = remember(products, search, selectedCategory, activeFilter) {
        products.filter { p ->
            val matchCat = selectedCategory == null || p.categoryId == selectedCategory
            val matchFilter = when (activeFilter) {
                InventoryFilter.ALL -> true
                InventoryFilter.LOW_STOCK -> p.isLowStock
                InventoryFilter.NEAR_EXPIRY -> p.isNearExpiry
                InventoryFilter.LOSS -> p.costPrice > 0L && p.sellPrice < p.costPrice
                InventoryFilter.BUNDLE -> p.isBundle
                InventoryFilter.NO_STOCK -> !p.trackStock
            }
            val q = search.trim()
            val matchSearch = q.isEmpty() || p.name.contains(q, true) || p.sku.contains(q, true)
            matchCat && matchFilter && matchSearch
        }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateForm = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier.testTag("inventory_add_fab")
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Tambah produk baru")
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Produk & Inventaris", style = MaterialTheme.typography.headlineLarge)
                        Text(
                            "Varian, paket, grosir, expired & stok minimum",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onOpenImportExport, modifier = Modifier.testTag("inventory_import_button")) {
                        Icon(Icons.Filled.UploadFile, contentDescription = "Import / Export Excel & CSV", tint = MaterialTheme.colorScheme.primary)
                    }
                    TextButton(onClick = { showAddCategoryDialog = true }) {
                        Text("+ Kat", fontWeight = FontWeight.Bold)
                    }
                }
            }

            // KPI Summary Strip
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    InventoryKpiCard(
                        label = "Total SKU",
                        value = "${products.size}",
                        tint = MaterialTheme.colorScheme.primary,
                        bg = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.weight(0.85f).clickable { activeFilter = InventoryFilter.ALL }
                    )
                    InventoryKpiCard(
                        label = "Menipis",
                        value = "$lowStockCount",
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        bg = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.weight(0.8f).clickable { activeFilter = InventoryFilter.LOW_STOCK }
                    )
                    InventoryKpiCard(
                        label = "Expired",
                        value = "$nearExpiryCount",
                        tint = MaterialTheme.colorScheme.onErrorContainer,
                        bg = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.weight(0.8f).clickable { activeFilter = InventoryFilter.NEAR_EXPIRY }
                    )
                    InventoryKpiCard(
                        label = "Nilai Stok",
                        value = formatRupiah(assetValue),
                        tint = MaterialTheme.colorScheme.onSurface,
                        bg = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.weight(1.3f)
                    )
                }
            }

            // Search Bar
            item {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text("Cari nama atau kode SKU...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        if (search.isNotEmpty()) {
                            IconButton(onClick = { search = "" }) {
                                Icon(Icons.Filled.Close, contentDescription = "Bersihkan")
                            }
                        }
                    },
                    shape = CircleShape,
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = Color.Transparent
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Special Filter Chips
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(InventoryFilter.entries) { f ->
                        val suffix = when (f) {
                            InventoryFilter.LOW_STOCK -> " ($lowStockCount)"
                            InventoryFilter.NEAR_EXPIRY -> " ($nearExpiryCount)"
                            InventoryFilter.LOSS -> " ($lossCount)"
                            else -> ""
                        }
                        FilterChip(
                            selected = activeFilter == f,
                            onClick = { activeFilter = f },
                            label = { Text("${f.label}$suffix") },
                            leadingIcon = if (f == InventoryFilter.LOW_STOCK || f == InventoryFilter.NEAR_EXPIRY || f == InventoryFilter.LOSS) {
                                { Icon(Icons.Filled.WarningAmber, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            } else null
                        )
                    }
                }
            }

            // Category Filter Chips
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedCategory == null,
                            onClick = { selectedCategory = null },
                            label = { Text("Semua Kategori") }
                        )
                    }
                    items(categories, key = { it.id }) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat.id,
                            onClick = { selectedCategory = if (selectedCategory == cat.id) null else cat.id },
                            label = { Text(cat.name) }
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    ModernEmptyState(
                        icon = Icons.Filled.Inventory,
                        title = "Belum ada produk yang sesuai",
                        description = "Ketuk tombol + di kanan bawah atau Import Excel untuk menambahkan katalog."
                    )
                }
            } else {
                items(filtered, key = { it.id }) { product ->
                    val catName = categories.firstOrNull { it.id == product.categoryId }?.name ?: "Umum"
                    val margin = (product.sellPrice - product.costPrice).coerceAtLeast(0L)
                    val pVars = variantsByProd[product.id].orEmpty()
                    val pTiers = tiersByProd[product.id].orEmpty()
                    ModernElevatedCard(
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.pressScaleClickable(pressedScale = 0.985f) { editingProduct = product }
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                ProductThumbnail(product = product, size = 66.dp)
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = product.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${product.sku} • $catName",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(Modifier.height(3.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = formatRupiah(product.sellPrice),
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold
                                        )
                                        if (product.wholesalePrice > 0L) {
                                            Text(
                                                text = "Grosir ${formatRupiah(product.wholesalePrice)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.secondary
                                            )
                                        }
                                    }
                                    Text(
                                        text = "Modal ${formatRupiah(product.costPrice)} • Margin ${formatRupiah(margin)}",
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.tertiary
                                    )
                                }
                                IconButton(
                                    onClick = { editingProduct = product },
                                    modifier = Modifier.testTag("edit_product_${product.sku.lowercase()}")
                                ) {
                                    Icon(Icons.Filled.Edit, contentDescription = "Ubah produk", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            if (product.priceNote.isNotBlank() || product.expiryDateMillis != null || pVars.isNotEmpty() || pTiers.isNotEmpty()) {
                                Spacer(Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                                    if (pVars.isNotEmpty()) MiniBadge("${pVars.size} Varian", Color(0xFFEDE7F6), Color(0xFF512DA8))
                                    if (pTiers.isNotEmpty()) MiniBadge("${pTiers.size} Tingkat Harga", MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
                                    product.expiryDateMillis?.let { exp ->
                                        MiniBadge(
                                            text = if (product.isExpired) "Exp: ${formatDateOnly(exp)}" else "Exp ${formatDateOnly(exp)}",
                                            bg = if (product.isNearExpiry) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceVariant,
                                            fg = if (product.isNearExpiry) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                if (product.priceNote.isNotBlank()) {
                                    Text(
                                        "Catatan harga: ${product.priceNote}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(top = 3.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (!product.trackStock) {
                                    MiniBadge("Tanpa Stok (∞)", MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
                                } else if (product.isBundle) {
                                    MiniBadge("Produk Paket", Color(0xFFE0F2F1), Color(0xFF00695C))
                                } else {
                                    StockStatusBadge(stock = product.stock, minStock = product.minStock)
                                }
                                if (product.trackStock && !product.isBundle) {
                                    OutlinedButton(
                                        onClick = { stockAdjustProduct = product },
                                        shape = CircleShape,
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("adjust_stock_${product.sku.lowercase()}")
                                    ) {
                                        Text("Stok +/-", fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateForm || editingProduct != null) {
        val currentEdit = editingProduct
        ProductFormBottomSheet(
            initial = currentEdit,
            prefillSku = if (currentEdit == null) prefillSkuForCreate else null,
            categories = categories,
            allProducts = products,
            initialVariants = currentEdit?.let { variantsByProd[it.id].orEmpty() }.orEmpty(),
            initialBundleComponents = currentEdit?.let { bundlesByProd[it.id].orEmpty() }.orEmpty(),
            initialPriceTiers = currentEdit?.let { tiersByProd[it.id].orEmpty() }.orEmpty(),
            productPriceHistory = currentEdit?.let { p -> priceHistory.filter { it.productId == p.id } }.orEmpty(),
            onDismiss = {
                showCreateForm = false
                editingProduct = null
                onConsumePrefillSku()
            },
            onSave = { prod, vList, bList, tList, note ->
                onSaveProductFull(prod, vList, bList, tList, note)
                showCreateForm = false
                editingProduct = null
                onConsumePrefillSku()
            },
            onDelete = currentEdit?.let { prod ->
                {
                    onDeleteProduct(prod)
                    editingProduct = null
                }
            }
        )
    }

    stockAdjustProduct?.let { prod ->
        StockAdjustBottomSheet(
            product = prod,
            onDismiss = { stockAdjustProduct = null },
            onConfirm = { delta, type, note ->
                onAdjustStock(prod, delta, type, note)
                stockAdjustProduct = null
            }
        )
    }

    if (showAddCategoryDialog) {
        AlertDialog(
            onDismissRequest = { showAddCategoryDialog = false },
            title = { Text("Tambah Kategori Baru") },
            text = {
                OutlinedTextField(
                    value = newCategoryName,
                    onValueChange = { newCategoryName = it },
                    label = { Text("Nama kategori") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newCategoryName.isNotBlank()) {
                            onAddCategory(newCategoryName.trim())
                            newCategoryName = ""
                            showAddCategoryDialog = false
                        }
                    },
                    shape = CircleShape
                ) { Text("Simpan") }
            },
            dismissButton = {
                TextButton(onClick = { showAddCategoryDialog = false }) { Text("Batal") }
            }
        )
    }
}

@Composable
private fun InventoryKpiCard(
    label: String,
    value: String,
    tint: Color,
    bg: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = bg
    ) {
        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp)) {
            Text(label, fontSize = 10.sp, color = tint.copy(alpha = 0.85f), maxLines = 1)
            Spacer(Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = tint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProductFormBottomSheet(
    initial: ProductEntity?,
    prefillSku: String?,
    categories: List<CategoryEntity>,
    allProducts: List<ProductEntity>,
    initialVariants: List<ProductVariantEntity>,
    initialBundleComponents: List<BundleComponentEntity>,
    initialPriceTiers: List<PriceTierEntity>,
    productPriceHistory: List<PriceHistoryEntity>,
    onDismiss: () -> Unit,
    onSave: (ProductEntity, List<ProductVariantEntity>, List<BundleComponentEntity>, List<PriceTierEntity>, String) -> Unit,
    onDelete: (() -> Unit)?
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val dateFmt = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US) }

    var name by remember { mutableStateOf(initial?.name.orEmpty()) }
    var sku by remember { mutableStateOf(initial?.sku ?: prefillSku ?: "PRD-${(100..999).random()}") }
    var categoryId by remember { mutableStateOf(initial?.categoryId ?: categories.firstOrNull()?.id ?: 1L) }
    var sellPrice by remember { mutableStateOf(initial?.sellPrice?.toString().orEmpty()) }
    var wholesalePrice by remember { mutableStateOf(initial?.wholesalePrice?.takeIf { it > 0L }?.toString().orEmpty()) }
    var costPrice by remember { mutableStateOf(initial?.costPrice?.toString().orEmpty()) }
    var noStockChecked by remember { mutableStateOf(initial?.let { !it.trackStock } ?: false) }
    var isBundle by remember { mutableStateOf(initial?.isBundle ?: false) }
    var stock by remember { mutableStateOf(initial?.stock?.toString() ?: "10") }
    var minStock by remember { mutableStateOf(initial?.minStock?.toString() ?: "5") }
    var unit by remember { mutableStateOf(initial?.unit ?: "pcs") }
    var expiryText by remember { mutableStateOf(initial?.expiryDateMillis?.let { dateFmt.format(Date(it)) }.orEmpty()) }
    var priceNote by remember { mutableStateOf(initial?.priceNote.orEmpty()) }
    var desc by remember { mutableStateOf(initial?.description.orEmpty()) }
    var photoUri by remember { mutableStateOf(initial?.customImageUri) }
    var errorText by remember { mutableStateOf<String?>(null) }
    var showSkuScanner by remember { mutableStateOf(false) }
    var showHistoryDialog by remember { mutableStateOf(false) }

    // Inline editors
    val variantList = remember { mutableStateListOf<ProductVariantEntity>().apply { addAll(initialVariants) } }
    val tierList = remember { mutableStateListOf<PriceTierEntity>().apply { addAll(initialPriceTiers) } }
    val bundleList = remember { mutableStateListOf<BundleComponentEntity>().apply { addAll(initialBundleComponents) } }

    var newVarName by remember { mutableStateOf("") }
    var newVarPrice by remember { mutableStateOf("") }
    var newVarStock by remember { mutableStateOf("10") }
    var newTierQty by remember { mutableStateOf("") }
    var newTierPrice by remember { mutableStateOf("") }
    var selectedBundleProdId by remember { mutableStateOf<Long?>(null) }
    var newBundleQty by remember { mutableStateOf("1") }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) photoUri = uri.toString() }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 580.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (initial == null) "Tambah Produk Baru" else "Edit Produk",
                    style = MaterialTheme.typography.titleLarge
                )
                Row {
                    if (productPriceHistory.isNotEmpty()) {
                        IconButton(onClick = { showHistoryDialog = true }) {
                            Icon(Icons.Filled.History, contentDescription = "Riwayat harga", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                    if (onDelete != null) {
                        IconButton(onClick = onDelete) {
                            Icon(Icons.Filled.DeleteOutline, contentDescription = "Hapus produk", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(if (photoUri == null) "Pilih Foto Produk (Opsional)" else "Foto Terpilih • Ketuk untuk Ubah")
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nama Produk *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("form_product_name")
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = sku,
                    onValueChange = { sku = it.uppercase() },
                    label = { Text("SKU / Barcode") },
                    singleLine = true,
                    trailingIcon = {
                        IconButton(onClick = { showSkuScanner = true }, modifier = Modifier.testTag("form_product_scan_sku_button")) {
                            Icon(Icons.Filled.QrCodeScanner, contentDescription = "Scan barcode SKU", tint = MaterialTheme.colorScheme.primary)
                        }
                    },
                    modifier = Modifier.weight(1.2f)
                )
                OutlinedTextField(
                    value = unit,
                    onValueChange = { unit = it },
                    label = { Text("Satuan") },
                    singleLine = true,
                    modifier = Modifier.weight(0.7f)
                )
            }

            Text("Kategori", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories, key = { it.id }) { cat ->
                    FilterChip(
                        selected = categoryId == cat.id,
                        onClick = { categoryId = cat.id },
                        label = { Text(cat.name) }
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = sellPrice,
                    onValueChange = { sellPrice = it.filter { c -> c.isDigit() } },
                    label = { Text("Harga Retail *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("form_product_price")
                )
                OutlinedTextField(
                    value = wholesalePrice,
                    onValueChange = { wholesalePrice = it.filter { c -> c.isDigit() } },
                    label = { Text("Harga Grosir") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = costPrice,
                    onValueChange = { costPrice = it.filter { c -> c.isDigit() } },
                    label = { Text("Harga Modal (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = priceNote,
                    onValueChange = { priceNote = it },
                    label = { Text("Catatan Harga") },
                    singleLine = true,
                    modifier = Modifier.weight(1.2f)
                )
            }

            // Tanpa Stok & Produk Paket checkboxes
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f).clickable { noStockChecked = !noStockChecked }
                ) {
                    Checkbox(checked = noStockChecked, onCheckedChange = { noStockChecked = it })
                    Text("Tanpa Stok (Jasa)", style = MaterialTheme.typography.bodySmall)
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f).clickable { isBundle = !isBundle }
                ) {
                    Checkbox(checked = isBundle, onCheckedChange = { isBundle = it })
                    Text("Produk Paket", style = MaterialTheme.typography.bodySmall)
                }
            }

            if (!noStockChecked && !isBundle) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = stock,
                        onValueChange = { stock = it.filter { c -> c.isDigit() } },
                        label = { Text("Stok Saat Ini") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = minStock,
                        onValueChange = { minStock = it.filter { c -> c.isDigit() } },
                        label = { Text("Stok Minimum") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Tanggal Kadaluarsa
            OutlinedTextField(
                value = expiryText,
                onValueChange = { expiryText = it },
                label = { Text("Kadaluarsa (YYYY-MM-DD, opsional)") },
                placeholder = { Text("2027-12-31") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                val presets = listOf("+30 Hr" to 30L, "+90 Hr" to 90L, "+1 Thn" to 365L)
                items(presets) { (label, days) ->
                    FilterChip(
                        selected = false,
                        onClick = { expiryText = dateFmt.format(Date(System.currentTimeMillis() + days * 86_400_000L)) },
                        label = { Text(label, fontSize = 11.sp) }
                    )
                }
                if (expiryText.isNotBlank()) {
                    item {
                        FilterChip(selected = false, onClick = { expiryText = "" }, label = { Text("Hapus Exp", fontSize = 11.sp) })
                    }
                }
            }

            // Bundle Components Editor
            if (isBundle) {
                HorizontalDivider()
                Text("Komponen Isi Paket", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                bundleList.forEachIndexed { idx, comp ->
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("• ${comp.componentName} (x${comp.quantity})", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                        IconButton(onClick = { bundleList.removeAt(idx) }) {
                            Icon(Icons.Filled.Close, contentDescription = "Hapus komponen", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(allProducts.filter { it.id != initial?.id && !it.isBundle }, key = { it.id }) { cand ->
                        FilterChip(
                            selected = selectedBundleProdId == cand.id,
                            onClick = { selectedBundleProdId = cand.id },
                            label = { Text(cand.name, maxLines = 1) }
                        )
                    }
                }
                if (selectedBundleProdId != null) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = newBundleQty,
                            onValueChange = { newBundleQty = it.filter { c -> c.isDigit() } },
                            label = { Text("Qty") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(0.5f)
                        )
                        Button(
                            onClick = {
                                val cand = allProducts.firstOrNull { it.id == selectedBundleProdId } ?: return@Button
                                bundleList.add(
                                    BundleComponentEntity(
                                        bundleProductId = initial?.id ?: 0L,
                                        componentProductId = cand.id,
                                        componentName = cand.name,
                                        quantity = newBundleQty.toIntOrNull()?.coerceAtLeast(1) ?: 1
                                    )
                                )
                                selectedBundleProdId = null
                                newBundleQty = "1"
                            },
                            shape = CircleShape,
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) { Text("+ Tambah Isi") }
                    }
                }
            }

            // Price Tiers Editor (Harga Bertingkat)
            HorizontalDivider()
            Text("Harga Bertingkat (Grosir per Qty)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            tierList.forEachIndexed { idx, tier ->
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Text("• Beli ≥ ${tier.minQty} ${unit.ifBlank { "pcs" }} → ${formatRupiah(tier.unitPrice)}/unit", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                    IconButton(onClick = { tierList.removeAt(idx) }) {
                        Icon(Icons.Filled.Close, contentDescription = "Hapus tier", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = newTierQty,
                    onValueChange = { newTierQty = it.filter { c -> c.isDigit() } },
                    label = { Text("Min Qty") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(0.7f)
                )
                OutlinedTextField(
                    value = newTierPrice,
                    onValueChange = { newTierPrice = it.filter { c -> c.isDigit() } },
                    label = { Text("Harga/Unit") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(
                    onClick = {
                        val mq = newTierQty.toIntOrNull() ?: 0
                        val mp = newTierPrice.toLongOrNull() ?: 0L
                        if (mq > 1 && mp > 0L) {
                            tierList.add(PriceTierEntity(productId = initial?.id ?: 0L, minQty = mq, unitPrice = mp))
                            newTierQty = ""
                            newTierPrice = ""
                        }
                    },
                    shape = CircleShape,
                    modifier = Modifier.height(48.dp)
                ) { Text("+") }
            }

            // Variants Editor
            HorizontalDivider()
            Text("Varian Produk (Rasa / Ukuran)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            variantList.forEachIndexed { idx, v ->
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Text("• ${v.name} — ${formatRupiah(v.sellPrice)} (Stok ${v.stock})", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                    IconButton(onClick = { variantList.removeAt(idx) }) {
                        Icon(Icons.Filled.Close, contentDescription = "Hapus varian", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = newVarName,
                    onValueChange = { newVarName = it },
                    label = { Text("Nama Varian") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = newVarPrice,
                    onValueChange = { newVarPrice = it.filter { c -> c.isDigit() } },
                    label = { Text("Harga") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(0.8f)
                )
                OutlinedTextField(
                    value = newVarStock,
                    onValueChange = { newVarStock = it.filter { c -> c.isDigit() } },
                    label = { Text("Stok") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(0.55f)
                )
            }
            if (newVarName.isNotBlank()) {
                OutlinedButton(
                    onClick = {
                        val p = newVarPrice.toLongOrNull() ?: sellPrice.toLongOrNull() ?: 0L
                        if (p > 0L) {
                            variantList.add(
                                ProductVariantEntity(
                                    productId = initial?.id ?: 0L,
                                    name = newVarName.trim(),
                                    sku = "${sku.trim()}-${newVarName.trim().take(2).uppercase()}",
                                    sellPrice = p,
                                    wholesalePrice = wholesalePrice.toLongOrNull() ?: 0L,
                                    costPrice = costPrice.toLongOrNull() ?: 0L,
                                    stock = newVarStock.toIntOrNull() ?: 0
                                )
                            )
                            newVarName = ""
                            newVarPrice = ""
                            newVarStock = "10"
                        }
                    },
                    shape = CircleShape,
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) { Text("+ Tambah Varian") }
            }

            OutlinedTextField(
                value = desc,
                onValueChange = { desc = it },
                label = { Text("Deskripsi singkat (opsional)") },
                maxLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            errorText?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            Button(
                onClick = {
                    val priceVal = sellPrice.toLongOrNull() ?: 0L
                    if (name.isBlank() || priceVal <= 0L) {
                        errorText = "Nama produk dan harga retail wajib diisi."
                        return@Button
                    }
                    val parsedExpiry = expiryText.trim().takeIf { it.isNotBlank() }?.let {
                        try { dateFmt.parse(it)?.time } catch (_: Exception) { null }
                    }
                    val finalStock = if (variantList.isNotEmpty()) {
                        variantList.sumOf { it.stock }
                    } else {
                        stock.toIntOrNull() ?: 0
                    }
                    val prod = ProductEntity(
                        id = initial?.id ?: 0L,
                        name = name.trim(),
                        sku = sku.trim().ifBlank { "PRD-${System.currentTimeMillis() % 1000}" },
                        categoryId = categoryId,
                        sellPrice = priceVal,
                        wholesalePrice = wholesalePrice.toLongOrNull() ?: 0L,
                        costPrice = costPrice.toLongOrNull() ?: (priceVal * 6 / 10),
                        stock = finalStock,
                        minStock = minStock.toIntOrNull() ?: 5,
                        trackStock = !noStockChecked,
                        expiryDateMillis = parsedExpiry,
                        priceNote = priceNote.trim(),
                        isBundle = isBundle,
                        hasVariants = variantList.isNotEmpty(),
                        unit = unit.trim().ifBlank { "pcs" },
                        imageKey = initial?.imageKey ?: "food_default",
                        customImageUri = photoUri,
                        description = desc.trim()
                    )
                    onSave(prod, variantList.toList(), bundleList.toList(), tierList.toList(), priceNote.trim())
                },
                shape = CircleShape,
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("form_product_save_button")
            ) {
                Text(if (initial == null) "Simpan Produk" else "Simpan Perubahan")
            }
        }
    }

    if (showSkuScanner) {
        BarcodeScannerDialog(
            title = "Scan Barcode SKU Produk",
            subtitle = "Arahkan kamera ke barcode kemasan produk",
            onBarcodeDetected = { code -> sku = code; showSkuScanner = false },
            onDismiss = { showSkuScanner = false }
        )
    }

    if (showHistoryDialog) {
        AlertDialog(
            onDismissRequest = { showHistoryDialog = false },
            title = { Text("Riwayat Perubahan Harga") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    productPriceHistory.take(10).forEach { h ->
                        Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("${formatRupiah(h.oldPrice)} → ${formatRupiah(h.newPrice)}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                                Text(formatDateTime(h.timestamp), fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                if (h.note.isNotBlank()) Text(h.note, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showHistoryDialog = false }) { Text("Tutup") } }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StockAdjustBottomSheet(
    product: ProductEntity,
    onDismiss: () -> Unit,
    onConfirm: (Int, StockMovementType, String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var type by remember { mutableStateOf(StockMovementType.RESTOCK) }
    var amountText by remember { mutableStateOf("10") }
    var note by remember { mutableStateOf("") }

    val amount = amountText.toIntOrNull() ?: 0
    val delta = when (type) {
        StockMovementType.RESTOCK -> amount
        StockMovementType.DAMAGE -> -amount
        else -> amount - product.stock
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Atur Stok • ${product.name}", style = MaterialTheme.typography.titleLarge)
            Text("Stok saat ini: ${product.stock} ${product.unit}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val options = listOf(StockMovementType.RESTOCK, StockMovementType.DAMAGE, StockMovementType.ADJUSTMENT)
                items(options) { opt ->
                    FilterChip(selected = type == opt, onClick = { type = opt }, label = { Text(opt.label) })
                }
            }

            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it.filter { c -> c.isDigit() } },
                label = {
                    Text(
                        when (type) {
                            StockMovementType.RESTOCK -> "Jumlah Tambah Stok"
                            StockMovementType.DAMAGE -> "Jumlah Kurang (Rusak/Hilang)"
                            else -> "Jumlah Stok Fisik Baru"
                        }
                    )
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Catatan (misal: belanja pasar)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = { onConfirm(delta, type, note) },
                enabled = amountText.isNotBlank(),
                shape = CircleShape,
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                val preview = (product.stock + delta).coerceAtLeast(0)
                Text("Simpan • Stok Jadi $preview ${product.unit}")
            }
        }
    }
}
