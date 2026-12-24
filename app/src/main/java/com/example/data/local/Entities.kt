package com.example.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

enum class PaymentMethod(val displayName: String, val shortLabel: String) {
    CASH("Tunai", "Tunai"),
    QRIS("QRIS", "QRIS"),
    GOPAY("GoPay", "GoPay"),
    DANA("DANA", "DANA"),
    OVO("OVO", "OVO"),
    SHOPEEPAY("ShopeePay", "ShopeePay"),
    TRANSFER("Transfer Bank", "Transfer"),
    DEBT("Kasbon / Piutang", "Kasbon");

    companion object {
        fun safeValueOf(raw: String): PaymentMethod =
            entries.firstOrNull { it.name == raw } ?: CASH
    }
}

enum class BusinessMode(val label: String, val description: String) {
    RETAIL_ONLY("Retail Saja", "Harga satuan eceran standar untuk toko umum & F&B."),
    RETAIL_WHOLESALE("Retail + Grosir", "Aktifkan harga grosir, harga bertingkat per qty & toggle mode di kasir.");

    companion object {
        fun safeValueOf(raw: String): BusinessMode =
            entries.firstOrNull { it.name == raw } ?: RETAIL_WHOLESALE
    }
}

enum class PricingMode(val label: String) {
    RETAIL("Retail"),
    WHOLESALE("Grosir")
}

enum class TransactionStatus(val label: String) {
    COMPLETED("Selesai"),
    VOID("Dibatalkan");

    companion object {
        fun safeValueOf(raw: String): TransactionStatus =
            entries.firstOrNull { it.name == raw } ?: COMPLETED
    }
}

enum class StockMovementType(val label: String) {
    SALE("Penjualan"),
    EDIT_NOTA("Revisi Nota"),
    VOID_RETURN("Batal Transaksi"),
    RESTOCK("Stok Masuk"),
    PURCHASE("Pembelian Supplier"),
    CONSIGNMENT_IN("Konsinyasi Masuk"),
    CONSIGNMENT_RETURN("Retur Konsinyasi"),
    CANVAS_OUT("Ambil Kanvas"),
    CANVAS_RETURN("Sisa Kanvas"),
    ADJUSTMENT("Koreksi Stok"),
    DAMAGE("Rusak / Hilang");

    companion object {
        fun safeValueOf(raw: String): StockMovementType =
            entries.firstOrNull { it.name == raw } ?: ADJUSTMENT
    }
}

enum class PromoType(val label: String) {
    REDEEM_CHEAP("Tebus Murah"),
    BUY_X_GET_Y("Beli X Gratis Y"),
    BULK_DISCOUNT("Diskon Massal");

    companion object {
        fun safeValueOf(raw: String): PromoType =
            entries.firstOrNull { it.name == raw } ?: BULK_DISCOUNT
    }
}

enum class PreOrderStatus(val label: String) {
    WAITING("Menunggu"),
    READY("Siap Diambil"),
    COMPLETED("Selesai"),
    CANCELLED("Batal");

    companion object {
        fun safeValueOf(raw: String): PreOrderStatus =
            entries.firstOrNull { it.name == raw } ?: WAITING
    }
}

enum class ExpenseSource(val label: String) {
    CASH_DRAWER("Kas Laci"),
    NON_CASH("Non-Tunai / Bank");

    companion object {
        fun safeValueOf(raw: String): ExpenseSource =
            entries.firstOrNull { it.name == raw } ?: CASH_DRAWER
    }
}

enum class CashierRole(val label: String) {
    OWNER("Pemilik"),
    CASHIER("Kasir");

    companion object {
        fun safeValueOf(raw: String): CashierRole =
            entries.firstOrNull { it.name == raw } ?: CASHIER
    }
}

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val iconKey: String,
    val sortOrder: Int = 0
)

@Entity(
    tableName = "products",
    indices = [Index("categoryId"), Index("sku")]
)
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val sku: String,
    val categoryId: Long,
    val sellPrice: Long,
    val wholesalePrice: Long = 0L,
    val costPrice: Long,
    val stock: Int,
    val minStock: Int = 5,
    val trackStock: Boolean = true, // false = Tanpa Stok (jasa / tak terbatas)
    val expiryDateMillis: Long? = null,
    val priceNote: String = "",
    val isBundle: Boolean = false,
    val hasVariants: Boolean = false,
    val unit: String = "porsi",
    val imageKey: String = "food_default",
    val customImageUri: String? = null,
    val description: String = "",
    val active: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
) {
    val isLowStock: Boolean get() = trackStock && !isBundle && stock <= minStock
    val isNearExpiry: Boolean
        get() {
            val exp = expiryDateMillis ?: return false
            val diffDays = (exp - System.currentTimeMillis()) / 86_400_000L
            return diffDays <= 30L
        }
    val isExpired: Boolean
        get() {
            val exp = expiryDateMillis ?: return false
            return exp < System.currentTimeMillis()
        }
}

