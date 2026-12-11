package com.sebaxg86.appsalud.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "health_records",
    foreignKeys = [
        ForeignKey(
            entity = LocalAccount::class,
            parentColumns = ["id"],
            childColumns = ["accountId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["accountId", "archived", "measuredAt"])]
)
data class HealthRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val accountId: Long,
    val systolic: Int,
    val diastolic: Int,
    val oxygen: Int,
    val glucose: Int,
    val measuredAt: Long,
    val archived: Boolean = false
)

data class HealthAverages(
    val count: Int = 0,
    val systolic: Double? = null,
    val diastolic: Double? = null,
    val oxygen: Double? = null,
    val glucose: Double? = null
)
