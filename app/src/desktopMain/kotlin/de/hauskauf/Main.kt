package de.hauskauf

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.*
import java.awt.Toolkit
import java.awt.datatransfer.StringSelection
import java.awt.Font
import java.awt.Graphics2D
import java.awt.print.PrinterJob
import java.awt.print.Printable
import java.awt.print.PageFormat
import java.io.File
import java.io.RandomAccessFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

fun main() {
    val directory = File(System.getProperty("user.home"), "Library/Application Support/Hauskauf-Assistent")
    check(directory.isDirectory || directory.mkdirs()) { "App directory is unavailable" }
    val journal = File(directory, "journal.json")
    RandomAccessFile(File(directory, "journal.lock"), "rw").use { file ->
        val lock = file.channel.tryLock()
        val store = JournalFileStore(journal)
        application {
            Window(
                onCloseRequest = ::exitApplication,
                title = "Hauskauf-Assistent",
                state = rememberWindowState(width = phoneWidth, height = 780.dp)
            ) {
                window.minimumSize = java.awt.Dimension(380, 540)
                if (lock == null) ErrorPage("Die Hausakte ist bereits in einem anderen Fenster geöffnet.")
                else DesktopApp(store)
            }
        }
        lock?.close()
    }
}

@Composable
private fun DesktopApp(store: JournalStore) {
    var session by remember { mutableStateOf<Session?>(null) }
    var attempt by remember { mutableIntStateOf(0) }
    var failed by remember { mutableStateOf(false) }
    LaunchedEffect(attempt) {
        failed = false
        session = try {
            withContext(Dispatchers.IO) { Session(store) }
        } catch (_: Exception) {
            failed = true
            null
        }
    }
    val current = session
    if (current == null) {
        Theme {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                if (failed) {
                    Column(Modifier.padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Heading("Hausakte konnte nicht geöffnet werden")
                        Hint("Die lokale JSON-Datei ist nicht lesbar. Die vorhandene Datei bleibt erhalten.")
                        Action("Erneut versuchen") { attempt++ }
                    }
                } else CircularProgressIndicator()
            }
        }
        return
    }
    App(current, ::localTime, desktopPhotos, copyReportText = { text ->
        runCatching { Toolkit.getDefaultToolkit().systemClipboard.setContents(StringSelection(text), null) }.isSuccess
    }, printReport = ::printReportDesktop,
        documentAccess = desktopDocuments, backupAccess = desktopBackups)
}

private fun printReportDesktop(text: String): Boolean = runCatching {
    val printer = PrinterJob.getPrinterJob()
    printer.jobName = "Objektprotokoll"
    printer.setPrintable({ graphics, pageFormat, pageIndex ->
        val g = graphics as Graphics2D
        g.font = Font("SansSerif", Font.PLAIN, 10)
        val metrics = g.fontMetrics
        val width = pageFormat.imageableWidth.toInt().coerceAtLeast(1)
        val lines = text.lines().flatMap { source ->
            if (source.isBlank()) listOf("") else {
                val wrapped = mutableListOf<String>()
                var line = ""
                source.split(Regex("\\s+")).forEach { word ->
                    val candidate = if (line.isEmpty()) word else "$line $word"
                    if (line.isNotEmpty() && metrics.stringWidth(candidate) > width) {
                        wrapped += line
                        line = word
                    } else line = candidate
                }
                if (line.isNotEmpty()) wrapped += line
                wrapped
            }
        }
        val lineHeight = metrics.height.coerceAtLeast(1)
        val perPage = (pageFormat.imageableHeight / lineHeight).toInt().coerceAtLeast(1)
        val start = pageIndex * perPage
        if (start >= lines.size) Printable.NO_SUCH_PAGE else {
            val x = pageFormat.imageableX.toInt()
            var y = pageFormat.imageableY.toInt() + metrics.ascent
            lines.drop(start).take(perPage).forEach { line ->
                g.drawString(line, x, y)
                y += lineHeight
            }
            Printable.PAGE_EXISTS
        }
    })
    if (!printer.printDialog()) false else {
        printer.print()
        true
    }
}.getOrDefault(false)
