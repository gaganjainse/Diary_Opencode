package com.villageclinicledger.data.local

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.villageclinicledger.data.models.Transaction

@Dao
interface TransactionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: Transaction): Long

    @Update
    suspend fun updateTransaction(transaction: Transaction)

    @Delete
    suspend fun deleteTransaction(transaction: Transaction)

    @Query("SELECT * FROM transactions ORDER BY created_at DESC")
    fun getAllTransactions(): LiveData<List<Transaction>>

    @Query("SELECT * FROM transactions ORDER BY created_at DESC")
    suspend fun getAllTransactionsSync(): List<Transaction>

    @Query("SELECT * FROM transactions WHERE patient_id = :patientId ORDER BY created_at DESC")
    fun getTransactionsByPatient(patientId: Long): LiveData<List<Transaction>>

    @Query("SELECT * FROM transactions WHERE id = :transactionId")
    suspend fun getTransactionById(transactionId: Long): Transaction?

    @Query("SELECT * FROM transactions WHERE type = :type AND patient_id = :patientId ORDER BY created_at DESC")
    fun getTransactionsByType(patientId: Long, type: String): LiveData<List<Transaction>>

    @Query("SELECT * FROM transactions WHERE patient_id = :patientId ORDER BY created_at DESC LIMIT :limit")
    fun getRecentTransactions(patientId: Long, limit: Int): LiveData<List<Transaction>>

    @Query("DELETE FROM transactions WHERE patient_id = :patientId")
    suspend fun deleteTransactionsByPatient(patientId: Long)

    @Query("SELECT SUM(CASE WHEN type = 'medicine' OR type = 'adjustment' THEN amount ELSE -amount END) FROM transactions WHERE patient_id = :patientId")
    suspend fun getPatientBalance(patientId: Long): Double?
}
