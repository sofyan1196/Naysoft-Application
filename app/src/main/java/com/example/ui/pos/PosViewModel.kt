package com.example.ui.pos

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.BundleComponentEntity
import com.example.data.local.BusinessMode
import com.example.data.local.CanvasItemEntity
import com.example.data.local.CanvasSessionWithItems
import com.example.data.local.CashierAccountEntity
import com.example.data.local.CategoryEntity
import com.example.data.local.ConsignmentEntity
import com.example.data.local.CustomerEntity
import com.example.data.local.DebtPaymentEntity
import com.example.data.local.ExpenseEntity
import com.example.data.local.OpenBillItemEntity
import com.example.data.local.OpenBillWithItems
import com.example.data.local.PaymentMethod
import com.example.data.local.PosRepository
import com.example.data.local.PreOrderItemEntity
import com.example.data.local.PreOrderStatus
import com.example.data.local.PreOrderWithItems
import com.example.data.local.PriceHistoryEntity
import com.example.data.local.PriceTierEntity
import com.example.data.local.PricingMode
import com.example.data.local.ProductEntity
import com.example.data.local.ProductVariantEntity
import com.example.data.local.PromoRuleEntity
import com.example.data.local.PromoType
import com.example.data.local.ShiftSessionEntity
import com.example.data.local.StockMovementEntity
import com.example.data.local.StockMovementType
import com.example.data.local.StoreSettingsEntity
import com.example.data.local.SupplierEntity
import com.example.data.local.SupplierPurchaseItemEntity
import com.example.data.local.SupplierPurchaseWithItems
import com.example.data.local.TransactionItemEntity
import com.example.data.local.TransactionStatus
import com.example.data.local.TransactionWithItems
import com.example.printer.EscPosPrinter
import com.example.printer.PairedPrinterDevice
import com.example.util.ImportedProductRow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

data class CartItem(
    val product: ProductEntity,
    val quantity: Int,
    val note: String = "",
    val variant: ProductVariantEntity? = null,
    val isFreeItem: Boolean = false,
    val isRedeemPromo: Boolean = false,
    val redeemPrice: Long? = null,
    val appliedUnitPrice: Long = variant?.sellPrice ?: product.sellPrice,
    val priceTierNote: String = ""
) {
    val cartKey: String
        get() = "${product.id}_${variant?.id ?: 0L}_${if (isRedeemPromo) "redeem" else "norm"}"
    val displayName: String
        get() = if (variant != null) "${product.name} (${variant.name})" else product.name
    val effectiveSku: String
        get() = variant?.sku?.takeIf { it.isNotBlank() } ?: product.sku
    val effectiveCost: Long
        get() = variant?.costPrice?.takeIf { it > 0 } ?: product.costPrice
    val effectiveStock: Int
        get() = variant?.stock ?: product.stock
    val lineSubtotal: Long
        get() = if (isFreeItem) 0L else appliedUnitPrice * quantity
}

data class AutoFreeItem(
    val promoName: String,
    val product: ProductEntity,
    val quantity: Int
)

enum class DiscountMode(val label: String) {
    NOMINAL("Rp"),
    PERCENT("%")
}

enum class AnalyticsPeriod(val label: String, val days: Int) {
    TODAY("Hari Ini", 1),
    WEEK("7 Hari", 7),
    MONTH("30 Hari", 30)
}

data class ChartBarPoint(
    val label: String,
    val revenue: Long,
    val txCount: Int
)

data class PaymentBreakdownItem(
    val method: PaymentMethod,
    val total: Long,
    val count: Int,
    val ratio: Float
)

data class TopProductStat(
    val name: String,
    val qty: Int,
    val revenue: Long
)

data class AnalyticsSummary(
    val period: AnalyticsPeriod = AnalyticsPeriod.TODAY,
    val grossRevenue: Long = 0,
    val grossProfit: Long = 0,
    val totalExpenses: Long = 0,
    val netProfit: Long = 0,
    val activeDebtTotal: Long = 0,
    val activeDebtCount: Int = 0,
    val txCount: Int = 0,
    val avgTicket: Long = 0,
    val itemsSold: Int = 0,
    val voidCount: Int = 0,
    val chartBars: List<ChartBarPoint> = emptyList(),
    val paymentBreakdown: List<PaymentBreakdownItem> = emptyList(),
    val topProducts: List<TopProductStat> = emptyList()
)

data class CheckoutUiState(
    val cart: List<CartItem> = emptyList(),
    val pricingMode: PricingMode = PricingMode.RETAIL,
    val autoFreeItems: List<AutoFreeItem> = emptyList(),
    val availableRedeemPromos: List<PromoRuleEntity> = emptyList(),
    val bulkDiscountAmount: Long = 0L,
    val bulkDiscountLabel: String = "",
    val discountMode: DiscountMode = DiscountMode.NOMINAL,
    val discountInput: String = "",
    val applyTax: Boolean = false,
    val taxPercent: Double = 10.0,
    val paymentMethod: PaymentMethod = PaymentMethod.CASH,
    val cashInput: String = "",
    val orderNote: String = "",
    val selectedCustomer: CustomerEntity? = null,
    val tableLabel: String = "",
    val editingTransactionId: Long? = null,
    val editingReceiptNumber: String? = null,
    val loadedOpenBillId: Long? = null,
    val loadedPreOrderId: Long? = null
) {
    val isEditing: Boolean get() = editingTransactionId != null
    val totalItems: Int get() = cart.sumOf { it.quantity } + autoFreeItems.sumOf { it.quantity }
    val subtotal: Long get() = cart.sumOf { it.lineSubtotal }
    val manualDiscountAmount: Long
        get() {
            val raw = discountInput.filter { it.isDigit() }.toLongOrNull() ?: 0L
            return when (discountMode) {
                DiscountMode.NOMINAL -> raw.coerceIn(0L, subtotal)
                DiscountMode.PERCENT -> ((subtotal * raw.coerceIn(0L, 100L)) / 100L)
            }
        }
    val discountAmount: Long
        get() = (manualDiscountAmount + bulkDiscountAmount).coerceIn(0L, subtotal)
    val afterDiscount: Long get() = (subtotal - discountAmount).coerceAtLeast(0L)
    val taxAmount: Long
        get() = if (applyTax) ((afterDiscount * taxPercent) / 100.0).toLong() else 0L
    val grandTotal: Long get() = afterDiscount + taxAmount
    val cashReceived: Long
        get() = cashInput.filter { it.isDigit() }.toLongOrNull() ?: 0L
    val changeAmount: Long
        get() = if (paymentMethod == PaymentMethod.CASH) (cashReceived - grandTotal).coerceAtLeast(0L) else 0L
    val canPay: Boolean
        get() = cart.isNotEmpty() && when (paymentMethod) {
            PaymentMethod.CASH -> cashReceived >= grandTotal
            PaymentMethod.DEBT -> selectedCustomer != null
            else -> true
        }
}

