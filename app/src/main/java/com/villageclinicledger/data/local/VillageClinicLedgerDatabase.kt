package com.villageclinicledger.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.villageclinicledger.data.models.Alias
import com.villageclinicledger.data.models.Patient
import com.villageclinicledger.data.models.Transaction
import com.villageclinicledger.data.models.Village
import com.villageclinicledger.data.converters.DateConverter
import com.villageclinicledger.data.converters.DoubleConverter

@Database(
    entities = [
        Patient::class,
        Village::class,
        Alias::class,
        Transaction::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(
    DateConverter::class,
    DoubleConverter::class
)
abstract class VillageClinicLedgerDatabase : RoomDatabase() {

    abstract fun patientDao(): PatientDao

    abstract fun villageDao(): VillageDao

    abstract fun aliasDao(): AliasDao

    abstract fun transactionDao(): TransactionDao

    companion object {
        @Volatile
        private var INSTANCE: VillageClinicLedgerDatabase? = null

        fun getDatabase(context: Context): VillageClinicLedgerDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    VillageClinicLedgerDatabase::class.java,
                    "village_clinic_ledger.db"
                )
                    .allowMainThreadQueries()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
