package com.example.ui.ecosystem

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LocalLaundryService
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.pos.AnimatedMoneyText
import com.example.ui.pos.EmeraldHeroBox
import com.example.ui.pos.ModernElevatedCard
import com.example.ui.pos.ModernSquircleIcon
import com.example.ui.pos.pressScaleClickable
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.TealGlow
import com.example.ui.theme.TealPrimary
import com.example.util.formatRupiah

private data class EcosystemModuleCardData(
    val app: EcosystemApp,
    val shortName: String,
    val categoryGroup: String,
    val tagline: String,
    val highlights: String,
    val liveStatus: String,
    val tint: Color,
    val icon: ImageVector,
    val featured: Boolean = false
)

@Composable
fun EcosystemHubScreen(
    storeName: String,
    isLocalDemo: Boolean,
    kasirRevenueToday: Long,
    kasirTxCount: Int,
    fnbActiveTables: Int,
    fnbTotalTables: Int,
    fnbKitchenActive: Int,
    bengkelActiveWo: Int,
    laundryActiveCount: Int,
    laundryReadyCount: Int,
    careActiveBookings: Int,
    careTodayCommission: Long,
    cellTotalBalance: Long,
    craftLowMaterialCount: Int,
    craftRecipeCount: Int,
    rentActiveCount: Int,
    rentAvailableCount: Int,
    onSelectApp: (EcosystemApp) -> Unit,
    onOpenProfile: () -> Unit
) {
    val filters = listOf("Semua", "Ritel & F&B", "Jasa", "Produksi", "Rental")
    var activeFilter by remember { mutableStateOf("Semua") }

    val modules = remember(
        kasirRevenueToday, kasirTxCount, fnbActiveTables, fnbTotalTables, fnbKitchenActive,
        bengkelActiveWo, laundryActiveCount, laundryReadyCount, careActiveBookings, careTodayCommission,
        cellTotalBalance, craftLowMaterialCount, craftRecipeCount, rentActiveCount, rentAvailableCount
    ) {
        listOf(
            EcosystemModuleCardData(
                app = EcosystemApp.KASIR,
                shortName = "Naysoft Kasir",
                categoryGroup = "Ritel & F&B",
                tagline = "Retail, grosir, warung & toko",
                highlights = "Scan barcode, harga bertingkat, promo, cetak struk & laporan",
                liveStatus = "$kasirTxCount struk • ${formatRupiah(kasirRevenueToday)}",
                tint = TealPrimary,
                icon = Icons.Filled.PointOfSale,
                featured = true
            ),
            EcosystemModuleCardData(
                app = EcosystemApp.FNB,
                shortName = "Naysoft F&B",
                categoryGroup = "Ritel & F&B",
                tagline = "Resto, kafe & warung makan",
                highlights = "Manajemen meja, pesanan dapur (KDS) & menu cepat",
                liveStatus = "$fnbActiveTables/$fnbTotalTables meja • $fnbKitchenActive dapur",
                tint = Color(0xFFEA580C),
                icon = Icons.Filled.Restaurant
            ),
            EcosystemModuleCardData(
                app = EcosystemApp.BENGKEL,
                shortName = "Naysoft Bengkel",
                categoryGroup = "Jasa",
                tagline = "Motor, mobil & sparepart",
                highlights = "Work Order digital & riwayat servis per plat nomor",
                liveStatus = "$bengkelActiveWo WO aktif",
                tint = Color(0xFF2563EB),
                icon = Icons.Filled.Build
            ),
            EcosystemModuleCardData(
                app = EcosystemApp.LAUNDRY,
                shortName = "Naysoft Laundry",
                categoryGroup = "Jasa",
                tagline = "Cucian kiloan & satuan",
                highlights = "Tracking status Antre → Cuci → Setrika → Siap Ambil",
                liveStatus = "$laundryActiveCount proses • $laundryReadyCount siap",
                tint = Color(0xFF0891B2),
                icon = Icons.Filled.LocalLaundryService
            ),
            EcosystemModuleCardData(
                app = EcosystemApp.CARE,
                shortName = "Naysoft Care",
                categoryGroup = "Jasa",
                tagline = "Barbershop, salon & klinik",
                highlights = "Assign capster, komisi otomatis & shift kasir",
                liveStatus = "$careActiveBookings antre • ${formatRupiah(careTodayCommission)}",
                tint = Color(0xFFDB2777),
                icon = Icons.Filled.ContentCut
            ),
            EcosystemModuleCardData(
                app = EcosystemApp.CELL,
                shortName = "Naysoft Cell",
                categoryGroup = "Ritel & F&B",
                tagline = "Konter HP, pulsa, PPOB & BRILink",
                highlights = "Multi-kas saldo, piutang pelanggan & poin loyalty",
                liveStatus = "Saldo ${formatRupiah(cellTotalBalance)}",
                tint = Color(0xFF7C3AED),
                icon = Icons.Filled.Smartphone
            ),
            EcosystemModuleCardData(
                app = EcosystemApp.CRAFT,
                shortName = "Naysoft Craft",
                categoryGroup = "Produksi",
                tagline = "Buket, hampers, kue & kerajinan",
                highlights = "Bahan baku terpotong otomatis & HPP terhitung sendiri",
                liveStatus = "$craftRecipeCount produk • $craftLowMaterialCount bahan tipis",
                tint = Color(0xFFD97706),
                icon = Icons.Filled.ColorLens
            ),
            EcosystemModuleCardData(
                app = EcosystemApp.RENT,
                shortName = "Naysoft Rent",
                categoryGroup = "Rental",
                tagline = "Motor, kamera, camping, PS & karaoke",
                highlights = "Jadwal per unit, deposit & denda telat otomatis",
                liveStatus = "$rentActiveCount sewa • $rentAvailableCount siap",
                tint = Color(0xFF059669),
                icon = Icons.Filled.Key
            )
        )
    }

    val filtered = remember(modules, activeFilter) {
        if (activeFilter == "Semua") modules else modules.filter { it.categoryGroup == activeFilter }
    }

    val totalActiveJobs = fnbKitchenActive + bengkelActiveWo + laundryActiveCount + careActiveBookings + rentActiveCount

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding(),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        // Curved Bright Emerald Ecosystem Hero Header
        item {
            EmeraldHeroBox(
                shape = RoundedCornerShape(bottomStart = 30.dp, bottomEnd = 30.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(start = 18.dp, end = 12.dp, top = 16.dp, bottom = 46.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(15.dp))
                                .background(Color.White.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_hero_warung),
                                contentDescription = "Logo Naysoft Ecosystem",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "NAYSOFT",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.6.sp,
                                    color = TealGlow
                                )
                                if (isLocalDemo) {
                                    Spacer(Modifier.width(6.dp))
                                    Surface(shape = CircleShape, color = AmberAccent) {
                                        Text(
                                            text = "DEMO",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF3B1F00),
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = "Digital Business Ecosystem",
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Satu aplikasi untuk semua lini usaha • $storeName",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.85f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = onOpenProfile,
                            modifier = Modifier.testTag("eco_settings_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Settings, contentDescription = "Pengaturan & Akun", tint = Color.White, modifier = Modifier.size(19.dp))
                            }
                        }
                    }
                }
            }
        }

        // Overlapping Ecosystem Summary KPI Card
        item {
            ModernElevatedCard(
                shape = RoundedCornerShape(24.dp),
                elevation = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .offset(y = (-28).dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "RINGKASAN EKOSISTEM",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(3.dp))
                        AnimatedMoneyText(
                            text = formatRupiah(kasirRevenueToday + cellTotalBalance),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Omzet kasir + likuiditas multi-kas Cell",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("8", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Text("Modul", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("$totalActiveJobs", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondaryContainer)
                                Text("Aktif", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSecondaryContainer)
                            }
                        }
                    }
                }
            }
        }

        // Category Filter Pills
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.offset(y = (-12).dp)
            ) {
                items(filters) { cat ->
                    val selected = activeFilter == cat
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
                            .pressScaleClickable(pressedScale = 0.94f) { activeFilter = cat }
                            .padding(horizontal = 18.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = cat,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Pilih Aplikasi Usaha",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${filtered.size} aplikasi",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // 2-Column Ecosystem App Grid
        val rows = filtered.chunked(2)
        items(rows, key = { it.joinToString("-") { m -> m.app.name } }) { pair ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                pair.forEach { mod ->
                    EcosystemModuleCard(
                        data = mod,
                        onClick = { onSelectApp(mod.app) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun EcosystemModuleCard(
    data: EcosystemModuleCardData,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ModernElevatedCard(
        shape = RoundedCornerShape(22.dp),
        elevation = if (data.featured) 5.dp else 2.dp,
        modifier = modifier
            .shadow(
                elevation = if (data.featured) 4.dp else 1.dp,
                shape = RoundedCornerShape(22.dp),
                ambientColor = data.tint.copy(alpha = 0.14f)
            )
            .pressScaleClickable(pressedScale = 0.95f, onClick = onClick)
            .testTag("eco_module_${data.app.name.lowercase()}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                ModernSquircleIcon(
                    icon = data.icon,
                    tint = data.tint,
                    contentDescription = data.shortName,
                    size = 48.dp,
                    iconSize = 24.dp,
                    cornerRadius = 15.dp
                )
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(data.tint.copy(alpha = 0.10f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Buka ${data.shortName}",
                        tint = data.tint,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = data.shortName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = data.tagline,
                style = MaterialTheme.typography.labelSmall,
                color = data.tint,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(5.dp))
            Text(
                text = data.highlights,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 16.sp,
                maxLines = 3,
                minLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(10.dp))
            Surface(
                shape = CircleShape,
                color = data.tint.copy(alpha = 0.10f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = data.liveStatus,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = data.tint,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }
    }
}
