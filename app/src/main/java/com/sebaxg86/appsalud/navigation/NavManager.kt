package com.sebaxg86.appsalud.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.sebaxg86.appsalud.components.BottomBar
import com.sebaxg86.appsalud.components.TopBar
import com.sebaxg86.appsalud.model.AccountProfile
import com.sebaxg86.appsalud.onBoardViews.MainOnBoarding
import com.sebaxg86.appsalud.state.HealthState
import com.sebaxg86.appsalud.state.SessionState
import com.sebaxg86.appsalud.ui.theme.Background
import com.sebaxg86.appsalud.ui.theme.Muted
import com.sebaxg86.appsalud.viewModel.HealthViewModel
import com.sebaxg86.appsalud.viewModel.SessionViewModel
import com.sebaxg86.appsalud.views.AccountView
import com.sebaxg86.appsalud.views.HomeView
import com.sebaxg86.appsalud.views.RecordFormView
import com.sebaxg86.appsalud.views.RecordsView
import com.sebaxg86.appsalud.views.SplashView
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest

private const val HOME = "home"
private const val RECORDS = "records"

private enum class GuestPage { TUTORIAL, REGISTER, SIGN_IN }

@Composable
fun NavManager(sessionVM: SessionViewModel, healthVM: HealthViewModel) {
    val session by sessionVM.session.collectAsStateWithLifecycle()

    when (val current = session) {
        SessionState.Loading -> Box(Modifier.fillMaxSize())
        SessionState.Unavailable -> SessionUnavailable(sessionVM::retry)
        is SessionState.Guest -> GuestNavigation(current.hasAccount, sessionVM)
        is SessionState.SignedIn -> key(current.profile.id) {
            var splashShown by rememberSaveable { mutableStateOf(false) }

            if (splashShown) {
                MainNavigation(current.profile, sessionVM, healthVM)
            } else {
                SplashView()
                LaunchedEffect(Unit) {
                    delay(1250)
                    splashShown = true
                }
            }
        }
    }
}

@Composable
private fun GuestNavigation(hasAccount: Boolean, sessionVM: SessionViewModel) {
    var page by rememberSaveable { mutableStateOf(if (hasAccount) GuestPage.SIGN_IN else GuestPage.TUTORIAL) }
    val form by sessionVM.form.collectAsStateWithLifecycle()

    fun goTo(destination: GuestPage) {
        sessionVM.clearError()
        page = destination
    }

    BackHandler(enabled = page != GuestPage.TUTORIAL) {
        if (!form.busy) goTo(GuestPage.TUTORIAL)
    }

    if (page == GuestPage.TUTORIAL) {
        MainOnBoarding(hasAccount, { goTo(GuestPage.REGISTER) }, { goTo(GuestPage.SIGN_IN) })
    } else {
        AccountView(
            registering = page == GuestPage.REGISTER,
            hasAccount = hasAccount,
            state = form,
            onBack = { goTo(GuestPage.TUTORIAL) },
            onSwitch = { goTo(if (page == GuestPage.REGISTER) GuestPage.SIGN_IN else GuestPage.TUTORIAL) },
            onSubmit = { name, email, password ->
                if (page == GuestPage.REGISTER) sessionVM.register(name, email, password)
                else sessionVM.signIn(email, password)
            }
        )
    }
}

@Composable
private fun MainNavigation(profile: AccountProfile, sessionVM: SessionViewModel, healthVM: HealthViewModel) {
    val controller = rememberNavController()
    val entry by controller.currentBackStackEntryAsState()
    val accountForm by sessionVM.form.collectAsStateWithLifecycle()
    val recordForm by healthVM.form.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var showAccount by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(profile.id) {
        healthVM.events.collectLatest { event ->
            if (event.accountId != profile.id) return@collectLatest
            val result = snackbar.showSnackbar(
                event.message,
                actionLabel = event.archivedRecord?.let { "Deshacer" },
                withDismissAction = event.archivedRecord != null,
                duration = if (event.archivedRecord == null) SnackbarDuration.Short else SnackbarDuration.Long
            )
            val archivedRecord = event.archivedRecord
            if (result == SnackbarResult.ActionPerformed && archivedRecord != null) {
                healthVM.setArchived(archivedRecord, false)
            }
        }
    }

    Scaffold(
        containerColor = Background,
        topBar = {
            TopBar(profile.name) {
                sessionVM.clearError()
                showAccount = true
            }
        },
        bottomBar = {
            BottomBar(
                homeSelected = entry?.destination?.route != RECORDS,
                onHome = { controller.openTab(HOME) },
                onRecords = { controller.openTab(RECORDS) },
                onAdd = { healthVM.openForm() }
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        NavHost(
            navController = controller,
            startDestination = HOME,
            modifier = Modifier.padding(padding),
            enterTransition = {
                val towardHistory = targetState.destination.route == RECORDS
                slideInHorizontally(tween(280)) { if (towardHistory) it / 7 else -it / 7 } + fadeIn(tween(240))
            },
            exitTransition = {
                val towardHistory = targetState.destination.route == RECORDS
                slideOutHorizontally(tween(240)) { if (towardHistory) -it / 7 else it / 7 } + fadeOut(tween(200))
            }
        ) {
            composable(HOME) {
                val data = remember(profile.id) { healthVM.observeHealth(profile.id) }
                val state by data.collectAsStateWithLifecycle(HealthState())
                HomeView(profile.name, state)
            }

            composable(RECORDS) {
                val filter by healthVM.filter.collectAsStateWithLifecycle()
                RecordsView(profile.id, filter, healthVM)
            }
        }
    }

    recordForm?.let { form ->
        RecordFormView(form, healthVM::changeField, healthVM::changeDate, healthVM::saveRecord, healthVM::closeForm)
    }

    if (showAccount) {
        AlertDialog(
            onDismissRequest = { if (!accountForm.busy) showAccount = false },
            title = { Text("Mi cuenta") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(profile.name, style = MaterialTheme.typography.titleMedium)
                    Text(profile.email, color = Muted)
                    accountForm.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !accountForm.busy,
                    onClick = {
                        healthVM.resetScreen()
                        sessionVM.signOut()
                    }
                ) {
                    Text(if (accountForm.busy) "Cerrando sesión…" else "Cerrar sesión")
                }
            },
            dismissButton = {
                TextButton(enabled = !accountForm.busy, onClick = { showAccount = false }) { Text("Volver") }
            }
        )
    }
}

@Composable
private fun SessionUnavailable(onRetry: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("No se pudo abrir la sesión local.")
        TextButton(onClick = onRetry) { Text("Reintentar") }
    }
}

private fun NavHostController.openTab(route: String) {
    if (currentDestination?.route == route) return

    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
