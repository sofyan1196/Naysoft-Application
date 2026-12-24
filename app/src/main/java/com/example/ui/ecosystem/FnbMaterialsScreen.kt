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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.Remove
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
import androidx.compose.runtime.LaunchedEffect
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
import com.example.data.ecosystem.EcoRawMaterialEntity
import com.example.ui.pos.ModernElevatedCard
import com.example.ui.pos.ModernSquircleIcon
import com.example.ui.theme.JetBrainsMono
import com.example.util.formatRupiah

@Composable
fun FnbMaterialsScreen(
    materials: List<EcoRawMaterialEntity>,
    initialLowOnly: Boolean = false,
    onConsumeInitialFilter: () -> Unit = {},
    onSave: (EcoRawMaterialEntity) -> Unit,
    onAdjust: (EcoRawMaterialEntity, Double) -> Unit,
    onDelete: (Long) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    var searchQuery by remember { mutableStateOf("") }
    var lowOnly by remember { mutableStateOf(initialLowOnly) }
    var editing by remember { mutableStateOf<EcoRawMaterialEntity?>(null) }
    var showForm by remember { mutableStateOf(false) }

    LaunchedEffect(initialLowOnly) {
        if (initialLowOnly) {
            lowOnly = true
            onConsumeInitialFilter()
        }
    }

    val lowCount = remember(materials) { materials.count { it.isLow } }
    val totalValue = remember(materials) { materials.sumOf { (it.stockQty * it.costPerUnit).toLong() } }
    val filtered = remember(materials, searchQuery, lowOnly) {
        materials.filter { item ->
            val matchFilter = !lowOnly || item.isLow
            val q = searchQuery.trim().lowercase()
            val matchSearch = q.isEmpty() || item.name.lowercase().contains(q) || item.unit.lowercase().contains(q)
            matchFilter && matchSearch
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets.navigationBars,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { editing = null; showForm = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                modifier = Modifier.testTag("fnb_material_add_fab")
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Tambah Bahan Baku")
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
                title = "Bahan Baku Dapur",
                subtitle = "Khusus stok bahan F&B, resto & kafe",
                icon = Icons.Filled.Kitchen,
                onBack = onBack,
                stat1Label = "Jenis Bahan",
                stat1Value = materials.size.toString(),
                stat2Label = "Menipis",
                stat2Value = lowCount.toString(),
                stat3Label = "Nilai Stok",
                stat3Value = formatRupiah(totalValue)
            )

            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    placeholder = { Text("Cari beras, kopi, ayam, susu...") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().testTag("fnb_material_search")
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !lowOnly,
                        onClick = { lowOnly = false },
                        label = { Text("Semua (${materials.size})") },
                        modifier = Modifier.testTag("fnb_material_filter_all")
                    )
                    FilterChip(
                        selected = lowOnly,
                        onClick = { lowOnly = true },
                        label = { Text("Menipis ($lowCount)") },
                        modifier = Modifier.testTag("fnb_material_filter_low")
                    )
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
                            text = if (lowOnly) "Tidak ada bahan dapur yang menipis." else "Belum ada bahan baku dapur. Tekan + untuk menambahkan.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 24.dp)
                        )
                    }
                } else {
                    items(filtered, key = { it.id }) { mat ->
                        val tint = if (mat.isLow) Color(0xFFD97706) else MaterialTheme.colorScheme.primary
                        ModernElevatedCard(shape = RoundedCornerShape(18.dp), elevation = 2.dp) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    ModernSquircleIcon(
                                        icon = Icons.Filled.Kitchen,
                                        tint = tint,
                                        contentDescription = mat.name,
                                        size = 44.dp,
                                        iconSize = 22.dp,
                                        cornerRadius = 14.dp
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(mat.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text(
                                            text = "${formatRupiah(mat.costPerUnit)} / ${mat.unit} • Min ${formatStockNumber(mat.minStock)} ${mat.unit}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    EcoStatusChip(
                                        text = if (mat.isLow) "Menipis" else "Aman",
                                        tint = if (mat.isLow) Color(0xFFD97706) else Color(0xFF059669)
                                    )
                                }
                                Spacer(Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${formatStockNumber(mat.stockQty)} ${mat.unit}",
                                        fontFamily = JetBrainsMono,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (mat.isLow) Color(0xFFD97706) else MaterialTheme.colorScheme.onSurface
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(onClick = { onAdjust(mat, -1.0) }) {
                                            Icon(Icons.Filled.Remove, contentDescription = "Kurangi stok 1")
                                        }
                                        IconButton(onClick = { onAdjust(mat, 1.0) }) {
                                            Icon(Icons.Filled.Add, contentDescription = "Tambah stok 1", tint = MaterialTheme.colorScheme.primary)
                                        }
                                        TextButton(onClick = { onAdjust(mat, 10.0) }) {
                                            Text("+10")
                                        }
                                        IconButton(onClick = { editing = mat; showForm = true }) {
                                            Icon(Icons.Filled.Edit, contentDescription = "Edit bahan", modifier = Modifier.size(18.dp))
                                        }
                                        IconButton(onClick = { onDelete(mat.id) }) {
                                            Icon(Icons.Filled.Delete, contentDescription = "Hapus bahan", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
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
        var name by remember(current) { mutableStateOf(current?.name.orEmpty()) }
        var unit by remember(current) { mutableStateOf(current?.unit ?: "kg") }
        var stockText by remember(current) { mutableStateOf(current?.let { formatStockNumber(it.stockQty) } ?: "0") }
        var minText by remember(current) { mutableStateOf(current?.let { formatStockNumber(it.minStock) } ?: "5") }
        var costText by remember(current) { mutableStateOf(current?.costPerUnit?.takeIf { it > 0 }?.toString().orEmpty()) }

        AlertDialog(
            onDismissRequest = { showForm = false },
            title = { Text(if (current == null) "Tambah Bahan Baku Dapur" else "Edit Bahan Baku") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nama Bahan") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = unit, onValueChange = { unit = it }, label = { Text("Satuan") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(
                            value = costText,
                            onValueChange = { costText = it.filter(Char::isDigit) },
                            label = { Text("Harga/Satuan") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1.3f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = stockText,
                            onValueChange = { stockText = it },
                            label = { Text("Stok Awal") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = minText,
                            onValueChange = { minText = it },
                            label = { Text("Batas Min") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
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
                            Text("Hapus Bahan", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = name.isNotBlank(),
                    onClick = {
                        onSave(
                            EcoRawMaterialEntity(
                                id = current?.id ?: 0,
                                moduleCode = "FNB",
                                name = name.trim(),
                                unit = unit.ifBlank { "kg" }.trim(),
                                stockQty = stockText.replace(',', '.').toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0,
                                minStock = minText.replace(',', '.').toDoubleOrNull()?.coerceAtLeast(0.0) ?: 5.0,
                                costPerUnit = costText.toLongOrNull() ?: 0L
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
