package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.PointOfSale
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.ecosystem.EcosystemDatabase
import com.example.data.ecosystem.KitchenStatus
import com.example.data.ecosystem.LaundryStatus
import com.example.data.ecosystem.TableStatus
import com.example.data.ecosystem.WoStatus
import com.example.data.license.DeviceIdProvider
import com.example.data.license.LicenseGateState
import com.example.data.license.LicenseRecord
import com.example.data.license.LicenseRepository
import com.example.data.license.LicenseStatus
import com.example.data.license.signOutGoogle
import com.example.data.local.CustomerEntity
import com.example.data.local.PosDatabase
import com.example.data.local.PosRepository
import com.example.ui.auth.AdminLicenseManagerScreen
import com.example.ui.auth.AuthWelcomeScreen
import com.example.ui.auth.LicenseBlockedScreen
import com.example.ui.auth.LicenseCheckingScreen
import com.example.ui.auth.LicenseViewModel
import com.example.ui.auth.LocalDemoSession
import com.example.ui.ecosystem.EcoModuleHostScreen
import com.example.ui.ecosystem.EcosystemApp
import com.example.ui.ecosystem.EcosystemHubScreen
import com.example.ui.ecosystem.EcosystemModuleViewModel
import com.example.ui.ecosystem.EcosystemViewModel
import com.example.ui.pos.BusinessSettingsScreen
import com.example.ui.pos.CanvassingScreen
import com.example.ui.pos.CashierAccountsScreen
import com.example.ui.pos.CategoriesManagerScreen
import com.example.ui.pos.CheckoutScreen
import com.example.ui.pos.ConsignmentScreen
import com.example.ui.pos.CustomersAndDebtScreen
import com.example.ui.pos.DashboardMenuScreen
import com.example.ui.pos.ExpensesScreen
import com.example.ui.pos.HistoryAnalyticsScreen
import com.example.ui.pos.HomeKasirScreen
import com.example.ui.pos.ImportExportScreen
import com.example.ui.pos.InventoryScreen
import com.example.ui.pos.LabelPrinterScreen
import com.example.ui.pos.OpenBillsBottomSheet
import com.example.ui.pos.PosViewModel
import com.example.ui.pos.PreOrdersScreen
import com.example.ui.pos.PrinterSettingsScreen
import com.example.ui.pos.ProfileSettingsScreen
import com.example.ui.pos.PromoManagerScreen
import com.example.ui.pos.ReceiptTemplateEditorScreen
import com.example.ui.pos.ShiftManagerScreen
import com.example.ui.pos.ShiftZReportDialog
import com.example.ui.pos.StockMovementsScreen
import com.example.ui.pos.SuppliersAndPurchasesScreen
import com.example.ui.pos.ThermalReceiptDialog
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

enum class MainTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    DASHBOARD("Beranda", Icons.Filled.Home, Icons.Outlined.Home),
    CASHIER("Kasir", Icons.Filled.PointOfSale, Icons.Outlined.PointOfSale),
    INVENTORY("Produk", Icons.Filled.Inventory2, Icons.Outlined.Inventory2),
    REPORTS("Laporan", Icons.Filled.BarChart, Icons.Outlined.BarChart)
}

enum class SubRoute {
    NONE,
    CHECKOUT,
    PRINTER_SETTINGS,
    TEMPLATE_EDITOR,
    SHIFT_MANAGER,
    EXPENSES,
    CUSTOMERS_DEBT,
    CASHIERS,
    STOCK_MOVEMENTS,
    ADMIN_LICENSES,
    CATEGORIES,
    PROMOS,
    LABELS,
    IMPORT_EXPORT,
    SUPPLIERS,
    PRE_ORDERS,
    CONSIGNMENT,
    CANVAS,
    BUSINESS_SETTINGS,
    PROFILE
}

@Composable
fun NaysoftAppRoot() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var localDemoSession by remember { mutableStateOf<LocalDemoSession?>(null) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
            if (auth.currentUser != null) {
                localDemoSession = null
            }
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    when {
        user != null -> {
            val uid = user.uid
            key(uid) { AuthenticatedPosShell(uid = uid) }
        }
        localDemoSession != null -> {
            val session = localDemoSession!!
            key("demo_${session.role.name}_${session.displayName}") {
                LocalDemoPosShell(session = session, onExitDemo = { localDemoSession = null })
            }
        }
        else -> {
            AuthWelcomeScreen(
                onAuthSuccess = { currentUser = Firebase.auth.currentUser },
                onEnterLocalDemo = { session -> localDemoSession = session }
            )
        }
    }
}

