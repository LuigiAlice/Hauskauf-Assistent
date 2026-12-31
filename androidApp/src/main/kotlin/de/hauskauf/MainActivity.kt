package de.hauskauf

import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.os.Build
import android.os.Bundle
import android.os.PersistableBundle
import android.view.WindowManager
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)
        lifecycleScope.launch {
            val session = withContext(Dispatchers.IO) {
                runCatching { Session(JournalFileStore(File(noBackupFilesDir, "journal.json"))) }.getOrNull()
            }
            setContent {
                if (session == null) {
                    ErrorPage("Die lokale JSON-Hausakte lässt sich nicht öffnen. Die vorhandene Datei bleibt unverändert.")
                } else {
                    App(session, ::localTime, rememberAndroidPhotos(),
                        copyReportText = ::copyReport, printReport = ::printReport,
                        documentAccess = rememberAndroidDocuments(),
                        backupAccess = rememberAndroidBackups()) { enabled, goBack ->
                        BackHandler(enabled, goBack)
                    }
                }
            }
        }
    }

    private fun copyReport(text: String): Boolean = runCatching {
        val clip = ClipData.newPlainText("Objektprotokoll", text)
        if (Build.VERSION.SDK_INT >= 33) {
            clip.description.extras = PersistableBundle().apply {
                putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true)
            }
        }
        getSystemService(ClipboardManager::class.java).setPrimaryClip(clip)
    }.isSuccess

    private fun printReport(text: String): Boolean = runCatching {
        val view = WebView(this)
        view.settings.javaScriptEnabled = false
        view.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView, url: String) {
                val manager = getSystemService(PRINT_SERVICE) as PrintManager
                manager.print(
                    "Objektprotokoll",
                    view.createPrintDocumentAdapter("Objektprotokoll"),
                    PrintAttributes.Builder().build()
                )
            }
        }
        view.loadDataWithBaseURL(
            null,
            "<html><body><pre style='white-space:pre-wrap;font:12pt sans-serif'>${android.text.Html.escapeHtml(text)}</pre></body></html>",
            "text/html", "UTF-8", null
        )
    }.isSuccess
}
