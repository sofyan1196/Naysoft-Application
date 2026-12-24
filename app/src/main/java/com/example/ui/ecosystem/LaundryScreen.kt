package com.example.ui.ecosystem

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.LocalLaundryService
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ecosystem.LaundryOrderEntity
import com.example.data.ecosystem.LaundryStatus
import com.example.ui.pos.ModernElevatedCard
import com.example.ui.pos.ModernEmptyState
import com.example.ui.pos.SlidingSegmentedControl
import com.example.util.formatRupiah
import com.example.util.sendWhatsAppMessage

@Composable
fun LaundryScreen(
    orders: List<LaundryOrderEntity>,
    onAddOrder: (String, String, String, String, Double, Long, Boolean) -> Unit,
    onAdvanceStatus: (LaundryOrderEntity) -> Unit,
    onTogglePaid: (LaundryOrderEntity) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    var filterStatus by remember { mutableStateOf<LaundryStatus?>(null) }
    var showAdd by remember { mutableStateOf(false) }

    val activeCount = orders.count { it.status != LaundryStatus.DONE.name }
    val readyCount = orders.count { it.status == LaundryStatus.READY.name }
    val revenueTotal = orders.filter { it.isPaid }.sumOf { it.totalAmount }

    val filtered = remember(orders, filterStatus) {
        if (filterStatus == null) orders else orders.filter { it.status == filterStatus?.name }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAdd = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier.testTag("laundry_add_fab")
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Tambah cucian")
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            EcosystemModuleHeader(
                title = "Naysoft Laundry",
                subtitle = "Cucian kiloan, satuan & tracking status",
                icon = Icons.Filled.LocalLaundryService,
                onBack = onBack,
                stat1Label = "Dalam Proses",
                stat1Value = "$activeCount nota",
                stat2Label = "Siap Diambil",
                stat2Value = "$readyCount nota",
                stat3Label = "Sudah Lunas",
                stat3Value = formatRupiah(revenueTotal)
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(selected = filterStatus == null, onClick = { filterStatus = null }, label = { Text("Semua (${orders.size})") })
                }
                items(LaundryStatus.entries) { st ->
                    val cnt = orders.count { it.status == st.name }
                    FilterChip(selected = filterStatus == st, onClick = { filterStatus = st }, label = { Text("${st.label} ($cnt)") })
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                if (filtered.isEmpty()) {
                    item {
                        ModernEmptyState(
                            icon = Icons.Filled.LocalLaundryService,
                            title = "Belum ada cucian",
                            description = "Tambahkan nota kiloan atau satuan lewat tombol + di kanan bawah."
                        )
                    }
                } else {
                    items(filtered, key = { it.id }) { order ->
                        val st = LaundryStatus.safe(order.status)
                        val tint = when (st) {
                            LaundryStatus.QUEUE -> MaterialTheme.colorScheme.secondary
                            LaundryStatus.WASHING -> Color(0xFF0284C7)
                            LaundryStatus.IRONING -> Color(0xFF7C3AED)
                            LaundryStatus.READY -> MaterialTheme.colorScheme.tertiary
                            LaundryStatus.DONE -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                        ModernElevatedCard(shape = RoundedCornerShape(20.dp)) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("${order.customerName} • ${order.ticketNo}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text("${order.serviceMode} • ${order.quantity} ${if (order.serviceMode == "KILOAN") "kg" else "pcs"}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    EcoStatusChip(st.label, tint)
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(order.itemDescription, style = MaterialTheme.typography.bodySmall)
                                Spacer(Modifier.height(10.dp))
                                // Visual 5-step progress bar
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    LaundryStatus.entries.forEach { step ->
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(6.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (step.step <= st.step) tint else MaterialTheme.colorScheme.surfaceVariant
                                                )
                                        )
                                    }
                                }
                                Spacer(Modifier.height(4.dp))
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    LaundryStatus.entries.forEach { step ->
                                        Text(
                                            step.label.take(6),
                                            fontSize = 9.sp,
                                            color = if (step.step <= st.step) tint else MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontWeight = if (step == st) FontWeight.Bold else FontWeight.Normal
                                        )
                                    }
                                }
                                Spacer(Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(formatRupiah(order.totalAmount), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                        TextButton(onClick = { onTogglePaid(order) }, contentPadding = PaddingValues(0.dp)) {
                                            Text(
                                                if (order.isPaid) "LUNAS" else "BELUM BAYAR",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (order.isPaid) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        if (st == LaundryStatus.READY && order.customerPhone.isNotBlank()) {
                                            Button(
                                                onClick = {
                                                    sendWhatsAppMessage(
                                                        context,
                                                        order.customerPhone,
                                                        "Halo ${order.customerName}, cucian ${order.ticketNo} (${order.itemDescription}) sudah SIAP DIAMBIL. Total: ${formatRupiah(order.totalAmount)} (${if (order.isPaid) "Lunas" else "Belum Bayar"})."
                                                    )
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1F9D55)),
                                                shape = CircleShape,
                                                modifier = Modifier.height(48.dp)
                                            ) {
                                                Icon(Icons.Filled.Send, contentDescription = "Kirim WA", modifier = Modifier.size(16.dp))
                                            }
                                        }
                                        if (st != LaundryStatus.DONE) {
                                            Button(
                                                onClick = { onAdvanceStatus(order) },
                                                shape = CircleShape,
                                                modifier = Modifier.height(48.dp)
                                            ) {
                                                Text("→ ${st.next().label}", fontSize = 12.sp)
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
        var name by remember { mutableStateOf("") }
        var phone by remember { mutableStateOf("") }
        var modeIdx by remember { mutableStateOf(0) }
        var desc by remember { mutableStateOf("") }
        var qty by remember { mutableStateOf("3") }
        var price by remember { mutableStateOf("7000") }
        var isPaid by remember { mutableStateOf(false) }
        val mode = if (modeIdx == 0) "KILOAN" else "SATUAN"
        val estTotal = ((qty.toDoubleOrNull() ?: 0.0) * (price.toLongOrNull() ?: 0L)).toLong()
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Order Laundry Baru") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SlidingSegmentedControl(
                        options = listOf("Kiloan", "Satuan"),
                        selectedIndex = modeIdx,
                        onSelect = {
                            modeIdx = it
                            price = if (it == 0) "7000" else "25000"
                        },
                        height = 42.dp
                    )
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nama Pelanggan *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("No. WA") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Deskripsi Cucian *") }, placeholder = { Text("Cuci setrika wangi / Jas formal") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = qty, onValueChange = { qty = it }, label = { Text(if (modeIdx == 0) "Berat (kg)" else "Jumlah (pcs)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = price, onValueChange = { price = it.filter(Char::isDigit) }, label = { Text("Tarif") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = isPaid, onCheckedChange = { isPaid = it })
                        Text("Sudah dibayar di muka • Total ${formatRupiah(estTotal)}", style = MaterialTheme.typography.labelMedium)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.isNotBlank() && desc.isNotBlank()) {
                            onAddOrder(name, phone, mode, desc, qty.toDoubleOrNull() ?: 1.0, price.toLongOrNull() ?: 0L, isPaid)
                            showAdd = false
                        }
                    },
                    shape = CircleShape
                ) { Text("Simpan Order") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Batal") } }
        )
    }
}
