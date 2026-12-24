package com.example.data.ecosystem

object EcosystemModuleSeeder {

    suspend fun ensureSeeded(dao: EcosystemModuleDao) {
        val now = System.currentTimeMillis()
        val hour = 3_600_000L
        val day = 86_400_000L

        seedModuleIfEmpty(
            dao = dao,
            module = "FNB",
            storeName = "Naysoft FnB Demo",
            address = "Jl. Melati No. 12, Bandung",
            phone = "0812-3456-7801",
            categories = listOf("Makanan Utama", "Minuman", "Camilan", "Paket Hemat"),
            products = listOf(
                EcoProductEntity(moduleCode = "FNB", name = "Nasi Goreng Spesial", sku = "FNB-01", categoryName = "Makanan Utama", costPrice = 12000, sellPrice = 24000, stockQty = 28.0, minStock = 5.0, unit = "porsi"),
                EcoProductEntity(moduleCode = "FNB", name = "Ayam Bakar Madu", sku = "FNB-02", categoryName = "Makanan Utama", costPrice = 15000, sellPrice = 29000, stockQty = 4.0, minStock = 6.0, unit = "porsi"),
                EcoProductEntity(moduleCode = "FNB", name = "Kopi Susu Gula Aren", sku = "FNB-03", categoryName = "Minuman", costPrice = 8000, sellPrice = 18000, stockQty = 35.0, minStock = 8.0, unit = "cup"),
                EcoProductEntity(moduleCode = "FNB", name = "Es Teh Manis", sku = "FNB-04", categoryName = "Minuman", costPrice = 2500, sellPrice = 7000, stockQty = 50.0, minStock = 10.0, unit = "gelas"),
                EcoProductEntity(moduleCode = "FNB", name = "Susu Segar Botol", sku = "FNB-05", categoryName = "Minuman", costPrice = 10000, sellPrice = 15000, stockQty = 6.0, minStock = 5.0, unit = "botol", expiryDateMillis = now + 5 * day),
                EcoProductEntity(moduleCode = "FNB", name = "Kentang Goreng", sku = "FNB-06", categoryName = "Camilan", costPrice = 9000, sellPrice = 16000, stockQty = 20.0, minStock = 5.0, unit = "porsi")
            ),
            customers = listOf(
                EcoCustomerEntity(moduleCode = "FNB", name = "Rina Kartika", phone = "081234561111", note = "Sering pesan takeaway"),
                EcoCustomerEntity(moduleCode = "FNB", name = "Pak Hendra", phone = "081398762222", note = "Langganan makan siang")
            ),
            suppliers = listOf(
                EcoSupplierEntity(moduleCode = "FNB", name = "Pasar Segar Sejahtera", phone = "081223344556", address = "Pasar Induk"),
                EcoSupplierEntity(moduleCode = "FNB", name = "Roastery Nusantara", phone = "085712345678", address = "Jl. Ciumbuleuit")
            ),
            consignments = listOf(
                EcoConsignmentEntity(moduleCode = "FNB", ownerName = "Bu Ani Snack", productName = "Keripik Pisang Coklat", initialQty = 20, soldQty = 8, costPrice = 8000, sellPrice = 12000)
            ),
            expenses = listOf(
                EcoExpenseEntity(moduleCode = "FNB", category = "Bahan Dapur", description = "Gas LPG 12kg & Es Batu", amount = 85000, createdAt = now - 2 * hour)
            ),
            orders = listOf(
                EcoOrderEntity(moduleCode = "FNB", orderNo = "PO-F01", customerName = "Kantor Maju", customerPhone = "081288990011", itemsSummary = "15x Nasi Box Ayam Bakar", totalAmount = 435000, dpAmount = 200000, pickupDateMillis = now + 2 * hour)
            ),
            employees = listOf(
                EcoEmployeeEntity(moduleCode = "FNB", name = "Siti Rahma", role = "Kasir", phone = "081200112201", shiftActive = true),
                EcoEmployeeEntity(moduleCode = "FNB", name = "Budi Santoso", role = "Chef", phone = "081200112202", shiftActive = true)
            ),
            transactions = listOf(
                EcoTransactionEntity(moduleCode = "FNB", receiptNo = "FNB-2401", customerName = "Rina Kartika", itemsSummary = "2x Nasi Goreng, 2x Kopi Susu", itemCount = 4, paymentMethod = "QRIS", totalAmount = 84000, totalCost = 40000, paidAmount = 84000, createdAt = now - 3 * hour)
            )
        )

        seedModuleIfEmpty(
            dao = dao,
            module = "LAUNDRY",
            storeName = "Naysoft Laundry Demo",
            address = "Jl. Kenanga No. 8, Bandung",
            phone = "0812-3456-7802",
            categories = listOf("Kiloan", "Satuan", "Express", "Perlengkapan"),
            products = listOf(
                EcoProductEntity(moduleCode = "LAUNDRY", name = "Cuci Lipat Reguler", sku = "LND-01", categoryName = "Kiloan", costPrice = 3000, sellPrice = 7000, stockQty = 999.0, trackStock = false, unit = "kg"),
                EcoProductEntity(moduleCode = "LAUNDRY", name = "Cuci Setrika Wangi", sku = "LND-02", categoryName = "Kiloan", costPrice = 4000, sellPrice = 9000, stockQty = 999.0, trackStock = false, unit = "kg"),
                EcoProductEntity(moduleCode = "LAUNDRY", name = "Laundry Express 6 Jam", sku = "LND-03", categoryName = "Express", costPrice = 5500, sellPrice = 14000, stockQty = 999.0, trackStock = false, unit = "kg"),
                EcoProductEntity(moduleCode = "LAUNDRY", name = "Cuci Jas Formal", sku = "LND-04", categoryName = "Satuan", costPrice = 10000, sellPrice = 25000, stockQty = 999.0, trackStock = false, unit = "pcs"),
                EcoProductEntity(moduleCode = "LAUNDRY", name = "Deterjen Cair 1L", sku = "LND-05", categoryName = "Perlengkapan", costPrice = 18000, sellPrice = 25000, stockQty = 2.0, minStock = 5.0, unit = "botol")
            ),
            customers = listOf(
                EcoCustomerEntity(moduleCode = "LAUNDRY", name = "Salsa Amelia", phone = "085711223301", note = "Pewangi lavender"),
                EcoCustomerEntity(moduleCode = "LAUNDRY", name = "Riko Pratama", phone = "081299887702", debtAmount = 50000)
            ),
            suppliers = listOf(
                EcoSupplierEntity(moduleCode = "LAUNDRY", name = "Agen Kimia Bersih", phone = "081344556677", address = "Jl. Kopo")
            ),
            consignments = emptyList(),
            expenses = listOf(
                EcoExpenseEntity(moduleCode = "LAUNDRY", category = "Bahan Cuci", description = "Refill Parfum & Plastik Packing", amount = 65000, createdAt = now - 4 * hour)
            ),
            orders = listOf(
                EcoOrderEntity(moduleCode = "LAUNDRY", orderNo = "LPO-01", customerName = "Bunda Nani", customerPhone = "082133445503", itemsSummary = "Cuci Bedcover King", totalAmount = 45000, dpAmount = 20000, pickupDateMillis = now + 3 * hour)
            ),
            employees = listOf(
                EcoEmployeeEntity(moduleCode = "LAUNDRY", name = "Dewi Lestari", role = "Operator Cuci", phone = "081299112201", shiftActive = true)
            ),
            transactions = listOf(
                EcoTransactionEntity(moduleCode = "LAUNDRY", receiptNo = "LND-2401", customerName = "Salsa Amelia", itemsSummary = "4kg Cuci Lipat Reguler", itemCount = 4, paymentMethod = "Tunai", totalAmount = 28000, totalCost = 12000, paidAmount = 28000, createdAt = now - 2 * hour)
            )
        )

        seedModuleIfEmpty(
            dao = dao,
            module = "CARE",
            storeName = "Naysoft Care Demo",
            address = "Jl. Dipatiukur No. 21, Bandung",
            phone = "0812-3456-7803",
            categories = listOf("Haircut", "Perawatan", "Produk Rambut"),
            products = listOf(
                EcoProductEntity(moduleCode = "CARE", name = "Gentleman Haircut + Wash", sku = "CR-01", categoryName = "Haircut", costPrice = 15000, sellPrice = 45000, stockQty = 999.0, trackStock = false, unit = "jasa"),
                EcoProductEntity(moduleCode = "CARE", name = "Skin Fade + Styling", sku = "CR-02", categoryName = "Haircut", costPrice = 18000, sellPrice = 55000, stockQty = 999.0, trackStock = false, unit = "jasa"),
                EcoProductEntity(moduleCode = "CARE", name = "Creambath Spa", sku = "CR-03", categoryName = "Perawatan", costPrice = 45000, sellPrice = 120000, stockQty = 999.0, trackStock = false, unit = "jasa"),
                EcoProductEntity(moduleCode = "CARE", name = "Pomade Waterbased", sku = "CR-04", categoryName = "Produk Rambut", costPrice = 38000, sellPrice = 65000, stockQty = 3.0, minStock = 5.0, unit = "jar"),
                EcoProductEntity(moduleCode = "CARE", name = "Serum Vitamin Rambut", sku = "CR-05", categoryName = "Produk Rambut", costPrice = 32000, sellPrice = 58000, stockQty = 2.0, minStock = 4.0, unit = "botol", expiryDateMillis = now + 12 * day)
            ),
            customers = listOf(
                EcoCustomerEntity(moduleCode = "CARE", name = "Fajar Nugroho", phone = "081200998877", note = "Model taper fade"),
                EcoCustomerEntity(moduleCode = "CARE", name = "Tasya Putri", phone = "081355667788", note = "Creambath rutin")
            ),
            suppliers = listOf(
                EcoSupplierEntity(moduleCode = "CARE", name = "Distributor Salon Pro", phone = "085699887766", address = "Jl. Buah Batu")
            ),
            consignments = emptyList(),
            expenses = listOf(
                EcoExpenseEntity(moduleCode = "CARE", category = "Perlengkapan", description = "Handuk & Pisau Cukur", amount = 50000, createdAt = now - 5 * hour)
            ),
            orders = emptyList(),
            employees = listOf(
                EcoEmployeeEntity(moduleCode = "CARE", name = "Raka", role = "Capster", phone = "081288112201", commissionPercent = 40, shiftActive = true),
                EcoEmployeeEntity(moduleCode = "CARE", name = "Nadia", role = "Stylist", phone = "081288112202", commissionPercent = 35, shiftActive = true)
            ),
            transactions = listOf(
                EcoTransactionEntity(moduleCode = "CARE", receiptNo = "CR-2401", customerName = "Fajar Nugroho", itemsSummary = "1x Gentleman Haircut + Wash", itemCount = 1, paymentMethod = "QRIS", totalAmount = 45000, totalCost = 15000, paidAmount = 45000, createdAt = now - 2 * hour)
            )
        )

        seedModuleIfEmpty(
            dao = dao,
            module = "BENGKEL",
            storeName = "Naysoft Bengkel Demo",
            address = "Jl. Soekarno-Hatta No. 88",
            phone = "0812-3456-7804",
            categories = listOf("Jasa Servis", "Oli & Cairan", "Sparepart"),
            products = listOf(
                EcoProductEntity(moduleCode = "BENGKEL", name = "Servis Ringan Injeksi", sku = "BK-01", categoryName = "Jasa Servis", costPrice = 15000, sellPrice = 45000, stockQty = 999.0, trackStock = false, unit = "jasa"),
                EcoProductEntity(moduleCode = "BENGKEL", name = "Oli MPX2 800ml", sku = "BK-02", categoryName = "Oli & Cairan", costPrice = 48000, sellPrice = 62000, stockQty = 14.0, minStock = 5.0, unit = "botol"),
                EcoProductEntity(moduleCode = "BENGKEL", name = "Kampas Rem Depan Ori", sku = "BK-03", categoryName = "Sparepart", costPrice = 38000, sellPrice = 55000, stockQty = 2.0, minStock = 5.0, unit = "set"),
                EcoProductEntity(moduleCode = "BENGKEL", name = "Busi NGK Iridium", sku = "BK-04", categoryName = "Sparepart", costPrice = 45000, sellPrice = 40000, stockQty = 6.0, minStock = 3.0, unit = "pcs"), // demo jual rugi
                EcoProductEntity(moduleCode = "BENGKEL", name = "Paket CVT Honda Ori", sku = "BK-05", categoryName = "Sparepart", costPrice = 175000, sellPrice = 225000, stockQty = 5.0, minStock = 2.0, unit = "paket")
            ),
            customers = listOf(
                EcoCustomerEntity(moduleCode = "BENGKEL", name = "Dimas Saputra", phone = "081234560011", note = "Honda Vario D 4821 ABC"),
                EcoCustomerEntity(moduleCode = "BENGKEL", name = "Ibu Dewi", phone = "081398760022", note = "Avanza B 1920 XYZ")
            ),
            suppliers = listOf(
                EcoSupplierEntity(moduleCode = "BENGKEL", name = "CV Mitra Sparepart", phone = "081244551122", address = "Jl. Pungkur")
            ),
            consignments = listOf(
                EcoConsignmentEntity(moduleCode = "BENGKEL", ownerName = "Toko Variasi Jaya", productName = "Lampu LED Motor H6", initialQty = 10, soldQty = 3, costPrice = 35000, sellPrice = 55000)
            ),
            expenses = listOf(
                EcoExpenseEntity(moduleCode = "BENGKEL", category = "Operasional", description = "Sabun Cuci Tangan & Majun", amount = 35000, createdAt = now - 3 * hour)
            ),
            orders = emptyList(),
            employees = listOf(
                EcoEmployeeEntity(moduleCode = "BENGKEL", name = "Asep", role = "Mekanik Senior", phone = "081277112201", commissionPercent = 25, shiftActive = true),
                EcoEmployeeEntity(moduleCode = "BENGKEL", name = "Bambang", role = "Mekanik Mobil", phone = "081277112202", commissionPercent = 30, shiftActive = true)
            ),
            transactions = listOf(
                EcoTransactionEntity(moduleCode = "BENGKEL", receiptNo = "BK-2401", customerName = "Dimas Saputra", itemsSummary = "1x Oli MPX2, 1x Servis Ringan", itemCount = 2, paymentMethod = "Tunai", totalAmount = 107000, totalCost = 63000, paidAmount = 107000, createdAt = now - 2 * hour)
            )
        )

        seedModuleIfEmpty(
            dao = dao,
            module = "CELL",
            storeName = "Naysoft Cell Demo",
            address = "Jl. Cihampelas No. 55, Bandung",
            phone = "0812-3456-7805",
            categories = listOf("Pulsa & Data", "Aksesoris HP", "Voucher", "Jasa Servis"),
            products = listOf(
                EcoProductEntity(moduleCode = "CELL", name = "Kabel Data Type-C Fast", sku = "CL-01", categoryName = "Aksesoris HP", costPrice = 18000, sellPrice = 35000, stockQty = 12.0, minStock = 5.0, unit = "pcs"),
                EcoProductEntity(moduleCode = "CELL", name = "Tempered Glass All Type", sku = "CL-02", categoryName = "Aksesoris HP", costPrice = 9000, sellPrice = 25000, stockQty = 3.0, minStock = 8.0, unit = "pcs"),
                EcoProductEntity(moduleCode = "CELL", name = "Charger 20W PD", sku = "CL-03", categoryName = "Aksesoris HP", costPrice = 65000, sellPrice = 95000, stockQty = 7.0, minStock = 3.0, unit = "pcs"),
                EcoProductEntity(moduleCode = "CELL", name = "Voucher Data 10GB", sku = "CL-04", categoryName = "Voucher", costPrice = 28000, sellPrice = 32000, stockQty = 18.0, minStock = 5.0, unit = "pcs", expiryDateMillis = now + 18 * day),
                EcoProductEntity(moduleCode = "CELL", name = "Jasa Pasang LCD", sku = "CL-05", categoryName = "Jasa Servis", costPrice = 25000, sellPrice = 85000, stockQty = 999.0, trackStock = false, unit = "jasa")
            ),
            customers = listOf(
                EcoCustomerEntity(moduleCode = "CELL", name = "Pak RT Herman", phone = "081233221100", debtAmount = 52000),
                EcoCustomerEntity(moduleCode = "CELL", name = "Wulan Sari", phone = "085788776655", note = "Member poin aktif")
            ),
            suppliers = listOf(
                EcoSupplierEntity(moduleCode = "CELL", name = "Grosir Aksesoris Pusat", phone = "081233998811", address = "BEC Bandung")
            ),
            consignments = listOf(
                EcoConsignmentEntity(moduleCode = "CELL", ownerName = "Case Studio", productName = "Softcase Motif Premium", initialQty = 15, soldQty = 5, costPrice = 12000, sellPrice = 25000)
            ),
            expenses = listOf(
                EcoExpenseEntity(moduleCode = "CELL", category = "Operasional", description = "Kertas Struk Thermal 58mm", amount = 25000, createdAt = now - 3 * hour)
            ),
            orders = listOf(
                EcoOrderEntity(moduleCode = "CELL", orderNo = "CLPO-01", customerName = "Rama", customerPhone = "081212123344", itemsSummary = "Pesan Powerbank 20.000mAh", totalAmount = 215000, dpAmount = 50000, pickupDateMillis = now + 4 * hour)
            ),
            employees = listOf(
                EcoEmployeeEntity(moduleCode = "CELL", name = "Tari", role = "Frontliner Konter", phone = "081266112201", shiftActive = true)
            ),
            transactions = listOf(
                EcoTransactionEntity(moduleCode = "CELL", receiptNo = "CL-2401", customerName = "Wulan Sari", itemsSummary = "1x Kabel Data Type-C, 1x Tempered Glass", itemCount = 2, paymentMethod = "QRIS", totalAmount = 60000, totalCost = 27000, paidAmount = 60000, createdAt = now - 2 * hour)
            )
        )

        seedModuleIfEmpty(
            dao = dao,
            module = "CRAFT",
            storeName = "Naysoft Craft Demo",
            address = "Jl. Setiabudi No. 40, Bandung",
            phone = "0812-3456-7806",
            categories = listOf("Buket", "Hampers", "Kue & Cookies", "Add-On"),
            products = listOf(
                EcoProductEntity(moduleCode = "CRAFT", name = "Buket Mawar Romantis", sku = "CF-01", categoryName = "Buket", costPrice = 72000, sellPrice = 115000, stockQty = 5.0, minStock = 3.0, unit = "buket"),
                EcoProductEntity(moduleCode = "CRAFT", name = "Hampers Cookies Premium", sku = "CF-02", categoryName = "Hampers", costPrice = 101000, sellPrice = 165000, stockQty = 2.0, minStock = 4.0, unit = "box"),
                EcoProductEntity(moduleCode = "CRAFT", name = "Buket Snack Wisuda", sku = "CF-03", categoryName = "Buket", costPrice = 48000, sellPrice = 85000, stockQty = 8.0, minStock = 2.0, unit = "buket"),
                EcoProductEntity(moduleCode = "CRAFT", name = "Cookies Butter 250g", sku = "CF-04", categoryName = "Kue & Cookies", costPrice = 28000, sellPrice = 48000, stockQty = 6.0, minStock = 5.0, unit = "toples", expiryDateMillis = now + 10 * day),
                EcoProductEntity(moduleCode = "CRAFT", name = "Kartu Ucapan Custom", sku = "CF-05", categoryName = "Add-On", costPrice = 2500, sellPrice = 8000, stockQty = 40.0, minStock = 10.0, unit = "pcs")
            ),
            customers = listOf(
                EcoCustomerEntity(moduleCode = "CRAFT", name = "Arif Rahman", phone = "081255667788", note = "Buket wisuda"),
                EcoCustomerEntity(moduleCode = "CRAFT", name = "Maya Sari", phone = "081344559900", note = "Hampers kantor")
            ),
            suppliers = listOf(
                EcoSupplierEntity(moduleCode = "CRAFT", name = "Pasar Bunga Cihideung", phone = "081299118822", address = "Lembang")
            ),
            consignments = listOf(
                EcoConsignmentEntity(moduleCode = "CRAFT", ownerName = "Dapur Kue Rara", productName = "Brownies Panggang Mini", initialQty = 12, soldQty = 7, costPrice = 18000, sellPrice = 28000)
            ),
            expenses = listOf(
                EcoExpenseEntity(moduleCode = "CRAFT", category = "Packaging", description = "Lakban, Gunting & Kertas Tisu", amount = 42000, createdAt = now - 3 * hour)
            ),
            orders = listOf(
                EcoOrderEntity(moduleCode = "CRAFT", orderNo = "CFP-01", customerName = "Maya Sari", customerPhone = "081344559900", itemsSummary = "3x Hampers Cookies Premium", totalAmount = 495000, dpAmount = 250000, pickupDateMillis = now + 5 * hour)
            ),
            employees = listOf(
                EcoEmployeeEntity(moduleCode = "CRAFT", name = "Lia", role = "Florist & Perangkai", phone = "081244112201", commissionPercent = 15, shiftActive = true)
            ),
            transactions = listOf(
                EcoTransactionEntity(moduleCode = "CRAFT", receiptNo = "CF-2401", customerName = "Arif Rahman", itemsSummary = "1x Buket Mawar Romantis", itemCount = 1, paymentMethod = "Transfer", totalAmount = 115000, totalCost = 72000, paidAmount = 115000, createdAt = now - hour)
            )
        )

        seedModuleIfEmpty(
            dao = dao,
            module = "RENT",
            storeName = "Naysoft Rent Demo",
            address = "Jl. Tubagus Ismail No. 9, Bandung",
            phone = "0812-3456-7807",
            categories = listOf("Add-On", "Minuman & Snack", "Perlengkapan Sewa"),
            products = listOf(
                EcoProductEntity(moduleCode = "RENT", name = "Helm Fullface Cadangan", sku = "RN-01", categoryName = "Perlengkapan Sewa", costPrice = 20000, sellPrice = 35000, stockQty = 6.0, minStock = 3.0, unit = "pcs"),
                EcoProductEntity(moduleCode = "RENT", name = "Jas Hujan Ponco", sku = "RN-02", categoryName = "Add-On", costPrice = 15000, sellPrice = 25000, stockQty = 10.0, minStock = 4.0, unit = "pcs"),
                EcoProductEntity(moduleCode = "RENT", name = "Memory Card 64GB", sku = "RN-03", categoryName = "Perlengkapan Sewa", costPrice = 10000, sellPrice = 25000, stockQty = 3.0, minStock = 4.0, unit = "pcs"),
                EcoProductEntity(moduleCode = "RENT", name = "Kopi Kaleng Dingin", sku = "RN-04", categoryName = "Minuman & Snack", costPrice = 6000, sellPrice = 10000, stockQty = 18.0, minStock = 5.0, unit = "kaleng")
            ),
            customers = listOf(
                EcoCustomerEntity(moduleCode = "RENT", name = "Rendra Wijaya", phone = "081234567001", note = "Jaminan KTP"),
                EcoCustomerEntity(moduleCode = "RENT", name = "Vina Melinda", phone = "081398765002", note = "Sewa kamera rutin")
            ),
            suppliers = listOf(
                EcoSupplierEntity(moduleCode = "RENT", name = "Toko Outdoor Priangan", phone = "081233447788", address = "Jl. Sunda")
            ),
            consignments = emptyList(),
            expenses = listOf(
                EcoExpenseEntity(moduleCode = "RENT", category = "Perawatan Unit", description = "Cuci Motor & Semir Helm", amount = 55000, createdAt = now - 4 * hour)
            ),
            orders = listOf(
                EcoOrderEntity(moduleCode = "RENT", orderNo = "RNP-01", customerName = "Galih", customerPhone = "081255443322", itemsSummary = "Booking Tenda Eiger 4P (Weekend)", totalAmount = 170000, dpAmount = 50000, pickupDateMillis = now + 6 * hour)
            ),
            employees = listOf(
                EcoEmployeeEntity(moduleCode = "RENT", name = "Rizal", role = "Penjaga Rental", phone = "081255112201", shiftActive = true)
            ),
            transactions = listOf(
                EcoTransactionEntity(moduleCode = "RENT", receiptNo = "RN-2401", customerName = "Vina Melinda", itemsSummary = "1x Memory Card 64GB, 2x Kopi Kaleng", itemCount = 3, paymentMethod = "Tunai", totalAmount = 45000, totalCost = 22000, paidAmount = 45000, createdAt = now - 2 * hour)
            )
        )

        if (dao.countOnsiteSessions() == 0) {
            dao.insertOnsiteSessions(
                listOf(
                    EcoOnsiteSessionEntity(moduleCode = "RENT", stationName = "Room PS5 - 01", stationType = "PS", hourlyRate = 20000, guestName = "Bayu & Adi", startedAt = now - 48 * 60_000L, active = true),
                    EcoOnsiteSessionEntity(moduleCode = "RENT", stationName = "Room PS5 - 02", stationType = "PS", hourlyRate = 20000),
                    EcoOnsiteSessionEntity(moduleCode = "RENT", stationName = "Room Karaoke A", stationType = "Karaoke", hourlyRate = 45000, guestName = "Grup Siska", startedAt = now - 20 * 60_000L, active = true),
                    EcoOnsiteSessionEntity(moduleCode = "RENT", stationName = "Room Karaoke B", stationType = "Karaoke", hourlyRate = 45000)
                )
            )
        }

        // Standalone FnB Kitchen Raw Materials (strictly separate from Craft!)
        if (dao.countRawMaterials("FNB") == 0) {
            dao.insertRawMaterials(
                listOf(
                    EcoRawMaterialEntity(moduleCode = "FNB", name = "Beras Pulen", unit = "kg", stockQty = 18.0, minStock = 5.0, costPerUnit = 14500),
                    EcoRawMaterialEntity(moduleCode = "FNB", name = "Daging Ayam Fillet", unit = "kg", stockQty = 3.0, minStock = 5.0, costPerUnit = 38000),
                    EcoRawMaterialEntity(moduleCode = "FNB", name = "Minyak Goreng", unit = "liter", stockQty = 8.0, minStock = 4.0, costPerUnit = 17000),
                    EcoRawMaterialEntity(moduleCode = "FNB", name = "Biji Kopi Espresso", unit = "gram", stockQty = 450.0, minStock = 500.0, costPerUnit = 260),
                    EcoRawMaterialEntity(moduleCode = "FNB", name = "Gula Aren Cair", unit = "liter", stockQty = 2.5, minStock = 2.0, costPerUnit = 32000),
                    EcoRawMaterialEntity(moduleCode = "FNB", name = "Susu UHT Barista", unit = "liter", stockQty = 6.0, minStock = 4.0, costPerUnit = 19500)
                )
            )
        }

        // Standalone Cell Phone Repair Tickets (strictly separate from Bengkel!)
        if (dao.countCellRepairs() == 0) {
            dao.insertCellRepairs(
                listOf(
                    CellRepairEntity(
                        ticketNo = "SRV-101",
                        deviceBrand = "Samsung",
                        deviceModel = "Galaxy A54 5G",
                        imei = "356938035643809",
                        customerName = "Rendra Putra",
                        customerPhone = "081234561010",
                        issue = "Layar retak & touchscreen error",
                        partsUsed = "LCD OLED Ori + Lem B7000",
                        technician = "Andi",
                        laborCost = 100000,
                        partsCost = 480000,
                        status = CellRepairStatus.PROGRESS.name,
                        createdAt = now - 3 * hour
                    ),
                    CellRepairEntity(
                        ticketNo = "SRV-102",
                        deviceBrand = "iPhone",
                        deviceModel = "iPhone 11",
                        imei = "353912104857321",
                        customerName = "Sinta Bella",
                        customerPhone = "081398762020",
                        issue = "Baterai cepat habis (BH 68%)",
                        partsUsed = "Baterai High Capacity",
                        technician = "Deni",
                        laborCost = 75000,
                        partsCost = 225000,
                        status = CellRepairStatus.READY.name,
                        createdAt = now - day
                    ),
                    CellRepairEntity(
                        ticketNo = "SRV-103",
                        deviceBrand = "Xiaomi",
                        deviceModel = "Redmi Note 12",
                        imei = "864201053987112",
                        customerName = "Bapak Joko",
                        customerPhone = "085712343030",
                        issue = "Tidak bisa dicas (konektor longgar)",
                        partsUsed = "",
                        technician = "Andi",
                        laborCost = 60000,
                        partsCost = 45000,
                        status = CellRepairStatus.WAITING.name,
                        createdAt = now - 45 * 60_000L
                    )
                )
            )
        }
    }

