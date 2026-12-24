package com.example.ui.ecosystem

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ecosystem.EcoCategoryEntity
import com.example.data.ecosystem.EcoConsignmentEntity
import com.example.data.ecosystem.EcoCustomerEntity
import com.example.data.ecosystem.EcoEmployeeEntity
import com.example.data.ecosystem.EcoExpenseEntity
import com.example.data.ecosystem.EcoModuleSettingsEntity
import com.example.data.ecosystem.EcoOnsiteSessionEntity
import com.example.data.ecosystem.EcoOrderEntity
import com.example.data.ecosystem.EcoPriceNoteEntity
import com.example.data.ecosystem.EcoProductEntity
import com.example.data.ecosystem.EcoPurchaseEntity
import com.example.data.ecosystem.EcoSaleLine
import com.example.data.ecosystem.EcoSupplierEntity
import com.example.data.ecosystem.EcoTransactionEntity
import com.example.data.ecosystem.EcosystemModuleDao
import com.example.data.ecosystem.EcosystemModuleSeeder
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.ceil

@OptIn(ExperimentalCoroutinesApi::class)
class EcosystemModuleViewModel(private val dao: EcosystemModuleDao) : ViewModel() {

    private val _activeModule = MutableStateFlow("FNB")
    val activeModule: StateFlow<String> = _activeModule.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    val categories: StateFlow<List<EcoCategoryEntity>> = _activeModule
        .flatMapLatest { dao.observeCategories(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val products: StateFlow<List<EcoProductEntity>> = _activeModule
        .flatMapLatest { dao.observeProducts(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customers: StateFlow<List<EcoCustomerEntity>> = _activeModule
        .flatMapLatest { dao.observeCustomers(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val suppliers: StateFlow<List<EcoSupplierEntity>> = _activeModule
        .flatMapLatest { dao.observeSuppliers(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val purchases: StateFlow<List<EcoPurchaseEntity>> = _activeModule
        .flatMapLatest { dao.observePurchases(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val consignments: StateFlow<List<EcoConsignmentEntity>> = _activeModule
        .flatMapLatest { dao.observeConsignments(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val priceNotes: StateFlow<List<EcoPriceNoteEntity>> = _activeModule
        .flatMapLatest { dao.observePriceNotes(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val expenses: StateFlow<List<EcoExpenseEntity>> = _activeModule
        .flatMapLatest { dao.observeExpenses(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val orders: StateFlow<List<EcoOrderEntity>> = _activeModule
        .flatMapLatest { dao.observeOrders(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val employees: StateFlow<List<EcoEmployeeEntity>> = _activeModule
        .flatMapLatest { dao.observeEmployees(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val transactions: StateFlow<List<EcoTransactionEntity>> = _activeModule
        .flatMapLatest { dao.observeTransactions(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val moduleSettings: StateFlow<EcoModuleSettingsEntity?> = _activeModule
        .flatMapLatest { dao.observeModuleSettings(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val onsiteSessions: StateFlow<List<EcoOnsiteSessionEntity>> = dao.observeOnsiteSessions("RENT")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            EcosystemModuleSeeder.ensureSeeded(dao)
        }
    }

    fun selectModule(moduleCode: String) {
        if (moduleCode in listOf("FNB", "LAUNDRY", "CARE", "BENGKEL", "CELL", "CRAFT", "RENT")) {
            _activeModule.value = moduleCode
        }
    }

    fun clearMessage() {
        _message.value = null
    }

    private fun post(msg: String) {
        _message.value = msg
    }

    private fun receiptSuffix(): String = SimpleDateFormat("HHmmss", Locale.US).format(Date())

    // ===== Category =====
    fun addCategory(name: String) {
        val clean = name.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            dao.upsertCategory(EcoCategoryEntity(moduleCode = _activeModule.value, name = clean))
            post("Kategori \"$clean\" ditambahkan")
        }
    }

    fun deleteCategory(id: Long) {
        viewModelScope.launch {
            dao.deleteCategory(id)
            post("Kategori dihapus")
        }
    }

    // ===== Product & Stock =====
    fun saveProduct(product: EcoProductEntity, priceNote: String = "") {
        viewModelScope.launch {
            dao.saveProductWithPriceNote(
                product.copy(moduleCode = _activeModule.value),
                note = priceNote
            )
            post("Produk \"${product.name}\" tersimpan")
        }
    }

    fun deleteProduct(id: Long) {
        viewModelScope.launch {
            dao.deleteProduct(id)
            post("Produk dihapus")
        }
    }

    fun adjustStock(product: EcoProductEntity, delta: Double) {
        if (!product.trackStock) return
        val next = (product.stockQty + delta).coerceAtLeast(0.0)
        viewModelScope.launch {
            dao.upsertProduct(product.copy(stockQty = next, updatedAt = System.currentTimeMillis()))
            post("Stok ${product.name}: ${formatStockNumber(next)} ${product.unit}")
        }
    }

    fun setStock(product: EcoProductEntity, qty: Double) {
        if (!product.trackStock) return
        val next = qty.coerceAtLeast(0.0)
        viewModelScope.launch {
            dao.upsertProduct(product.copy(stockQty = next, updatedAt = System.currentTimeMillis()))
            post("Stok ${product.name} diperbarui ke ${formatStockNumber(next)}")
        }
    }

    // ===== Customers =====
    fun saveCustomer(item: EcoCustomerEntity) {
        viewModelScope.launch {
            dao.upsertCustomer(item.copy(moduleCode = _activeModule.value))
            post("Pelanggan \"${item.name}\" tersimpan")
        }
    }

    fun deleteCustomer(id: Long) {
        viewModelScope.launch {
            dao.deleteCustomer(id)
            post("Pelanggan dihapus")
        }
    }

    // ===== Suppliers =====
    fun saveSupplier(item: EcoSupplierEntity) {
        viewModelScope.launch {
            dao.upsertSupplier(item.copy(moduleCode = _activeModule.value))
            post("Supplier \"${item.name}\" tersimpan")
        }
    }

    fun deleteSupplier(id: Long) {
        viewModelScope.launch {
            dao.deleteSupplier(id)
            post("Supplier dihapus")
        }
    }

    // ===== Purchases =====
    fun recordPurchase(
        supplierName: String,
        product: EcoProductEntity?,
        productName: String,
        qty: Double,
        unitCost: Long,
        note: String,
        recordAsExpense: Boolean
    ) {
        val total = (qty * unitCost).toLong().coerceAtLeast(0L)
        viewModelScope.launch {
            dao.recordPurchaseAtomic(
                purchase = EcoPurchaseEntity(
                    moduleCode = _activeModule.value,
                    supplierName = supplierName.ifBlank { "Supplier Umum" },
                    productId = product?.id,
                    productName = productName.ifBlank { product?.name ?: "Barang" },
                    qty = qty,
                    unitCost = unitCost,
                    totalCost = total,
                    note = note
                ),
                recordAsExpense = recordAsExpense
            )
            post("Pembelian dicatat${if (product != null) " & stok bertambah" else ""}")
        }
    }

    fun deletePurchase(id: Long) {
        viewModelScope.launch {
            dao.deletePurchase(id)
            post("Riwayat pembelian dihapus")
        }
    }

    // ===== Consignments =====
    fun saveConsignment(item: EcoConsignmentEntity) {
        viewModelScope.launch {
            dao.upsertConsignment(item.copy(moduleCode = _activeModule.value))
            post("Konsinyasi \"${item.productName}\" tersimpan")
        }
    }

    fun markConsignmentSold(item: EcoConsignmentEntity, addSold: Int) {
        val next = (item.soldQty + addSold).coerceIn(0, item.initialQty)
        viewModelScope.launch {
            dao.upsertConsignment(item.copy(soldQty = next))
            post("Terjual diperbarui: $next/${item.initialQty}")
        }
    }

    fun toggleConsignmentSettled(item: EcoConsignmentEntity) {
        viewModelScope.launch {
            dao.upsertConsignment(item.copy(settled = !item.settled))
            post(if (!item.settled) "Setoran konsinyasi dilunasi" else "Status diubah belum setor")
        }
    }

    fun deleteConsignment(id: Long) {
        viewModelScope.launch {
            dao.deleteConsignment(id)
            post("Data konsinyasi dihapus")
        }
    }

    // ===== Price Notes =====
    fun addPriceNote(productName: String, oldCost: Long, newCost: Long, oldSell: Long, newSell: Long, note: String) {
        viewModelScope.launch {
            dao.insertPriceNote(
                EcoPriceNoteEntity(
                    moduleCode = _activeModule.value,
                    productName = productName,
                    oldCost = oldCost,
                    newCost = newCost,
                    oldSell = oldSell,
                    newSell = newSell,
                    note = note
                )
            )
            post("Catatan harga \"$productName\" ditambahkan")
        }
    }

    // ===== Expenses =====
    fun addExpense(category: String, description: String, amount: Long) {
        if (description.isBlank() || amount <= 0L) return
        viewModelScope.launch {
            dao.insertExpense(
                EcoExpenseEntity(
                    moduleCode = _activeModule.value,
                    category = category.ifBlank { "Operasional" },
                    description = description.trim(),
                    amount = amount
                )
            )
            post("Pengeluaran dicatat")
        }
    }

    fun deleteExpense(id: Long) {
        viewModelScope.launch {
            dao.deleteExpense(id)
            post("Pengeluaran dihapus")
        }
    }

    // ===== Orders / Pre-Orders =====
    fun saveOrder(item: EcoOrderEntity) {
        val code = _activeModule.value
        val withNo = if (item.orderNo.isBlank()) {
            item.copy(moduleCode = code, orderNo = "PO-${code.take(2)}-${receiptSuffix().takeLast(4)}")
        } else {
            item.copy(moduleCode = code)
        }
        viewModelScope.launch {
            dao.upsertOrder(withNo)
            post("Pesanan \"${withNo.customerName}\" tersimpan")
        }
    }

    fun advanceOrderStatus(item: EcoOrderEntity) {
        val next = when (item.status) {
            "PENDING" -> "READY"
            "READY" -> "DONE"
            else -> "DONE"
        }
        viewModelScope.launch {
            dao.upsertOrder(item.copy(status = next))
            post("Status pesanan diperbarui ke ${if (next == "READY") "Siap Ambil" else "Selesai"}")
        }
    }

    fun deleteOrder(id: Long) {
        viewModelScope.launch {
            dao.deleteOrder(id)
            post("Pesanan dihapus")
        }
    }

    // ===== Employees =====
    fun saveEmployee(item: EcoEmployeeEntity) {
        viewModelScope.launch {
            dao.upsertEmployee(item.copy(moduleCode = _activeModule.value))
            post("Karyawan \"${item.name}\" tersimpan")
        }
    }

    fun toggleEmployeeShift(item: EcoEmployeeEntity) {
        viewModelScope.launch {
            dao.upsertEmployee(item.copy(shiftActive = !item.shiftActive))
            post("${item.name} • Shift ${if (!item.shiftActive) "AKTIF" else "OFF"}")
        }
    }

    fun deleteEmployee(id: Long) {
        viewModelScope.launch {
            dao.deleteEmployee(id)
            post("Karyawan dihapus")
        }
    }

    // ===== Cashier Checkout =====
    fun commitSale(
        lines: List<EcoSaleLine>,
        customerName: String,
        paymentMethod: String,
        paidAmount: Long,
        note: String,
        onDone: (EcoTransactionEntity) -> Unit
    ) {
        if (lines.isEmpty()) return
        val code = _activeModule.value
        val total = lines.sumOf { it.product.sellPrice * it.qty }
        val totalCost = lines.sumOf { it.product.costPrice * it.qty }
        val itemCount = lines.sumOf { it.qty }
        val summary = lines.joinToString(", ") { "${it.qty}x ${it.product.name}" }
        val tx = EcoTransactionEntity(
            moduleCode = code,
            receiptNo = "${code.take(3)}-${receiptSuffix()}",
            customerName = customerName.ifBlank { "Umum" },
            itemsSummary = summary,
            itemCount = itemCount,
            paymentMethod = paymentMethod,
            totalAmount = total,
            totalCost = totalCost,
            paidAmount = if (paidAmount < total) total else paidAmount,
            note = note
        )
        viewModelScope.launch {
            dao.commitSaleAtomic(tx, lines)
            post("Transaksi ${tx.receiptNo} berhasil disimpan")
            onDone(tx)
        }
    }

    fun deleteTransaction(id: Long) {
        viewModelScope.launch {
            dao.deleteTransaction(id)
            post("Riwayat transaksi dihapus")
        }
    }

    // ===== Settings =====
    fun saveModuleSettings(settings: EcoModuleSettingsEntity) {
        viewModelScope.launch {
            dao.upsertModuleSettings(settings.copy(moduleCode = _activeModule.value))
            post("Pengaturan usaha tersimpan")
        }
    }

    // ===== Rent On-site Timer =====
    fun addOnsiteStation(name: String, type: String, hourlyRate: Long) {
        viewModelScope.launch {
            dao.upsertOnsiteSession(
                EcoOnsiteSessionEntity(
                    moduleCode = "RENT",
                    stationName = name.trim(),
                    stationType = type,
                    hourlyRate = hourlyRate
                )
            )
            post("Room \"$name\" ditambahkan")
        }
    }

    fun startOnsiteSession(session: EcoOnsiteSessionEntity, guestName: String) {
        viewModelScope.launch {
            dao.upsertOnsiteSession(
                session.copy(
                    guestName = guestName.ifBlank { "Tamu" },
                    startedAt = System.currentTimeMillis(),
                    active = true
                )
            )
            post("${session.stationName} mulai dihitung")
        }
    }

    fun stopAndBillOnsiteSession(session: EcoOnsiteSessionEntity, paymentMethod: String = "Tunai") {
        val start = session.startedAt ?: System.currentTimeMillis()
        val elapsedMinutes = ((System.currentTimeMillis() - start) / 60_000L).coerceAtLeast(1L)
        val hoursBilled = ceil(elapsedMinutes / 60.0).toInt().coerceAtLeast(1)
        val total = hoursBilled * session.hourlyRate
        viewModelScope.launch {
            dao.insertTransaction(
                EcoTransactionEntity(
                    moduleCode = "RENT",
                    receiptNo = "RNS-${receiptSuffix()}",
                    customerName = session.guestName.ifBlank { "Tamu Room" },
                    itemsSummary = "${session.stationName} ($elapsedMinutes mnt / ${hoursBilled}j)",
                    itemCount = hoursBilled,
                    paymentMethod = paymentMethod,
                    totalAmount = total,
                    totalCost = 0L,
                    paidAmount = total,
                    note = "Sewa di Tempat"
                )
            )
            dao.upsertOnsiteSession(
                session.copy(
                    guestName = "",
                    startedAt = null,
                    active = false
                )
            )
            post("${session.stationName} selesai • Tagihan ${hoursBilled} jam dicatat")
        }
    }
}

fun formatStockNumber(v: Double): String {
    return if (v % 1.0 == 0.0) v.toInt().toString() else String.format(Locale.US, "%.1f", v)
}
