package com.example.ui.ecosystem

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.LocalLaundryService
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Paid
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.TableBar
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

enum class EcoSubScreen {
    DASHBOARD,
    // Shared isolated POS screens
    CASHIER,
    PRODUCTS,
    CATEGORIES,
    STOCK,
    CUSTOMERS,
    PRE_ORDERS,
    SUPPLIERS,
    PURCHASES,
    CONSIGNMENTS,
    PRICE_NOTES,
    EXPENSES,
    HISTORY,
    REPORTS,
    EMPLOYEES,
    CLOUD,
    SETTINGS,
    // Vertical specialized screens
    FNB_RESERVATION,     // Meja & Dapur KDS
    FNB_MATERIALS,       // Bahan Baku
    LAUNDRY_ORDERS,      // Daftar Pesanan Cucian
    CARE_BOOKING,        // Booking & Capster
    CARE_STAFF,          // Karyawan / Capster & Komisi
    BENGKEL_WO,          // Work Order
    BENGKEL_VEHICLES,    // Kendaraan / Riwayat Plat
    CELL_SERVICE,        // Servis HP
    CELL_MULTIKAS,       // Multi Kas & PPOB/BRILink
    CRAFT_PRODUCTION,    // Pesanan, Resep & HPP Craft
    RENT_UNITS,          // Sewa Unit
    RENT_ONSITE          // Sewa di Tempat (Timer)
}

data class EcoMenuItemSpec(
    val label: String,
    val icon: ImageVector,
    val tint: Color,
    val target: EcoSubScreen,
    val badge: String? = null
)

object EcosystemMenuSpecs {
    private val Green = Color(0xFF16A34A)
    private val Orange = Color(0xFFEA580C)
    private val Pink = Color(0xFFE11D48)
    private val Blue = Color(0xFF0284C7)
    private val Indigo = Color(0xFF4F46E5)
    private val Purple = Color(0xFF9333EA)
    private val Brown = Color(0xFF78350F)
    private val Slate = Color(0xFF475569)
    private val Amber = Color(0xFFD97706)
    private val Teal = Color(0xFF0D9488)
    private val Red = Color(0xFFDC2626)
    private val Cyan = Color(0xFF0891B2)
    private val DarkGreen = Color(0xFF15803D)

