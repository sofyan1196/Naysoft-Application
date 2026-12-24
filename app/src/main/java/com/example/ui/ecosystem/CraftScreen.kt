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
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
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
    initialTab: Int = 0,
    initialLowOnly: Boolean = false,
    onConsumeInitialFilter: () -> Unit = {},
    onAddMaterial: (String, String, Double, Double, Long) -> Unit,
    onUpdateMaterial: (CraftMaterialEntity) -> Unit = {},
    onDeleteMaterial: (CraftMaterialEntity) -> Unit = {},
    onRestockMaterial: (CraftMaterialEntity, Double) -> Unit,
    onSaveRecipe: (CraftRecipeEntity, List<CraftRecipeIngredientEntity>) -> Unit = { _, _ -> },
    onDeleteRecipe: (CraftRecipeEntity) -> Unit = {},
    onCreateOrder: (CraftRecipeEntity, String, Int) -> Unit,
    onAdvanceOrder: (CraftOrderEntity) -> Unit,
    onDeleteOrder: (CraftOrderEntity) -> Unit = {},
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var tab by remember { mutableIntStateOf(initialTab) }
    var lowOnly by remember { mutableStateOf(initialLowOnly) }
    var orderRecipe by remember { mutableStateOf<CraftRecipeEntity?>(null) }
    var editingMat by remember { mutableStateOf<CraftMaterialEntity?>(null) }
    var showMatForm by remember { mutableStateOf(false) }
    var editingRecipe by remember { mutableStateOf<CraftRecipeEntity?>(null) }
    var showRecipeForm by remember { mutableStateOf(false) }

    LaunchedEffect(initialTab, initialLowOnly) {
        tab = initialTab
        if (initialLowOnly) {
            lowOnly = true
            onConsumeInitialFilter()
        }
    }

    val lowMaterials = materials.count { it.stockQty <= it.minStock }
    val ingByRecipe = remember(ingredients) { ingredients.groupBy { it.recipeId } }
    val visibleMaterials = remember(materials, lowOnly) {
        if (lowOnly) materials.filter { it.stockQty <= it.minStock } else materials
    }

    Scaffold(
        floatingActionButton = {
            when (tab) {
                0 -> FloatingActionButton(
                    onClick = { editingRecipe = null; showRecipeForm = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White,
                    shape = CircleShape,
                    modifier = Modifier.testTag("craft_add_recipe_fab")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Tambah resep HPP")
                }
                1 -> FloatingActionButton(
                    onClick = { editingMat = null; showMatForm = true },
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
        contentWindowInsets = WindowInsets.navigationBars
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(bottom = padding.calculateBottomPadding())) {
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
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 92.dp),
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
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(rec.productName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text(rec.category, style = MaterialTheme.typography.labelSmall, color = Color(0xFFD97706), fontWeight = FontWeight.SemiBold)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        EcoStatusChip("Margin $marginPct%", MaterialTheme.colorScheme.tertiary)
                                        IconButton(onClick = { editingRecipe = rec; showRecipeForm = true }) {
                                            Icon(Icons.Filled.Edit, contentDescription = "Edit resep", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                        }
                                        IconButton(onClick = { onDeleteRecipe(rec) }) {
                                            Icon(Icons.Filled.Delete, contentDescription = "Hapus resep", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                ingList.forEach { ing ->
                                    Text(
                                        "• ${ing.materialName}: ${formatStockNumber(ing.qtyNeeded)} ${ing.unit} (${formatRupiah((ing.qtyNeeded * ing.unitCost).toLong())})",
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
                1 -> Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(selected = !lowOnly, onClick = { lowOnly = false }, label = { Text("Semua (${materials.size})") })
                        FilterChip(selected = lowOnly, onClick = { lowOnly = true }, label = { Text("Menipis ($lowMaterials)") })
                    }
                    LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 92.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        if (visibleMaterials.isEmpty()) {
                            item {
                                Text(
                                    text = if (lowOnly) "Semua bahan baku dalam kondisi aman." else "Belum ada bahan baku. Tekan + untuk menambah.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(vertical = 24.dp)
                                )
                            }
                        } else {
                            items(visibleMaterials, key = { it.id }) { m ->
                                val isLow = m.stockQty <= m.minStock
                                ModernElevatedCard(shape = RoundedCornerShape(18.dp)) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    Text(m.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                                    if (isLow) EcoStatusChip("Menipis", MaterialTheme.colorScheme.error)
                                                }
                                                Text("Stok: ${formatStockNumber(m.stockQty)} ${m.unit} (min ${formatStockNumber(m.minStock)}) • ${formatRupiah(m.costPerUnit)}/${m.unit}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                IconButton(onClick = { editingMat = m; showMatForm = true }) {
                                                    Icon(Icons.Filled.Edit, contentDescription = "Edit bahan", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                                }
                                                IconButton(onClick = { onDeleteMaterial(m) }) {
                                                    Icon(Icons.Filled.Delete, contentDescription = "Hapus bahan", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                                }
                                            }
                                        }
                                        Spacer(Modifier.height(6.dp))
                                        OutlinedButton(onClick = { onRestockMaterial(m, 10.0) }, shape = CircleShape, modifier = Modifier.height(48.dp)) {
                                            Text("+10 Restok")
                                        }
                                    }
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
                                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        EcoStatusChip(lbl, tint)
                                        IconButton(onClick = { onDeleteOrder(o) }) {
                                            Icon(Icons.Filled.Delete, contentDescription = "Hapus order", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                        }
                                    }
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
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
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

    if (showMatForm) {
        val init = editingMat
        var name by remember(init) { mutableStateOf(init?.name ?: "") }
        var unit by remember(init) { mutableStateOf(init?.unit ?: "pcs") }
        var qty by remember(init) { mutableStateOf(init?.let { formatStockNumber(it.stockQty) } ?: "20") }
        var min by remember(init) { mutableStateOf(init?.let { formatStockNumber(it.minStock) } ?: "5") }
        var cost by remember(init) { mutableStateOf((init?.costPerUnit ?: 5000L).toString()) }
        AlertDialog(
            onDismissRequest = { showMatForm = false },
            title = { Text(if (init == null) "Tambah Bahan Baku" else "Edit Bahan Baku") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                        val q = qty.replace(',', '.').toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
                        val mVal = min.replace(',', '.').toDoubleOrNull()?.coerceAtLeast(0.0) ?: 5.0
                        val c = cost.toLongOrNull() ?: 0L
                        if (init == null) {
                            onAddMaterial(name, unit, q, mVal, c)
                        } else {
                            onUpdateMaterial(init.copy(name = name.trim(), unit = unit.ifBlank { "pcs" }.trim(), stockQty = q, minStock = mVal, costPerUnit = c))
                        }
                        showMatForm = false
                    }
                }, shape = CircleShape) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showMatForm = false }) { Text("Batal") } }
        )
    }

    if (showRecipeForm) {
        val init = editingRecipe
        var prodName by remember(init) { mutableStateOf(init?.productName ?: "") }
        var category by remember(init) { mutableStateOf(init?.category ?: "Buket") }
        var packaging by remember(init) { mutableStateOf((init?.packagingCost ?: 0L).toString()) }
        var labor by remember(init) { mutableStateOf((init?.laborCost ?: 0L).toString()) }
        var sell by remember(init) { mutableStateOf((init?.sellPrice ?: 0L).toString()) }

        val qtyMap = remember(init, ingredients) {
            mutableStateMapOf<Long, String>().apply {
                if (init != null) {
                    ingByRecipe[init.id].orEmpty().forEach { ing ->
                        put(ing.materialId, formatStockNumber(ing.qtyNeeded))
                    }
                }
            }
        }

        val chosenIngredients = materials.mapNotNull { mat ->
            val q = qtyMap[mat.id]?.replace(',', '.')?.toDoubleOrNull() ?: 0.0
            if (q > 0.0) {
                CraftRecipeIngredientEntity(
                    recipeId = init?.id ?: 0L,
                    materialId = mat.id,
                    materialName = mat.name,
                    unit = mat.unit,
                    qtyNeeded = q,
                    unitCost = mat.costPerUnit
                )
            } else null
        }

        val matCost = chosenIngredients.sumOf { (it.qtyNeeded * it.unitCost).toLong() }
        val packCost = packaging.toLongOrNull() ?: 0L
        val laborCost = labor.toLongOrNull() ?: 0L
        val hppTotal = matCost + packCost + laborCost
        val sellPrice = sell.toLongOrNull() ?: 0L
        val estProfit = sellPrice - hppTotal
        val estMargin = if (sellPrice > 0) (estProfit * 100) / sellPrice else 0L

        AlertDialog(
            onDismissRequest = { showRecipeForm = false },
            title = { Text(if (init == null) "Resep & HPP Baru" else "Edit Resep ${init.productName}") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(value = prodName, onValueChange = { prodName = it }, label = { Text("Nama Produk *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Kategori (Buket / Hampers / Kue)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(value = packaging, onValueChange = { packaging = it.filter(Char::isDigit) }, label = { Text("Kemasan") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = labor, onValueChange = { labor = it.filter(Char::isDigit) }, label = { Text("Tenaga") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = sell, onValueChange = { sell = it.filter(Char::isDigit) }, label = { Text("Harga Jual (Rp)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())

                    Text("Pilih Bahan Baku:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(materials, key = { it.id }) { mat ->
                            val selected = qtyMap.containsKey(mat.id)
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    if (selected) qtyMap.remove(mat.id)
                                    else qtyMap[mat.id] = "1"
                                },
                                label = { Text(mat.name.take(16)) }
                            )
                        }
                    }

                    materials.filter { qtyMap.containsKey(it.id) }.forEach { mat ->
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "${mat.name} (${formatRupiah(mat.costPerUnit)}/${mat.unit})",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = qtyMap[mat.id].orEmpty(),
                                onValueChange = { qtyMap[mat.id] = it },
                                label = { Text(mat.unit) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.width(88.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(4.dp))
                    Text("Biaya Bahan: ${formatRupiah(matCost)}", style = MaterialTheme.typography.labelSmall)
                    Text("HPP Otomatis: ${formatRupiah(hppTotal)}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                    Text(
                        text = "Estimasi Laba: ${formatRupiah(estProfit)} ($estMargin%)",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (estProfit >= 0) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = prodName.isNotBlank(),
                    onClick = {
                        onSaveRecipe(
                            CraftRecipeEntity(
                                id = init?.id ?: 0L,
                                productName = prodName.trim(),
                                category = category.ifBlank { "Kerajinan" }.trim(),
                                packagingCost = packCost,
                                laborCost = laborCost,
                                hppTotal = hppTotal,
                                sellPrice = sellPrice
                            ),
                            chosenIngredients
                        )
                        showRecipeForm = false
                    },
                    shape = CircleShape
                ) { Text("Simpan Resep") }
            },
            dismissButton = { TextButton(onClick = { showRecipeForm = false }) { Text("Batal") } }
        )
    }
}