@Entity(
    tableName = "product_variants",
    foreignKeys = [
        ForeignKey(
            entity = ProductEntity::class,
            parentColumns = ["id"],
            childColumns = ["productId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("productId"), Index("sku")]
)
data class ProductVariantEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val productId: Long,
    val name: String,
    val sku: String = "",
    val sellPrice: Long,
    val wholesalePrice: Long = 0L,
    val costPrice: Long = 0L,
    val stock: Int = 0
)

@Entity(
    tableName = "bundle_components",
    foreignKeys = [
        ForeignKey(
            entity = ProductEntity::class,
            parentColumns = ["id"],
            childColumns = ["bundleProductId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("bundleProductId"), Index("componentProductId")]
)
data class BundleComponentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val bundleProductId: Long,
    val componentProductId: Long,
    val componentName: String,
    val quantity: Int = 1
)

@Entity(
    tableName = "price_tiers",
    foreignKeys = [
        ForeignKey(
            entity = ProductEntity::class,
            parentColumns = ["id"],
            childColumns = ["productId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("productId")]
)
data class PriceTierEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val productId: Long,
    val minQty: Int,
    val unitPrice: Long
)

@Entity(
    tableName = "price_history",
    indices = [Index("productId"), Index("timestamp")]
)
data class PriceHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val productId: Long,
    val productName: String,
    val oldPrice: Long,
    val newPrice: Long,
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "promo_rules")
data class PromoRuleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: String = PromoType.BULK_DISCOUNT.name,
    val targetCategoryId: Long? = null,
    val targetProductId: Long? = null,
    val targetProductName: String = "",
    val minSpend: Long = 0L,
    val buyQty: Int = 0,
    val freeQty: Int = 0,
    val specialPrice: Long = 0L,
    val discountPercent: Double = 0.0,
    val discountNominal: Long = 0L,
    val active: Boolean = true,
    val startDateMillis: Long? = null,
    val endDateMillis: Long? = null,
    val note: String = ""
) {
    fun isCurrentlyActive(now: Long = System.currentTimeMillis()): Boolean {
        if (!active) return false
        if (startDateMillis != null && now < startDateMillis) return false
        if (endDateMillis != null && now > endDateMillis) return false
        return true
    }
}

@Entity(
    tableName = "customers",
    indices = [Index("name")]
)
data class CustomerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phone: String = "",
    val address: String = "",
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "suppliers",
    indices = [Index("name")]
)
data class SupplierEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phone: String = "",
    val address: String = "",
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "supplier_purchases",
    indices = [Index("supplierId"), Index("timestamp")]
)
data class SupplierPurchaseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val invoiceNumber: String,
    val supplierId: Long,
    val supplierName: String,
    val totalAmount: Long,
    val paidAmount: Long,
    val status: String = "PAID", // PAID or DEBT
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "supplier_purchase_items",
    foreignKeys = [
        ForeignKey(
            entity = SupplierPurchaseEntity::class,
            parentColumns = ["id"],
            childColumns = ["purchaseId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("purchaseId"), Index("productId")]
)
data class SupplierPurchaseItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val purchaseId: Long,
    val productId: Long,
    val productName: String,
    val quantity: Int,
    val unitCost: Long
)

data class SupplierPurchaseWithItems(
    @Embedded val purchase: SupplierPurchaseEntity,
    @Relation(parentColumn = "id", entityColumn = "purchaseId")
    val items: List<SupplierPurchaseItemEntity>
)

@Entity(
    tableName = "pre_orders",
    indices = [Index("customerId"), Index("createdAt")]
)
data class PreOrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val poNumber: String,
    val customerId: Long? = null,
    val customerName: String,
    val customerPhone: String = "",
    val totalAmount: Long = 0L,
    val dpAmount: Long = 0L,
    val dueDateMillis: Long? = null,
    val status: String = PreOrderStatus.WAITING.name,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
) {
    val remainingBalance: Long get() = (totalAmount - dpAmount).coerceAtLeast(0L)
}

@Entity(
    tableName = "pre_order_items",
    foreignKeys = [
        ForeignKey(
            entity = PreOrderEntity::class,
            parentColumns = ["id"],
            childColumns = ["preOrderId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("preOrderId")]
)
data class PreOrderItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val preOrderId: Long,
    val productId: Long,
    val productName: String,
    val sku: String = "",
    val unitSellPrice: Long,
    val unitCostPrice: Long,
    val quantity: Int,
    val note: String = ""
)

data class PreOrderWithItems(
    @Embedded val preOrder: PreOrderEntity,
    @Relation(parentColumn = "id", entityColumn = "preOrderId")
    val items: List<PreOrderItemEntity>
)

@Entity(
    tableName = "consignments",
    indices = [Index("supplierId"), Index("productId")]
)
data class ConsignmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val supplierId: Long? = null,
    val supplierName: String,
    val supplierPhone: String = "",
    val productId: Long,
    val productName: String,
    val qtyConsigned: Int,
    val qtySold: Int = 0,
    val qtyReturned: Int = 0,
    val costPerUnit: Long, // harga setor ke penitip
    val sellPerUnit: Long,
    val status: String = "ACTIVE", // ACTIVE / SETTLED
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val settledAt: Long? = null
) {
    val remainingQty: Int get() = (qtyConsigned - qtySold - qtyReturned).coerceAtLeast(0)
    val totalPayable: Long get() = qtySold * costPerUnit
    val storeCommission: Long get() = qtySold * (sellPerUnit - costPerUnit).coerceAtLeast(0L)
}

@Entity(
    tableName = "canvas_sessions",
    indices = [Index("openedAt")]
)
data class CanvasSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val salesmanName: String,
    val routeName: String,
    val status: String = "OPEN", // OPEN / CLOSED
    val cashCollected: Long = 0L,
    val nonCashCollected: Long = 0L,
    val note: String = "",
    val openedAt: Long = System.currentTimeMillis(),
    val closedAt: Long? = null
)

@Entity(
    tableName = "canvas_items",
    foreignKeys = [
        ForeignKey(
            entity = CanvasSessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("sessionId"), Index("productId")]
)
data class CanvasItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long,
    val productId: Long,
    val productName: String,
    val unitSellPrice: Long,
    val qtyTaken: Int,
    val qtySold: Int = 0,
    val qtyReturned: Int = 0
) {
    val expectedSales: Long get() = qtySold * unitSellPrice
}

data class CanvasSessionWithItems(
    @Embedded val session: CanvasSessionEntity,
    @Relation(parentColumn = "id", entityColumn = "sessionId")
    val items: List<CanvasItemEntity>
) {
    val totalSalesValue: Long get() = items.sumOf { it.expectedSales }
}

@Entity(
    tableName = "cashier_accounts",
    indices = [Index("name")]
)
data class CashierAccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val role: String = CashierRole.CASHIER.name,
    val pin: String,
    val active: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "transactions",
    indices = [Index("receiptNumber", unique = true), Index("timestamp"), Index("customerId")]
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val receiptNumber: String,
    val timestamp: Long = System.currentTimeMillis(),
    val subtotal: Long,
    val discountAmount: Long = 0,
    val taxAmount: Long = 0,
    val grandTotal: Long,
    val totalCost: Long = 0,
    val paymentMethod: String = PaymentMethod.CASH.name,
    val cashReceived: Long = 0,
    val changeAmount: Long = 0,
    val paidAmount: Long = 0,
    val debtBalance: Long = 0,
    val customerId: Long? = null,
    val customerName: String = "",
    val customerPhone: String = "",
    val tableLabel: String = "",
    val note: String = "",
    val status: String = TransactionStatus.COMPLETED.name,
    val cashierName: String = "Kasir",
    val pricingMode: String = PricingMode.RETAIL.name,
    val revisedCount: Int = 0,
    val lastEditedAt: Long? = null
)

@Entity(
    tableName = "transaction_items",
    foreignKeys = [
        ForeignKey(
            entity = TransactionEntity::class,
            parentColumns = ["id"],
            childColumns = ["transactionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("transactionId"), Index("productId")]
)
data class TransactionItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val transactionId: Long,
    val productId: Long,
    val productName: String,
    val sku: String = "",
    val variantId: Long? = null,
    val variantName: String = "",
    val unitSellPrice: Long,
    val unitCostPrice: Long,
    val quantity: Int,
    val isFreeItem: Boolean = false,
    val priceTierNote: String = "",
    val note: String = ""
)

data class TransactionWithItems(
    @Embedded val transaction: TransactionEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "transactionId"
    )
    val items: List<TransactionItemEntity>
)

@Entity(
    tableName = "debt_payments",
    indices = [Index("transactionId"), Index("customerId"), Index("timestamp")]
)
data class DebtPaymentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val transactionId: Long,
    val customerId: Long,
    val amount: Long,
    val method: String = PaymentMethod.CASH.name,
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "open_bills")
data class OpenBillEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val label: String,
    val customerId: Long? = null,
    val customerName: String = "",
    val customerPhone: String = "",
    val note: String = "",
    val openedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "open_bill_items",
    foreignKeys = [
        ForeignKey(
            entity = OpenBillEntity::class,
            parentColumns = ["id"],
            childColumns = ["billId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("billId")]
)
data class OpenBillItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val billId: Long,
    val productId: Long,
    val productName: String,
    val sku: String = "",
    val variantId: Long? = null,
    val variantName: String = "",
    val unitSellPrice: Long,
    val unitCostPrice: Long,
    val quantity: Int,
    val note: String = ""
)

data class OpenBillWithItems(
    @Embedded val bill: OpenBillEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "billId"
    )
    val items: List<OpenBillItemEntity>
) {
    val totalAmount: Long get() = items.sumOf { it.unitSellPrice * it.quantity }
    val totalItems: Int get() = items.sumOf { it.quantity }
}

@Entity(
    tableName = "shift_sessions",
    indices = [Index("openedAt")]
)
data class ShiftSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val cashierName: String,
    val openedAt: Long = System.currentTimeMillis(),
    val closedAt: Long? = null,
    val openingCash: Long = 0,
    val totalCashSales: Long = 0,
    val totalNonCashSales: Long = 0,
    val totalCashExpenses: Long = 0,
    val expectedCash: Long = 0,
    val actualCash: Long = 0,
    val cashDifference: Long = 0,
    val status: String = "OPEN",
    val note: String = ""
)

