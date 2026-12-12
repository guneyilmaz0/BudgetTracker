package budgettracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import budgettracker.model.User
import budgettracker.ui.AppState
import budgettracker.ui.components.MonthSwitcher
import budgettracker.ui.components.SectionCard
import budgettracker.util.Money
import java.awt.FileDialog
import java.awt.Frame
import java.io.File
import java.time.YearMonth

@Composable
fun ReportsScreen(state: AppState, user: User) {
    val strings = state.strings
    var month by remember { mutableStateOf(YearMonth.now()) }

    state.revision
    val summary = state.reports.monthlySummary(user, month)
    val shares = state.reports.categoryDistribution(user, month)

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MonthSwitcher(month, strings) { month = it }
            OutlinedButton(onClick = {
                chooseFile(strings.exportCsv, "islemler-$month.csv")?.let { file ->
                    state.reports.exportCsv(user, month, file, strings)
                    state.message = strings.exported(file.absolutePath)
                }
            }) { Text(strings.exportCsv) }
            OutlinedButton(onClick = {
                chooseFile(strings.exportPdf, "ozet-$month.pdf")?.let { file ->
                    state.pdf.exportSummary(file, summary, shares, user.username, strings)
                    state.message = strings.exported(file.absolutePath)
                }
            }) { Text(strings.exportPdf) }
        }

        SectionCard(strings.monthlySummary) {
            Text("${strings.income}: ${Money.format(summary.income)}")
            Text("${strings.expense}: ${Money.format(summary.expense)}")
            Text("${strings.remaining}: ${Money.format(summary.remaining)}", style = MaterialTheme.typography.titleMedium)
        }

        SectionCard(strings.categoryDistribution) {
            if (shares.isEmpty()) Text(strings.noExpenses)
            shares.forEach { share ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(share.category.name, modifier = Modifier.width(140.dp))
                    Box(
                        Modifier.weight(1f).height(18.dp).clip(RoundedCornerShape(4.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                    ) {
                        Box(
                            Modifier.fillMaxHeight().fillMaxWidth(share.percent.toFloat() / 100f)
                                .background(MaterialTheme.colorScheme.primary),
                        )
                    }
                    Text("%${Money.formatPlain(share.percent)}", modifier = Modifier.width(80.dp))
                    Text(Money.format(share.amount), modifier = Modifier.width(130.dp))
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
