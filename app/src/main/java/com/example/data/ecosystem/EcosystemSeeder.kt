package com.example.data.ecosystem

object EcosystemSeeder {
    suspend fun ensureSeeded(dao: EcosystemDao) {
        val now = System.currentTimeMillis()
        val hourMs = 3_600_000L
        val dayMs = 86_400_000L

        if (dao.countTables() == 0) {
            dao.insertTables(
                listOf(
                    DiningTableEntity(name = "Meja 01", capacity = 2, area = "Indoor", status = TableStatus.OCCUPIED.name, guestName = "Rina", activeAmount = 68000, updatedAt = now - 25 * 60_000L),
                    DiningTableEntity(name = "Meja 02", capacity = 4, area = "Indoor", status = TableStatus.EMPTY.name),
                    DiningTableEntity(name = "Meja 03", capacity = 4, area = "Indoor", status = TableStatus.BILL_REQUESTED.name, guestName = "Pak Hendra", activeAmount = 142000, updatedAt = now - 45 * 60_000L),
                    DiningTableEntity(name = "Meja 04", capacity = 6, area = "Outdoor", status = TableStatus.OCCUPIED.name, guestName = "Grup Kampus", activeAmount = 215000, updatedAt = now - 15 * 60_000L),
                    DiningTableEntity(name = "Meja 05", capacity = 2, area = "Outdoor", status = TableStatus.EMPTY.name),
                    DiningTableEntity(name = "Meja 06", capacity = 8, area = "VIP", status = TableStatus.EMPTY.name)
                )
            )
            dao.insertKitchenOrders(
                listOf(
                    KitchenOrderEntity(orderNumber = "KDS-101", tableName = "Meja 01", itemsSummary = "2x Nasi Goreng Spesial, 2x Es Teh Manis", note = "1 tidak pedas", totalAmount = 68000, status = KitchenStatus.COOKING.name, createdAt = now - 12 * 60_000L),
                    KitchenOrderEntity(orderNumber = "KDS-102", tableName = "Meja 04", itemsSummary = "3x Ayam Bakar Madu, 2x Kopi Susu, 1x Kentang Goreng", note = "Sambal pisah", totalAmount = 215000, status = KitchenStatus.QUEUED.name, createdAt = now - 5 * 60_000L),
                    KitchenOrderEntity(orderNumber = "KDS-103", tableName = "Meja 03", itemsSummary = "2x Mie Kuah Tek-Tek, 2x Jus Alpukat", note = "", totalAmount = 142000, status = KitchenStatus.READY.name, createdAt = now - 22 * 60_000L)
                )
            )
        }

        if (dao.countWorkshopOrders() == 0) {
            dao.insertWorkshopOrders(
                listOf(
                    WorkshopOrderEntity(woNumber = "WO-2401", plateNumber = "D 4821 ABC", vehicleName = "Honda Vario 160", customerName = "Dimas Saputra", customerPhone = "081234560011", complaint = "Servis rutin & ganti oli mesin", spareparts = "Oli MPX2 800ml, Busi NGK", mechanicName = "Asep", laborCost = 45000, partsCost = 95000, status = WoStatus.PROGRESS.name, createdAt = now - 2 * hourMs),
                    WorkshopOrderEntity(woNumber = "WO-2402", plateNumber = "B 1920 XYZ", vehicleName = "Toyota Avanza 2021", customerName = "Ibu Dewi", customerPhone = "081398760022", complaint = "Kampas rem depan bunyi & cek aki", spareparts = "Kampas Rem Depan Ori", mechanicName = "Bambang", laborCost = 120000, partsCost = 340000, status = WoStatus.WAITING.name, createdAt = now - 35 * 60_000L),
                    WorkshopOrderEntity(woNumber = "WO-2403", plateNumber = "D 4821 ABC", vehicleName = "Honda Vario 160", customerName = "Dimas Saputra", customerPhone = "081234560011", complaint = "Ganti V-Belt & roller CVT", spareparts = "Paket CVT Honda Ori", mechanicName = "Asep", laborCost = 65000, partsCost = 210000, status = WoStatus.PAID.name, createdAt = now - 14 * dayMs)
                )
            )
        }

        if (dao.countLaundryOrders() == 0) {
            dao.insertLaundryOrders(
                listOf(
                    LaundryOrderEntity(ticketNo = "LND-091", customerName = "Salsa Amelia", customerPhone = "085711223301", serviceMode = "KILOAN", itemDescription = "Cuci Lipat Wangi Lavender", quantity = 4.5, pricePerUnit = 7000, totalAmount = 31500, isPaid = true, status = LaundryStatus.WASHING.name, dueAt = now + dayMs, createdAt = now - 3 * hourMs),
                    LaundryOrderEntity(ticketNo = "LND-092", customerName = "Riko Pratama", customerPhone = "081299887702", serviceMode = "SATUAN", itemDescription = "Jas Formal + Kemeja Batik", quantity = 2.0, pricePerUnit = 25000, totalAmount = 50000, isPaid = false, status = LaundryStatus.READY.name, dueAt = now + 2 * hourMs, createdAt = now - dayMs),
                    LaundryOrderEntity(ticketNo = "LND-093", customerName = "Bunda Nani", customerPhone = "082133445503", serviceMode = "KILOAN", itemDescription = "Cuci Setrika Express 6 Jam", quantity = 3.0, pricePerUnit = 12000, totalAmount = 36000, isPaid = true, status = LaundryStatus.QUEUE.name, dueAt = now + 6 * hourMs, createdAt = now - 40 * 60_000L)
                )
            )
        }

        if (dao.countCareStaff() == 0) {
            val ids = dao.insertCareStaff(
                listOf(
                    CareStaffEntity(name = "Raka", specialty = "Fade & Beard Trim", commissionPercent = 40, shiftActive = true),
                    CareStaffEntity(name = "Nadia", specialty = "Hair Coloring & Creambath", commissionPercent = 35, shiftActive = true),
                    CareStaffEntity(name = "Dina", specialty = "Facial & Skincare", commissionPercent = 30, shiftActive = false)
                )
            )
            dao.insertCareBookings(
                listOf(
                    CareBookingEntity(customerName = "Fajar", customerPhone = "081200998877", serviceName = "Gentleman Haircut + Wash", staffId = ids[0], staffName = "Raka", commissionPercent = 40, price = 45000, commissionAmount = 18000, status = "DONE", createdAt = now - 2 * hourMs),
                    CareBookingEntity(customerName = "Tasya", customerPhone = "081355667788", serviceName = "Creambath Spa + Blow", staffId = ids[1], staffName = "Nadia", commissionPercent = 35, price = 120000, commissionAmount = 42000, status = "IN_SERVICE", createdAt = now - 30 * 60_000L),
                    CareBookingEntity(customerName = "Kevin", customerPhone = "085611223399", serviceName = "Skin Fade + Pomade", staffId = ids[0], staffName = "Raka", commissionPercent = 40, price = 50000, commissionAmount = 20000, status = "WAITING", createdAt = now - 10 * 60_000L)
                )
            )
        }

        if (dao.countCellWallets() == 0) {
            val walletIds = dao.insertCellWallets(
                listOf(
                    CellWalletEntity(name = "Tunai Laci Loket", type = "CASH", balance = 4250000),
                    CellWalletEntity(name = "Saldo BRILink / Bank", type = "BANK", balance = 8500000),
                    CellWalletEntity(name = "Server Pulsa & PPOB", type = "PULSA", balance = 2150000),
                    CellWalletEntity(name = "Saldo E-Wallet", type = "EWALLET", balance = 1400000)
                )
            )
            dao.insertCellMembers(
                listOf(
                    CellMemberEntity(name = "Pak RT Herman", phone = "081233221100", points = 45, debtBalance = 52000),
                    CellMemberEntity(name = "Wulan Sari", phone = "085788776655", points = 120, debtBalance = 0)
                )
            )
            dao.insertCellTransactions(
                listOf(
                    CellTransactionEntity(txType = "BRILINK_TRANSFER", provider = "BRI ke BCA", targetNumber = "8810928374", walletId = walletIds[1], walletName = "Saldo BRILink / Bank", costAmount = 500000, sellAmount = 500000, adminFee = 10000, customerName = "Wulan Sari", pointsEarned = 5, createdAt = now - hourMs),
                    CellTransactionEntity(txType = "PULSA", provider = "Telkomsel 50k", targetNumber = "081233221100", walletId = walletIds[2], walletName = "Server Pulsa & PPOB", costAmount = 49200, sellAmount = 52000, adminFee = 0, customerName = "Pak RT Herman", isDebt = true, pointsEarned = 2, createdAt = now - 3 * hourMs)
                )
            )
        }

        if (dao.countCraftMaterials() == 0) {
            val matIds = dao.insertCraftMaterials(
                listOf(
                    CraftMaterialEntity(name = "Mawar Semi-Impor", unit = "tangkai", stockQty = 40.0, minStock = 10.0, costPerUnit = 6500),
                    CraftMaterialEntity(name = "Kertas Wrapping Cellophane", unit = "lembar", stockQty = 25.0, minStock = 6.0, costPerUnit = 3500),
                    CraftMaterialEntity(name = "Pita Satin 2cm", unit = "meter", stockQty = 18.0, minStock = 5.0, costPerUnit = 2000),
                    CraftMaterialEntity(name = "Box Hampers Hardcover", unit = "pcs", stockQty = 8.0, minStock = 4.0, costPerUnit = 18000),
                    CraftMaterialEntity(name = "Cookies Butter 250g", unit = "toples", stockQty = 14.0, minStock = 5.0, costPerUnit = 28000)
                )
            )
            val r1MatCost = 5 * 6500L + 3 * 3500L + 2 * 2000L
            val r1Id = dao.insertCraftRecipe(
                CraftRecipeEntity(
                    productName = "Buket Mawar Romantis",
                    category = "Buket",
                    sellPrice = 115000,
                    packagingCost = 5000,
                    laborCost = 20000,
                    materialCostTotal = r1MatCost,
                    hppTotal = r1MatCost + 25000
                )
            )
            dao.insertCraftIngredients(
                listOf(
                    CraftRecipeIngredientEntity(recipeId = r1Id, materialId = matIds[0], materialName = "Mawar Semi-Impor", qtyNeeded = 5.0, unit = "tangkai", unitCost = 6500),
                    CraftRecipeIngredientEntity(recipeId = r1Id, materialId = matIds[1], materialName = "Kertas Wrapping Cellophane", qtyNeeded = 3.0, unit = "lembar", unitCost = 3500),
                    CraftRecipeIngredientEntity(recipeId = r1Id, materialId = matIds[2], materialName = "Pita Satin 2cm", qtyNeeded = 2.0, unit = "meter", unitCost = 2000)
                )
            )
            val r2MatCost = 18000L + 2 * 28000L + 2 * 2000L
            val r2Id = dao.insertCraftRecipe(
                CraftRecipeEntity(
                    productName = "Hampers Cookies Premium",
                    category = "Hampers",
                    sellPrice = 165000,
                    packagingCost = 8000,
                    laborCost = 15000,
                    materialCostTotal = r2MatCost,
                    hppTotal = r2MatCost + 23000
                )
            )
            dao.insertCraftIngredients(
                listOf(
                    CraftRecipeIngredientEntity(recipeId = r2Id, materialId = matIds[3], materialName = "Box Hampers Hardcover", qtyNeeded = 1.0, unit = "pcs", unitCost = 18000),
                    CraftRecipeIngredientEntity(recipeId = r2Id, materialId = matIds[4], materialName = "Cookies Butter 250g", qtyNeeded = 2.0, unit = "toples", unitCost = 28000),
                    CraftRecipeIngredientEntity(recipeId = r2Id, materialId = matIds[2], materialName = "Pita Satin 2cm", qtyNeeded = 2.0, unit = "meter", unitCost = 2000)
                )
            )
            dao.insertCraftOrders(
                listOf(
                    CraftOrderEntity(orderNo = "CRF-041", recipeId = r1Id, productName = "Buket Mawar Romantis", customerName = "Arif", quantity = 1, totalPrice = 115000, totalHpp = 72000, status = "READY", createdAt = now - 2 * hourMs)
                )
            )
        }

        if (dao.countRentUnits() == 0) {
            val uIds = dao.insertRentUnits(
                listOf(
                    RentUnitEntity(code = "MTR-01", name = "Honda PCX 160 Hitam", category = "Motor", dailyRate = 120000, lateFeePerDay = 60000, defaultDeposit = 150000, status = "RENTED"),
                    RentUnitEntity(code = "MTR-02", name = "Yamaha NMAX Turbo", category = "Motor", dailyRate = 135000, lateFeePerDay = 70000, defaultDeposit = 150000, status = "AVAILABLE"),
                    RentUnitEntity(code = "CAM-01", name = "Sony Alpha A6400 + Kit", category = "Kamera", dailyRate = 150000, lateFeePerDay = 75000, defaultDeposit = 300000, status = "RENTED"),
                    RentUnitEntity(code = "CMP-01", name = "Paket Tenda Eiger 4P", category = "Camping", dailyRate = 85000, lateFeePerDay = 40000, defaultDeposit = 100000, status = "AVAILABLE"),
                    RentUnitEntity(code = "PS5-01", name = "PlayStation 5 + 2 Stik", category = "PS", dailyRate = 140000, lateFeePerDay = 70000, defaultDeposit = 250000, status = "AVAILABLE"),
                    RentUnitEntity(code = "KRK-01", name = "Speaker Karaoke Wireless Set", category = "Karaoke", dailyRate = 110000, lateFeePerDay = 55000, defaultDeposit = 150000, status = "AVAILABLE")
                )
            )
            dao.insertRentBookings(
                listOf(
                    RentBookingEntity(unitId = uIds[0], unitName = "Honda PCX 160 Hitam", unitCategory = "Motor", renterName = "Rendra", renterPhone = "081234567001", idCardType = "KTP", days = 2, startAt = now - 3 * dayMs, dueAt = now - dayMs, rentalFee = 240000, depositAmount = 150000, status = "ACTIVE"),
                    RentBookingEntity(unitId = uIds[2], unitName = "Sony Alpha A6400 + Kit", unitCategory = "Kamera", renterName = "Vina", renterPhone = "081398765002", idCardType = "SIM", days = 1, startAt = now - 6 * hourMs, dueAt = now + 18 * hourMs, rentalFee = 150000, depositAmount = 300000, status = "ACTIVE")
                )
            )
        }
    }
}
