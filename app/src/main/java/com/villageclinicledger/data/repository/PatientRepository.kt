package com.villageclinicledger.data.repository

import android.content.Context
import androidx.lifecycle.LiveData
import com.villageclinicledger.data.local.VillageClinicLedgerDatabase
import java.util.Date
import com.villageclinicledger.data.models.Alias
import com.villageclinicledger.data.models.Patient
import com.villageclinicledger.data.models.Transaction
import com.villageclinicledger.data.models.Village

/**
 * Central repository that coordinates data access across all four DAOs
 * (Patient, Village, Alias, Transaction). ViewModels and UI controllers
 * interact with this repository rather than with DAOs directly.
 *
 * Key responsibility: when a transaction is inserted, the repository
 * automatically recalculates and updates the patient's denormalized
 * balance field so that balance queries remain fast.
 */
class PatientRepository(private val context: Context) {

    private val database: VillageClinicLedgerDatabase by lazy {
        VillageClinicLedgerDatabase.getDatabase(context)
    }
    private val patientDao by lazy { database.patientDao() }
    private val villageDao by lazy { database.villageDao() }
    private val aliasDao by lazy { database.aliasDao() }
    private val transactionDao by lazy { database.transactionDao() }

    suspend fun insertPatient(patient: Patient): Long {
        return patientDao.insertPatient(patient)
    }

    suspend fun updatePatient(patient: Patient) {
        patientDao.updatePatient(patient)
    }

    suspend fun deletePatient(patient: Patient) {
        patientDao.deletePatient(patient)
    }

    fun getPatientById(patientId: Long): LiveData<Patient?> {
        return patientDao.getPatientById(patientId)
    }

    fun getAllPatients(): LiveData<List<Patient>> {
        return patientDao.getAllPatients()
    }

    /** Wraps the search term with SQL LIKE wildcards before delegating to the DAO */
    fun searchPatients(searchQuery: String): LiveData<List<Patient>> {
        return patientDao.searchPatients("%$searchQuery%")
    }

    fun getPatientsByVillage(villageId: Long): LiveData<List<Patient>> {
        return patientDao.getPatientsByVillage(villageId)
    }

    fun getRecentPatients(limit: Int = 15): LiveData<List<Patient>> {
        return patientDao.getRecentPatients(limit)
    }

    suspend fun insertVillage(village: Village): Long {
        return villageDao.insertVillage(village)
    }

    suspend fun updateVillage(village: Village) {
        villageDao.updateVillage(village)
    }

    suspend fun deleteVillage(village: Village) {
        villageDao.deleteVillage(village)
    }

    fun getAllVillages(): LiveData<List<Village>> {
        return villageDao.getAllVillages()
    }

    /** Wraps the search term with SQL LIKE wildcards before delegating to the DAO */
    fun searchVillages(searchQuery: String): LiveData<List<Village>> {
        return villageDao.searchVillages("%$searchQuery%")
    }

    fun getVillageById(villageId: Long): LiveData<Village?> {
        return villageDao.getVillageById(villageId)
    }

    suspend fun insertAlias(alias: Alias): Long {
        return aliasDao.insertAlias(alias)
    }

    suspend fun updateAlias(alias: Alias) {
        aliasDao.updateAlias(alias)
    }

    suspend fun deleteAlias(alias: Alias) {
        aliasDao.deleteAlias(alias)
    }

    fun getAliasesByPatient(patientId: Long): LiveData<List<Alias>> {
        return aliasDao.getAliasesByPatient(patientId)
    }

    suspend fun deleteAliasesByPatient(patientId: Long) {
        aliasDao.deleteAliasesByPatient(patientId)
    }

    /**
     * Recomputes the patient's balance from all their transactions and
     * updates the denormalized current_balance field on the patient record.
     * Called automatically after every transaction insert.
     */
    suspend fun recalculateBalance(patientId: Long) {
        val balance = transactionDao.getPatientBalance(patientId) ?: 0.0
        patientDao.setPatientBalance(patientId, balance)
    }

    /**
     * Inserts a transaction and immediately recalculates the patient's
     * balance to keep the denormalized field in sync.
     */
    suspend fun insertTransaction(transaction: Transaction): Long {
        val transactionId = transactionDao.insertTransaction(transaction)
        recalculateBalance(transaction.patientId)
        return transactionId
    }

    fun getTransactionsByPatient(patientId: Long): LiveData<List<Transaction>> {
        return transactionDao.getTransactionsByPatient(patientId)
    }

    suspend fun getTransactionById(transactionId: Long): Transaction? {
        return transactionDao.getTransactionById(transactionId)
    }

    fun getTransactionsByType(patientId: Long, type: String): LiveData<List<Transaction>> {
        return transactionDao.getTransactionsByType(patientId, type)
    }

    fun getRecentTransactions(patientId: Long, limit: Int): LiveData<List<Transaction>> {
        return transactionDao.getRecentTransactions(patientId, limit)
    }

    suspend fun getPatientBalance(patientId: Long): Double {
        return transactionDao.getPatientBalance(patientId) ?: 0.0
    }

    fun getTopPatientsByBalance(limit: Int = 10): LiveData<List<Patient>> {
        return patientDao.getTopPatientsByBalance(limit)
    }

    /** Total medicine costs since a given date, for summary reports */
    suspend fun getTotalMedicineSince(since: Date): Double {
        return transactionDao.getTotalMedicineSince(since)
    }

    /** Total payments received since a given date, for summary reports */
    suspend fun getTotalPaymentsSince(since: Date): Double {
        return transactionDao.getTotalPaymentsSince(since)
    }
}
