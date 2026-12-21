package budgettracker

import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import budgettracker.i18n.Strings
import budgettracker.model.Language
import budgettracker.ui.App
import budgettracker.ui.AppLauncher
import budgettracker.ui.LaunchStatus
import budgettracker.ui.screens.DataErrorScreen
import budgettracker.ui.theme.BudgetTrackerTheme

fun main(): Unit = application {
    val launcher = remember { AppLauncher().also { it.start() } }
    val strings = Strings.of(launcher.appState?.language ?: Language.TR)
    val quit = {
        launcher.close()
        exitApplication()
    }

    Window(
        onCloseRequest = quit,
        title = "Budget Tracker",
        state = rememberWindowState(width = 1200.dp, height = 760.dp),
    ) {
        BudgetTrackerTheme {
            when (launcher.status) {
                LaunchStatus.READY -> launcher.appState?.let { App(it) }
                LaunchStatus.CORRUPTED -> DataErrorScreen(
                    strings = strings,
                    title = strings.dataError,
                    message = strings.dataCorrupted,
                    actionLabel = strings.resetData,
                    onAction = launcher::continueWithoutCorrupted,
                    onExit = quit,
                )
                LaunchStatus.UNAVAILABLE -> DataErrorScreen(
                    strings = strings,
                    title = strings.connectionError,
                    message = strings.databaseUnavailable,
                    actionLabel = strings.retry,
                    onAction = launcher::start,
                    onExit = quit,
                )
            }
        }
    }
}
