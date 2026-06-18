package com.villageclinicledger

import android.app.Application
import com.villageclinicledger.data.local.VillageClinicLedgerDatabase

class VillageClinicLedgerApp : Application() {

    lateinit var database: VillageClinicLedgerDatabase
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this
        database = VillageClinicLedgerDatabase.getDatabase(this)
    }

    companion object {
        lateinit var instance: VillageClinicLedgerApp
            private set
    }
}
