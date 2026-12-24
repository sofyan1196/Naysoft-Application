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
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.ecosystem.EcoOnsiteSessionEntity
import com.example.ui.pos.ModernElevatedCard
import com.example.ui.theme.JetBrainsMono
import com.example.util.formatRupiah
import kotlinx.coroutines.delay
import kotlin.math.ceil

@Composable
fun EcoOnsiteRentScreen(
    sessions: List<EcoOnsiteSessionEntity>,
    onAddStation: (name: String, type: String, rate: Long) -> Unit,
    onStartSession: (EcoOnsiteSessionEntity, String) -> Unit,
    onStopAndBill: (EcoOnsiteSessionEntity, String) -> Unit,
    onDeleteStation: (Long) -> Unit = {},
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var startTarget by remember { mutableStateOf<EcoOnsiteSessionEntity?>(null) }
    var stopTarget by remember { mutableStateOf<EcoOnsiteSessionEntity?>(null) }
    var stopPaymentMethod by remember { mutableStateOf("Tunai") }
    var guestName by remember { mutableStateOf("") }
    var showAdd by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf("") }
    var newType by remember { mutableStateOf("PS") }
    var newRate by remember { mutableStateOf("20000") }

    LaunchedEffect(Unit) {
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(15_000L)
        }
    }

    val activeCount = sessions.count { it.active }

    Scaffold(
        contentWindowInsets = WindowInsets.navigationBars,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAdd = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                shape = CircleShape
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Tambah Room")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            EcosystemModuleHeader(
                title = "Sewa di Tempat",
                subtitle = "Timer PS, Karaoke & Billiard",
                icon = Icons.Filled.Schedule,
                onBack = onBack,
                stat1Label = "Total Room",
                stat1Value = "${sessions.size}",
                stat2Label = "Sedang Main",
                stat2Value = "$activeCount",
                stat3Label = "Kosong",
                stat3Value = "${sessions.size - activeCount}"
            )
            LazyColumn(
                contentPadding = PaddingValues(16.dp, 14.dp, 16.dp, 96.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(sessions, key = { it.id }) { s ->
                    val elapsedMin = if (s.active && s.startedAt != null) ((nowMs - s.startedAt) / 60_000L).coerceAtLeast(1L) else 0L
                    val estHours = if (s.active) ceil(elapsedMin / 60.0).toInt().coerceAtLeast(1) else 0
                    val estTotal = estHours * s.hourlyRate

                    ModernElevatedCard(shape = RoundedCornerShape(18.dp), elevation = 2.dp) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(s.stationName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("${s.stationType} • ${formatRupiah(s.hourlyRate)}/jam", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    EcoStatusChip(
                                        text = if (s.active) "AKTIF" else "KOSONG",
                                        tint = if (s.active) Color(0xFF059669) else Color(0xFF64748B)
                                    )
                                    if (!s.active) {
                                        IconButton(onClick = { onDeleteStation(s.id) }) {
                                            Icon(Icons.Filled.Delete, contentDescription = "Hapus Room", tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            }
                            if (s.active) {
                                Spacer(Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("Penyewa: ${s.guestName}", style = MaterialTheme.typography.bodySmall)
                                        Text(
                                            text = "${elapsedMin} menit (tagih $estHours jam)",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    Text(
                                        text = formatRupiah(estTotal),
                                        fontFamily = JetBrainsMono,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Spacer(Modifier.height(10.dp))
                                Button(
                                    onClick = {
                                        stopPaymentMethod = "Tunai"
                                        stopTarget = s
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Filled.Stop, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Stop & Tagih ${formatRupiah(estTotal)}")
                                }
                            } else {
                                Spacer(Modifier.height(10.dp))
                                OutlinedButton(
                                    onClick = { guestName = ""; startTarget = s },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Filled.PlayArrow, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Mulai Main")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    startTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { startTarget = null },
            title = { Text("Mulai ${target.stationName}") },
            text = {
                OutlinedTextField(
                    value = guestName,
                    onValueChange = { guestName = it },
                    label = { Text("Nama Tamu") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    onStartSession(target, guestName.trim())
                    startTarget = null
                }) { Text("Mulai Timer") }
            },
            dismissButton = { TextButton(onClick = { startTarget = null }) { Text("Batal") } }
        )
    }

    stopTarget?.let { target ->
        val elapsedMin = if (target.startedAt != null) ((nowMs - target.startedAt) / 60_000L).coerceAtLeast(1L) else 1L
        val estHours = ceil(elapsedMin / 60.0).toInt().coerceAtLeast(1)
        val estTotal = estHours * target.hourlyRate

        AlertDialog(
            onDismissRequest = { stopTarget = null },
            title = { Text("Tagih ${target.stationName}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("${target.guestName} • $elapsedMin menit ($estHours jam)")
                    Text(
                        text = "Total: ${formatRupiah(estTotal)}",
                        fontFamily = JetBrainsMono,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text("Metode Pembayaran", style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Tunai", "QRIS", "Transfer").forEach { m ->
                            FilterChip(
                                selected = stopPaymentMethod == m,
                                onClick = { stopPaymentMethod = m },
                                label = { Text(m) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    onStopAndBill(target, stopPaymentMethod)
                    stopTarget = null
                }) { Text("Konfirmasi Bayar") }
            },
            dismissButton = { TextButton(onClick = { stopTarget = null }) { Text("Batal") } }
        )
    }

    if (showAdd) {
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Tambah Room / Meja") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(value = newName, onValueChange = { newName = it }, label = { Text("Nama Room") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = newType, onValueChange = { newType = it }, label = { Text("Jenis (PS / Karaoke / Billiard)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(
                        value = newRate,
                        onValueChange = { newRate = it.filter(Char::isDigit) },
                        label = { Text("Tarif per Jam (Rp)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newName.isNotBlank()) {
                            onAddStation(newName, newType.ifBlank { "PS" }, newRate.toLongOrNull() ?: 20000L)
                            newName = ""
                            showAdd = false
                        }
                    }
                ) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Batal") } }
        )
    }
}
