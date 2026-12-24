package com.example.ui.pos

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.local.CashierAccountEntity
import com.example.data.local.CashierRole
import com.example.data.local.CustomerEntity
import com.example.data.local.ExpenseEntity
import com.example.data.local.ExpenseSource
import com.example.data.local.PaymentMethod
import com.example.data.local.ShiftSessionEntity
import com.example.data.local.TransactionStatus
import com.example.data.local.TransactionWithItems
import com.example.util.formatDateTime
import com.example.util.formatRupiah
import com.example.util.sendWhatsAppMessage
import java.util.Calendar

// =========================================================================
// 1. Shift & Modal Laci Kas (Buka / Tutup Kasir + Z-Report)
// =========================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShiftManagerScreen(
    activeCashierName: String,
    activeShift: ShiftSessionEntity?,
    shiftPreview: ShiftSessionEntity?,
    shiftHistory: List<ShiftSessionEntity>,
    onOpenShift: (String, Long, String) -> Unit,
    onCloseShift: (Long, String) -> Unit,
    onShowReport: (ShiftSessionEntity) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var openingInput by remember { mutableStateOf("200000") }
    var openingNote by remember { mutableStateOf("") }
    var showCloseDialog by remember { mutableStateOf(false) }

    val preview = shiftPreview ?: activeShift

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Shift & Laci Kas", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("shift_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (preview != null) {
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.PointOfSale, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Spacer(Modifier.width(8.dp))
                                    Column {
                                        Text("Shift Aktif", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text(
                                            "${preview.cashierName} • ${formatDateTime(preview.openedAt)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary) {
                                    Text(
                                        "BUKA",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            HorizontalDivider()
                            ShiftStatRow("Modal Awal Laci", formatRupiah(preview.openingCash))
                            ShiftStatRow("Penjualan Tunai", "+${formatRupiah(preview.totalCashSales)}", valueColor = MaterialTheme.colorScheme.tertiary)
                            ShiftStatRow("Pengeluaran Laci", "-${formatRupiah(preview.totalCashExpenses)}", valueColor = MaterialTheme.colorScheme.error)
                            HorizontalDivider()
                            ShiftStatRow("Kas Seharusnya di Laci", formatRupiah(preview.expectedCash), bold = true)
                            ShiftStatRow("Penjualan Non-Tunai", formatRupiah(preview.totalNonCashSales))
                            Spacer(Modifier.height(6.dp))
                            Button(
                                onClick = { showCloseDialog = true },
                                shape = CircleShape,
                                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("shift_close_button")
                            ) {
                                Text("Tutup Shift & Cetak Z-Report")
                            }
                        }
                    }
                }
            } else {
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.LockOpen, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.width(8.dp))
                                Text("Buka Shift Kasir Baru", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                            Text(
                                "Catat uang kembalian awal di laci sebelum mulai transaksi.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedTextField(
                                value = openingInput,
                                onValueChange = { openingInput = it.filter(Char::isDigit) },
                                label = { Text("Modal Awal Laci (Rp)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("shift_opening_cash_input")
                            )
                            OutlinedTextField(
                                value = openingNote,
                                onValueChange = { openingNote = it },
                                label = { Text("Catatan (opsional)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    onOpenShift(
                                        activeCashierName,
                                        openingInput.toLongOrNull() ?: 0L,
                                        openingNote
                                    )
                                },
                                shape = CircleShape,
                                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("shift_open_button")
                            ) {
                                Text("Buka Kasir Sekarang")
                            }
                        }
                    }
                }
            }

            item {
                Text("Riwayat Shift", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 6.dp))
            }
            val closedList = shiftHistory.filter { it.status == "CLOSED" }
            if (closedList.isEmpty()) {
                item {
                    Text(
                        "Belum ada riwayat shift yang ditutup.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                items(closedList, key = { it.id }) { s ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth().clickable { onShowReport(s) }
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(s.cashierName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                val diffColor = when {
                                    s.cashDifference < 0 -> MaterialTheme.colorScheme.error
                                    s.cashDifference > 0 -> MaterialTheme.colorScheme.tertiary
                                    else -> MaterialTheme.colorScheme.primary
                                }
                                Text(
                                    text = "Selisih ${formatRupiah(s.cashDifference)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = diffColor
                                )
                            }
                            Text(
                                "${formatDateTime(s.openedAt)} → ${s.closedAt?.let { formatDateTime(it) } ?: "-"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                "Tunai: ${formatRupiah(s.totalCashSales)} • Non-Tunai: ${formatRupiah(s.totalNonCashSales)} • Aktual: ${formatRupiah(s.actualCash)}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
            item { Spacer(Modifier.windowInsetsPadding(WindowInsets.navigationBars)) }
        }
    }

    if (showCloseDialog && preview != null) {
        var actualInput by remember { mutableStateOf(preview.expectedCash.toString()) }
        var closeNote by remember { mutableStateOf("") }
        val actual = actualInput.toLongOrNull() ?: 0L
        val diff = actual - preview.expectedCash

        AlertDialog(
            onDismissRequest = { showCloseDialog = false },
            title = { Text("Tutup Shift Kasir") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Kas seharusnya di laci: ${formatRupiah(preview.expectedCash)}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    OutlinedTextField(
                        value = actualInput,
                        onValueChange = { actualInput = it.filter(Char::isDigit) },
                        label = { Text("Hitung Uang Fisik di Laci (Rp)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("shift_actual_cash_input")
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (diff < 0) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = when {
                                diff < 0 -> "Kurang: ${formatRupiah(diff)}"
                                diff > 0 -> "Lebih: +${formatRupiah(diff)}"
                                else -> "Pas / Sesuai!"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = if (diff < 0) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                    OutlinedTextField(
                        value = closeNote,
                        onValueChange = { closeNote = it },
                        label = { Text("Catatan tutup shift (opsional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCloseShift(actual, closeNote)
                        showCloseDialog = false
                    },
                    shape = CircleShape,
                    modifier = Modifier.testTag("shift_confirm_close_button")
                ) { Text("Tutup & Z-Report") }
            },
            dismissButton = { TextButton(onClick = { showCloseDialog = false }) { Text("Batal") } }
        )
    }
}

@Composable
private fun ShiftStatRow(
    label: String,
    value: String,
    bold: Boolean = false,
    valueColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(
            label,
            style = if (bold) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyMedium,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal
        )
        Text(
            value,
            style = if (bold) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = valueColor
        )
    }
}

// =========================================================================
// 2. Pengeluaran Harian / Kas Keluar
// =========================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpensesScreen(
    expenses: List<ExpenseEntity>,
    onSaveExpense: (ExpenseEntity) -> Unit,
    onDeleteExpense: (ExpenseEntity) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var showAddDialog by remember { mutableStateOf(false) }

    val startOfDay = remember {
        Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
    val todayTotal = remember(expenses) { expenses.filter { it.timestamp >= startOfDay }.sumOf { it.amount } }
    val monthTotal = remember(expenses) { expenses.sumOf { it.amount } }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pengeluaran Harian", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("expenses_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                shape = CircleShape,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                modifier = Modifier.testTag("expenses_add_fab")
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Catat pengeluaran baru")
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("Hari Ini", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onErrorContainer)
                            Text(formatRupiah(todayTotal), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onErrorContainer)
                        }
                    }
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("Total Tercatat", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(formatRupiah(monthTotal), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            if (expenses.isEmpty()) {
                item {
                    Text(
                        "Belum ada pengeluaran tercatat. Ketuk + untuk menambah biaya operasional atau belanja bahan.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                }
            } else {
                items(expenses, key = { it.id }) { exp ->
                    val source = ExpenseSource.safeValueOf(exp.source)
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(exp.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    "${exp.category} • ${source.label}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    formatDateTime(exp.timestamp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                "-${formatRupiah(exp.amount)}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error
                            )
                            IconButton(onClick = { onDeleteExpense(exp) }) {
                                Icon(Icons.Filled.DeleteOutline, contentDescription = "Hapus pengeluaran", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var amountText by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("Bahan Baku") }
        var source by remember { mutableStateOf(ExpenseSource.CASH_DRAWER) }
        var note by remember { mutableStateOf("") }

        val categories = listOf("Bahan Baku", "Operasional", "Utilitas", "Gaji", "Lainnya")

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Catat Pengeluaran") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Nama Pengeluaran *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("expense_title_input")
                    )
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it.filter(Char::isDigit) },
                        label = { Text("Nominal (Rp) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("expense_amount_input")
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(categories) { c ->
                            FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ExpenseSource.entries.forEach { src ->
                            FilterChip(
                                selected = source == src,
                                onClick = { source = src },
                                label = { Text(src.label) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Catatan (opsional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amt = amountText.toLongOrNull() ?: 0L
                        if (title.isNotBlank() && amt > 0L) {
                            onSaveExpense(
                                ExpenseEntity(
                                    title = title.trim(),
                                    category = category,
                                    amount = amt,
                                    source = source.name,
                                    note = note.trim()
                                )
                            )
                            showAddDialog = false
                        }
                    },
                    shape = CircleShape,
                    modifier = Modifier.testTag("expense_save_button")
                ) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showAddDialog = false }) { Text("Batal") } }
        )
    }
}

// =========================================================================
// 3. Buku Kasbon / Piutang & Database Pelanggan
// =========================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomersAndDebtScreen(
    storeName: String,
    customers: List<CustomerEntity>,
    transactions: List<TransactionWithItems>,
    onSaveCustomer: (CustomerEntity) -> Unit,
    onDeleteCustomer: (CustomerEntity) -> Unit,
    onRecordDebtPayment: (Long, Long, PaymentMethod, String) -> Unit,
    onOpenReceipt: (TransactionWithItems) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Kasbon Aktif, 1 = Pelanggan
    var showCustomerForm by remember { mutableStateOf(false) }
    var editingCustomer by remember { mutableStateOf<CustomerEntity?>(null) }
    var payingTx by remember { mutableStateOf<TransactionWithItems?>(null) }

    val activeDebts = remember(transactions) {
        transactions.filter {
            it.transaction.status == TransactionStatus.COMPLETED.name && it.transaction.debtBalance > 0L
        }
    }
    val totalDebt = remember(activeDebts) { activeDebts.sumOf { it.transaction.debtBalance } }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Kasbon & Pelanggan", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("customers_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        floatingActionButton = {
            if (selectedTab == 1) {
                FloatingActionButton(
                    onClick = {
                        editingCustomer = null
                        showCustomerForm = true
                    },
                    shape = CircleShape,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White,
                    modifier = Modifier.testTag("customer_add_fab")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Tambah pelanggan")
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp).clip(CircleShape),
                indicator = {},
                divider = {}
            ) {
                listOf("Kasbon (${activeDebts.size})", "Pelanggan (${customers.size})").forEachIndexed { idx, title ->
                    val active = selectedTab == idx
                    Tab(
                        selected = active,
                        onClick = { selectedTab = idx },
                        modifier = Modifier
                            .padding(4.dp)
                            .clip(CircleShape)
                            .background(if (active) MaterialTheme.colorScheme.primary else Color.Transparent)
                    ) {
                        Text(
                            title,
                            color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(vertical = 10.dp)
                        )
                    }
                }
            }

            if (selectedTab == 0) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Total Piutang Belum Lunas", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSecondaryContainer)
                                    Text(formatRupiah(totalDebt), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondaryContainer)
                                }
                                Text("${activeDebts.size} nota", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSecondaryContainer)
                            }
                        }
                    }

                    if (activeDebts.isEmpty()) {
                        item {
                            Text(
                                "Semua transaksi sudah lunas. Tidak ada kasbon aktif.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 12.dp)
                            )
                        }
                    } else {
                        items(activeDebts, key = { it.transaction.id }) { record ->
                            val t = record.transaction
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(t.customerName.ifBlank { "Pelanggan" }, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                            Text("${t.receiptNumber} • ${formatDateTime(t.timestamp)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text("Sisa", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text(formatRupiah(t.debtBalance), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                    Text(
                                        "Total: ${formatRupiah(t.grandTotal)} • Terbayar: ${formatRupiah(t.paidAmount)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = { payingTx = record },
                                            shape = CircleShape,
                                            modifier = Modifier.weight(1f).height(48.dp)
                                        ) {
                                            Icon(Icons.Filled.Payments, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Cicil / Lunasi")
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                val reminder = buildString {
                                                    appendLine("Halo ${t.customerName.ifBlank { "Kak" }},")
                                                    appendLine("Pengingat tagihan kasbon di *$storeName*:")
                                                    appendLine("No. Nota: ${t.receiptNumber}")
                                                    appendLine("Total: ${formatRupiah(t.grandTotal)}")
                                                    appendLine("Terbayar: ${formatRupiah(t.paidAmount)}")
                                                    appendLine("Sisa Tagihan: *${formatRupiah(t.debtBalance)}*")
                                                    appendLine()
                                                    append("Terima kasih atas kepercayaan Anda.")
                                                }
                                                sendWhatsAppMessage(context, t.customerPhone, reminder)
                                            },
                                            shape = CircleShape,
                                            modifier = Modifier.height(48.dp)
                                        ) {
                                            Icon(Icons.Filled.Send, contentDescription = "Kirim pengingat WA", modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("WA")
                                        }
                                        IconButton(onClick = { onOpenReceipt(record) }) {
                                            Icon(Icons.Filled.ReceiptLong, contentDescription = "Lihat nota")
                                        }
                                    }
                                }
                            }
                        }
                    }
                    item { Spacer(Modifier.windowInsetsPadding(WindowInsets.navigationBars)) }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 92.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (customers.isEmpty()) {
                        item {
                            Text("Belum ada data pelanggan. Ketuk + untuk menambah pelanggan.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    } else {
                        items(customers, key = { it.id }) { c ->
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.size(44.dp)) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Filled.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        }
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(c.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        if (c.phone.isNotBlank()) Text("WA: ${c.phone}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                        if (c.address.isNotBlank()) Text(c.address, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    IconButton(onClick = { editingCustomer = c; showCustomerForm = true }) {
                                        Icon(Icons.Filled.Edit, contentDescription = "Edit pelanggan")
                                    }
                                    IconButton(onClick = { onDeleteCustomer(c) }) {
                                        Icon(Icons.Filled.DeleteOutline, contentDescription = "Hapus pelanggan", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCustomerForm) {
        val init = editingCustomer
        var name by remember { mutableStateOf(init?.name.orEmpty()) }
        var phone by remember { mutableStateOf(init?.phone.orEmpty()) }
        var address by remember { mutableStateOf(init?.address.orEmpty()) }
        var note by remember { mutableStateOf(init?.note.orEmpty()) }

        AlertDialog(
            onDismissRequest = { showCustomerForm = false },
            title = { Text(if (init == null) "Tambah Pelanggan" else "Edit Pelanggan") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nama Pelanggan *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Nomor WhatsApp (08xx)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Alamat") }, maxLines = 2, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Catatan") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.isNotBlank()) {
                            onSaveCustomer(
                                CustomerEntity(
                                    id = init?.id ?: 0L,
                                    name = name.trim(),
                                    phone = phone.trim(),
                                    address = address.trim(),
                                    note = note.trim()
                                )
                            )
                            showCustomerForm = false
                        }
                    },
                    shape = CircleShape
                ) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showCustomerForm = false }) { Text("Batal") } }
        )
    }

    payingTx?.let { record ->
        val t = record.transaction
        var amountInput by remember { mutableStateOf(t.debtBalance.toString()) }
        var payMethod by remember { mutableStateOf(PaymentMethod.CASH) }
        var note by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { payingTx = null },
            title = { Text("Pembayaran Kasbon") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${t.customerName} • Sisa ${formatRupiah(t.debtBalance)}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    OutlinedTextField(
                        value = amountInput,
                        onValueChange = { amountInput = it.filter(Char::isDigit) },
                        label = { Text("Nominal Bayar (Rp)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf(PaymentMethod.CASH, PaymentMethod.QRIS, PaymentMethod.TRANSFER)) { m ->
                            FilterChip(selected = payMethod == m, onClick = { payMethod = m }, label = { Text(m.shortLabel) })
                        }
                    }
                    OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Catatan (opsional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amt = amountInput.toLongOrNull() ?: 0L
                        if (amt > 0L) {
                            onRecordDebtPayment(t.id, amt, payMethod, note)
                            payingTx = null
                        }
                    },
                    shape = CircleShape
                ) { Text("Simpan Pembayaran") }
            },
            dismissButton = { TextButton(onClick = { payingTx = null }) { Text("Batal") } }
        )
    }
}

