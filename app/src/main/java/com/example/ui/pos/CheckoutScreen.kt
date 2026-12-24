package com.example.ui.pos

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.outlined.Discount
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import com.example.data.local.CustomerEntity
import com.example.data.local.PaymentMethod
import com.example.data.local.PricingMode
import com.example.data.local.ProductEntity
import com.example.data.local.ProductVariantEntity
import com.example.data.local.PromoRuleEntity
import com.example.data.local.StoreSettingsEntity
import com.example.util.formatRupiah

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
    state: CheckoutUiState,
    settings: StoreSettingsEntity,
    customers: List<CustomerEntity>,
    onAddOrIncrement: (ProductEntity, Int, ProductVariantEntity?) -> Unit,
    onRemoveCartKey: (String) -> Unit,
    onAddRedeemPromo: (PromoRuleEntity) -> Unit,
    onDiscountModeChange: (DiscountMode) -> Unit,
    onDiscountInputChange: (String) -> Unit,
    onToggleTax: (Boolean) -> Unit,
    onSelectPaymentMethod: (PaymentMethod) -> Unit,
    onCashInputChange: (String) -> Unit,
    onSetExactCash: () -> Unit,
    onOrderNoteChange: (String) -> Unit,
    onSelectCustomer: (CustomerEntity?) -> Unit,
    onTableLabelChange: (String) -> Unit,
    onQuickAddCustomer: (String, String) -> Unit,
    onSaveOpenBill: (String, String) -> Unit,
    onCancelEdit: () -> Unit,
    onClearCart: () -> Unit,
    onPay: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var showCustomerPicker by remember { mutableStateOf(false) }
    var showSaveBillDialog by remember { mutableStateOf(false) }
    val enabledMethods = remember(settings.disabledPaymentMethods) { settings.enabledPaymentMethods() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (state.isEditing) "Revisi Nota" else "Atur Pesanan",
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("checkout_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali ke kasir")
                    }
                },
                actions = {
                    if (state.isEditing) {
                        TextButton(onClick = onCancelEdit) {
                            Text("Batal Edit", color = MaterialTheme.colorScheme.error)
                        }
                    } else if (state.cart.isNotEmpty()) {
                        TextButton(onClick = onClearCart) {
                            Text("Reset", color = MaterialTheme.colorScheme.error)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                shadowElevation = 12.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Grand Total",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        AnimatedMoneyText(
                            text = formatRupiah(state.grandTotal),
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (!state.isEditing && state.cart.isNotEmpty()) {
                        OutlinedButton(
                            onClick = { showSaveBillDialog = true },
                            shape = CircleShape,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                            modifier = Modifier
                                .height(50.dp)
                                .testTag("checkout_save_bill_button")
                        ) {
                            Icon(Icons.Filled.ReceiptLong, contentDescription = "Simpan sebagai Open Bill", modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Simpan", fontSize = 13.sp)
                        }
                    }
                    Box(
                        modifier = Modifier
                            .height(50.dp)
                            .widthIn(min = 120.dp)
                            .background(
                                if (state.canPay) {
                                    androidx.compose.ui.graphics.Brush.horizontalGradient(
                                        listOf(com.example.ui.theme.EmeraldDeep, com.example.ui.theme.TealPrimary)
                                    )
                                } else {
                                    androidx.compose.ui.graphics.Brush.horizontalGradient(
                                        listOf(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.surfaceVariant)
                                    )
                                },
                                shape = CircleShape
                            )
                            .pressScaleClickable(enabled = state.canPay, pressedScale = 0.95f, onClick = onPay)
                            .padding(horizontal = 24.dp)
                            .testTag("checkout_pay_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            if (state.isEditing) "Simpan Revisi" else "Bayar",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (state.canPay) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.TopCenter
        ) {
            if (state.cart.isEmpty()) {
                Column(
                    modifier = Modifier.padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Keranjang kosong", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Silakan kembali ke Beranda dan pilih menu pesanan.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = onBack, shape = CircleShape) {
                        Text("Pilih Produk")
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 620.dp),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Edit Mode Banner
                    if (state.isEditing) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.Edit, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        "Sedang merevisi nota ${state.editingReceiptNumber.orEmpty()}. Perubahan jumlah item akan otomatis menyesuaikan stok.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                            }
                        }
                    }

                    // Customer & Table Card
                    item {
                        ModernElevatedCard(shape = RoundedCornerShape(22.dp)) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Pelanggan & Meja", style = MaterialTheme.typography.titleMedium)
                                    }
                                    TextButton(onClick = { showCustomerPicker = true }) {
                                        Text(if (state.selectedCustomer == null) "Pilih Pelanggan" else "Ganti")
                                    }
                                }
                                if (state.selectedCustomer != null) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(state.selectedCustomer.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                                if (state.selectedCustomer.phone.isNotBlank()) {
                                                    Text("WA: ${state.selectedCustomer.phone}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                                }
                                            }
                                            TextButton(onClick = { onSelectCustomer(null) }) { Text("Lepas") }
                                        }
                                    }
                                }
                                OutlinedTextField(
                                    value = state.tableLabel,
                                    onValueChange = onTableLabelChange,
                                    label = { Text("Nomor Meja / Label Bill (opsional)") },
                                    placeholder = { Text("Misal: Meja 04 / Takeaway Budi") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    // Order Items Card
                    item {
                        ModernElevatedCard(shape = RoundedCornerShape(22.dp)) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Pesanan (${state.totalItems} item)", style = MaterialTheme.typography.titleMedium)
                                    if (state.pricingMode == PricingMode.WHOLESALE) {
                                        MiniBadge("Mode Grosir", MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
                                    }
                                }
                                Spacer(Modifier.height(10.dp))
                                state.cart.forEachIndexed { idx, item ->
                                    if (idx > 0) HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        ProductThumbnail(product = item.product, size = 54.dp, cornerRadius = 10.dp)
                                        Spacer(Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = item.displayName,
                                                style = MaterialTheme.typography.titleSmall,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Text(
                                                    text = formatRupiah(item.appliedUnitPrice),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                if (item.priceTierNote.isNotBlank()) {
                                                    MiniBadge(item.priceTierNote, MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
                                                }
                                            }
                                            if (item.note.isNotBlank()) {
                                                Text(
                                                    text = "Catatan: ${item.note}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        if (item.isRedeemPromo) {
                                            TextButton(onClick = { onRemoveCartKey(item.cartKey) }) {
                                                Text("Hapus", color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                                            }
                                        } else {
                                            QuantityStepper(
                                                quantity = item.quantity,
                                                onDecrement = { onAddOrIncrement(item.product, -1, item.variant) },
                                                onIncrement = { onAddOrIncrement(item.product, 1, item.variant) },
                                                canIncrement = state.isEditing || !item.product.trackStock || item.product.isBundle || item.quantity < item.effectiveStock
                                            )
                                        }
                                    }
                                }
                                // Auto Free Items (Beli X Gratis Y)
                                state.autoFreeItems.forEach { free ->
                                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        ProductThumbnail(product = free.product, size = 44.dp, cornerRadius = 10.dp)
                                        Spacer(Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(free.product.name, style = MaterialTheme.typography.titleSmall)
                                            MiniBadge("GRATIS • ${free.promoName}", MaterialTheme.colorScheme.tertiaryContainer, MaterialTheme.colorScheme.onTertiaryContainer)
                                        }
                                        Text("x${free.quantity} • Rp 0", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.tertiary)
                                    }
                                }
                            }
                        }
                    }

                    // Tebus Murah Offers
                    if (state.availableRedeemPromos.isNotEmpty()) {
                        item {
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f))
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("Promo Tebus Murah Tersedia!", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondaryContainer)
                                    state.availableRedeemPromos.forEach { promo ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(promo.targetProductName.ifBlank { promo.name }, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                                Text("${promo.name} • Khusus ${formatRupiah(promo.specialPrice)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSecondaryContainer)
                                            }
                                            Button(
                                                onClick = { onAddRedeemPromo(promo) },
                                                shape = CircleShape,
                                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                                                modifier = Modifier.height(48.dp)
                                            ) { Text("Ambil", fontSize = 12.sp) }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Promo / Discount & Tax Card (mirrors mockup promo card)
                    item {
                        ModernElevatedCard(shape = RoundedCornerShape(22.dp)) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Outlined.Discount,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text("Diskon & Pajak", style = MaterialTheme.typography.titleMedium)
                                }
                                Spacer(Modifier.height(10.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    SlidingSegmentedControl(
                                        options = DiscountMode.entries.map { it.label },
                                        selectedIndex = DiscountMode.entries.indexOf(state.discountMode).coerceAtLeast(0),
                                        onSelect = { idx -> onDiscountModeChange(DiscountMode.entries[idx]) },
                                        modifier = Modifier.width(128.dp),
                                        tagPrefix = "discount_mode"
                                    )
                                    OutlinedTextField(
                                        value = state.discountInput,
                                        onValueChange = onDiscountInputChange,
                                        placeholder = { Text(if (state.discountMode == DiscountMode.NOMINAL) "0" else "0-100") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("checkout_discount_input")
                                    )
                                }
                                Spacer(Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Terapkan Pajak (${state.taxPercent.toInt()}%)",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Switch(
                                        checked = state.applyTax,
                                        onCheckedChange = onToggleTax
                                    )
                                }
                                OutlinedTextField(
                                    value = state.orderNote,
                                    onValueChange = onOrderNoteChange,
                                    label = { Text("Catatan pesanan / nomor meja (opsional)") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 6.dp)
                                )
                            }
                        }
                    }

                    // Payment Methods Card — sleek 2-column interactive tiles
                    item {
                        ModernElevatedCard(shape = RoundedCornerShape(22.dp)) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Metode Pembayaran", style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(10.dp))
                                val activeMethods = PaymentMethod.entries.filter { it in enabledMethods }
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    activeMethods.chunked(2).forEach { rowMethods ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            rowMethods.forEach { method ->
                                                val selected = state.paymentMethod == method
                                                val brandColor = paymentBrandColor(method)
                                                Surface(
                                                    shape = RoundedCornerShape(16.dp),
                                                    color = if (selected) brandColor.copy(alpha = 0.12f) else MaterialTheme.colorScheme.background,
                                                    border = if (selected) BorderStroke(1.8.dp, brandColor) else null,
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .pressScaleClickable(pressedScale = 0.95f) { onSelectPaymentMethod(method) }
                                                        .testTag("pay_method_${method.name.lowercase()}")
                                                ) {
                                                    Row(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(horizontal = 10.dp, vertical = 12.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(34.dp)
                                                                .background(brandColor.copy(alpha = if (selected) 0.22f else 0.13f), RoundedCornerShape(10.dp)),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Icon(
                                                                imageVector = when (method) {
                                                                    PaymentMethod.CASH -> Icons.Filled.Payments
                                                                    PaymentMethod.QRIS -> Icons.Filled.QrCode2
                                                                    PaymentMethod.TRANSFER -> Icons.Filled.AccountBalance
                                                                    else -> Icons.Filled.AccountBalanceWallet
                                                                },
                                                                contentDescription = null,
                                                                tint = brandColor,
                                                                modifier = Modifier.size(18.dp)
                                                            )
                                                        }
                                                        Spacer(Modifier.width(8.dp))
                                                        Text(
                                                            text = method.shortLabel,
                                                            style = MaterialTheme.typography.titleSmall,
                                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                                                            color = if (selected) brandColor else MaterialTheme.colorScheme.onSurface,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                            modifier = Modifier.weight(1f)
                                                        )
                                                        if (selected) {
                                                            Icon(
                                                                imageVector = Icons.Filled.RadioButtonChecked,
                                                                contentDescription = null,
                                                                tint = brandColor,
                                                                modifier = Modifier.size(18.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                            if (rowMethods.size == 1) Spacer(Modifier.weight(1f))
                                        }
                                    }
                                }

                                // Tunai Cash Calculator
                                if (state.paymentMethod == PaymentMethod.CASH) {
                                    Spacer(Modifier.height(14.dp))
                                    Text("Uang Diterima (Tunai)", style = MaterialTheme.typography.titleSmall)
                                    Spacer(Modifier.height(8.dp))
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        item {
                                            QuickCashChip("Uang Pas", onClick = onSetExactCash)
                                        }
                                        val suggestions = listOf(20000L, 50000L, 100000L, 200000L)
                                            .filter { it >= state.grandTotal }
                                        items(suggestions) { amount ->
                                            QuickCashChip(formatRupiah(amount)) {
                                                onCashInputChange(amount.toString())
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    OutlinedTextField(
                                        value = state.cashInput,
                                        onValueChange = onCashInputChange,
                                        label = { Text("Nominal Tunai (Rp)") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("checkout_cash_input")
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    val enough = state.cashReceived >= state.grandTotal
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (enough) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.errorContainer,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = if (enough) "Kembalian" else "Kurang Bayar",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = if (enough) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onErrorContainer
                                            )
                                            Text(
                                                text = if (enough) formatRupiah(state.changeAmount) else formatRupiah(state.grandTotal - state.cashReceived),
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (enough) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onErrorContainer
                                            )
                                        }
                                    }
                                }
                                // Kasbon / Debt notice
                                if (state.paymentMethod == PaymentMethod.DEBT) {
                                    Spacer(Modifier.height(12.dp))
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (state.selectedCustomer == null) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.secondaryContainer,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = if (state.selectedCustomer == null) {
                                                    "Wajib pilih pelanggan untuk transaksi Kasbon / Piutang."
                                                } else {
                                                    "Masuk ke buku kasbon a/n ${state.selectedCustomer.name} (${formatRupiah(state.grandTotal)})."
                                                },
                                                style = MaterialTheme.typography.bodySmall,
                                                color = if (state.selectedCustomer == null) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSecondaryContainer,
                                                modifier = Modifier.weight(1f)
                                            )
                                            if (state.selectedCustomer == null) {
                                                TextButton(onClick = { showCustomerPicker = true }) {
                                                    Text("Pilih")
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Price Breakdown Card
                    item {
                        ModernElevatedCard(shape = RoundedCornerShape(22.dp)) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("Rincian Pemesanan", style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(2.dp))
                                BreakdownRow("Sub Total", formatRupiah(state.subtotal))
                                if (state.bulkDiscountAmount > 0L) {
                                    BreakdownRow(
                                        "Diskon Massal${if (state.bulkDiscountLabel.isNotBlank()) " (${state.bulkDiscountLabel})" else ""}",
                                        "-${formatRupiah(state.bulkDiscountAmount)}",
                                        valueColor = MaterialTheme.colorScheme.secondary
                                    )
                                }
                                if (state.manualDiscountAmount > 0L) {
                                    BreakdownRow("Diskon Manual", "-${formatRupiah(state.manualDiscountAmount)}", valueColor = MaterialTheme.colorScheme.secondary)
                                }
                                if (state.taxAmount > 0L) {
                                    BreakdownRow("Pajak (${state.taxPercent.toInt()}%)", formatRupiah(state.taxAmount))
                                }
                                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                                BreakdownRow("Grand Total", formatRupiah(state.grandTotal), bold = true)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCustomerPicker) {
        var newName by remember { mutableStateOf("") }
        var newPhone by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCustomerPicker = false },
            title = { Text("Pilih Pelanggan") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    customers.forEach { c ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (state.selectedCustomer?.id == c.id) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelectCustomer(c)
                                    showCustomerPicker = false
                                }
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(c.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                if (c.phone.isNotBlank()) Text("WA: ${c.phone}", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Text("Tambah Pelanggan Baru:", style = MaterialTheme.typography.labelMedium)
                    OutlinedTextField(value = newName, onValueChange = { newName = it }, label = { Text("Nama") }, singleLine = true)
                    OutlinedTextField(value = newPhone, onValueChange = { newPhone = it }, label = { Text("No. WA") }, singleLine = true)
                    if (newName.isNotBlank()) {
                        Button(
                            onClick = {
                                onQuickAddCustomer(newName.trim(), newPhone.trim())
                                showCustomerPicker = false
                            },
                            shape = CircleShape,
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Tambah & Pilih") }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showCustomerPicker = false }) { Text("Tutup") } }
        )
    }

    if (showSaveBillDialog) {
        var billLabel by remember { mutableStateOf(state.tableLabel) }
        var billNote by remember { mutableStateOf(state.orderNote) }
        AlertDialog(
            onDismissRequest = { showSaveBillDialog = false },
            title = { Text("Simpan Open Bill") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Pesanan akan disimpan tanpa mengurangi stok sampai pelanggan melakukan pembayaran.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = billLabel,
                        onValueChange = { billLabel = it },
                        label = { Text("Nama Meja / Tamu") },
                        placeholder = { Text("Misal: Meja 05 / Bu Ani") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("save_bill_label_input")
                    )
                    OutlinedTextField(
                        value = billNote,
                        onValueChange = { billNote = it },
                        label = { Text("Catatan (opsional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveOpenBill(billLabel, billNote)
                        showSaveBillDialog = false
                    },
                    shape = CircleShape,
                    modifier = Modifier.testTag("confirm_save_bill_button")
                ) { Text("Simpan Bill") }
            },
            dismissButton = { TextButton(onClick = { showSaveBillDialog = false }) { Text("Batal") } }
        )
    }
}

@Composable
private fun QuickCashChip(label: String, onClick: () -> Unit) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier
            .height(48.dp)
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Composable
private fun BreakdownRow(
    label: String,
    value: String,
    bold: Boolean = false,
    valueColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = if (bold) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            color = if (bold) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = if (bold) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.SemiBold,
            color = valueColor
        )
    }
}
