package com.example.data.ecosystem

import androidx.room.Entity
import androidx.room.PrimaryKey

// ==================== 1. NAYSOFT F&B ====================
enum class TableStatus(val label: String) {
    EMPTY("Kosong"),
    OCCUPIED("Terisi"),
    BILL_REQUESTED("Minta Bill");

    companion object {
        fun safe(v: String) = entries.firstOrNull { it.name == v } ?: EMPTY
    }
}

enum class KitchenStatus(val label: String) {
    QUEUED("Antre"),
    COOKING("Dimasak"),
    READY("Siap Saji"),
    SERVED("Disajikan");

    companion object {
        fun safe(v: String) = entries.firstOrNull { it.name == v } ?: QUEUED
    }
}

@Entity(tableName = "eco_fnb_tables")
data class DiningTableEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val capacity: Int = 4,
    val area: String = "Indoor",
    val status: String = TableStatus.EMPTY.name,
    val guestName: String = "",
    val activeAmount: Long = 0L,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "eco_fnb_kitchen_orders")
data class KitchenOrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orderNumber: String,
    val tableName: String,
    val itemsSummary: String,
    val note: String = "",
    val totalAmount: Long = 0L,
    val status: String = KitchenStatus.QUEUED.name,
    val createdAt: Long = System.currentTimeMillis()
)

// ==================== 2. NAYSOFT BENGKEL ====================
enum class WoStatus(val label: String) {
    WAITING("Antre"),
    PROGRESS("Dikerjakan"),
    READY("Siap Ambil"),
    PAID("Lunas");

    companion object {
        fun safe(v: String) = entries.firstOrNull { it.name == v } ?: WAITING
    }
}

@Entity(tableName = "eco_workshop_orders")
data class WorkshopOrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val woNumber: String,
    val plateNumber: String,
    val vehicleName: String,
    val customerName: String,
    val customerPhone: String = "",
    val complaint: String,
    val spareparts: String = "",
    val mechanicName: String = "Mekanik Umum",
    val laborCost: Long = 0L,
    val partsCost: Long = 0L,
    val status: String = WoStatus.WAITING.name,
    val createdAt: Long = System.currentTimeMillis()
) {
    val totalCost: Long get() = laborCost + partsCost
}

// ==================== 3. NAYSOFT LAUNDRY ====================
enum class LaundryStatus(val label: String, val step: Int) {
    QUEUE("Antre", 0),
    WASHING("Cuci", 1),
    IRONING("Setrika", 2),
    READY("Siap Ambil", 3),
    DONE("Selesai", 4);

    fun next(): LaundryStatus = when (this) {
        QUEUE -> WASHING
        WASHING -> IRONING
        IRONING -> READY
        READY -> DONE
        DONE -> DONE
    }

    companion object {
        fun safe(v: String) = entries.firstOrNull { it.name == v } ?: QUEUE
    }
}

@Entity(tableName = "eco_laundry_orders")
data class LaundryOrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ticketNo: String,
    val customerName: String,
    val customerPhone: String = "",
    val serviceMode: String = "KILOAN", // KILOAN or SATUAN
    val itemDescription: String,
    val quantity: Double = 1.0,
    val pricePerUnit: Long = 7000L,
    val totalAmount: Long = 0L,
    val isPaid: Boolean = false,
    val status: String = LaundryStatus.QUEUE.name,
    val dueAt: Long = System.currentTimeMillis() + 86_400_000L,
    val createdAt: Long = System.currentTimeMillis()
)

// ==================== 4. NAYSOFT CARE ====================
@Entity(tableName = "eco_care_staff")
data class CareStaffEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val specialty: String = "Haircut & Styling",
    val commissionPercent: Int = 35,
    val shiftActive: Boolean = true
)

@Entity(tableName = "eco_care_bookings")
data class CareBookingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val customerName: String,
    val customerPhone: String = "",
    val serviceName: String,
    val staffId: Long = 0,
    val staffName: String,
    val commissionPercent: Int = 35,
    val price: Long = 0L,
    val commissionAmount: Long = 0L,
    val status: String = "WAITING", // WAITING, IN_SERVICE, DONE
    val createdAt: Long = System.currentTimeMillis()
)

// ==================== 5. NAYSOFT CELL ====================
@Entity(tableName = "eco_cell_wallets")
data class CellWalletEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: String = "CASH", // CASH, PULSA, BANK, EWALLET
    val balance: Long = 0L
)

@Entity(tableName = "eco_cell_members")
data class CellMemberEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phone: String = "",
    val points: Int = 0,
    val debtBalance: Long = 0L
)

@Entity(tableName = "eco_cell_transactions")
data class CellTransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val txType: String, // PULSA, PPOB, BRILINK_TARIK, BRILINK_TRANSFER, AKSESORIS
    val provider: String,
    val targetNumber: String = "",
    val walletId: Long = 0,
    val walletName: String = "",
    val costAmount: Long = 0L,
    val sellAmount: Long = 0L,
    val adminFee: Long = 0L,
    val customerName: String = "Pelanggan Umum",
    val isDebt: Boolean = false,
    val pointsEarned: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
) {
    val profit: Long get() = (sellAmount + adminFee - costAmount).coerceAtLeast(0L)
}

// ==================== 6. NAYSOFT CRAFT ====================
@Entity(tableName = "eco_craft_materials")
data class CraftMaterialEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val unit: String = "pcs",
    val stockQty: Double = 0.0,
    val minStock: Double = 5.0,
    val costPerUnit: Long = 0L
)

@Entity(tableName = "eco_craft_recipes")
data class CraftRecipeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val productName: String,
    val category: String = "Buket",
    val sellPrice: Long = 0L,
    val packagingCost: Long = 0L,
    val laborCost: Long = 0L,
    val materialCostTotal: Long = 0L,
    val hppTotal: Long = 0L
)

@Entity(tableName = "eco_craft_recipe_ingredients")
data class CraftRecipeIngredientEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val recipeId: Long,
    val materialId: Long,
    val materialName: String,
    val qtyNeeded: Double,
    val unit: String,
    val unitCost: Long
)

@Entity(tableName = "eco_craft_orders")
data class CraftOrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orderNo: String,
    val recipeId: Long,
    val productName: String,
    val customerName: String,
    val quantity: Int = 1,
    val totalPrice: Long = 0L,
    val totalHpp: Long = 0L,
    val status: String = "PRODUCTION", // PRODUCTION, READY, DELIVERED
    val createdAt: Long = System.currentTimeMillis()
)

// ==================== 7. NAYSOFT RENT ====================
@Entity(tableName = "eco_rent_units")
data class RentUnitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val code: String,
    val name: String,
    val category: String = "Motor", // Motor, Kamera, Camping, PS, Karaoke
    val dailyRate: Long = 0L,
    val lateFeePerDay: Long = 0L,
    val defaultDeposit: Long = 0L,
    val status: String = "AVAILABLE" // AVAILABLE, RENTED, MAINTENANCE
)

@Entity(tableName = "eco_rent_bookings")
data class RentBookingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val unitId: Long,
    val unitName: String,
    val unitCategory: String = "Motor",
    val renterName: String,
    val renterPhone: String = "",
    val idCardType: String = "KTP",
    val days: Int = 1,
    val startAt: Long = System.currentTimeMillis(),
    val dueAt: Long = System.currentTimeMillis() + 86_400_000L,
    val returnedAt: Long? = null,
    val rentalFee: Long = 0L,
    val depositAmount: Long = 0L,
    val lateFeeAmount: Long = 0L,
    val status: String = "ACTIVE" // ACTIVE, RETURNED
)
