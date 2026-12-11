package com.sebaxg86.appsalud.viewModel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sebaxg86.appsalud.data.StoreSession
import com.sebaxg86.appsalud.repository.AccountRepository
import com.sebaxg86.appsalud.state.AccountFormState
import com.sebaxg86.appsalud.state.SessionState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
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
class SessionViewModel @Inject constructor(
    private val repository: AccountRepository,
    private val store: StoreSession
) : ViewModel() {
    private val reload = MutableStateFlow(0)
    private val _form = MutableStateFlow(AccountFormState())
    val form = _form.asStateFlow()

    val session = reload.flatMapLatest {
        val profile = store.accountId.flatMapLatest { id ->
            if (id == null) flowOf(null) else repository.observeProfile(id)
        }

        combine(profile, repository.accountCount) { account, count ->
            if (account == null) SessionState.Guest(count > 0) else SessionState.SignedIn(account)
        }.catch { emit(SessionState.Unavailable) }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, SessionState.Loading)

    fun register(name: String, email: String, password: String) {
        val error = when {
            name.trim().length !in 2..60 -> "Escribe un nombre de 2 a 60 caracteres."
            !validEmail(email) -> "Escribe un correo válido."
            password.length !in 8..128 -> "Usa una contraseña de 8 a 128 caracteres."
            else -> null
        }

        if (error != null) {
            _form.value = AccountFormState(error = error)
            return
        }

        submit {
            val id = repository.register(name, email, password)
            if (id == null) "Ya existe una cuenta con este correo." else {
                store.save(id)
                null
            }
        }
    }

    fun signIn(email: String, password: String) {
        if (!validEmail(email) || password.length !in 8..128) {
            _form.value = AccountFormState(error = "Revisa el correo y la contraseña.")
            return
        }

        submit {
            val id = repository.authenticate(email, password)
            if (id == null) "El correo o la contraseña no coinciden." else {
                store.save(id)
                null
            }
        }
    }

    fun signOut() = submit {
        store.clear()
        null
    }

    fun clearError() {
        _form.update { it.copy(error = null) }
    }

    fun retry() {
        reload.update { it + 1 }
    }

    private fun validEmail(email: String): Boolean =
        email.trim().length <= 254 && Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()

    private fun submit(action: suspend () -> String?) {
        if (_form.value.busy) return

        _form.value = AccountFormState(busy = true)
        viewModelScope.launch {
            _form.value = try {
                AccountFormState(error = action())
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                AccountFormState(error = "No se pudo completar la operación. Inténtalo de nuevo.")
            }
        }
    }
}
