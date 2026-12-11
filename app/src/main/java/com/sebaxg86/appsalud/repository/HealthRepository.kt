package com.sebaxg86.appsalud.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import com.sebaxg86.appsalud.data.startOfDayMillis
import com.sebaxg86.appsalud.model.HealthRecord
import com.sebaxg86.appsalud.room.HealthDatabaseDao
import com.sebaxg86.appsalud.state.HealthState
import com.sebaxg86.appsalud.state.RecordFilter
import java.time.ZoneId
import javax.inject.Inject
import kotlinx.coroutines.flow.combine

class HealthRepository @Inject constructor(private val dao: HealthDatabaseDao) {
    fun observeHealth(accountId: Long) =
        combine(dao.observeAverages(accountId), dao.observeRecent(accountId)) { averages, recent ->
            HealthState(averages, recent.asReversed())
        }

    fun pageRecords(accountId: Long, filter: RecordFilter) = Pager(
        PagingConfig(pageSize = 20, initialLoadSize = 20, enablePlaceholders = false)
    ) {
        val zone = ZoneId.systemDefault()
        dao.page(
            accountId = accountId,
            archived = filter.archived,
            from = filter.date?.startOfDayMillis(zone) ?: Long.MIN_VALUE,
            until = filter.date?.plusDays(1)?.startOfDayMillis(zone) ?: Long.MAX_VALUE,
            oldestFirst = filter.oldestFirst
        )
    }.flow

    suspend fun save(record: HealthRecord) {
        if (record.id == 0L) {
            dao.insert(record)
        } else {
            check(dao.update(
                record.id, record.accountId, record.systolic, record.diastolic,
                record.oxygen, record.glucose, record.measuredAt
            ) == 1)
        }
    }

    suspend fun setArchived(accountId: Long, id: Long, archived: Boolean) {
        check(dao.setArchived(accountId, id, archived) == 1)
    }
}
