/**
 * Service for handling data backup and restore operations in the background.
 *
 * This service is a stub/placeholder — it is declared in the manifest and wired
 * into the architecture so that backup logic (e.g. exporting patient records,
 * village data, and transactions to JSON files on device storage) can be
 * executed off the main thread without blocking the UI.
 *
 * Architectural decisions:
 * - Extends [android.app.Service] instead of [androidx.lifecycle.LifecycleService]
 *   to keep the dependency footprint minimal until actual backup work is implemented.
 * - Returns [START_NOT_STICKY] so the system will not re-create the service after
 *   it is killed; backup tasks should be re-scheduled by the caller.
 */
package com.villageclinicledger.service

import android.app.Service
import android.content.Intent
import android.os.IBinder

class BackupService : Service() {

    override fun onBind(intent: Intent): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_NOT_STICKY
    }
}
