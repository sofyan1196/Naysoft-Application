package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PosDao {

    // Categories
    @Query("SELECT * FROM categories ORDER BY sortOrder ASC, name ASC")
    fun observeCategories(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories WHERE UPPER(name) = UPPER(:name) LIMIT 1")
    suspend fun getCategoryByName(name: String): CategoryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategory(category: CategoryEntity): Long

    @Delete
    suspend fun deleteCategory(category: CategoryEntity)

    @Query("DELETE FROM categories")
    suspend fun clearCategories()

    // Products
    @Query("SELECT * FROM products WHERE active = 1 ORDER BY name ASC")
    fun observeActiveProducts(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE id = :id LIMIT 1")
    suspend fun getProductById(id: Long): ProductEntity?

    @Query("SELECT * FROM products WHERE UPPER(sku) = UPPER(:sku) AND active = 1 LIMIT 1")
    suspend fun getProductBySku(sku: String): ProductEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: ProductEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProducts(products: List<ProductEntity>): List<Long>

    @Delete
    suspend fun deleteProduct(product: ProductEntity)

    @Query("UPDATE products SET stock = :newStock WHERE id = :productId")
    suspend fun setProductStock(productId: Long, newStock: Int)

    @Query("UPDATE products SET costPrice = :newCost WHERE id = :productId")
    suspend fun setProductCost(productId: Long, newCost: Long)

    @Query("DELETE FROM products")
    suspend fun clearProducts()

    // Variants
    @Query("SELECT * FROM product_variants ORDER BY productId ASC, name ASC")
    fun observeAllVariants(): Flow<List<ProductVariantEntity>>

    @Query("SELECT * FROM product_variants WHERE id = :id LIMIT 1")
    suspend fun getVariantById(id: Long): ProductVariantEntity?

    @Query("SELECT * FROM product_variants WHERE UPPER(sku) = UPPER(:sku) LIMIT 1")
    suspend fun getVariantBySku(sku: String): ProductVariantEntity?

    @Query("SELECT * FROM product_variants WHERE productId = :productId")
    suspend fun getVariantsForProduct(productId: Long): List<ProductVariantEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVariant(variant: ProductVariantEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVariants(variants: List<ProductVariantEntity>)

    @Query("UPDATE product_variants SET stock = :newStock WHERE id = :variantId")
    suspend fun setVariantStock(variantId: Long, newStock: Int)

    @Query("DELETE FROM product_variants WHERE productId = :productId")
    suspend fun deleteVariantsForProduct(productId: Long)

    @Query("DELETE FROM product_variants")
    suspend fun clearVariants()

    // Bundles
    @Query("SELECT * FROM bundle_components")
    fun observeAllBundleComponents(): Flow<List<BundleComponentEntity>>

    @Query("SELECT * FROM bundle_components WHERE bundleProductId = :bundleId")
    suspend fun getBundleComponents(bundleId: Long): List<BundleComponentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBundleComponents(components: List<BundleComponentEntity>)

    @Query("DELETE FROM bundle_components WHERE bundleProductId = :bundleId")
    suspend fun deleteBundleComponents(bundleId: Long)

    @Query("DELETE FROM bundle_components")
    suspend fun clearBundleComponents()

    // Tiered Prices
    @Query("SELECT * FROM price_tiers ORDER BY productId ASC, minQty ASC")
    fun observeAllPriceTiers(): Flow<List<PriceTierEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPriceTiers(tiers: List<PriceTierEntity>)

    @Query("DELETE FROM price_tiers WHERE productId = :productId")
    suspend fun deletePriceTiersForProduct(productId: Long)

    @Query("DELETE FROM price_tiers")
    suspend fun clearPriceTiers()

    // Price History / Notes
    @Query("SELECT * FROM price_history ORDER BY timestamp DESC LIMIT 400")
    fun observePriceHistory(): Flow<List<PriceHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPriceHistory(entry: PriceHistoryEntity)

    @Query("DELETE FROM price_history")
    suspend fun clearPriceHistory()

    // Promo Rules
    @Query("SELECT * FROM promo_rules ORDER BY active DESC, id DESC")
    fun observePromoRules(): Flow<List<PromoRuleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPromoRule(rule: PromoRuleEntity): Long

    @Delete
    suspend fun deletePromoRule(rule: PromoRuleEntity)

    @Query("DELETE FROM promo_rules")
    suspend fun clearPromoRules()

    // Customers
    @Query("SELECT * FROM customers ORDER BY name ASC")
    fun observeCustomers(): Flow<List<CustomerEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomer(customer: CustomerEntity): Long

    @Delete
    suspend fun deleteCustomer(customer: CustomerEntity)

    @Query("DELETE FROM customers")
    suspend fun clearCustomers()

    // Suppliers & Purchases
    @Query("SELECT * FROM suppliers ORDER BY name ASC")
    fun observeSuppliers(): Flow<List<SupplierEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSupplier(supplier: SupplierEntity): Long

    @Delete
    suspend fun deleteSupplier(supplier: SupplierEntity)

    @Query("DELETE FROM suppliers")
    suspend fun clearSuppliers()

    @Transaction
    @Query("SELECT * FROM supplier_purchases ORDER BY timestamp DESC")
    fun observeSupplierPurchases(): Flow<List<SupplierPurchaseWithItems>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSupplierPurchase(purchase: SupplierPurchaseEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSupplierPurchaseItems(items: List<SupplierPurchaseItemEntity>)

    @Query("UPDATE supplier_purchases SET paidAmount = :paid, status = :status WHERE id = :id")
    suspend fun updateSupplierPurchasePayment(id: Long, paid: Long, status: String)

    @Query("DELETE FROM supplier_purchases")
    suspend fun clearSupplierPurchases()

    // Pre-Orders
    @Transaction
    @Query("SELECT * FROM pre_orders ORDER BY createdAt DESC")
    fun observePreOrders(): Flow<List<PreOrderWithItems>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPreOrder(po: PreOrderEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPreOrderItems(items: List<PreOrderItemEntity>)

    @Query("UPDATE pre_orders SET status = :status WHERE id = :id")
    suspend fun updatePreOrderStatus(id: Long, status: String)

    @Query("UPDATE pre_orders SET dpAmount = :dp WHERE id = :id")
    suspend fun updatePreOrderDp(id: Long, dp: Long)

    @Query("DELETE FROM pre_orders WHERE id = :id")
    suspend fun deletePreOrder(id: Long)

    @Query("DELETE FROM pre_orders")
    suspend fun clearPreOrders()

    // Consignments
    @Query("SELECT * FROM consignments ORDER BY status ASC, createdAt DESC")
    fun observeConsignments(): Flow<List<ConsignmentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConsignment(item: ConsignmentEntity): Long

    @Update
    suspend fun updateConsignment(item: ConsignmentEntity)

    @Delete
    suspend fun deleteConsignment(item: ConsignmentEntity)

    @Query("DELETE FROM consignments")
    suspend fun clearConsignments()

    // Canvassing
    @Transaction
    @Query("SELECT * FROM canvas_sessions ORDER BY openedAt DESC")
    fun observeCanvasSessions(): Flow<List<CanvasSessionWithItems>>

    @Transaction
    @Query("SELECT * FROM canvas_sessions WHERE id = :id LIMIT 1")
    suspend fun getCanvasSessionWithItems(id: Long): CanvasSessionWithItems?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCanvasSession(session: CanvasSessionEntity): Long

    @Update
    suspend fun updateCanvasSession(session: CanvasSessionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCanvasItems(items: List<CanvasItemEntity>)

    @Update
    suspend fun updateCanvasItem(item: CanvasItemEntity)

    @Query("DELETE FROM canvas_sessions")
    suspend fun clearCanvasSessions()

    // Cashier Accounts (local PIN login)
    @Query("SELECT * FROM cashier_accounts WHERE active = 1 ORDER BY role DESC, name ASC")
    fun observeCashiers(): Flow<List<CashierAccountEntity>>

    @Query("SELECT COUNT(*) FROM cashier_accounts")
    suspend fun countCashiers(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCashier(cashier: CashierAccountEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCashiers(cashiers: List<CashierAccountEntity>)

    @Delete
    suspend fun deleteCashier(cashier: CashierAccountEntity)

    // Transactions
    @Transaction
    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    fun observeTransactionsWithItems(): Flow<List<TransactionWithItems>>

    @Transaction
    @Query("SELECT * FROM transactions WHERE id = :txId LIMIT 1")
    suspend fun getTransactionWithItems(txId: Long): TransactionWithItems?

    @Query("SELECT * FROM transactions WHERE status = 'COMPLETED' AND timestamp >= :since")
    suspend fun getCompletedTransactionsSince(since: Long): List<TransactionEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertTransaction(tx: TransactionEntity): Long

    @Update
    suspend fun updateTransaction(tx: TransactionEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertTransactionItems(items: List<TransactionItemEntity>)

    @Query("DELETE FROM transaction_items WHERE transactionId = :txId")
    suspend fun deleteTransactionItems(txId: Long)

    @Query("UPDATE transactions SET status = :status WHERE id = :txId")
    suspend fun updateTransactionStatus(txId: Long, status: String)

    @Query("SELECT COUNT(*) FROM transactions WHERE timestamp >= :startOfDay")
    suspend fun countTransactionsSince(startOfDay: Long): Int

    @Query("DELETE FROM transactions")
    suspend fun clearTransactions()

    // Debt Payments (Kasbon)
    @Query("SELECT * FROM debt_payments ORDER BY timestamp DESC")
    fun observeDebtPayments(): Flow<List<DebtPaymentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDebtPayment(payment: DebtPaymentEntity): Long

    @Query("DELETE FROM debt_payments")
    suspend fun clearDebtPayments()

    // Open Bills (Hold / Save Orders)
    @Transaction
    @Query("SELECT * FROM open_bills ORDER BY openedAt DESC")
    fun observeOpenBills(): Flow<List<OpenBillWithItems>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOpenBill(bill: OpenBillEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOpenBillItems(items: List<OpenBillItemEntity>)

    @Query("DELETE FROM open_bills WHERE id = :billId")
    suspend fun deleteOpenBill(billId: Long)

    @Query("DELETE FROM open_bills")
    suspend fun clearOpenBills()

    // Shift Sessions (Buka / Tutup Kasir)
    @Query("SELECT * FROM shift_sessions ORDER BY openedAt DESC")
    fun observeShifts(): Flow<List<ShiftSessionEntity>>

    @Query("SELECT * FROM shift_sessions WHERE status = 'OPEN' ORDER BY openedAt DESC LIMIT 1")
    fun observeActiveShift(): Flow<ShiftSessionEntity?>

    @Query("SELECT * FROM shift_sessions WHERE status = 'OPEN' ORDER BY openedAt DESC LIMIT 1")
    suspend fun getActiveShift(): ShiftSessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertShift(shift: ShiftSessionEntity): Long

    @Update
    suspend fun updateShift(shift: ShiftSessionEntity)

    @Query("DELETE FROM shift_sessions")
    suspend fun clearShifts()

    // Expenses (Pengeluaran Harian)
    @Query("SELECT * FROM expenses ORDER BY timestamp DESC")
    fun observeExpenses(): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses WHERE timestamp >= :since")
    suspend fun getExpensesSince(since: Long): List<ExpenseEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: ExpenseEntity): Long

    @Delete
    suspend fun deleteExpense(expense: ExpenseEntity)

    @Query("DELETE FROM expenses")
    suspend fun clearExpenses()

    // Stock movements
    @Query("SELECT * FROM stock_movements ORDER BY timestamp DESC LIMIT 400")
    fun observeStockMovements(): Flow<List<StockMovementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStockMovement(movement: StockMovementEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStockMovements(movements: List<StockMovementEntity>)

    @Query("DELETE FROM stock_movements")
    suspend fun clearStockMovements()

    // Store Settings
    @Query("SELECT * FROM store_settings WHERE id = 1 LIMIT 1")
    fun observeStoreSettings(): Flow<StoreSettingsEntity?>

    @Query("SELECT * FROM store_settings WHERE id = 1 LIMIT 1")
    suspend fun getStoreSettings(): StoreSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStoreSettings(settings: StoreSettingsEntity)

    // --- Helper for deducting/returning stock respecting trackStock, variants, and bundles ---
    private suspend fun applyStockDeltaForItem(
        productId: Long,
        variantId: Long?,
        delta: Int, // negative = deduct, positive = return
        movementType: StockMovementType,
        note: String,
        timestamp: Long
    ) {
        val current = getProductById(productId) ?: return
        if (!current.trackStock) return

        if (variantId != null) {
            val variant = getVariantById(variantId)
            if (variant != null) {
                val updatedVarStock = (variant.stock + delta).coerceAtLeast(0)
                setVariantStock(variant.id, updatedVarStock)
                val allVars = getVariantsForProduct(productId)
                val totalStock = allVars.sumOf { if (it.id == variant.id) updatedVarStock else it.stock }
                setProductStock(productId, totalStock)
                insertStockMovement(
                    StockMovementEntity(
                        productId = productId,
                        productName = "${current.name} (${variant.name})",
                        type = movementType.name,
                        delta = delta,
                        stockAfter = updatedVarStock,
                        note = note,
                        timestamp = timestamp
                    )
                )
                return
            }
        }

        if (current.isBundle) {
            val comps = getBundleComponents(current.id)
            if (comps.isNotEmpty()) {
                comps.forEach { comp ->
                    val cp = getProductById(comp.componentProductId)
                    if (cp != null && cp.trackStock) {
                        val compDelta = delta * comp.quantity
                        val updated = (cp.stock + compDelta).coerceAtLeast(0)
                        setProductStock(cp.id, updated)
                        insertStockMovement(
                            StockMovementEntity(
                                productId = cp.id,
                                productName = cp.name,
                                type = movementType.name,
                                delta = compDelta,
                                stockAfter = updated,
                                note = "$note (Paket: ${current.name})",
                                timestamp = timestamp
                            )
                        )
                    }
                }
                return
            }
        }

        val updatedStock = (current.stock + delta).coerceAtLeast(0)
        setProductStock(current.id, updatedStock)
        insertStockMovement(
            StockMovementEntity(
                productId = current.id,
                productName = current.name,
                type = movementType.name,
                delta = delta,
                stockAfter = updatedStock,
                note = note,
                timestamp = timestamp
            )
        )
    }

    // Atomic Checkout
    @Transaction
    suspend fun commitCheckout(
        transaction: TransactionEntity,
        items: List<TransactionItemEntity>
    ): Long {
        val txId = insertTransaction(transaction)
        val linkedItems = items.map { it.copy(transactionId = txId) }
        insertTransactionItems(linkedItems)
        linkedItems.forEach { item ->
            applyStockDeltaForItem(
                productId = item.productId,
                variantId = item.variantId,
                delta = -item.quantity,
                movementType = StockMovementType.SALE,
                note = "Struk ${transaction.receiptNumber}",
                timestamp = transaction.timestamp
            )
        }
        return txId
    }

    // Atomic Revise / Edit Existing Transaction
    @Transaction
    suspend fun reviseTransaction(
        txId: Long,
        newSubtotal: Long,
        newDiscount: Long,
        newTax: Long,
        newGrandTotal: Long,
        newPaymentMethod: PaymentMethod,
        newCashReceived: Long,
        newPaidAmount: Long,
        newDebtBalance: Long,
        newCustomerId: Long?,
        newCustomerName: String,
        newCustomerPhone: String,
        newTableLabel: String,
        newNote: String,
        newItems: List<TransactionItemEntity>
    ): TransactionWithItems? {
        val existing = getTransactionWithItems(txId) ?: return null
        val oldTx = existing.transaction
        val now = System.currentTimeMillis()

        val oldQtyByKey = existing.items.groupBy { it.productId to it.variantId }
            .mapValues { (_, list) -> list.sumOf { it.quantity } }
        val newQtyByKey = newItems.groupBy { it.productId to it.variantId }
            .mapValues { (_, list) -> list.sumOf { it.quantity } }
        val allKeys = oldQtyByKey.keys + newQtyByKey.keys

        allKeys.forEach { (productId, variantId) ->
            val stockDelta = (oldQtyByKey[productId to variantId] ?: 0) - (newQtyByKey[productId to variantId] ?: 0)
            if (stockDelta != 0) {
                applyStockDeltaForItem(
                    productId = productId,
                    variantId = variantId,
                    delta = stockDelta,
                    movementType = StockMovementType.EDIT_NOTA,
                    note = "Revisi ${oldTx.receiptNumber}",
                    timestamp = now
                )
            }
        }

        deleteTransactionItems(txId)
        val linkedItems = newItems.map { it.copy(id = 0, transactionId = txId) }
        insertTransactionItems(linkedItems)

        val totalCost = linkedItems.sumOf { it.unitCostPrice * it.quantity }
        val change = if (newPaymentMethod == PaymentMethod.CASH) {
            (newCashReceived - newGrandTotal).coerceAtLeast(0L)
        } else 0L

        val updatedTx = oldTx.copy(
            subtotal = newSubtotal,
            discountAmount = newDiscount,
            taxAmount = newTax,
            grandTotal = newGrandTotal,
            totalCost = totalCost,
            paymentMethod = newPaymentMethod.name,
            cashReceived = if (newPaymentMethod == PaymentMethod.CASH) newCashReceived else newPaidAmount,
            changeAmount = change,
            paidAmount = newPaidAmount,
            debtBalance = newDebtBalance,
            customerId = newCustomerId,
            customerName = newCustomerName.trim(),
            customerPhone = newCustomerPhone.trim(),
            tableLabel = newTableLabel.trim(),
            note = newNote.trim(),
            revisedCount = oldTx.revisedCount + 1,
            lastEditedAt = now
        )
        updateTransaction(updatedTx)
        return getTransactionWithItems(txId)
    }

    // Atomic Record Kasbon Payment
    @Transaction
    suspend fun recordDebtPayment(
        txId: Long,
        amount: Long,
        method: PaymentMethod,
        note: String
    ) {
        val record = getTransactionWithItems(txId) ?: return
        val tx = record.transaction
        if (tx.debtBalance <= 0L || amount <= 0L) return
        val pay = amount.coerceAtMost(tx.debtBalance)
        val newPaid = tx.paidAmount + pay
        val newBalance = (tx.grandTotal - newPaid).coerceAtLeast(0L)
        updateTransaction(tx.copy(paidAmount = newPaid, debtBalance = newBalance))
        insertDebtPayment(
            DebtPaymentEntity(
                transactionId = txId,
                customerId = tx.customerId ?: 0L,
                amount = pay,
                method = method.name,
                note = note.trim().ifBlank { "Pembayaran kasbon ${tx.receiptNumber}" },
                timestamp = System.currentTimeMillis()
            )
        )
    }

    // Atomic Save Open Bill
    @Transaction
    suspend fun saveOpenBill(
        bill: OpenBillEntity,
        items: List<OpenBillItemEntity>
    ): Long {
        val billId = insertOpenBill(bill)
        insertOpenBillItems(items.map { it.copy(id = 0, billId = billId) })
        return billId
    }

    // Atomic Void Transaction & Return Stock
    @Transaction
    suspend fun voidTransactionAndReturnStock(txId: Long, reason: String) {
        val record = getTransactionWithItems(txId) ?: return
        if (record.transaction.status == TransactionStatus.VOID.name) return
        updateTransactionStatus(txId, TransactionStatus.VOID.name)
        val now = System.currentTimeMillis()
        record.items.forEach { item ->
            applyStockDeltaForItem(
                productId = item.productId,
                variantId = item.variantId,
                delta = item.quantity,
                movementType = StockMovementType.VOID_RETURN,
                note = "Batal ${record.transaction.receiptNumber}: ${reason.ifBlank { "Void kasir" }}",
                timestamp = now
            )
        }
    }

    // Atomic Save Product with Variants, Bundle Components, Tiered Prices & Price History
    @Transaction
    suspend fun saveProductFull(
        product: ProductEntity,
        variants: List<ProductVariantEntity>,
        bundleComponents: List<BundleComponentEntity>,
        priceTiers: List<PriceTierEntity>,
        priceChangeNote: String
    ): Long {
        val previous = if (product.id > 0L) getProductById(product.id) else null
        val adjustedStock = if (variants.isNotEmpty()) variants.sumOf { it.stock } else product.stock
        val id = insertProduct(
            product.copy(
                stock = adjustedStock,
                hasVariants = variants.isNotEmpty(),
                isBundle = bundleComponents.isNotEmpty() || product.isBundle
            )
        )

        deleteVariantsForProduct(id)
        if (variants.isNotEmpty()) {
            insertVariants(variants.map { it.copy(id = 0, productId = id) })
        }

        deleteBundleComponents(id)
        if (bundleComponents.isNotEmpty()) {
            insertBundleComponents(bundleComponents.map { it.copy(id = 0, bundleProductId = id) })
        }

        deletePriceTiersForProduct(id)
        if (priceTiers.isNotEmpty()) {
            insertPriceTiers(priceTiers.filter { it.minQty >= 2 && it.unitPrice > 0L }.map { it.copy(id = 0, productId = id) })
        }

        val now = System.currentTimeMillis()
        if (previous == null) {
            insertStockMovement(
                StockMovementEntity(
                    productId = id,
                    productName = product.name,
                    type = StockMovementType.RESTOCK.name,
                    delta = adjustedStock,
                    stockAfter = adjustedStock,
                    note = "Produk baru ditambahkan",
                    timestamp = now
                )
            )
            insertPriceHistory(
                PriceHistoryEntity(
                    productId = id,
                    productName = product.name,
                    oldPrice = 0L,
                    newPrice = product.sellPrice,
                    note = priceChangeNote.ifBlank { "Harga awal produk" },
                    timestamp = now
                )
            )
        } else if (previous.sellPrice != product.sellPrice || (priceChangeNote.isNotBlank() && previous.priceNote != priceChangeNote)) {
            insertPriceHistory(
                PriceHistoryEntity(
                    productId = id,
                    productName = product.name,
                    oldPrice = previous.sellPrice,
                    newPrice = product.sellPrice,
                    note = priceChangeNote.ifBlank { "Pembaruan harga jual" },
                    timestamp = now
                )
            )
        }
        return id
    }

    // Atomic Supplier Purchase (Auto-restock & Update Cost Price)
    @Transaction
    suspend fun recordSupplierPurchase(
        purchase: SupplierPurchaseEntity,
        items: List<SupplierPurchaseItemEntity>
    ): Long {
        val purchaseId = insertSupplierPurchase(purchase)
        val linked = items.map { it.copy(id = 0, purchaseId = purchaseId) }
        insertSupplierPurchaseItems(linked)
        linked.forEach { item ->
            val current = getProductById(item.productId)
            if (current != null) {
                val updatedStock = if (current.trackStock) current.stock + item.quantity else current.stock
                if (current.trackStock) setProductStock(current.id, updatedStock)
                if (item.unitCost > 0L) setProductCost(current.id, item.unitCost)
                insertStockMovement(
                    StockMovementEntity(
                        productId = current.id,
                        productName = current.name,
                        type = StockMovementType.PURCHASE.name,
                        delta = item.quantity,
                        stockAfter = updatedStock,
                        note = "PO ${purchase.invoiceNumber} (${purchase.supplierName})",
                        timestamp = purchase.timestamp
                    )
                )
            }
        }
        return purchaseId
    }

    // Atomic Save Pre-Order
    @Transaction
    suspend fun savePreOrder(po: PreOrderEntity, items: List<PreOrderItemEntity>): Long {
        val id = insertPreOrder(po)
        insertPreOrderItems(items.map { it.copy(id = 0, preOrderId = id) })
        return id
    }

    // Atomic Start Canvas Session (Deduct stock from store to salesman)
    @Transaction
    suspend fun startCanvasSession(session: CanvasSessionEntity, items: List<CanvasItemEntity>): Long {
        val id = insertCanvasSession(session)
        val linked = items.map { it.copy(id = 0, sessionId = id) }
        insertCanvasItems(linked)
        linked.forEach { item ->
            applyStockDeltaForItem(
                productId = item.productId,
                variantId = null,
                delta = -item.qtyTaken,
                movementType = StockMovementType.CANVAS_OUT,
                note = "Kanvas ${session.salesmanName} (${session.routeName})",
                timestamp = session.openedAt
            )
        }
        return id
    }

    // Atomic Close Canvas Session (Return remaining qty to store stock)
    @Transaction
    suspend fun closeCanvasSession(
        sessionId: Long,
        soldByItemId: Map<Long, Int>,
        cashCollected: Long,
        nonCashCollected: Long,
        note: String
    ) {
        val record = getCanvasSessionWithItems(sessionId) ?: return
        if (record.session.status == "CLOSED") return
        val now = System.currentTimeMillis()
        record.items.forEach { item ->
            val sold = (soldByItemId[item.id] ?: item.qtySold).coerceIn(0, item.qtyTaken)
            val returned = (item.qtyTaken - sold).coerceAtLeast(0)
            updateCanvasItem(item.copy(qtySold = sold, qtyReturned = returned))
            if (returned > 0) {
                applyStockDeltaForItem(
                    productId = item.productId,
                    variantId = null,
                    delta = returned,
                    movementType = StockMovementType.CANVAS_RETURN,
                    note = "Sisa Kanvas ${record.session.salesmanName}",
                    timestamp = now
                )
            }
        }
        updateCanvasSession(
            record.session.copy(
                status = "CLOSED",
                cashCollected = cashCollected,
                nonCashCollected = nonCashCollected,
                note = note.trim(),
                closedAt = now
            )
        )
    }

    // Atomic Stock Adjustment
    @Transaction
    suspend fun adjustStock(
        productId: Long,
        delta: Int,
        type: StockMovementType,
        note: String
    ) {
        val current = getProductById(productId) ?: return
        val newStock = (current.stock + delta).coerceAtLeast(0)
        val actualDelta = newStock - current.stock
        setProductStock(productId, newStock)
        insertStockMovement(
            StockMovementEntity(
                productId = productId,
                productName = current.name,
                type = type.name,
                delta = actualDelta,
                stockAfter = newStock,
                note = note.ifBlank { type.label },
                timestamp = System.currentTimeMillis()
            )
        )
    }
}
