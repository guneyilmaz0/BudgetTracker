package budgettracker.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import budgettracker.model.User
import budgettracker.ui.AppState
import budgettracker.ui.components.*
import java.awt.FileDialog
import java.awt.Frame
import java.io.File
import java.time.YearMonth

@Composable
fun ReportsScreen(state: AppState, user: User) {
    val strings = state.strings
    var month by remember { mutableStateOf(YearMonth.now()) }
    val summary = remember(state.revision, month) { state.reports.monthlySummary(user, month) }
    val shares = remember(state.revision, month) { state.reports.categoryDistribution(user, month) }

    ScrollColumn {
        PageHeader(strings.reports, state, user) {
            MonthSwitcher(month, strings) { month = it }
        }
        SummaryCards(strings, summary)
        Spacer(Modifier.height(16.dp))
        SectionCard(strings.categoryDistribution, action = { Muted(strings.yearMonth(month)) }) {
            ExpenseBreakdown(strings, shares, detailed = true)
        }
        Spacer(Modifier.height(16.dp))
        FlowRow(
            Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ActionButton(strings.exportCsv, Glyph.Download, outlined = true) {
                chooseFile(strings.exportCsv, "islemler-$month.csv")?.let { file ->
                    state.reports.exportCsv(user, month, file, strings)
                    state.message = strings.exported(file.absolutePath)
                }
            }
            ActionButton(strings.exportPdf, Glyph.Download) {
                chooseFile(strings.exportPdf, "ozet-$month.pdf")?.let { file ->
                    state.pdf.exportSummary(file, summary, shares, user.username, strings)
                    state.message = strings.exported(file.absolutePath)
                }
            }
        }
    }
}

private fun chooseFile(title: String, defaultName: String): File? {
    val dialog = FileDialog(null as Frame?, title, FileDialog.SAVE)
    dialog.file = defaultName
    dialog.isVisible = true
    val directory = dialog.directory ?: return null
    val name = dialog.file ?: return null
    return File(directory, name)
}
