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

/**
 * The Room database for the Village Clinic Ledger application.
 * Contains four entities: Patient, Village, Alias, and Transaction.
 * Uses [DateConverter] to persist java.util.Date as Long timestamps.
 *
 * The singleton pattern (via [getDatabase]) ensures only one database
 * instance exists per application process. Foreign keys are enabled
 * on open via PRAGMA to enforce referential integrity.
 */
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
@TypeConverters(DateConverter::class)
abstract class VillageClinicLedgerDatabase : RoomDatabase() {

    abstract fun patientDao(): PatientDao

    abstract fun villageDao(): VillageDao

    abstract fun aliasDao(): AliasDao

    abstract fun transactionDao(): TransactionDao

    companion object {
        @Volatile
        private var INSTANCE: VillageClinicLedgerDatabase? = null

        /**
         * Returns the singleton database instance, creating it if needed.
         * Uses double-checked locking for thread safety.
         * [allowMainThreadQueries] is enabled for simplicity in this single-user app.
         * Foreign keys are enabled via PRAGMA on open because Room does not
         * enable them by default.
         */
        fun getDatabase(context: Context): VillageClinicLedgerDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    VillageClinicLedgerDatabase::class.java,
                    "village_clinic_ledger.db"
                )
                    .allowMainThreadQueries()
                    .addCallback(object : RoomDatabase.Callback() {
                        override fun onOpen(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                            super.onOpen(db)
                            db.execSQL("PRAGMA foreign_keys = ON")
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
