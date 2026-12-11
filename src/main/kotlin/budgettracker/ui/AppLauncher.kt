package budgettracker.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import budgettracker.data.DataCorruptedException
import budgettracker.data.MongoDataStore
import budgettracker.service.BudgetException

enum class LaunchStatus { READY, CORRUPTED, UNAVAILABLE }

class AppLauncher {
    private var store: MongoDataStore? = null

    var status by mutableStateOf(LaunchStatus.UNAVAILABLE)
        private set
    var appState by mutableStateOf<AppState?>(null)
        private set

    fun start() {
        close()
        status = try {
            val opened = MongoDataStore()
            store = opened
            opened.load()
            appState = AppState(opened)
            LaunchStatus.READY
        } catch (e: DataCorruptedException) {
            LaunchStatus.CORRUPTED
        } catch (e: BudgetException) {
            LaunchStatus.UNAVAILABLE
        }
    }

    fun continueWithoutCorrupted() {
        val current = store ?: return start()
        status = try {
            current.reset()
            appState = AppState(current)
            LaunchStatus.READY
        } catch (e: BudgetException) {
            LaunchStatus.UNAVAILABLE
        }
    }

    fun close() {
        store?.close()
        store = null
        appState = null
    }
}
