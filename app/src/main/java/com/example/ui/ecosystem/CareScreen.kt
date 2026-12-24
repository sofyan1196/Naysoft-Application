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
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.example.data.ecosystem.CareBookingEntity
import com.example.data.ecosystem.CareStaffEntity
import com.example.ui.pos.ModernElevatedCard
import com.example.ui.pos.ModernEmptyState
import com.example.ui.pos.SlidingSegmentedControl
import com.example.util.formatRupiah

@Composable
fun CareScreen(
    staffList: List<CareStaffEntity>,
    bookings: List<CareBookingEntity>,
    initialTab: Int = 0,
    onToggleShift: (CareStaffEntity) -> Unit,
    onAddStaff: (String, String, Int) -> Unit,
    onUpdateStaff: (CareStaffEntity) -> Unit = {},
    onDeleteStaff: (CareStaffEntity) -> Unit = {},
    onAddBooking: (String, String, String, CareStaffEntity, Long) -> Unit,
    onAdvanceBooking: (CareBookingEntity) -> Unit,
    onDeleteBooking: (CareBookingEntity) -> Unit = {},
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var tab by remember { mutableIntStateOf(initialTab) }
    var showAddBooking by remember { mutableStateOf(false) }
    var editingStaff by remember { mutableStateOf<CareStaffEntity?>(null) }
    var showStaffForm by remember { mutableStateOf(false) }

    LaunchedEffect(initialTab) {
        tab = initialTab
    }

    val activeBookings = bookings.count { it.status != "DONE" }
    val doneCommission = bookings.filter { it.status == "DONE" }.sumOf { it.commissionAmount }
    val onShiftCount = staffList.count { it.shiftActive }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (tab == 0) showAddBooking = true
                    else { editingStaff = null; showStaffForm = true }
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier.testTag("care_add_fab")
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Tambah booking atau capster")
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.navigationBars
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(bottom = padding.calculateBottomPadding())) {
            EcosystemModuleHeader(
                title = "Naysoft Care",
                subtitle = "Assign capster, komisi otomatis & shift kasir",
                icon = Icons.Filled.ContentCut,
                onBack = onBack,
                stat1Label = "Antrean / Layanan",
                stat1Value = "$activeBookings tamu",
                stat2Label = "Capster Shift ON",
                stat2Value = "$onShiftCount orang",
                stat3Label = "Total Komisi",
                stat3Value = formatRupiah(doneCommission)
            )
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                SlidingSegmentedControl(
                    options = listOf("Booking & Antrean", "Capster & Komisi"),
                    selectedIndex = tab,
                    onSelect = { tab = it },
                    tagPrefix = "care_tab"
                )
            }

            if (tab == 0) {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 92.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    if (bookings.isEmpty()) {
                        item {
                            ModernEmptyState(
                                icon = Icons.Filled.ContentCut,
                                title = "Belum ada antrean",
                                description = "Tekan tombol + untuk menambah booking & assign capster."
                            )
                        }
                    } else {
                        items(bookings, key = { it.id }) { b ->
                            val tint = when (b.status) {
                                "WAITING" -> MaterialTheme.colorScheme.secondary
                                "IN_SERVICE" -> Color(0xFFDB2777)
                                else -> MaterialTheme.colorScheme.tertiary
                            }
                            val statusLbl = when (b.status) {
                                "WAITING" -> "Menunggu"
                                "IN_SERVICE" -> "Dilayani"
                                else -> "Selesai"
                            }
                            ModernElevatedCard(shape = RoundedCornerShape(20.dp)) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(b.customerName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        EcoStatusChip(statusLbl, tint)
                                    }
                                    Text(b.serviceName, style = MaterialTheme.typography.bodyMedium)
                                    Text("Capster: ${b.staffName} • Komisi otomatis ${b.commissionPercent}% (${formatRupiah(b.commissionAmount)})", style = MaterialTheme.typography.labelSmall, color = Color(0xFFDB2777))
                                    Spacer(Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(formatRupiah(b.price), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            IconButton(onClick = { onDeleteBooking(b) }) {
                                                Icon(Icons.Filled.Delete, contentDescription = "Hapus booking", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                            }
                                            if (b.status != "DONE") {
                                                Button(onClick = { onAdvanceBooking(b) }, shape = CircleShape, modifier = Modifier.height(48.dp)) {
                                                    Text(if (b.status == "WAITING") "Mulai Layanan" else "Selesaikan")
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 92.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(staffList, key = { it.id }) { st ->
                        val earned = bookings.filter { it.staffId == st.id && it.status == "DONE" }.sumOf { it.commissionAmount }
                        val countDone = bookings.count { it.staffId == st.id && it.status == "DONE" }
                        ModernElevatedCard(shape = RoundedCornerShape(20.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(st.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text("${st.specialty} • Komisi ${st.commissionPercent}%", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Spacer(Modifier.height(4.dp))
                                    Text("$countDone layanan selesai • Komisi ${formatRupiah(earned)}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Switch(checked = st.shiftActive, onCheckedChange = { onToggleShift(st) })
                                        Text(if (st.shiftActive) "Shift ON" else "OFF", style = MaterialTheme.typography.labelSmall)
                                    }
                                    IconButton(onClick = { editingStaff = st; showStaffForm = true }) {
                                        Icon(Icons.Filled.Edit, contentDescription = "Edit capster", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                    }
                                    IconButton(onClick = { onDeleteStaff(st) }) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Hapus capster", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddBooking) {
        if (staffList.isEmpty()) {
            AlertDialog(
                onDismissRequest = { showAddBooking = false },
                title = { Text("Capster Belum Ada") },
                text = { Text("Tambahkan minimal 1 capster / terapis terlebih dahulu di tab Capster & Komisi.") },
                confirmButton = {
                    Button(onClick = {
                        showAddBooking = false
                        tab = 1
                        editingStaff = null
                        showStaffForm = true
                    }) { Text("Tambah Capster") }
                },
                dismissButton = { TextButton(onClick = { showAddBooking = false }) { Text("Tutup") } }
            )
        } else {
            var cust by remember { mutableStateOf("") }
            var phone by remember { mutableStateOf("") }
            var svc by remember { mutableStateOf("Haircut + Wash") }
            var price by remember { mutableStateOf("50000") }
            var pickedStaff by remember { mutableStateOf(staffList.firstOrNull { it.shiftActive } ?: staffList.first()) }
            AlertDialog(
                onDismissRequest = { showAddBooking = false },
                title = { Text("Booking Care Baru") },
                text = {
                    Column(
                        modifier = Modifier.verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(value = cust, onValueChange = { cust = it }, label = { Text("Nama Pelanggan *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("No. WA") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = svc, onValueChange = { svc = it }, label = { Text("Layanan / Treatment") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = price, onValueChange = { price = it.filter(Char::isDigit) }, label = { Text("Harga (Rp)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                        Text("Pilih Capster / Terapis:", style = MaterialTheme.typography.labelMedium)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(staffList, key = { it.id }) { s ->
                                FilterChip(
                                    selected = pickedStaff.id == s.id,
                                    onClick = { pickedStaff = s },
                                    label = { Text("${s.name} (${s.commissionPercent}%)") }
                                )
                            }
                        }
                        val estCom = ((price.toLongOrNull() ?: 0L) * pickedStaff.commissionPercent) / 100L
                        Text("Estimasi komisi otomatis: ${formatRupiah(estCom)}", style = MaterialTheme.typography.labelSmall, color = Color(0xFFDB2777), fontWeight = FontWeight.Bold)
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        if (cust.isNotBlank()) {
                            onAddBooking(cust, phone, svc, pickedStaff, price.toLongOrNull() ?: 0L)
                            showAddBooking = false
                        }
                    }, shape = CircleShape) { Text("Simpan") }
                },
                dismissButton = { TextButton(onClick = { showAddBooking = false }) { Text("Batal") } }
            )
        }
    }

    if (showStaffForm) {
        val init = editingStaff
        var name by remember(init) { mutableStateOf(init?.name ?: "") }
        var spec by remember(init) { mutableStateOf(init?.specialty ?: "Haircut & Styling") }
        var comm by remember(init) { mutableStateOf((init?.commissionPercent ?: 35).toString()) }
        AlertDialog(
            onDismissRequest = { showStaffForm = false },
            title = { Text(if (init == null) "Tambah Capster / Terapis" else "Edit Capster") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nama *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = spec, onValueChange = { spec = it }, label = { Text("Spesialisasi") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = comm, onValueChange = { comm = it.filter(Char::isDigit) }, label = { Text("Komisi (%)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (name.isNotBlank()) {
                        if (init == null) {
                            onAddStaff(name, spec, comm.toIntOrNull() ?: 35)
                        } else {
                            onUpdateStaff(init.copy(name = name.trim(), specialty = spec.ifBlank { "Treatment" }, commissionPercent = (comm.toIntOrNull() ?: 35).coerceIn(0, 100)))
                        }
                        showStaffForm = false
                    }
                }, shape = CircleShape) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showStaffForm = false }) { Text("Batal") } }
        )
    }
}
