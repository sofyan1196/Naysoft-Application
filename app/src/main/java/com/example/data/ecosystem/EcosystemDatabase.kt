package com.example.data.ecosystem

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        // Existing vertical entities
        DiningTableEntity::class,
        KitchenOrderEntity::class,
        WorkshopOrderEntity::class,
        LaundryOrderEntity::class,
        CareStaffEntity::class,
        CareBookingEntity::class,
        CellWalletEntity::class,
        CellMemberEntity::class,
        CellTransactionEntity::class,
        CraftMaterialEntity::class,
        CraftRecipeEntity::class,
        CraftRecipeIngredientEntity::class,
        CraftOrderEntity::class,
        RentUnitEntity::class,
        RentBookingEntity::class,
        // Module-isolated shared POS entities (v2)
        EcoCategoryEntity::class,
        EcoProductEntity::class,
        EcoCustomerEntity::class,
        EcoSupplierEntity::class,
        EcoPurchaseEntity::class,
        EcoConsignmentEntity::class,
        EcoPriceNoteEntity::class,
        EcoExpenseEntity::class,
        EcoOrderEntity::class,
        EcoEmployeeEntity::class,
        EcoTransactionEntity::class,
        EcoModuleSettingsEntity::class,
        EcoOnsiteSessionEntity::class,
        EcoRawMaterialEntity::class,
        CellRepairEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class EcosystemDatabase : RoomDatabase() {
    abstract fun dao(): EcosystemDao
    abstract fun moduleDao(): EcosystemModuleDao

    companion object {
        @Volatile
        private var INSTANCE: EcosystemDatabase? = null

        fun getInstance(context: Context): EcosystemDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    EcosystemDatabase::class.java,
                    "naysoft_ecosystem.db"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
