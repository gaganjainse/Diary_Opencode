package com.villageclinicledger.data.repository

import android.content.Context
import android.util.Log
import androidx.lifecycle.LiveData
import com.villageclinicledger.data.local.VillageClinicLedgerDatabase
import com.villageclinicledger.data.models.Alias
import com.villageclinicledger.data.models.Patient
import com.villageclinicledger.data.models.Transaction
import com.villageclinicledger.data.models.Village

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

    fun searchPatients(searchQuery: String): LiveData<List<Patient>> {
        return patientDao.searchPatients("%$searchQuery%")
    }

    fun getPatientsByVillage(villageId: Long): LiveData<List<Patient>> {
        return patientDao.getPatientsByVillage(villageId)
    }

    suspend fun updatePatientBalance(patientId: Long, amount: Double) {
        patientDao.updatePatientBalance(patientId, amount)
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

    suspend fun recalculateBalance(patientId: Long) {
        val balance = transactionDao.getPatientBalance(patientId) ?: 0.0
        patientDao.setPatientBalance(patientId, balance)
    }

    suspend fun insertTransaction(transaction: Transaction): Long {
        val transactionId = transactionDao.insertTransaction(transaction)
        recalculateBalance(transaction.patientId)
        return transactionId
    }

    suspend fun updateTransaction(transaction: Transaction) {
        transactionDao.updateTransaction(transaction)
    }

    suspend fun deleteTransaction(transaction: Transaction) {
        transactionDao.deleteTransaction(transaction)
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

    suspend fun deleteTransactionsByPatient(patientId: Long) {
        transactionDao.deleteTransactionsByPatient(patientId)
    }

    suspend fun getPatientBalance(patientId: Long): Double {
        return transactionDao.getPatientBalance(patientId) ?: 0.0
    }
}
