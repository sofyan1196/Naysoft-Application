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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalLaundryService
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LaundryScreen(
    orders: List<LaundryOrderEntity>,
    onAddOrder: (String, String, String, String, Double, Long, Boolean, Long) -> Unit,
    onUpdateOrder: (LaundryOrderEntity) -> Unit = {},
    onDeleteOrder: (LaundryOrderEntity) -> Unit = {},
    onAdvanceStatus: (LaundryOrderEntity) -> Unit,
    onTogglePaid: (LaundryOrderEntity) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    var filterStatus by remember { mutableStateOf<LaundryStatus?>(null) }
    var editing by remember { mutableStateOf<LaundryOrderEntity?>(null) }
    var showForm by remember { mutableStateOf(false) }
    val dateFmt = remember { SimpleDateFormat("dd MMM HH:mm", Locale.forLanguageTag("id-ID")) }

    val activeCount = orders.count { it.status != LaundryStatus.DONE.name }
    val readyCount = orders.count { it.status == LaundryStatus.READY.name }
    val revenueTotal = orders.filter { it.isPaid }.sumOf { it.totalAmount }

    val filtered = remember(orders, filterStatus) {
        if (filterStatus == null) orders else orders.filter { it.status == filterStatus?.name }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { editing = null; showForm = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier.testTag("laundry_add_fab")
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Tambah cucian")
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.navigationBars
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(bottom = padding.calculateBottomPadding())) {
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
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${order.customerName} • ${order.ticketNo}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text("${order.serviceMode} • ${formatStockNumber(order.quantity)} ${if (order.serviceMode == "KILOAN") "kg" else "pcs"} • Ambil ${dateFmt.format(Date(order.dueAt))}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    EcoStatusChip(st.label, tint)
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(order.itemDescription, style = MaterialTheme.typography.bodySmall)
                                Spacer(Modifier.height(10.dp))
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
                                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(onClick = { editing = order; showForm = true }) {
                                            Icon(Icons.Filled.Edit, contentDescription = "Edit nota", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                        }
                                        IconButton(onClick = { onDeleteOrder(order) }) {
                                            Icon(Icons.Filled.Delete, contentDescription = "Hapus nota", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                        }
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
                                                Text("→ ${st.next().label}", fontSize = 11.sp)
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
        val init = editing
        var name by remember(init) { mutableStateOf(init?.customerName ?: "") }
        var phone by remember(init) { mutableStateOf(init?.customerPhone ?: "") }
        var modeIdx by remember(init) { mutableIntStateOf(if (init?.serviceMode == "SATUAN") 1 else 0) }
        var desc by remember(init) { mutableStateOf(init?.itemDescription ?: "") }
        var qty by remember(init) { mutableStateOf(init?.let { formatStockNumber(it.quantity) } ?: "3") }
        var price by remember(init) { mutableStateOf((init?.pricePerUnit ?: 7000L).toString()) }
        var isPaid by remember(init) { mutableStateOf(init?.isPaid ?: false) }
        var dueAtMs by remember(init) { mutableLongStateOf(init?.dueAt ?: (System.currentTimeMillis() + 86_400_000L)) }
        var showDatePicker by remember { mutableStateOf(false) }

        val mode = if (modeIdx == 0) "KILOAN" else "SATUAN"
        val estTotal = ((qty.replace(',', '.').toDoubleOrNull() ?: 0.0) * (price.toLongOrNull() ?: 0L)).toLong()
        AlertDialog(
            onDismissRequest = { showForm = false },
            title = { Text(if (init == null) "Order Laundry Baru" else "Edit ${init.ticketNo}") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SlidingSegmentedControl(
                        options = listOf("Kiloan", "Satuan"),
                        selectedIndex = modeIdx,
                        onSelect = {
                            modeIdx = it
                            if (init == null) price = if (it == 0) "7000" else "25000"
                        },
                        height = 42.dp
                    )
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nama Pelanggan *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("No. WA") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Deskripsi Cucian *") }, placeholder = { Text("Cuci setrika wangi / Jas formal") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = qty, onValueChange = { qty = it }, label = { Text(if (modeIdx == 0) "Berat (kg)" else "Jumlah (pcs)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = price, onValueChange = { price = it.filter(Char::isDigit) }, label = { Text("Tarif") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Text("Estimasi Ambil", style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(
                            selected = false,
                            onClick = { dueAtMs = System.currentTimeMillis() + 6 * 3_600_000L },
                            label = { Text("+6 Jam") }
                        )
                        FilterChip(
                            selected = false,
                            onClick = { dueAtMs = System.currentTimeMillis() + 86_400_000L },
                            label = { Text("+1 Hari") }
                        )
                        FilterChip(
                            selected = false,
                            onClick = { dueAtMs = System.currentTimeMillis() + 2 * 86_400_000L },
                            label = { Text("+2 Hari") }
                        )
                    }
                    OutlinedButton(onClick = { showDatePicker = true }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Filled.CalendarToday, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Ambil: ${dateFmt.format(Date(dueAtMs))}")
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = isPaid, onCheckedChange = { isPaid = it })
                        Text("Sudah dibayar • Total ${formatRupiah(estTotal)}", style = MaterialTheme.typography.labelMedium)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.isNotBlank() && desc.isNotBlank()) {
                            val q = qty.replace(',', '.').toDoubleOrNull()?.coerceAtLeast(0.1) ?: 1.0
                            val p = price.toLongOrNull() ?: 0L
                            if (init == null) {
                                onAddOrder(name, phone, mode, desc, q, p, isPaid, dueAtMs)
                            } else {
                                onUpdateOrder(
                                    init.copy(
                                        customerName = name.trim(),
                                        customerPhone = phone.trim(),
                                        serviceMode = mode,
                                        itemDescription = desc.trim(),
                                        quantity = q,
                                        pricePerUnit = p,
                                        isPaid = isPaid,
                                        dueAt = dueAtMs
                                    )
                                )
                            }
                            showForm = false
                        }
                    },
                    shape = CircleShape
                ) { Text("Simpan Order") }
            },
            dismissButton = { TextButton(onClick = { showForm = false }) { Text("Batal") } }
        )

        if (showDatePicker) {
            val pickerState = rememberDatePickerState(initialSelectedDateMillis = dueAtMs)
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    TextButton(onClick = {
                        pickerState.selectedDateMillis?.let { dueAtMs = it }
                        showDatePicker = false
                    }) { Text("Pilih") }
                },
                dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Batal") } }
            ) {
                DatePicker(state = pickerState)
            }
        }
    }
}