@Entity(
    tableName = "expenses",
    indices = [Index("timestamp")]
)
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String = "Operasional",
    val amount: Long,
    val source: String = ExpenseSource.CASH_DRAWER.name,
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "stock_movements",
    indices = [Index("productId"), Index("timestamp")]
)
data class StockMovementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val productId: Long,
    val productName: String,
    val type: String,
    val delta: Int,
    val stockAfter: Int,
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "store_settings")
data class StoreSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val storeName: String = "Toko Naysoft Demo",
    val storeTagline: String = "Retail, Grosir & F&B Lengkap",
    val storeAddress: String = "Jl. Merdeka No. 45, Bandung",
    val storePhone: String = "0812-3456-7890",
    val storeInstagram: String = "@naysoftkasir",
    val paymentInfoText: String = "Transfer BCA: 1234567890 a/n Toko Naysoft",
    val receiptFooter: String = "Terima kasih sudah berbelanja!\nBarang yang dibeli tidak dapat ditukar.",
    val logoUri: String? = null,
    val showLogo: Boolean = true,
    val showCashier: Boolean = true,
    val showCustomer: Boolean = true,
    val showSku: Boolean = false,
    val showTimestamp: Boolean = true,
    val showItemNote: Boolean = true,
    val showPaymentInfo: Boolean = false,
    val showHeaderLogo: Boolean = true,
    val showHeaderAddress: Boolean = true,
    val businessMode: String = BusinessMode.RETAIL_WHOLESALE.name,
    val disabledPaymentMethods: String = "", // comma-separated PaymentMethod.name
    val taxEnabled: Boolean = false,
    val taxPercent: Double = 10.0,
    val paperWidthMm: Int = 58,
    val printerMacAddress: String? = null,
    val printerName: String? = null,
    val demoSeeded: Boolean = false
) {
    fun isRetailWholesaleEnabled(): Boolean =
        BusinessMode.safeValueOf(businessMode) == BusinessMode.RETAIL_WHOLESALE

    fun disabledPaymentSet(): Set<String> =
        disabledPaymentMethods.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()

    fun enabledPaymentMethods(): List<PaymentMethod> {
        val disabled = disabledPaymentSet()
        val list = PaymentMethod.entries.filterNot { it.name in disabled }
        return list.ifEmpty { listOf(PaymentMethod.CASH) }
    }
}
