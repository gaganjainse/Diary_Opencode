package com.villageclinicledger.data.local

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.villageclinicledger.data.models.Village

@Dao
interface VillageDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVillage(village: Village): Long

    @Update
    suspend fun updateVillage(village: Village)

    @Delete
    suspend fun deleteVillage(village: Village)

    @Query("SELECT * FROM villages ORDER BY name ASC")
    fun getAllVillages(): LiveData<List<Village>>

    @Query("SELECT * FROM villages ORDER BY name ASC")
    suspend fun getAllVillagesSync(): List<Village>

    @Query("SELECT * FROM villages WHERE id = :villageId")
    fun getVillageById(villageId: Long): LiveData<Village?>

    @Query("SELECT * FROM villages WHERE name LIKE :searchQuery ORDER BY name ASC")
    fun searchVillages(searchQuery: String): LiveData<List<Village>>
}
