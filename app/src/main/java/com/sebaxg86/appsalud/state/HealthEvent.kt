package com.sebaxg86.appsalud.state

import com.sebaxg86.appsalud.model.HealthRecord

data class HealthEvent(
    val accountId: Long,
    val message: String,
    val archivedRecord: HealthRecord? = null
)
