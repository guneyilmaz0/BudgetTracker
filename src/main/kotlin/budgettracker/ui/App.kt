package budgettracker.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import budgettracker.ui.screens.AuthScreen
import budgettracker.ui.screens.MainScreen

@Composable
fun App(state: AppState) {
    Surface(Modifier.fillMaxSize()) {
        val user = state.user
        if (user == null) AuthScreen(state) else MainScreen(state, user)
    }
}
