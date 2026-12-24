package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Database(
    entities = [
        CategoryEntity::class,
        ProductEntity::class,
        ProductVariantEntity::class,
        BundleComponentEntity::class,
        PriceTierEntity::class,
        PriceHistoryEntity::class,
        PromoRuleEntity::class,
        CustomerEntity::class,
        SupplierEntity::class,
        SupplierPurchaseEntity::class,
        SupplierPurchaseItemEntity::class,
        PreOrderEntity::class,
        PreOrderItemEntity::class,
        ConsignmentEntity::class,
        CanvasSessionEntity::class,
        CanvasItemEntity::class,
        CashierAccountEntity::class,
        TransactionEntity::class,
        TransactionItemEntity::class,
        DebtPaymentEntity::class,
        OpenBillEntity::class,
        OpenBillItemEntity::class,
        ShiftSessionEntity::class,
        ExpenseEntity::class,
        StockMovementEntity::class,
        StoreSettingsEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class PosDatabase : RoomDatabase() {
    abstract fun posDao(): PosDao

    companion object {
        @Volatile
        private var INSTANCE: PosDatabase? = null

        fun getInstance(context: Context): PosDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PosDatabase::class.java,
                    "naysoft_kasir_pos.db"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}

object DemoDataSeeder {

    suspend fun ensureSeeded(dao: PosDao) {
        if (dao.countCashiers() == 0) {
            dao.insertCashiers(
                listOf(
                    CashierAccountEntity(name = "Pemilik Toko", role = CashierRole.OWNER.name, pin = "1234"),
                    CashierAccountEntity(name = "Kasir Utama", role = CashierRole.CASHIER.name, pin = "0000")
                )
            )
        }
        val existing = dao.getStoreSettings()
        if (existing == null || !existing.demoSeeded) {
            seedWarungDemo(dao, keepStoreProfile = existing != null)
        }
    }

    suspend fun seedWarungDemo(dao: PosDao, keepStoreProfile: Boolean = false) {
        dao.clearDebtPayments()
        dao.clearOpenBills()
        dao.clearTransactions()
        dao.clearExpenses()
        dao.clearShifts()
        dao.clearStockMovements()
        dao.clearCanvasSessions()
        dao.clearConsignments()
        dao.clearPreOrders()
        dao.clearSupplierPurchases()
        dao.clearSuppliers()
        dao.clearPromoRules()
        dao.clearPriceHistory()
        dao.clearPriceTiers()
        dao.clearBundleComponents()
        dao.clearVariants()
        dao.clearCustomers()
        dao.clearProducts()
        dao.clearCategories()

        if (dao.countCashiers() == 0) {
            dao.insertCashiers(
                listOf(
                    CashierAccountEntity(name = "Pemilik Toko", role = CashierRole.OWNER.name, pin = "1234"),
                    CashierAccountEntity(name = "Kasir Utama", role = CashierRole.CASHIER.name, pin = "0000")
                )
            )
        }

        val catMakanan = dao.insertCategory(CategoryEntity(name = "Makanan", iconKey = "food", sortOrder = 1))
        val catMinuman = dao.insertCategory(CategoryEntity(name = "Minuman", iconKey = "drink", sortOrder = 2))
        val catSembako = dao.insertCategory(CategoryEntity(name = "Sembako", iconKey = "snack", sortOrder = 3))
        val catPaket = dao.insertCategory(CategoryEntity(name = "Paket Hemat", iconKey = "bundle", sortOrder = 4))
        val catJasa = dao.insertCategory(CategoryEntity(name = "Jasa & Layanan", iconKey = "all", sortOrder = 5))

        val now = System.currentTimeMillis()
        val dayMs = 86_400_000L

        val products = listOf(
            ProductEntity(name = "Nasi Goreng Spesial", sku = "8991001000011", categoryId = catMakanan, sellPrice = 22000, wholesalePrice = 19000, costPrice = 12500, stock = 34, minStock = 8, unit = "porsi", imageKey = "nasi_goreng", priceNote = "Harga naik Rp 1.000 per awal bulan", description = "Nasi goreng kampung dengan telur mata sapi, ayam suwir, acar segar, dan kerupuk udang."),
            ProductEntity(name = "Ayam Geprek Sambal Matah", sku = "8991001000028", categoryId = catMakanan, sellPrice = 24000, wholesalePrice = 21000, costPrice = 14000, stock = 22, minStock = 6, unit = "porsi", imageKey = "hero_warung", description = "Ayam crispy hangat disajikan bersama sambal matah Bali dan nasi putih pulen."),
            ProductEntity(name = "Mie Goreng Instan Dus", sku = "8991001000035", categoryId = catSembako, sellPrice = 120000, wholesalePrice = 112000, costPrice = 104000, stock = 18, minStock = 5, expiryDateMillis = now + 18 * dayMs, unit = "dus", imageKey = "food_default", priceNote = "Harga grosir khusus minimal 5 dus", description = "Mie goreng instan kemasan 1 dus isi 40 pcs."),
            ProductEntity(name = "Susu UHT Full Cream 1L", sku = "8991001000042", categoryId = catMinuman, sellPrice = 21000, wholesalePrice = 18500, costPrice = 16000, stock = 4, minStock = 6, expiryDateMillis = now + 12 * dayMs, unit = "kotak", imageKey = "drink_default", description = "Susu UHT kemasan kotak 1 liter. Segera promo mendekati expired."),
            ProductEntity(name = "Es Kopi Susu Gula Aren", sku = "8991001000059", categoryId = catMinuman, sellPrice = 18000, wholesalePrice = 15500, costPrice = 7500, stock = 46, minStock = 10, hasVariants = true, unit = "cup", imageKey = "kopi_susu", description = "Espresso robusta lokal, susu segar creamy, dan gula aren organik pilihan."),
            ProductEntity(name = "Es Teh Tarik Malaka", sku = "8991001000066", categoryId = catMinuman, sellPrice = 12000, wholesalePrice = 10000, costPrice = 4500, stock = 38, minStock = 10, unit = "cup", imageKey = "drink_default", description = "Teh hitam pilihan ditarik lembut dengan susu kental manis dan es batu."),
            ProductEntity(name = "Roti Manis Cokelat", sku = "8991001000073", categoryId = catSembako, sellPrice = 8000, wholesalePrice = 7000, costPrice = 6000, stock = 14, minStock = 5, expiryDateMillis = now + 5 * dayMs, unit = "pcs", imageKey = "snack_default", description = "Barang konsinyasi harian toko roti lokal."),
            ProductEntity(name = "Air Mineral 600ml", sku = "8996001600269", categoryId = catMinuman, sellPrice = 5000, wholesalePrice = 3800, costPrice = 2800, stock = 60, minStock = 15, unit = "botol", imageKey = "drink_default", description = "Air mineral kemasan botol dingin atau suhu ruang."),
            ProductEntity(name = "Minyak Goreng 1L", sku = "8991001000097", categoryId = catSembako, sellPrice = 19000, wholesalePrice = 17500, costPrice = 15500, stock = 24, minStock = 8, unit = "pouch", imageKey = "snack_default", description = "Minyak goreng kelapa sawit pouch 1 liter."),
            ProductEntity(name = "Kopi Sachet Renteng", sku = "8991001000103", categoryId = catSembako, sellPrice = 15000, wholesalePrice = 13500, costPrice = 11500, stock = 3, minStock = 6, unit = "renteng", imageKey = "snack_default", description = "Kopi bubuk sachet isi 10 pcs."),
            ProductEntity(name = "Jasa Kirim Kurir Toko", sku = "JASA-001", categoryId = catJasa, sellPrice = 10000, wholesalePrice = 10000, costPrice = 0, stock = 0, minStock = 0, trackStock = false, unit = "order", imageKey = "bundle", description = "Layanan pengantaran pesanan radius 5km (tanpa stok)."),
            ProductEntity(name = "Paket Kenyang Hemat", sku = "PKT-001", categoryId = catPaket, sellPrice = 35000, wholesalePrice = 32000, costPrice = 20000, stock = 20, minStock = 5, isBundle = true, unit = "paket", imageKey = "nasi_goreng", description = "Nasi Goreng Spesial + Es Kopi Susu Gula Aren hemat Rp 5.000."),
            ProductEntity(name = "Paket Sembako Mini", sku = "PKT-002", categoryId = catPaket, sellPrice = 36000, wholesalePrice = 33000, costPrice = 29000, stock = 12, minStock = 4, isBundle = true, unit = "paket", imageKey = "hero_warung", description = "Minyak Goreng 1L + Susu UHT 1L.")
        )

        val productIds = dao.insertProducts(products)
        val seededProducts = products.mapIndexed { idx, p -> p.copy(id = productIds[idx]) }

        // Variants for Es Kopi Susu Gula Aren
        val kopiId = seededProducts[4].id
        dao.insertVariants(
            listOf(
                ProductVariantEntity(productId = kopiId, name = "Regular", sku = "8991001000059-R", sellPrice = 18000, wholesalePrice = 15500, costPrice = 7500, stock = 28),
                ProductVariantEntity(productId = kopiId, name = "Large", sku = "8991001000059-L", sellPrice = 23000, wholesalePrice = 20000, costPrice = 9500, stock = 18)
            )
        )

        // Bundle Components
        dao.insertBundleComponents(
            listOf(
                BundleComponentEntity(bundleProductId = seededProducts[11].id, componentProductId = seededProducts[0].id, componentName = seededProducts[0].name, quantity = 1),
                BundleComponentEntity(bundleProductId = seededProducts[11].id, componentProductId = seededProducts[4].id, componentName = seededProducts[4].name, quantity = 1),
                BundleComponentEntity(bundleProductId = seededProducts[12].id, componentProductId = seededProducts[8].id, componentName = seededProducts[8].name, quantity = 1),
                BundleComponentEntity(bundleProductId = seededProducts[12].id, componentProductId = seededProducts[3].id, componentName = seededProducts[3].name, quantity = 1)
            )
        )

        // Tiered Wholesale Prices (Harga Bertingkat)
        dao.insertPriceTiers(
            listOf(
                PriceTierEntity(productId = seededProducts[7].id, minQty = 6, unitPrice = 4200),
                PriceTierEntity(productId = seededProducts[7].id, minQty = 24, unitPrice = 3500),
                PriceTierEntity(productId = seededProducts[8].id, minQty = 5, unitPrice = 18000),
                PriceTierEntity(productId = seededProducts[8].id, minQty = 12, unitPrice = 17000),
                PriceTierEntity(productId = seededProducts[2].id, minQty = 3, unitPrice = 115000),
                PriceTierEntity(productId = seededProducts[2].id, minQty = 10, unitPrice = 109000)
            )
        )

        // Price History
        dao.insertPriceHistory(
            PriceHistoryEntity(productId = seededProducts[0].id, productName = seededProducts[0].name, oldPrice = 21000, newPrice = 22000, note = "Penyesuaian harga beras & telur", timestamp = now - 5 * dayMs)
        )

        // Active Promos: Tebus Murah, Beli X Gratis Y, Diskon Massal
        dao.insertPromoRule(
            PromoRuleEntity(
                name = "Tebus Murah Air Mineral",
                type = PromoType.REDEEM_CHEAP.name,
                targetProductId = seededProducts[7].id,
                targetProductName = seededProducts[7].name,
                minSpend = 30000,
                specialPrice = 2500,
                active = true,
                note = "Min belanja Rp 30.000, tebus Air Mineral Rp 2.500"
            )
        )
        dao.insertPromoRule(
            PromoRuleEntity(
                name = "Beli 2 Gratis 1 Es Teh Tarik",
                type = PromoType.BUY_X_GET_Y.name,
                targetProductId = seededProducts[5].id,
                targetProductName = seededProducts[5].name,
                buyQty = 2,
                freeQty = 1,
                active = true,
                note = "Berlaku kelipatan untuk pembelian Es Teh Tarik"
            )
        )
        dao.insertPromoRule(
            PromoRuleEntity(
                name = "Diskon Massal Paket 10%",
                type = PromoType.BULK_DISCOUNT.name,
                targetCategoryId = catPaket,
                discountPercent = 10.0,
                active = true,
                note = "Promo khusus semua menu Paket Hemat"
            )
        )

        // Demo Customers
        val c1 = dao.insertCustomer(CustomerEntity(name = "Budi Santoso", phone = "081234567891", address = "Komplek Griya Asri Blok B4", note = "Langganan grosir"))
        val c2 = dao.insertCustomer(CustomerEntity(name = "Siti Rahma", phone = "081398765432", address = "Ruko Merdeka No. 12", note = "Biasanya pesan antar"))
        dao.insertCustomer(CustomerEntity(name = "Andi Wijaya", phone = "085611223344", address = "Jl. Melati No. 7"))

        // Demo Suppliers & Purchase
        val sup1 = dao.insertSupplier(SupplierEntity(name = "CV Sumber Pangan Jaya", phone = "081122334455", address = "Kawasan Industri Gedebage", note = "Supplier sembako utama"))
        val sup2 = dao.insertSupplier(SupplierEntity(name = "Toko Roti Berkah", phone = "082199887766", address = "Jl. Cihampelas No. 88", note = "Mitra konsinyasi roti"))
        val purchaseId = dao.insertSupplierPurchase(
            SupplierPurchaseEntity(
                invoiceNumber = "PO-SUP-001",
                supplierId = sup1,
                supplierName = "CV Sumber Pangan Jaya",
                totalAmount = 1040000,
                paidAmount = 1040000,
                status = "PAID",
                note = "Restock bulanan mie dus",
                timestamp = now - 3 * dayMs
            )
        )
        dao.insertSupplierPurchaseItems(
            listOf(
                SupplierPurchaseItemEntity(purchaseId = purchaseId, productId = seededProducts[2].id, productName = seededProducts[2].name, quantity = 10, unitCost = 104000)
            )
        )

        // Demo Pre-Order
        dao.savePreOrder(
            PreOrderEntity(
                poNumber = "PO-CUST-001",
                customerId = c1,
                customerName = "Budi Santoso",
                customerPhone = "081234567891",
                totalAmount = 175000,
                dpAmount = 50000,
                dueDateMillis = now + 2 * dayMs,
                status = PreOrderStatus.WAITING.name,
                note = "Ambil jam 10 pagi untuk rapat"
            ),
            listOf(
                PreOrderItemEntity(preOrderId = 0, productId = seededProducts[11].id, productName = seededProducts[11].name, sku = seededProducts[11].sku, unitSellPrice = 35000, unitCostPrice = 20000, quantity = 5)
            )
        )

        // Demo Consignment
        dao.insertConsignment(
            ConsignmentEntity(
                supplierId = sup2,
                supplierName = "Toko Roti Berkah",
                supplierPhone = "082199887766",
                productId = seededProducts[6].id,
                productName = seededProducts[6].name,
                qtyConsigned = 20,
                qtySold = 6,
                qtyReturned = 0,
                costPerUnit = 6000,
                sellPerUnit = 8000,
                status = "ACTIVE",
                note = "Setor setiap akhir pekan"
            )
        )

        // Demo Canvas Session
        val canvasId = dao.insertCanvasSession(
            CanvasSessionEntity(
                salesmanName = "Rizki Pratama",
                routeName = "Rute Pasar Baru & Cicadas",
                status = "OPEN",
                note = "Motor box pagi"
            )
        )
        dao.insertCanvasItems(
            listOf(
                CanvasItemEntity(sessionId = canvasId, productId = seededProducts[7].id, productName = seededProducts[7].name, unitSellPrice = 4200, qtyTaken = 24, qtySold = 12, qtyReturned = 0),
                CanvasItemEntity(sessionId = canvasId, productId = seededProducts[9].id, productName = seededProducts[9].name, unitSellPrice = 15000, qtyTaken = 10, qtySold = 4, qtyReturned = 0)
            )
        )

        // Demo Transactions (7 days + 1 active Kasbon)
        val dateFmt = SimpleDateFormat("yyyyMMdd", Locale.US)
        val methods = listOf(
            PaymentMethod.CASH, PaymentMethod.QRIS, PaymentMethod.CASH,
            PaymentMethod.GOPAY, PaymentMethod.DANA, PaymentMethod.SHOPEEPAY,
            PaymentMethod.OVO, PaymentMethod.TRANSFER
        )

        var seq = 1
        for (daysAgo in 6 downTo 0) {
            val countForDay = when (daysAgo) {
                0 -> 5; 1 -> 7; 2 -> 5; 3 -> 6; 4 -> 5; 5 -> 7; else -> 4
            }
            for (i in 0 until countForDay) {
                val txCal = Calendar.getInstance().apply {
                    add(Calendar.DAY_OF_YEAR, -daysAgo)
                    set(Calendar.HOUR_OF_DAY, (9 + i * 2).coerceAtMost(21))
                    set(Calendar.MINUTE, (10 + i * 13) % 60)
                    set(Calendar.SECOND, 0)
                }
                if (txCal.timeInMillis > now) txCal.timeInMillis = now - (i * 22L + 5L) * 60_000L

                val p1 = seededProducts[(daysAgo + i * 2) % seededProducts.size]
                val p2 = seededProducts[(daysAgo + i * 3 + 4) % seededProducts.size]
                val items = mutableListOf(
                    TransactionItemEntity(transactionId = 0, productId = p1.id, productName = p1.name, sku = p1.sku, unitSellPrice = p1.sellPrice, unitCostPrice = p1.costPrice, quantity = (i % 2) + 1)
                )
                if (p2.id != p1.id) {
                    items.add(TransactionItemEntity(transactionId = 0, productId = p2.id, productName = p2.name, sku = p2.sku, unitSellPrice = p2.sellPrice, unitCostPrice = p2.costPrice, quantity = if (i % 3 == 0) 2 else 1))
                }
                val subtotal = items.sumOf { it.unitSellPrice * it.quantity }
                val totalCost = items.sumOf { it.unitCostPrice * it.quantity }
                val discount = if (subtotal >= 50000 && i % 2 == 0) 5000L else 0L
                val grandTotal = (subtotal - discount).coerceAtLeast(0L)
                val method = methods[(daysAgo + i) % methods.size]
                val cashReceived = if (method == PaymentMethod.CASH) ((grandTotal + 9999) / 10000) * 10000 else grandTotal
                val change = if (method == PaymentMethod.CASH) cashReceived - grandTotal else 0L
                val receiptNo = "NS-${dateFmt.format(txCal.time)}-${String.format(Locale.US, "%04d", seq++)}"

                val txId = dao.insertTransaction(
                    TransactionEntity(
                        receiptNumber = receiptNo,
                        timestamp = txCal.timeInMillis,
                        subtotal = subtotal,
                        discountAmount = discount,
                        taxAmount = 0L,
                        grandTotal = grandTotal,
                        totalCost = totalCost,
                        paymentMethod = method.name,
                        cashReceived = cashReceived,
                        changeAmount = change,
                        paidAmount = grandTotal,
                        debtBalance = 0L,
                        customerId = if (i == 0) c1 else null,
                        customerName = if (i == 0) "Budi Santoso" else "",
                        customerPhone = if (i == 0) "081234567891" else "",
                        status = TransactionStatus.COMPLETED.name,
                        cashierName = "Kasir Utama"
                    )
                )
                dao.insertTransactionItems(items.map { it.copy(transactionId = txId) })
            }
        }

        // Seed 1 Kasbon tx
        val pDebt = seededProducts[0]
        val debtTotal = pDebt.sellPrice * 2
        val debtTxId = dao.insertTransaction(
            TransactionEntity(
                receiptNumber = "NS-${dateFmt.format(now)}-${String.format(Locale.US, "%04d", seq)}",
                timestamp = now - 3600_000L,
                subtotal = debtTotal,
                grandTotal = debtTotal,
                totalCost = pDebt.costPrice * 2,
                paymentMethod = PaymentMethod.DEBT.name,
                paidAmount = 0L,
                debtBalance = debtTotal,
                customerId = c2,
                customerName = "Siti Rahma",
                customerPhone = "081398765432",
                tableLabel = "Ambil Sore",
                note = "Kasbon makan siang kantor",
                status = TransactionStatus.COMPLETED.name,
                cashierName = "Kasir Utama"
            )
        )
        dao.insertTransactionItems(
            listOf(
                TransactionItemEntity(
                    transactionId = debtTxId, productId = pDebt.id, productName = pDebt.name,
                    sku = pDebt.sku, unitSellPrice = pDebt.sellPrice, unitCostPrice = pDebt.costPrice, quantity = 2
                )
            )
        )

        // Seed 1 Open Bill
        dao.saveOpenBill(
            OpenBillEntity(label = "Meja 3 - Andi", customerName = "Andi Wijaya", customerPhone = "085611223344", note = "Tunggu teman datang", openedAt = now - 1800_000L),
            listOf(
                OpenBillItemEntity(billId = 0, productId = seededProducts[4].id, productName = seededProducts[4].name, sku = seededProducts[4].sku, unitSellPrice = seededProducts[4].sellPrice, unitCostPrice = seededProducts[4].costPrice, quantity = 2, note = "Less sugar")
            )
        )

        // Seed demo Expenses
        dao.insertExpense(ExpenseEntity(title = "Beli Gas Elpiji 3kg", category = "Operasional", amount = 22000, source = ExpenseSource.CASH_DRAWER.name, note = "Stok dapur", timestamp = now - 5400_000L))
        dao.insertExpense(ExpenseEntity(title = "Es Batu Kristal & Cup", category = "Bahan Baku", amount = 45000, source = ExpenseSource.CASH_DRAWER.name, timestamp = now - dayMs))

        // Seed Initial Open Shift
        dao.insertShift(
            ShiftSessionEntity(
                cashierName = "Kasir Utama",
                openedAt = now - 4 * 3600_000L,
                openingCash = 200000,
                status = "OPEN",
                note = "Shift Pagi Demo"
            )
        )

        dao.insertStockMovements(
            seededProducts.take(5).map { p ->
                StockMovementEntity(
                    productId = p.id, productName = p.name, type = StockMovementType.RESTOCK.name,
                    delta = p.stock, stockAfter = p.stock, note = "Stok awal demo", timestamp = now - 6 * dayMs
                )
            }
        )

        val currentSettings = if (keepStoreProfile) dao.getStoreSettings()?.copy(demoSeeded = true) else null
        dao.upsertStoreSettings(currentSettings ?: StoreSettingsEntity(demoSeeded = true))
    }

    suspend fun clearAllBusinessData(dao: PosDao) {
        dao.clearDebtPayments()
        dao.clearOpenBills()
        dao.clearTransactions()
        dao.clearExpenses()
        dao.clearShifts()
        dao.clearStockMovements()
        dao.clearCanvasSessions()
        dao.clearConsignments()
        dao.clearPreOrders()
        dao.clearSupplierPurchases()
        dao.clearSuppliers()
        dao.clearPromoRules()
        dao.clearPriceHistory()
        dao.clearPriceTiers()
        dao.clearBundleComponents()
        dao.clearVariants()
        dao.clearCustomers()
        dao.clearProducts()
        dao.clearCategories()
        dao.insertCategory(CategoryEntity(name = "Umum", iconKey = "bundle", sortOrder = 1))
        val settings = dao.getStoreSettings() ?: StoreSettingsEntity(demoSeeded = true)
        dao.upsertStoreSettings(settings.copy(demoSeeded = true))
    }
}
