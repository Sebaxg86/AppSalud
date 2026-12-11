package com.sebaxg86.appsalud.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "accounts", indices = [Index(value = ["email"], unique = true)])
data class LocalAccount(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val email: String,
    val salt: String,
    val passwordHash: String
)

data class AccountProfile(val id: Long, val name: String, val email: String)
