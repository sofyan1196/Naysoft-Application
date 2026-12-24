package com.example.ui.pos

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BakeryDining
import androidx.compose.material.icons.filled.BluetoothConnected
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.BluetoothDisabled
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.license.LicenseStatus
import com.example.data.local.CategoryEntity
import com.example.data.local.PriceTierEntity
import com.example.data.local.PricingMode
import com.example.data.local.ProductEntity
import com.example.data.local.ProductVariantEntity
import com.example.data.local.ShiftSessionEntity
import com.example.data.local.StoreSettingsEntity
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.TealGlow
import com.example.ui.theme.TealPrimary
import com.example.util.formatRupiah
import com.example.util.resolveProductDrawable

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeKasirScreen(
    settings: StoreSettingsEntity,
    licenseStatus: LicenseStatus,
    offlineMode: Boolean,
    categories: List<CategoryEntity>,
    products: List<ProductEntity>,
    variants: List<ProductVariantEntity> = emptyList(),
    priceTiers: List<PriceTierEntity> = emptyList(),
    todaySummary: AnalyticsSummary,
    checkoutState: CheckoutUiState,
    openBillsCount: Int,
    activeShift: ShiftSessionEntity?,
    isExpandedWidth: Boolean,
    onAddOrIncrement: (ProductEntity, Int, ProductVariantEntity?) -> Unit,
    onSetQtyAndNote: (ProductEntity, Int, String, ProductVariantEntity?) -> Unit,
    onTogglePricingMode: () -> Unit = {},
    onBarcodeScanned: (String) -> Unit,
    onOpenBillsSheet: () -> Unit,
    onOpenShiftScreen: () -> Unit,
    onCancelEdit: () -> Unit,
    onOpenCheckout: () -> Unit,
    onOpenAnalytics: () -> Unit,
    onOpenPrinterSettings: () -> Unit,
    onClearCart: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategoryId by remember { mutableStateOf<Long?>(null) }
    var isGridView by remember { mutableStateOf(true) }
    var sheetProduct by remember { mutableStateOf<ProductEntity?>(null) }
    var variantPickerProduct by remember { mutableStateOf<ProductEntity?>(null) }
    var showScanner by remember { mutableStateOf(false) }

    val filteredProducts = remember(products, searchQuery, selectedCategoryId) {
        products.filter { p ->
            val matchCat = selectedCategoryId == null || p.categoryId == selectedCategoryId
            val q = searchQuery.trim()
            val matchSearch = q.isEmpty() ||
                p.name.contains(q, ignoreCase = true) ||
                p.sku.contains(q, ignoreCase = true)
            matchCat && matchSearch
        }
    }

    val cartQtyMap = remember(checkoutState.cart) {
        checkoutState.cart.filterNot { it.isRedeemPromo }
            .groupBy { it.product.id }
            .mapValues { (_, list) -> list.sumOf { it.quantity } }
    }
    val variantsByProduct = remember(variants) { variants.groupBy { it.productId } }
    val tiersByProduct = remember(priceTiers) { priceTiers.groupBy { it.productId } }
    val effectiveMode = if (settings.isRetailWholesaleEnabled()) checkoutState.pricingMode else PricingMode.RETAIL

    Row(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        // Primary Catalog Pane
        Box(
            modifier = Modifier
                .weight(if (isExpandedWidth) 0.63f else 1f)
                .fillMaxHeight()
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 10.dp,
                    bottom = if (checkoutState.cart.isNotEmpty() && !isExpandedWidth) 104.dp else 28.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Sleek Top Store Bar
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        Brush.linearGradient(listOf(EmeraldDeep, TealPrimary))
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Storefront,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = settings.storeName,
                                    style = MaterialTheme.typography.titleLarge,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (offlineMode) Icons.Outlined.WifiOff else Icons.Outlined.VerifiedUser,
                                        contentDescription = null,
                                        tint = if (offlineMode) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.tertiary,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = if (offlineMode) "Offline • ${licenseStatus.label}" else licenseStatus.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        val printerConnected = !settings.printerMacAddress.isNullOrBlank()
                        IconButton(
                            onClick = onOpenPrinterSettings,
                            modifier = Modifier.testTag("home_printer_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surfaceContainerLowest),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (printerConnected) Icons.Filled.BluetoothConnected else Icons.Outlined.BluetoothDisabled,
                                    contentDescription = "Pengaturan printer Bluetooth",
                                    tint = if (printerConnected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }

                        IconButton(
                            onClick = onOpenCheckout,
                            modifier = Modifier.testTag("home_cart_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surfaceContainerLowest),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ShoppingCart,
                                    contentDescription = "Buka keranjang belanja",
                                    tint = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.size(19.dp)
                                )
                                if (checkoutState.totalItems > 0) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .size(16.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = "${checkoutState.totalItems}",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Floating Search Bar + Gradient Barcode Scanner Button
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Cari menu atau SKU...") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Search,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Filled.Close, contentDescription = "Hapus pencarian")
                                    }
                                }
                            },
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(
                                onSearch = {
                                    val trimmed = searchQuery.trim()
                                    if (trimmed.isNotEmpty()) {
                                        val exactMatch = products.firstOrNull {
                                            it.sku.equals(trimmed, ignoreCase = true)
                                        }
                                        if (exactMatch != null) {
                                            onBarcodeScanned(trimmed)
                                            searchQuery = ""
                                        }
                                    }
                                }
                            ),
                            shape = CircleShape,
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = Color.Transparent
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .shadow(2.dp, CircleShape, ambientColor = Color(0xFF0A4A43).copy(alpha = 0.06f))
                                .testTag("home_search_input")
                        )
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .shadow(4.dp, CircleShape, spotColor = TealPrimary.copy(alpha = 0.35f))
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(EmeraldDeep, TealPrimary)))
                                .pressScaleClickable(pressedScale = 0.92f) { showScanner = true }
                                .testTag("home_scan_barcode_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.QrCodeScanner,
                                contentDescription = "Scan barcode kamera",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                // Edit Nota Active Banner
                if (checkoutState.isEditing) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Icon(Icons.Filled.Edit, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        "Mode Revisi: ${checkoutState.editingReceiptNumber.orEmpty()}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                                TextButton(onClick = onCancelEdit) {
                                    Text("Batal", color = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }

                // Quick Operations + Animated Retail/Grosir Toggle
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ModernElevatedCard(
                                shape = RoundedCornerShape(16.dp),
                                containerColor = if (openBillsCount > 0) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerLowest,
                                elevation = 1.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .pressScaleClickable(onClick = onOpenBillsSheet)
                                    .testTag("home_open_bills_chip")
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        Icons.Filled.ReceiptLong,
                                        contentDescription = null,
                                        tint = if (openBillsCount > 0) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "Open Bill ($openBillsCount)",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (openBillsCount > 0) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1
                                    )
                                }
                            }
                            ModernElevatedCard(
                                shape = RoundedCornerShape(16.dp),
                                containerColor = if (activeShift != null) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLowest,
                                elevation = 1.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .pressScaleClickable(onClick = onOpenShiftScreen)
                                    .testTag("home_shift_chip")
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        Icons.Filled.PointOfSale,
                                        contentDescription = null,
                                        tint = if (activeShift != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = if (activeShift != null) "Shift Aktif" else "Buka Shift",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (activeShift != null) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1
                                    )
                                }
                            }
                        }

                        if (settings.isRetailWholesaleEnabled()) {
                            SlidingSegmentedControl(
                                options = listOf("Harga Retail", "Harga Grosir"),
                                selectedIndex = if (checkoutState.pricingMode == PricingMode.WHOLESALE) 1 else 0,
                                onSelect = { idx ->
                                    val wantWholesale = idx == 1
                                    if (wantWholesale != (checkoutState.pricingMode == PricingMode.WHOLESALE)) {
                                        onTogglePricingMode()
                                    }
                                },
                                activeColor = if (checkoutState.pricingMode == PricingMode.WHOLESALE) {
                                    MaterialTheme.colorScheme.secondary
                                } else {
                                    MaterialTheme.colorScheme.primary
                                },
                                height = 48.dp,
                                tagPrefix = "kasir_mode",
                                modifier = Modifier.testTag("home_pricing_mode_chip")
                            )
                        }
                    }
                }

                // Compact Emerald Hero Revenue Strip
                item {
                    EmeraldHeroBox(
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .pressScaleClickable(pressedScale = 0.98f, onClick = onOpenAnalytics)
                            .testTag("home_summary_banner")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Omzet Hari Ini • ${todaySummary.txCount} struk",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                                Spacer(Modifier.height(2.dp))
                                AnimatedMoneyText(
                                    text = formatRupiah(todaySummary.grossRevenue),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.16f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Analitik", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.width(4.dp))
                                    Icon(Icons.AutoMirrored.Filled.TrendingUp, contentDescription = null, tint = TealGlow, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }

                // Interactive Category Strip
                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 2.dp)
                    ) {
                        item {
                            ModernCategoryPill(
                                label = "Semua",
                                iconKey = "all",
                                selected = selectedCategoryId == null,
                                onClick = { selectedCategoryId = null }
                            )
                        }
                        items(categories, key = { it.id }) { cat ->
                            ModernCategoryPill(
                                label = cat.name,
                                iconKey = cat.iconKey,
                                selected = selectedCategoryId == cat.id,
                                onClick = {
                                    selectedCategoryId = if (selectedCategoryId == cat.id) null else cat.id
                                }
                            )
                        }
                    }
                }

                // Section Title + Interactive Grid / List View Switcher
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Daftar Produk",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${filteredProducts.size} produk tersedia",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                                .padding(2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { isGridView = true },
                                modifier = Modifier.testTag("kasir_view_grid")
                            ) {
                                Icon(
                                    Icons.Filled.GridView,
                                    contentDescription = "Tampilan Grid",
                                    tint = if (isGridView) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            IconButton(
                                onClick = { isGridView = false },
                                modifier = Modifier.testTag("kasir_view_list")
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.ViewList,
                                    contentDescription = "Tampilan Daftar",
                                    tint = if (!isGridView) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                if (filteredProducts.isEmpty()) {
                    item {
                        ModernEmptyState(
                            icon = Icons.Outlined.Inventory2,
                            title = "Produk tidak ditemukan",
                            description = "Coba ubah kata kunci pencarian atau tambah produk baru di tab Produk."
                        )
                    }
                } else if (isGridView) {
                    val rows = filteredProducts.chunked(2)
                    items(rows, key = { it.joinToString("-") { p -> p.id.toString() } }) { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            pair.forEach { product ->
                                val qty = cartQtyMap[product.id] ?: 0
                                val prodVariants = variantsByProduct[product.id].orEmpty()
                                val prodTiers = tiersByProduct[product.id].orEmpty()
                                CashierProductGridCard(
                                    product = product,
                                    quantityInCart = qty,
                                    pricingMode = effectiveMode,
                                    variantCount = prodVariants.size,
                                    tierHint = prodTiers.minByOrNull { it.minQty }?.let { "≥${it.minQty}: ${formatRupiah(it.unitPrice)}" },
                                    modifier = Modifier.weight(1f),
                                    onCardClick = {
                                        if (prodVariants.isNotEmpty()) variantPickerProduct = product else sheetProduct = product
                                    },
                                    onQuickAdd = {
                                        if (prodVariants.isNotEmpty()) variantPickerProduct = product else onAddOrIncrement(product, 1, null)
                                    }
                                )
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                } else {
                    items(filteredProducts, key = { it.id }) { product ->
                        val qty = cartQtyMap[product.id] ?: 0
                        val prodVariants = variantsByProduct[product.id].orEmpty()
                        val prodTiers = tiersByProduct[product.id].orEmpty()
                        CashierProductRow(
                            product = product,
                            quantityInCart = qty,
                            pricingMode = effectiveMode,
                            variantCount = prodVariants.size,
                            tierHint = prodTiers.minByOrNull { it.minQty }?.let { "≥${it.minQty}: ${formatRupiah(it.unitPrice)}" },
                            onCardClick = {
                                if (prodVariants.isNotEmpty()) variantPickerProduct = product else sheetProduct = product
                            },
                            onIncrement = {
                                if (prodVariants.isNotEmpty()) variantPickerProduct = product else onAddOrIncrement(product, 1, null)
                            },
                            onDecrement = {
                                if (prodVariants.isNotEmpty()) variantPickerProduct = product else onAddOrIncrement(product, -1, null)
                            }
                        )
                    }
                }
            }

            // Floating Glass/Emerald Cart Bar (Compact / Medium screens)
            if (!isExpandedWidth) {
                androidx.compose.animation.AnimatedVisibility(
                    visible = checkoutState.cart.isNotEmpty(),
                    enter = slideInVertically { it } + fadeIn(),
                    exit = slideOutVertically { it } + fadeOut(),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                        .shadow(10.dp, CircleShape, spotColor = EmeraldDeep.copy(alpha = 0.45f))
                ) {
                    CartFloatingBar(
                        itemCount = checkoutState.totalItems,
                        subtotal = checkoutState.subtotal,
                        labelPrefix = if (checkoutState.isEditing) "Simpan" else "Bayar",
                        onClick = onOpenCheckout
                    )
                }
            }
        }

        // Tablet / Expanded 2-pane Live Cart Sidebar
        if (isExpandedWidth) {
            Surface(
                modifier = Modifier
                    .weight(0.37f)
                    .fillMaxHeight(),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                shadowElevation = 4.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            if (checkoutState.isEditing) "Revisi Nota" else "Keranjang Aktif",
                            style = MaterialTheme.typography.titleLarge
                        )
                        if (checkoutState.cart.isNotEmpty()) {
                            TextButton(onClick = onClearCart) {
                                Text("Kosongkan", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    if (checkoutState.cart.isEmpty()) {
                        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text(
                                "Pilih menu di samping untuk mulai transaksi.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(checkoutState.cart, key = { it.cartKey }) { item ->
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.background
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(item.displayName, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text(formatRupiah(item.lineSubtotal), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                            if (item.priceTierNote.isNotBlank()) {
                                                Text(item.priceTierNote, fontSize = 10.sp, color = MaterialTheme.colorScheme.secondary)
                                            }
                                        }
                                        QuantityStepper(
                                            quantity = item.quantity,
                                            onDecrement = { onAddOrIncrement(item.product, -1, item.variant) },
                                            onIncrement = { onAddOrIncrement(item.product, 1, item.variant) },
                                            canIncrement = checkoutState.isEditing || !item.product.trackStock || item.product.isBundle || item.quantity < item.effectiveStock
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Subtotal (${checkoutState.totalItems} item)", style = MaterialTheme.typography.bodyMedium)
                            AnimatedMoneyText(
                                text = formatRupiah(checkoutState.subtotal),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .clip(CircleShape)
                                .background(Brush.horizontalGradient(listOf(EmeraldDeep, TealPrimary)))
                                .pressScaleClickable(onClick = onOpenCheckout),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                if (checkoutState.isEditing) "Lanjut Revisi • ${formatRupiah(checkoutState.grandTotal)}"
                                else "Lanjut Bayar • ${formatRupiah(checkoutState.grandTotal)}",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }

    sheetProduct?.let { prod ->
        val existingCartItem = checkoutState.cart.firstOrNull { it.product.id == prod.id && it.variant == null && !it.isRedeemPromo }
        ProductOrderBottomSheet(
            product = prod,
            initialQty = existingCartItem?.quantity ?: 1,
            initialNote = existingCartItem?.note.orEmpty(),
            allowStockOverflow = checkoutState.isEditing || !prod.trackStock || prod.isBundle,
            onDismiss = { sheetProduct = null },
            onSave = { qty, note ->
                onSetQtyAndNote(prod, qty, note, null)
                sheetProduct = null
            }
        )
    }

    // Modern Modal Bottom Sheet Variant Picker
    variantPickerProduct?.let { prod ->
        val prodVariants = variantsByProduct[prod.id].orEmpty()
        ModalBottomSheet(
            onDismissRequest = { variantPickerProduct = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Pilih Varian", style = MaterialTheme.typography.titleLarge)
                        Text(prod.name, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = { variantPickerProduct = null }) {
                        Icon(Icons.Filled.Close, contentDescription = "Tutup")
                    }
                }
                prodVariants.forEach { v ->
                    val vQty = checkoutState.cart.firstOrNull { it.product.id == prod.id && it.variant?.id == v.id && !it.isRedeemPromo }?.quantity ?: 0
                    val price = if (settings.isRetailWholesaleEnabled() && checkoutState.pricingMode == PricingMode.WHOLESALE && v.wholesalePrice > 0) v.wholesalePrice else v.sellPrice
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (vQty > 0) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f) else MaterialTheme.colorScheme.background,
                        border = if (vQty > 0) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(v.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    "${formatRupiah(price)} • Stok ${if (!prod.trackStock) "∞" else v.stock}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            QuantityStepper(
                                quantity = vQty,
                                onDecrement = { onAddOrIncrement(prod, -1, v) },
                                onIncrement = { onAddOrIncrement(prod, 1, v) },
                                canIncrement = checkoutState.isEditing || !prod.trackStock || vQty < v.stock
                            )
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
                Button(
                    onClick = { variantPickerProduct = null },
                    shape = CircleShape,
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text("Selesai", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showScanner) {
        BarcodeScannerDialog(
            title = "Scan Barcode Kasir",
            subtitle = "Otomatis menambahkan produk ke keranjang",
            onBarcodeDetected = { code ->
                showScanner = false
                onBarcodeScanned(code)
            },
            onDismiss = { showScanner = false }
        )
    }
}

@Composable
private fun ModernCategoryPill(
    label: String,
    iconKey: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .height(48.dp)
            .clip(CircleShape)
            .background(
                if (selected) Brush.horizontalGradient(listOf(EmeraldDeep, TealPrimary))
                else Brush.horizontalGradient(
                    listOf(
                        MaterialTheme.colorScheme.surfaceContainerLowest,
                        MaterialTheme.colorScheme.surfaceContainerLowest
                    )
                )
            )
            .pressScaleClickable(pressedScale = 0.94f, onClick = onClick)
            .padding(horizontal = 14.dp)
            .testTag("category_${label.lowercase()}"),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = categoryIcon(iconKey),
                contentDescription = label,
                tint = if (selected) TealGlow else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(7.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun CashierProductGridCard(
    product: ProductEntity,
    quantityInCart: Int,
    pricingMode: PricingMode,
    variantCount: Int,
    tierHint: String?,
    modifier: Modifier = Modifier,
    onCardClick: () -> Unit,
    onQuickAdd: () -> Unit
) {
    val displayPrice = if (pricingMode == PricingMode.WHOLESALE && product.wholesalePrice > 0L) {
        product.wholesalePrice
    } else {
        product.sellPrice
    }
    val canAddMore = !product.trackStock || product.isBundle || variantCount > 0 || product.stock > 0
    val drawableRes = resolveProductDrawable(product.imageKey)

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = if (quantityInCart > 0) BorderStroke(1.8.dp, MaterialTheme.colorScheme.primary) else null,
        modifier = modifier
            .shadow(
                elevation = if (quantityInCart > 0) 4.dp else 2.dp,
                shape = RoundedCornerShape(20.dp),
                ambientColor = Color(0xFF0A4A43).copy(alpha = 0.08f)
            )
            .pressScaleClickable(pressedScale = 0.96f, onClick = onCardClick)
            .testTag("product_card_${product.sku.lowercase()}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // 4:3 visual thumbnail with floating badges
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.22f)
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f))
            ) {
                when {
                    !product.customImageUri.isNullOrBlank() -> AsyncImage(
                        model = product.customImageUri,
                        contentDescription = product.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    drawableRes != null -> Image(
                        painter = painterResource(id = drawableRes),
                        contentDescription = product.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    else -> Icon(
                        imageVector = when {
                            product.imageKey.contains("drink") -> Icons.Filled.LocalCafe
                            product.imageKey.contains("snack") -> Icons.Filled.BakeryDining
                            else -> Icons.Filled.Restaurant
                        },
                        contentDescription = product.name,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(38.dp).align(Alignment.Center)
                    )
                }

                // Top-left status tag
                Box(modifier = Modifier.align(Alignment.TopStart).padding(8.dp)) {
                    when {
                        product.isNearExpiry -> MiniBadge(
                            if (product.isExpired) "Exp!" else "Segera Exp",
                            MaterialTheme.colorScheme.error,
                            Color.White
                        )
                        variantCount > 0 -> MiniBadge(
                            "$variantCount Varian",
                            Color(0xEE512DA8),
                            Color.White
                        )
                        !product.trackStock -> MiniBadge(
                            "Tanpa Stok",
                            Color(0xDD0A4A43),
                            Color.White
                        )
                        product.isBundle -> MiniBadge(
                            "Paket",
                            Color(0xDD0F766E),
                            Color.White
                        )
                        else -> MiniBadge(
                            if (product.stock <= 0) "Habis" else "Stok ${product.stock}",
                            if (product.stock <= product.minStock) MaterialTheme.colorScheme.secondary else Color(0xCC0F1E1D),
                            Color.White
                        )
                    }
                }

                // Top-right animated qty badge
                AnimatedContent(
                    targetState = quantityInCart,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    modifier = Modifier.align(Alignment.TopEnd).padding(8.dp),
                    label = "qty_badge"
                ) { qty ->
                    if (qty > 0) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            shadowElevation = 3.dp
                        ) {
                            Text(
                                text = "${qty}x",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }

            // Text & quick add area
            Column(modifier = Modifier.padding(11.dp)) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    minLines = 2,
                    lineHeight = 17.sp,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                if (tierHint != null) {
                    Text(
                        text = tierHint,
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                } else {
                    Text(
                        text = if (pricingMode == PricingMode.WHOLESALE && product.wholesalePrice > 0L) "Harga Grosir" else "Harga / ${product.unit}",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = formatRupiah(displayPrice),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onQuickAdd,
                        enabled = canAddMore,
                        modifier = Modifier.testTag("add_product_${product.sku.lowercase()}")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(
                                    if (canAddMore) Brush.linearGradient(listOf(EmeraldDeep, TealPrimary))
                                    else Brush.linearGradient(listOf(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.surfaceVariant))
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = "Tambah ${product.name}",
                                tint = if (canAddMore) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CashierProductRow(
    product: ProductEntity,
    quantityInCart: Int,
    pricingMode: PricingMode,
    variantCount: Int,
    tierHint: String?,
    onCardClick: () -> Unit,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit
) {
    val displayPrice = if (pricingMode == PricingMode.WHOLESALE && product.wholesalePrice > 0L) {
        product.wholesalePrice
    } else {
        product.sellPrice
    }
    val canAddMore = !product.trackStock || product.isBundle || variantCount > 0 || product.stock > 0
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = if (quantityInCart > 0) BorderStroke(1.6.dp, MaterialTheme.colorScheme.primary) else null,
        modifier = Modifier
            .fillMaxWidth()
            .shadow(2.dp, RoundedCornerShape(20.dp), ambientColor = Color(0xFF0A4A43).copy(alpha = 0.08f))
            .pressScaleClickable(pressedScale = 0.98f, onClick = onCardClick)
            .testTag("product_card_${product.sku.lowercase()}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ProductThumbnail(product = product, size = 72.dp, cornerRadius = 15.dp)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(3.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (!product.trackStock) {
                        MiniBadge("Tanpa Stok", MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
                    } else if (product.isBundle) {
                        MiniBadge("Paket", Color(0xFFE0F2F1), Color(0xFF00695C))
                    } else {
                        StockStatusBadge(stock = product.stock, minStock = product.minStock)
                    }
                    if (variantCount > 0) {
                        MiniBadge("$variantCount Varian", Color(0xFFEDE7F6), Color(0xFF512DA8))
                    }
                    if (product.isNearExpiry) {
                        MiniBadge(if (product.isExpired) "Expired" else "Segera Exp", MaterialTheme.colorScheme.errorContainer, MaterialTheme.colorScheme.onErrorContainer)
                    }
                }
                Spacer(Modifier.height(5.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = formatRupiah(displayPrice),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (pricingMode == PricingMode.WHOLESALE && product.wholesalePrice > 0L) {
                        MiniBadge("Grosir", MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
                    }
                }
                if (tierHint != null) {
                    Text(tierHint, fontSize = 10.sp, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Medium)
                }
            }
            Spacer(Modifier.width(6.dp))
            if (quantityInCart > 0 && variantCount == 0) {
                QuantityStepper(
                    quantity = quantityInCart,
                    onDecrement = onDecrement,
                    onIncrement = onIncrement,
                    canIncrement = !product.trackStock || product.isBundle || quantityInCart < product.stock
                )
            } else {
                Button(
                    onClick = onIncrement,
                    enabled = canAddMore,
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("add_product_${product.sku.lowercase()}")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (variantCount > 0) "Varian ($quantityInCart)" else "Tambah", fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun MiniBadge(text: String, bg: Color, fg: Color) {
    Surface(shape = CircleShape, color = bg) {
        Text(
            text = text,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = fg,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
        )
    }
}