class PosViewModel(
    private val repository: PosRepository
) : ViewModel() {

    val categories: StateFlow<List<CategoryEntity>> = repository.categories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val products: StateFlow<List<ProductEntity>> = repository.products
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val variants: StateFlow<List<ProductVariantEntity>> = repository.variants
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val bundleComponents: StateFlow<List<BundleComponentEntity>> = repository.bundleComponents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val priceTiers: StateFlow<List<PriceTierEntity>> = repository.priceTiers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val priceHistory: StateFlow<List<PriceHistoryEntity>> = repository.priceHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val promoRules: StateFlow<List<PromoRuleEntity>> = repository.promoRules
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val customers: StateFlow<List<CustomerEntity>> = repository.customers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val suppliers: StateFlow<List<SupplierEntity>> = repository.suppliers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val supplierPurchases: StateFlow<List<SupplierPurchaseWithItems>> = repository.supplierPurchases
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val preOrders: StateFlow<List<PreOrderWithItems>> = repository.preOrders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val consignments: StateFlow<List<ConsignmentEntity>> = repository.consignments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val canvasSessions: StateFlow<List<CanvasSessionWithItems>> = repository.canvasSessions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val cashiers: StateFlow<List<CashierAccountEntity>> = repository.cashiers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val transactions: StateFlow<List<TransactionWithItems>> = repository.transactions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val debtPayments: StateFlow<List<DebtPaymentEntity>> = repository.debtPayments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val openBills: StateFlow<List<OpenBillWithItems>> = repository.openBills
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val shifts: StateFlow<List<ShiftSessionEntity>> = repository.shifts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val activeShift: StateFlow<ShiftSessionEntity?> = repository.activeShift
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val expenses: StateFlow<List<ExpenseEntity>> = repository.expenses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val stockMovements: StateFlow<List<StockMovementEntity>> = repository.stockMovements
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val storeSettings: StateFlow<StoreSettingsEntity> = repository.storeSettings
        .combine(MutableStateFlow(StoreSettingsEntity())) { stored, default ->
            stored ?: default
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), StoreSettingsEntity())

    val lowStockCount: StateFlow<Int> = products.map { list ->
        list.count { it.isLowStock }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), 0)

    val nearExpiryCount: StateFlow<Int> = products.map { list ->
        list.count { it.isNearExpiry }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), 0)

    val waitingPreOrdersCount: StateFlow<Int> = preOrders.map { list ->
        list.count { it.preOrder.status == PreOrderStatus.WAITING.name || it.preOrder.status == PreOrderStatus.READY.name }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), 0)

    private val _selectedPeriod = MutableStateFlow(AnalyticsPeriod.WEEK)
    val selectedPeriod: StateFlow<AnalyticsPeriod> = _selectedPeriod.asStateFlow()

    val todaySummary: StateFlow<AnalyticsSummary> = combine(transactions, expenses) { txList, expList ->
        computeAnalytics(txList, expList, AnalyticsPeriod.TODAY)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AnalyticsSummary())

    val analyticsSummary: StateFlow<AnalyticsSummary> = combine(
        transactions,
        expenses,
        _selectedPeriod
    ) { txList, expList, p ->
        computeAnalytics(txList, expList, p)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AnalyticsSummary(period = AnalyticsPeriod.WEEK))

    private val _checkoutState = MutableStateFlow(CheckoutUiState())
    val checkoutState: StateFlow<CheckoutUiState> = _checkoutState.asStateFlow()

    private val _activeReceipt = MutableStateFlow<TransactionWithItems?>(null)
    val activeReceipt: StateFlow<TransactionWithItems?> = _activeReceipt.asStateFlow()

    private val _activeShiftPreview = MutableStateFlow<ShiftSessionEntity?>(null)
    val activeShiftPreview: StateFlow<ShiftSessionEntity?> = _activeShiftPreview.asStateFlow()

    private val _lastClosedShiftReport = MutableStateFlow<ShiftSessionEntity?>(null)
    val lastClosedShiftReport: StateFlow<ShiftSessionEntity?> = _lastClosedShiftReport.asStateFlow()

    private val _unknownScannedBarcode = MutableStateFlow<String?>(null)
    val unknownScannedBarcode: StateFlow<String?> = _unknownScannedBarcode.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _pairedPrinters = MutableStateFlow<List<PairedPrinterDevice>>(emptyList())
    val pairedPrinters: StateFlow<List<PairedPrinterDevice>> = _pairedPrinters.asStateFlow()

    private val _isPrinting = MutableStateFlow(false)
    val isPrinting: StateFlow<Boolean> = _isPrinting.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
        viewModelScope.launch {
            repository.storeSettings.collect { s ->
                if (s != null) {
                    val cur = _checkoutState.value
                    val enabled = s.enabledPaymentMethods()
                    val safeMethod = if (cur.paymentMethod in enabled) cur.paymentMethod else enabled.first()
                    val safeMode = if (!s.isRetailWholesaleEnabled()) PricingMode.RETAIL else cur.pricingMode
                    val updated = cur.copy(
                        taxPercent = s.taxPercent,
                        applyTax = if (cur.isEditing) cur.applyTax else s.taxEnabled,
                        paymentMethod = safeMethod,
                        pricingMode = safeMode
                    )
                    _checkoutState.value = recalculateCartPricingAndPromos(updated)
                }
            }
        }
        viewModelScope.launch {
            combine(priceTiers, promoRules, products) { _, _, _ -> Unit }
                .collect {
                    _checkoutState.value = recalculateCartPricingAndPromos(_checkoutState.value)
                }
        }
        viewModelScope.launch {
            combine(activeShift, transactions, expenses) { shift, _, _ -> shift }
                .collect { shift ->
                    _activeShiftPreview.value = shift?.let { repository.computeShiftPreview(it) }
                }
        }
    }

    fun selectAnalyticsPeriod(period: AnalyticsPeriod) {
        _selectedPeriod.value = period
    }

    fun postMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    fun clearMessage() {
        _snackbarMessage.value = null
    }

    fun clearUnknownBarcode() {
        _unknownScannedBarcode.value = null
    }

    // --- Pricing & Promo Engine ---

    private fun resolveUnitPrice(
        product: ProductEntity,
        variant: ProductVariantEntity?,
        qty: Int,
        mode: PricingMode,
        isRedeemPromo: Boolean,
        redeemPrice: Long?
    ): Pair<Long, String> {
        if (isRedeemPromo && redeemPrice != null) {
            return redeemPrice to "Tebus Murah"
        }
        val baseRetail = variant?.sellPrice ?: product.sellPrice
        val baseWholesale = (variant?.wholesalePrice?.takeIf { it > 0L } ?: product.wholesalePrice)

        // Check price tiers (only if Retail+Wholesale enabled)
        if (storeSettings.value.isRetailWholesaleEnabled()) {
            val matchingTier = priceTiers.value
                .filter { it.productId == product.id && qty >= it.minQty }
                .maxByOrNull { it.minQty }
            if (matchingTier != null) {
                return matchingTier.unitPrice to "Grosir ≥${matchingTier.minQty}"
            }
            if (mode == PricingMode.WHOLESALE && baseWholesale > 0L) {
                return baseWholesale to "Harga Grosir"
            }
        }
        return baseRetail to ""
    }

    private fun recalculateCartPricingAndPromos(state: CheckoutUiState): CheckoutUiState {
        if (state.isEditing) {
            return state.copy(
                autoFreeItems = emptyList(),
                availableRedeemPromos = emptyList(),
                bulkDiscountAmount = 0L,
                bulkDiscountLabel = ""
            )
        }
        val mode = if (storeSettings.value.isRetailWholesaleEnabled()) state.pricingMode else PricingMode.RETAIL
        val repricedCart = state.cart.map { item ->
            val (unit, note) = resolveUnitPrice(
                product = item.product,
                variant = item.variant,
                qty = item.quantity,
                mode = mode,
                isRedeemPromo = item.isRedeemPromo,
                redeemPrice = item.redeemPrice
            )
            item.copy(appliedUnitPrice = unit, priceTierNote = note)
        }
        val rawSubtotal = repricedCart.sumOf { it.lineSubtotal }
        val nonRedeemSubtotal = repricedCart.filterNot { it.isRedeemPromo }.sumOf { it.lineSubtotal }

        val activePromos = promoRules.value.filter { it.isCurrentlyActive() }
        val allProducts = products.value

        // 1) BULK_DISCOUNT
        var bulkDisc = 0L
        val bulkLabels = mutableListOf<String>()
        activePromos.filter { it.type == PromoType.BULK_DISCOUNT.name }.forEach { rule ->
            val eligibleAmount = repricedCart
                .filterNot { it.isRedeemPromo }
                .filter { item ->
                    when {
                        rule.targetProductId != null -> item.product.id == rule.targetProductId
                        rule.targetCategoryId != null -> item.product.categoryId == rule.targetCategoryId
                        else -> true
                    }
                }
                .sumOf { it.lineSubtotal }
            if (eligibleAmount > 0L && eligibleAmount >= rule.minSpend) {
                val disc = when {
                    rule.discountPercent > 0.0 -> ((eligibleAmount * rule.discountPercent) / 100.0).toLong()
                    rule.discountNominal > 0L -> rule.discountNominal
                    else -> 0L
                }
                if (disc > 0L) {
                    bulkDisc += disc
                    bulkLabels.add(rule.name)
                }
            }
        }
        bulkDisc = bulkDisc.coerceIn(0L, rawSubtotal)

        // 2) BUY_X_GET_Y
        val freeItems = mutableListOf<AutoFreeItem>()
        activePromos.filter { it.type == PromoType.BUY_X_GET_Y.name && it.buyQty > 0 && it.freeQty > 0 }.forEach { rule ->
            val targetId = rule.targetProductId ?: return@forEach
            val totalQty = repricedCart
                .filter { !it.isRedeemPromo && it.product.id == targetId }
                .sumOf { it.quantity }
            val sets = totalQty / rule.buyQty
            if (sets > 0) {
                val freeProduct = allProducts.firstOrNull { it.id == targetId }
                    ?: repricedCart.firstOrNull { it.product.id == targetId }?.product
                if (freeProduct != null) {
                    freeItems.add(AutoFreeItem(rule.name, freeProduct, sets * rule.freeQty))
                }
            }
        }

        // 3) REDEEM_CHEAP offers (hide ones already redeemed in cart)
        val redeemedProductIds = repricedCart.filter { it.isRedeemPromo }.map { it.product.id }.toSet()
        val redeemOffers = activePromos.filter { rule ->
            rule.type == PromoType.REDEEM_CHEAP.name &&
                rule.targetProductId != null &&
                nonRedeemSubtotal >= rule.minSpend &&
                rule.targetProductId !in redeemedProductIds
        }

        return state.copy(
            cart = repricedCart,
            pricingMode = mode,
            autoFreeItems = freeItems,
            availableRedeemPromos = redeemOffers,
            bulkDiscountAmount = bulkDisc,
            bulkDiscountLabel = bulkLabels.joinToString(", ")
        )
    }

    fun togglePricingMode() {
        if (!storeSettings.value.isRetailWholesaleEnabled()) return
        val next = if (_checkoutState.value.pricingMode == PricingMode.RETAIL) {
            PricingMode.WHOLESALE
        } else {
            PricingMode.RETAIL
        }
        _checkoutState.value = recalculateCartPricingAndPromos(_checkoutState.value.copy(pricingMode = next))
        postMessage("Mode harga kasir: ${next.label}")
    }

    fun addRedeemPromoToCart(promo: PromoRuleEntity) {
        val targetId = promo.targetProductId ?: return
        val product = products.value.firstOrNull { it.id == targetId } ?: run {
            postMessage("Produk tebus murah tidak ditemukan.")
            return
        }
        val state = _checkoutState.value
        val existingIdx = state.cart.indexOfFirst { it.isRedeemPromo && it.product.id == targetId }
        val updated = state.cart.toMutableList()
        if (existingIdx >= 0) {
            postMessage("${product.name} tebus murah sudah ada di keranjang.")
            return
        }
        updated.add(
            CartItem(
                product = product,
                quantity = 1,
                note = promo.name,
                isRedeemPromo = true,
                redeemPrice = promo.specialPrice,
                appliedUnitPrice = promo.specialPrice,
                priceTierNote = "Tebus Murah"
            )
        )
        _checkoutState.value = recalculateCartPricingAndPromos(state.copy(cart = updated))
        postMessage("Promo Tebus Murah ditambahkan: ${product.name}!")
    }

    // --- Barcode Lookup ---

    fun handleBarcodeScanned(rawCode: String) {
        val code = rawCode.trim()
        if (code.isBlank()) return
        viewModelScope.launch {
            val variantFound = repository.findVariantBySku(code)
            if (variantFound != null) {
                val parent = repository.getProductById(variantFound.productId)
                if (parent != null) {
                    addOrIncrement(parent, 1, variant = variantFound)
                    postMessage("+1 ${parent.name} (${variantFound.name})")
                    return@launch
                }
            }
            val found = repository.findProductBySku(code)
            if (found != null) {
                addOrIncrement(found, 1)
                postMessage("+1 ${found.name} ($code)")
            } else {
                _unknownScannedBarcode.value = code
                postMessage("Barcode \"$code\" belum terdaftar.")
            }
        }
    }

    // --- Cart Operations ---

    fun addOrIncrement(
        product: ProductEntity,
        delta: Int = 1,
        note: String? = null,
        variant: ProductVariantEntity? = null
    ) {
        val state = _checkoutState.value
        val current = state.cart.toMutableList()
        val key = "${product.id}_${variant?.id ?: 0L}_norm"
        val idx = current.indexOfFirst { it.cartKey == key }
        val allowOverflow = state.isEditing || !product.trackStock || product.isBundle
        val availableStock = variant?.stock ?: product.stock

        if (idx >= 0) {
            val item = current[idx]
            val maxAllowed = if (allowOverflow) 9999 else availableStock.coerceAtLeast(item.quantity)
            val targetQty = (item.quantity + delta).coerceAtMost(maxAllowed)
            if (targetQty <= 0) {
                current.removeAt(idx)
            } else {
                current[idx] = item.copy(
                    product = product,
                    variant = variant ?: item.variant,
                    quantity = targetQty,
                    note = note ?: item.note
                )
            }
        } else if (delta > 0 && (availableStock > 0 || allowOverflow)) {
            val qty = if (allowOverflow) delta else delta.coerceAtMost(availableStock)
            current.add(
                CartItem(
                    product = product,
                    quantity = qty,
                    note = note.orEmpty(),
                    variant = variant
                )
            )
        } else if (delta > 0 && availableStock <= 0) {
            val label = if (variant != null) "${product.name} (${variant.name})" else product.name
            postMessage("Stok $label sedang habis.")
            return
        }
        _checkoutState.value = recalculateCartPricingAndPromos(state.copy(cart = current))
    }

    fun removeCartItemByKey(cartKey: String) {
        val state = _checkoutState.value
        val updated = state.cart.filterNot { it.cartKey == cartKey }
        _checkoutState.value = recalculateCartPricingAndPromos(state.copy(cart = updated))
    }

    fun setCartItemQtyAndNote(
        product: ProductEntity,
        qty: Int,
        note: String,
        variant: ProductVariantEntity? = null
    ) {
        val state = _checkoutState.value
        val current = state.cart.toMutableList()
        val key = "${product.id}_${variant?.id ?: 0L}_norm"
        val idx = current.indexOfFirst { it.cartKey == key }
        val allowOverflow = state.isEditing || !product.trackStock || product.isBundle
        val availableStock = variant?.stock ?: product.stock
        if (qty <= 0) {
            if (idx >= 0) current.removeAt(idx)
        } else {
            val safeQty = if (allowOverflow) qty else qty.coerceAtMost(availableStock.coerceAtLeast(1))
            if (idx >= 0) {
                current[idx] = current[idx].copy(product = product, variant = variant, quantity = safeQty, note = note.trim())
            } else {
                current.add(CartItem(product = product, quantity = safeQty, note = note.trim(), variant = variant))
            }
        }
        _checkoutState.value = recalculateCartPricingAndPromos(state.copy(cart = current))
    }

    fun clearCart() {
        val s = storeSettings.value
        val defaultMethod = s.enabledPaymentMethods().firstOrNull() ?: PaymentMethod.CASH
        _checkoutState.value = CheckoutUiState(
            applyTax = s.taxEnabled,
            taxPercent = s.taxPercent,
            paymentMethod = defaultMethod
        )
    }

    fun updateDiscountMode(mode: DiscountMode) {
        _checkoutState.value = _checkoutState.value.copy(discountMode = mode, discountInput = "")
    }

    fun updateDiscountInput(input: String) {
        _checkoutState.value = _checkoutState.value.copy(discountInput = input.filter { it.isDigit() })
    }

    fun toggleTax(enabled: Boolean) {
        _checkoutState.value = _checkoutState.value.copy(applyTax = enabled)
    }

    fun selectPaymentMethod(method: PaymentMethod) {
        val current = _checkoutState.value
        val nextCash = if (method == PaymentMethod.CASH && current.cashInput.isBlank()) {
            current.grandTotal.toString()
        } else current.cashInput
        _checkoutState.value = current.copy(paymentMethod = method, cashInput = nextCash)
    }

    fun updateCashInput(input: String) {
        _checkoutState.value = _checkoutState.value.copy(cashInput = input.filter { it.isDigit() })
    }

    fun setExactCash() {
        _checkoutState.value = _checkoutState.value.copy(cashInput = _checkoutState.value.grandTotal.toString())
    }

    fun updateOrderNote(note: String) {
        _checkoutState.value = _checkoutState.value.copy(orderNote = note)
    }

    fun selectCustomer(customer: CustomerEntity?) {
        _checkoutState.value = _checkoutState.value.copy(selectedCustomer = customer)
    }

    fun updateTableLabel(label: String) {
        _checkoutState.value = _checkoutState.value.copy(tableLabel = label)
    }

    // --- Edit / Revisi Nota Tersimpan ---

    fun startEditTransaction(tx: TransactionWithItems) {
        val allProducts = products.value
        val allVariants = variants.value
        val restoredCart = tx.items.filterNot { it.isFreeItem }.map { item ->
            val matched = allProducts.firstOrNull { it.id == item.productId }
                ?: ProductEntity(
                    id = item.productId,
                    name = item.productName,
                    sku = item.sku,
                    categoryId = 0,
                    sellPrice = item.unitSellPrice,
                    costPrice = item.unitCostPrice,
                    stock = item.quantity,
                    unit = "item"
                )
            val matchedVariant = item.variantId?.let { vId -> allVariants.firstOrNull { it.id == vId } }
                ?: if (item.variantId != null && item.variantName.isNotBlank()) {
                    ProductVariantEntity(
                        id = item.variantId,
                        productId = item.productId,
                        name = item.variantName,
                        sku = item.sku,
                        sellPrice = item.unitSellPrice,
                        costPrice = item.unitCostPrice,
                        stock = item.quantity
                    )
                } else null
            CartItem(
                product = matched.copy(
                    sellPrice = item.unitSellPrice,
                    costPrice = item.unitCostPrice
                ),
                quantity = item.quantity,
                note = item.note,
                variant = matchedVariant,
                appliedUnitPrice = item.unitSellPrice,
                priceTierNote = item.priceTierNote
            )
        }
        val t = tx.transaction
        val cust = if (t.customerId != null) {
            customers.value.firstOrNull { it.id == t.customerId }
                ?: CustomerEntity(id = t.customerId, name = t.customerName, phone = t.customerPhone)
        } else null
        _activeReceipt.value = null
        _checkoutState.value = CheckoutUiState(
            cart = restoredCart,
            pricingMode = if (t.pricingMode == PricingMode.WHOLESALE.name) PricingMode.WHOLESALE else PricingMode.RETAIL,
            discountMode = DiscountMode.NOMINAL,
            discountInput = if (t.discountAmount > 0) t.discountAmount.toString() else "",
            applyTax = t.taxAmount > 0,
            taxPercent = storeSettings.value.taxPercent,
            paymentMethod = PaymentMethod.safeValueOf(t.paymentMethod),
            cashInput = if (t.cashReceived > 0) t.cashReceived.toString() else "",
            orderNote = t.note,
            selectedCustomer = cust,
            tableLabel = t.tableLabel,
            editingTransactionId = t.id,
            editingReceiptNumber = t.receiptNumber
        )
    }

    fun cancelEditTransaction() {
        clearCart()
        postMessage("Mode edit nota dibatalkan.")
    }

    // --- Open Bill / Hold Order ---

    fun saveAsOpenBill(label: String, note: String, onSaved: () -> Unit = {}) {
        val state = _checkoutState.value
        if (state.cart.isEmpty()) {
            postMessage("Keranjang masih kosong.")
            return
        }
        viewModelScope.launch {
            val billItems = state.cart.map {
                OpenBillItemEntity(
                    billId = 0,
                    productId = it.product.id,
                    productName = it.product.name,
                    sku = it.effectiveSku,
                    variantId = it.variant?.id,
                    variantName = it.variant?.name.orEmpty(),
                    unitSellPrice = it.appliedUnitPrice,
                    unitCostPrice = it.effectiveCost,
                    quantity = it.quantity,
                    note = it.note
                )
            }
            val finalLabel = label.ifBlank { state.tableLabel }
            repository.saveOpenBill(
                label = finalLabel,
                customer = state.selectedCustomer,
                note = note.ifBlank { state.orderNote },
                items = billItems,
                existingBillId = state.loadedOpenBillId ?: 0L
            )
            clearCart()
            postMessage("Pesanan disimpan ke Open Bill.")
            onSaved()
        }
    }

    fun loadOpenBillToCart(bill: OpenBillWithItems) {
        val allProducts = products.value
        val allVariants = variants.value
        val cart = bill.items.map { item ->
            val matched = allProducts.firstOrNull { it.id == item.productId }
                ?: ProductEntity(
                    id = item.productId,
                    name = item.productName,
                    sku = item.sku,
                    categoryId = 0,
                    sellPrice = item.unitSellPrice,
                    costPrice = item.unitCostPrice,
                    stock = item.quantity.coerceAtLeast(1),
                    unit = "item"
                )
            val matchedVariant = item.variantId?.let { vid -> allVariants.firstOrNull { it.id == vid } }
            CartItem(
                product = matched.copy(sellPrice = item.unitSellPrice, costPrice = item.unitCostPrice),
                quantity = item.quantity,
                note = item.note,
                variant = matchedVariant,
                appliedUnitPrice = item.unitSellPrice
            )
        }
        val cust = if (bill.bill.customerId != null) {
            customers.value.firstOrNull { it.id == bill.bill.customerId }
        } else null
        val s = storeSettings.value
        _checkoutState.value = recalculateCartPricingAndPromos(
            CheckoutUiState(
                cart = cart,
                applyTax = s.taxEnabled,
                taxPercent = s.taxPercent,
                paymentMethod = s.enabledPaymentMethods().firstOrNull() ?: PaymentMethod.CASH,
                selectedCustomer = cust,
                tableLabel = bill.bill.label,
                orderNote = bill.bill.note,
                loadedOpenBillId = bill.bill.id
            )
        )
        postMessage("Open Bill \"${bill.bill.label}\" dimuat ke keranjang.")
    }

    fun deleteOpenBill(billId: Long) {
        viewModelScope.launch {
            repository.deleteOpenBill(billId)
            postMessage("Open Bill dihapus.")
        }
    }

    // --- Convert Pre-Order to Cart ---

    fun convertPreOrderToCart(po: PreOrderWithItems) {
        val allProducts = products.value
        val cart = po.items.map { item ->
            val matched = allProducts.firstOrNull { it.id == item.productId }
                ?: ProductEntity(
                    id = item.productId,
                    name = item.productName,
                    sku = item.sku,
                    categoryId = 0,
                    sellPrice = item.unitSellPrice,
                    costPrice = item.unitCostPrice,
                    stock = item.quantity.coerceAtLeast(1),
                    trackStock = false,
                    unit = "item"
                )
            CartItem(
                product = matched.copy(sellPrice = item.unitSellPrice, costPrice = item.unitCostPrice),
                quantity = item.quantity,
                note = item.note,
                appliedUnitPrice = item.unitSellPrice
            )
        }
        val cust = po.preOrder.customerId?.let { id -> customers.value.firstOrNull { it.id == id } }
            ?: CustomerEntity(name = po.preOrder.customerName, phone = po.preOrder.customerPhone)
        val s = storeSettings.value
        _checkoutState.value = recalculateCartPricingAndPromos(
            CheckoutUiState(
                cart = cart,
                discountMode = DiscountMode.NOMINAL,
                discountInput = if (po.preOrder.dpAmount > 0L) po.preOrder.dpAmount.toString() else "",
                applyTax = s.taxEnabled,
                taxPercent = s.taxPercent,
                paymentMethod = s.enabledPaymentMethods().firstOrNull() ?: PaymentMethod.CASH,
                selectedCustomer = cust,
                tableLabel = po.preOrder.poNumber,
                orderNote = "Pelunasan ${po.preOrder.poNumber}" + if (po.preOrder.dpAmount > 0L) " (DP terbayar: ${po.preOrder.dpAmount})" else "",
                loadedPreOrderId = po.preOrder.id
            )
        )
        postMessage("Pre-Order ${po.preOrder.poNumber} dimuat ke Kasir.")
    }

    // --- Commit Checkout or Revision ---

    fun commitCheckout(cashierName: String, onSuccess: (TransactionWithItems) -> Unit) {
        val state = _checkoutState.value
        if (!state.canPay) {
            val msg = when {
                state.cart.isEmpty() -> "Keranjang masih kosong."
                state.paymentMethod == PaymentMethod.DEBT -> "Pilih pelanggan terlebih dahulu untuk Kasbon / Piutang."
                else -> "Nominal uang tunai belum mencukupi."
            }
            postMessage(msg)
            return
        }
        viewModelScope.launch {
            try {
                val paidItems = state.cart.map {
                    TransactionItemEntity(
                        transactionId = state.editingTransactionId ?: 0L,
                        productId = it.product.id,
                        productName = it.product.name,
                        sku = it.effectiveSku,
                        variantId = it.variant?.id,
                        variantName = it.variant?.name.orEmpty(),
                        unitSellPrice = it.appliedUnitPrice,
                        unitCostPrice = it.effectiveCost,
                        quantity = it.quantity,
                        isFreeItem = it.isFreeItem,
                        priceTierNote = it.priceTierNote,
                        note = it.note
                    )
                }
                val freeTxItems = state.autoFreeItems.map { free ->
                    TransactionItemEntity(
                        transactionId = state.editingTransactionId ?: 0L,
                        productId = free.product.id,
                        productName = free.product.name,
                        sku = free.product.sku,
                        unitSellPrice = 0L,
                        unitCostPrice = free.product.costPrice,
                        quantity = free.quantity,
                        isFreeItem = true,
                        priceTierNote = free.promoName,
                        note = "Gratis Promo"
                    )
                }
                val txItems = paidItems + freeTxItems

                val editingId = state.editingTransactionId
                val receipt = if (editingId != null) {
                    repository.reviseTransaction(
                        txId = editingId,
                        items = txItems,
                        subtotal = state.subtotal,
                        discountAmount = state.discountAmount,
                        taxAmount = state.taxAmount,
                        grandTotal = state.grandTotal,
                        paymentMethod = state.paymentMethod,
                        cashReceived = state.cashReceived,
                        customer = state.selectedCustomer,
                        tableLabel = state.tableLabel,
                        note = state.orderNote
                    ) ?: throw IllegalStateException("Transaksi tidak ditemukan.")
                } else {
                    val created = repository.checkout(
                        items = txItems,
                        subtotal = state.subtotal,
                        discountAmount = state.discountAmount,
                        taxAmount = state.taxAmount,
                        grandTotal = state.grandTotal,
                        paymentMethod = state.paymentMethod,
                        cashReceived = state.cashReceived,
                        customer = state.selectedCustomer,
                        tableLabel = state.tableLabel,
                        note = state.orderNote,
                        cashierName = cashierName,
                        pricingMode = state.pricingMode
                    )
                    state.loadedOpenBillId?.let { repository.deleteOpenBill(it) }
                    state.loadedPreOrderId?.let { repository.updatePreOrderStatus(it, PreOrderStatus.COMPLETED) }
                    created
                }
                clearCart()
                _activeReceipt.value = receipt
                postMessage(
                    if (editingId != null) "Nota ${receipt.transaction.receiptNumber} berhasil direvisi!"
                    else "Transaksi ${receipt.transaction.receiptNumber} berhasil!"
                )
                onSuccess(receipt)
            } catch (e: Exception) {
                postMessage("Gagal menyimpan transaksi: ${e.localizedMessage ?: "Error"}")
            }
        }
    }

    fun openReceipt(tx: TransactionWithItems) { _activeReceipt.value = tx }
    fun closeReceipt() { _activeReceipt.value = null }

    fun voidTransaction(txId: Long, reason: String) {
        viewModelScope.launch {
            repository.voidTransaction(txId, reason)
            _activeReceipt.value = null
            postMessage("Transaksi dibatalkan & stok telah dikembalikan.")
        }
    }

    // --- Shift & Drawer ---

    fun openShift(cashierName: String, openingCash: Long, note: String) {
        viewModelScope.launch {
            repository.openShift(cashierName, openingCash, note)
            postMessage("Shift kasir dibuka dengan modal awal.")
        }
    }

    fun closeShift(actualCash: Long, note: String) {
        val current = activeShift.value ?: return
        viewModelScope.launch {
            val closed = repository.closeShift(current, actualCash, note)
            _lastClosedShiftReport.value = closed
            postMessage("Shift ditutup. Laporan Z-Report siap dicetak.")
        }
    }

    fun dismissShiftReport() { _lastClosedShiftReport.value = null }
    fun showShiftReport(shift: ShiftSessionEntity) { _lastClosedShiftReport.value = shift }

    // --- Expenses ---

    fun saveExpense(expense: ExpenseEntity) {
        viewModelScope.launch {
            repository.saveExpense(expense)
            postMessage("Pengeluaran \"${expense.title}\" dicatat.")
        }
    }

    fun deleteExpense(expense: ExpenseEntity) {
        viewModelScope.launch {
            repository.deleteExpense(expense)
            postMessage("Catatan pengeluaran dihapus.")
        }
    }

    // --- Customers & Kasbon ---

    fun saveCustomer(customer: CustomerEntity) {
        viewModelScope.launch {
            repository.saveCustomer(customer)
            postMessage(if (customer.id == 0L) "Pelanggan \"${customer.name}\" ditambahkan." else "Data pelanggan diperbarui.")
        }
    }

    fun deleteCustomer(customer: CustomerEntity) {
        viewModelScope.launch {
            repository.deleteCustomer(customer)
            postMessage("Pelanggan \"${customer.name}\" dihapus.")
        }
    }

    fun recordDebtPayment(txId: Long, amount: Long, method: PaymentMethod, note: String) {
        viewModelScope.launch {
            repository.recordDebtPayment(txId, amount, method, note)
            postMessage("Pembayaran kasbon tercatat.")
        }
    }

    // --- Cashier Accounts ---

    fun saveCashier(cashier: CashierAccountEntity) {
        viewModelScope.launch {
            repository.saveCashier(cashier)
            postMessage(if (cashier.id == 0L) "Akun kasir \"${cashier.name}\" ditambahkan." else "Akun kasir diperbarui.")
        }
    }

    fun deleteCashier(cashier: CashierAccountEntity) {
        viewModelScope.launch {
            repository.deleteCashier(cashier)
            postMessage("Akun kasir \"${cashier.name}\" dihapus.")
        }
    }

    // --- Inventory, Categories, Variants, Bundles, Tiers ---

    fun saveProductFull(
        product: ProductEntity,
        variants: List<ProductVariantEntity> = emptyList(),
        bundleComponents: List<BundleComponentEntity> = emptyList(),
        priceTiers: List<PriceTierEntity> = emptyList(),
        priceChangeNote: String = ""
    ) {
        viewModelScope.launch {
            repository.saveProductFull(product, variants, bundleComponents, priceTiers, priceChangeNote)
            postMessage(if (product.id == 0L) "Produk \"${product.name}\" ditambahkan." else "Produk \"${product.name}\" diperbarui.")
        }
    }

    fun saveProduct(product: ProductEntity) = saveProductFull(product)

    fun deleteProduct(product: ProductEntity) {
        viewModelScope.launch {
            repository.deleteProduct(product)
            postMessage("Produk \"${product.name}\" dihapus.")
        }
    }

    fun adjustStock(product: ProductEntity, delta: Int, type: StockMovementType, note: String) {
        viewModelScope.launch {
            repository.adjustStock(product.id, delta, type, note)
            postMessage("Stok ${product.name} diperbarui.")
        }
    }

    fun saveCategory(category: CategoryEntity) {
        if (category.name.isBlank()) return
        viewModelScope.launch {
            repository.saveCategory(category)
            postMessage(if (category.id == 0L) "Kategori \"${category.name}\" ditambahkan." else "Kategori diperbarui.")
        }
    }

    fun addCategory(name: String, iconKey: String = "food") {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.saveCategory(name, iconKey)
            postMessage("Kategori \"$name\" ditambahkan.")
        }
    }

    fun deleteCategory(category: CategoryEntity) {
        viewModelScope.launch {
            repository.deleteCategory(category)
            postMessage("Kategori \"${category.name}\" dihapus.")
        }
    }

    fun importProducts(rows: List<ImportedProductRow>, onDone: (Int) -> Unit = {}) {
        viewModelScope.launch {
            var count = 0
            rows.forEach { row ->
                val catId = repository.getOrCreateCategory(row.categoryName)
                val existing = repository.findProductBySku(row.sku)
                val entity = ProductEntity(
                    id = existing?.id ?: 0L,
                    name = row.name,
                    sku = row.sku,
                    categoryId = catId,
                    sellPrice = row.sellPrice,
                    wholesalePrice = row.wholesalePrice,
                    costPrice = row.costPrice,
                    stock = row.stock,
                    minStock = row.minStock,
                    trackStock = row.trackStock,
                    expiryDateMillis = row.expiryDateMillis,
                    priceNote = row.priceNote,
                    unit = row.unit,
                    imageKey = existing?.imageKey ?: "food_default",
                    customImageUri = existing?.customImageUri
                )
                repository.saveProductFull(entity, priceChangeNote = "Import Excel/CSV")
                count++
            }
            postMessage("$count produk berhasil diimpor ke katalog!")
            onDone(count)
        }
    }

    // --- Promos ---

    fun savePromoRule(rule: PromoRuleEntity) {
        viewModelScope.launch {
            repository.savePromoRule(rule)
            postMessage(if (rule.id == 0L) "Promo \"${rule.name}\" ditambahkan." else "Promo diperbarui.")
        }
    }

    fun deletePromoRule(rule: PromoRuleEntity) {
        viewModelScope.launch {
            repository.deletePromoRule(rule)
            postMessage("Promo \"${rule.name}\" dihapus.")
        }
    }

    // --- Suppliers & Purchases ---

    fun saveSupplier(supplier: SupplierEntity) {
        viewModelScope.launch {
            repository.saveSupplier(supplier)
            postMessage(if (supplier.id == 0L) "Supplier \"${supplier.name}\" ditambahkan." else "Data supplier diperbarui.")
        }
    }

    fun deleteSupplier(supplier: SupplierEntity) {
        viewModelScope.launch {
            repository.deleteSupplier(supplier)
            postMessage("Supplier dihapus.")
        }
    }

    fun recordSupplierPurchase(
        supplier: SupplierEntity,
        items: List<SupplierPurchaseItemEntity>,
        paidAmount: Long,
        note: String
    ) {
        viewModelScope.launch {
            repository.recordSupplierPurchase(supplier, items, paidAmount, note)
            postMessage("Pembelian dari ${supplier.name} disimpan & stok bertambah!")
        }
    }

    fun markSupplierPurchasePaid(purchase: SupplierPurchaseWithItems) {
        viewModelScope.launch {
            repository.markSupplierPurchasePaid(purchase.purchase)
            postMessage("Pembelian ${purchase.purchase.invoiceNumber} ditandai lunas.")
        }
    }

    // --- Pre-Orders ---

    fun savePreOrder(
        customerName: String,
        customerPhone: String,
        customerId: Long?,
        items: List<PreOrderItemEntity>,
        dpAmount: Long,
        dueDateMillis: Long?,
        note: String
    ) {
        viewModelScope.launch {
            repository.savePreOrder(customerName, customerPhone, customerId, items, dpAmount, dueDateMillis, note)
            postMessage("Pre-Order untuk $customerName berhasil dibuat.")
        }
    }

    fun updatePreOrderStatus(id: Long, status: PreOrderStatus) {
        viewModelScope.launch {
            repository.updatePreOrderStatus(id, status)
            postMessage("Status Pre-Order: ${status.label}")
        }
    }

    fun updatePreOrderDp(id: Long, dp: Long) {
        viewModelScope.launch {
            repository.updatePreOrderDp(id, dp)
            postMessage("DP Pre-Order diperbarui.")
        }
    }

    fun deletePreOrder(id: Long) {
        viewModelScope.launch {
            repository.deletePreOrder(id)
            postMessage("Pre-Order dihapus.")
        }
    }

    // --- Consignments ---

    fun saveConsignment(item: ConsignmentEntity) {
        viewModelScope.launch {
            repository.saveConsignment(item)
            postMessage("Titipan konsinyasi ${item.productName} dicatat & stok ditambah.")
        }
    }

    fun updateConsignmentProgress(item: ConsignmentEntity, sold: Int, returned: Int) {
        viewModelScope.launch {
            repository.updateConsignmentProgress(item, sold, returned)
            postMessage("Progres konsinyasi diperbarui.")
        }
    }

    fun settleConsignment(item: ConsignmentEntity) {
        viewModelScope.launch {
            repository.settleConsignment(item)
            postMessage("Setoran konsinyasi ${item.supplierName} diselesaikan.")
        }
    }

    fun deleteConsignment(item: ConsignmentEntity) {
        viewModelScope.launch {
            repository.deleteConsignment(item)
            postMessage("Data konsinyasi dihapus.")
        }
    }

    // --- Canvassing ---

    fun startCanvasSession(salesmanName: String, routeName: String, note: String, items: List<CanvasItemEntity>) {
        viewModelScope.launch {
            repository.startCanvasSession(salesmanName, routeName, note, items)
            postMessage("Sesi kanvas $salesmanName dimulai & stok berkurang.")
        }
    }

    fun closeCanvasSession(sessionId: Long, soldByItemId: Map<Long, Int>, cash: Long, nonCash: Long, note: String) {
        viewModelScope.launch {
            repository.closeCanvasSession(sessionId, soldByItemId, cash, nonCash, note)
            postMessage("Sesi kanvas ditutup & sisa stok dikembalikan ke gudang!")
        }
    }

    // --- Store Settings, Payment Toggles & Business Mode ---

    fun saveStoreSettings(settings: StoreSettingsEntity) {
        viewModelScope.launch {
            repository.saveStoreSettings(settings)
            postMessage("Pengaturan toko berhasil disimpan.")
        }
    }

    fun togglePaymentMethodEnabled(method: PaymentMethod, enabled: Boolean) {
        val current = storeSettings.value
        val disabledSet = current.disabledPaymentSet().toMutableSet()
        if (enabled) {
            disabledSet.remove(method.name)
        } else {
            val wouldRemain = PaymentMethod.entries.count { it.name !in disabledSet && it != method }
            if (wouldRemain == 0) {
                postMessage("Minimal 1 metode pembayaran harus tetap aktif.")
                return
            }
            disabledSet.add(method.name)
        }
        viewModelScope.launch {
            repository.saveStoreSettings(current.copy(disabledPaymentMethods = disabledSet.joinToString(",")))
        }
    }

    fun updateBusinessMode(mode: BusinessMode) {
        viewModelScope.launch {
            repository.saveStoreSettings(storeSettings.value.copy(businessMode = mode.name))
            postMessage("Mode bisnis diubah ke ${mode.label}.")
        }
    }

    fun resetDemoData() {
        viewModelScope.launch {
            clearCart()
            repository.resetDemoData()
            postMessage("Data contoh lengkap berhasil dimuat ulang.")
        }
    }

    fun startEmptyCatalog() {
        viewModelScope.launch {
            clearCart()
            repository.startEmptyCatalog()
            postMessage("Katalog dikosongkan. Siap input produk toko Anda.")
        }
    }

    // --- Bluetooth Thermal Printer ---

    fun scanPairedPrinters(context: Context) {
        val result = EscPosPrinter.listPairedPrinters(context)
        result.onSuccess { list ->
            _pairedPrinters.value = list
            if (list.isEmpty()) {
                postMessage("Belum ada printer Bluetooth yang di-pairing di Pengaturan HP.")
            }
        }.onFailure { err ->
            postMessage(err.localizedMessage ?: "Gagal memindai printer Bluetooth.")
        }
    }

    fun selectPrinter(device: PairedPrinterDevice) {
        saveStoreSettings(storeSettings.value.copy(printerName = device.name, printerMacAddress = device.address))
    }

    fun clearPrinter() {
        saveStoreSettings(storeSettings.value.copy(printerName = null, printerMacAddress = null))
    }

    fun printReceipt(context: Context, tx: TransactionWithItems) {
        val settings = storeSettings.value
        val mac = settings.printerMacAddress ?: run {
            postMessage("Pilih printer Bluetooth terlebih dahulu di menu Pengaturan > Printer Thermal.")
            return
        }
        viewModelScope.launch {
            _isPrinting.value = true
            val res = EscPosPrinter.sendBytes(context, mac, EscPosPrinter.encodeReceiptBytes(tx, settings, context))
            _isPrinting.value = false
            res.onSuccess { postMessage("Struk berhasil dicetak!") }
                .onFailure { postMessage(it.localizedMessage ?: "Gagal mencetak struk.") }
        }
    }

    fun printOpenBill(context: Context, bill: OpenBillWithItems) {
        val settings = storeSettings.value
        val mac = settings.printerMacAddress ?: run {
            postMessage("Pilih printer Bluetooth terlebih dahulu.")
            return
        }
        viewModelScope.launch {
            _isPrinting.value = true
            val res = EscPosPrinter.sendBytes(context, mac, EscPosPrinter.encodeOpenBillBytes(bill, settings))
            _isPrinting.value = false
            res.onSuccess { postMessage("Bill sementara berhasil dicetak!") }
                .onFailure { postMessage(it.localizedMessage ?: "Gagal mencetak bill.") }
        }
    }

    fun printShiftReport(context: Context, shift: ShiftSessionEntity) {
        val settings = storeSettings.value
        val mac = settings.printerMacAddress ?: run {
            postMessage("Pilih printer Bluetooth terlebih dahulu.")
            return
        }
        viewModelScope.launch {
            _isPrinting.value = true
            val res = EscPosPrinter.sendBytes(context, mac, EscPosPrinter.encodeShiftReportBytes(shift, settings))
            _isPrinting.value = false
            res.onSuccess { postMessage("Z-Report berhasil dicetak!") }
                .onFailure { postMessage(it.localizedMessage ?: "Gagal mencetak Z-Report.") }
        }
    }

    fun printBarcodeLabel(
        context: Context,
        product: ProductEntity,
        variant: ProductVariantEntity?,
        showStoreName: Boolean,
        showWholesale: Boolean,
        showBarcode: Boolean,
        copies: Int
    ) {
        val settings = storeSettings.value
        val mac = settings.printerMacAddress ?: run {
            postMessage("Pilih printer Bluetooth terlebih dahulu di menu Printer & Struk.")
            return
        }
        viewModelScope.launch {
            _isPrinting.value = true
            val bytes = EscPosPrinter.encodeLabelBytes(
                product = product,
                variant = variant,
                storeName = settings.storeName,
                showStoreName = showStoreName,
                showWholesale = showWholesale,
                showBarcode = showBarcode,
                paperWidthMm = settings.paperWidthMm,
                copies = copies
            )
            val res = EscPosPrinter.sendBytes(context, mac, bytes)
            _isPrinting.value = false
            res.onSuccess { postMessage("$copies label ${product.name} berhasil dicetak!") }
                .onFailure { postMessage(it.localizedMessage ?: "Gagal mencetak label.") }
        }
    }

    fun testPrint(context: Context) {
        val settings = storeSettings.value
        val mac = settings.printerMacAddress ?: run {
            postMessage("Pilih printer Bluetooth terlebih dahulu.")
            return
        }
        viewModelScope.launch {
            _isPrinting.value = true
            val res = EscPosPrinter.sendBytes(context, mac, EscPosPrinter.encodeTestPrintBytes(settings))
            _isPrinting.value = false
            res.onSuccess { postMessage("Uji cetak berhasil! Printer siap digunakan.") }
                .onFailure { postMessage(it.localizedMessage ?: "Uji cetak gagal.") }
        }
    }

    // --- Analytics Computation ---

    private fun computeAnalytics(
        allTx: List<TransactionWithItems>,
        allExpenses: List<ExpenseEntity>,
        period: AnalyticsPeriod
    ): AnalyticsSummary {
        val startCal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (period.days > 1) add(Calendar.DAY_OF_YEAR, -(period.days - 1))
        }
        val windowStart = startCal.timeInMillis
        val inWindow = allTx.filter { it.transaction.timestamp >= windowStart }
        val completed = inWindow.filter { it.transaction.status == TransactionStatus.COMPLETED.name }
        val voidCount = inWindow.count { it.transaction.status == TransactionStatus.VOID.name }

        val revenue = completed.sumOf { it.transaction.grandTotal }
        val cost = completed.sumOf { it.transaction.totalCost }
        val profit = (revenue - cost).coerceAtLeast(0L)
        val totalExpenses = allExpenses.filter { it.timestamp >= windowStart }.sumOf { it.amount }
        val netProfit = profit - totalExpenses

        val activeDebts = allTx.filter {
            it.transaction.status == TransactionStatus.COMPLETED.name && it.transaction.debtBalance > 0L
        }
        val activeDebtTotal = activeDebts.sumOf { it.transaction.debtBalance }
        val activeDebtCount = activeDebts.size

        val count = completed.size
        val avg = if (count > 0) revenue / count else 0L
        val itemsSold = completed.sumOf { tx -> tx.items.sumOf { it.quantity } }

        val breakdownMap = completed.groupBy { PaymentMethod.safeValueOf(it.transaction.paymentMethod) }
        val paymentBreakdown = breakdownMap.map { (method, list) ->
            val sum = list.sumOf { it.transaction.grandTotal }
            PaymentBreakdownItem(
                method = method,
                total = sum,
                count = list.size,
                ratio = if (revenue > 0) sum.toFloat() / revenue.toFloat() else 0f
            )
        }.sortedByDescending { it.total }

        val productAgg = mutableMapOf<String, Pair<Int, Long>>()
        completed.forEach { record ->
            record.items.forEach { item ->
                val prev = productAgg[item.productName] ?: (0 to 0L)
                productAgg[item.productName] =
                    (prev.first + item.quantity) to (prev.second + item.unitSellPrice * item.quantity)
            }
        }
        val topProducts = productAgg.map { (name, pair) ->
            TopProductStat(name = name, qty = pair.first, revenue = pair.second)
        }.sortedByDescending { it.qty }.take(6)

        val bars = when (period) {
            AnalyticsPeriod.TODAY -> {
                val buckets = listOf(0..9 to "Pagi", 10..13 to "Siang", 14..17 to "Sore", 18..23 to "Malam")
                buckets.map { (range, label) ->
                    val matching = completed.filter {
                        val c = Calendar.getInstance().apply { timeInMillis = it.transaction.timestamp }
                        c.get(Calendar.HOUR_OF_DAY) in range
                    }
                    ChartBarPoint(label, matching.sumOf { it.transaction.grandTotal }, matching.size)
                }
            }
            AnalyticsPeriod.WEEK -> {
                (6 downTo 0).map { daysAgo ->
                    val dayStart = Calendar.getInstance().apply {
                        add(Calendar.DAY_OF_YEAR, -daysAgo)
                        set(Calendar.HOUR_OF_DAY, 0)
                        set(Calendar.MINUTE, 0)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                    }
                    val dayEnd = dayStart.timeInMillis + 86_400_000L
                    val matching = completed.filter {
                        it.transaction.timestamp in dayStart.timeInMillis until dayEnd
                    }
                    val label = if (daysAgo == 0) "Ini" else com.example.util.formatDayShort(dayStart.timeInMillis)
                    ChartBarPoint(label, matching.sumOf { it.transaction.grandTotal }, matching.size)
                }
            }
            AnalyticsPeriod.MONTH -> {
                (3 downTo 0).map { weeksAgo ->
                    val wEnd = Calendar.getInstance().apply {
                        set(Calendar.HOUR_OF_DAY, 23)
                        set(Calendar.MINUTE, 59)
                        set(Calendar.SECOND, 59)
                        add(Calendar.DAY_OF_YEAR, -weeksAgo * 7)
                    }.timeInMillis
                    val wStart = wEnd - 7 * 86_400_000L
                    val matching = completed.filter { it.transaction.timestamp in wStart..wEnd }
                    ChartBarPoint("M${4 - weeksAgo}", matching.sumOf { it.transaction.grandTotal }, matching.size)
                }
            }
        }

        return AnalyticsSummary(
            period = period,
            grossRevenue = revenue,
            grossProfit = profit,
            totalExpenses = totalExpenses,
            netProfit = netProfit,
            activeDebtTotal = activeDebtTotal,
            activeDebtCount = activeDebtCount,
            txCount = count,
            avgTicket = avg,
            itemsSold = itemsSold,
            voidCount = voidCount,
            chartBars = bars,
            paymentBreakdown = paymentBreakdown,
            topProducts = topProducts
        )
    }
}
