package com.example.ui.pos

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.TableBar
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.BusinessMode
import com.example.data.local.ShiftSessionEntity
import com.example.data.local.StoreSettingsEntity
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.TealGlow
import com.example.ui.theme.TealPrimary
import com.example.util.formatRupiah

private data class FeatureTileItem(
    val title: String,
    val keywords: String = "",
    val icon: ImageVector,
    val tint: Color,
    val badge: String? = null,
    val testTag: String,
    val onClick: () -> Unit
)

@Composable
fun DashboardMenuScreen(
    settings: StoreSettingsEntity,
    todaySummary: AnalyticsSummary,
    activeShift: ShiftSessionEntity?,
    openBillsCount: Int,
    lowStockCount: Int,
    nearExpiryCount: Int,
    waitingPreOrdersCount: Int,
    activePromosCount: Int,
    isLocalDemo: Boolean,
    onOpenKasir: () -> Unit,
    onOpenInventory: () -> Unit,
    onOpenReports: () -> Unit,
    onOpenBillsSheet: () -> Unit,
    onOpenShiftManager: () -> Unit,
    onOpenPreOrders: () -> Unit,
    onOpenCategories: () -> Unit,
    onOpenPromos: () -> Unit,
    onOpenLabels: () -> Unit,
    onOpenImportExport: () -> Unit,
    onOpenSuppliers: () -> Unit,
    onOpenConsignment: () -> Unit,
    onOpenCanvas: () -> Unit,
    onOpenCustomersDebt: () -> Unit,
    onOpenExpenses: () -> Unit,
    onOpenBusinessSettings: () -> Unit,
    onOpenPrinterSettings: () -> Unit,
    onOpenTemplateEditor: () -> Unit,
    onOpenCashiers: () -> Unit,
    onOpenStockMovements: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenEcosystemHub: () -> Unit = {},
    onOpenInventoryFiltered: (String) -> Unit = { onOpenInventory() },
    lossProductCount: Int = 0
) {
    var featureQuery by remember { mutableStateOf("") }

    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiary = MaterialTheme.colorScheme.tertiary
    val error = MaterialTheme.colorScheme.error

    val transaksiTiles = remember(openBillsCount, waitingPreOrdersCount, activeShift, primary, secondary, tertiary, error) {
        listOf(
            FeatureTileItem("Kasir", "pos bayar jual transaksi", Icons.Filled.PointOfSale, primary, null, "menu_kasir", onOpenKasir),
            FeatureTileItem(
                "Open Bill", "meja tahan pesanan simpan", Icons.Filled.TableBar, Color(0xFF0284C7),
                openBillsCount.takeIf { it > 0 }?.toString(), "menu_open_bill", onOpenBillsSheet
            ),
            FeatureTileItem(
                "Pre-Order", "po pesan inden booking", Icons.Filled.EventNote, Color(0xFF7C3AED),
                waitingPreOrdersCount.takeIf { it > 0 }?.toString(), "menu_pre_order", onOpenPreOrders
            ),
            FeatureTileItem(
                "Shift & Laci", "buka tutup kas modal zreport", Icons.Filled.Schedule, if (activeShift != null) tertiary else secondary,
                if (activeShift != null) "ON" else null, "menu_shift", onOpenShiftManager
            ),
            FeatureTileItem("Pengeluaran", "biaya operasional kas keluar", Icons.Filled.AccountBalanceWallet, error, null, "menu_expenses", onOpenExpenses),
            FeatureTileItem("Laporan", "omzet laba analitik grafik riwayat", Icons.Filled.Receipt, Color(0xFF2563EB), null, "menu_reports", onOpenReports)
        )
    }

    val katalogTiles = remember(lowStockCount, activePromosCount, primary, secondary) {
        listOf(
            FeatureTileItem(
                "Produk", "stok barang sku expired varian paket", Icons.Filled.Inventory2, primary,
                lowStockCount.takeIf { it > 0 }?.let { "$it!" }, "menu_products", onOpenInventory
            ),
            FeatureTileItem("Kategori", "grup jenis menu", Icons.Filled.Category, Color(0xFF0891B2), null, "menu_categories", onOpenCategories),
            FeatureTileItem(
                "Promo", "diskon tebus murah beli gratis massal", Icons.Filled.LocalOffer, secondary,
                activePromosCount.takeIf { it > 0 }?.toString(), "menu_promos", onOpenPromos
            ),
            FeatureTileItem("Cetak Label", "barcode harga stiker thermal", Icons.Filled.QrCode2, Color(0xFF059669), null, "menu_labels", onOpenLabels),
            FeatureTileItem("Import Excel", "xlsx csv ekspor template", Icons.Filled.UploadFile, Color(0xFF15803D), null, "menu_import", onOpenImportExport),
            FeatureTileItem("Mutasi Stok", "kartu riwayat keluar masuk", Icons.Filled.History, Color(0xFF475569), null, "menu_stock_movements", onOpenStockMovements)
        )
    }

    val mitraTiles = remember {
        listOf(
            FeatureTileItem("Beli Supplier", "kulakan belanja restok pemasok", Icons.Filled.ShoppingCart, Color(0xFF0F766E), null, "menu_suppliers", onOpenSuppliers),
            FeatureTileItem("Konsinyasi", "titip jual bagi hasil", Icons.Filled.Handshake, Color(0xFFBE185D), null, "menu_consignment", onOpenConsignment),
            FeatureTileItem("Kanvas", "keliling sales mobil motor", Icons.Filled.LocalShipping, Color(0xFFEA580C), null, "menu_canvas", onOpenCanvas),
            FeatureTileItem("Pelanggan", "member kasbon piutang whatsapp", Icons.Filled.Group, Color(0xFF1D4ED8), null, "menu_customers", onOpenCustomersDebt)
        )
    }

    val pengaturanTiles = remember(primary) {
        listOf(
            FeatureTileItem("Metode Bayar", "qris ovo dana gopay tunai aktif", Icons.Filled.CreditCard, Color(0xFF0D9488), null, "menu_payment_methods", onOpenBusinessSettings),
            FeatureTileItem("Mode Bisnis", "retail grosir bertingkat harga", Icons.Filled.Store, Color(0xFF6D28D9), null, "menu_business_mode", onOpenBusinessSettings),
            FeatureTileItem("Printer", "bluetooth thermal 58 80", Icons.Filled.Print, Color(0xFF4338CA), null, "menu_printer", onOpenPrinterSettings),
            FeatureTileItem("Template Nota", "struk logo header footer", Icons.AutoMirrored.Filled.ReceiptLong, Color(0xFF0F766E), null, "menu_template", onOpenTemplateEditor),
            FeatureTileItem("Akun Kasir", "pegawai pin hak akses", Icons.Filled.Badge, Color(0xFF475569), null, "menu_cashiers", onOpenCashiers),
            FeatureTileItem("Profil Toko", "lisensi backup data keluar", Icons.Filled.Settings, primary, null, "menu_profile", onOpenProfile)
        )
    }

    val allSections = remember(transaksiTiles, katalogTiles, mitraTiles, pengaturanTiles) {
        listOf(
            "Transaksi & Keuangan" to transaksiTiles,
            "Katalog, Promo & Label" to katalogTiles,
            "Stok, Supplier & Mitra" to mitraTiles,
            "Pengaturan & Perangkat" to pengaturanTiles
        )
    }

    val filteredSections = remember(allSections, featureQuery) {
        val q = featureQuery.trim().lowercase()
        if (q.isEmpty()) allSections
        else allSections.mapNotNull { (title, items) ->
            val matched = items.filter {
                it.title.lowercase().contains(q) || it.keywords.contains(q) || title.lowercase().contains(q)
            }
            if (matched.isNotEmpty()) title to matched else null
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        // Curved Deep Emerald Hero Header
        item {
            EmeraldHeroBox(
                shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 18.dp, end = 12.dp, top = 16.dp, bottom = 46.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (settings.showHeaderLogo) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color.White.copy(alpha = 0.2f))
                                    .pressScaleClickable(onClick = onOpenProfile),
                                contentAlignment = Alignment.Center
                            ) {
                                if (!settings.logoUri.isNullOrBlank()) {
                                    AsyncImage(
                                        model = settings.logoUri,
                                        contentDescription = "Logo toko",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Image(
                                        painter = painterResource(id = R.drawable.img_hero_warung),
                                        contentDescription = "Logo default toko",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = settings.storeName,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                if (isLocalDemo) {
                                    Spacer(Modifier.width(6.dp))
                                    Surface(shape = CircleShape, color = AmberAccent) {
                                        Text(
                                            text = "DEMO",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF3B1F00),
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            if (settings.storeTagline.isNotBlank()) {
                                Text(
                                    text = settings.storeTagline,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.88f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (settings.showHeaderAddress && settings.storeAddress.isNotBlank()) {
                                Text(
                                    text = settings.storeAddress,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TealGlow.copy(alpha = 0.88f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        IconButton(
                            onClick = onOpenPrinterSettings,
                            modifier = Modifier.testTag("home_printer_icon")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Filled.Print,
                                    contentDescription = "Pengaturan printer",
                                    tint = if (!settings.printerMacAddress.isNullOrBlank()) TealGlow else Color.White,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                        IconButton(
                            onClick = onOpenProfile,
                            modifier = Modifier.testTag("home_settings_icon")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Filled.Settings,
                                    contentDescription = "Pengaturan toko",
                                    tint = Color.White,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    // Interactive Status Pills (minimum 48.dp touch target)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HeroStatusChip(
                            label = "Ekosistem (8 App)",
                            dotColor = Color.White,
                            onClick = onOpenEcosystemHub
                        )
                        HeroStatusChip(
                            label = if (activeShift != null) "Shift Buka • ${activeShift.cashierName}" else "Buka Shift",
                            dotColor = if (activeShift != null) Color(0xFF34D399) else AmberAccent,
                            onClick = onOpenShiftManager
                        )
                        HeroStatusChip(
                            label = BusinessMode.safeValueOf(settings.businessMode).label,
                            dotColor = TealGlow,
                            onClick = onOpenBusinessSettings
                        )
                        HeroStatusChip(
                            label = settings.printerName?.let { "Printer: $it" } ?: "Set Printer",
                            dotColor = if (settings.printerMacAddress != null) Color(0xFF34D399) else Color(0xFFFDA4AF),
                            onClick = onOpenPrinterSettings
                        )
                    }
                }
            }
        }

        // Overlapping Floating Hero Revenue Card
        item {
            ModernElevatedCard(
                shape = RoundedCornerShape(24.dp),
                elevation = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .offset(y = (-28).dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "OMZET HARI INI",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.tertiary)
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            AnimatedMoneyText(
                                text = formatRupiah(todaySummary.grossRevenue),
                                style = MaterialTheme.typography.displaySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .pressScaleClickable(onClick = onOpenReports),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Receipt,
                                contentDescription = "Lihat laporan",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    // Mini metric strip
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Transaksi", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${todaySummary.txCount} struk", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }
                        Box(modifier = Modifier.width(1.dp).height(26.dp).background(MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)))
                        Column {
                            Text("Laba Bersih", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                formatRupiah(todaySummary.netProfit),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                        Box(modifier = Modifier.width(1.dp).height(26.dp).background(MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)))
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Open Bill", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                "$openBillsCount aktif",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (openBillsCount > 0) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    // Gradient Primary CTA Button
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .shadow(
                                elevation = 6.dp,
                                shape = CircleShape,
                                spotColor = TealPrimary.copy(alpha = 0.45f)
                            )
                            .clip(CircleShape)
                            .background(
                                Brush.horizontalGradient(listOf(EmeraldDeep, TealPrimary))
                            )
                            .pressScaleClickable(pressedScale = 0.97f, onClick = onOpenKasir)
                            .testTag("quick_open_kasir_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Filled.Storefront, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Buka Kasir Sekarang",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Spacer(Modifier.width(8.dp))
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = TealGlow,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    // Dynamic Alert Pills
                    AnimatedVisibility(
                        visible = lowStockCount > 0 || nearExpiryCount > 0 || waitingPreOrdersCount > 0,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(top = 12.dp)
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (lowStockCount > 0) {
                                AlertPill(
                                    label = "$lowStockCount Stok Menipis",
                                    bg = MaterialTheme.colorScheme.secondaryContainer,
                                    fg = MaterialTheme.colorScheme.onSecondaryContainer,
                                    onClick = { onOpenInventoryFiltered("LOW_STOCK") }
                                )
                            }
                            if (nearExpiryCount > 0) {
                                AlertPill(
                                    label = "$nearExpiryCount Expired",
                                    bg = MaterialTheme.colorScheme.errorContainer,
                                    fg = MaterialTheme.colorScheme.onErrorContainer,
                                    onClick = { onOpenInventoryFiltered("NEAR_EXPIRY") }
                                )
                            }
                            if (waitingPreOrdersCount > 0) {
                                AlertPill(
                                    label = "$waitingPreOrdersCount Pre-Order",
                                    bg = MaterialTheme.colorScheme.primaryContainer,
                                    fg = MaterialTheme.colorScheme.onPrimaryContainer,
                                    onClick = onOpenPreOrders
                                )
                            }
                        }
                    }
                }
            }
        }

        // Perlu Perhatian 2x2 Cards (aligned across all 8 Naysoft Ecosystem modules)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .offset(y = (-16).dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Perlu Perhatian",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "kondisi saat ini",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    DashboardAttentionCard(
                        title = "Jual Rugi",
                        count = lossProductCount,
                        unit = "produk",
                        tint = Color(0xFFDC2626),
                        onClick = { onOpenInventoryFiltered("LOSS") },
                        modifier = Modifier.weight(1f)
                    )
                    DashboardAttentionCard(
                        title = "Mendekati Expired",
                        count = nearExpiryCount,
                        unit = "batch",
                        tint = Color(0xFFE11D48),
                        onClick = { onOpenInventoryFiltered("NEAR_EXPIRY") },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    DashboardAttentionCard(
                        title = "Stok Menipis",
                        count = lowStockCount,
                        unit = "produk",
                        tint = Color(0xFFD97706),
                        onClick = { onOpenInventoryFiltered("LOW_STOCK") },
                        modifier = Modifier.weight(1f)
                    )
                    DashboardAttentionCard(
                        title = "Pre-Order Aktif",
                        count = waitingPreOrdersCount,
                        unit = "pesanan",
                        tint = Color(0xFF7C3AED),
                        onClick = onOpenPreOrders,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Quick Feature Search Bar
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .offset(y = (-14).dp)
            ) {
                OutlinedTextField(
                    value = featureQuery,
                    onValueChange = { featureQuery = it },
                    placeholder = { Text("Cari fitur cepat (label, excel, promo, kanvas...)", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    leadingIcon = {
                        Icon(
                            Icons.Filled.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    trailingIcon = {
                        if (featureQuery.isNotEmpty()) {
                            IconButton(onClick = { featureQuery = "" }) {
                                Icon(Icons.Filled.Close, contentDescription = "Bersihkan pencarian fitur")
                            }
                        }
                    },
                    singleLine = true,
                    shape = CircleShape,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = Color.Transparent
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(2.dp, CircleShape, ambientColor = Color(0xFF0A4A43).copy(alpha = 0.06f))
                        .testTag("dashboard_feature_search")
                )
            }
        }

        // Quick Action Ribbon (only when not searching)
        if (featureQuery.isBlank()) {
            item {
                val quickShortcuts = listOf(
                    Triple("Open Bill", Icons.Filled.TableBar, Color(0xFF0284C7)) to onOpenBillsSheet,
                    Triple("Pre-Order", Icons.Filled.EventNote, Color(0xFF7C3AED)) to onOpenPreOrders,
                    Triple("Cetak Label", Icons.Filled.QrCode2, Color(0xFF059669)) to onOpenLabels,
                    Triple("Promo", Icons.Filled.LocalOffer, secondary) to onOpenPromos,
                    Triple("Import Excel", Icons.Filled.UploadFile, Color(0xFF15803D)) to onOpenImportExport
                )
                Column(modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp)) {
                    Text(
                        text = "Pintasan Cepat",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(quickShortcuts) { (meta, action) ->
                            val (label, icon, tint) = meta
                            ModernElevatedCard(
                                shape = CircleShape,
                                elevation = 2.dp,
                                modifier = Modifier.pressScaleClickable(onClick = action)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(7.dp))
                                    Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Empty search feedback
        if (filteredSections.isEmpty()) {
            item {
                ModernEmptyState(
                    icon = Icons.Filled.Search,
                    title = "Fitur tidak ditemukan",
                    description = "Coba kata kunci lain seperti kasir, promo, supplier, atau printer.",
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                )
            }
        } else {
            items(filteredSections, key = { it.first }) { (title, items) ->
                FeatureSectionCard(title = title, items = items)
            }
        }
    }
}

@Composable
private fun HeroStatusChip(label: String, dotColor: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.14f))
            .pressScaleClickable(pressedScale = 0.94f, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun DashboardAttentionCard(
    title: String,
    count: Int,
    unit: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ModernElevatedCard(
        shape = RoundedCornerShape(16.dp),
        elevation = 2.dp,
        modifier = modifier.pressScaleClickable(pressedScale = 0.96f, onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(tint.copy(alpha = 0.13f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.WarningAmber, contentDescription = null, tint = tint, modifier = Modifier.size(15.dp))
                }
                Spacer(Modifier.width(7.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = count.toString(),
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (count > 0) tint else MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = unit,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun AlertPill(label: String, bg: Color, fg: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .background(bg)
            .pressScaleClickable(pressedScale = 0.95f, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.WarningAmber, contentDescription = null, tint = fg, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(5.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = fg, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun FeatureSectionCard(title: String, items: List<FeatureTileItem>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(top = 16.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(start = 4.dp, bottom = 10.dp)
        )
        ModernElevatedCard(shape = RoundedCornerShape(22.dp), elevation = 2.dp) {
            Column(modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp)) {
                items.chunked(3).forEachIndexed { rowIdx, rowItems ->
                    if (rowIdx > 0) Spacer(Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth()) {
                        rowItems.forEach { item ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .pressScaleClickable(pressedScale = 0.92f, onClick = item.onClick)
                                    .padding(vertical = 8.dp, horizontal = 4.dp)
                                    .testTag(item.testTag),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Box(contentAlignment = Alignment.TopEnd) {
                                        ModernSquircleIcon(
                                            icon = item.icon,
                                            tint = item.tint,
                                            contentDescription = item.title,
                                            size = 52.dp,
                                            iconSize = 25.dp,
                                            cornerRadius = 17.dp
                                        )
                                        if (item.badge != null) {
                                            Surface(
                                                shape = CircleShape,
                                                color = MaterialTheme.colorScheme.error,
                                                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.surfaceContainerLowest),
                                                modifier = Modifier.offset(x = 4.dp, y = (-3).dp)
                                            ) {
                                                Text(
                                                    text = item.badge,
                                                    color = Color.White,
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                                )
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(7.dp))
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Center,
                                        maxLines = 2,
                                        lineHeight = 14.sp,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        repeat(3 - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}
