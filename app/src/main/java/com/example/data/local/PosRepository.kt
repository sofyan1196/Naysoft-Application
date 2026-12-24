package com.example.data.local

import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class PosRepository(private val dao: PosDao) {

    val categories: Flow<List<CategoryEntity>> = dao.observeCategories()
    val products: Flow<List<ProductEntity>> = dao.observeActiveProducts()
    val variants: Flow<List<ProductVariantEntity>> = dao.observeAllVariants()
    val bundleComponents: Flow<List<BundleComponentEntity>> = dao.observeAllBundleComponents()
    val priceTiers: Flow<List<PriceTierEntity>> = dao.observeAllPriceTiers()
    val priceHistory: Flow<List<PriceHistoryEntity>> = dao.observePriceHistory()
    val promoRules: Flow<List<PromoRuleEntity>> = dao.observePromoRules()
    val customers: Flow<List<CustomerEntity>> = dao.observeCustomers()
    val suppliers: Flow<List<SupplierEntity>> = dao.observeSuppliers()
    val supplierPurchases: Flow<List<SupplierPurchaseWithItems>> = dao.observeSupplierPurchases()
    val preOrders: Flow<List<PreOrderWithItems>> = dao.observePreOrders()
    val consignments: Flow<List<ConsignmentEntity>> = dao.observeConsignments()
    val canvasSessions: Flow<List<CanvasSessionWithItems>> = dao.observeCanvasSessions()
    val cashiers: Flow<List<CashierAccountEntity>> = dao.observeCashiers()
    val transactions: Flow<List<TransactionWithItems>> = dao.observeTransactionsWithItems()
    val debtPayments: Flow<List<DebtPaymentEntity>> = dao.observeDebtPayments()
    val openBills: Flow<List<OpenBillWithItems>> = dao.observeOpenBills()
    val shifts: Flow<List<ShiftSessionEntity>> = dao.observeShifts()
    val activeShift: Flow<ShiftSessionEntity?> = dao.observeActiveShift()
    val expenses: Flow<List<ExpenseEntity>> = dao.observeExpenses()
    val stockMovements: Flow<List<StockMovementEntity>> = dao.observeStockMovements()
    val storeSettings: Flow<StoreSettingsEntity?> = dao.observeStoreSettings()

    suspend fun ensureSeeded() = DemoDataSeeder.ensureSeeded(dao)

    suspend fun findProductBySku(sku: String): ProductEntity? = dao.getProductBySku(sku.trim())
    suspend fun findVariantBySku(sku: String): ProductVariantEntity? = dao.getVariantBySku(sku.trim())
    suspend fun getProductById(id: Long): ProductEntity? = dao.getProductById(id)

    suspend fun saveProductFull(
        product: ProductEntity,
        variants: List<ProductVariantEntity> = emptyList(),
        bundleComponents: List<BundleComponentEntity> = emptyList(),
        priceTiers: List<PriceTierEntity> = emptyList(),
        priceChangeNote: String = ""
    ): Long = dao.saveProductFull(product, variants, bundleComponents, priceTiers, priceChangeNote)

    suspend fun saveProduct(product: ProductEntity): Long = dao.saveProductFull(
        product = product,
        variants = emptyList(),
        bundleComponents = emptyList(),
        priceTiers = emptyList(),
        priceChangeNote = product.priceNote
    )

    suspend fun deleteProduct(product: ProductEntity) = dao.deleteProduct(product)

    suspend fun adjustStock(productId: Long, delta: Int, type: StockMovementType, note: String) =
        dao.adjustStock(productId, delta, type, note)

    // Categories
    suspend fun saveCategory(category: CategoryEntity): Long = dao.insertCategory(category)
    suspend fun saveCategory(name: String, iconKey: String = "food"): Long =
        dao.insertCategory(CategoryEntity(name = name.trim(), iconKey = iconKey, sortOrder = 99))
    suspend fun deleteCategory(category: CategoryEntity) = dao.deleteCategory(category)
    suspend fun getOrCreateCategory(name: String): Long {
        val clean = name.trim().ifBlank { "Umum" }
        val existing = dao.getCategoryByName(clean)
        return existing?.id ?: dao.insertCategory(CategoryEntity(name = clean, iconKey = "bundle", sortOrder = 99))
    }

    // Promos
    suspend fun savePromoRule(rule: PromoRuleEntity): Long = dao.insertPromoRule(rule)
    suspend fun deletePromoRule(rule: PromoRuleEntity) = dao.deletePromoRule(rule)

    // Customers
    suspend fun saveCustomer(customer: CustomerEntity): Long = dao.insertCustomer(customer)
    suspend fun deleteCustomer(customer: CustomerEntity) = dao.deleteCustomer(customer)

    // Suppliers & Purchases
    suspend fun saveSupplier(supplier: SupplierEntity): Long = dao.insertSupplier(supplier)
    suspend fun deleteSupplier(supplier: SupplierEntity) = dao.deleteSupplier(supplier)
    suspend fun recordSupplierPurchase(
        supplier: SupplierEntity,
        items: List<SupplierPurchaseItemEntity>,
        paidAmount: Long,
        note: String
    ): Long {
        val total = items.sumOf { it.unitCost * it.quantity }
        val paid = paidAmount.coerceIn(0L, total)
        val status = if (paid >= total) "PAID" else "DEBT"
        val inv = "PO-${SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(Date())}"
        return dao.recordSupplierPurchase(
            SupplierPurchaseEntity(
                invoiceNumber = inv,
                supplierId = supplier.id,
                supplierName = supplier.name,
                totalAmount = total,
                paidAmount = paid,
                status = status,
                note = note.trim()
            ),
            items
        )
    }
    suspend fun markSupplierPurchasePaid(purchase: SupplierPurchaseEntity) =
        dao.updateSupplierPurchasePayment(purchase.id, purchase.totalAmount, "PAID")

    // Pre-Orders
    suspend fun savePreOrder(
        customerName: String,
        customerPhone: String,
        customerId: Long?,
        items: List<PreOrderItemEntity>,
        dpAmount: Long,
        dueDateMillis: Long?,
        note: String
    ): Long {
        val total = items.sumOf { it.unitSellPrice * it.quantity }
        val poNo = "PRE-${SimpleDateFormat("MMdd-HHmm", Locale.US).format(Date())}"
        return dao.savePreOrder(
            PreOrderEntity(
                poNumber = poNo,
                customerId = customerId,
                customerName = customerName.trim(),
                customerPhone = customerPhone.trim(),
                totalAmount = total,
                dpAmount = dpAmount.coerceIn(0L, total),
                dueDateMillis = dueDateMillis,
                status = PreOrderStatus.WAITING.name,
                note = note.trim()
            ),
            items
        )
    }
    suspend fun updatePreOrderStatus(id: Long, status: PreOrderStatus) =
        dao.updatePreOrderStatus(id, status.name)
    suspend fun updatePreOrderDp(id: Long, dp: Long) = dao.updatePreOrderDp(id, dp)
    suspend fun deletePreOrder(id: Long) = dao.deletePreOrder(id)

    // Consignments
    suspend fun saveConsignment(item: ConsignmentEntity): Long {
        val id = dao.insertConsignment(item)
        if (item.id == 0L) {
            dao.adjustStock(item.productId, item.qtyConsigned, StockMovementType.CONSIGNMENT_IN, "Titipan ${item.supplierName}")
        }
        return id
    }
    suspend fun updateConsignmentProgress(item: ConsignmentEntity, sold: Int, returned: Int) {
        val returnDelta = (returned - item.qtyReturned)
        if (returnDelta > 0) {
            dao.adjustStock(item.productId, -returnDelta, StockMovementType.CONSIGNMENT_RETURN, "Retur konsinyasi ${item.supplierName}")
        }
        dao.updateConsignment(item.copy(qtySold = sold.coerceAtLeast(0), qtyReturned = returned.coerceAtLeast(0)))
    }
    suspend fun settleConsignment(item: ConsignmentEntity) {
        dao.updateConsignment(item.copy(status = "SETTLED", settledAt = System.currentTimeMillis()))
    }
    suspend fun deleteConsignment(item: ConsignmentEntity) = dao.deleteConsignment(item)

    // Canvassing
    suspend fun startCanvasSession(salesmanName: String, routeName: String, note: String, items: List<CanvasItemEntity>): Long =
        dao.startCanvasSession(
            CanvasSessionEntity(salesmanName = salesmanName.trim(), routeName = routeName.trim(), note = note.trim()),
            items
        )
    suspend fun closeCanvasSession(sessionId: Long, soldByItemId: Map<Long, Int>, cash: Long, nonCash: Long, note: String) =
        dao.closeCanvasSession(sessionId, soldByItemId, cash, nonCash, note)

    // Cashiers
    suspend fun saveCashier(cashier: CashierAccountEntity): Long = dao.insertCashier(cashier)
    suspend fun deleteCashier(cashier: CashierAccountEntity) = dao.deleteCashier(cashier)

    // Expenses
    suspend fun saveExpense(expense: ExpenseEntity): Long = dao.insertExpense(expense)
    suspend fun deleteExpense(expense: ExpenseEntity) = dao.deleteExpense(expense)

    // Debt / Kasbon
    suspend fun recordDebtPayment(txId: Long, amount: Long, method: PaymentMethod, note: String) =
        dao.recordDebtPayment(txId, amount, method, note)

    // Open Bills
    suspend fun saveOpenBill(
        label: String,
        customer: CustomerEntity?,
        note: String,
        items: List<OpenBillItemEntity>,
        existingBillId: Long = 0L
    ): Long = dao.saveOpenBill(
        OpenBillEntity(
            id = existingBillId,
            label = label.trim().ifBlank { "Bill ${SimpleDateFormat("HH:mm", Locale.US).format(Date())}" },
            customerId = customer?.id,
            customerName = customer?.name.orEmpty(),
            customerPhone = customer?.phone.orEmpty(),
            note = note.trim(),
            openedAt = System.currentTimeMillis()
        ),
        items
    )

    suspend fun deleteOpenBill(billId: Long) = dao.deleteOpenBill(billId)

    // Shift Buka / Tutup Kasir
    suspend fun openShift(cashierName: String, openingCash: Long, note: String): Long {
        val current = dao.getActiveShift()
        if (current != null) return current.id
        return dao.insertShift(
            ShiftSessionEntity(
                cashierName = cashierName.ifBlank { "Kasir" },
                openedAt = System.currentTimeMillis(),
                openingCash = openingCash.coerceAtLeast(0L),
                status = "OPEN",
                note = note.trim()
            )
        )
    }

    suspend fun computeShiftPreview(shift: ShiftSessionEntity): ShiftSessionEntity {
        val txs = dao.getCompletedTransactionsSince(shift.openedAt)
        val exps = dao.getExpensesSince(shift.openedAt)
        val cashSales = txs.filter { it.paymentMethod == PaymentMethod.CASH.name }.sumOf { it.grandTotal }
        val nonCashSales = txs.filter {
            it.paymentMethod != PaymentMethod.CASH.name && it.paymentMethod != PaymentMethod.DEBT.name
        }.sumOf { it.grandTotal }
        val cashExp = exps.filter { it.source == ExpenseSource.CASH_DRAWER.name }.sumOf { it.amount }
        val expected = (shift.openingCash + cashSales - cashExp).coerceAtLeast(0L)
        return shift.copy(
            totalCashSales = cashSales,
            totalNonCashSales = nonCashSales,
            totalCashExpenses = cashExp,
            expectedCash = expected
        )
    }

    suspend fun closeShift(shift: ShiftSessionEntity, actualCash: Long, note: String): ShiftSessionEntity {
        val preview = computeShiftPreview(shift)
        val closed = preview.copy(
            closedAt = System.currentTimeMillis(),
            actualCash = actualCash.coerceAtLeast(0L),
            cashDifference = actualCash - preview.expectedCash,
            status = "CLOSED",
            note = note.trim()
        )
        dao.updateShift(closed)
        return closed
    }

    // Store Settings
    suspend fun saveStoreSettings(settings: StoreSettingsEntity) = dao.upsertStoreSettings(settings)
    suspend fun resetDemoData() = DemoDataSeeder.seedWarungDemo(dao, keepStoreProfile = true)
    suspend fun startEmptyCatalog() = DemoDataSeeder.clearAllBusinessData(dao)

    suspend fun generateReceiptNumber(): String {
        val startOfDay = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val todayCount = dao.countTransactionsSince(startOfDay) + 1
        val datePart = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())
        return "NS-$datePart-${String.format(Locale.US, "%04d", todayCount)}"
    }

    suspend fun checkout(
        items: List<TransactionItemEntity>,
        subtotal: Long,
        discountAmount: Long,
        taxAmount: Long,
        grandTotal: Long,
        paymentMethod: PaymentMethod,
        cashReceived: Long,
        customer: CustomerEntity?,
        tableLabel: String,
        note: String,
        cashierName: String,
        pricingMode: PricingMode = PricingMode.RETAIL
    ): TransactionWithItems {
        val receiptNo = generateReceiptNumber()
        val totalCost = items.sumOf { it.unitCostPrice * it.quantity }
        val isDebt = paymentMethod == PaymentMethod.DEBT
        val paid = if (isDebt) 0L else grandTotal
        val debt = if (isDebt) grandTotal else 0L
        val change = if (paymentMethod == PaymentMethod.CASH) (cashReceived - grandTotal).coerceAtLeast(0L) else 0L

        val tx = TransactionEntity(
            receiptNumber = receiptNo,
            timestamp = System.currentTimeMillis(),
            subtotal = subtotal,
            discountAmount = discountAmount,
            taxAmount = taxAmount,
            grandTotal = grandTotal,
            totalCost = totalCost,
            paymentMethod = paymentMethod.name,
            cashReceived = if (paymentMethod == PaymentMethod.CASH) cashReceived else paid,
            changeAmount = change,
            paidAmount = paid,
            debtBalance = debt,
            customerId = customer?.id,
            customerName = customer?.name.orEmpty(),
            customerPhone = customer?.phone.orEmpty(),
            tableLabel = tableLabel.trim(),
            note = note.trim(),
            status = TransactionStatus.COMPLETED.name,
            cashierName = cashierName.ifBlank { "Kasir" },
            pricingMode = pricingMode.name
        )
        val id = dao.commitCheckout(tx, items)
        return dao.getTransactionWithItems(id) ?: TransactionWithItems(tx.copy(id = id), items)
    }

    suspend fun reviseTransaction(
        txId: Long,
        items: List<TransactionItemEntity>,
        subtotal: Long,
        discountAmount: Long,
        taxAmount: Long,
        grandTotal: Long,
        paymentMethod: PaymentMethod,
        cashReceived: Long,
        customer: CustomerEntity?,
        tableLabel: String,
        note: String
    ): TransactionWithItems? {
        val isDebt = paymentMethod == PaymentMethod.DEBT
        val paid = if (isDebt) 0L else grandTotal
        val debt = if (isDebt) grandTotal else 0L
        return dao.reviseTransaction(
            txId = txId,
            newSubtotal = subtotal,
            newDiscount = discountAmount,
            newTax = taxAmount,
            newGrandTotal = grandTotal,
            newPaymentMethod = paymentMethod,
            newCashReceived = cashReceived,
            newPaidAmount = paid,
            newDebtBalance = debt,
            newCustomerId = customer?.id,
            newCustomerName = customer?.name.orEmpty(),
            newCustomerPhone = customer?.phone.orEmpty(),
            newTableLabel = tableLabel,
            newNote = note,
            newItems = items
        )
    }

    suspend fun voidTransaction(txId: Long, reason: String) =
        dao.voidTransactionAndReturnStock(txId, reason)
}
