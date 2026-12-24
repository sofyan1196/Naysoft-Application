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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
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
import com.example.data.ecosystem.CraftMaterialEntity
import com.example.data.ecosystem.CraftOrderEntity
import com.example.data.ecosystem.CraftRecipeEntity
import com.example.data.ecosystem.CraftRecipeIngredientEntity
import com.example.ui.pos.ModernElevatedCard
import com.example.ui.pos.SlidingSegmentedControl
import com.example.util.formatRupiah

@Composable
fun CraftScreen(
    materials: List<CraftMaterialEntity>,
    recipes: List<CraftRecipeEntity>,
    ingredients: List<CraftRecipeIngredientEntity>,
    orders: List<CraftOrderEntity>,
    onAddMaterial: (String, String, Double, Double, Long) -> Unit,
    onRestockMaterial: (CraftMaterialEntity, Double) -> Unit,
    onCreateOrder: (CraftRecipeEntity, String, Int) -> Unit,
    onAdvanceOrder: (CraftOrderEntity) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var tab by remember { mutableIntStateOf(0) }
    var orderRecipe by remember { mutableStateOf<CraftRecipeEntity?>(null) }
    var showAddMat by remember { mutableStateOf(false) }

    val lowMaterials = materials.count { it.stockQty <= it.minStock }
    val ingByRecipe = remember(ingredients) { ingredients.groupBy { it.recipeId } }

    Scaffold(
        floatingActionButton = {
            if (tab == 1) {
                FloatingActionButton(
                    onClick = { showAddMat = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White,
                    shape = CircleShape,
                    modifier = Modifier.testTag("craft_add_material_fab")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Tambah bahan baku")
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            EcosystemModuleHeader(
                title = "Naysoft Craft",
                subtitle = "Buket, hampers, kue • Bahan & HPP otomatis",
                icon = Icons.Filled.ColorLens,
                onBack = onBack,
                stat1Label = "Resep / Produk",
                stat1Value = "${recipes.size} produk",
                stat2Label = "Bahan Menipis",
                stat2Value = "$lowMaterials item",
                stat3Label = "Order Produksi",
                stat3Value = "${orders.count { it.status != "DELIVERED" }} aktif"
            )
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                SlidingSegmentedControl(
                    options = listOf("HPP & Resep", "Bahan Baku", "Order"),
                    selectedIndex = tab,
                    onSelect = { tab = it },
                    tagPrefix = "craft_tab"
                )
            }

            when (tab) {
                0 -> LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(recipes, key = { it.id }) { rec ->
                        val ingList = ingByRecipe[rec.id].orEmpty()
                        val profit = (rec.sellPrice - rec.hppTotal).coerceAtLeast(0L)
                        val marginPct = if (rec.sellPrice > 0) ((profit * 100) / rec.sellPrice) else 0L
                        ModernElevatedCard(shape = RoundedCornerShape(20.dp)) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(rec.productName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text(rec.category, style = MaterialTheme.typography.labelSmall, color = Color(0xFFD97706), fontWeight = FontWeight.SemiBold)
                                    }
                                    EcoStatusChip("Margin $marginPct%", MaterialTheme.colorScheme.tertiary)
                                }
                                Spacer(Modifier.height(8.dp))
                                ingList.forEach { ing ->
                                    Text(
                                        "• ${ing.materialName}: ${ing.qtyNeeded} ${ing.unit} (${formatRupiah((ing.qtyNeeded * ing.unitCost).toLong())})",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text("• Kemasan ${formatRupiah(rec.packagingCost)} + Tenaga ${formatRupiah(rec.laborCost)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("HPP Otomatis: ${formatRupiah(rec.hppTotal)}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                                        Text("Jual ${formatRupiah(rec.sellPrice)} • Laba ${formatRupiah(profit)}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    }
                                    Button(onClick = { orderRecipe = rec }, shape = CircleShape, modifier = Modifier.height(48.dp)) {
                                        Text("Buat Order")
                                    }
                                }
                            }
                        }
                    }
                }
                1 -> LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 92.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(materials, key = { it.id }) { m ->
                        val isLow = m.stockQty <= m.minStock
                        ModernElevatedCard(shape = RoundedCornerShape(18.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(m.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        if (isLow) EcoStatusChip("Menipis", MaterialTheme.colorScheme.error)
                                    }
                                    Text("Stok: ${m.stockQty} ${m.unit} • Harga ${formatRupiah(m.costPerUnit)}/${m.unit}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                OutlinedButton(onClick = { onRestockMaterial(m, 10.0) }, shape = CircleShape, modifier = Modifier.height(48.dp)) {
                                    Text("+10")
                                }
                            }
                        }
                    }
                }
                else -> LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(orders, key = { it.id }) { o ->
                        val lbl = when (o.status) { "PRODUCTION" -> "Produksi"; "READY" -> "Siap Kirim"; else -> "Selesai" }
                        val tint = when (o.status) { "PRODUCTION" -> Color(0xFFD97706); "READY" -> MaterialTheme.colorScheme.tertiary; else -> MaterialTheme.colorScheme.primary }
                        ModernElevatedCard(shape = RoundedCornerShape(18.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${o.productName} (x${o.quantity})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("${o.orderNo} • ${o.customerName}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("Total ${formatRupiah(o.totalPrice)} • HPP ${formatRupiah(o.totalHpp)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                                }
                                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    EcoStatusChip(lbl, tint)
                                    if (o.status != "DELIVERED") {
                                        Button(onClick = { onAdvanceOrder(o) }, shape = CircleShape, modifier = Modifier.height(48.dp)) {
                                            Text(if (o.status == "PRODUCTION") "Siap" else "Selesai")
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

    orderRecipe?.let { rec ->
        var cust by remember { mutableStateOf("") }
        var qty by remember { mutableStateOf("1") }
        AlertDialog(
            onDismissRequest = { orderRecipe = null },
            title = { Text("Order ${rec.productName}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Saat order disimpan, semua bahan baku pada resep akan terpotong otomatis dari stok.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    OutlinedTextField(value = cust, onValueChange = { cust = it }, label = { Text("Nama Pemesan") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = qty, onValueChange = { qty = it.filter(Char::isDigit) }, label = { Text("Jumlah Pesan") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    onCreateOrder(rec, cust, qty.toIntOrNull() ?: 1)
                    orderRecipe = null
                }, shape = CircleShape) { Text("Proses & Potong Bahan") }
            },
            dismissButton = { TextButton(onClick = { orderRecipe = null }) { Text("Batal") } }
        )
    }

    if (showAddMat) {
        var name by remember { mutableStateOf("") }
        var unit by remember { mutableStateOf("pcs") }
        var qty by remember { mutableStateOf("20") }
        var min by remember { mutableStateOf("5") }
        var cost by remember { mutableStateOf("5000") }
        AlertDialog(
            onDismissRequest = { showAddMat = false },
            title = { Text("Tambah Bahan Baku") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nama Bahan *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(value = unit, onValueChange = { unit = it }, label = { Text("Satuan") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = qty, onValueChange = { qty = it }, label = { Text("Stok") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(value = min, onValueChange = { min = it }, label = { Text("Min Stok") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = cost, onValueChange = { cost = it.filter(Char::isDigit) }, label = { Text("Harga/Unit") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (name.isNotBlank()) {
                        onAddMaterial(name, unit, qty.toDoubleOrNull() ?: 0.0, min.toDoubleOrNull() ?: 5.0, cost.toLongOrNull() ?: 0L)
                        showAddMat = false
                    }
                }, shape = CircleShape) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showAddMat = false }) { Text("Batal") } }
        )
    }
}
