package com.sebaxg86.appsalud

import androidx.paging.PagingSource
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.sebaxg86.appsalud.model.HealthRecord
import com.sebaxg86.appsalud.repository.AccountRepository
import com.sebaxg86.appsalud.repository.HealthRepository
import com.sebaxg86.appsalud.room.SaludDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LocalStorageTest {
    private lateinit var database: SaludDatabase
    private lateinit var accounts: AccountRepository
    private lateinit var health: HealthRepository

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        database = Room.inMemoryDatabaseBuilder(context, SaludDatabase::class.java).build()
        accounts = AccountRepository(database.accountDao())
        health = HealthRepository(database.healthDao())
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun localAccountUsesNormalizedEmailAndHashedCredentials() = runBlocking {
        val password = "Prueba-1234"
        val id = checkNotNull(accounts.register("Ana", " ANA@example.com ", password))

        assertEquals(id, accounts.authenticate("ana@example.com", password))
        assertNull(accounts.authenticate("ana@example.com", "otra-clave"))
        assertNull(accounts.register("Ana", "ana@example.com", password))

        val saved = checkNotNull(database.accountDao().findByEmail("ana@example.com"))
        assertNotEquals(password, saved.passwordHash)
        assertTrue(saved.salt.isNotBlank())
        assertEquals("Ana", accounts.observeProfile(id).first()?.name)
    }

    @Test
    fun pagesSortFilterAndIsolateRecordsByAccount() = runBlocking {
        val owner = checkNotNull(accounts.register("Ana", "ana@example.com", "Prueba-1234"))
        val other = checkNotNull(accounts.register("Luis", "luis@example.com", "Prueba-1234"))

        for (time in 1L..24L) health.save(record(owner, time))
        health.save(record(other, 25L))

        val recent = database.healthDao().page(owner, false, 0, 100, false)
        val first = recent.load(PagingSource.LoadParams.Refresh(null, 20, false)).asPage()
        assertEquals((24L downTo 5L).toList(), first.data.map { it.measuredAt })
        val second = recent.load(PagingSource.LoadParams.Append(checkNotNull(first.nextKey), 20, false)).asPage()
        assertEquals(listOf(4L, 3L, 2L, 1L), second.data.map { it.measuredAt })

        val range = database.healthDao().page(owner, false, 4, 7, true)
        val filtered = range.load(PagingSource.LoadParams.Refresh(null, 20, false)).asPage()
        assertEquals(listOf(4L, 5L, 6L), filtered.data.map { it.measuredAt })
    }

    @Test
    fun editArchiveAndRestoreUpdateDashboard() = runBlocking {
        val owner = checkNotNull(accounts.register("Ana", "ana@example.com", "Prueba-1234"))
        health.save(record(owner, 1L))
        health.save(record(owner, 2L).copy(oxygen = 92))

        val state = health.observeHealth(owner).first()
        assertEquals(95.0, checkNotNull(state.averages.oxygen), 0.001)
        val edited = state.recent.last().copy(oxygen = 96)
        health.save(edited)
        assertEquals(97.0, checkNotNull(health.observeHealth(owner).first().averages.oxygen), 0.001)

        health.setArchived(owner, edited.id, true)
        assertEquals(1, health.observeHealth(owner).first().averages.count)
        val archive = database.healthDao().page(owner, true, 0, 100, false)
        assertEquals(edited.id, archive.load(PagingSource.LoadParams.Refresh(null, 20, false)).asPage().data.single().id)

        health.setArchived(owner, edited.id, false)
        assertEquals(2, health.observeHealth(owner).first().averages.count)
    }

    private fun record(accountId: Long, time: Long) = HealthRecord(
        accountId = accountId,
        systolic = 118,
        diastolic = 76,
        oxygen = 98,
        glucose = 91,
        measuredAt = time
    )

    private fun PagingSource.LoadResult<Int, HealthRecord>.asPage(): PagingSource.LoadResult.Page<Int, HealthRecord> =
        this as PagingSource.LoadResult.Page<Int, HealthRecord>
}
