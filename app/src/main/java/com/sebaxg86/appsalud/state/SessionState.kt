package com.sebaxg86.appsalud.state

import com.sebaxg86.appsalud.model.AccountProfile

sealed interface SessionState {
    data object Loading : SessionState
    data class Guest(val hasAccount: Boolean) : SessionState
    data class SignedIn(val profile: AccountProfile) : SessionState
    data object Unavailable : SessionState
}

data class AccountFormState(val busy: Boolean = false, val error: String? = null)
