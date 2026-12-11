package com.sebaxg86.appsalud.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.sebaxg86.appsalud.components.BrandName
import com.sebaxg86.appsalud.components.MainTitle
import com.sebaxg86.appsalud.components.PaperCard
import com.sebaxg86.appsalud.components.PrimaryButton
import com.sebaxg86.appsalud.state.AccountFormState
import com.sebaxg86.appsalud.ui.theme.Blue
import com.sebaxg86.appsalud.ui.theme.Muted

@Composable
fun AccountView(
    registering: Boolean,
    hasAccount: Boolean,
    state: AccountFormState,
    onBack: () -> Unit,
    onSwitch: () -> Unit,
    onSubmit: (String, String, String) -> Unit
) {
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var visible by remember { mutableStateOf(false) }
    val submit = { if (!state.busy) onSubmit(name, email, password) }

    Column(
        Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).imePadding()
            .verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, enabled = !state.busy) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Volver al tutorial")
            }
            BrandName()
        }

        MainTitle(
            if (registering) "Crea tu cuenta" else "Inicia sesión",
            if (registering) "Configura tu perfil para guardar tus mediciones."
            else "Entra para consultar tus mediciones."
        )

        PaperCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (registering) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it.take(60) },
                        modifier = Modifier.fillMaxWidth().semantics { contentType = ContentType.PersonFullName },
                        label = { Text("Nombre") },
                        singleLine = true,
                        enabled = !state.busy,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                    )
                }

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it.take(254) },
                    modifier = Modifier.fillMaxWidth().semantics { contentType = ContentType.EmailAddress },
                    label = { Text("Correo electrónico") },
                    singleLine = true,
                    enabled = !state.busy,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next)
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it.take(128) },
                    modifier = Modifier.fillMaxWidth().semantics {
                        contentType = if (registering) ContentType.NewPassword else ContentType.Password
                    },
                    label = { Text("Contraseña") },
                    supportingText = if (registering) ({ Text("Al menos 8 caracteres") }) else null,
                    singleLine = true,
                    enabled = !state.busy,
                    visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { visible = !visible }) {
                            Icon(
                                if (visible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                if (visible) "Ocultar contraseña" else "Mostrar contraseña"
                            )
                        }
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { submit() })
                )

                state.error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }

                PrimaryButton(
                    title = when {
                        state.busy -> "Un momento…"
                        registering -> "Crear cuenta e ingresar"
                        else -> "Ingresar"
                    },
                    enabled = !state.busy,
                    onClick = submit
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Outlined.Lock, null, Modifier.size(17.dp), tint = Blue)
            Text("Tu cuenta y tus registros se guardan en este dispositivo.", style = MaterialTheme.typography.bodySmall, color = Muted)
        }

        if (!registering || hasAccount) {
            TextButton(onClick = onSwitch, enabled = !state.busy) {
                Text(if (registering) "Ya tengo cuenta" else "Crear otra cuenta")
            }
        }
    }
}
