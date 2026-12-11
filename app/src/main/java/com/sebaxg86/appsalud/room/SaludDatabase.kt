package com.sebaxg86.appsalud.room

import androidx.room.Database
import androidx.room.RoomDatabase
import com.sebaxg86.appsalud.model.HealthRecord
import com.sebaxg86.appsalud.model.LocalAccount

@Database(entities = [LocalAccount::class, HealthRecord::class], version = 1)
abstract class SaludDatabase : RoomDatabase() {
    abstract fun accountDao(): AccountDatabaseDao

    abstract fun healthDao(): HealthDatabaseDao
}
