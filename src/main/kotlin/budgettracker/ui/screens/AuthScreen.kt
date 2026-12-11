package budgettracker.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import budgettracker.ui.AppState
import budgettracker.ui.components.ErrorText
import budgettracker.ui.components.FormField
import budgettracker.ui.components.IncomeGreen
import budgettracker.ui.components.LanguageSelector

@Composable
fun AuthScreen(state: AppState) {
    val strings = state.strings
    var registering by remember { mutableStateOf(false) }
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var info by remember { mutableStateOf<String?>(null) }

    Box(Modifier.fillMaxSize()) {
        Box(Modifier.align(Alignment.TopEnd).padding(16.dp)) {
            LanguageSelector(state.language, state::changeLanguage)
        }
        Card(Modifier.align(Alignment.Center).width(400.dp)) {
            Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(strings.appName, style = MaterialTheme.typography.headlineMedium)
                Text(if (registering) strings.register else strings.login, style = MaterialTheme.typography.titleMedium)

                if (registering) {
                    FormField(strings.username, username, Modifier.fillMaxWidth()) { username = it }
                }
                FormField(strings.email, email, Modifier.fillMaxWidth()) { email = it }
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text(strings.password) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                )

                ErrorText(error)
                info?.let { Text(it, color = IncomeGreen) }

                Button(
                    onClick = {
                        error = null
                        info = null
                        if (registering) {
                            val ok = state.attempt({ error = it }) { state.users.register(username, email, password) }
                            if (ok) {
                                registering = false
                                password = ""
                                info = strings.registerSuccess
                            }
                        } else {
                            state.attempt({ error = it }) { state.login(email, password) }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(if (registering) strings.register else strings.login)
                }
                TextButton(
                    onClick = {
                        registering = !registering
                        error = null
                        info = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(if (registering) strings.haveAccount else strings.noAccount)
                }
            }
        }
    }
}
