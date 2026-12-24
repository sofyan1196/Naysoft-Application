package com.example.ui.pos

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.PaymentMethod
import com.example.data.local.StoreSettingsEntity
import com.example.data.local.TransactionStatus
import com.example.data.local.TransactionWithItems
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.TealGlow
import com.example.ui.theme.TealPrimary
import com.example.util.buildCsvReport
import com.example.util.buildSalesReportText
import com.example.util.formatDateTime
import com.example.util.formatRupiah

@Composable
fun HistoryAnalyticsScreen(
    settings: StoreSettingsEntity,
    transactions: List<TransactionWithItems>,
    analytics: AnalyticsSummary,
    selectedPeriod: AnalyticsPeriod,
    onSelectPeriod: (AnalyticsPeriod) -> Unit,
    onOpenReceipt: (TransactionWithItems) -> Unit
) {
    var topTab by remember { mutableIntStateOf(0) } // 0 = Analitik, 1 = Riwayat

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Modern Header + Animated Sliding Capsule Switch
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(
                "Laporan & Analitik",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                "Pantau omzet, grafik interaktif & riwayat struk",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
            SlidingSegmentedControl(
                options = listOf("Analitik", "Riwayat"),
                icons = listOf(Icons.Filled.Assessment, Icons.Filled.ReceiptLong),
                selectedIndex = topTab,
                onSelect = { topTab = it },
                tagPrefix = "reports_tab"
            )
        }

        AnimatedContent(
            targetState = topTab,
            transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(160)) },
            label = "reports_tab_anim",
            modifier = Modifier.weight(1f)
        ) { tab ->
            if (tab == 0) {
                AnalyticsTabContent(
                    settings = settings,
                    transactions = transactions,
                    analytics = analytics,
                    selectedPeriod = selectedPeriod,
                    onSelectPeriod = onSelectPeriod
                )
            } else {
                TransactionHistoryTabContent(
                    transactions = transactions,
                    onOpenReceipt = onOpenReceipt
                )
            }
        }
    }
}

