package com.example.ui.ecosystem

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Key
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.ecosystem.RentBookingEntity
import com.example.data.ecosystem.RentUnitEntity
import com.example.ui.pos.ModernElevatedCard
import com.example.ui.pos.ModernEmptyState
import com.example.ui.pos.SlidingSegmentedControl
import com.example.util.formatDateOnly
import com.example.util.formatRupiah

@Composable
fun RentScreen(
    units: List<RentUnitEntity>,
    bookings: List<RentBookingEntity>,
    calculateLateFee: (RentBookingEntity, Long) -> Pair<Int, Long>,
    onAddUnit: (String, String, String, Long, Long, Long) -> Unit,
    onUpdateUnit: (RentUnitEntity) -> Unit = {},
    onDeleteUnit: (RentUnitEntity) -> Unit = {},
    onStartRental: (RentUnitEntity, String, String, String, Int, Long) -> Unit,
    onReturnRental: (RentBookingEntity, Long) -> Unit,
    onDeleteBooking: (RentBookingEntity) -> Unit = {},
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var tab by remember { mutableIntStateOf(0) }
    var categoryFilter by remember { mutableStateOf("Semua") }
    var rentUnitDialog by remember { mutableStateOf<RentUnitEntity?>(null) }
    var editingUnit by remember { mutableStateOf<RentUnitEntity?>(null) }
    var showUnitForm by remember { mutableStateOf(false) }

    val categories = listOf("Semua", "Motor", "Kamera", "Camping", "PS", "Karaoke")
    val availableCount = units.count { it.status == "AVAILABLE" }
    val activeBookings = bookings.filter { it.status == "ACTIVE" }
    val totalDepositHeld = activeBookings.sumOf { it.depositAmount }

    val filteredUnits = remember(units, categoryFilter) {
        if (categoryFilter == "Semua") units else units.filter { it.category.equals(categoryFilter, true) }
    }
    val unitById = remember(units) { units.associateBy { it.id } }

    Scaffold(
        floatingActionButton = {
            if (tab == 0) {
                FloatingActionButton(
                    onClick = { editingUnit = null; showUnitForm = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White,
                    shape = CircleShape,
                    modifier = Modifier.testTag("rent_add_unit_fab")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Tambah unit sewa")
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.navigationBars
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(bottom = padding.calculateBottomPadding())) {
            EcosystemModuleHeader(
                title = "Naysoft Rent",
                subtitle = "Jadwal unit, deposit & denda telat otomatis",
                icon = Icons.Filled.Key,
                onBack = onBack,
                stat1Label = "Unit Siap",
                stat1Value = "$availableCount / ${units.size}",
                stat2Label = "Sedang Disewa",
                stat2Value = "${activeBookings.size} unit",
                stat3Label = "Deposit Ditahan",
                stat3Value = formatRupiah(totalDepositHeld)
            )
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                SlidingSegmentedControl(
                    options = listOf("Unit Sewa", "Jadwal & Aktif"),
                    selectedIndex = tab,
                    onSelect = { tab = it },
                    tagPrefix = "rent_tab"
                )
            }

            if (tab == 0) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(categories) { c ->
                        FilterChip(selected = categoryFilter == c, onClick = { categoryFilter = c }, label = { Text(c) })
                    }
                }
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 92.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(filteredUnits, key = { it.id }) { u ->
                        val isAvail = u.status == "AVAILABLE"
                        ModernElevatedCard(shape = RoundedCornerShape(20.dp)) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(u.code, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                                            EcoStatusChip(if (isAvail) "Tersedia" else "Disewa", if (isAvail) MaterialTheme.colorScheme.tertiary else Color(0xFFEA580C))
                                        }
                                        Text(u.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text("${u.category} • ${formatRupiah(u.dailyRate)}/hari", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                                        Text("Deposit ${formatRupiah(u.defaultDeposit)} • Denda ${formatRupiah(u.lateFeePerDay)}/hr", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(onClick = { editingUnit = u; showUnitForm = true }) {
                                            Icon(Icons.Filled.Edit, contentDescription = "Edit unit", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                        }
                                        if (isAvail) {
                                            IconButton(onClick = { onDeleteUnit(u) }) {
                                                Icon(Icons.Filled.Delete, contentDescription = "Hapus unit", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                        Button(
                                            onClick = { rentUnitDialog = u },
                                            enabled = isAvail,
                                            shape = CircleShape,
                                            modifier = Modifier.height(48.dp)
                                        ) { Text("Sewakan") }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    if (bookings.isEmpty()) {
                        item {
                            ModernEmptyState(
                                icon = Icons.Filled.Key,
                                title = "Belum ada jadwal sewa",
                                description = "Pilih unit pada tab Unit Sewa untuk memulai penyewaan."
                            )
                        }
                    } else {
                        items(bookings, key = { it.id }) { b ->
                            val rate = unitById[b.unitId]?.lateFeePerDay ?: 50000L
                            val (lateDays, lateFee) = calculateLateFee(b, rate)
                            val isActive = b.status == "ACTIVE"
                            ModernElevatedCard(shape = RoundedCornerShape(20.dp)) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(b.unitName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        EcoStatusChip(
                                            text = when {
                                                !isActive -> "Kembali"
                                                lateDays > 0 -> "Telat ${lateDays}h"
                                                else -> "Aktif"
                                            },
                                            tint = when {
                                                !isActive -> MaterialTheme.colorScheme.tertiary
                                                lateDays > 0 -> MaterialTheme.colorScheme.error
                                                else -> MaterialTheme.colorScheme.primary
                                            }
                                        )
                                    }
                                    Text("Penyewa: ${b.renterName} (${b.idCardType}) • ${b.days} hari", style = MaterialTheme.typography.bodySmall)
                                    Text("Jatuh tempo: ${formatDateOnly(b.dueAt)} • Sewa ${formatRupiah(b.rentalFee)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Spacer(Modifier.height(6.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text("Deposit: ${formatRupiah(b.depositAmount)}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                            if (lateFee > 0) {
                                                Text(
                                                    "Denda otomatis: ${formatRupiah(lateFee)}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.error,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            IconButton(onClick = { onDeleteBooking(b) }) {
                                                Icon(Icons.Filled.Delete, contentDescription = "Hapus jadwal", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                            }
                                            if (isActive) {
                                                Button(
                                                    onClick = { onReturnRental(b, lateFee) },
                                                    shape = CircleShape,
                                                    modifier = Modifier.height(48.dp)
                                                ) { Text("Kembalikan") }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    rentUnitDialog?.let { u ->
        var renter by remember { mutableStateOf("") }
        var phone by remember { mutableStateOf("") }
        var idCard by remember { mutableStateOf("KTP") }
        var days by remember { mutableStateOf("1") }
        var deposit by remember { mutableStateOf(u.defaultDeposit.toString()) }
        val d = days.toIntOrNull()?.coerceAtLeast(1) ?: 1
        AlertDialog(
            onDismissRequest = { rentUnitDialog = null },
            title = { Text("Sewa ${u.name}") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = renter, onValueChange = { renter = it }, label = { Text("Nama Penyewa *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("No. WA") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(value = days, onValueChange = { days = it.filter(Char::isDigit) }, label = { Text("Lama (hari)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = idCard, onValueChange = { idCard = it }, label = { Text("Jaminan") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = deposit, onValueChange = { deposit = it.filter(Char::isDigit) }, label = { Text("Deposit (Rp)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                    Text("Total sewa $d hari: ${formatRupiah(u.dailyRate * d)}", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (renter.isNotBlank()) {
                        onStartRental(u, renter, phone, idCard, d, deposit.toLongOrNull() ?: u.defaultDeposit)
                        rentUnitDialog = null
                    }
                }, shape = CircleShape) { Text("Mulai Sewa") }
            },
            dismissButton = { TextButton(onClick = { rentUnitDialog = null }) { Text("Batal") } }
        )
    }

    if (showUnitForm) {
        val init = editingUnit
        var code by remember(init) { mutableStateOf(init?.code ?: "") }
        var name by remember(init) { mutableStateOf(init?.name ?: "") }
        var cat by remember(init) { mutableStateOf(init?.category ?: "Motor") }
        var rate by remember(init) { mutableStateOf((init?.dailyRate ?: 100000L).toString()) }
        var late by remember(init) { mutableStateOf((init?.lateFeePerDay ?: 50000L).toString()) }
        var dep by remember(init) { mutableStateOf((init?.defaultDeposit ?: 150000L).toString()) }
        AlertDialog(
            onDismissRequest = { showUnitForm = false },
            title = { Text(if (init == null) "Tambah Unit Rental" else "Edit Unit ${init.code}") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(value = code, onValueChange = { code = it }, label = { Text("Kode *") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = cat, onValueChange = { cat = it }, label = { Text("Kategori") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nama Unit *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(value = rate, onValueChange = { rate = it.filter(Char::isDigit) }, label = { Text("Tarif/Hr") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = late, onValueChange = { late = it.filter(Char::isDigit) }, label = { Text("Denda/Hr") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = dep, onValueChange = { dep = it.filter(Char::isDigit) }, label = { Text("Deposit Default") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (code.isNotBlank() && name.isNotBlank()) {
                        val r = rate.toLongOrNull() ?: 0L
                        val l = late.toLongOrNull() ?: 0L
                        val d = dep.toLongOrNull() ?: 0L
                        if (init == null) {
                            onAddUnit(code, name, cat, r, l, d)
                        } else {
                            onUpdateUnit(init.copy(code = code.trim().uppercase(), name = name.trim(), category = cat.ifBlank { "Motor" }.trim(), dailyRate = r, lateFeePerDay = l, defaultDeposit = d))
                        }
                        showUnitForm = false
                    }
                }, shape = CircleShape) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showUnitForm = false }) { Text("Batal") } }
        )
    }
}
