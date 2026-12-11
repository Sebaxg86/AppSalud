package com.sebaxg86.appsalud.room

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.sebaxg86.appsalud.model.HealthAverages
import com.sebaxg86.appsalud.model.HealthRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface HealthDatabaseDao {
    // El ID desempata registros con la misma fecha y hora.
    @Query("""
        SELECT * FROM health_records
        WHERE accountId = :accountId AND archived = :archived
            AND measuredAt >= :from AND measuredAt < :until
        ORDER BY
            CASE WHEN :oldestFirst THEN measuredAt END ASC,
            CASE WHEN :oldestFirst THEN id END ASC,
            measuredAt DESC, id DESC
    """)
    fun page(
        accountId: Long,
        archived: Boolean,
        from: Long,
        until: Long,
        oldestFirst: Boolean
    ): PagingSource<Int, HealthRecord>

    @Query("""
        SELECT COUNT(*) AS count, AVG(systolic) AS systolic, AVG(diastolic) AS diastolic,
            AVG(oxygen) AS oxygen, AVG(glucose) AS glucose
        FROM health_records
        WHERE accountId = :accountId AND archived = 0
    """)
    fun observeAverages(accountId: Long): Flow<HealthAverages>

    @Query("""
        SELECT * FROM health_records WHERE accountId = :accountId AND archived = 0
        ORDER BY measuredAt DESC, id DESC LIMIT 7
    """)
    fun observeRecent(accountId: Long): Flow<List<HealthRecord>>

    @Insert
    suspend fun insert(record: HealthRecord)

    @Query("""
        UPDATE health_records
        SET systolic = :systolic, diastolic = :diastolic, oxygen = :oxygen,
            glucose = :glucose, measuredAt = :measuredAt
        WHERE id = :id AND accountId = :accountId AND archived = 0
    """)
    suspend fun update(
        id: Long,
        accountId: Long,
        systolic: Int,
        diastolic: Int,
        oxygen: Int,
        glucose: Int,
        measuredAt: Long
    ): Int

    @Query("UPDATE health_records SET archived = :archived WHERE id = :id AND accountId = :accountId")
    suspend fun setArchived(accountId: Long, id: Long, archived: Boolean): Int
}
