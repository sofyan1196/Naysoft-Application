package com.example.data.ecosystem

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface EcosystemDao {

    // ===== F&B =====
    @Query("SELECT * FROM eco_fnb_tables ORDER BY id ASC")
    fun observeTables(): Flow<List<DiningTableEntity>>

    @Query("SELECT COUNT(*) FROM eco_fnb_tables")
    suspend fun countTables(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTables(items: List<DiningTableEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTable(item: DiningTableEntity)

    @Delete
    suspend fun deleteTable(item: DiningTableEntity)

    @Query("SELECT * FROM eco_fnb_kitchen_orders ORDER BY createdAt DESC")
    fun observeKitchenOrders(): Flow<List<KitchenOrderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertKitchenOrders(items: List<KitchenOrderEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertKitchenOrder(item: KitchenOrderEntity)

    @Delete
    suspend fun deleteKitchenOrder(item: KitchenOrderEntity)

    // ===== Bengkel =====
    @Query("SELECT * FROM eco_workshop_orders ORDER BY createdAt DESC")
    fun observeWorkshopOrders(): Flow<List<WorkshopOrderEntity>>

    @Query("SELECT COUNT(*) FROM eco_workshop_orders")
    suspend fun countWorkshopOrders(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkshopOrders(items: List<WorkshopOrderEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWorkshopOrder(item: WorkshopOrderEntity)

    @Delete
    suspend fun deleteWorkshopOrder(item: WorkshopOrderEntity)

    // ===== Laundry =====
    @Query("SELECT * FROM eco_laundry_orders ORDER BY createdAt DESC")
    fun observeLaundryOrders(): Flow<List<LaundryOrderEntity>>

    @Query("SELECT COUNT(*) FROM eco_laundry_orders")
    suspend fun countLaundryOrders(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLaundryOrders(items: List<LaundryOrderEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLaundryOrder(item: LaundryOrderEntity)

    @Delete
    suspend fun deleteLaundryOrder(item: LaundryOrderEntity)

    // ===== Care =====
    @Query("SELECT * FROM eco_care_staff ORDER BY id ASC")
    fun observeCareStaff(): Flow<List<CareStaffEntity>>

    @Query("SELECT COUNT(*) FROM eco_care_staff")
    suspend fun countCareStaff(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCareStaff(items: List<CareStaffEntity>): List<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCareStaff(item: CareStaffEntity)

    @Delete
    suspend fun deleteCareStaff(item: CareStaffEntity)

    @Query("SELECT * FROM eco_care_bookings ORDER BY createdAt DESC")
    fun observeCareBookings(): Flow<List<CareBookingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCareBookings(items: List<CareBookingEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCareBooking(item: CareBookingEntity)

    @Delete
    suspend fun deleteCareBooking(item: CareBookingEntity)

    // ===== Cell =====
    @Query("SELECT * FROM eco_cell_wallets ORDER BY id ASC")
    fun observeCellWallets(): Flow<List<CellWalletEntity>>

    @Query("SELECT * FROM eco_cell_wallets WHERE id = :id LIMIT 1")
    suspend fun getCellWalletById(id: Long): CellWalletEntity?

    @Query("SELECT COUNT(*) FROM eco_cell_wallets")
    suspend fun countCellWallets(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCellWallets(items: List<CellWalletEntity>): List<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCellWallet(item: CellWalletEntity)

    @Query("SELECT * FROM eco_cell_members ORDER BY points DESC, name ASC")
    fun observeCellMembers(): Flow<List<CellMemberEntity>>

    @Query("SELECT * FROM eco_cell_members WHERE id = :id LIMIT 1")
    suspend fun getCellMemberById(id: Long): CellMemberEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCellMembers(items: List<CellMemberEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCellMember(item: CellMemberEntity)

    @Query("SELECT * FROM eco_cell_transactions ORDER BY createdAt DESC")
    fun observeCellTransactions(): Flow<List<CellTransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCellTransactions(items: List<CellTransactionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCellTransaction(item: CellTransactionEntity)

    @Delete
    suspend fun deleteCellTransaction(item: CellTransactionEntity)

    @Delete
    suspend fun deleteCellMember(item: CellMemberEntity)

    @Transaction
    suspend fun transferWalletBalance(fromWalletId: Long, toWalletId: Long, amount: Long) {
        if (amount <= 0L || fromWalletId == toWalletId) return
        val from = getCellWalletById(fromWalletId) ?: return
        val to = getCellWalletById(toWalletId) ?: return
        val actual = amount.coerceAtMost(from.balance)
        if (actual <= 0L) return
        upsertCellWallet(from.copy(balance = from.balance - actual))
        upsertCellWallet(to.copy(balance = to.balance + actual))
    }

    @Transaction
    suspend fun settleMemberDebtAtomic(memberId: Long, amount: Long, receiverWalletId: Long?) {
        val member = getCellMemberById(memberId) ?: return
        val actual = amount.coerceIn(0L, member.debtBalance)
        if (actual <= 0L) return
        upsertCellMember(member.copy(debtBalance = member.debtBalance - actual))
        if (receiverWalletId != null) {
            val w = getCellWalletById(receiverWalletId)
            if (w != null) upsertCellWallet(w.copy(balance = w.balance + actual))
        }
    }

    @Transaction
    suspend fun recordCellTransactionAtomic(
        tx: CellTransactionEntity,
        memberId: Long?,
        createMemberIfNamed: String? = null
    ) {
        insertCellTransaction(tx)
        val wallet = getCellWalletById(tx.walletId)
        if (wallet != null) {
            // For BRILINK_TARIK, customer takes cash out while agent's bank/ewallet balance increases;
            // for all other types (PULSA, PPOB, BRILINK_TRANSFER, AKSESORIS), costAmount is deducted from chosen wallet.
            val newBal = when (tx.txType) {
                "BRILINK_TARIK" -> wallet.balance + tx.sellAmount + tx.adminFee
                else -> (wallet.balance - tx.costAmount).coerceAtLeast(0L)
            }
            upsertCellWallet(wallet.copy(balance = newBal))
        }
        if (memberId != null) {
            val member = getCellMemberById(memberId)
            if (member != null) {
                upsertCellMember(
                    member.copy(
                        points = member.points + tx.pointsEarned,
                        debtBalance = if (tx.isDebt) member.debtBalance + tx.sellAmount + tx.adminFee else member.debtBalance
                    )
                )
            }
        } else if (tx.isDebt && !createMemberIfNamed.isNullOrBlank()) {
            upsertCellMember(
                CellMemberEntity(
                    name = createMemberIfNamed.trim(),
                    points = tx.pointsEarned,
                    debtBalance = tx.sellAmount + tx.adminFee
                )
            )
        }
    }

    // ===== Craft =====
    @Query("SELECT * FROM eco_craft_materials ORDER BY name ASC")
    fun observeCraftMaterials(): Flow<List<CraftMaterialEntity>>

    @Query("SELECT * FROM eco_craft_materials WHERE id = :id LIMIT 1")
    suspend fun getCraftMaterialById(id: Long): CraftMaterialEntity?

    @Query("SELECT COUNT(*) FROM eco_craft_materials")
    suspend fun countCraftMaterials(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCraftMaterials(items: List<CraftMaterialEntity>): List<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCraftMaterial(item: CraftMaterialEntity)

    @Delete
    suspend fun deleteCraftMaterial(item: CraftMaterialEntity)

    @Query("SELECT * FROM eco_craft_recipes ORDER BY id DESC")
    fun observeCraftRecipes(): Flow<List<CraftRecipeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCraftRecipe(item: CraftRecipeEntity): Long

    @Delete
    suspend fun deleteCraftRecipe(item: CraftRecipeEntity)

    @Query("SELECT * FROM eco_craft_recipe_ingredients")
    fun observeCraftIngredients(): Flow<List<CraftRecipeIngredientEntity>>

    @Query("SELECT * FROM eco_craft_recipe_ingredients WHERE recipeId = :recipeId")
    suspend fun getIngredientsForRecipe(recipeId: Long): List<CraftRecipeIngredientEntity>

    @Query("DELETE FROM eco_craft_recipe_ingredients WHERE recipeId = :recipeId")
    suspend fun deleteIngredientsForRecipe(recipeId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCraftIngredients(items: List<CraftRecipeIngredientEntity>)

    @Transaction
    suspend fun saveCraftRecipeWithIngredients(
        recipe: CraftRecipeEntity,
        ingredients: List<CraftRecipeIngredientEntity>
    ) {
        val matTotal = ingredients.sumOf { (it.qtyNeeded * it.unitCost).toLong() }
        val finalRecipe = recipe.copy(
            materialCostTotal = matTotal,
            hppTotal = matTotal + recipe.packagingCost + recipe.laborCost
        )
        val recId = insertCraftRecipe(finalRecipe)
        deleteIngredientsForRecipe(recId)
        insertCraftIngredients(ingredients.map { it.copy(id = 0, recipeId = recId) })
    }

    @Query("SELECT * FROM eco_craft_orders ORDER BY createdAt DESC")
    fun observeCraftOrders(): Flow<List<CraftOrderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCraftOrders(items: List<CraftOrderEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCraftOrder(item: CraftOrderEntity)

    @Delete
    suspend fun deleteCraftOrder(item: CraftOrderEntity)

    @Transaction
    suspend fun createCraftOrderDeductMaterials(order: CraftOrderEntity) {
        upsertCraftOrder(order)
        val ingredients = getIngredientsForRecipe(order.recipeId)
        ingredients.forEach { ing ->
            val mat = getCraftMaterialById(ing.materialId)
            if (mat != null) {
                val deducted = (mat.stockQty - ing.qtyNeeded * order.quantity).coerceAtLeast(0.0)
                upsertCraftMaterial(mat.copy(stockQty = deducted))
            }
        }
    }

    // ===== Rent =====
    @Query("SELECT * FROM eco_rent_units ORDER BY category ASC, name ASC")
    fun observeRentUnits(): Flow<List<RentUnitEntity>>

    @Query("SELECT * FROM eco_rent_units WHERE id = :id LIMIT 1")
    suspend fun getRentUnitById(id: Long): RentUnitEntity?

    @Query("SELECT COUNT(*) FROM eco_rent_units")
    suspend fun countRentUnits(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRentUnits(items: List<RentUnitEntity>): List<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRentUnit(item: RentUnitEntity)

    @Delete
    suspend fun deleteRentUnit(item: RentUnitEntity)

    @Query("SELECT * FROM eco_rent_bookings ORDER BY startAt DESC")
    fun observeRentBookings(): Flow<List<RentBookingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRentBookings(items: List<RentBookingEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRentBooking(item: RentBookingEntity)

    @Delete
    suspend fun deleteRentBooking(item: RentBookingEntity)

    @Transaction
    suspend fun startRentalAtomic(booking: RentBookingEntity) {
        upsertRentBooking(booking)
        val unit = getRentUnitById(booking.unitId)
        if (unit != null) {
            upsertRentUnit(unit.copy(status = "RENTED"))
        }
    }

    @Transaction
    suspend fun returnRentalAtomic(booking: RentBookingEntity, lateFee: Long) {
        upsertRentBooking(
            booking.copy(
                status = "RETURNED",
                returnedAt = System.currentTimeMillis(),
                lateFeeAmount = lateFee
            )
        )
        val unit = getRentUnitById(booking.unitId)
        if (unit != null) {
            upsertRentUnit(unit.copy(status = "AVAILABLE"))
        }
    }
}