@Composable
private fun AnalyticsTabContent(
    settings: StoreSettingsEntity,
    transactions: List<TransactionWithItems>,
    analytics: AnalyticsSummary,
    selectedPeriod: AnalyticsPeriod,
    onSelectPeriod: (AnalyticsPeriod) -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val primaryColor = MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.primaryContainer

    var selectedBarIndex by remember(selectedPeriod, analytics.chartBars) {
        mutableStateOf(
            analytics.chartBars.indexOfFirst { it.revenue == analytics.chartBars.maxOfOrNull { b -> b.revenue } && it.revenue > 0L }
                .takeIf { it >= 0 }
        )
    }

    var chartRevealed by remember(selectedPeriod) { mutableStateOf(false) }
    LaunchedEffect(selectedPeriod) {
        chartRevealed = true
    }
    val chartProgress by animateFloatAsState(
        targetValue = if (chartRevealed) 1f else 0f,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "chart_grow"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Period Sliding Selector
        item {
            SlidingSegmentedControl(
                options = AnalyticsPeriod.entries.map { it.label },
                selectedIndex = AnalyticsPeriod.entries.indexOf(selectedPeriod).coerceAtLeast(0),
                onSelect = { idx -> onSelectPeriod(AnalyticsPeriod.entries[idx]) },
                height = 44.dp,
                activeColor = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                tagPrefix = "analytics_period"
            )
        }

        // Hero Full-Width Gradient Omzet Card
        item {
            EmeraldHeroBox(
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(6.dp, RoundedCornerShape(24.dp), spotColor = EmeraldDeep.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "OMZET ${selectedPeriod.label.uppercase()}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        color = TealGlow
                    )
                    Spacer(Modifier.height(4.dp))
                    AnimatedMoneyText(
                        text = formatRupiah(analytics.grossRevenue),
                        style = MaterialTheme.typography.displaySmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.14f))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Laba Bersih", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.78f))
                            Text(formatRupiah(analytics.netProfit), style = MaterialTheme.typography.titleSmall, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Transaksi", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.78f))
                            Text("${analytics.txCount} struk", style = MaterialTheme.typography.titleSmall, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Item Terjual", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.78f))
                            Text("${analytics.itemsSold} pcs", style = MaterialTheme.typography.titleSmall, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Secondary 2x2 Elevated KPI Mini-Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AnalyticsKpiCard(
                        title = "Pengeluaran",
                        value = formatRupiah(analytics.totalExpenses),
                        subtitle = "Laba kotor ${formatRupiah(analytics.grossProfit)}",
                        accent = MaterialTheme.colorScheme.error,
                        modifier = Modifier.weight(1f)
                    )
                    AnalyticsKpiCard(
                        title = "Kasbon Aktif",
                        value = formatRupiah(analytics.activeDebtTotal),
                        subtitle = "${analytics.activeDebtCount} nota belum lunas",
                        accent = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AnalyticsKpiCard(
                        title = "Rata-rata Order",
                        value = formatRupiah(analytics.avgTicket),
                        subtitle = "Per struk",
                        accent = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    AnalyticsKpiCard(
                        title = "Status Nota",
                        value = if (analytics.voidCount > 0) "${analytics.voidCount} Void" else "100% Sukses",
                        subtitle = "${analytics.txCount} transaksi selesai",
                        accent = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Interactive Animated Bar Chart
        item {
            ModernElevatedCard(shape = RoundedCornerShape(22.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.AutoMirrored.Filled.TrendingUp, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Text("Tren Penjualan", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        Text(
                            "Ketuk batang",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Dynamic Selected Bar Tooltip Pill
                    val activePoint = selectedBarIndex?.let { analytics.chartBars.getOrNull(it) }
                    AnimatedVisibility(visible = activePoint != null) {
                        if (activePoint != null) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.fillMaxWidth().padding(top = 10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Periode ${activePoint.label}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = formatRupiah(activePoint.revenue),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    val maxVal = (analytics.chartBars.maxOfOrNull { it.revenue } ?: 1L).coerceAtLeast(1L)
                    if (analytics.chartBars.all { it.revenue == 0L }) {
                        Box(
                            modifier = Modifier.fillMaxWidth().height(150.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "Belum ada penjualan pada periode ini.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        // Interactive clickable column bars for crisp ripple + accessibility
                        Row(
                            modifier = Modifier.fillMaxWidth().height(158.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.Bottom
                        ) {
                            analytics.chartBars.forEachIndexed { idx, pt ->
                                val isSelected = selectedBarIndex == idx
                                val targetRatio = (pt.revenue.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f)
                                val animatedRatio = (targetRatio * chartProgress).coerceAtLeast(if (pt.revenue > 0L) 0.06f else 0.02f)

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            selectedBarIndex = idx
                                        },
                                    contentAlignment = Alignment.BottomCenter
                                ) {
                                    // Background subtle track
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(0.62f)
                                            .fillMaxHeight()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(trackColor.copy(alpha = 0.55f))
                                    )
                                    // Animated bar fill
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(0.62f)
                                            .fillMaxHeight(animatedRatio)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                if (isSelected) {
                                                    Brush.verticalGradient(listOf(TealGlow, TealPrimary, EmeraldDeep))
                                                } else {
                                                    Brush.verticalGradient(
                                                        listOf(primaryColor.copy(alpha = 0.55f), primaryColor.copy(alpha = 0.35f))
                                                    )
                                                }
                                            )
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Row(modifier = Modifier.fillMaxWidth()) {
                            analytics.chartBars.forEachIndexed { idx, pt ->
                                val isSelected = selectedBarIndex == idx
                                Text(
                                    text = pt.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1f),
                                    textAlign = TextAlign.Center,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        // Payment Method Breakdown
        item {
            ModernElevatedCard(shape = RoundedCornerShape(22.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Rincian Metode Pembayaran", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    if (analytics.paymentBreakdown.isEmpty()) {
                        Text("Belum ada data pembayaran.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        analytics.paymentBreakdown.forEach { item ->
                            val tint = paymentBrandColor(item.method)
                            val animRatio by animateFloatAsState(
                                targetValue = item.ratio.coerceIn(0f, 1f) * chartProgress,
                                animationSpec = tween(550, easing = FastOutSlowInEasing),
                                label = "pay_bar"
                            )
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        "${item.method.displayName} (${item.count}x)",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        formatRupiah(item.total),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(Modifier.height(5.dp))
                                LinearProgressIndicator(
                                    progress = { animRatio },
                                    color = tint,
                                    trackColor = tint.copy(alpha = 0.14f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(9.dp)
                                        .clip(CircleShape)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Top Products Ranking
        item {
            ModernElevatedCard(shape = RoundedCornerShape(22.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.ShoppingBag, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text("Produk Terlaris", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    if (analytics.topProducts.isEmpty()) {
                        Text("Belum ada produk terjual.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        analytics.topProducts.forEachIndexed { idx, prod ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (idx == 0) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "${idx + 1}",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = if (idx == 0) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(prod.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${prod.qty} terjual", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(formatRupiah(prod.revenue), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }

        // Export / Share Buttons
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        val txt = buildSalesReportText(
                            storeName = settings.storeName,
                            periodLabel = selectedPeriod.label,
                            grossRevenue = analytics.grossRevenue,
                            grossProfit = analytics.grossProfit,
                            totalExpenses = analytics.totalExpenses,
                            netProfit = analytics.netProfit,
                            txCount = analytics.txCount,
                            avgTicket = analytics.avgTicket,
                            activeDebtTotal = analytics.activeDebtTotal,
                            byMethod = analytics.paymentBreakdown.map { it.method.displayName to it.total },
                            topProducts = analytics.topProducts.map { it.name to it.qty }
                        )
                        sharePlainText(context, "Laporan Penjualan ${selectedPeriod.label}", txt)
                    },
                    shape = CircleShape,
                    modifier = Modifier.weight(1f).height(48.dp).testTag("share_report_button")
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Bagikan Laporan")
                }
                OutlinedButton(
                    onClick = {
                        val csv = buildCsvReport(transactions)
                        sharePlainText(context, "CSV Transaksi ${settings.storeName}", csv)
                    },
                    shape = CircleShape,
                    modifier = Modifier.weight(0.7f).height(48.dp)
                ) {
                    Text("Ekspor CSV")
                }
            }
        }
    }
}

@Composable
private fun AnalyticsKpiCard(
    title: String,
    value: String,
    subtitle: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    ModernElevatedCard(modifier = modifier, shape = RoundedCornerShape(20.dp)) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(accent)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun TransactionHistoryTabContent(
    transactions: List<TransactionWithItems>,
    onOpenReceipt: (TransactionWithItems) -> Unit
) {
    var statusFilter by remember { mutableStateOf(TransactionStatus.COMPLETED) }
    var search by remember { mutableStateOf("") }

    val filtered = remember(transactions, statusFilter, search) {
        transactions.filter { r ->
            val matchStatus = r.transaction.status == statusFilter.name
            val q = search.trim()
            val matchSearch = q.isEmpty() ||
                r.transaction.receiptNumber.contains(q, true) ||
                r.items.any { it.productName.contains(q, true) }
            matchStatus && matchSearch
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Cari nomor struk atau menu...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                shape = CircleShape,
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    unfocusedBorderColor = Color.Transparent
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(2.dp, CircleShape, ambientColor = Color(0xFF0A4A43).copy(alpha = 0.06f))
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TransactionStatus.entries.forEach { st ->
                    FilterChip(
                        selected = statusFilter == st,
                        onClick = { statusFilter = st },
                        label = {
                            val count = transactions.count { it.transaction.status == st.name }
                            Text("${st.label} ($count)")
                        }
                    )
                }
            }
        }
        if (filtered.isEmpty()) {
            item {
                ModernEmptyState(
                    icon = Icons.Filled.ReceiptLong,
                    title = "Belum ada transaksi",
                    description = "Tidak ada transaksi ${statusFilter.label.lowercase()} yang sesuai filter."
                )
            }
        } else {
            items(filtered, key = { it.transaction.id }) { record ->
                val tx = record.transaction
                val method = PaymentMethod.safeValueOf(tx.paymentMethod)
                val brandColor = paymentBrandColor(method)
                val isVoid = tx.status == TransactionStatus.VOID.name

                ModernElevatedCard(
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .pressScaleClickable(pressedScale = 0.98f) { onOpenReceipt(record) }
                        .testTag("history_tx_${tx.receiptNumber.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ModernSquircleIcon(
                            icon = when (method) {
                                PaymentMethod.CASH -> Icons.Filled.Payments
                                PaymentMethod.QRIS -> Icons.Filled.QrCode2
                                PaymentMethod.TRANSFER -> Icons.Filled.AccountBalance
                                else -> Icons.Filled.AccountBalanceWallet
                            },
                            tint = if (isVoid) MaterialTheme.colorScheme.error else brandColor,
                            size = 46.dp,
                            iconSize = 22.dp,
                            cornerRadius = 14.dp
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(tx.receiptNumber, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                if (tx.revisedCount > 0) {
                                    Spacer(Modifier.width(6.dp))
                                    MiniBadge("Diedit", MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
                                }
                            }
                            Text(
                                text = record.items.joinToString(", ") { "${it.quantity}x ${it.productName}" },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = formatDateTime(tx.timestamp),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = formatRupiah(tx.grandTotal),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isVoid) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.height(3.dp))
                            MiniBadge(
                                text = when {
                                    isVoid -> "Batal"
                                    tx.debtBalance > 0L -> "Kasbon"
                                    else -> method.shortLabel
                                },
                                bg = if (isVoid) MaterialTheme.colorScheme.errorContainer else brandColor.copy(alpha = 0.14f),
                                fg = if (isVoid) MaterialTheme.colorScheme.error else brandColor
                            )
                        }
                    }
                }
            }
        }
    }
}
