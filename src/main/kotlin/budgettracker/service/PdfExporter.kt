package budgettracker.service

import budgettracker.i18n.Strings
import budgettracker.util.Money
import org.apache.pdfbox.pdmodel.PDDocument
import org.apache.pdfbox.pdmodel.PDPage
import org.apache.pdfbox.pdmodel.PDPageContentStream
import org.apache.pdfbox.pdmodel.common.PDRectangle
import org.apache.pdfbox.pdmodel.font.PDFont
import org.apache.pdfbox.pdmodel.font.PDType0Font
import org.apache.pdfbox.pdmodel.font.PDType1Font
import org.apache.pdfbox.pdmodel.font.Standard14Fonts
import java.io.File

class PdfExporter {

    fun exportSummary(
        file: File,
        summary: MonthlySummary,
        shares: List<CategoryShare>,
        username: String,
        strings: Strings = Strings.TR,
    ) {
        PDDocument().use { document ->
            val page = PDPage(PDRectangle.A4)
            document.addPage(page)
            val font = loadFont(document)
            val lines = buildList {
                add(Line("${strings.appName} - ${strings.monthlySummary}", 18f))
                add(Line("$username - ${strings.yearMonth(summary.month)}", 12f))
                add(Line("", 12f))
                add(Line("${strings.income}: ${Money.format(summary.income)}", 13f))
                add(Line("${strings.expense}: ${Money.format(summary.expense)}", 13f))
                add(Line("${strings.remaining}: ${Money.format(summary.remaining)}", 13f))
                add(Line("", 12f))
                add(Line(strings.categoryDistribution, 15f))
                if (shares.isEmpty()) add(Line(strings.noExpenses, 12f))
                shares.forEach {
                    add(Line("${it.category.name}: ${Money.format(it.amount)} (%${Money.formatPlain(it.percent)})", 12f))
                }
            }

            PDPageContentStream(document, page).use { stream ->
                stream.beginText()
                stream.newLineAtOffset(MARGIN, page.mediaBox.height - MARGIN)
                lines.forEach { line ->
                    stream.setFont(font, line.size)
                    stream.showText(if (font is PDType0Font) line.text else asciiOnly(line.text))
                    stream.newLineAtOffset(0f, -(line.size + 10f))
                }
                stream.endText()
            }
            document.save(file)
        }
    }

    private fun loadFont(document: PDDocument): PDFont {
        val file = FONT_CANDIDATES.map(::File).firstOrNull { it.isFile }
        return if (file != null) PDType0Font.load(document, file)
        else PDType1Font(Standard14Fonts.FontName.HELVETICA)
    }

    private fun asciiOnly(text: String): String = text
        .replace('ş', 's').replace('Ş', 'S')
        .replace('ğ', 'g').replace('Ğ', 'G')
        .replace('ı', 'i').replace('İ', 'I')
        .replace('ö', 'o').replace('Ö', 'O')
        .replace('ü', 'u').replace('Ü', 'U')
        .replace('ç', 'c').replace('Ç', 'C')

    private data class Line(val text: String, val size: Float)

    companion object {
        private const val MARGIN = 56f
        private val FONT_CANDIDATES = listOf(
            "/usr/share/fonts/dejavu-sans-fonts/DejaVuSans.ttf",
            "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf",
            "/usr/share/fonts/TTF/DejaVuSans.ttf",
            "/usr/share/fonts/liberation-sans-fonts/LiberationSans-Regular.ttf",
            "C:/Windows/Fonts/arial.ttf",
            "C:/Windows/Fonts/segoeui.ttf",
            "/System/Library/Fonts/Supplemental/Arial.ttf",
            "/Library/Fonts/Arial.ttf",
        )
    }
}
