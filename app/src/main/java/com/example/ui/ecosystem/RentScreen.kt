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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Key
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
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
    onStartRental: (RentUnitEntity, String, String, String, Int, Long) -> Unit,
    onReturnRental: (RentBookingEntity, Long) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var tab by remember { mutableIntStateOf(0) }
    var categoryFilter by remember { mutableStateOf("Semua") }
    var rentUnitDialog by remember { mutableStateOf<RentUnitEntity?>(null) }
    var showAddUnit by remember { mutableStateOf(false) }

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
                    onClick = { showAddUnit = true },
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
        contentWindowInsets = WindowInsets.safeDrawing
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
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
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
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
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = renter, onValueChange = { renter = it }, label = { Text("Nama Penyewa *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("No. WA") }, singleLine = true, modifier = Modifier.fillMaxWidth())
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

    if (showAddUnit) {
        var code by remember { mutableStateOf("") }
        var name by remember { mutableStateOf("") }
        var cat by remember { mutableStateOf("Motor") }
        var rate by remember { mutableStateOf("100000") }
        var late by remember { mutableStateOf("50000") }
        var dep by remember { mutableStateOf("150000") }
        AlertDialog(
            onDismissRequest = { showAddUnit = false },
            title = { Text("Tambah Unit Rental") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                        onAddUnit(code, name, cat, rate.toLongOrNull() ?: 0L, late.toLongOrNull() ?: 0L, dep.toLongOrNull() ?: 0L)
                        showAddUnit = false
                    }
                }, shape = CircleShape) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showAddUnit = false }) { Text("Batal") } }
        )
    }
}
