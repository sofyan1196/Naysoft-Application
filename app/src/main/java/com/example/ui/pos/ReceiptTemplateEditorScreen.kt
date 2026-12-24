package com.example.ui.pos

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.PaymentMethod
import com.example.data.local.StoreSettingsEntity
import com.example.data.local.TransactionEntity
import com.example.data.local.TransactionItemEntity
import com.example.data.local.TransactionWithItems
import com.example.printer.EscPosPrinter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReceiptTemplateEditorScreen(
    initialSettings: StoreSettingsEntity,
    sampleTransaction: TransactionWithItems?,
    onSave: (StoreSettingsEntity) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var storeName by remember(initialSettings.id) { mutableStateOf(initialSettings.storeName) }
    var tagline by remember(initialSettings.id) { mutableStateOf(initialSettings.storeTagline) }
    var address by remember(initialSettings.id) { mutableStateOf(initialSettings.storeAddress) }
    var phone by remember(initialSettings.id) { mutableStateOf(initialSettings.storePhone) }
    var instagram by remember(initialSettings.id) { mutableStateOf(initialSettings.storeInstagram) }
    var paymentInfo by remember(initialSettings.id) { mutableStateOf(initialSettings.paymentInfoText) }
    var footer by remember(initialSettings.id) { mutableStateOf(initialSettings.receiptFooter) }
    var logoUri by remember(initialSettings.id) { mutableStateOf(initialSettings.logoUri) }
    var paperWidthMm by remember(initialSettings.id) { mutableIntStateOf(initialSettings.paperWidthMm) }

    var showLogo by remember(initialSettings.id) { mutableStateOf(initialSettings.showLogo) }
    var showCashier by remember(initialSettings.id) { mutableStateOf(initialSettings.showCashier) }
    var showCustomer by remember(initialSettings.id) { mutableStateOf(initialSettings.showCustomer) }
    var showSku by remember(initialSettings.id) { mutableStateOf(initialSettings.showSku) }
    var showTimestamp by remember(initialSettings.id) { mutableStateOf(initialSettings.showTimestamp) }
    var showItemNote by remember(initialSettings.id) { mutableStateOf(initialSettings.showItemNote) }
    var showPaymentInfo by remember(initialSettings.id) { mutableStateOf(initialSettings.showPaymentInfo) }

    val logoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            logoUri = uri.toString()
            showLogo = true
        }
    }

    val draftSettings = remember(
        storeName, tagline, address, phone, instagram, paymentInfo, footer, logoUri, paperWidthMm,
        showLogo, showCashier, showCustomer, showSku, showTimestamp, showItemNote, showPaymentInfo
    ) {
        initialSettings.copy(
            storeName = storeName.ifBlank { "Toko Anda" },
            storeTagline = tagline,
            storeAddress = address,
            storePhone = phone,
            storeInstagram = instagram,
            paymentInfoText = paymentInfo,
            receiptFooter = footer,
            logoUri = logoUri,
            paperWidthMm = paperWidthMm,
            showLogo = showLogo,
            showCashier = showCashier,
            showCustomer = showCustomer,
            showSku = showSku,
            showTimestamp = showTimestamp,
            showItemNote = showItemNote,
            showPaymentInfo = showPaymentInfo
        )
    }

    val previewTx = remember(sampleTransaction) {
        sampleTransaction ?: TransactionWithItems(
            transaction = TransactionEntity(
                id = 0,
                receiptNumber = "NS-CONTOH-0001",
                timestamp = System.currentTimeMillis(),
                subtotal = 41000,
                discountAmount = 2000,
                taxAmount = 0,
                grandTotal = 39000,
                totalCost = 22000,
                paymentMethod = PaymentMethod.CASH.name,
                cashReceived = 50000,
                changeAmount = 11000,
                paidAmount = 39000,
                debtBalance = 0,
                customerName = "Budi Santoso",
                tableLabel = "Meja 02",
                note = "Bungkus terpisah",
                cashierName = "Kasir Utama"
            ),
            items = listOf(
                TransactionItemEntity(
                    transactionId = 0,
                    productId = 1,
                    productName = "Nasi Goreng Spesial",
                    sku = "8991001000011",
                    unitSellPrice = 23000,
                    unitCostPrice = 12000,
                    quantity = 1,
                    note = "Pedas sedang"
                ),
                TransactionItemEntity(
                    transactionId = 0,
                    productId = 2,
                    productName = "Es Kopi Susu Gula Aren",
                    sku = "8991001000059",
                    unitSellPrice = 18000,
                    unitCostPrice = 10000,
                    quantity = 1,
                    note = "Less ice"
                )
            )
        )
    }

    val livePreviewText = remember(draftSettings, previewTx) {
        EscPosPrinter.formatReceiptText(previewTx, draftSettings)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Template & Desain Nota", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("template_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                shadowElevation = 6.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Button(
                        onClick = {
                            onSave(draftSettings)
                            onBack()
                        },
                        shape = CircleShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("template_save_button")
                    ) {
                        Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Simpan Template Nota", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        contentWindowInsets = WindowInsets.safeDrawing
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Live Preview Card
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Pratinjau Langsung", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(58, 80).forEach { mm ->
                                    val selected = paperWidthMm == mm
                                    Surface(
                                        shape = CircleShape,
                                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLowest,
                                        modifier = Modifier
                                            .height(48.dp)
                                            .clickable { paperWidthMm = mm }
                                    ) {
                                        Box(modifier = Modifier.padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
                                            Text(
                                                "${mm}mm",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        ThermalPaperCard(
                            paperWidthMm = paperWidthMm,
                            receiptText = livePreviewText,
                            logoUri = if (showLogo) logoUri else null
                        )
                    }
                }
            }

            // Logo & Header Info Card
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Logo & Header Toko", style = MaterialTheme.typography.titleMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    logoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("template_pick_logo_button")
                            ) {
                                Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (logoUri.isNullOrBlank()) "Pilih Logo Toko" else "Ubah Logo")
                            }
                            if (!logoUri.isNullOrBlank()) {
                                IconButton(
                                    onClick = { logoUri = null },
                                    modifier = Modifier.testTag("template_remove_logo_button")
                                ) {
                                    Icon(Icons.Filled.DeleteOutline, contentDescription = "Hapus logo", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                        OutlinedTextField(
                            value = storeName,
                            onValueChange = { storeName = it },
                            label = { Text("Nama Toko") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("template_store_name_input")
                        )
                        OutlinedTextField(
                            value = tagline,
                            onValueChange = { tagline = it },
                            label = { Text("Tagline / Slogan") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = address,
                            onValueChange = { address = it },
                            label = { Text("Alamat Lengkap") },
                            maxLines = 2,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = phone,
                                onValueChange = { phone = it },
                                label = { Text("Telp / WhatsApp") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = instagram,
                                onValueChange = { instagram = it },
                                label = { Text("Instagram") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Payment Info & Footer
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Info Pembayaran & Footer", style = MaterialTheme.typography.titleMedium)
                        OutlinedTextField(
                            value = paymentInfo,
                            onValueChange = { paymentInfo = it },
                            label = { Text("Info Rekening / E-Wallet") },
                            placeholder = { Text("Mis: BCA 1234567890 a/n Toko") },
                            maxLines = 2,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = footer,
                            onValueChange = { footer = it },
                            label = { Text("Pesan Footer Nota (multi-baris)") },
                            maxLines = 4,
                            modifier = Modifier.fillMaxWidth().testTag("template_footer_input")
                        )
                    }
                }
            }

            // Row Visibility Toggles
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("Baris yang Ditampilkan", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(6.dp))
                        TemplateToggleRow("Tampilkan Logo Toko", showLogo) { showLogo = it }
                        TemplateToggleRow("Tampilkan Nama Kasir", showCashier) { showCashier = it }
                        TemplateToggleRow("Tampilkan Nama Pelanggan", showCustomer) { showCustomer = it }
                        TemplateToggleRow("Tampilkan Kode SKU / Barcode", showSku) { showSku = it }
                        TemplateToggleRow("Tampilkan Tanggal & Jam", showTimestamp) { showTimestamp = it }
                        TemplateToggleRow("Tampilkan Catatan per Item", showItemNote) { showItemNote = it }
                        TemplateToggleRow("Tampilkan Info Rekening / Bayar", showPaymentInfo) { showPaymentInfo = it }
                    }
                }
            }
        }
    }
}

@Composable
private fun TemplateToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
