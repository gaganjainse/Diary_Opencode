package com.villageclinicledger.data.models

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Ignore
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "patients")
data class Patient(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "name")
    val name: String,

    @ColumnInfo(name = "village_id")
    val villageId: Long,

    @ColumnInfo(name = "phone", defaultValue = "")
    val phone: String = "",

    @ColumnInfo(name = "current_balance", defaultValue = "0.0")
    val currentBalance: Double = 0.0,

    @ColumnInfo(name = "created_at", defaultValue = "CURRENT_TIMESTAMP")
    val createdAt: Date = Date(),

    @ColumnInfo(name = "updated_at", defaultValue = "CURRENT_TIMESTAMP")
    var updatedAt: Date = Date()
) {
    @Ignore
    var village: Village? = null

    @Ignore
    var aliases: List<Alias> = emptyList()

    @Ignore
    var transactions: List<Transaction> = emptyList()

    val displayName: String
        get() = name

    val formattedBalance: String
        get() = String.format("%.2f", currentBalance)
}
