package com.example.data.ecosystem

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "eco_mod_categories",
    indices = [Index("moduleCode")]
)
data class EcoCategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val moduleCode: String,
    val name: String
)

@Entity(
    tableName = "eco_mod_products",
    indices = [Index("moduleCode")]
)
data class EcoProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val moduleCode: String,
    val name: String,
    val sku: String = "",
    val categoryName: String = "Umum",
    val costPrice: Long = 0L,
    val sellPrice: Long = 0L,
    val stockQty: Double = 0.0,
    val minStock: Double = 5.0,
    val unit: String = "pcs",
    val trackStock: Boolean = true,
    val expiryDateMillis: Long? = null,
    val updatedAt: Long = System.currentTimeMillis()
) {
    val isLoss: Boolean get() = costPrice > 0L && sellPrice < costPrice
    val isLowStock: Boolean get() = trackStock && stockQty <= minStock
    fun isNearExpiry(now: Long = System.currentTimeMillis()): Boolean {
        val exp = expiryDateMillis ?: return false
        val thirtyDaysMs = 30L * 86_400_000L
        return exp - now <= thirtyDaysMs
    }
}

@Entity(
    tableName = "eco_mod_customers",
    indices = [Index("moduleCode")]
)
data class EcoCustomerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val moduleCode: String,
    val name: String,
    val phone: String = "",
    val note: String = "",
    val debtAmount: Long = 0L,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "eco_mod_suppliers",
    indices = [Index("moduleCode")]
)
data class EcoSupplierEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val moduleCode: String,
    val name: String,
    val phone: String = "",
    val address: String = "",
    val note: String = ""
)

@Entity(
    tableName = "eco_mod_purchases",
    indices = [Index("moduleCode")]
)
data class EcoPurchaseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val moduleCode: String,
    val supplierName: String,
    val productId: Long? = null,
    val productName: String,
    val qty: Double = 1.0,
    val unitCost: Long = 0L,
    val totalCost: Long = 0L,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "eco_mod_consignments",
    indices = [Index("moduleCode")]
)
data class EcoConsignmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val moduleCode: String,
    val ownerName: String,
    val productName: String,
    val initialQty: Int = 0,
    val soldQty: Int = 0,
    val costPrice: Long = 0L,
    val sellPrice: Long = 0L,
    val settled: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
) {
    val remainingQty: Int get() = (initialQty - soldQty).coerceAtLeast(0)
    val payableAmount: Long get() = soldQty * costPrice
}

@Entity(
    tableName = "eco_mod_price_notes",
    indices = [Index("moduleCode")]
)
data class EcoPriceNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val moduleCode: String,
    val productName: String,
    val oldCost: Long = 0L,
    val newCost: Long = 0L,
    val oldSell: Long = 0L,
    val newSell: Long = 0L,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "eco_mod_expenses",
    indices = [Index("moduleCode")]
)
data class EcoExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val moduleCode: String,
    val category: String = "Operasional",
    val description: String,
    val amount: Long = 0L,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "eco_mod_orders",
    indices = [Index("moduleCode")]
)
data class EcoOrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val moduleCode: String,
    val orderNo: String,
    val customerName: String,
    val customerPhone: String = "",
    val itemsSummary: String,
    val totalAmount: Long = 0L,
    val dpAmount: Long = 0L,
    val pickupDateMillis: Long = System.currentTimeMillis(),
    val status: String = "PENDING", // PENDING, READY, DONE
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "eco_mod_employees",
    indices = [Index("moduleCode")]
)
data class EcoEmployeeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val moduleCode: String,
    val name: String,
    val role: String = "Kasir",
    val phone: String = "",
    val commissionPercent: Int = 0,
    val shiftActive: Boolean = true
)

@Entity(
    tableName = "eco_mod_transactions",
    indices = [Index("moduleCode")]
)
data class EcoTransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val moduleCode: String,
    val receiptNo: String,
    val customerName: String = "Umum",
    val itemsSummary: String,
    val itemCount: Int = 1,
    val paymentMethod: String = "Tunai",
    val totalAmount: Long = 0L,
    val totalCost: Long = 0L,
    val paidAmount: Long = 0L,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
) {
    val profit: Long get() = totalAmount - totalCost
}

@Entity(tableName = "eco_mod_settings")
data class EcoModuleSettingsEntity(
    @PrimaryKey val moduleCode: String,
    val storeName: String,
    val address: String = "",
    val phone: String = "",
    val receiptFooter: String = "Terima kasih atas kunjungan Anda!",
    val taxPercent: Double = 0.0
)

@Entity(
    tableName = "eco_rent_onsite_sessions",
    indices = [Index("moduleCode")]
)
data class EcoOnsiteSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val moduleCode: String = "RENT",
    val stationName: String,
    val stationType: String = "PS", // PS, Karaoke, Billiard, Studio
    val hourlyRate: Long = 20000L,
    val guestName: String = "",
    val startedAt: Long? = null,
    val active: Boolean = false
)

// ==================== STANDALONE RAW MATERIALS (FnB / Modules) ====================
@Entity(
    tableName = "eco_mod_raw_materials",
    indices = [Index("moduleCode")]
)
data class EcoRawMaterialEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val moduleCode: String = "FNB",
    val name: String,
    val unit: String = "kg",
    val stockQty: Double = 0.0,
    val minStock: Double = 5.0,
    val costPerUnit: Long = 0L,
    val updatedAt: Long = System.currentTimeMillis()
) {
    val isLow: Boolean get() = stockQty <= minStock
}

// ==================== STANDALONE CELL PHONE REPAIRS ====================
enum class CellRepairStatus(val label: String) {
    WAITING("Antre"),
    CHECKING("Dicek"),
    PROGRESS("Dikerjakan"),
    READY("Siap Ambil"),
    PAID("Selesai / Lunas");

    fun next(): CellRepairStatus = when (this) {
        WAITING -> CHECKING
        CHECKING -> PROGRESS
        PROGRESS -> READY
        READY -> PAID
        PAID -> PAID
    }

    companion object {
        fun safe(v: String) = entries.firstOrNull { it.name == v } ?: WAITING
    }
}

@Entity(
    tableName = "eco_cell_repairs",
    indices = [Index("moduleCode")]
)
data class CellRepairEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val moduleCode: String = "CELL",
    val ticketNo: String,
    val deviceBrand: String,
    val deviceModel: String,
    val imei: String = "",
    val customerName: String,
    val customerPhone: String = "",
    val issue: String,
    val partsUsed: String = "",
    val technician: String = "Teknisi",
    val laborCost: Long = 0L,
    val partsCost: Long = 0L,
    val status: String = CellRepairStatus.WAITING.name,
    val createdAt: Long = System.currentTimeMillis()
) {
    val totalCost: Long get() = laborCost + partsCost
}