    private suspend fun seedModuleIfEmpty(
        dao: EcosystemModuleDao,
        module: String,
        storeName: String,
        address: String,
        phone: String,
        categories: List<String>,
        products: List<EcoProductEntity>,
        customers: List<EcoCustomerEntity>,
        suppliers: List<EcoSupplierEntity>,
        consignments: List<EcoConsignmentEntity>,
        expenses: List<EcoExpenseEntity>,
        orders: List<EcoOrderEntity>,
        employees: List<EcoEmployeeEntity>,
        transactions: List<EcoTransactionEntity>
    ) {
        if (dao.getModuleSettings(module) == null) {
            dao.upsertModuleSettings(
                EcoModuleSettingsEntity(
                    moduleCode = module,
                    storeName = storeName,
                    address = address,
                    phone = phone
                )
            )
        }
        if (dao.countCategories(module) == 0 && categories.isNotEmpty()) {
            dao.insertCategories(categories.map { EcoCategoryEntity(moduleCode = module, name = it) })
        }
        if (dao.countProducts(module) == 0 && products.isNotEmpty()) {
            dao.insertProducts(products)
        }
        if (dao.countCustomers(module) == 0 && customers.isNotEmpty()) {
            dao.insertCustomers(customers)
        }
        if (dao.countSuppliers(module) == 0 && suppliers.isNotEmpty()) {
            dao.insertSuppliers(suppliers)
        }
        if (dao.countConsignments(module) == 0 && consignments.isNotEmpty()) {
            dao.insertConsignments(consignments)
        }
        if (dao.countExpenses(module) == 0 && expenses.isNotEmpty()) {
            dao.insertExpenses(expenses)
        }
        if (dao.countOrders(module) == 0 && orders.isNotEmpty()) {
            dao.insertOrders(orders)
        }
        if (dao.countEmployees(module) == 0 && employees.isNotEmpty()) {
            dao.insertEmployees(employees)
        }
        if (dao.countTransactions(module) == 0 && transactions.isNotEmpty()) {
            dao.insertTransactions(transactions)
        }
    }
}
