package com.example.ui.ecosystem

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ecosystem.CareBookingEntity
import com.example.data.ecosystem.CareStaffEntity
import com.example.data.ecosystem.CellMemberEntity
import com.example.data.ecosystem.CellTransactionEntity
import com.example.data.ecosystem.CellWalletEntity
import com.example.data.ecosystem.CraftMaterialEntity
import com.example.data.ecosystem.CraftOrderEntity
import com.example.data.ecosystem.CraftRecipeEntity
import com.example.data.ecosystem.CraftRecipeIngredientEntity
import com.example.data.ecosystem.DiningTableEntity
import com.example.data.ecosystem.EcosystemDao
import com.example.data.ecosystem.EcosystemSeeder
import com.example.data.ecosystem.KitchenOrderEntity
import com.example.data.ecosystem.KitchenStatus
import com.example.data.ecosystem.LaundryOrderEntity
import com.example.data.ecosystem.LaundryStatus
import com.example.data.ecosystem.RentBookingEntity
import com.example.data.ecosystem.RentUnitEntity
import com.example.data.ecosystem.TableStatus
import com.example.data.ecosystem.WoStatus
import com.example.data.ecosystem.WorkshopOrderEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.ceil

enum class EcosystemApp(val title: String) {
    HUB("Naysoft Ecosystem"),
    KASIR("Naysoft Kasir"),
    FNB("Naysoft F&B"),
    BENGKEL("Naysoft Bengkel"),
    LAUNDRY("Naysoft Laundry"),
    CARE("Naysoft Care"),
    CELL("Naysoft Cell"),
    CRAFT("Naysoft Craft"),
    RENT("Naysoft Rent")
}

