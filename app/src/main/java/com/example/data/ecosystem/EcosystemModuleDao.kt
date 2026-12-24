package com.example.data.ecosystem

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

data class EcoSaleLine(
    val product: EcoProductEntity,
    val qty: Int
)

@Dao
interface EcosystemModuleDao {

    // ===== Categories =====
    @Query("SELECT * FROM eco_mod_categories WHERE moduleCode = :module ORDER BY name ASC")
    fun observeCategories(module: String): Flow<List<EcoCategoryEntity>>

    @Query("SELECT COUNT(*) FROM eco_mod_categories WHERE moduleCode = :module")
    suspend fun countCategories(module: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCategory(item: EcoCategoryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategories(items: List<EcoCategoryEntity>)

    @Query("DELETE FROM eco_mod_categories WHERE id = :id")
    suspend fun deleteCategory(id: Long)

    // ===== Products =====
    @Query("SELECT * FROM eco_mod_products WHERE moduleCode = :module ORDER BY name ASC")
    fun observeProducts(module: String): Flow<List<EcoProductEntity>>

    @Query("SELECT * FROM eco_mod_products WHERE id = :id LIMIT 1")
    suspend fun getProductById(id: Long): EcoProductEntity?

    @Query("SELECT COUNT(*) FROM eco_mod_products WHERE moduleCode = :module")
    suspend fun countProducts(module: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProduct(item: EcoProductEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProducts(items: List<EcoProductEntity>)

    @Query("DELETE FROM eco_mod_products WHERE id = :id")
    suspend fun deleteProduct(id: Long)

    @Transaction
    suspend fun saveProductWithPriceNote(product: EcoProductEntity, note: String = "") {
        val existing = if (product.id > 0) getProductById(product.id) else null
        upsertProduct(product.copy(updatedAt = System.currentTimeMillis()))
        if (existing != null && (existing.costPrice != product.costPrice || existing.sellPrice != product.sellPrice)) {
            insertPriceNote(
                EcoPriceNoteEntity(
                    moduleCode = product.moduleCode,
                    productName = product.name,
                    oldCost = existing.costPrice,
                    newCost = product.costPrice,
                    oldSell = existing.sellPrice,
                    newSell = product.sellPrice,
                    note = note.ifBlank { "Pembaruan harga produk" }
                )
            )
        } else if (existing == null && note.isNotBlank()) {
            insertPriceNote(
                EcoPriceNoteEntity(
                    moduleCode = product.moduleCode,
                    productName = product.name,
                    oldCost = 0L,
                    newCost = product.costPrice,
                    oldSell = 0L,
                    newSell = product.sellPrice,
                    note = note
                )
            )
        }
    }

    // ===== Customers =====
    @Query("SELECT * FROM eco_mod_customers WHERE moduleCode = :module ORDER BY name ASC")
    fun observeCustomers(module: String): Flow<List<EcoCustomerEntity>>

    @Query("SELECT COUNT(*) FROM eco_mod_customers WHERE moduleCode = :module")
    suspend fun countCustomers(module: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCustomer(item: EcoCustomerEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomers(items: List<EcoCustomerEntity>)

    @Query("DELETE FROM eco_mod_customers WHERE id = :id")
    suspend fun deleteCustomer(id: Long)

    // ===== Suppliers =====
    @Query("SELECT * FROM eco_mod_suppliers WHERE moduleCode = :module ORDER BY name ASC")
    fun observeSuppliers(module: String): Flow<List<EcoSupplierEntity>>

    @Query("SELECT COUNT(*) FROM eco_mod_suppliers WHERE moduleCode = :module")
    suspend fun countSuppliers(module: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSupplier(item: EcoSupplierEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSuppliers(items: List<EcoSupplierEntity>)

    @Query("DELETE FROM eco_mod_suppliers WHERE id = :id")
    suspend fun deleteSupplier(id: Long)

    // ===== Purchases =====
    @Query("SELECT * FROM eco_mod_purchases WHERE moduleCode = :module ORDER BY createdAt DESC")
    fun observePurchases(module: String): Flow<List<EcoPurchaseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPurchase(item: EcoPurchaseEntity)

    @Query("DELETE FROM eco_mod_purchases WHERE id = :id")
    suspend fun deletePurchase(id: Long)

    @Transaction
    suspend fun recordPurchaseAtomic(purchase: EcoPurchaseEntity, recordAsExpense: Boolean) {
        insertPurchase(purchase)
        val pid = purchase.productId
        if (pid != null && pid > 0L) {
            val product = getProductById(pid)
            if (product != null && product.trackStock) {
                upsertProduct(
                    product.copy(
                        stockQty = product.stockQty + purchase.qty,
                        costPrice = if (purchase.unitCost > 0L) purchase.unitCost else product.costPrice,
                        updatedAt = System.currentTimeMillis()
                    )
                )
            }
        }
        if (recordAsExpense && purchase.totalCost > 0L) {
            insertExpense(
                EcoExpenseEntity(
                    moduleCode = purchase.moduleCode,
                    category = "Pembelian Stok",
                    description = "Beli ${purchase.productName} (${purchase.supplierName})",
                    amount = purchase.totalCost
                )
            )
        }
    }

    // ===== Consignments =====
    @Query("SELECT * FROM eco_mod_consignments WHERE moduleCode = :module ORDER BY createdAt DESC")
    fun observeConsignments(module: String): Flow<List<EcoConsignmentEntity>>

    @Query("SELECT COUNT(*) FROM eco_mod_consignments WHERE moduleCode = :module")
    suspend fun countConsignments(module: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertConsignment(item: EcoConsignmentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConsignments(items: List<EcoConsignmentEntity>)

    @Query("DELETE FROM eco_mod_consignments WHERE id = :id")
    suspend fun deleteConsignment(id: Long)

    // ===== Price Notes =====
    @Query("SELECT * FROM eco_mod_price_notes WHERE moduleCode = :module ORDER BY createdAt DESC")
    fun observePriceNotes(module: String): Flow<List<EcoPriceNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPriceNote(item: EcoPriceNoteEntity)

    @Query("DELETE FROM eco_mod_price_notes WHERE id = :id")
    suspend fun deletePriceNote(id: Long)

    // ===== Expenses =====
    @Query("SELECT * FROM eco_mod_expenses WHERE moduleCode = :module ORDER BY createdAt DESC")
    fun observeExpenses(module: String): Flow<List<EcoExpenseEntity>>

    @Query("SELECT COUNT(*) FROM eco_mod_expenses WHERE moduleCode = :module")
    suspend fun countExpenses(module: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(item: EcoExpenseEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpenses(items: List<EcoExpenseEntity>)

    @Query("DELETE FROM eco_mod_expenses WHERE id = :id")
    suspend fun deleteExpense(id: Long)

    // ===== Orders / Pre-Orders =====
    @Query("SELECT * FROM eco_mod_orders WHERE moduleCode = :module ORDER BY pickupDateMillis ASC")
    fun observeOrders(module: String): Flow<List<EcoOrderEntity>>

    @Query("SELECT COUNT(*) FROM eco_mod_orders WHERE moduleCode = :module")
    suspend fun countOrders(module: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertOrder(item: EcoOrderEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrders(items: List<EcoOrderEntity>)

    @Query("DELETE FROM eco_mod_orders WHERE id = :id")
    suspend fun deleteOrder(id: Long)

    // ===== Employees =====
    @Query("SELECT * FROM eco_mod_employees WHERE moduleCode = :module ORDER BY name ASC")
    fun observeEmployees(module: String): Flow<List<EcoEmployeeEntity>>

    @Query("SELECT COUNT(*) FROM eco_mod_employees WHERE moduleCode = :module")
    suspend fun countEmployees(module: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEmployee(item: EcoEmployeeEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEmployees(items: List<EcoEmployeeEntity>)

    @Query("DELETE FROM eco_mod_employees WHERE id = :id")
    suspend fun deleteEmployee(id: Long)

    // ===== Transactions =====
    @Query("SELECT * FROM eco_mod_transactions WHERE moduleCode = :module ORDER BY createdAt DESC")
    fun observeTransactions(module: String): Flow<List<EcoTransactionEntity>>

    @Query("SELECT COUNT(*) FROM eco_mod_transactions WHERE moduleCode = :module")
    suspend fun countTransactions(module: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(item: EcoTransactionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransactions(items: List<EcoTransactionEntity>)

    @Query("DELETE FROM eco_mod_transactions WHERE id = :id")
    suspend fun deleteTransaction(id: Long)

    @Transaction
    suspend fun commitSaleAtomic(tx: EcoTransactionEntity, lines: List<EcoSaleLine>) {
        insertTransaction(tx)
        lines.forEach { line ->
            val current = getProductById(line.product.id)
            if (current != null && current.trackStock) {
                val newQty = (current.stockQty - line.qty).coerceAtLeast(0.0)
                upsertProduct(current.copy(stockQty = newQty, updatedAt = System.currentTimeMillis()))
            }
        }
    }

    // ===== Module Settings =====
    @Query("SELECT * FROM eco_mod_settings WHERE moduleCode = :module LIMIT 1")
    fun observeModuleSettings(module: String): Flow<EcoModuleSettingsEntity?>

    @Query("SELECT * FROM eco_mod_settings WHERE moduleCode = :module LIMIT 1")
    suspend fun getModuleSettings(module: String): EcoModuleSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertModuleSettings(item: EcoModuleSettingsEntity)

    // ===== Rent On-site Sessions =====
    @Query("SELECT * FROM eco_rent_onsite_sessions WHERE moduleCode = :module ORDER BY stationType ASC, stationName ASC")
    fun observeOnsiteSessions(module: String): Flow<List<EcoOnsiteSessionEntity>>

    @Query("SELECT COUNT(*) FROM eco_rent_onsite_sessions")
    suspend fun countOnsiteSessions(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertOnsiteSession(item: EcoOnsiteSessionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOnsiteSessions(items: List<EcoOnsiteSessionEntity>)

    @Query("DELETE FROM eco_rent_onsite_sessions WHERE id = :id")
    suspend fun deleteOnsiteSession(id: Long)

    // ===== Standalone Module Raw Materials (FnB, etc.) =====
    @Query("SELECT * FROM eco_mod_raw_materials WHERE moduleCode = :module ORDER BY name ASC")
    fun observeRawMaterials(module: String): Flow<List<EcoRawMaterialEntity>>

    @Query("SELECT COUNT(*) FROM eco_mod_raw_materials WHERE moduleCode = :module")
    suspend fun countRawMaterials(module: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRawMaterial(item: EcoRawMaterialEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRawMaterials(items: List<EcoRawMaterialEntity>)

    @Query("DELETE FROM eco_mod_raw_materials WHERE id = :id")
    suspend fun deleteRawMaterial(id: Long)

    // ===== Standalone Cell Phone Repairs =====
    @Query("SELECT * FROM eco_cell_repairs ORDER BY createdAt DESC")
    fun observeCellRepairs(): Flow<List<CellRepairEntity>>

    @Query("SELECT COUNT(*) FROM eco_cell_repairs")
    suspend fun countCellRepairs(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCellRepair(item: CellRepairEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCellRepairs(items: List<CellRepairEntity>)

    @Query("DELETE FROM eco_cell_repairs WHERE id = :id")
    suspend fun deleteCellRepair(id: Long)
}
