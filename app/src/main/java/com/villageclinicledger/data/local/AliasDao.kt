package com.villageclinicledger.data.local

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.villageclinicledger.data.models.Alias

@Dao
interface AliasDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlias(alias: Alias): Long

    @Update
    suspend fun updateAlias(alias: Alias)

    @Delete
    suspend fun deleteAlias(alias: Alias)

    @Query("SELECT * FROM aliases ORDER BY alias ASC")
    fun getAllAliases(): LiveData<List<Alias>>

    @Query("SELECT * FROM aliases ORDER BY alias ASC")
    suspend fun getAllAliasesSync(): List<Alias>

    @Query("SELECT * FROM aliases WHERE patient_id = :patientId ORDER BY alias ASC")
    fun getAliasesByPatient(patientId: Long): LiveData<List<Alias>>

    @Query("SELECT * FROM aliases WHERE alias LIKE :searchQuery ORDER BY alias ASC")
    fun searchAliases(searchQuery: String): LiveData<List<Alias>>

    @Query("DELETE FROM aliases WHERE patient_id = :patientId")
    suspend fun deleteAliasesByPatient(patientId: Long)
}