@Composable
private fun LocalDemoPosShell(
    session: LocalDemoSession,
    onExitDemo: () -> Unit
) {
    val context = LocalContext.current
    val posViewModel: PosViewModel = viewModel(
        key = "pos_demo_${session.role.name}",
        factory = viewModelFactory {
            initializer {
                val db = PosDatabase.getInstance(context.applicationContext)
                PosViewModel(PosRepository(db.posDao()))
            }
        }
    )

    val deviceId = remember(context) { DeviceIdProvider.getDeviceIdHash(context.applicationContext) }
    val demoLicense = remember(session, deviceId) {
        LicenseRecord(
            id = "demo_local",
            userId = "demo_local",
            email = session.emailLabel,
            displayName = session.displayName,
            storeName = "Warung Naysoft Demo",
            boundDeviceId = deviceId,
            deviceName = DeviceIdProvider.getDeviceName(),
            licenseKey = "DEMO-OFFLINE",
            status = LicenseStatus.TRIAL.value,
            plan = "MODE DEMO LOKAL"
        )
    }

    var localMsg by remember { mutableStateOf<String?>(null) }

    NaysoftMainContent(
        license = demoLicense,
        offlineMode = true,
        lastVerifiedMillis = 0L,
        isAdmin = false,
        isRefreshingLicense = false,
        licenseMsg = localMsg,
        adminLicenses = emptyList(),
        posViewModel = posViewModel,
        onRefreshLicense = { localMsg = "Mode Demo Offline aktif. Login Google untuk aktivasi lisensi online." },
        onSubmitActivation = { _, _ -> localMsg = "Aktivasi lisensi resmi membutuhkan login akun Google." },
        onAdminUpdateStatus = { _, _, _ -> },
        onAdminResetDevice = {},
        onClearLicenseMsg = { localMsg = null },
        onSignOut = onExitDemo,
        isLocalDemo = true
    )
}

@Composable
private fun AuthenticatedPosShell(uid: String) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val licenseViewModel: LicenseViewModel = viewModel(
        key = "license_$uid",
        factory = viewModelFactory {
            initializer { LicenseViewModel(uid, LicenseRepository(context.applicationContext)) }
        }
    )

    val posViewModel: PosViewModel = viewModel(
        key = "pos_$uid",
        factory = viewModelFactory {
            initializer {
                val db = PosDatabase.getInstance(context.applicationContext)
                PosViewModel(PosRepository(db.posDao()))
            }
        }
    )

    val gateState by licenseViewModel.gateState.collectAsStateWithLifecycle()
    val isAdmin by licenseViewModel.isAdmin.collectAsStateWithLifecycle()
    val isRefreshingLicense by licenseViewModel.isRefreshing.collectAsStateWithLifecycle()
    val licenseMsg by licenseViewModel.actionMessage.collectAsStateWithLifecycle()
    val adminLicenses by licenseViewModel.adminLicenses.collectAsStateWithLifecycle()

    val doSignOut: () -> Unit = {
        licenseViewModel.clearLocalCacheOnSignOut()
        signOutGoogle(credentialManager, scope)
    }

    when (val state = gateState) {
        LicenseGateState.Checking -> LicenseCheckingScreen()
        is LicenseGateState.Revoked -> LicenseBlockedScreen(
            title = "Lisensi Dinonaktifkan",
            description = "Akses Naysoft Kasir untuk akun ${state.record.email} telah dicabut oleh admin.",
            isDeviceMismatch = false,
            deviceId = licenseViewModel.currentDeviceId,
            boundDeviceId = state.record.boundDeviceId,
            adminNote = state.record.adminNote,
            onRefresh = licenseViewModel::refreshLicense,
            onSignOut = doSignOut
        )
        is LicenseGateState.DeviceMismatch -> LicenseBlockedScreen(
            title = "Akun Terdaftar di Perangkat Lain",
            description = "Lisensi hanya berlaku untuk 1 perangkat terdaftar. Hubungi admin Naysoft untuk reset perangkat.",
            isDeviceMismatch = true,
            deviceId = state.currentDeviceId,
            boundDeviceId = state.record.boundDeviceId,
            adminNote = state.record.adminNote,
            onRefresh = licenseViewModel::refreshLicense,
            onSignOut = doSignOut
        )
        is LicenseGateState.Error -> LicenseBlockedScreen(
            title = "Verifikasi Lisensi Diperlukan",
            description = "${state.message}\nPastikan internet aktif untuk aktivasi pertama kali.",
            isDeviceMismatch = false,
            deviceId = licenseViewModel.currentDeviceId,
            boundDeviceId = null,
            adminNote = null,
            onRefresh = licenseViewModel::refreshLicense,
            onSignOut = doSignOut
        )
        is LicenseGateState.Allowed -> {
            NaysoftMainContent(
                license = state.record,
                offlineMode = state.offlineMode,
                lastVerifiedMillis = licenseViewModel.getLastVerifiedMillis(),
                isAdmin = isAdmin,
                isRefreshingLicense = isRefreshingLicense,
                licenseMsg = licenseMsg,
                adminLicenses = adminLicenses,
                posViewModel = posViewModel,
                onRefreshLicense = licenseViewModel::refreshLicense,
                onSubmitActivation = licenseViewModel::submitActivationRequest,
                onAdminUpdateStatus = licenseViewModel::adminUpdateStatus,
                onAdminResetDevice = licenseViewModel::adminResetDeviceToCurrent,
                onClearLicenseMsg = licenseViewModel::clearMessage,
                onSignOut = doSignOut
            )
        }
    }
}

