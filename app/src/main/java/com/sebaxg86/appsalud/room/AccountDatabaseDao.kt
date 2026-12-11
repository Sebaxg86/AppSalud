package com.sebaxg86.appsalud.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.sebaxg86.appsalud.model.AccountProfile
import com.sebaxg86.appsalud.model.LocalAccount
import kotlinx.coroutines.flow.Flow

@Dao
interface AccountDatabaseDao {
    @Query("SELECT COUNT(*) FROM accounts")
    fun count(): Flow<Int>

    @Query("SELECT id, name, email FROM accounts WHERE id = :id")
    fun observeProfile(id: Long): Flow<AccountProfile?>

    @Query("SELECT * FROM accounts WHERE email = :email")
    suspend fun findByEmail(email: String): LocalAccount?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(account: LocalAccount): Long
}
