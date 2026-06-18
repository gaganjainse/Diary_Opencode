package com.villageclinicledger.data.local

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.villageclinicledger.data.models.Alias
import com.villageclinicledger.data.models.Patient
import com.villageclinicledger.data.models.Transaction
import com.villageclinicledger.data.models.Village

@Dao
interface PatientDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPatient(patient: Patient): Long

    @Update
    suspend fun updatePatient(patient: Patient)

    @Delete
    suspend fun deletePatient(patient: Patient)

    @Query("SELECT * FROM patients WHERE id = :patientId")
    fun getPatientById(patientId: Long): LiveData<Patient?>

    @Query("SELECT * FROM patients ORDER BY name ASC")
    fun getAllPatients(): LiveData<List<Patient>>

    @Query("SELECT * FROM patients ORDER BY name ASC")
    suspend fun getAllPatientsSync(): List<Patient>

    @Query("SELECT DISTINCT p.* FROM patients p LEFT JOIN aliases a ON p.id = a.patient_id WHERE p.name LIKE :searchQuery OR p.phone LIKE :searchQuery OR p.village_id IN (SELECT id FROM villages WHERE name LIKE :searchQuery) OR a.alias LIKE :searchQuery ORDER BY p.name ASC")
    fun searchPatients(searchQuery: String): LiveData<List<Patient>>

    @Query("SELECT * FROM patients WHERE village_id = :villageId ORDER BY name ASC")
    fun getPatientsByVillage(villageId: Long): LiveData<List<Patient>>

    @Query("UPDATE patients SET current_balance = current_balance + :amount WHERE id = :patientId")
    suspend fun updatePatientBalance(patientId: Long, amount: Double)

    @Query("UPDATE patients SET current_balance = :balance WHERE id = :patientId")
    suspend fun setPatientBalance(patientId: Long, balance: Double)
}