@Composable
private fun NaysoftMainContent(
    license: LicenseRecord,
    offlineMode: Boolean,
    lastVerifiedMillis: Long,
    isAdmin: Boolean,
    isRefreshingLicense: Boolean,
    licenseMsg: String?,
    adminLicenses: List<LicenseRecord>,
    posViewModel: PosViewModel,
    onRefreshLicense: () -> Unit,
    onSubmitActivation: (String, String) -> Unit,
    onAdminUpdateStatus: (String, LicenseStatus, String) -> Unit,
    onAdminResetDevice: (String) -> Unit,
    onClearLicenseMsg: () -> Unit,
    onSignOut: () -> Unit,
    isLocalDemo: Boolean = false
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    var activeApp by remember { mutableStateOf(EcosystemApp.HUB) }
    var currentTab by remember { mutableStateOf(MainTab.DASHBOARD) }
    var subRoute by remember { mutableStateOf(SubRoute.NONE) }
    var profileReturnApp by remember { mutableStateOf<EcosystemApp?>(null) }
    var receiptIsJustPaid by remember { mutableStateOf(false) }
    var showOpenBillsSheet by remember { mutableStateOf(false) }
    var prefillSkuForInventory by remember { mutableStateOf<String?>(null) }
    var inventoryInitialFilter by remember { mutableStateOf<String?>(null) }

    val ecoViewModel: EcosystemViewModel = viewModel(
        key = "ecosystem_${if (isLocalDemo) "demo" else license.userId}",
        factory = viewModelFactory {
            initializer {
                val ecoDb = EcosystemDatabase.getInstance(context.applicationContext)
                EcosystemViewModel(ecoDb.dao())
            }
        }
    )
    val ecoModuleViewModel: EcosystemModuleViewModel = viewModel(
        key = "ecosystem_mod_${if (isLocalDemo) "demo" else license.userId}",
        factory = viewModelFactory {
            initializer {
                val ecoDb = EcosystemDatabase.getInstance(context.applicationContext)
                EcosystemModuleViewModel(ecoDb.moduleDao())
            }
        }
    )

    val ecoTables by ecoViewModel.tables.collectAsStateWithLifecycle()
    val ecoKitchen by ecoViewModel.kitchenOrders.collectAsStateWithLifecycle()
    val ecoWorkshops by ecoViewModel.workshopOrders.collectAsStateWithLifecycle()
    val ecoLaundry by ecoViewModel.laundryOrders.collectAsStateWithLifecycle()
    val ecoCareStaff by ecoViewModel.careStaff.collectAsStateWithLifecycle()
    val ecoCareBookings by ecoViewModel.careBookings.collectAsStateWithLifecycle()
    val ecoCellWallets by ecoViewModel.cellWallets.collectAsStateWithLifecycle()
    val ecoCellMembers by ecoViewModel.cellMembers.collectAsStateWithLifecycle()
    val ecoCellTx by ecoViewModel.cellTransactions.collectAsStateWithLifecycle()
    val ecoCraftMaterials by ecoViewModel.craftMaterials.collectAsStateWithLifecycle()
    val ecoCraftRecipes by ecoViewModel.craftRecipes.collectAsStateWithLifecycle()
    val ecoCraftIngredients by ecoViewModel.craftIngredients.collectAsStateWithLifecycle()
    val ecoCraftOrders by ecoViewModel.craftOrders.collectAsStateWithLifecycle()
    val ecoRentUnits by ecoViewModel.rentUnits.collectAsStateWithLifecycle()
    val ecoRentBookings by ecoViewModel.rentBookings.collectAsStateWithLifecycle()
    val ecoMessage by ecoViewModel.message.collectAsStateWithLifecycle()
    val ecoModMessage by ecoModuleViewModel.message.collectAsStateWithLifecycle()

    val activeCashierName = license.displayName?.takeIf { it.isNotBlank() } ?: "Kasir"

    val categories by posViewModel.categories.collectAsStateWithLifecycle()
    val products by posViewModel.products.collectAsStateWithLifecycle()
    val variants by posViewModel.variants.collectAsStateWithLifecycle()
    val bundleComponents by posViewModel.bundleComponents.collectAsStateWithLifecycle()
    val priceTiers by posViewModel.priceTiers.collectAsStateWithLifecycle()
    val priceHistory by posViewModel.priceHistory.collectAsStateWithLifecycle()
    val promoRules by posViewModel.promoRules.collectAsStateWithLifecycle()
    val customers by posViewModel.customers.collectAsStateWithLifecycle()
    val suppliers by posViewModel.suppliers.collectAsStateWithLifecycle()
    val supplierPurchases by posViewModel.supplierPurchases.collectAsStateWithLifecycle()
    val preOrders by posViewModel.preOrders.collectAsStateWithLifecycle()
    val consignments by posViewModel.consignments.collectAsStateWithLifecycle()
    val canvasSessions by posViewModel.canvasSessions.collectAsStateWithLifecycle()
    val cashiers by posViewModel.cashiers.collectAsStateWithLifecycle()
    val transactions by posViewModel.transactions.collectAsStateWithLifecycle()
    val openBills by posViewModel.openBills.collectAsStateWithLifecycle()
    val shifts by posViewModel.shifts.collectAsStateWithLifecycle()
    val activeShift by posViewModel.activeShift.collectAsStateWithLifecycle()
    val activeShiftPreview by posViewModel.activeShiftPreview.collectAsStateWithLifecycle()
    val lastClosedShiftReport by posViewModel.lastClosedShiftReport.collectAsStateWithLifecycle()
    val expenses by posViewModel.expenses.collectAsStateWithLifecycle()
    val movements by posViewModel.stockMovements.collectAsStateWithLifecycle()
    val settings by posViewModel.storeSettings.collectAsStateWithLifecycle()
    val todaySummary by posViewModel.todaySummary.collectAsStateWithLifecycle()
    val analyticsSummary by posViewModel.analyticsSummary.collectAsStateWithLifecycle()
    val selectedPeriod by posViewModel.selectedPeriod.collectAsStateWithLifecycle()
    val checkoutState by posViewModel.checkoutState.collectAsStateWithLifecycle()
    val activeReceipt by posViewModel.activeReceipt.collectAsStateWithLifecycle()
    val unknownBarcode by posViewModel.unknownScannedBarcode.collectAsStateWithLifecycle()
    val posMessage by posViewModel.snackbarMessage.collectAsStateWithLifecycle()
    val pairedPrinters by posViewModel.pairedPrinters.collectAsStateWithLifecycle()
    val isPrinting by posViewModel.isPrinting.collectAsStateWithLifecycle()
    val lowStockCount by posViewModel.lowStockCount.collectAsStateWithLifecycle()
    val nearExpiryCount by posViewModel.nearExpiryCount.collectAsStateWithLifecycle()
    val waitingPreOrdersCount by posViewModel.waitingPreOrdersCount.collectAsStateWithLifecycle()

    LaunchedEffect(posMessage) {
        val msg = posMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        posViewModel.clearMessage()
    }
    LaunchedEffect(ecoMessage) {
        val msg = ecoMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        ecoViewModel.clearMessage()
    }
    LaunchedEffect(ecoModMessage) {
        val msg = ecoModMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        ecoModuleViewModel.clearMessage()
    }
    LaunchedEffect(licenseMsg) {
        val msg = licenseMsg ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        onClearLicenseMsg()
    }

    Box(modifier = Modifier.fillMaxSize()) {
    AnimatedContent(
        targetState = activeApp,
        transitionSpec = {
            fadeIn(tween(240)) togetherWith fadeOut(tween(180))
        },
        label = "ecosystem_app_switch"
    ) { currentApp ->
    when (currentApp) {
        EcosystemApp.HUB -> EcosystemHubScreen(
            storeName = settings.storeName,
            isLocalDemo = isLocalDemo,
            kasirRevenueToday = todaySummary.grossRevenue,
            kasirTxCount = todaySummary.txCount,
            fnbActiveTables = ecoTables.count { it.status != TableStatus.EMPTY.name },
            fnbTotalTables = ecoTables.size,
            fnbKitchenActive = ecoKitchen.count { it.status != KitchenStatus.SERVED.name },
            bengkelActiveWo = ecoWorkshops.count { it.status != WoStatus.PAID.name },
            laundryActiveCount = ecoLaundry.count { it.status != LaundryStatus.DONE.name },
            laundryReadyCount = ecoLaundry.count { it.status == LaundryStatus.READY.name },
            careActiveBookings = ecoCareBookings.count { it.status != "DONE" },
            careTodayCommission = ecoCareBookings.filter { it.status == "DONE" }.sumOf { it.commissionAmount },
            cellTotalBalance = ecoCellWallets.sumOf { it.balance },
            craftLowMaterialCount = ecoCraftMaterials.count { it.stockQty <= it.minStock },
            craftRecipeCount = ecoCraftRecipes.size,
            rentActiveCount = ecoRentBookings.count { it.status == "ACTIVE" },
            rentAvailableCount = ecoRentUnits.count { it.status == "AVAILABLE" },
            onSelectApp = { app ->
                activeApp = app
                if (app == EcosystemApp.KASIR) {
                    subRoute = SubRoute.NONE
                }
            },
            onOpenProfile = {
                profileReturnApp = EcosystemApp.HUB
                activeApp = EcosystemApp.KASIR
                subRoute = SubRoute.PROFILE
            }
        )
        EcosystemApp.FNB,
        EcosystemApp.BENGKEL,
        EcosystemApp.LAUNDRY,
        EcosystemApp.CARE,
        EcosystemApp.CELL,
        EcosystemApp.CRAFT,
        EcosystemApp.RENT -> EcoModuleHostScreen(
            moduleCode = currentApp.name,
            ecoViewModel = ecoViewModel,
            moduleViewModel = ecoModuleViewModel,
            printerMacAddress = settings.printerMacAddress,
            paperWidthMm = settings.paperWidthMm,
            onOpenAccountProfile = {
                profileReturnApp = currentApp
                activeApp = EcosystemApp.KASIR
                subRoute = SubRoute.PROFILE
            },
            onBackToHub = { activeApp = EcosystemApp.HUB }
        )
        EcosystemApp.KASIR -> {
    AnimatedContent(
        targetState = subRoute,
        transitionSpec = {
            if (targetState != SubRoute.NONE && initialState == SubRoute.NONE) {
                (slideInHorizontally(tween(260)) { it / 4 } + fadeIn(tween(220))) togetherWith
                    (fadeOut(tween(180)))
            } else if (targetState == SubRoute.NONE && initialState != SubRoute.NONE) {
                fadeIn(tween(220)) togetherWith
                    (slideOutHorizontally(tween(240)) { it / 4 } + fadeOut(tween(180)))
            } else {
                fadeIn(tween(200)) togetherWith fadeOut(tween(160))
            }
        },
        label = "sub_route_transition"
    ) { activeRoute ->
    when (activeRoute) {
        SubRoute.CHECKOUT -> CheckoutScreen(
            state = checkoutState,
            settings = settings,
            customers = customers,
            onAddOrIncrement = { p, d, v -> posViewModel.addOrIncrement(p, d, variant = v) },
            onRemoveCartKey = posViewModel::removeCartItemByKey,
            onAddRedeemPromo = posViewModel::addRedeemPromoToCart,
            onDiscountModeChange = posViewModel::updateDiscountMode,
            onDiscountInputChange = posViewModel::updateDiscountInput,
            onToggleTax = posViewModel::toggleTax,
            onSelectPaymentMethod = posViewModel::selectPaymentMethod,
            onCashInputChange = posViewModel::updateCashInput,
            onSetExactCash = posViewModel::setExactCash,
            onOrderNoteChange = posViewModel::updateOrderNote,
            onSelectCustomer = posViewModel::selectCustomer,
            onTableLabelChange = posViewModel::updateTableLabel,
            onQuickAddCustomer = { name, phone ->
                val newC = CustomerEntity(name = name, phone = phone)
                posViewModel.saveCustomer(newC)
                posViewModel.selectCustomer(newC)
            },
            onSaveOpenBill = { label, note ->
                posViewModel.saveAsOpenBill(label, note) { subRoute = SubRoute.NONE }
            },
            onCancelEdit = { posViewModel.cancelEditTransaction(); subRoute = SubRoute.NONE },
            onClearCart = posViewModel::clearCart,
            onPay = {
                posViewModel.commitCheckout(activeCashierName) {
                    receiptIsJustPaid = true
                    subRoute = SubRoute.NONE
                }
            },
            onBack = { subRoute = SubRoute.NONE }
        )
        SubRoute.PRINTER_SETTINGS -> PrinterSettingsScreen(
            settings = settings,
            pairedPrinters = pairedPrinters,
            isPrinting = isPrinting,
            onScan = { posViewModel.scanPairedPrinters(context) },
            onSelectPrinter = posViewModel::selectPrinter,
            onClearPrinter = posViewModel::clearPrinter,
            onSavePaperWidth = { mm -> posViewModel.saveStoreSettings(settings.copy(paperWidthMm = mm)) },
            onTestPrint = { posViewModel.testPrint(context) },
            onBack = { subRoute = SubRoute.NONE }
        )
        SubRoute.TEMPLATE_EDITOR -> ReceiptTemplateEditorScreen(
            initialSettings = settings,
            sampleTransaction = transactions.firstOrNull(),
            onSave = posViewModel::saveStoreSettings,
            onBack = { subRoute = SubRoute.NONE }
        )
        SubRoute.SHIFT_MANAGER -> ShiftManagerScreen(
            activeCashierName = activeCashierName,
            activeShift = activeShift,
            shiftPreview = activeShiftPreview,
            shiftHistory = shifts,
            onOpenShift = posViewModel::openShift,
            onCloseShift = posViewModel::closeShift,
            onShowReport = posViewModel::showShiftReport,
            onBack = { subRoute = SubRoute.NONE }
        )
        SubRoute.EXPENSES -> ExpensesScreen(
            expenses = expenses,
            onSaveExpense = posViewModel::saveExpense,
            onDeleteExpense = posViewModel::deleteExpense,
            onBack = { subRoute = SubRoute.NONE }
        )
        SubRoute.CUSTOMERS_DEBT -> CustomersAndDebtScreen(
            storeName = settings.storeName,
            customers = customers,
            transactions = transactions,
            onSaveCustomer = posViewModel::saveCustomer,
            onDeleteCustomer = posViewModel::deleteCustomer,
            onRecordDebtPayment = posViewModel::recordDebtPayment,
            onOpenReceipt = { tx -> receiptIsJustPaid = false; posViewModel.openReceipt(tx) },
            onBack = { subRoute = SubRoute.NONE }
        )
        SubRoute.CASHIERS -> CashierAccountsScreen(
            cashiers = cashiers,
            onSaveCashier = posViewModel::saveCashier,
            onDeleteCashier = posViewModel::deleteCashier,
            onBack = { subRoute = SubRoute.NONE }
        )
        SubRoute.STOCK_MOVEMENTS -> StockMovementsScreen(
            movements = movements,
            onBack = { subRoute = SubRoute.NONE }
        )
        SubRoute.ADMIN_LICENSES -> AdminLicenseManagerScreen(
            licenses = adminLicenses,
            onUpdateStatus = onAdminUpdateStatus,
            onResetDevice = onAdminResetDevice,
            onBack = { subRoute = SubRoute.NONE }
        )
        SubRoute.CATEGORIES -> CategoriesManagerScreen(
            categories = categories,
            products = products,
            onSaveCategory = posViewModel::saveCategory,
            onDeleteCategory = posViewModel::deleteCategory,
            onBack = { subRoute = SubRoute.NONE }
        )
        SubRoute.PROMOS -> PromoManagerScreen(
            promoRules = promoRules,
            products = products,
            categories = categories,
            onSavePromo = posViewModel::savePromoRule,
            onDeletePromo = posViewModel::deletePromoRule,
            onBack = { subRoute = SubRoute.NONE }
        )
        SubRoute.LABELS -> LabelPrinterScreen(
            settings = settings,
            products = products,
            variants = variants,
            isPrinting = isPrinting,
            onPrintLabel = { prod, variant, showStore, showWholesale, showBarcode, copies ->
                posViewModel.printBarcodeLabel(context, prod, variant, showStore, showWholesale, showBarcode, copies)
            },
            onOpenPrinterSettings = { subRoute = SubRoute.PRINTER_SETTINGS },
            onBack = { subRoute = SubRoute.NONE }
        )
        SubRoute.IMPORT_EXPORT -> ImportExportScreen(
            products = products,
            categories = categories,
            onImportRows = { rows, done -> posViewModel.importProducts(rows, done) },
            onPostMessage = posViewModel::postMessage,
            onBack = { subRoute = SubRoute.NONE }
        )
        SubRoute.SUPPLIERS -> SuppliersAndPurchasesScreen(
            suppliers = suppliers,
            purchases = supplierPurchases,
            products = products,
            onSaveSupplier = posViewModel::saveSupplier,
            onDeleteSupplier = posViewModel::deleteSupplier,
            onRecordPurchase = posViewModel::recordSupplierPurchase,
            onMarkPaid = posViewModel::markSupplierPurchasePaid,
            onBack = { subRoute = SubRoute.NONE }
        )
        SubRoute.PRE_ORDERS -> PreOrdersScreen(
            storeName = settings.storeName,
            preOrders = preOrders,
            products = products,
            customers = customers,
            onSavePreOrder = posViewModel::savePreOrder,
            onUpdateStatus = posViewModel::updatePreOrderStatus,
            onConvertToCart = { po ->
                posViewModel.convertPreOrderToCart(po)
                subRoute = SubRoute.CHECKOUT
            },
            onDeletePreOrder = posViewModel::deletePreOrder,
            onBack = { subRoute = SubRoute.NONE }
        )
        SubRoute.CONSIGNMENT -> ConsignmentScreen(
            storeName = settings.storeName,
            consignments = consignments,
            products = products,
            onSaveConsignment = posViewModel::saveConsignment,
            onUpdateProgress = posViewModel::updateConsignmentProgress,
            onSettle = posViewModel::settleConsignment,
            onDelete = posViewModel::deleteConsignment,
            onBack = { subRoute = SubRoute.NONE }
        )
        SubRoute.CANVAS -> CanvassingScreen(
            sessions = canvasSessions,
            products = products,
            onStartSession = posViewModel::startCanvasSession,
            onCloseSession = posViewModel::closeCanvasSession,
            onBack = { subRoute = SubRoute.NONE }
        )
        SubRoute.BUSINESS_SETTINGS -> BusinessSettingsScreen(
            settings = settings,
            onUpdateBusinessMode = posViewModel::updateBusinessMode,
            onTogglePaymentMethod = posViewModel::togglePaymentMethodEnabled,
            onSaveSettings = posViewModel::saveStoreSettings,
            onOpenPrinterSettings = { subRoute = SubRoute.PRINTER_SETTINGS },
            onOpenTemplateEditor = { subRoute = SubRoute.TEMPLATE_EDITOR },
            onOpenLabelPrinter = { subRoute = SubRoute.LABELS },
            onBack = { subRoute = SubRoute.NONE }
        )
        SubRoute.PROFILE -> Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing
        ) { p ->
            Box(modifier = Modifier.fillMaxSize().padding(p)) {
                ProfileSettingsScreen(
                    license = license,
                    offlineMode = offlineMode,
                    lastVerifiedMillis = lastVerifiedMillis,
                    isAdmin = isAdmin,
                    isRefreshingLicense = isRefreshingLicense,
                    settings = settings,
                    onRefreshLicense = onRefreshLicense,
                    onSubmitActivation = onSubmitActivation,
                    onOpenAdminPanel = { subRoute = SubRoute.ADMIN_LICENSES },
                    onOpenPrinterSettings = { subRoute = SubRoute.PRINTER_SETTINGS },
                    onOpenTemplateEditor = { subRoute = SubRoute.TEMPLATE_EDITOR },
                    onOpenShiftManager = { subRoute = SubRoute.SHIFT_MANAGER },
                    onOpenExpenses = { subRoute = SubRoute.EXPENSES },
                    onOpenCustomersDebt = { subRoute = SubRoute.CUSTOMERS_DEBT },
                    onOpenCashiers = { subRoute = SubRoute.CASHIERS },
                    onOpenStockMovements = { subRoute = SubRoute.STOCK_MOVEMENTS },
                    onOpenBusinessSettings = { subRoute = SubRoute.BUSINESS_SETTINGS },
                    onSaveStoreSettings = posViewModel::saveStoreSettings,
                    onResetDemoData = posViewModel::resetDemoData,
                    onStartEmptyCatalog = posViewModel::startEmptyCatalog,
                    onSignOut = onSignOut,
                    isLocalDemo = isLocalDemo,
                    onBack = {
                        subRoute = SubRoute.NONE
                        val backTarget = profileReturnApp
                        if (backTarget != null) {
                            profileReturnApp = null
                            activeApp = backTarget
                        }
                    }
                )
            }
        }
        SubRoute.NONE -> {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isExpanded = maxWidth >= 840.dp
                val useRail = maxWidth >= 600.dp

                Scaffold(
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        if (!useRail) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                                tonalElevation = 0.dp,
                                windowInsets = WindowInsets.navigationBars
                            ) {
                                MainTab.entries.forEach { tab ->
                                    val selected = currentTab == tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { currentTab = tab },
                                        icon = {
                                            if (tab == MainTab.CASHIER && checkoutState.totalItems > 0) {
                                                BadgedBox(badge = { Badge { Text("${checkoutState.totalItems}") } }) {
                                                    Icon(
                                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                        contentDescription = tab.label
                                                    )
                                                }
                                            } else {
                                                Icon(
                                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                    contentDescription = tab.label
                                                )
                                            }
                                        },
                                        label = { Text(tab.label) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                        ),
                                        modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                                    )
                                }
                            }
                        }
                    },
                    containerColor = MaterialTheme.colorScheme.background,
                    contentWindowInsets = WindowInsets.safeDrawing
                ) { padding ->
                    Row(modifier = Modifier.fillMaxSize().padding(padding)) {
                        if (useRail) {
                            NavigationRail(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                            ) {
                                Spacer(Modifier.height(12.dp))
                                MainTab.entries.forEach { tab ->
                                    val selected = currentTab == tab
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { currentTab = tab },
                                        icon = {
                                            if (tab == MainTab.CASHIER && checkoutState.totalItems > 0) {
                                                BadgedBox(badge = { Badge { Text("${checkoutState.totalItems}") } }) {
                                                    Icon(
                                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                        contentDescription = tab.label
                                                    )
                                                }
                                            } else {
                                                Icon(
                                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                    contentDescription = tab.label
                                                )
                                            }
                                        },
                                        label = { Text(tab.label) }
                                    )
                                }
                            }
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            AnimatedContent(
                                targetState = currentTab,
                                transitionSpec = {
                                    fadeIn(tween(220)) togetherWith fadeOut(tween(160))
                                },
                                label = "main_tab_transition"
                            ) { tab ->
                            when (tab) {
                                MainTab.DASHBOARD -> DashboardMenuScreen(
                                    settings = settings,
                                    todaySummary = todaySummary,
                                    activeShift = activeShift,
                                    openBillsCount = openBills.size,
                                    lowStockCount = lowStockCount,
                                    nearExpiryCount = nearExpiryCount,
                                    waitingPreOrdersCount = waitingPreOrdersCount,
                                    activePromosCount = promoRules.count { it.active },
                                    isLocalDemo = isLocalDemo,
                                    onOpenKasir = { currentTab = MainTab.CASHIER },
                                    onOpenInventory = { currentTab = MainTab.INVENTORY },
                                    onOpenReports = { currentTab = MainTab.REPORTS },
                                    onOpenBillsSheet = { showOpenBillsSheet = true },
                                    onOpenShiftManager = { subRoute = SubRoute.SHIFT_MANAGER },
                                    onOpenPreOrders = { subRoute = SubRoute.PRE_ORDERS },
                                    onOpenCategories = { subRoute = SubRoute.CATEGORIES },
                                    onOpenPromos = { subRoute = SubRoute.PROMOS },
                                    onOpenLabels = { subRoute = SubRoute.LABELS },
                                    onOpenImportExport = { subRoute = SubRoute.IMPORT_EXPORT },
                                    onOpenSuppliers = { subRoute = SubRoute.SUPPLIERS },
                                    onOpenConsignment = { subRoute = SubRoute.CONSIGNMENT },
                                    onOpenCanvas = { subRoute = SubRoute.CANVAS },
                                    onOpenCustomersDebt = { subRoute = SubRoute.CUSTOMERS_DEBT },
                                    onOpenExpenses = { subRoute = SubRoute.EXPENSES },
                                    onOpenBusinessSettings = { subRoute = SubRoute.BUSINESS_SETTINGS },
                                    onOpenPrinterSettings = { subRoute = SubRoute.PRINTER_SETTINGS },
                                    onOpenTemplateEditor = { subRoute = SubRoute.TEMPLATE_EDITOR },
                                    onOpenCashiers = { subRoute = SubRoute.CASHIERS },
                                    onOpenStockMovements = { subRoute = SubRoute.STOCK_MOVEMENTS },
                                    onOpenProfile = { subRoute = SubRoute.PROFILE },
                                    onOpenEcosystemHub = { activeApp = EcosystemApp.HUB },
                                    onOpenInventoryFiltered = { filterName ->
                                        inventoryInitialFilter = filterName
                                        currentTab = MainTab.INVENTORY
                                    },
                                    lossProductCount = products.count { it.costPrice > 0L && it.sellPrice < it.costPrice }
                                )
                                MainTab.CASHIER -> HomeKasirScreen(
                                    settings = settings,
                                    licenseStatus = license.parsedStatus(),
                                    offlineMode = offlineMode,
                                    categories = categories,
                                    products = products,
                                    variants = variants,
                                    priceTiers = priceTiers,
                                    todaySummary = todaySummary,
                                    checkoutState = checkoutState,
                                    openBillsCount = openBills.size,
                                    activeShift = activeShift,
                                    isExpandedWidth = isExpanded,
                                    onAddOrIncrement = { p, d, v -> posViewModel.addOrIncrement(p, d, variant = v) },
                                    onSetQtyAndNote = { p, q, n, v -> posViewModel.setCartItemQtyAndNote(p, q, n, variant = v) },
                                    onTogglePricingMode = posViewModel::togglePricingMode,
                                    onBarcodeScanned = posViewModel::handleBarcodeScanned,
                                    onOpenBillsSheet = { showOpenBillsSheet = true },
                                    onOpenShiftScreen = { subRoute = SubRoute.SHIFT_MANAGER },
                                    onCancelEdit = posViewModel::cancelEditTransaction,
                                    onOpenCheckout = { subRoute = SubRoute.CHECKOUT },
                                    onOpenAnalytics = { currentTab = MainTab.REPORTS },
                                    onOpenPrinterSettings = { subRoute = SubRoute.PRINTER_SETTINGS },
                                    onClearCart = posViewModel::clearCart
                                )
                                MainTab.INVENTORY -> InventoryScreen(
                                    categories = categories,
                                    products = products,
                                    variants = variants,
                                    bundleComponents = bundleComponents,
                                    priceTiers = priceTiers,
                                    priceHistory = priceHistory,
                                    prefillSkuForCreate = prefillSkuForInventory,
                                    onConsumePrefillSku = { prefillSkuForInventory = null },
                                    initialFilterName = inventoryInitialFilter,
                                    onConsumeInitialFilter = { inventoryInitialFilter = null },
                                    onSaveProductFull = posViewModel::saveProductFull,
                                    onDeleteProduct = posViewModel::deleteProduct,
                                    onAdjustStock = posViewModel::adjustStock,
                                    onAddCategory = posViewModel::addCategory,
                                    onOpenImportExport = { subRoute = SubRoute.IMPORT_EXPORT }
                                )
                                MainTab.REPORTS -> HistoryAnalyticsScreen(
                                    settings = settings,
                                    transactions = transactions,
                                    analytics = analyticsSummary,
                                    selectedPeriod = selectedPeriod,
                                    onSelectPeriod = posViewModel::selectAnalyticsPeriod,
                                    onOpenReceipt = { tx -> receiptIsJustPaid = false; posViewModel.openReceipt(tx) }
                                )
                            }
                            }
                        }
                    }
                }
            }
        }
    }
    }
    }
    }
    }
    if (activeApp != EcosystemApp.KASIR) {
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(androidx.compose.ui.Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(bottom = 16.dp)
        )
    }
    }

    if (showOpenBillsSheet) {
        OpenBillsBottomSheet(
            bills = openBills,
            onLoadBill = { bill ->
                posViewModel.loadOpenBillToCart(bill)
                showOpenBillsSheet = false
                subRoute = SubRoute.CHECKOUT
            },
            onPrintBill = { bill -> posViewModel.printOpenBill(context, bill) },
            onDeleteBill = posViewModel::deleteOpenBill,
            onDismiss = { showOpenBillsSheet = false }
        )
    }

    unknownBarcode?.let { code ->
        AlertDialog(
            onDismissRequest = posViewModel::clearUnknownBarcode,
            title = { Text("Barcode Belum Terdaftar") },
            text = { Text("Kode \"$code\" tidak ditemukan di katalog produk. Ingin langsung menambahkan produk baru?") },
            confirmButton = {
                Button(onClick = {
                    prefillSkuForInventory = code
                    posViewModel.clearUnknownBarcode()
                    currentTab = MainTab.INVENTORY
                    subRoute = SubRoute.NONE
                }) { Text("Tambah Produk") }
            },
            dismissButton = { TextButton(onClick = posViewModel::clearUnknownBarcode) { Text("Tutup") } }
        )
    }

    lastClosedShiftReport?.let { shift ->
        ShiftZReportDialog(
            shift = shift,
            settings = settings,
            isPrinting = isPrinting,
            onPrint = { posViewModel.printShiftReport(context, shift) },
            onDismiss = posViewModel::dismissShiftReport
        )
    }

    activeReceipt?.let { tx ->
        ThermalReceiptDialog(
            transaction = tx,
            settings = settings,
            isPrinting = isPrinting,
            showSuccessBanner = receiptIsJustPaid,
            onPrint = { posViewModel.printReceipt(context, tx) },
            onEdit = {
                receiptIsJustPaid = false
                posViewModel.startEditTransaction(tx)
                subRoute = SubRoute.CHECKOUT
            },
            onVoid = if (receiptIsJustPaid) null else { reason -> posViewModel.voidTransaction(tx.transaction.id, reason) },
            onDismiss = {
                receiptIsJustPaid = false
                posViewModel.closeReceipt()
            }
        )
    }
}
