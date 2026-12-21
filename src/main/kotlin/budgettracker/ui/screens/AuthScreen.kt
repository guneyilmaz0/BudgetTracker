package budgettracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import budgettracker.i18n.Strings
import budgettracker.ui.AppState
import budgettracker.ui.components.*

@Composable
fun WelcomeLayout(
    strings: Strings,
    controls: @Composable () -> Unit = {},
    content: @Composable ColumnScope.() -> Unit,
) {
    BoxWithConstraints(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface).padding(18.dp)) {
        val wide = maxWidth >= 810.dp && maxHeight >= 450.dp
        val large = maxWidth >= 1040.dp
        val compact = maxWidth < 420.dp
        Row(Modifier.fillMaxSize()) {
            if (wide) {
                Column(
                    Modifier.weight(1f).fillMaxHeight().clip(MaterialTheme.shapes.extraLarge).background(blueGradient)
                        .padding(if (large) 40.dp else 26.dp),
                ) {
                    Brand(strings.appName, inverted = true)
                    WelcomeArt(Modifier.weight(1f).fillMaxWidth())
                    Text(
                        strings.introduction, color = Color.White,
                        style = if (large) MaterialTheme.typography.displayMedium else MaterialTheme.typography.headlineLarge,
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        strings.introductionBody, color = Color(0xFFE0ECFF),
                        style = MaterialTheme.typography.bodyLarge, modifier = Modifier.widthIn(max = 345.dp),
                    )
                }
            }
            Column(Modifier.weight(1.1f).fillMaxHeight().padding(horizontal = 14.dp)) {
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (!wide) Brand(strings.appName, compact = compact)
                    Spacer(Modifier.weight(1f))
                    ThemeSwitch(strings)
                    controls()
                }
                Box(
                    Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        Modifier.widthIn(max = 380.dp).fillMaxWidth().padding(bottom = 34.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp),
                        content = content,
                    )
                }
            }
        }
    }
}

@Composable
fun AuthScreen(state: AppState) {
    val strings = state.strings
    var registering by remember { mutableStateOf(false) }
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var reveal by remember { mutableStateOf(false) }
    var error by remember(state.language) { mutableStateOf<String?>(null) }
    var registered by remember { mutableStateOf(false) }

    fun submit() {
        error = null
        registered = false
        if (registering) {
            if (state.attempt({ error = it }) { state.users.register(username, email, password) }) {
                registering = false
                password = ""
                reveal = false
                registered = true
            }
        } else {
            state.attempt({ error = it }) { state.login(email, password) }
        }
    }

    WelcomeLayout(strings, controls = { LanguageSelector(state.language, state::changeLanguage) }) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 8.dp)) {
            Text(
                if (registering) strings.createAccount else strings.welcomeBack,
                style = MaterialTheme.typography.headlineLarge,
            )
            Text(
                if (registering) strings.registerHint else strings.signInHint,
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (registering) {
            FormField(strings.username, username, icon = Glyph.User) { username = it }
        }
        FormField(strings.email, email, placeholder = strings.emailHint, icon = Glyph.Mail) { email = it }
        FormField(
            strings.password, password, icon = Glyph.Lock, hidden = !reveal, onSubmit = ::submit,
            placeholder = if (registering) strings.passwordHint else "••••••••",
            trailing = {
                IconAction(
                    if (reveal) Glyph.EyeOff else Glyph.Eye,
                    if (reveal) strings.hidePassword else strings.showPassword,
                ) { reveal = !reveal }
            },
        ) { password = it }
        ErrorText(error)
        if (registered) Text(strings.registerSuccess, color = MaterialTheme.colorScheme.secondary)
        ActionButton(
            if (registering) strings.register else strings.login,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp), onClick = ::submit,
        )
        Row(Modifier.align(Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically) {
            Text(
                if (registering) strings.haveAccount else strings.noAccount,
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Link(if (registering) strings.login else strings.register) {
                registering = !registering
                reveal = false
                error = null
                registered = false
            }
        }
    }
}
