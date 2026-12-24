package com.example.ui.ecosystem

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.TableBar
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import com.example.data.ecosystem.DiningTableEntity
import com.example.data.ecosystem.KitchenOrderEntity
import com.example.data.ecosystem.KitchenStatus
import com.example.data.ecosystem.TableStatus
import com.example.ui.pos.ModernElevatedCard
import com.example.ui.pos.ModernEmptyState
import com.example.ui.pos.SlidingSegmentedControl
import com.example.ui.pos.pressScaleClickable
import com.example.util.formatDateTime
import com.example.util.formatRupiah

@Composable
fun FnbScreen(
    tables: List<DiningTableEntity>,
    kitchenOrders: List<KitchenOrderEntity>,
    onUpdateTable: (DiningTableEntity, TableStatus, String, Long) -> Unit,
    onAddTable: (String, Int, String) -> Unit = { _, _, _ -> },
    onDeleteTable: (DiningTableEntity) -> Unit = {},
    onAddKitchenOrder: (String, String, String, Long) -> Unit,
    onAdvanceKitchenOrder: (KitchenOrderEntity) -> Unit,
    onDeleteKitchenOrder: (KitchenOrderEntity) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var tab by remember { mutableIntStateOf(0) }
    var selectedTable by remember { mutableStateOf<DiningTableEntity?>(null) }
    var showAddOrder by remember { mutableStateOf(false) }
    var showAddTable by remember { mutableStateOf(false) }

    val occupiedCount = tables.count { it.status != TableStatus.EMPTY.name }
    val activeKdsCount = kitchenOrders.count { it.status != KitchenStatus.SERVED.name }
    val totalActiveBill = tables.sumOf { it.activeAmount }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { if (tab == 0) showAddTable = true else showAddOrder = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier.testTag("fnb_add_order_fab")
            ) {
                Icon(Icons.Filled.Add, contentDescription = if (tab == 0) "Tambah meja" else "Tambah pesanan dapur")
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.navigationBars
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(bottom = padding.calculateBottomPadding())) {
            EcosystemModuleHeader(
                title = "Naysoft F&B",
                subtitle = "Manajemen meja & pesanan dapur (KDS)",
                icon = Icons.Filled.Restaurant,
                onBack = onBack,
                stat1Label = "Meja Terisi",
                stat1Value = "$occupiedCount / ${tables.size}",
                stat2Label = "Antrean Dapur",
                stat2Value = "$activeKdsCount tiket",
                stat3Label = "Bill Berjalan",
                stat3Value = formatRupiah(totalActiveBill)
            )
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                SlidingSegmentedControl(
                    options = listOf("Manajemen Meja", "Dapur (KDS)"),
                    icons = listOf(Icons.Filled.TableBar, Icons.Filled.Kitchen),
                    selectedIndex = tab,
                    onSelect = { tab = it },
                    tagPrefix = "fnb_tab"
                )
            }
            AnimatedContent(
                targetState = tab,
                transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(150)) },
                label = "fnb_tab_anim",
                modifier = Modifier.weight(1f)
            ) { activeTab ->
                if (activeTab == 0) {
                    LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 92.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(tables.chunked(2)) { pair ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                pair.forEach { tbl ->
                                    val st = TableStatus.safe(tbl.status)
                                    val tint = when (st) {
                                        TableStatus.EMPTY -> MaterialTheme.colorScheme.tertiary
                                        TableStatus.OCCUPIED -> Color(0xFFEA580C)
                                        TableStatus.BILL_REQUESTED -> MaterialTheme.colorScheme.error
                                    }
                                    ModernElevatedCard(
                                        shape = RoundedCornerShape(20.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .pressScaleClickable { selectedTable = tbl }
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(tbl.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                                EcoStatusChip(st.label, tint)
                                            }
                                            Spacer(Modifier.height(4.dp))
                                            Text("${tbl.area} • ${tbl.capacity} kursi", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Spacer(Modifier.height(8.dp))
                                            if (st == TableStatus.EMPTY) {
                                                Text("Siap digunakan", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.tertiary, fontWeight = FontWeight.Medium)
                                            } else {
                                                Text(tbl.guestName.ifBlank { "Tamu" }, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                                                Text(formatRupiah(tbl.activeAmount), style = MaterialTheme.typography.titleSmall, color = tint, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                                if (pair.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 92.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (kitchenOrders.isEmpty()) {
                            item {
                                ModernEmptyState(
                                    icon = Icons.Filled.Kitchen,
                                    title = "Dapur bersih",
                                    description = "Belum ada tiket pesanan dapur. Tekan tombol + untuk kirim pesanan."
                                )
                            }
                        } else {
                            items(kitchenOrders, key = { it.id }) { order ->
                                val st = KitchenStatus.safe(order.status)
                                val tint = when (st) {
                                    KitchenStatus.QUEUED -> MaterialTheme.colorScheme.secondary
                                    KitchenStatus.COOKING -> Color(0xFFEA580C)
                                    KitchenStatus.READY -> MaterialTheme.colorScheme.tertiary
                                    KitchenStatus.SERVED -> MaterialTheme.colorScheme.onSurfaceVariant
                                }
                                ModernElevatedCard(shape = RoundedCornerShape(20.dp)) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text("${order.tableName} • ${order.orderNumber}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                                Text(formatDateTime(order.createdAt), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                            EcoStatusChip(st.label, tint)
                                        }
                                        Spacer(Modifier.height(8.dp))
                                        Text(order.itemsSummary, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                        if (order.note.isNotBlank()) {
                                            Text("Catatan: ${order.note}", style = MaterialTheme.typography.labelSmall, color = Color(0xFFEA580C))
                                        }
                                        Spacer(Modifier.height(10.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(formatRupiah(order.totalAmount), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                IconButton(onClick = { onDeleteKitchenOrder(order) }) {
                                                    Icon(Icons.Filled.DeleteOutline, contentDescription = "Hapus pesanan", tint = MaterialTheme.colorScheme.error)
                                                }
                                                if (st != KitchenStatus.SERVED) {
                                                    Button(
                                                        onClick = { onAdvanceKitchenOrder(order) },
                                                        shape = CircleShape,
                                                        modifier = Modifier.height(48.dp)
                                                    ) {
                                                        Text(
                                                            when (st) {
                                                                KitchenStatus.QUEUED -> "Mulai Masak"
                                                                KitchenStatus.COOKING -> "Siap Saji"
                                                                KitchenStatus.READY -> "Disajikan"
                                                                KitchenStatus.SERVED -> "Selesai"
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
        }
    }

    selectedTable?.let { tbl ->
        var guest by remember(tbl.id) { mutableStateOf(tbl.guestName) }
        var reserveInfo by remember(tbl.id) { mutableStateOf("") }
        var amount by remember(tbl.id) { mutableStateOf(if (tbl.activeAmount > 0) tbl.activeAmount.toString() else "") }
        AlertDialog(
            onDismissRequest = { selectedTable = null },
            title = { Text("Kelola ${tbl.name}") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(value = guest, onValueChange = { guest = it }, label = { Text("Nama Tamu") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = reserveInfo, onValueChange = { reserveInfo = it }, label = { Text("Jam Reservasi / No. HP (opsional)") }, placeholder = { Text("Misal: 19:00 • 0812xxx") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = amount, onValueChange = { amount = it.filter(Char::isDigit) }, label = { Text("Total Bill (Rp)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                    val mergedGuest = if (reserveInfo.isBlank()) guest.trim() else "${guest.ifBlank { "Tamu" }.trim()} ($reserveInfo)"
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(onClick = { onUpdateTable(tbl, TableStatus.EMPTY, "", 0); selectedTable = null }, modifier = Modifier.weight(1f)) { Text("Kosongkan", maxLines = 1) }
                        Button(onClick = { onUpdateTable(tbl, TableStatus.OCCUPIED, mergedGuest, amount.toLongOrNull() ?: 0); selectedTable = null }, modifier = Modifier.weight(1f)) { Text("Terisi", maxLines = 1) }
                    }
                    OutlinedButton(
                        onClick = { onUpdateTable(tbl, TableStatus.BILL_REQUESTED, mergedGuest, amount.toLongOrNull() ?: 0); selectedTable = null },
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Tandai Minta Bill", color = MaterialTheme.colorScheme.error) }
                    OutlinedButton(
                        onClick = { onDeleteTable(tbl); selectedTable = null },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.width(6.dp))
                        Text("Hapus Meja", color = MaterialTheme.colorScheme.error)
                    }
                }
            },
            confirmButton = { TextButton(onClick = { selectedTable = null }) { Text("Tutup") } }
        )
    }

    if (showAddTable) {
        var name by remember { mutableStateOf("Meja ${tables.size + 1}") }
        var area by remember { mutableStateOf("Indoor") }
        var cap by remember { mutableStateOf("4") }
        AlertDialog(
            onDismissRequest = { showAddTable = false },
            title = { Text("Tambah Meja Baru") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nama Meja") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = area, onValueChange = { area = it }, label = { Text("Area") }, singleLine = true, modifier = Modifier.weight(1.3f))
                        OutlinedTextField(value = cap, onValueChange = { cap = it.filter(Char::isDigit) }, label = { Text("Kursi") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.isNotBlank()) {
                            onAddTable(name.trim(), cap.toIntOrNull() ?: 4, area.ifBlank { "Indoor" })
                            showAddTable = false
                        }
                    },
                    shape = CircleShape
                ) { Text("Tambah") }
            },
            dismissButton = { TextButton(onClick = { showAddTable = false }) { Text("Batal") } }
        )
    }

    if (showAddOrder) {
        var tableName by remember { mutableStateOf(tables.firstOrNull()?.name ?: "Meja 01") }
        var itemsText by remember { mutableStateOf("") }
        var note by remember { mutableStateOf("") }
        var total by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddOrder = false },
            title = { Text("Pesanan Dapur Baru") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(value = tableName, onValueChange = { tableName = it }, label = { Text("Meja / Takeaway") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = itemsText, onValueChange = { itemsText = it }, label = { Text("Daftar Menu") }, placeholder = { Text("Misal: 2x Nasi Goreng, 2x Es Teh") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Catatan Koki (opsional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = total, onValueChange = { total = it.filter(Char::isDigit) }, label = { Text("Total Harga (Rp)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (itemsText.isNotBlank()) {
                            onAddKitchenOrder(tableName, itemsText, note, total.toLongOrNull() ?: 0L)
                            showAddOrder = false
                        }
                    },
                    shape = CircleShape
                ) { Text("Kirim ke Dapur") }
            },
            dismissButton = { TextButton(onClick = { showAddOrder = false }) { Text("Batal") } }
        )
    }
}
