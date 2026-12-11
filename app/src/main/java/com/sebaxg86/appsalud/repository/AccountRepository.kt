package com.sebaxg86.appsalud.repository

import com.sebaxg86.appsalud.data.PasswordHasher
import com.sebaxg86.appsalud.model.LocalAccount
import com.sebaxg86.appsalud.room.AccountDatabaseDao
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AccountRepository @Inject constructor(private val dao: AccountDatabaseDao) {
    val accountCount = dao.count()

    fun observeProfile(id: Long) = dao.observeProfile(id)

    suspend fun register(name: String, email: String, password: String): Long? {
        val account = withContext(Dispatchers.Default) {
            val salt = PasswordHasher.newSalt()
            LocalAccount(
                name = name.trim(),
                email = normalizedEmail(email),
                salt = salt,
                passwordHash = PasswordHasher.hash(password, salt)
            )
        }

        return dao.insert(account).takeIf { it != -1L }
    }

    suspend fun authenticate(email: String, password: String): Long? {
        val account = dao.findByEmail(normalizedEmail(email)) ?: return null
        val matches = withContext(Dispatchers.Default) {
            PasswordHasher.matches(password, account.salt, account.passwordHash)
        }

        return account.id.takeIf { matches }
    }

    private fun normalizedEmail(email: String): String = email.trim().lowercase(Locale.ROOT)
}