// =========================================================================
// 4. Manajemen Akun Kasir (PIN Lokal)
// =========================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CashierAccountsScreen(
    cashiers: List<CashierAccountEntity>,
    onSaveCashier: (CashierAccountEntity) -> Unit,
    onDeleteCashier: (CashierAccountEntity) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var showForm by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<CashierAccountEntity?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Manajemen Kasir (PIN)", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("cashiers_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { editing = null; showForm = true },
                shape = CircleShape,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                modifier = Modifier.testTag("cashier_add_fab")
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Tambah akun kasir")
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "Kelola akun & PIN login lokal untuk setiap kasir di toko. Nama kasir akan otomatis tercetak pada struk transaksi.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
            items(cashiers, key = { it.id }) { c ->
                val role = CashierRole.safeValueOf(c.role)
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.size(44.dp)) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.Badge, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(c.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("${role.label} • PIN ${"•".repeat(c.pin.length.coerceAtLeast(4))}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = { editing = c; showForm = true }) {
                            Icon(Icons.Filled.Edit, contentDescription = "Edit kasir")
                        }
                        if (cashiers.size > 1) {
                            IconButton(onClick = { onDeleteCashier(c) }) {
                                Icon(Icons.Filled.DeleteOutline, contentDescription = "Hapus kasir", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showForm) {
        val init = editing
        var name by remember { mutableStateOf(init?.name.orEmpty()) }
        var pin by remember { mutableStateOf(init?.pin.orEmpty()) }
        var role by remember { mutableStateOf(init?.let { CashierRole.safeValueOf(it.role) } ?: CashierRole.CASHIER) }
        var err by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showForm = false },
            title = { Text(if (init == null) "Tambah Akun Kasir" else "Edit Akun Kasir") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nama Kasir *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CashierRole.entries.forEach { r ->
                            FilterChip(selected = role == r, onClick = { role = r }, label = { Text(r.label) }, modifier = Modifier.weight(1f))
                        }
                    }
                    OutlinedTextField(
                        value = pin,
                        onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) { pin = it; err = null } },
                        label = { Text("PIN (4–6 angka) *") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    err?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        when {
                            name.isBlank() -> err = "Nama wajib diisi."
                            pin.length < 4 -> err = "PIN minimal 4 angka."
                            else -> {
                                onSaveCashier(
                                    CashierAccountEntity(
                                        id = init?.id ?: 0L,
                                        name = name.trim(),
                                        role = role.name,
                                        pin = pin
                                    )
                                )
                                showForm = false
                            }
                        }
                    },
                    shape = CircleShape
                ) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showForm = false }) { Text("Batal") } }
        )
    }
}
