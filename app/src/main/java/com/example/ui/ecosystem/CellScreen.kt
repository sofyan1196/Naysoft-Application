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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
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
import com.example.data.ecosystem.CellMemberEntity
import com.example.data.ecosystem.CellTransactionEntity
import com.example.data.ecosystem.CellWalletEntity
import com.example.ui.pos.ModernElevatedCard
import com.example.ui.pos.ModernEmptyState
import com.example.ui.pos.SlidingSegmentedControl
import com.example.ui.pos.pressScaleClickable
import com.example.util.formatDateTime
import com.example.util.formatRupiah

@Composable
fun CellScreen(
    wallets: List<CellWalletEntity>,
    members: List<CellMemberEntity>,
    transactions: List<CellTransactionEntity>,
    onRecordTx: (String, String, String, CellWalletEntity, Long, Long, Long, CellMemberEntity?, String, Boolean) -> Unit,
    onAdjustWallet: (CellWalletEntity, Long) -> Unit,
    onTransferWallet: (CellWalletEntity, CellWalletEntity, Long) -> Unit = { _, _, _ -> },
    onDeleteTx: (CellTransactionEntity) -> Unit = {},
    onSettleDebt: (CellMemberEntity, Long, Long?) -> Unit,
    onAddMember: (String, String) -> Unit,
    onDeleteMember: (CellMemberEntity) -> Unit = {},
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var tab by remember { mutableIntStateOf(0) }
    var showAddTx by remember { mutableStateOf(false) }
    var showAddMember by remember { mutableStateOf(false) }
    var walletActionTarget by remember { mutableStateOf<CellWalletEntity?>(null) }
    var settleTarget by remember { mutableStateOf<CellMemberEntity?>(null) }

    val totalLiquidity = wallets.sumOf { it.balance }
    val totalProfit = transactions.sumOf { it.profit }
    val totalDebt = members.sumOf { it.debtBalance }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { if (tab == 0) showAddTx = true else showAddMember = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier.testTag("cell_add_fab")
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Tambah transaksi atau member")
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.navigationBars
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(bottom = padding.calculateBottomPadding())) {
            EcosystemModuleHeader(
                title = "Naysoft Cell",
                subtitle = "Konter HP, Pulsa, PPOB, BRILink & Loyalty",
                icon = Icons.Filled.Smartphone,
                onBack = onBack,
                stat1Label = "Total Multi-Kas",
                stat1Value = formatRupiah(totalLiquidity),
                stat2Label = "Laba Transaksi",
                stat2Value = formatRupiah(totalProfit),
                stat3Label = "Piutang",
                stat3Value = formatRupiah(totalDebt)
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(wallets, key = { it.id }) { w ->
                    ModernElevatedCard(
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .width(180.dp)
                            .pressScaleClickable { walletActionTarget = w }
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(w.name, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                            Spacer(Modifier.height(3.dp))
                            Text(formatRupiah(w.balance), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(0xFF7C3AED))
                            Spacer(Modifier.height(2.dp))
                            Text("Ketuk: Top-up / Tarik / Transfer", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                SlidingSegmentedControl(
                    options = listOf("Transaksi PPOB", "Member & Piutang"),
                    selectedIndex = tab,
                    onSelect = { tab = it },
                    tagPrefix = "cell_tab"
                )
            }
            Spacer(Modifier.height(8.dp))

            if (tab == 0) {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 92.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    if (transactions.isEmpty()) {
                        item {
                            ModernEmptyState(
                                icon = Icons.Filled.Smartphone,
                                title = "Belum ada transaksi loket",
                                description = "Catat pulsa, token PLN, atau tarik/transfer BRILink lewat tombol +."
                            )
                        }
                    } else {
                        items(transactions, key = { it.id }) { tx ->
                            ModernElevatedCard(shape = RoundedCornerShape(18.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(tx.provider, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                            if (tx.isDebt) EcoStatusChip("Piutang", MaterialTheme.colorScheme.error)
                                        }
                                        Text("${tx.txType} • ${tx.targetNumber.ifBlank { tx.customerName }}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("${tx.walletName} • ${formatDateTime(tx.createdAt)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(formatRupiah(tx.sellAmount + tx.adminFee), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                            Text("Untung ${formatRupiah(tx.profit)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary, fontWeight = FontWeight.SemiBold)
                                        }
                                        IconButton(onClick = { onDeleteTx(tx) }) {
                                            Icon(Icons.Filled.Delete, contentDescription = "Hapus transaksi", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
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
                    items(members, key = { it.id }) { m ->
                        ModernElevatedCard(shape = RoundedCornerShape(18.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(m.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text("WA: ${m.phone.ifBlank { "-" }} • ${m.points} poin loyalty", style = MaterialTheme.typography.labelSmall, color = Color(0xFF7C3AED), fontWeight = FontWeight.SemiBold)
                                    Text("Piutang: ${formatRupiah(m.debtBalance)}", style = MaterialTheme.typography.bodySmall, color = if (m.debtBalance > 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.tertiary)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (m.debtBalance > 0) {
                                        OutlinedButton(onClick = { settleTarget = m }, shape = CircleShape, modifier = Modifier.height(48.dp)) {
                                            Text("Lunasi")
                                        }
                                    }
                                    IconButton(onClick = { onDeleteMember(m) }) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Hapus member", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    walletActionTarget?.let { w ->
        var mode by remember(w.id) { mutableIntStateOf(0) } // 0=TopUp, 1=Tarik, 2=Transfer
        var amountText by remember(w.id) { mutableStateOf("100000") }
        val otherWallets = wallets.filter { it.id != w.id }
        var destWallet by remember(w.id) { mutableStateOf(otherWallets.firstOrNull()) }

        AlertDialog(
            onDismissRequest = { walletActionTarget = null },
            title = { Text("Kelola Kas: ${w.name}") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Saldo saat ini: ${formatRupiah(w.balance)}", fontWeight = FontWeight.Bold, color = Color(0xFF7C3AED))
                    SlidingSegmentedControl(
                        options = listOf("Top-Up", "Tarik", "Transfer"),
                        selectedIndex = mode,
                        onSelect = { mode = it },
                        height = 42.dp
                    )
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it.filter(Char::isDigit) },
                        label = { Text("Nominal (Rp)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (mode == 2 && otherWallets.isNotEmpty()) {
                        Text("Wallet Tujuan:", style = MaterialTheme.typography.labelMedium)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(otherWallets, key = { it.id }) { target ->
                                FilterChip(
                                    selected = destWallet?.id == target.id,
                                    onClick = { destWallet = target },
                                    label = { Text(target.name) }
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amt = amountText.toLongOrNull() ?: 0L
                        if (amt > 0L) {
                            when (mode) {
                                0 -> onAdjustWallet(w, amt)
                                1 -> onAdjustWallet(w, -amt)
                                2 -> destWallet?.let { dest -> onTransferWallet(w, dest, amt) }
                            }
                            walletActionTarget = null
                        }
                    },
                    shape = CircleShape
                ) { Text(when (mode) { 0 -> "Tambah Saldo"; 1 -> "Kurangi Saldo"; else -> "Transfer" }) }
            },
            dismissButton = { TextButton(onClick = { walletActionTarget = null }) { Text("Batal") } }
        )
    }

    settleTarget?.let { m ->
        var amtText by remember(m.id) { mutableStateOf(m.debtBalance.toString()) }
        var receiverWallet by remember(m.id) { mutableStateOf(wallets.firstOrNull()) }
        AlertDialog(
            onDismissRequest = { settleTarget = null },
            title = { Text("Lunasi Piutang ${m.name}") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Sisa piutang: ${formatRupiah(m.debtBalance)}", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = amtText,
                        onValueChange = { amtText = it.filter(Char::isDigit) },
                        label = { Text("Nominal Dibayar (Rp)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (wallets.isNotEmpty()) {
                        Text("Masuk ke Saldo / Kas:", style = MaterialTheme.typography.labelMedium)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(wallets, key = { it.id }) { w ->
                                FilterChip(
                                    selected = receiverWallet?.id == w.id,
                                    onClick = { receiverWallet = w },
                                    label = { Text(w.name) }
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val amt = (amtText.toLongOrNull() ?: 0L).coerceAtMost(m.debtBalance)
                    if (amt > 0L) {
                        onSettleDebt(m, amt, receiverWallet?.id)
                        settleTarget = null
                    }
                }, shape = CircleShape) { Text("Catat Pelunasan") }
            },
            dismissButton = { TextButton(onClick = { settleTarget = null }) { Text("Batal") } }
        )
    }

    if (showAddTx && wallets.isNotEmpty()) {
        val types = listOf("PULSA", "PPOB", "BRILINK_TRANSFER", "BRILINK_TARIK", "AKSESORIS")
        var txType by remember { mutableStateOf(types[0]) }
        var provider by remember { mutableStateOf("") }
        var target by remember { mutableStateOf("") }
        var customerInput by remember { mutableStateOf("") }
        var cost by remember { mutableStateOf("49000") }
        var sell by remember { mutableStateOf("52000") }
        var admin by remember { mutableStateOf("0") }
        var wallet by remember { mutableStateOf(wallets.first()) }
        var member by remember { mutableStateOf<CellMemberEntity?>(null) }
        var isDebt by remember { mutableStateOf(false) }
        val resolvedName = member?.name ?: customerInput.trim()
        val canSave = provider.isNotBlank() && (!isDebt || resolvedName.isNotBlank())

        AlertDialog(
            onDismissRequest = { showAddTx = false },
            title = { Text("Transaksi Cell / BRILink") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(types) { t -> FilterChip(selected = txType == t, onClick = { txType = t }, label = { Text(t) }) }
                    }
                    OutlinedTextField(value = provider, onValueChange = { provider = it }, label = { Text("Produk / Bank *") }, placeholder = { Text("Telkomsel 50k / Token PLN / BRI") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = target, onValueChange = { target = it }, label = { Text("No. HP / Rekening / ID PLN") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(value = cost, onValueChange = { cost = it.filter(Char::isDigit) }, label = { Text("Modal") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = sell, onValueChange = { sell = it.filter(Char::isDigit) }, label = { Text("Jual") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = admin, onValueChange = { admin = it.filter(Char::isDigit) }, label = { Text("Admin") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Text("Sumber Saldo / Kas:", style = MaterialTheme.typography.labelMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(wallets, key = { it.id }) { w -> FilterChip(selected = wallet.id == w.id, onClick = { wallet = w }, label = { Text(w.name) }) }
                    }
                    if (members.isNotEmpty()) {
                        Text("Member Loyalty (opsional):", style = MaterialTheme.typography.labelMedium)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(members, key = { it.id }) { m ->
                                FilterChip(
                                    selected = member?.id == m.id,
                                    onClick = {
                                        member = if (member?.id == m.id) null else m
                                        if (member != null) customerInput = member!!.name
                                    },
                                    label = { Text(m.name) }
                                )
                            }
                        }
                    }
                    if (member == null) {
                        OutlinedTextField(
                            value = customerInput,
                            onValueChange = { customerInput = it },
                            label = { Text(if (isDebt) "Nama Pelanggan Piutang *" else "Nama Pelanggan (opsional)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = isDebt, onCheckedChange = { isDebt = it })
                        Text("Catat sebagai piutang pelanggan")
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = canSave,
                    onClick = {
                        onRecordTx(
                            txType,
                            provider,
                            target,
                            wallet,
                            cost.toLongOrNull() ?: 0L,
                            sell.toLongOrNull() ?: 0L,
                            admin.toLongOrNull() ?: 0L,
                            member,
                            resolvedName.ifBlank { "Umum" },
                            isDebt
                        )
                        showAddTx = false
                    },
                    shape = CircleShape
                ) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showAddTx = false }) { Text("Batal") } }
        )
    }

    if (showAddMember) {
        var name by remember { mutableStateOf("") }
        var phone by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddMember = false },
            title = { Text("Tambah Member Loyalty") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nama Member *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("No. WA") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = { if (name.isNotBlank()) { onAddMember(name, phone); showAddMember = false } }, shape = CircleShape) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showAddMember = false }) { Text("Batal") } }
        )
    }
}