class EcosystemViewModel(private val dao: EcosystemDao) : ViewModel() {

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    val tables: StateFlow<List<DiningTableEntity>> =
        dao.observeTables().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val kitchenOrders: StateFlow<List<KitchenOrderEntity>> =
        dao.observeKitchenOrders().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val workshopOrders: StateFlow<List<WorkshopOrderEntity>> =
        dao.observeWorkshopOrders().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val laundryOrders: StateFlow<List<LaundryOrderEntity>> =
        dao.observeLaundryOrders().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val careStaff: StateFlow<List<CareStaffEntity>> =
        dao.observeCareStaff().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val careBookings: StateFlow<List<CareBookingEntity>> =
        dao.observeCareBookings().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cellWallets: StateFlow<List<CellWalletEntity>> =
        dao.observeCellWallets().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val cellMembers: StateFlow<List<CellMemberEntity>> =
        dao.observeCellMembers().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val cellTransactions: StateFlow<List<CellTransactionEntity>> =
        dao.observeCellTransactions().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val craftMaterials: StateFlow<List<CraftMaterialEntity>> =
        dao.observeCraftMaterials().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val craftRecipes: StateFlow<List<CraftRecipeEntity>> =
        dao.observeCraftRecipes().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val craftIngredients: StateFlow<List<CraftRecipeIngredientEntity>> =
        dao.observeCraftIngredients().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val craftOrders: StateFlow<List<CraftOrderEntity>> =
        dao.observeCraftOrders().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val rentUnits: StateFlow<List<RentUnitEntity>> =
        dao.observeRentUnits().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val rentBookings: StateFlow<List<RentBookingEntity>> =
        dao.observeRentBookings().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            EcosystemSeeder.ensureSeeded(dao)
        }
    }

    fun clearMessage() {
        _message.value = null
    }

    private fun post(msg: String) {
        _message.value = msg
    }

    private fun codeSuffix(): String = SimpleDateFormat("HHmm", Locale.US).format(Date())

    // ===== F&B ACTIONS =====
    fun updateTable(table: DiningTableEntity, status: TableStatus, guest: String, amount: Long) {
        viewModelScope.launch {
            dao.upsertTable(
                table.copy(
                    status = status.name,
                    guestName = if (status == TableStatus.EMPTY) "" else guest,
                    activeAmount = if (status == TableStatus.EMPTY) 0L else amount,
                    updatedAt = System.currentTimeMillis()
                )
            )
            post("${table.name} diperbarui ke ${status.label}")
        }
    }

    fun addTable(name: String, capacity: Int, area: String) {
        viewModelScope.launch {
            dao.upsertTable(DiningTableEntity(name = name.trim(), capacity = capacity.coerceAtLeast(1), area = area.ifBlank { "Indoor" }))
            post("Meja \"$name\" ditambahkan")
        }
    }

    fun deleteTable(table: DiningTableEntity) {
        viewModelScope.launch {
            dao.deleteTable(table)
            post("${table.name} dihapus")
        }
    }

    fun addKitchenOrder(tableName: String, itemsSummary: String, note: String, totalAmount: Long) {
        viewModelScope.launch {
            val orderNo = "KDS-${codeSuffix()}"
            dao.upsertKitchenOrder(
                KitchenOrderEntity(
                    orderNumber = orderNo,
                    tableName = tableName.ifBlank { "Takeaway" },
                    itemsSummary = itemsSummary.trim(),
                    note = note.trim(),
                    totalAmount = totalAmount.coerceAtLeast(0L),
                    status = KitchenStatus.QUEUED.name
                )
            )
            val matchedTable = tables.value.firstOrNull { it.name.equals(tableName, ignoreCase = true) }
            if (matchedTable != null) {
                dao.upsertTable(
                    matchedTable.copy(
                        status = TableStatus.OCCUPIED.name,
                        activeAmount = matchedTable.activeAmount + totalAmount.coerceAtLeast(0L),
                        updatedAt = System.currentTimeMillis()
                    )
                )
            }
            post("Pesanan $orderNo dikirim ke dapur!")
        }
    }

    fun advanceKitchenOrder(order: KitchenOrderEntity) {
        viewModelScope.launch {
            val next = when (KitchenStatus.safe(order.status)) {
                KitchenStatus.QUEUED -> KitchenStatus.COOKING
                KitchenStatus.COOKING -> KitchenStatus.READY
                KitchenStatus.READY -> KitchenStatus.SERVED
                KitchenStatus.SERVED -> KitchenStatus.SERVED
            }
            dao.upsertKitchenOrder(order.copy(status = next.name))
            post("${order.orderNumber}: ${next.label}")
        }
    }

    fun deleteKitchenOrder(order: KitchenOrderEntity) {
        viewModelScope.launch {
            dao.deleteKitchenOrder(order)
            post("Pesanan ${order.orderNumber} dihapus")
        }
    }

    // ===== BENGKEL ACTIONS =====
    fun addWorkshopOrder(
        plateNumber: String,
        vehicleName: String,
        customerName: String,
        customerPhone: String,
        complaint: String,
        spareparts: String,
        mechanicName: String,
        laborCost: Long,
        partsCost: Long
    ) {
        viewModelScope.launch {
            val woNo = "WO-${codeSuffix()}"
            dao.upsertWorkshopOrder(
                WorkshopOrderEntity(
                    woNumber = woNo,
                    plateNumber = plateNumber.trim().uppercase(Locale.US),
                    vehicleName = vehicleName.trim(),
                    customerName = customerName.trim(),
                    customerPhone = customerPhone.trim(),
                    complaint = complaint.trim(),
                    spareparts = spareparts.trim(),
                    mechanicName = mechanicName.ifBlank { "Mekanik Umum" },
                    laborCost = laborCost.coerceAtLeast(0L),
                    partsCost = partsCost.coerceAtLeast(0L),
                    status = WoStatus.WAITING.name
                )
            )
            post("Work Order $woNo dibuat!")
        }
    }

    fun advanceWorkshopStatus(order: WorkshopOrderEntity) {
        viewModelScope.launch {
            val next = when (WoStatus.safe(order.status)) {
                WoStatus.WAITING -> WoStatus.PROGRESS
                WoStatus.PROGRESS -> WoStatus.READY
                WoStatus.READY -> WoStatus.PAID
                WoStatus.PAID -> WoStatus.PAID
            }
            dao.upsertWorkshopOrder(order.copy(status = next.name))
            post("${order.woNumber} • ${order.plateNumber}: ${next.label}")
        }
    }

    fun deleteWorkshopOrder(order: WorkshopOrderEntity) {
        viewModelScope.launch {
            dao.deleteWorkshopOrder(order)
            post("${order.woNumber} dihapus")
        }
    }

    fun updateWorkshopOrder(order: WorkshopOrderEntity) {
        viewModelScope.launch {
            dao.upsertWorkshopOrder(order.copy(plateNumber = order.plateNumber.trim().uppercase(Locale.US)))
            post("${order.woNumber} diperbarui")
        }
    }

    // ===== LAUNDRY ACTIONS =====
    fun addLaundryOrder(
        customerName: String,
        customerPhone: String,
        serviceMode: String,
        itemDesc: String,
        quantity: Double,
        pricePerUnit: Long,
        isPaid: Boolean,
        dueAtMillis: Long = System.currentTimeMillis() + 86_400_000L
    ) {
        viewModelScope.launch {
            val total = (quantity * pricePerUnit).toLong().coerceAtLeast(0L)
            val ticket = "LND-${codeSuffix()}"
            dao.upsertLaundryOrder(
                LaundryOrderEntity(
                    ticketNo = ticket,
                    customerName = customerName.trim(),
                    customerPhone = customerPhone.trim(),
                    serviceMode = serviceMode,
                    itemDescription = itemDesc.trim(),
                    quantity = quantity.coerceAtLeast(0.1),
                    pricePerUnit = pricePerUnit.coerceAtLeast(0L),
                    totalAmount = total,
                    isPaid = isPaid,
                    status = LaundryStatus.QUEUE.name,
                    dueAt = dueAtMillis
                )
            )
            post("Tiket laundry $ticket tersimpan!")
        }
    }

    fun updateLaundryOrder(order: LaundryOrderEntity) {
        val total = (order.quantity * order.pricePerUnit).toLong().coerceAtLeast(0L)
        viewModelScope.launch {
            dao.upsertLaundryOrder(order.copy(totalAmount = total))
            post("${order.ticketNo} diperbarui")
        }
    }

    fun deleteLaundryOrder(order: LaundryOrderEntity) {
        viewModelScope.launch {
            dao.deleteLaundryOrder(order)
            post("${order.ticketNo} dihapus")
        }
    }

    fun advanceLaundryStatus(order: LaundryOrderEntity) {
        viewModelScope.launch {
            val next = LaundryStatus.safe(order.status).next()
            dao.upsertLaundryOrder(
                order.copy(
                    status = next.name,
                    isPaid = if (next == LaundryStatus.DONE) true else order.isPaid
                )
            )
            post("${order.ticketNo}: ${next.label}")
        }
    }

    fun toggleLaundryPaid(order: LaundryOrderEntity) {
        viewModelScope.launch {
            dao.upsertLaundryOrder(order.copy(isPaid = !order.isPaid))
            post("${order.ticketNo} ditandai ${if (!order.isPaid) "Lunas" else "Belum Bayar"}")
        }
    }

    // ===== CARE ACTIONS =====
    fun toggleStaffShift(staff: CareStaffEntity) {
        viewModelScope.launch {
            dao.upsertCareStaff(staff.copy(shiftActive = !staff.shiftActive))
            post("Shift ${staff.name}: ${if (!staff.shiftActive) "Aktif" else "Istirahat"}")
        }
    }

    fun addCareStaff(name: String, specialty: String, commissionPercent: Int) {
        viewModelScope.launch {
            dao.upsertCareStaff(
                CareStaffEntity(
                    name = name.trim(),
                    specialty = specialty.ifBlank { "Treatment" },
                    commissionPercent = commissionPercent.coerceIn(0, 100),
                    shiftActive = true
                )
            )
            post("Capster $name ditambahkan")
        }
    }

    fun updateCareStaff(staff: CareStaffEntity) {
        viewModelScope.launch {
            dao.upsertCareStaff(staff)
            post("Data capster ${staff.name} diperbarui")
        }
    }

    fun deleteCareStaff(staff: CareStaffEntity) {
        viewModelScope.launch {
            dao.deleteCareStaff(staff)
            post("Capster ${staff.name} dihapus")
        }
    }

    fun addCareBooking(
        customerName: String,
        customerPhone: String,
        serviceName: String,
        staff: CareStaffEntity,
        price: Long
    ) {
        viewModelScope.launch {
            val commission = (price * staff.commissionPercent) / 100L
            dao.upsertCareBooking(
                CareBookingEntity(
                    customerName = customerName.trim(),
                    customerPhone = customerPhone.trim(),
                    serviceName = serviceName.trim(),
                    staffId = staff.id,
                    staffName = staff.name,
                    commissionPercent = staff.commissionPercent,
                    price = price.coerceAtLeast(0L),
                    commissionAmount = commission,
                    status = "WAITING"
                )
            )
            post("Booking $serviceName di-assign ke ${staff.name}")
        }
    }

    fun advanceCareBooking(booking: CareBookingEntity) {
        viewModelScope.launch {
            val next = when (booking.status) {
                "WAITING" -> "IN_SERVICE"
                "IN_SERVICE" -> "DONE"
                else -> "DONE"
            }
            dao.upsertCareBooking(booking.copy(status = next))
            val lbl = when (next) { "IN_SERVICE" -> "Sedang Dikerjakan"; "DONE" -> "Selesai & Komisi Dicatat"; else -> next }
            post("${booking.customerName}: $lbl")
        }
    }

    fun deleteCareBooking(booking: CareBookingEntity) {
        viewModelScope.launch {
            dao.deleteCareBooking(booking)
            post("Booking ${booking.customerName} dihapus")
        }
    }

    // ===== CELL ACTIONS =====
    fun adjustWalletBalance(wallet: CellWalletEntity, delta: Long) {
        viewModelScope.launch {
            dao.upsertCellWallet(wallet.copy(balance = (wallet.balance + delta).coerceAtLeast(0L)))
            post("Saldo ${wallet.name} diperbarui")
        }
    }

    fun transferWallet(from: CellWalletEntity, to: CellWalletEntity, amount: Long) {
        viewModelScope.launch {
            dao.transferWalletBalance(from.id, to.id, amount)
            post("Transfer ${from.name} → ${to.name} berhasil")
        }
    }

    fun deleteCellTx(tx: CellTransactionEntity) {
        viewModelScope.launch {
            dao.deleteCellTransaction(tx)
            post("Riwayat transaksi loket dihapus")
        }
    }

    fun recordCellTx(
        txType: String,
        provider: String,
        targetNumber: String,
        wallet: CellWalletEntity,
        costAmount: Long,
        sellAmount: Long,
        adminFee: Long,
        member: CellMemberEntity?,
        customerName: String,
        isDebt: Boolean
    ) {
        viewModelScope.launch {
            val pts = ((sellAmount + adminFee) / 25000L).toInt().coerceAtLeast(1)
            val tx = CellTransactionEntity(
                txType = txType,
                provider = provider.trim(),
                targetNumber = targetNumber.trim(),
                walletId = wallet.id,
                walletName = wallet.name,
                costAmount = costAmount.coerceAtLeast(0L),
                sellAmount = sellAmount.coerceAtLeast(0L),
                adminFee = adminFee.coerceAtLeast(0L),
                customerName = member?.name ?: customerName.ifBlank { "Pelanggan Umum" },
                isDebt = isDebt,
                pointsEarned = if (member != null || isDebt) pts else 0
            )
            dao.recordCellTransactionAtomic(tx, member?.id, if (member == null && isDebt) customerName else null)
            post("Transaksi $provider tercatat${if (isDebt) " (piutang)" else ""}")
        }
    }

    fun settleMemberDebt(member: CellMemberEntity, amount: Long, receiverWalletId: Long? = null) {
        viewModelScope.launch {
            dao.settleMemberDebtAtomic(member.id, amount, receiverWalletId)
            post("Pembayaran piutang ${member.name} dicatat")
        }
    }

    fun addCellMember(name: String, phone: String) {
        viewModelScope.launch {
            dao.upsertCellMember(CellMemberEntity(name = name.trim(), phone = phone.trim()))
            post("Member $name ditambahkan")
        }
    }

    fun deleteCellMember(member: CellMemberEntity) {
        viewModelScope.launch {
            dao.deleteCellMember(member)
            post("Member ${member.name} dihapus")
        }
    }

    // ===== CRAFT ACTIONS =====
    fun addCraftMaterial(name: String, unit: String, stockQty: Double, minStock: Double, costPerUnit: Long) {
        viewModelScope.launch {
            dao.upsertCraftMaterial(
                CraftMaterialEntity(
                    name = name.trim(),
                    unit = unit.ifBlank { "pcs" },
                    stockQty = stockQty.coerceAtLeast(0.0),
                    minStock = minStock.coerceAtLeast(0.0),
                    costPerUnit = costPerUnit.coerceAtLeast(0L)
                )
            )
            post("Bahan $name tersimpan")
        }
    }

    fun restockCraftMaterial(mat: CraftMaterialEntity, addQty: Double) {
        viewModelScope.launch {
            dao.upsertCraftMaterial(mat.copy(stockQty = mat.stockQty + addQty))
            post("Stok ${mat.name} +${addQty.toInt()} ${mat.unit}")
        }
    }

    fun updateCraftMaterial(mat: CraftMaterialEntity) {
        viewModelScope.launch {
            dao.upsertCraftMaterial(mat)
            post("Bahan ${mat.name} diperbarui")
        }
    }

    fun deleteCraftMaterial(mat: CraftMaterialEntity) {
        viewModelScope.launch {
            dao.deleteCraftMaterial(mat)
            post("Bahan ${mat.name} dihapus")
        }
    }

    fun saveCraftRecipe(recipe: CraftRecipeEntity, ingredients: List<CraftRecipeIngredientEntity>) {
        viewModelScope.launch {
            dao.saveCraftRecipeWithIngredients(recipe, ingredients)
            post("Resep HPP \"${recipe.productName}\" tersimpan")
        }
    }

    fun deleteCraftRecipe(recipe: CraftRecipeEntity) {
        viewModelScope.launch {
            dao.deleteIngredientsForRecipe(recipe.id)
            dao.deleteCraftRecipe(recipe)
            post("Resep \"${recipe.productName}\" dihapus")
        }
    }

    fun createCraftOrder(recipe: CraftRecipeEntity, customerName: String, quantity: Int) {
        viewModelScope.launch {
            val qty = quantity.coerceAtLeast(1)
            val orderNo = "CRF-${codeSuffix()}"
            dao.createCraftOrderDeductMaterials(
                CraftOrderEntity(
                    orderNo = orderNo,
                    recipeId = recipe.id,
                    productName = recipe.productName,
                    customerName = customerName.ifBlank { "Pelanggan Umum" },
                    quantity = qty,
                    totalPrice = recipe.sellPrice * qty,
                    totalHpp = recipe.hppTotal * qty,
                    status = "PRODUCTION"
                )
            )
            post("Order $orderNo dibuat & bahan baku terpotong otomatis!")
        }
    }

    fun advanceCraftOrder(order: CraftOrderEntity) {
        viewModelScope.launch {
            val next = when (order.status) {
                "PRODUCTION" -> "READY"
                "READY" -> "DELIVERED"
                else -> "DELIVERED"
            }
            dao.upsertCraftOrder(order.copy(status = next))
            post("${order.orderNo}: ${when (next) { "READY" -> "Siap Kirim"; "DELIVERED" -> "Selesai"; else -> next }}")
        }
    }

    fun deleteCraftOrder(order: CraftOrderEntity) {
        viewModelScope.launch {
            dao.deleteCraftOrder(order)
            post("${order.orderNo} dihapus")
        }
    }

    // ===== RENT ACTIONS =====
    fun addRentUnit(code: String, name: String, category: String, dailyRate: Long, lateFeePerDay: Long, deposit: Long) {
        viewModelScope.launch {
            dao.upsertRentUnit(
                RentUnitEntity(
                    code = code.trim().uppercase(Locale.US),
                    name = name.trim(),
                    category = category,
                    dailyRate = dailyRate.coerceAtLeast(0L),
                    lateFeePerDay = lateFeePerDay.coerceAtLeast(0L),
                    defaultDeposit = deposit.coerceAtLeast(0L),
                    status = "AVAILABLE"
                )
            )
            post("Unit $name ditambahkan")
        }
    }

    fun startRental(unit: RentUnitEntity, renterName: String, renterPhone: String, idCardType: String, days: Int, deposit: Long) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val d = days.coerceAtLeast(1)
            dao.startRentalAtomic(
                RentBookingEntity(
                    unitId = unit.id,
                    unitName = unit.name,
                    unitCategory = unit.category,
                    renterName = renterName.trim(),
                    renterPhone = renterPhone.trim(),
                    idCardType = idCardType,
                    days = d,
                    startAt = now,
                    dueAt = now + d * 86_400_000L,
                    rentalFee = unit.dailyRate * d,
                    depositAmount = deposit.coerceAtLeast(0L),
                    status = "ACTIVE"
                )
            )
            post("${unit.name} disewakan ke $renterName")
        }
    }

    fun calculateLateFee(booking: RentBookingEntity, lateFeePerDay: Long): Pair<Int, Long> {
        val now = booking.returnedAt ?: System.currentTimeMillis()
        if (now <= booking.dueAt) return 0 to 0L
        val overdueMs = now - booking.dueAt
        val lateDays = ceil(overdueMs.toDouble() / 86_400_000.0).toInt().coerceAtLeast(1)
        return lateDays to (lateDays * lateFeePerDay)
    }

    fun returnRental(booking: RentBookingEntity, lateFee: Long) {
        viewModelScope.launch {
            dao.returnRentalAtomic(booking, lateFee)
            val refund = (booking.depositAmount - lateFee).coerceAtLeast(0L)
            post("${booking.unitName} kembali! Denda: Rp $lateFee • Kembali deposit: Rp $refund")
        }
    }

    fun updateRentUnit(unit: RentUnitEntity) {
        viewModelScope.launch {
            dao.upsertRentUnit(unit)
            post("Unit ${unit.name} diperbarui")
        }
    }

    fun deleteRentUnit(unit: RentUnitEntity) {
        viewModelScope.launch {
            dao.deleteRentUnit(unit)
            post("Unit ${unit.name} dihapus")
        }
    }

    fun deleteRentBooking(booking: RentBookingEntity) {
        viewModelScope.launch {
            dao.deleteRentBooking(booking)
            post("Jadwal sewa ${booking.unitName} dihapus")
        }
    }
}
