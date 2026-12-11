package com.sebaxg86.appsalud.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.sebaxg86.appsalud.data.StoreSession
import com.sebaxg86.appsalud.data.withLocalDate
import com.sebaxg86.appsalud.model.HealthRecord
import com.sebaxg86.appsalud.repository.HealthRepository
import com.sebaxg86.appsalud.state.HealthEvent
import com.sebaxg86.appsalud.state.HealthState
import com.sebaxg86.appsalud.state.RecordField
import com.sebaxg86.appsalud.state.RecordFilter
import com.sebaxg86.appsalud.state.RecordFormState
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HealthViewModel @Inject constructor(
    private val repository: HealthRepository,
    store: StoreSession
) : ViewModel() {
    private val accountId = store.accountId
        .catch { emit(null) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val _filter = MutableStateFlow(RecordFilter())
    val filter = _filter.asStateFlow()

    private val _form = MutableStateFlow<RecordFormState?>(null)
    val form = _form.asStateFlow()

    private val _events = MutableSharedFlow<HealthEvent>(extraBufferCapacity = 1)
    val events = _events.asSharedFlow()

    val records = combine(accountId, filter, ::Pair).flatMapLatest { (id, filter) ->
        if (id == null) flowOf(PagingData.empty()) else repository.pageRecords(id, filter)
    }.cachedIn(viewModelScope)

    fun observeHealth(id: Long) = repository.observeHealth(id)
        .catch { emit(HealthState()) }

    fun toggleOrder() = _filter.update { it.copy(oldestFirst = !it.oldestFirst) }

    fun filterDate(date: LocalDate?) = _filter.update { it.copy(date = date) }

    fun showArchived(archived: Boolean) = _filter.update { it.copy(archived = archived) }

    fun resetScreen() {
        _filter.value = RecordFilter()
        _form.value = null
    }

    fun openForm(record: HealthRecord? = null) {
        if (accountId.value == null) return

        _form.value = if (record == null) RecordFormState() else RecordFormState(
            id = record.id,
            systolic = record.systolic.toString(),
            diastolic = record.diastolic.toString(),
            oxygen = record.oxygen.toString(),
            glucose = record.glucose.toString(),
            measuredAt = record.measuredAt
        )
    }

    fun closeForm() {
        if (_form.value?.saving != true) _form.value = null
    }

    fun changeField(field: RecordField, input: String) {
        val value = input.filter { it in '0'..'9' }.take(if (field == RecordField.GLUCOSE) 4 else 3)

        updateForm { state ->
            when (field) {
                RecordField.SYSTOLIC -> state.copy(systolic = value)
                RecordField.DIASTOLIC -> state.copy(diastolic = value)
                RecordField.OXYGEN -> state.copy(oxygen = value)
                RecordField.GLUCOSE -> state.copy(glucose = value)
            }
        }
    }

    fun changeDate(date: LocalDate) = updateForm {
        it.copy(measuredAt = it.measuredAt.withLocalDate(date))
    }

    fun saveRecord() {
        val id = accountId.value ?: return
        val draft = _form.value?.takeUnless { it.saving } ?: return
        val error = draft.validationError()
        if (error != null) {
            _form.value = draft.copy(error = error)
            return
        }

        _form.value = draft.copy(saving = true, error = null)
        viewModelScope.launch {
            try {
                repository.save(draft.toRecord(id))
                _form.value = null
                _events.emit(HealthEvent(id, if (draft.id == 0L) "Registro guardado" else "Cambios guardados"))
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                _form.value = draft.copy(error = "No se pudo guardar el registro. Inténtalo de nuevo.")
            }
        }
    }

    fun setArchived(record: HealthRecord, archived: Boolean) {
        val id = accountId.value?.takeIf { it == record.accountId } ?: return

        viewModelScope.launch {
            val event = try {
                repository.setArchived(id, record.id, archived)
                if (archived) HealthEvent(id, "Registro archivado", record)
                else HealthEvent(id, "Registro restaurado")
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                HealthEvent(id, "No se pudo actualizar el registro.")
            }

            _events.emit(event)
        }
    }

    private fun updateForm(change: (RecordFormState) -> RecordFormState) {
        _form.update { state ->
            if (state == null || state.saving) state else change(state).copy(error = null)
        }
    }
}
