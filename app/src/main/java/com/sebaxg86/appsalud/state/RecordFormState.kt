package com.sebaxg86.appsalud.state

import com.sebaxg86.appsalud.model.HealthRecord

enum class RecordField { SYSTOLIC, DIASTOLIC, OXYGEN, GLUCOSE }

data class RecordFormState(
    val id: Long = 0,
    val systolic: String = "",
    val diastolic: String = "",
    val oxygen: String = "",
    val glucose: String = "",
    val measuredAt: Long = System.currentTimeMillis(),
    val error: String? = null,
    val saving: Boolean = false
) {
    fun validationError(): String? {
        val upper = systolic.toIntOrNull()
        val lower = diastolic.toIntOrNull()
        val saturation = oxygen.toIntOrNull()
        val sugar = glucose.toIntOrNull()

        return when {
            upper == null || lower == null || saturation == null || sugar == null ->
                "Completa las cuatro casillas con números enteros."
            upper <= lower || lower <= 0 ->
                "La presión sistólica debe ser mayor que la diastólica y ambas deben ser positivas."
            saturation !in 0..100 -> "El oxígeno debe estar entre 0 y 100 %."
            sugar <= 0 -> "La glucosa debe ser mayor que cero."
            else -> null
        }
    }

    fun toRecord(accountId: Long) = HealthRecord(
        id = id,
        accountId = accountId,
        systolic = systolic.toInt(),
        diastolic = diastolic.toInt(),
        oxygen = oxygen.toInt(),
        glucose = glucose.toInt(),
        measuredAt = measuredAt
    )
}
