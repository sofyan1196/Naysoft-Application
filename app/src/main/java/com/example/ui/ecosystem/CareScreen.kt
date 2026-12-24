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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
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
    onToggleShift: (CareStaffEntity) -> Unit,
    onAddStaff: (String, String, Int) -> Unit,
    onAddBooking: (String, String, String, CareStaffEntity, Long) -> Unit,
    onAdvanceBooking: (CareBookingEntity) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var tab by remember { mutableIntStateOf(0) }
    var showAddBooking by remember { mutableStateOf(false) }
    var showAddStaff by remember { mutableStateOf(false) }

    val activeBookings = bookings.count { it.status != "DONE" }
    val doneCommission = bookings.filter { it.status == "DONE" }.sumOf { it.commissionAmount }
    val onShiftCount = staffList.count { it.shiftActive }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { if (tab == 0) showAddBooking = true else showAddStaff = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier.testTag("care_add_fab")
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Tambah booking atau capster")
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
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
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Switch(checked = st.shiftActive, onCheckedChange = { onToggleShift(st) })
                                    Text(if (st.shiftActive) "Shift ON" else "OFF", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddBooking && staffList.isNotEmpty()) {
        var cust by remember { mutableStateOf("") }
        var phone by remember { mutableStateOf("") }
        var svc by remember { mutableStateOf("Haircut + Wash") }
        var price by remember { mutableStateOf("50000") }
        var pickedStaff by remember { mutableStateOf(staffList.firstOrNull { it.shiftActive } ?: staffList.first()) }
        AlertDialog(
            onDismissRequest = { showAddBooking = false },
            title = { Text("Booking Care Baru") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = cust, onValueChange = { cust = it }, label = { Text("Nama Pelanggan *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("No. WA") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = svc, onValueChange = { svc = it }, label = { Text("Layanan / Treatment") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = price, onValueChange = { price = it.filter(Char::isDigit) }, label = { Text("Harga (Rp)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                    Text("Pilih Capster / Terapis:", style = MaterialTheme.typography.labelMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(staffList) { s ->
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

    if (showAddStaff) {
        var name by remember { mutableStateOf("") }
        var spec by remember { mutableStateOf("Haircut & Styling") }
        var comm by remember { mutableStateOf("35") }
        AlertDialog(
            onDismissRequest = { showAddStaff = false },
            title = { Text("Tambah Capster / Terapis") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nama *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = spec, onValueChange = { spec = it }, label = { Text("Spesialisasi") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = comm, onValueChange = { comm = it.filter(Char::isDigit) }, label = { Text("Komisi (%)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (name.isNotBlank()) {
                        onAddStaff(name, spec, comm.toIntOrNull() ?: 35)
                        showAddStaff = false
                    }
                }, shape = CircleShape) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showAddStaff = false }) { Text("Batal") } }
        )
    }
}
