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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import com.example.data.ecosystem.WoStatus
import com.example.data.ecosystem.WorkshopOrderEntity
import com.example.ui.pos.ModernElevatedCard
import com.example.ui.pos.ModernEmptyState
import com.example.ui.pos.SlidingSegmentedControl
import com.example.util.formatDateTime
import com.example.util.formatRupiah

@Composable
fun BengkelScreen(
    orders: List<WorkshopOrderEntity>,
    onAddOrder: (String, String, String, String, String, String, String, Long, Long) -> Unit,
    onAdvanceStatus: (WorkshopOrderEntity) -> Unit,
    onDeleteOrder: (WorkshopOrderEntity) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var tab by remember { mutableIntStateOf(0) } // 0 = WO Aktif, 1 = Riwayat per Plat
    var plateQuery by remember { mutableStateOf("") }
    var showAdd by remember { mutableStateOf(false) }

    val activeWo = orders.filter { it.status != WoStatus.PAID.name }
    val paidTotal = orders.filter { it.status == WoStatus.PAID.name }.sumOf { it.totalCost }

    val displayed = remember(orders, tab, plateQuery) {
        val base = if (tab == 0) activeWo else orders
        val q = plateQuery.trim()
        if (q.isEmpty()) base else base.filter {
            it.plateNumber.contains(q, true) || it.vehicleName.contains(q, true) || it.customerName.contains(q, true)
        }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAdd = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier.testTag("bengkel_add_wo_fab")
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Buat Work Order baru")
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            EcosystemModuleHeader(
                title = "Naysoft Bengkel",
                subtitle = "Work Order digital & riwayat servis per plat",
                icon = Icons.Filled.Build,
                onBack = onBack,
                stat1Label = "WO Aktif",
                stat1Value = "${activeWo.size} unit",
                stat2Label = "Total Riwayat",
                stat2Value = "${orders.size} servis",
                stat3Label = "Pendapatan Lunas",
                stat3Value = formatRupiah(paidTotal)
            )
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SlidingSegmentedControl(
                    options = listOf("Work Order Aktif", "Riwayat Plat Nomor"),
                    selectedIndex = tab,
                    onSelect = { tab = it },
                    tagPrefix = "bengkel_tab"
                )
                OutlinedTextField(
                    value = plateQuery,
                    onValueChange = { plateQuery = it },
                    placeholder = { Text("Cari plat nomor (misal: D 4821 ABC)...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                    singleLine = true,
                    shape = CircleShape,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        unfocusedBorderColor = Color.Transparent
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                if (displayed.isEmpty()) {
                    item {
                        ModernEmptyState(
                            icon = Icons.Filled.Build,
                            title = "Tidak ada Work Order",
                            description = "Buat Work Order baru dengan tombol + atau ubah pencarian plat nomor."
                        )
                    }
                } else {
                    items(displayed, key = { it.id }) { wo ->
                        val st = WoStatus.safe(wo.status)
                        val tint = when (st) {
                            WoStatus.WAITING -> MaterialTheme.colorScheme.secondary
                            WoStatus.PROGRESS -> Color(0xFF2563EB)
                            WoStatus.READY -> MaterialTheme.colorScheme.tertiary
                            WoStatus.PAID -> MaterialTheme.colorScheme.primary
                        }
                        ModernElevatedCard(shape = RoundedCornerShape(20.dp)) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFF0F1E1D)) {
                                        Text(
                                            wo.plateNumber,
                                            color = Color.White,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                    EcoStatusChip(st.label, tint)
                                }
                                Spacer(Modifier.height(8.dp))
                                Text("${wo.vehicleName} • ${wo.customerName}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("${wo.woNumber} • Mekanik: ${wo.mechanicName} • ${formatDateTime(wo.createdAt)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.height(6.dp))
                                Text("Keluhan: ${wo.complaint}", style = MaterialTheme.typography.bodySmall)
                                if (wo.spareparts.isNotBlank()) {
                                    Text("Sparepart: ${wo.spareparts}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                }
                                Spacer(Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("Jasa ${formatRupiah(wo.laborCost)} + Part ${formatRupiah(wo.partsCost)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(formatRupiah(wo.totalCost), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(onClick = { onDeleteOrder(wo) }) {
                                            Icon(Icons.Filled.DeleteOutline, contentDescription = "Hapus WO", tint = MaterialTheme.colorScheme.error)
                                        }
                                        if (st != WoStatus.PAID) {
                                            Button(onClick = { onAdvanceStatus(wo) }, shape = CircleShape, modifier = Modifier.height(48.dp)) {
                                                Text(
                                                    when (st) {
                                                        WoStatus.WAITING -> "Kerjakan"
                                                        WoStatus.PROGRESS -> "Siap Ambil"
                                                        WoStatus.READY -> "Bayar Lunas"
                                                        WoStatus.PAID -> "Lunas"
                                                    }
                                                )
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

    if (showAdd) {
        var plate by remember { mutableStateOf("") }
        var vehicle by remember { mutableStateOf("") }
        var cust by remember { mutableStateOf("") }
        var phone by remember { mutableStateOf("") }
        var complaint by remember { mutableStateOf("") }
        var parts by remember { mutableStateOf("") }
        var mech by remember { mutableStateOf("Asep") }
        var labor by remember { mutableStateOf("45000") }
        var partsCost by remember { mutableStateOf("0") }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Work Order Baru") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = plate, onValueChange = { plate = it }, label = { Text("Plat Nomor *") }, placeholder = { Text("D 1234 AB") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = vehicle, onValueChange = { vehicle = it }, label = { Text("Merk / Tipe Kendaraan") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = cust, onValueChange = { cust = it }, label = { Text("Nama Pemilik") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("No. WA Pemilik") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = complaint, onValueChange = { complaint = it }, label = { Text("Keluhan / Servis *") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = parts, onValueChange = { parts = it }, label = { Text("Sparepart Dipakai") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = mech, onValueChange = { mech = it }, label = { Text("Nama Mekanik") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = labor, onValueChange = { labor = it.filter(Char::isDigit) }, label = { Text("Biaya Jasa") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = partsCost, onValueChange = { partsCost = it.filter(Char::isDigit) }, label = { Text("Harga Part") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (plate.isNotBlank() && complaint.isNotBlank()) {
                            onAddOrder(plate, vehicle.ifBlank { "Kendaraan" }, cust.ifBlank { "Pelanggan" }, phone, complaint, parts, mech, labor.toLongOrNull() ?: 0L, partsCost.toLongOrNull() ?: 0L)
                            showAdd = false
                        }
                    },
                    shape = CircleShape
                ) { Text("Simpan WO") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Batal") } }
        )
    }
}
