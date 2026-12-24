package com.example.ui.ecosystem

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.ecosystem.CellRepairStatus
import com.example.data.ecosystem.KitchenStatus
import com.example.data.ecosystem.LaundryStatus
import com.example.data.ecosystem.TableStatus
import com.example.data.ecosystem.WoStatus
import kotlinx.coroutines.delay
import java.util.Calendar

@Composable
fun EcoModuleHostScreen(
    moduleCode: String,
    ecoViewModel: EcosystemViewModel,
    moduleViewModel: EcosystemModuleViewModel,
    printerMacAddress: String? = null,
    paperWidthMm: Int = 58,
    onOpenAccountProfile: () -> Unit,
    onBackToHub: () -> Unit
) {
    LaunchedEffect(moduleCode) {
        moduleViewModel.selectModule(moduleCode)
    }

    var subScreen by remember(moduleCode) { mutableStateOf(EcoSubScreen.DASHBOARD) }
    var productInitialFilter by remember(moduleCode) { mutableStateOf<String?>(null) }
    var stockInitialLowOnly by remember(moduleCode) { mutableStateOf(false) }
    var materialsInitialLowOnly by remember(moduleCode) { mutableStateOf(false) }
    var craftInitialTab by remember(moduleCode) { mutableStateOf(0) }

    val navigateTo: (EcoSubScreen) -> Unit = { target ->
        if (target == EcoSubScreen.CLOUD) {
            onOpenAccountProfile()
        } else {
            if (target == EcoSubScreen.PRODUCTS) productInitialFilter = null
            if (target == EcoSubScreen.STOCK) stockInitialLowOnly = false
            if (target == EcoSubScreen.FNB_MATERIALS) materialsInitialLowOnly = false
            if (target == EcoSubScreen.CRAFT_PRODUCTION) {
                craftInitialTab = 0
                materialsInitialLowOnly = false
            }
            subScreen = target
        }
    }

    BackHandler(enabled = subScreen == EcoSubScreen.DASHBOARD) {
        onBackToHub()
    }

    // Isolated module state
    val categories by moduleViewModel.categories.collectAsStateWithLifecycle()
    val products by moduleViewModel.products.collectAsStateWithLifecycle()
    val customers by moduleViewModel.customers.collectAsStateWithLifecycle()
    val suppliers by moduleViewModel.suppliers.collectAsStateWithLifecycle()
    val purchases by moduleViewModel.purchases.collectAsStateWithLifecycle()
    val consignments by moduleViewModel.consignments.collectAsStateWithLifecycle()
    val priceNotes by moduleViewModel.priceNotes.collectAsStateWithLifecycle()
    val expenses by moduleViewModel.expenses.collectAsStateWithLifecycle()
    val orders by moduleViewModel.orders.collectAsStateWithLifecycle()
    val employees by moduleViewModel.employees.collectAsStateWithLifecycle()
    val transactions by moduleViewModel.transactions.collectAsStateWithLifecycle()
    val moduleSettings by moduleViewModel.moduleSettings.collectAsStateWithLifecycle()
    val onsiteSessions by moduleViewModel.onsiteSessions.collectAsStateWithLifecycle()
    val rawMaterials by moduleViewModel.rawMaterials.collectAsStateWithLifecycle()
    val cellRepairs by moduleViewModel.cellRepairs.collectAsStateWithLifecycle()

    // Specialized vertical state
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

    var dayKey by remember {
        mutableStateOf(
            Calendar.getInstance().let {
                it.get(Calendar.YEAR) * 1000 + it.get(Calendar.DAY_OF_YEAR)
            }
        )
    }
    LaunchedEffect(Unit) {
        while (true) {
            delay(60_000L)
            val nowKey = Calendar.getInstance().let {
                it.get(Calendar.YEAR) * 1000 + it.get(Calendar.DAY_OF_YEAR)
            }
            if (nowKey != dayKey) dayKey = nowKey
        }
    }
    val startOfToday = remember(dayKey) {
        Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    val todayTx = transactions.filter { it.createdAt >= startOfToday }
    val todayRevenue = todayTx.sumOf { it.totalAmount }
    val todayTxCount = todayTx.size
    val todayItemsSold = todayTx.sumOf { it.itemCount }
    val todayExpense = expenses.filter { it.createdAt >= startOfToday }.sumOf { it.amount }
    val todayPickupOrders = orders.count { it.status != "DONE" && it.pickupDateMillis >= startOfToday && it.pickupDateMillis < startOfToday + 86_400_000L }

    val lowStockCount = products.count { it.isLowStock }
    val lossCount = products.count { it.isLoss }
    val nearExpiryCount = products.count { it.isNearExpiry() }
    val lowMaterialCount = when (moduleCode) {
        "FNB" -> rawMaterials.count { it.isLow }
        "CRAFT" -> ecoCraftMaterials.count { it.stockQty <= it.minStock }
        else -> 0
    }

    val fnbActiveTables = ecoTables.count { it.status != TableStatus.EMPTY.name }
    val fnbKitchenQueue = ecoKitchen.count { it.status != KitchenStatus.SERVED.name }
    val bengkelActiveWo = ecoWorkshops.count { it.status != WoStatus.PAID.name }
    val cellActiveRepairs = cellRepairs.count { CellRepairStatus.safe(it.status) != CellRepairStatus.PAID }
    val laundryActive = ecoLaundry.count { it.status != LaundryStatus.DONE.name }
    val laundryReady = ecoLaundry.count { it.status == LaundryStatus.READY.name }
    val careActiveBookings = ecoCareBookings.count { it.status != "DONE" }
    val cellWalletTotal = ecoCellWallets.sumOf { it.balance }
    val craftPending = ecoCraftOrders.count { it.status != "DELIVERED" }
    val rentActive = ecoRentBookings.count { it.status == "ACTIVE" }

    val verticalBadge = when (moduleCode) {
        "FNB" -> fnbKitchenQueue
        "LAUNDRY" -> laundryActive
        "CARE" -> careActiveBookings
        "BENGKEL" -> bengkelActiveWo
        "CELL" -> cellActiveRepairs
        "CRAFT" -> craftPending
        "RENT" -> rentActive
        else -> 0
    }

    AnimatedContent(
        targetState = subScreen,
        transitionSpec = { fadeIn(tween(190)) togetherWith fadeOut(tween(150)) },
        label = "eco_sub_screen"
    ) { screen ->
        when (screen) {
            EcoSubScreen.DASHBOARD -> {
                val kpis = buildStandardKpis(
                    moduleCode = moduleCode,
                    todayRevenue = todayRevenue,
                    todayTxCount = todayTxCount,
                    todayItemsSold = todayItemsSold,
                    todayExpense = todayExpense,
                    todayPickupOrders = todayPickupOrders,
                    customerCount = customers.size,
                    cellWalletTotal = cellWalletTotal,
                    fnbActiveTables = fnbActiveTables,
                    bengkelActiveWo = bengkelActiveWo,
                    onNav = navigateTo
                )
                val attentions = buildStandardAttentions(
                    lowStockCount = lowStockCount,
                    lossCount = lossCount,
                    nearExpiryCount = nearExpiryCount,
                    lowMaterialCount = lowMaterialCount,
                    moduleCode = moduleCode,
                    laundryReadyCount = laundryReady,
                    fnbKitchenQueueCount = fnbKitchenQueue,
                    careActiveBookingCount = careActiveBookings,
                    bengkelActiveWoCount = bengkelActiveWo,
                    cellActiveRepairCount = cellActiveRepairs,
                    rentActiveCount = rentActive,
                    onOpenStockLow = {
                        stockInitialLowOnly = true
                        subScreen = EcoSubScreen.STOCK
                    },
                    onOpenProductsFiltered = { filterName ->
                        productInitialFilter = filterName
                        subScreen = EcoSubScreen.PRODUCTS
                    },
                    onOpenMaterialsLow = {
                        materialsInitialLowOnly = true
                        if (moduleCode == "FNB") {
                            subScreen = EcoSubScreen.FNB_MATERIALS
                        } else if (moduleCode == "CRAFT") {
                            craftInitialTab = 1
                            subScreen = EcoSubScreen.CRAFT_PRODUCTION
                        } else {
                            stockInitialLowOnly = true
                            subScreen = EcoSubScreen.STOCK
                        }
                    },
                    onNav = navigateTo
                )
                val menuItems = EcosystemMenuSpecs.menuItemsFor(
                    moduleCode = moduleCode,
                    lowStockCount = lowStockCount,
                    verticalBadge = verticalBadge,
                    pendingOrdersCount = orders.count { it.status != "DONE" }
                )
                EcoModuleDashboardScreen(
                    moduleCode = moduleCode,
                    storeName = moduleSettings?.storeName ?: EcosystemMenuSpecs.moduleLabel(moduleCode),
                    kpis = kpis,
                    attentions = attentions,
                    menuItems = menuItems,
                    laundryPreviewOrders = if (moduleCode == "LAUNDRY") ecoLaundry.filter { it.status != LaundryStatus.DONE.name } else emptyList(),
                    onOpenMenu = navigateTo,
                    onOpenLaundryOrder = { subScreen = EcoSubScreen.LAUNDRY_ORDERS },
                    onBackToHub = onBackToHub
                )
            }

            // Shared Isolated POS Screens
            EcoSubScreen.CASHIER -> EcoModuleCashierScreen(
                moduleCode = moduleCode,
                categories = categories,
                products = products,
                customers = customers,
                moduleSettings = moduleSettings,
                printerMacAddress = printerMacAddress,
                paperWidthMm = paperWidthMm,
                onCommitSale = moduleViewModel::commitSale,
                onBack = { subScreen = EcoSubScreen.DASHBOARD }
            )
            EcoSubScreen.PRODUCTS -> EcoProductsScreen(
                moduleCode = moduleCode,
                products = products,
                categories = categories,
                initialFilter = productInitialFilter,
                onConsumeInitialFilter = { productInitialFilter = null },
                onSave = moduleViewModel::saveProduct,
                onDelete = moduleViewModel::deleteProduct,
                onBack = { subScreen = EcoSubScreen.DASHBOARD }
            )
            EcoSubScreen.CATEGORIES -> EcoCategoriesScreen(
                moduleCode = moduleCode,
                categories = categories,
                onAdd = moduleViewModel::addCategory,
                onDelete = moduleViewModel::deleteCategory,
                onBack = { subScreen = EcoSubScreen.DASHBOARD }
            )
            EcoSubScreen.STOCK -> EcoStockScreen(
                moduleCode = moduleCode,
                products = products,
                initialLowOnly = stockInitialLowOnly,
                onConsumeInitialFilter = { stockInitialLowOnly = false },
                onAdjust = moduleViewModel::adjustStock,
                onSetStock = moduleViewModel::setStock,
                onBack = { subScreen = EcoSubScreen.DASHBOARD }
            )
            EcoSubScreen.CUSTOMERS -> EcoCustomersScreen(
                moduleCode = moduleCode,
                customers = customers,
                onSave = moduleViewModel::saveCustomer,
                onDelete = moduleViewModel::deleteCustomer,
                onBack = { subScreen = EcoSubScreen.DASHBOARD }
            )
            EcoSubScreen.SUPPLIERS -> EcoSuppliersScreen(
                moduleCode = moduleCode,
                suppliers = suppliers,
                onSave = moduleViewModel::saveSupplier,
                onDelete = moduleViewModel::deleteSupplier,
                onBack = { subScreen = EcoSubScreen.DASHBOARD }
            )
            EcoSubScreen.PURCHASES -> EcoPurchasesScreen(
                moduleCode = moduleCode,
                purchases = purchases,
                suppliers = suppliers,
                products = products,
                onRecord = moduleViewModel::recordPurchase,
                onDelete = moduleViewModel::deletePurchase,
                onBack = { subScreen = EcoSubScreen.DASHBOARD }
            )
            EcoSubScreen.CONSIGNMENTS -> EcoConsignmentsScreen(
                moduleCode = moduleCode,
                itemsList = consignments,
                onSave = moduleViewModel::saveConsignment,
                onAddSold = moduleViewModel::markConsignmentSold,
                onToggleSettled = moduleViewModel::toggleConsignmentSettled,
                onDelete = moduleViewModel::deleteConsignment,
                onBack = { subScreen = EcoSubScreen.DASHBOARD }
            )
            EcoSubScreen.PRICE_NOTES -> EcoPriceNotesScreen(
                moduleCode = moduleCode,
                notes = priceNotes,
                onAddNote = moduleViewModel::addPriceNote,
                onDeleteNote = moduleViewModel::deletePriceNote,
                onBack = { subScreen = EcoSubScreen.DASHBOARD }
            )
            EcoSubScreen.EXPENSES -> EcoExpensesScreen(
                moduleCode = moduleCode,
                expenses = expenses,
                onAdd = moduleViewModel::addExpense,
                onSave = moduleViewModel::saveExpense,
                onDelete = moduleViewModel::deleteExpense,
                onBack = { subScreen = EcoSubScreen.DASHBOARD }
            )
            EcoSubScreen.PRE_ORDERS -> EcoOrdersScreen(
                moduleCode = moduleCode,
                orders = orders,
                onSave = moduleViewModel::saveOrder,
                onAdvance = moduleViewModel::advanceOrderStatus,
                onDelete = moduleViewModel::deleteOrder,
                onBack = { subScreen = EcoSubScreen.DASHBOARD }
            )
            EcoSubScreen.EMPLOYEES -> EcoEmployeesScreen(
                moduleCode = moduleCode,
                employees = employees,
                onSave = moduleViewModel::saveEmployee,
                onToggleShift = moduleViewModel::toggleEmployeeShift,
                onDelete = moduleViewModel::deleteEmployee,
                onBack = { subScreen = EcoSubScreen.DASHBOARD }
            )
            EcoSubScreen.HISTORY -> EcoHistoryScreen(
                moduleCode = moduleCode,
                transactions = transactions,
                moduleSettings = moduleSettings,
                printerMacAddress = printerMacAddress,
                paperWidthMm = paperWidthMm,
                onDelete = moduleViewModel::deleteTransaction,
                onBack = { subScreen = EcoSubScreen.DASHBOARD }
            )
            EcoSubScreen.REPORTS -> EcoReportsScreen(
                moduleCode = moduleCode,
                transactions = transactions,
                expenses = expenses,
                onBack = { subScreen = EcoSubScreen.DASHBOARD }
            )
            EcoSubScreen.CLOUD -> {
                LaunchedEffect(Unit) {
                    subScreen = EcoSubScreen.DASHBOARD
                    onOpenAccountProfile()
                }
            }
            EcoSubScreen.SETTINGS -> EcoModuleSettingsScreen(
                moduleCode = moduleCode,
                settings = moduleSettings,
                onSave = moduleViewModel::saveModuleSettings,
                onOpenAccountProfile = onOpenAccountProfile,
                onBackToHub = onBackToHub,
                onBack = { subScreen = EcoSubScreen.DASHBOARD }
            )

            // Vertical Specialized Screens
            EcoSubScreen.FNB_RESERVATION -> FnbScreen(
                tables = ecoTables,
                kitchenOrders = ecoKitchen,
                onUpdateTable = ecoViewModel::updateTable,
                onAddTable = ecoViewModel::addTable,
                onDeleteTable = ecoViewModel::deleteTable,
                onAddKitchenOrder = ecoViewModel::addKitchenOrder,
                onAdvanceKitchenOrder = ecoViewModel::advanceKitchenOrder,
                onDeleteKitchenOrder = ecoViewModel::deleteKitchenOrder,
                onBack = { subScreen = EcoSubScreen.DASHBOARD }
            )
            EcoSubScreen.FNB_MATERIALS -> FnbMaterialsScreen(
                materials = rawMaterials,
                initialLowOnly = materialsInitialLowOnly,
                onConsumeInitialFilter = { materialsInitialLowOnly = false },
                onSave = moduleViewModel::saveRawMaterial,
                onAdjust = moduleViewModel::adjustRawMaterial,
                onDelete = moduleViewModel::deleteRawMaterial,
                onBack = { subScreen = EcoSubScreen.DASHBOARD }
            )
            EcoSubScreen.CRAFT_PRODUCTION -> CraftScreen(
                materials = ecoCraftMaterials,
                recipes = ecoCraftRecipes,
                ingredients = ecoCraftIngredients,
                orders = ecoCraftOrders,
                initialTab = craftInitialTab,
                initialLowOnly = materialsInitialLowOnly,
                onConsumeInitialFilter = { materialsInitialLowOnly = false },
                onAddMaterial = ecoViewModel::addCraftMaterial,
                onUpdateMaterial = ecoViewModel::updateCraftMaterial,
                onDeleteMaterial = ecoViewModel::deleteCraftMaterial,
                onRestockMaterial = ecoViewModel::restockCraftMaterial,
                onSaveRecipe = ecoViewModel::saveCraftRecipe,
                onDeleteRecipe = ecoViewModel::deleteCraftRecipe,
                onCreateOrder = ecoViewModel::createCraftOrder,
                onAdvanceOrder = ecoViewModel::advanceCraftOrder,
                onDeleteOrder = ecoViewModel::deleteCraftOrder,
                onBack = { subScreen = EcoSubScreen.DASHBOARD }
            )
            EcoSubScreen.LAUNDRY_ORDERS -> LaundryScreen(
                orders = ecoLaundry,
                onAddOrder = ecoViewModel::addLaundryOrder,
                onUpdateOrder = ecoViewModel::updateLaundryOrder,
                onDeleteOrder = ecoViewModel::deleteLaundryOrder,
                onAdvanceStatus = ecoViewModel::advanceLaundryStatus,
                onTogglePaid = ecoViewModel::toggleLaundryPaid,
                onBack = { subScreen = EcoSubScreen.DASHBOARD }
            )
            EcoSubScreen.CARE_BOOKING -> CareScreen(
                staffList = ecoCareStaff,
                bookings = ecoCareBookings,
                initialTab = 0,
                onToggleShift = ecoViewModel::toggleStaffShift,
                onAddStaff = ecoViewModel::addCareStaff,
                onUpdateStaff = ecoViewModel::updateCareStaff,
                onDeleteStaff = ecoViewModel::deleteCareStaff,
                onAddBooking = ecoViewModel::addCareBooking,
                onAdvanceBooking = ecoViewModel::advanceCareBooking,
                onDeleteBooking = ecoViewModel::deleteCareBooking,
                onBack = { subScreen = EcoSubScreen.DASHBOARD }
            )
            EcoSubScreen.CARE_STAFF -> CareScreen(
                staffList = ecoCareStaff,
                bookings = ecoCareBookings,
                initialTab = 1,
                onToggleShift = ecoViewModel::toggleStaffShift,
                onAddStaff = ecoViewModel::addCareStaff,
                onUpdateStaff = ecoViewModel::updateCareStaff,
                onDeleteStaff = ecoViewModel::deleteCareStaff,
                onAddBooking = ecoViewModel::addCareBooking,
                onAdvanceBooking = ecoViewModel::advanceCareBooking,
                onDeleteBooking = ecoViewModel::deleteCareBooking,
                onBack = { subScreen = EcoSubScreen.DASHBOARD }
            )
            EcoSubScreen.BENGKEL_WO -> BengkelScreen(
                orders = ecoWorkshops,
                initialTab = 0,
                onAddOrder = ecoViewModel::addWorkshopOrder,
                onUpdateOrder = ecoViewModel::updateWorkshopOrder,
                onAdvanceStatus = ecoViewModel::advanceWorkshopStatus,
                onDeleteOrder = ecoViewModel::deleteWorkshopOrder,
                onBack = { subScreen = EcoSubScreen.DASHBOARD }
            )
            EcoSubScreen.BENGKEL_VEHICLES -> BengkelScreen(
                orders = ecoWorkshops,
                initialTab = 1,
                onAddOrder = ecoViewModel::addWorkshopOrder,
                onUpdateOrder = ecoViewModel::updateWorkshopOrder,
                onAdvanceStatus = ecoViewModel::advanceWorkshopStatus,
                onDeleteOrder = ecoViewModel::deleteWorkshopOrder,
                onBack = { subScreen = EcoSubScreen.DASHBOARD }
            )
            EcoSubScreen.CELL_SERVICE -> CellRepairScreen(
                repairs = cellRepairs,
                onSave = moduleViewModel::saveCellRepair,
                onAdvance = moduleViewModel::advanceCellRepair,
                onDelete = moduleViewModel::deleteCellRepair,
                onBack = { subScreen = EcoSubScreen.DASHBOARD }
            )
            EcoSubScreen.CELL_MULTIKAS -> CellScreen(
                wallets = ecoCellWallets,
                members = ecoCellMembers,
                transactions = ecoCellTx,
                onRecordTx = ecoViewModel::recordCellTx,
                onAdjustWallet = ecoViewModel::adjustWalletBalance,
                onTransferWallet = ecoViewModel::transferWallet,
                onDeleteTx = ecoViewModel::deleteCellTx,
                onSettleDebt = ecoViewModel::settleMemberDebt,
                onAddMember = ecoViewModel::addCellMember,
                onDeleteMember = ecoViewModel::deleteCellMember,
                onBack = { subScreen = EcoSubScreen.DASHBOARD }
            )
            EcoSubScreen.RENT_UNITS -> RentScreen(
                units = ecoRentUnits,
                bookings = ecoRentBookings,
                calculateLateFee = ecoViewModel::calculateLateFee,
                onAddUnit = ecoViewModel::addRentUnit,
                onUpdateUnit = ecoViewModel::updateRentUnit,
                onDeleteUnit = ecoViewModel::deleteRentUnit,
                onStartRental = ecoViewModel::startRental,
                onReturnRental = ecoViewModel::returnRental,
                onDeleteBooking = ecoViewModel::deleteRentBooking,
                onBack = { subScreen = EcoSubScreen.DASHBOARD }
            )
            EcoSubScreen.RENT_ONSITE -> EcoOnsiteRentScreen(
                sessions = onsiteSessions,
                onAddStation = moduleViewModel::addOnsiteStation,
                onStartSession = moduleViewModel::startOnsiteSession,
                onStopAndBill = moduleViewModel::stopAndBillOnsiteSession,
                onDeleteStation = moduleViewModel::deleteOnsiteStation,
                onBack = { subScreen = EcoSubScreen.DASHBOARD }
            )
        }
    }
}
