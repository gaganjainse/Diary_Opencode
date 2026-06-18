package com.villageclinicledger.data.models

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Ignore
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.Date

@Entity(
    tableName = "transactions",
    foreignKeys = [
        ForeignKey(
            entity = Patient::class,
            parentColumns = ["id"],
            childColumns = ["patient_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("patient_id")]
)
data class Transaction(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "patient_id")
    val patientId: Long,

    @ColumnInfo(name = "type")
    val type: String,

    @ColumnInfo(name = "amount")
    val amount: Double,

    @ColumnInfo(name = "notes", defaultValue = "")
    val notes: String = "",

    @ColumnInfo(name = "created_at", defaultValue = "CURRENT_TIMESTAMP")
    val createdAt: Date = Date(),

    @ColumnInfo(name = "updated_at", defaultValue = "CURRENT_TIMESTAMP")
    var updatedAt: Date = Date()
) {
    @Ignore
    var patient: Patient? = null

    val typeDisplayName: String
        get() = when (type) {
            "medicine" -> "Medicine"
            "payment" -> "Payment"
            "adjustment" -> "Adjustment"
            else -> type
        }

    val formattedAmount: String
        get() = String.format("%.2f", amount)

    val typeColor: Int
        get() = when (type) {
            "medicine" -> android.graphics.Color.parseColor("#FFCDD2")
            "payment" -> android.graphics.Color.parseColor("#C8E6C9")
            "adjustment" -> android.graphics.Color.parseColor("#BBDEFB")
            else -> android.graphics.Color.parseColor("#EEEEEE")
        }

    val isDebit: Boolean
        get() = type == "medicine" || type == "adjustment"

    val isCredit: Boolean
        get() = type == "payment"
}
