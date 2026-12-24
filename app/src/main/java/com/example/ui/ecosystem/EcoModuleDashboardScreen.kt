package com.example.ui.ecosystem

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalLaundryService
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.TableBar
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ecosystem.LaundryOrderEntity
import com.example.data.ecosystem.LaundryStatus
import com.example.ui.pos.EmeraldHeroBox
import com.example.ui.pos.ModernElevatedCard
import com.example.ui.pos.ModernSquircleIcon
import com.example.ui.pos.pressScaleClickable
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.TealGlow
import com.example.util.formatRupiah
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class EcoDashboardKpi(
    val label: String,
    val value: String,
    val suffix: String,
    val icon: ImageVector,
    val tint: Color,
    val onClick: () -> Unit
)

data class EcoAttentionItem(
    val label: String,
    val count: Int,
    val unit: String,
    val icon: ImageVector,
    val tint: Color,
    val onClick: () -> Unit
)

@Composable
fun EcoModuleDashboardScreen(
    moduleCode: String,
    storeName: String,
    kpis: List<EcoDashboardKpi>,
    attentions: List<EcoAttentionItem>,
    menuItems: List<EcoMenuItemSpec>,
    laundryPreviewOrders: List<LaundryOrderEntity> = emptyList(),
    onOpenMenu: (EcoSubScreen) -> Unit,
    onOpenLaundryOrder: () -> Unit = {},
    onBackToHub: () -> Unit
) {
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var showAlertsDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(30_000L)
        }
    }

    val timeStr = remember(nowMs) { SimpleDateFormat("HH:mm", Locale.forLanguageTag("id-ID")).format(Date(nowMs)) }
    val dateStr = remember(nowMs) { SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag("id-ID")).format(Date(nowMs)) }
    val totalAlerts = attentions.sumOf { it.count }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding(),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        // Unified Bright Emerald-Teal POS Header
        item {
            EmeraldHeroBox(
                shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(start = 16.dp, end = 8.dp, top = 14.dp, bottom = 36.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White,
                        modifier = Modifier.height(36.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "N",
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp
                                )
                            }
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "aysoft",
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp
                            )
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = EcosystemMenuSpecs.moduleLabel(moduleCode),
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = storeName.ifBlank { EcosystemMenuSpecs.moduleSubtitle(moduleCode) },
                            fontSize = 11.sp,
                            color = TealGlow,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Column(horizontalAlignment = Alignment.End, modifier = Modifier.padding(end = 4.dp)) {
                        Text(timeStr, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text(dateStr, fontSize = 10.sp, color = Color.White.copy(alpha = 0.85f))
                    }
                    IconButton(
                        onClick = { showAlertsDialog = true },
                        modifier = Modifier.testTag("eco_mod_alerts_btn")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            BadgedBox(
                                badge = {
                                    if (totalAlerts > 0) {
                                        Badge(containerColor = Color(0xFFF59E0B), contentColor = Color(0xFF3B1F00)) {
                                            Text(totalAlerts.coerceAtMost(99).toString(), fontSize = 9.sp)
                                        }
                                    }
                                }
                            ) {
                                Icon(Icons.Filled.Notifications, contentDescription = "Perlu Perhatian", tint = Color.White, modifier = Modifier.size(19.dp))
                            }
                        }
                    }
                    IconButton(
                        onClick = onBackToHub,
                        modifier = Modifier.testTag("eco_mod_back_hub")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Pindah Modul Usaha", tint = Color.White, modifier = Modifier.size(19.dp))
                        }
                    }
                }
            }
        }

        // Overlapping 2x2 KPI Cards
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .offset(y = (-22).dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                kpis.chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        pair.forEach { kpi ->
                            EcoKpiTile(kpi = kpi, modifier = Modifier.weight(1f))
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
                Spacer(Modifier.height(2.dp))
                Button(
                    onClick = { onOpenMenu(EcoSubScreen.CASHIER) },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(vertical = 13.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("eco_quick_cashier_${moduleCode.lowercase()}")
                ) {
                    Icon(Icons.Filled.PointOfSale, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Buka Kasir & Buat Nota", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Special Laundry Active Orders Strip (matching Laundry reference screenshot)
        if (moduleCode == "LAUNDRY" && laundryPreviewOrders.isNotEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Cucian Aktif", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            text = "Lihat Semua",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.pressScaleClickable(onClick = onOpenLaundryOrder)
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        laundryPreviewOrders.take(2).forEach { order ->
                            LaundryPreviewCard(order = order, onClick = onOpenLaundryOrder)
                        }
                    }
                }
            }
        }

        // "Perlu Perhatian" 2x2 Alerts Section
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .offset(y = (-8).dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 6.dp),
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
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    attentions.chunked(2).forEach { pair ->
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            pair.forEach { att ->
                                EcoAttentionTile(item = att, modifier = Modifier.weight(1f))
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // "Menu Utama" 3-Column Colorful Squircle Grid
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(top = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Menu Utama",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${menuItems.size} menu",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                ModernElevatedCard(shape = RoundedCornerShape(24.dp), elevation = 3.dp) {
                    Column(modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp)) {
                        menuItems.chunked(3).forEachIndexed { idx, rowItems ->
                            if (idx > 0) Spacer(Modifier.height(10.dp))
                            Row(modifier = Modifier.fillMaxWidth()) {
                                rowItems.forEach { item ->
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(16.dp))
                                            .pressScaleClickable(pressedScale = 0.92f) { onOpenMenu(item.target) }
                                            .padding(vertical = 8.dp, horizontal = 4.dp)
                                            .testTag("eco_menu_${moduleCode.lowercase()}_${item.label.lowercase().replace(" ", "_")}"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Box(contentAlignment = Alignment.TopEnd) {
                                                ModernSquircleIcon(
                                                    icon = item.icon,
                                                    tint = item.tint,
                                                    contentDescription = item.label,
                                                    size = 54.dp,
                                                    iconSize = 26.dp,
                                                    cornerRadius = 17.dp
                                                )
                                                if (item.badge != null) {
                                                    Surface(
                                                        shape = CircleShape,
                                                        color = MaterialTheme.colorScheme.error,
                                                        modifier = Modifier.offset(x = 5.dp, y = (-3).dp)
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
                                            Spacer(Modifier.height(6.dp))
                                            Text(
                                                text = item.label,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                textAlign = TextAlign.Center,
                                                maxLines = 2,
                                                lineHeight = 13.sp,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                                repeat(3 - rowItems.size) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAlertsDialog) {
        AlertDialog(
            onDismissRequest = { showAlertsDialog = false },
            title = { Text("Ringkasan Perlu Perhatian") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    attentions.forEach { att ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(att.tint.copy(alpha = 0.08f))
                                .pressScaleClickable {
                                    showAlertsDialog = false
                                    att.onClick()
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(att.label, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                            Text("${att.count} ${att.unit}", color = att.tint, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAlertsDialog = false }) { Text("Tutup") }
            }
        )
    }
}

@Composable
private fun EcoKpiTile(kpi: EcoDashboardKpi, modifier: Modifier = Modifier) {
    ModernElevatedCard(
        shape = RoundedCornerShape(18.dp),
        elevation = 4.dp,
        modifier = modifier.pressScaleClickable(pressedScale = 0.96f, onClick = kpi.onClick)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(kpi.tint.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(kpi.icon, contentDescription = null, tint = kpi.tint, modifier = Modifier.size(16.dp))
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = kpi.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = kpi.value,
                    fontFamily = JetBrainsMono,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (kpi.suffix.isNotBlank()) {
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = kpi.suffix,
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun EcoAttentionTile(item: EcoAttentionItem, modifier: Modifier = Modifier) {
    ModernElevatedCard(
        shape = RoundedCornerShape(16.dp),
        elevation = 2.dp,
        modifier = modifier.pressScaleClickable(pressedScale = 0.96f, onClick = item.onClick)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(item.tint.copy(alpha = 0.13f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(item.icon, contentDescription = null, tint = item.tint, modifier = Modifier.size(15.dp))
                }
                Spacer(Modifier.width(7.dp))
                Text(
                    text = item.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = item.count.toString(),
                    fontFamily = JetBrainsMono,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (item.count > 0) item.tint else MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = item.unit,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun LaundryPreviewCard(order: LaundryOrderEntity, onClick: () -> Unit) {
    val st = LaundryStatus.safe(order.status)
    val dayFmt = remember(order.dueAt) { SimpleDateFormat("dd", Locale.forLanguageTag("id-ID")).format(Date(order.dueAt)) }
    val monFmt = remember(order.dueAt) { SimpleDateFormat("MMM yyyy", Locale.forLanguageTag("id-ID")).format(Date(order.dueAt)).uppercase() }
    val timeFmt = remember(order.dueAt) { SimpleDateFormat("HH:mm", Locale.forLanguageTag("id-ID")).format(Date(order.dueAt)) }

    ModernElevatedCard(
        shape = RoundedCornerShape(16.dp),
        elevation = 2.dp,
        modifier = Modifier.fillMaxWidth().pressScaleClickable(onClick = onClick)
    ) {
        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(
                modifier = Modifier
                    .width(62.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFFFF7ED))
                    .padding(vertical = 8.dp, horizontal = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("AMBIL", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color(0xFFD97706))
                Text(dayFmt, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFB45309))
                Text(monFmt, fontSize = 7.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFFD97706))
                Text(timeFmt, fontSize = 8.sp, color = Color(0xFF92400E))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(order.ticketNo, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    EcoStatusChip(
                        text = st.label,
                        tint = if (st == LaundryStatus.READY) Color(0xFF059669) else Color(0xFFD97706)
                    )
                }
                Text(order.customerName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (order.isPaid) "Lunas" else "Belum Lunas",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (order.isPaid) Color(0xFF059669) else Color(0xFFDC2626)
                    )
                    Text(
                        text = formatRupiah(order.totalAmount),
                        fontFamily = JetBrainsMono,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

fun buildStandardKpis(
    moduleCode: String,
    todayRevenue: Long,
    todayTxCount: Int,
    todayItemsSold: Int,
    todayExpense: Long,
    todayPickupOrders: Int,
    customerCount: Int,
    cellWalletTotal: Long,
    fnbActiveTables: Int,
    bengkelActiveWo: Int,
    onNav: (EcoSubScreen) -> Unit
): List<EcoDashboardKpi> = when (moduleCode) {
    "RENT" -> listOf(
        EcoDashboardKpi("Item Terjual", todayItemsSold.toString(), "item", Icons.Filled.ShoppingBag, Color(0xFF0D9488)) { onNav(EcoSubScreen.HISTORY) },
        EcoDashboardKpi("Pelanggan", customerCount.toString(), "orang", Icons.Filled.Group, Color(0xFF2563EB)) { onNav(EcoSubScreen.CUSTOMERS) },
        EcoDashboardKpi("Pengeluaran", formatRupiah(todayExpense), "", Icons.Filled.AccountBalanceWallet, Color(0xFFDC2626)) { onNav(EcoSubScreen.EXPENSES) },
        EcoDashboardKpi("Pesanan", todayPickupOrders.toString(), "ambil hari ini", Icons.Filled.CalendarToday, Color(0xFF7C3AED)) { onNav(EcoSubScreen.PRE_ORDERS) }
    )
    "CRAFT" -> listOf(
        EcoDashboardKpi("Penjualan", formatRupiah(todayRevenue), "", Icons.Filled.TrendingUp, Color(0xFF16A34A)) { onNav(EcoSubScreen.REPORTS) },
        EcoDashboardKpi("Transaksi", todayTxCount.toString(), "transaksi", Icons.AutoMirrored.Filled.ReceiptLong, Color(0xFF0284C7)) { onNav(EcoSubScreen.HISTORY) },
        EcoDashboardKpi("Pengeluaran", formatRupiah(todayExpense), "", Icons.Filled.AccountBalanceWallet, Color(0xFFDC2626)) { onNav(EcoSubScreen.EXPENSES) },
        EcoDashboardKpi("Pesanan", todayPickupOrders.toString(), "ambil hari ini", Icons.Filled.CalendarToday, Color(0xFF7C3AED)) { onNav(EcoSubScreen.CRAFT_PRODUCTION) }
    )
    "CELL" -> listOf(
        EcoDashboardKpi("Saldo Multi Kas", formatRupiah(cellWalletTotal), "", Icons.Filled.AccountBalanceWallet, Color(0xFF059669)) { onNav(EcoSubScreen.CELL_MULTIKAS) },
        EcoDashboardKpi("Transaksi", todayTxCount.toString(), "transaksi", Icons.AutoMirrored.Filled.ReceiptLong, Color(0xFF0284C7)) { onNav(EcoSubScreen.HISTORY) },
        EcoDashboardKpi("Penjualan", formatRupiah(todayRevenue), "", Icons.Filled.TrendingUp, Color(0xFF16A34A)) { onNav(EcoSubScreen.REPORTS) },
        EcoDashboardKpi("Pengeluaran", formatRupiah(todayExpense), "", Icons.Filled.AccountBalanceWallet, Color(0xFFDC2626)) { onNav(EcoSubScreen.EXPENSES) }
    )
    "FNB" -> listOf(
        EcoDashboardKpi("Penjualan", formatRupiah(todayRevenue), "", Icons.Filled.TrendingUp, Color(0xFF16A34A)) { onNav(EcoSubScreen.REPORTS) },
        EcoDashboardKpi("Transaksi", todayTxCount.toString(), "transaksi", Icons.AutoMirrored.Filled.ReceiptLong, Color(0xFF0284C7)) { onNav(EcoSubScreen.HISTORY) },
        EcoDashboardKpi("Meja Terisi", fnbActiveTables.toString(), "meja", Icons.Filled.TableBar, Color(0xFFEA580C)) { onNav(EcoSubScreen.FNB_RESERVATION) },
        EcoDashboardKpi("Pengeluaran", formatRupiah(todayExpense), "", Icons.Filled.AccountBalanceWallet, Color(0xFFDC2626)) { onNav(EcoSubScreen.EXPENSES) }
    )
    "BENGKEL" -> listOf(
        EcoDashboardKpi("Penjualan", formatRupiah(todayRevenue), "", Icons.Filled.TrendingUp, Color(0xFF16A34A)) { onNav(EcoSubScreen.REPORTS) },
        EcoDashboardKpi("WO Aktif", bengkelActiveWo.toString(), "servis", Icons.Filled.Build, Color(0xFF2563EB)) { onNav(EcoSubScreen.BENGKEL_WO) },
        EcoDashboardKpi("Transaksi", todayTxCount.toString(), "transaksi", Icons.AutoMirrored.Filled.ReceiptLong, Color(0xFF0284C7)) { onNav(EcoSubScreen.HISTORY) },
        EcoDashboardKpi("Pengeluaran", formatRupiah(todayExpense), "", Icons.Filled.AccountBalanceWallet, Color(0xFFDC2626)) { onNav(EcoSubScreen.EXPENSES) }
    )
    else -> listOf(
        EcoDashboardKpi("Penjualan", formatRupiah(todayRevenue), "", Icons.Filled.TrendingUp, Color(0xFF16A34A)) { onNav(EcoSubScreen.REPORTS) },
        EcoDashboardKpi("Transaksi", todayTxCount.toString(), "transaksi", Icons.AutoMirrored.Filled.ReceiptLong, Color(0xFF0284C7)) { onNav(EcoSubScreen.HISTORY) },
        EcoDashboardKpi("Pelanggan", customerCount.toString(), "orang", Icons.Filled.Group, Color(0xFF7C3AED)) { onNav(EcoSubScreen.CUSTOMERS) },
        EcoDashboardKpi("Pengeluaran", formatRupiah(todayExpense), "", Icons.Filled.AccountBalanceWallet, Color(0xFFDC2626)) { onNav(EcoSubScreen.EXPENSES) }
    )
}

fun buildStandardAttentions(
    lowStockCount: Int,
    lossCount: Int,
    nearExpiryCount: Int,
    lowMaterialCount: Int,
    moduleCode: String,
    laundryReadyCount: Int,
    fnbKitchenQueueCount: Int,
    careActiveBookingCount: Int,
    bengkelActiveWoCount: Int = 0,
    cellActiveRepairCount: Int = 0,
    rentActiveCount: Int = 0,
    onOpenStockLow: () -> Unit = {},
    onOpenProductsFiltered: (String) -> Unit = {},
    onOpenMaterialsLow: () -> Unit = {},
    onNav: (EcoSubScreen) -> Unit
): List<EcoAttentionItem> {
    val fourth = when (moduleCode) {
        "LAUNDRY" -> EcoAttentionItem("Siap Ambil", laundryReadyCount, "cucian", Icons.Filled.LocalLaundryService, Color(0xFF059669)) { onNav(EcoSubScreen.LAUNDRY_ORDERS) }
        "FNB" -> EcoAttentionItem("Bahan Menipis", lowMaterialCount, "bahan", Icons.Filled.Inventory2, Color(0xFFD97706)) { onOpenMaterialsLow() }
        "CARE" -> EcoAttentionItem("Antrean Booking", careActiveBookingCount, "tamu", Icons.Filled.CalendarToday, Color(0xFF0284C7)) { onNav(EcoSubScreen.CARE_BOOKING) }
        "CRAFT" -> EcoAttentionItem("Stok Bahan Menipis", lowMaterialCount, "bahan", Icons.Filled.Inventory2, Color(0xFFD97706)) { onOpenMaterialsLow() }
        "CELL" -> EcoAttentionItem("Servis HP Aktif", cellActiveRepairCount, "unit", Icons.Filled.Build, Color(0xFF0284C7)) { onNav(EcoSubScreen.CELL_SERVICE) }
        "BENGKEL" -> EcoAttentionItem("WO Aktif", bengkelActiveWoCount, "servis", Icons.Filled.Build, Color(0xFF2563EB)) { onNav(EcoSubScreen.BENGKEL_WO) }
        "RENT" -> EcoAttentionItem("Unit Disewa", rentActiveCount, "unit", Icons.Filled.Inventory2, Color(0xFF0D9488)) { onNav(EcoSubScreen.RENT_UNITS) }
        else -> EcoAttentionItem("Stok Menipis", lowStockCount, "produk", Icons.Filled.Inventory2, Color(0xFFD97706)) { onOpenStockLow() }
    }
    return listOf(
        EcoAttentionItem("Stok Menipis", lowStockCount, "produk", Icons.Filled.WarningAmber, Color(0xFFD97706)) { onOpenStockLow() },
        EcoAttentionItem("Jual Rugi", lossCount, "produk", Icons.AutoMirrored.Filled.TrendingDown, Color(0xFFDC2626)) { onOpenProductsFiltered("Jual Rugi") },
        EcoAttentionItem("Mendekati Expired", nearExpiryCount, "batch", Icons.Filled.EventBusy, Color(0xFFE11D48)) { onOpenProductsFiltered("Expired") },
        fourth
    )
}
