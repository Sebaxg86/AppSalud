package com.sebaxg86.appsalud.state

import com.sebaxg86.appsalud.model.HealthAverages
import com.sebaxg86.appsalud.model.HealthRecord
import java.time.LocalDate

data class HealthState(
    val averages: HealthAverages = HealthAverages(),
    val recent: List<HealthRecord> = emptyList()
)

data class RecordFilter(
    val oldestFirst: Boolean = false,
    val date: LocalDate? = null,
    val archived: Boolean = false
)
