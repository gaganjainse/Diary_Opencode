package com.villageclinicledger

import android.app.Application
import com.villageclinicledger.data.local.VillageClinicLedgerDatabase

/** Custom Application class that initializes the Room database singleton
 * and exposes it app-wide. Uses a companion object pattern for global access
 * from non-Android classes (e.g., repositories) that need the application context. */
class VillageClinicLedgerApp : Application() {

    /** Lazily-initialized Room database instance, created once during onCreate. */
    lateinit var database: VillageClinicLedgerDatabase
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this
        // Initialize the Room database using the singleton pattern to avoid
        // repeated database instance creation across the app.
        database = VillageClinicLedgerDatabase.getDatabase(this)
    }

    companion object {
        /** Global reference to the Application instance, used by classes that
         * need a Context but aren't Android components themselves. */
        lateinit var instance: VillageClinicLedgerApp
            private set
    }
}