    fun menuItemsFor(
        moduleCode: String,
        lowStockCount: Int = 0,
        verticalBadge: Int = 0,
        pendingOrdersCount: Int = 0
    ): List<EcoMenuItemSpec> {
        val stockBadge = lowStockCount.takeIf { it > 0 }?.let { "$it!" }
        val orderBadge = pendingOrdersCount.takeIf { it > 0 }?.toString()
        val vBadge = verticalBadge.takeIf { it > 0 }?.toString()

        return when (moduleCode) {
            // 16 menus matching FnB screenshot
            "FNB" -> listOf(
                EcoMenuItemSpec("Kasir", Icons.Filled.ShoppingCart, Green, EcoSubScreen.CASHIER),
                EcoMenuItemSpec("Produk", Icons.Filled.Storefront, Orange, EcoSubScreen.PRODUCTS, stockBadge),
                EcoMenuItemSpec("Kategori", Icons.Filled.Category, Pink, EcoSubScreen.CATEGORIES),
                EcoMenuItemSpec("Stok", Icons.Filled.BarChart, Blue, EcoSubScreen.STOCK, stockBadge),
                EcoMenuItemSpec("Pelanggan", Icons.Filled.Group, Indigo, EcoSubScreen.CUSTOMERS),
                EcoMenuItemSpec("Pre-Order", Icons.Filled.ShoppingBag, Purple, EcoSubScreen.PRE_ORDERS, orderBadge),
                EcoMenuItemSpec("Supplier", Icons.Filled.LocalShipping, Brown, EcoSubScreen.SUPPLIERS),
                EcoMenuItemSpec("Bahan Baku", Icons.Filled.Kitchen, Green, EcoSubScreen.FNB_MATERIALS),
                EcoMenuItemSpec("Pembelian", Icons.Filled.PointOfSale, Slate, EcoSubScreen.PURCHASES),
                EcoMenuItemSpec("Konsinyasi", Icons.Filled.Handshake, Amber, EcoSubScreen.CONSIGNMENTS),
                EcoMenuItemSpec("Reservasi", Icons.Filled.TableBar, Teal, EcoSubScreen.FNB_RESERVATION, vBadge),
                EcoMenuItemSpec("Pengeluaran", Icons.Filled.AccountBalanceWallet, Red, EcoSubScreen.EXPENSES),
                EcoMenuItemSpec("Riwayat", Icons.Filled.History, Cyan, EcoSubScreen.HISTORY),
                EcoMenuItemSpec("Laporan", Icons.AutoMirrored.Filled.ReceiptLong, Purple, EcoSubScreen.REPORTS),
                EcoMenuItemSpec("Cloud & HP", Icons.Filled.CloudSync, Blue, EcoSubScreen.CLOUD),
                EcoMenuItemSpec("Pengaturan", Icons.Filled.Settings, Slate, EcoSubScreen.SETTINGS)
            )
            // 10 menus matching Laundry screenshot
            "LAUNDRY" -> listOf(
                EcoMenuItemSpec("Kasir", Icons.Filled.ShoppingCart, Green, EcoSubScreen.CASHIER),
                EcoMenuItemSpec("Daftar Pesanan", Icons.Filled.LocalLaundryService, Blue, EcoSubScreen.LAUNDRY_ORDERS, vBadge),
                EcoMenuItemSpec("Produk", Icons.Filled.Storefront, Orange, EcoSubScreen.PRODUCTS, stockBadge),
                EcoMenuItemSpec("Kategori", Icons.Filled.Category, Pink, EcoSubScreen.CATEGORIES),
                EcoMenuItemSpec("Stok", Icons.Filled.Inventory2, Teal, EcoSubScreen.STOCK, stockBadge),
                EcoMenuItemSpec("Pelanggan", Icons.Filled.Group, Indigo, EcoSubScreen.CUSTOMERS),
                EcoMenuItemSpec("Pengeluaran", Icons.Filled.AccountBalanceWallet, Red, EcoSubScreen.EXPENSES),
                EcoMenuItemSpec("Laporan", Icons.AutoMirrored.Filled.ReceiptLong, Purple, EcoSubScreen.REPORTS),
                EcoMenuItemSpec("Riwayat", Icons.Filled.History, Cyan, EcoSubScreen.HISTORY),
                EcoMenuItemSpec("Pengaturan", Icons.Filled.Settings, Slate, EcoSubScreen.SETTINGS)
            )
            // 13 menus matching Care screenshot
            "CARE" -> listOf(
                EcoMenuItemSpec("Kasir", Icons.Filled.ShoppingCart, Green, EcoSubScreen.CASHIER),
                EcoMenuItemSpec("Produk", Icons.Filled.Storefront, Orange, EcoSubScreen.PRODUCTS, stockBadge),
                EcoMenuItemSpec("Kategori", Icons.Filled.Category, Pink, EcoSubScreen.CATEGORIES),
                EcoMenuItemSpec("Stok", Icons.Filled.BarChart, Blue, EcoSubScreen.STOCK, stockBadge),
                EcoMenuItemSpec("Pelanggan", Icons.Filled.Group, Indigo, EcoSubScreen.CUSTOMERS),
                EcoMenuItemSpec("Karyawan", Icons.Filled.Badge, Amber, EcoSubScreen.CARE_STAFF),
                EcoMenuItemSpec("Booking", Icons.Filled.CalendarMonth, Teal, EcoSubScreen.CARE_BOOKING, vBadge),
                EcoMenuItemSpec("Supplier", Icons.Filled.LocalShipping, Brown, EcoSubScreen.SUPPLIERS),
                EcoMenuItemSpec("Pembelian", Icons.Filled.PointOfSale, Slate, EcoSubScreen.PURCHASES),
                EcoMenuItemSpec("Pengeluaran", Icons.Filled.AccountBalanceWallet, Red, EcoSubScreen.EXPENSES),
                EcoMenuItemSpec("Riwayat", Icons.Filled.History, Cyan, EcoSubScreen.HISTORY),
                EcoMenuItemSpec("Laporan", Icons.AutoMirrored.Filled.ReceiptLong, Purple, EcoSubScreen.REPORTS),
                EcoMenuItemSpec("Pengaturan", Icons.Filled.Settings, Slate, EcoSubScreen.SETTINGS)
            )
            // 15 menus matching Bengkel screenshot
            "BENGKEL" -> listOf(
                EcoMenuItemSpec("Kasir", Icons.Filled.ShoppingCart, Green, EcoSubScreen.CASHIER),
                EcoMenuItemSpec("Work Order", Icons.Filled.Build, Blue, EcoSubScreen.BENGKEL_WO, vBadge),
                EcoMenuItemSpec("Produk", Icons.Filled.Storefront, Orange, EcoSubScreen.PRODUCTS, stockBadge),
                EcoMenuItemSpec("Kategori", Icons.Filled.Category, Pink, EcoSubScreen.CATEGORIES),
                EcoMenuItemSpec("Stok", Icons.Filled.BarChart, Blue, EcoSubScreen.STOCK, stockBadge),
                EcoMenuItemSpec("Pelanggan", Icons.Filled.Group, Indigo, EcoSubScreen.CUSTOMERS),
                EcoMenuItemSpec("Kendaraan", Icons.Filled.DirectionsCar, Color(0xFF2563EB), EcoSubScreen.BENGKEL_VEHICLES),
                EcoMenuItemSpec("Karyawan", Icons.Filled.Badge, Amber, EcoSubScreen.EMPLOYEES),
                EcoMenuItemSpec("Supplier", Icons.Filled.LocalShipping, Brown, EcoSubScreen.SUPPLIERS),
                EcoMenuItemSpec("Pembelian", Icons.Filled.PointOfSale, Slate, EcoSubScreen.PURCHASES),
                EcoMenuItemSpec("Konsinyasi", Icons.Filled.Handshake, Amber, EcoSubScreen.CONSIGNMENTS),
                EcoMenuItemSpec("Pengeluaran", Icons.Filled.AccountBalanceWallet, Red, EcoSubScreen.EXPENSES),
                EcoMenuItemSpec("Riwayat", Icons.Filled.History, Cyan, EcoSubScreen.HISTORY),
                EcoMenuItemSpec("Laporan", Icons.AutoMirrored.Filled.ReceiptLong, Purple, EcoSubScreen.REPORTS),
                EcoMenuItemSpec("Pengaturan", Icons.Filled.Settings, Slate, EcoSubScreen.SETTINGS)
            )
            // 17 menus matching Cell screenshot
            "CELL" -> listOf(
                EcoMenuItemSpec("Kasir", Icons.Filled.ShoppingCart, Green, EcoSubScreen.CASHIER),
                EcoMenuItemSpec("Produk", Icons.Filled.Storefront, Orange, EcoSubScreen.PRODUCTS, stockBadge),
                EcoMenuItemSpec("Kategori", Icons.Filled.Category, Pink, EcoSubScreen.CATEGORIES),
                EcoMenuItemSpec("Stok", Icons.Filled.BarChart, Blue, EcoSubScreen.STOCK, stockBadge),
                EcoMenuItemSpec("Pelanggan", Icons.Filled.Group, Indigo, EcoSubScreen.CUSTOMERS),
                EcoMenuItemSpec("Pre-Order", Icons.Filled.ShoppingBag, Purple, EcoSubScreen.PRE_ORDERS, orderBadge),
                EcoMenuItemSpec("Supplier", Icons.Filled.LocalShipping, Brown, EcoSubScreen.SUPPLIERS),
                EcoMenuItemSpec("Pembelian", Icons.Filled.PointOfSale, Slate, EcoSubScreen.PURCHASES),
                EcoMenuItemSpec("Konsinyasi", Icons.Filled.Handshake, Amber, EcoSubScreen.CONSIGNMENTS),
                EcoMenuItemSpec("Servis", Icons.Filled.Build, Blue, EcoSubScreen.CELL_SERVICE, vBadge),
                EcoMenuItemSpec("Catatan Harga", Icons.Filled.Paid, Teal, EcoSubScreen.PRICE_NOTES),
                EcoMenuItemSpec("Pengeluaran", Icons.Filled.AccountBalanceWallet, Red, EcoSubScreen.EXPENSES),
                EcoMenuItemSpec("Multi Kas", Icons.Filled.AccountBalance, DarkGreen, EcoSubScreen.CELL_MULTIKAS),
                EcoMenuItemSpec("Riwayat", Icons.Filled.History, Cyan, EcoSubScreen.HISTORY),
                EcoMenuItemSpec("Laporan", Icons.AutoMirrored.Filled.ReceiptLong, Purple, EcoSubScreen.REPORTS),
                EcoMenuItemSpec("Cloud & HP", Icons.Filled.CloudSync, Blue, EcoSubScreen.CLOUD),
                EcoMenuItemSpec("Pengaturan", Icons.Filled.Settings, Slate, EcoSubScreen.SETTINGS)
            )
            // 14 menus matching Craft screenshot
            "CRAFT" -> listOf(
                EcoMenuItemSpec("Kasir", Icons.Filled.ShoppingCart, Green, EcoSubScreen.CASHIER),
                EcoMenuItemSpec("Produk", Icons.Filled.Storefront, Orange, EcoSubScreen.PRODUCTS, stockBadge),
                EcoMenuItemSpec("Kategori", Icons.Filled.Category, Pink, EcoSubScreen.CATEGORIES),
                EcoMenuItemSpec("Stok", Icons.Filled.Inventory2, Blue, EcoSubScreen.STOCK, stockBadge),
                EcoMenuItemSpec("Pelanggan", Icons.Filled.Group, Indigo, EcoSubScreen.CUSTOMERS),
                EcoMenuItemSpec("Pesanan", Icons.Filled.EventAvailable, Purple, EcoSubScreen.CRAFT_PRODUCTION, vBadge),
                EcoMenuItemSpec("Supplier", Icons.Filled.LocalShipping, Brown, EcoSubScreen.SUPPLIERS),
                EcoMenuItemSpec("Pembelian", Icons.Filled.PointOfSale, Slate, EcoSubScreen.PURCHASES),
                EcoMenuItemSpec("Konsinyasi", Icons.Filled.Handshake, Amber, EcoSubScreen.CONSIGNMENTS),
                EcoMenuItemSpec("Catatan Harga", Icons.Filled.Paid, Teal, EcoSubScreen.PRICE_NOTES),
                EcoMenuItemSpec("Pengeluaran", Icons.Filled.AccountBalanceWallet, Red, EcoSubScreen.EXPENSES),
                EcoMenuItemSpec("Riwayat", Icons.Filled.History, Cyan, EcoSubScreen.HISTORY),
                EcoMenuItemSpec("Laporan", Icons.AutoMirrored.Filled.ReceiptLong, Purple, EcoSubScreen.REPORTS),
                EcoMenuItemSpec("Pengaturan", Icons.Filled.Settings, Slate, EcoSubScreen.SETTINGS)
            )
            // 17 menus matching Rent screenshot
            else -> listOf(
                EcoMenuItemSpec("Kasir", Icons.Filled.ShoppingCart, Green, EcoSubScreen.CASHIER),
                EcoMenuItemSpec("Sewa Unit", Icons.Filled.Key, Teal, EcoSubScreen.RENT_UNITS, vBadge),
                EcoMenuItemSpec("Sewa di Tempat", Icons.Filled.Schedule, Indigo, EcoSubScreen.RENT_ONSITE),
                EcoMenuItemSpec("Produk", Icons.Filled.Storefront, Orange, EcoSubScreen.PRODUCTS, stockBadge),
                EcoMenuItemSpec("Kategori", Icons.Filled.Category, Pink, EcoSubScreen.CATEGORIES),
                EcoMenuItemSpec("Stok", Icons.Filled.Inventory2, Blue, EcoSubScreen.STOCK, stockBadge),
                EcoMenuItemSpec("Pelanggan", Icons.Filled.Group, Indigo, EcoSubScreen.CUSTOMERS),
                EcoMenuItemSpec("Karyawan", Icons.Filled.Badge, Pink, EcoSubScreen.EMPLOYEES),
                EcoMenuItemSpec("Pesanan", Icons.Filled.EventAvailable, Purple, EcoSubScreen.PRE_ORDERS, orderBadge),
                EcoMenuItemSpec("Supplier", Icons.Filled.LocalShipping, Brown, EcoSubScreen.SUPPLIERS),
                EcoMenuItemSpec("Pembelian", Icons.Filled.PointOfSale, Slate, EcoSubScreen.PURCHASES),
                EcoMenuItemSpec("Konsinyasi", Icons.Filled.Handshake, Amber, EcoSubScreen.CONSIGNMENTS),
                EcoMenuItemSpec("Pengeluaran", Icons.Filled.AccountBalanceWallet, Red, EcoSubScreen.EXPENSES),
                EcoMenuItemSpec("Riwayat", Icons.Filled.History, Cyan, EcoSubScreen.HISTORY),
                EcoMenuItemSpec("Laporan", Icons.AutoMirrored.Filled.ReceiptLong, Purple, EcoSubScreen.REPORTS),
                EcoMenuItemSpec("Cloud & HP", Icons.Filled.CloudSync, Blue, EcoSubScreen.CLOUD),
                EcoMenuItemSpec("Pengaturan", Icons.Filled.Settings, Slate, EcoSubScreen.SETTINGS)
            )
        }
    }

    fun moduleLabel(code: String): String = when (code) {
        "FNB" -> "Naysoft FnB"
        "LAUNDRY" -> "Naysoft Laundry"
        "CARE" -> "Naysoft Care"
        "BENGKEL" -> "Naysoft Bengkel"
        "CELL" -> "Naysoft Cell"
        "CRAFT" -> "Naysoft Craft"
        "RENT" -> "Naysoft Rent"
        else -> "Naysoft POS"
    }

    fun moduleSubtitle(code: String): String = when (code) {
        "FNB" -> "Meja & pesanan dapur"
        "LAUNDRY" -> "Status cucian pelanggan"
        "CARE" -> "Komisi capster & shift"
        "BENGKEL" -> "Work Order & servis plat"
        "CELL" -> "Multi-kas, PPOB & piutang"
        "CRAFT" -> "Bahan baku, resep & HPP"
        "RENT" -> "Jadwal unit, deposit & denda"
        else -> "Dashboard harian toko"
    }
}
