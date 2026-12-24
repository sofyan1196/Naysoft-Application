package com.example.ui.pos

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.BluetoothConnected
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.license.LicenseRecord
import com.example.data.license.LicenseStatus
import com.example.data.local.StockMovementEntity
import com.example.data.local.StockMovementType
import com.example.data.local.StoreSettingsEntity
import com.example.printer.EscPosPrinter
import com.example.printer.PairedPrinterDevice
import com.example.ui.theme.JetBrainsMono
import com.example.util.formatDateTime

@Composable
fun ProfileSettingsScreen(
    license: LicenseRecord,
    offlineMode: Boolean,
    lastVerifiedMillis: Long,
    isAdmin: Boolean,
    isRefreshingLicense: Boolean,
    settings: StoreSettingsEntity,
    onRefreshLicense: () -> Unit,
    onSubmitActivation: (String, String) -> Unit,
    onOpenAdminPanel: () -> Unit,
    onOpenPrinterSettings: () -> Unit,
    onOpenTemplateEditor: () -> Unit,
    onOpenShiftManager: () -> Unit,
    onOpenExpenses: () -> Unit,
    onOpenCustomersDebt: () -> Unit,
    onOpenCashiers: () -> Unit,
    onOpenStockMovements: () -> Unit,
    onOpenBusinessSettings: () -> Unit = {},
    onSaveStoreSettings: (StoreSettingsEntity) -> Unit,
    onResetDemoData: () -> Unit,
    onStartEmptyCatalog: () -> Unit,
    onSignOut: () -> Unit,
    isLocalDemo: Boolean = false,
    onBack: (() -> Unit)? = null
) {
    if (onBack != null) BackHandler(onBack = onBack)
    var showStoreDialog by remember { mutableStateOf(false) }
    var showActivationDialog by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf<String?>(null) }

    val status = license.parsedStatus()
    val statusColor = when (status) {
        LicenseStatus.ACTIVE -> MaterialTheme.colorScheme.tertiary
        LicenseStatus.PENDING -> MaterialTheme.colorScheme.secondary
        LicenseStatus.REVOKED -> MaterialTheme.colorScheme.error
        LicenseStatus.TRIAL -> MaterialTheme.colorScheme.primary
    }
    val statusBg = when (status) {
        LicenseStatus.ACTIVE -> MaterialTheme.colorScheme.tertiaryContainer
        LicenseStatus.PENDING -> MaterialTheme.colorScheme.secondaryContainer
        LicenseStatus.REVOKED -> MaterialTheme.colorScheme.errorContainer
        LicenseStatus.TRIAL -> MaterialTheme.colorScheme.primaryContainer
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (onBack != null) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                    Spacer(Modifier.width(4.dp))
                }
                Text("Profil & Pengaturan", style = MaterialTheme.typography.headlineSmall)
            }
        }

        // Owner Header Card (mirrors mockup Profil header)
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(56.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Filled.Person,
                                contentDescription = "Avatar pemilik toko",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = license.displayName?.takeIf { it.isNotBlank() } ?: settings.storeName,
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = license.email,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(4.dp))
                        Surface(shape = CircleShape, color = statusBg) {
                            Text(
                                text = if (offlineMode) "${status.label} (Offline OK)" else status.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = statusColor,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
        }

        // License & Device Protection Card (mirrors mockup summary box)
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text("Lisensi Resmi Naysoft Kasir", style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        text = "ID Perangkat: ${license.boundDeviceId}",
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMono),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (!license.licenseKey.isNullOrBlank()) {
                        Text(
                            text = "Kode Aktivasi: ${license.licenseKey}",
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMono),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Text(
                        text = if (isLocalDemo) {
                            "Mode Demo Offline • Semua fitur kasir & struk berjalan lokal tanpa akun Google."
                        } else {
                            "Paket: ${license.plan} • Verifikasi: ${if (lastVerifiedMillis > 0L) formatDateTime(lastVerifiedMillis) else "Baru saja"}"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = if (isLocalDemo) onSignOut else onRefreshLicense,
                            enabled = !isRefreshingLicense,
                            shape = CircleShape,
                            modifier = Modifier.weight(1f).height(48.dp).testTag("profile_refresh_license")
                        ) {
                            Icon(
                                imageVector = if (isLocalDemo) Icons.Filled.Shield else Icons.Filled.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                when {
                                    isLocalDemo -> "Login Google"
                                    isRefreshingLicense -> "Cek..."
                                    else -> "Cek Status"
                                }
                            )
                        }
                        if (!isLocalDemo && status != LicenseStatus.ACTIVE) {
                            OutlinedButton(
                                onClick = { showActivationDialog = true },
                                shape = CircleShape,
                                modifier = Modifier.weight(1f).height(48.dp).testTag("profile_activate_button")
                            ) {
                                Icon(Icons.Filled.Key, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Aktivasi")
                            }
                        }
                    }
                }
            }
        }

        // Settings Menu List
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column {
                    if (isAdmin) {
                        SettingsMenuRow(
                            icon = Icons.Filled.AdminPanelSettings,
                            title = "Panel Admin Lisensi (Naysoft)",
                            subtitle = "Aktifkan, cabut, atau reset perangkat pembeli",
                            onClick = onOpenAdminPanel,
                            testTag = "menu_admin_licenses"
                        )
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    }
                    SettingsMenuRow(
                        icon = Icons.Filled.Storefront,
                        title = "Mode Bisnis & Metode Bayar",
                        subtitle = "Retail/Grosir, aktif/nonaktif metode bayar & header",
                        onClick = onOpenBusinessSettings,
                        testTag = "menu_business_settings"
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsMenuRow(
                        icon = Icons.Filled.ReceiptLong,
                        title = "Template & Desain Nota",
                        subtitle = "Logo, header/footer, IG, info bayar & opsi baris",
                        onClick = onOpenTemplateEditor,
                        testTag = "menu_template_editor"
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsMenuRow(
                        icon = Icons.Filled.PointOfSale,
                        title = "Shift & Laci Kas",
                        subtitle = "Buka/tutup kasir, modal awal & cetak Z-Report",
                        onClick = onOpenShiftManager,
                        testTag = "menu_shift_manager"
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsMenuRow(
                        icon = Icons.Filled.Wallet,
                        title = "Pengeluaran Harian",
                        subtitle = "Catat belanja bahan & biaya operasional",
                        onClick = onOpenExpenses,
                        testTag = "menu_expenses"
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsMenuRow(
                        icon = Icons.Filled.People,
                        title = "Kasbon & Pelanggan",
                        subtitle = "Buku piutang, cicilan & kirim WA pelanggan",
                        onClick = onOpenCustomersDebt,
                        testTag = "menu_customers_debt"
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsMenuRow(
                        icon = Icons.Filled.Badge,
                        title = "Manajemen Kasir (PIN)",
                        subtitle = "Kelola akun & PIN login lokal kasir/pemilik",
                        onClick = onOpenCashiers,
                        testTag = "menu_cashiers"
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsMenuRow(
                        icon = Icons.Filled.Print,
                        title = "Printer Thermal Bluetooth",
                        subtitle = if (!settings.printerName.isNullOrBlank()) {
                            "${settings.printerName} • Kertas ${settings.paperWidthMm}mm"
                        } else "Belum dipilih • Ketuk untuk pairing & uji cetak",
                        onClick = onOpenPrinterSettings,
                        testTag = "menu_printer_settings"
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsMenuRow(
                        icon = Icons.Filled.Storefront,
                        title = "Profil Toko & Pajak Default",
                        subtitle = "${settings.storeName} • Pajak ${if (settings.taxEnabled) "${settings.taxPercent.toInt()}%" else "Nonaktif"}",
                        onClick = { showStoreDialog = true },
                        testTag = "menu_store_profile"
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsMenuRow(
                        icon = Icons.Filled.History,
                        title = "Riwayat Mutasi Stok",
                        subtitle = "Log penjualan, restock, koreksi, dan void",
                        onClick = onOpenStockMovements,
                        testTag = "menu_stock_movements"
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsMenuRow(
                        icon = Icons.Filled.RestartAlt,
                        title = "Muat Ulang Data Demo F&B",
                        subtitle = "Isi ulang 14 menu contoh & transaksi 7 hari",
                        onClick = { showResetConfirm = "demo" }
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsMenuRow(
                        icon = Icons.Filled.DeleteSweep,
                        title = "Kosongkan & Mulai Toko Baru",
                        subtitle = "Hapus semua transaksi & produk demo",
                        onClick = { showResetConfirm = "empty" }
                    )
                }
            }
        }

        // Sign Out Button
        item {
            OutlinedButton(
                onClick = onSignOut,
                shape = CircleShape,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("profile_signout_button")
            ) {
                Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(if (isLocalDemo) "Keluar dari Mode Demo" else "Keluar Akun Google")
            }
        }
    }

    if (showStoreDialog) {
        StoreProfileDialog(
            initial = settings,
            onDismiss = { showStoreDialog = false },
            onSave = { updated ->
                onSaveStoreSettings(updated)
                showStoreDialog = false
            }
        )
    }

    if (showActivationDialog) {
        ActivationRequestDialog(
            defaultStore = settings.storeName,
            initialKey = license.licenseKey.orEmpty(),
            onDismiss = { showActivationDialog = false },
            onSubmit = { store, key ->
                onSubmitActivation(store, key)
                showActivationDialog = false
            }
        )
    }

    showResetConfirm?.let { mode ->
        AlertDialog(
            onDismissRequest = { showResetConfirm = null },
            title = {
                Text(if (mode == "demo") "Muat Ulang Data Demo?" else "Kosongkan Semua Data?")
            },
            text = {
                Text(
                    if (mode == "demo") {
                        "Semua produk dan transaksi saat ini akan diganti dengan data contoh Warung/F&B siap demo."
                    } else {
                        "Semua produk demo, mutasi stok, dan riwayat transaksi akan dihapus agar Anda bisa mulai dari nol."
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (mode == "demo") onResetDemoData() else onStartEmptyCatalog()
                        showResetConfirm = null
                    },
                    colors = if (mode == "empty") ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    else ButtonDefaults.buttonColors(),
                    shape = CircleShape
                ) {
                    Text("Lanjutkan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = null }) { Text("Batal") }
            }
        )
    }
}

@Composable
private fun SettingsMenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .let { if (testTag != null) it.testTag(testTag) else it }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
            modifier = Modifier.size(40.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(
            Icons.AutoMirrored.Outlined.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun StoreProfileDialog(
    initial: StoreSettingsEntity,
    onDismiss: () -> Unit,
    onSave: (StoreSettingsEntity) -> Unit
) {
    var name by remember { mutableStateOf(initial.storeName) }
    var address by remember { mutableStateOf(initial.storeAddress) }
    var phone by remember { mutableStateOf(initial.storePhone) }
    var footer by remember { mutableStateOf(initial.receiptFooter) }
    var taxEnabled by remember { mutableStateOf(initial.taxEnabled) }
    var taxText by remember { mutableStateOf(initial.taxPercent.toInt().toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Profil Toko & Struk") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nama Toko") }, singleLine = true)
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Alamat") }, maxLines = 2)
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("No. Telepon") }, singleLine = true)
                OutlinedTextField(value = footer, onValueChange = { footer = it }, label = { Text("Footer Struk") }, maxLines = 2)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Aktifkan Pajak Default", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = taxEnabled, onCheckedChange = { taxEnabled = it })
                }
                if (taxEnabled) {
                    OutlinedTextField(
                        value = taxText,
                        onValueChange = { taxText = it.filter { c -> c.isDigit() } },
                        label = { Text("Tarif Pajak (%)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        initial.copy(
                            storeName = name.trim().ifBlank { initial.storeName },
                            storeAddress = address.trim(),
                            storePhone = phone.trim(),
                            receiptFooter = footer.trim(),
                            taxEnabled = taxEnabled,
                            taxPercent = (taxText.toDoubleOrNull() ?: 10.0).coerceIn(0.0, 30.0)
                        )
                    )
                },
                shape = CircleShape
            ) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

@Composable
private fun ActivationRequestDialog(
    defaultStore: String,
    initialKey: String,
    onDismiss: () -> Unit,
    onSubmit: (String, String) -> Unit
) {
    var store by remember { mutableStateOf(defaultStore) }
    var key by remember { mutableStateOf(initialKey) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Aktivasi Lisensi Penuh") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Masukkan nama usaha dan kode aktivasi dari Naysoft. Admin akan mengaktifkan lisensi permanen Rp 500rb yang terkunci ke perangkat ini.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(value = store, onValueChange = { store = it }, label = { Text("Nama Toko") }, singleLine = true)
                OutlinedTextField(
                    value = key,
                    onValueChange = { key = it.uppercase() },
                    label = { Text("Kode Aktivasi (mis: NAY-500K-XXXX)") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(store, key) },
                enabled = store.isNotBlank(),
                shape = CircleShape
            ) { Text("Kirim Permintaan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrinterSettingsScreen(
    settings: StoreSettingsEntity,
    pairedPrinters: List<PairedPrinterDevice>,
    isPrinting: Boolean,
    onScan: () -> Unit,
    onSelectPrinter: (PairedPrinterDevice) -> Unit,
    onClearPrinter: () -> Unit,
    onSavePaperWidth: (Int) -> Unit,
    onTestPrint: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    var selectedWidth by remember(settings.paperWidthMm) { mutableIntStateOf(settings.paperWidthMm) }

    val btPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { granted ->
        if (granted.values.all { it }) {
            onScan()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Printer Thermal Bluetooth", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("printer_back_button")) {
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
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.BluetoothConnected, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = settings.printerName ?: "Belum ada printer terpilih",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        if (!settings.printerMacAddress.isNullOrBlank()) {
                            Text(
                                text = "MAC: ${settings.printerMacAddress}",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMono),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = onTestPrint,
                                enabled = !isPrinting && !settings.printerMacAddress.isNullOrBlank(),
                                shape = CircleShape,
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Icon(Icons.Outlined.ReceiptLong, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (isPrinting) "Mencetak..." else "Uji Cetak")
                            }
                            if (!settings.printerMacAddress.isNullOrBlank()) {
                                OutlinedButton(
                                    onClick = onClearPrinter,
                                    shape = CircleShape,
                                    modifier = Modifier.height(48.dp)
                                ) { Text("Lepas") }
                            }
                        }
                    }
                }
            }

            item {
                Text("Ukuran Kertas Thermal", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(58 to "58mm (32 kolom)", 80 to "80mm (48 kolom)").forEach { (mm, label) ->
                        val active = selectedWidth == mm
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .clickable {
                                    selectedWidth = mm
                                    onSavePaperWidth(mm)
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (active) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Perangkat Bluetooth Ter-pairing", style = MaterialTheme.typography.titleMedium)
                    Button(
                        onClick = {
                            if (EscPosPrinter.hasBluetoothPermission(context)) {
                                onScan()
                            } else {
                                val perms = EscPosPrinter.requiredPermissions()
                                if (perms.isNotEmpty()) btPermLauncher.launch(perms) else onScan()
                            }
                        },
                        shape = CircleShape,
                        modifier = Modifier.height(48.dp).testTag("scan_printers_button")
                    ) {
                        Text("Pindai")
                    }
                }
            }

            if (pairedPrinters.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Nyalakan printer thermal Anda, lakukan pairing di Pengaturan Bluetooth HP, lalu ketuk Pindai.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(pairedPrinters, key = { it.address }) { dev ->
                    val selected = dev.address == settings.printerMacAddress
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                        border = BorderStroke(
                            if (selected) 1.5.dp else 1.dp,
                            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectPrinter(dev) }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Print, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(dev.name, style = MaterialTheme.typography.titleSmall)
                                Text(dev.address, style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono), color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (selected) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = "Terpilih", tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.windowInsetsPadding(WindowInsets.navigationBars)) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StockMovementsScreen(
    movements: List<StockMovementEntity>,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Riwayat Mutasi Stok", style = MaterialTheme.typography.titleLarge) },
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
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (movements.isEmpty()) {
                item {
                    Text(
                        "Belum ada riwayat mutasi stok.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                items(movements, key = { it.id }) { m ->
                    val type = StockMovementType.safeValueOf(m.type)
                    val positive = m.delta >= 0
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(m.productName, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "${type.label} • ${m.note}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    formatDateTime(m.timestamp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = if (positive) "+${m.delta}" else "${m.delta}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (positive) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error
                                )
                                Text(
                                    text = "Sisa: ${m.stockAfter}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.windowInsetsPadding(WindowInsets.navigationBars)) }
        }
    }
}
