package com.example.ui.ecosystem

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.data.ecosystem.CellRepairEntity
import com.example.data.ecosystem.CellRepairStatus
import com.example.ui.pos.ModernElevatedCard
import com.example.ui.pos.ModernSquircleIcon
import com.example.ui.theme.JetBrainsMono
import com.example.util.formatRupiah

@Composable
fun CellRepairScreen(
    repairs: List<CellRepairEntity>,
    onSave: (CellRepairEntity) -> Unit,
    onAdvance: (CellRepairEntity) -> Unit,
    onDelete: (Long) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    var searchQuery by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf("ALL") }
    var editing by remember { mutableStateOf<CellRepairEntity?>(null) }
    var showForm by remember { mutableStateOf(false) }

    val activeCount = remember(repairs) { repairs.count { CellRepairStatus.safe(it.status) != CellRepairStatus.PAID } }
    val readyCount = remember(repairs) { repairs.count { CellRepairStatus.safe(it.status) == CellRepairStatus.READY } }
    val paidTotal = remember(repairs) { repairs.filter { CellRepairStatus.safe(it.status) == CellRepairStatus.PAID }.sumOf { it.totalCost } }

    val filtered = remember(repairs, searchQuery, statusFilter) {
        repairs.filter { item ->
            val matchStatus = statusFilter == "ALL" || item.status == statusFilter
            val q = searchQuery.trim().lowercase()
            val matchQuery = q.isEmpty() ||
                item.ticketNo.lowercase().contains(q) ||
                item.deviceBrand.lowercase().contains(q) ||
                item.deviceModel.lowercase().contains(q) ||
                item.imei.lowercase().contains(q) ||
                item.customerName.lowercase().contains(q) ||
                item.issue.lowercase().contains(q)
            matchStatus && matchQuery
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets.navigationBars,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { editing = null; showForm = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                modifier = Modifier.testTag("cell_repair_add_fab")
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Tambah Servis HP")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
        ) {
            EcosystemModuleHeader(
                title = "Servis HP Cell",
                subtitle = "Tiket IMEI, sparepart & status teknisi",
                icon = Icons.Filled.PhoneAndroid,
                onBack = onBack,
                stat1Label = "Aktif",
                stat1Value = activeCount.toString(),
                stat2Label = "Siap Ambil",
                stat2Value = readyCount.toString(),
                stat3Label = "Lunas",
                stat3Value = formatRupiah(paidTotal)
            )

            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    placeholder = { Text("Cari IMEI, merk HP, tiket, pelanggan...") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().testTag("cell_repair_search")
                )
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = statusFilter == "ALL",
                            onClick = { statusFilter = "ALL" },
                            label = { Text("Semua (${repairs.size})") }
                        )
                    }
                    items(CellRepairStatus.entries) { st ->
                        val cnt = repairs.count { it.status == st.name }
                        FilterChip(
                            selected = statusFilter == st.name,
                            onClick = { statusFilter = st.name },
                            label = { Text("${st.label} ($cnt)") }
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (filtered.isEmpty()) {
                    item {
                        Text(
                            text = "Belum ada tiket servis HP yang cocok.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 24.dp)
                        )
                    }
                } else {
                    items(filtered, key = { it.id }) { repair ->
                        val st = CellRepairStatus.safe(repair.status)
                        val tint = when (st) {
                            CellRepairStatus.WAITING -> Color(0xFF64748B)
                            CellRepairStatus.CHECKING -> Color(0xFF0284C7)
                            CellRepairStatus.PROGRESS -> Color(0xFFD97706)
                            CellRepairStatus.READY -> Color(0xFF059669)
                            CellRepairStatus.PAID -> Color(0xFF0F766E)
                        }
                        ModernElevatedCard(shape = RoundedCornerShape(18.dp), elevation = 2.dp) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    ModernSquircleIcon(
                                        icon = Icons.Filled.PhoneAndroid,
                                        tint = tint,
                                        contentDescription = repair.deviceModel,
                                        size = 44.dp,
                                        iconSize = 22.dp,
                                        cornerRadius = 14.dp
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${repair.ticketNo} • ${repair.deviceBrand} ${repair.deviceModel}",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = buildString {
                                                append(repair.customerName)
                                                if (repair.customerPhone.isNotBlank()) append(" (${repair.customerPhone})")
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    EcoStatusChip(text = st.label, tint = tint)
                                }
                                Spacer(Modifier.height(8.dp))
                                if (repair.imei.isNotBlank()) {
                                    Text(
                                        text = "IMEI: ${repair.imei}",
                                        fontFamily = JetBrainsMono,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text("Keluhan: ${repair.issue}", style = MaterialTheme.typography.bodySmall)
                                if (repair.partsUsed.isNotBlank()) {
                                    Text(
                                        text = "Sparepart: ${repair.partsUsed}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = "Teknisi: ${repair.technician} • Jasa ${formatRupiah(repair.laborCost)} • Part ${formatRupiah(repair.partsCost)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = formatRupiah(repair.totalCost),
                                        fontFamily = JetBrainsMono,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(onClick = { editing = repair; showForm = true }) {
                                            Icon(Icons.Filled.Edit, contentDescription = "Edit tiket servis", modifier = Modifier.size(18.dp))
                                        }
                                        IconButton(onClick = { onDelete(repair.id) }) {
                                            Icon(Icons.Filled.Delete, contentDescription = "Hapus tiket servis", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                        }
                                        if (st != CellRepairStatus.PAID) {
                                            Spacer(Modifier.width(4.dp))
                                            Button(onClick = { onAdvance(repair) }) {
                                                Text(st.next().label)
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

    if (showForm) {
        val current = editing
        var brand by remember(current) { mutableStateOf(current?.deviceBrand.orEmpty()) }
        var model by remember(current) { mutableStateOf(current?.deviceModel.orEmpty()) }
        var imei by remember(current) { mutableStateOf(current?.imei.orEmpty()) }
        var customer by remember(current) { mutableStateOf(current?.customerName.orEmpty()) }
        var phone by remember(current) { mutableStateOf(current?.customerPhone.orEmpty()) }
        var issue by remember(current) { mutableStateOf(current?.issue.orEmpty()) }
        var parts by remember(current) { mutableStateOf(current?.partsUsed.orEmpty()) }
        var tech by remember(current) { mutableStateOf(current?.technician ?: "Teknisi") }
        var laborText by remember(current) { mutableStateOf(current?.laborCost?.takeIf { it > 0 }?.toString().orEmpty()) }
        var partsCostText by remember(current) { mutableStateOf(current?.partsCost?.takeIf { it > 0 }?.toString().orEmpty()) }

        AlertDialog(
            onDismissRequest = { showForm = false },
            title = { Text(if (current == null) "Tiket Servis HP Baru" else "Edit Servis ${current.ticketNo}") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = brand, onValueChange = { brand = it }, label = { Text("Merk") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = model, onValueChange = { model = it }, label = { Text("Tipe/Model") }, singleLine = true, modifier = Modifier.weight(1.3f))
                    }
                    OutlinedTextField(value = imei, onValueChange = { imei = it }, label = { Text("IMEI / Serial (opsional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = customer, onValueChange = { customer = it }, label = { Text("Pelanggan") }, singleLine = true, modifier = Modifier.weight(1.2f))
                        OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("No. HP") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = issue, onValueChange = { issue = it }, label = { Text("Keluhan / Kerusakan") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = parts, onValueChange = { parts = it }, label = { Text("Sparepart (opsional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = tech, onValueChange = { tech = it }, label = { Text("Teknisi") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = laborText,
                            onValueChange = { laborText = it.filter(Char::isDigit) },
                            label = { Text("Biaya Jasa") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = partsCostText,
                            onValueChange = { partsCostText = it.filter(Char::isDigit) },
                            label = { Text("Harga Part") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (current != null) {
                        OutlinedButton(
                            onClick = { onDelete(current.id); showForm = false },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                            Spacer(Modifier.width(6.dp))
                            Text("Hapus Tiket", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = brand.isNotBlank() && model.isNotBlank() && customer.isNotBlank() && issue.isNotBlank(),
                    onClick = {
                        onSave(
                            CellRepairEntity(
                                id = current?.id ?: 0,
                                moduleCode = "CELL",
                                ticketNo = current?.ticketNo.orEmpty(),
                                deviceBrand = brand.trim(),
                                deviceModel = model.trim(),
                                imei = imei.trim(),
                                customerName = customer.trim(),
                                customerPhone = phone.trim(),
                                issue = issue.trim(),
                                partsUsed = parts.trim(),
                                technician = tech.ifBlank { "Teknisi" }.trim(),
                                laborCost = laborText.toLongOrNull() ?: 0L,
                                partsCost = partsCostText.toLongOrNull() ?: 0L,
                                status = current?.status ?: CellRepairStatus.WAITING.name
                            )
                        )
                        showForm = false
                    }
                ) { Text("Simpan") }
            },
            dismissButton = {
                TextButton(onClick = { showForm = false }) { Text("Batal") }
            }
        )
    }
}
