package de.hauskauf

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.IconButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import kotlinx.browser.document
import kotlinx.browser.window
import kotlinx.serialization.json.Json
import org.w3c.dom.Storage
import kotlin.js.ExperimentalWasmJsInterop
import kotlin.js.JsException

@OptIn(ExperimentalWasmJsInterop::class)
private class BrowserJournalStore : JournalStore {
    private val format = Json { encodeDefaults = true }
    private val storage: Storage get() = window.localStorage
    private val key = "hauskauf-assistent.journal"
    private val sessionKey = "hauskauf-assistent.session-only"
    private val compressedPrefix = "HAJ1:"
    private var baseline: String? = null
    private var sessionOnly = false

    // A temporary tab may still share references with the durable journal.
    fun canRelease(ref: String): Boolean = !sessionOnly || try {
        storage.getItem(key)?.let { !decode(it).referencesPhoto(ref) } ?: true
    } catch (_: JsException) { false }
      catch (_: Exception) { false }

    override val warning: String?
        get() = if (sessionOnly) "Nur in diesem Browser-Tab gespeichert. Beim Schließen geht dieser Stand verloren." else null
    override val status: String get() = warning ?: "Lokaler Browserspeicher"

    override fun read(): Journal {
        val savedInSession = try {
            window.sessionStorage.getItem(sessionKey)
        } catch (_: JsException) {
            null
        }
        if (savedInSession != null) {
            sessionOnly = true
            return decode(savedInSession)
        }
        val saved = try { storage.getItem(key) } catch (_: JsException) {
            sessionOnly = true
            null
        } ?: return Journal()
        baseline = saved
        return decode(saved)
    }

    private fun decode(saved: String): Journal {
        val json = if (saved.startsWith(compressedPrefix)) {
            LZString.decompressFromUTF16(saved.removePrefix(compressedPrefix))
                ?: error("Die komprimierte Browserakte ist beschädigt.")
        } else saved
        return format.decodeFromString(Journal.serializer(), json)
    }

    override fun write(journal: Journal) {
        val json = format.encodeToString(Journal.serializer(), journal)
        val saved = compressedPrefix + LZString.compressToUTF16(json)
        val persisted = !sessionOnly && try {
            if (storage.getItem(key) != baseline) throw JournalConflict()
            storage.setItem(key, saved)
            baseline = saved
            true
        } catch (_: JsException) {
            false
        }
        if (!persisted) {
            try {
                window.sessionStorage.setItem(sessionKey, saved)
            } catch (failure: JsException) {
                throw IllegalStateException("Browserspeicher nicht verfügbar", failure)
            }
            sessionOnly = true
            return
        }
        sessionOnly = false
        try {
            window.sessionStorage.removeItem(sessionKey)
        } catch (_: JsException) { }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    val root = document.getElementById("root") ?: document.body ?: error("Kein Browserbereich für die App")
    val store = BrowserJournalStore()
    val photos = browserPhotos(store::canRelease)
    val session = runCatching { Session(store) }.getOrNull()
    if (window.location.search.removePrefix("?").split("&").contains("ansicht=html")) {
        HtmlView(root, session, browserBackup).start()
        return
    }
    ComposeViewport(root) {
        Box(Modifier.drawWithContent {
            drawContent()
            frameDrawn()
        }, propagateMinConstraints = true) {
            if (session == null) ErrorPage("Die Browserakte konnte nicht gelesen werden. Sie wurde nicht überschrieben.")
            else {
                val action: (@Composable () -> Unit)? = if (supportsFullscreen()) {
                    { FullscreenButton() }
                } else null
                CompositionLocalProvider(LocalScreenAction provides action) { App(session, ::localTime, photoAccess = photos, backupAccess = browserBackup) }
            }
        }
    }
}

@OptIn(ExperimentalWasmJsInterop::class)
private fun frameDrawn(): Unit = js("window.houseFrameDrawn()")

@OptIn(ExperimentalWasmJsInterop::class)
private fun localTime(): String = js("new Date().toLocaleDateString('de-DE') + ' · ' + new Date().toLocaleTimeString('de-DE', { hour: '2-digit', minute: '2-digit' })")

@OptIn(ExperimentalWasmJsInterop::class)
private fun supportsFullscreen(): Boolean = js("!!document.fullscreenEnabled")

@OptIn(ExperimentalWasmJsInterop::class)
private fun fullscreen(): Boolean = js("!!document.fullscreenElement")

@OptIn(ExperimentalWasmJsInterop::class)
private fun toggleFullscreen(): Unit = js("""{
    const operation = document.fullscreenElement
        ? document.exitFullscreen()
        : document.documentElement.requestFullscreen();
    operation.catch(() => window.alert("Der Browser hat den Vollbildwechsel abgelehnt."));
}""")

@Composable
private fun FullscreenButton() {
    var active by remember { mutableStateOf(fullscreen()) }
    DisposableEffect(Unit) {
        val listener: (org.w3c.dom.events.Event) -> Unit = { active = fullscreen() }
        document.addEventListener("fullscreenchange", listener)
        onDispose { document.removeEventListener("fullscreenchange", listener) }
    }
    IconButton(::toggleFullscreen, Modifier.semantics {
        contentDescription = if (active) "Vollbild beenden" else "Vollbild öffnen"
    }) {
        Canvas(Modifier.size(24.dp)) {
            for (x in listOf(-1f, 1f)) for (y in listOf(-1f, 1f)) {
                val corner = center + Offset(x, y) * (if (active) 3.dp else 9.dp).toPx()
                val length = (if (active) 6.dp else (-6).dp).toPx()
                drawLine(Pine, corner, corner + Offset(x * length, 0f), 2.dp.toPx())
                drawLine(Pine, corner, corner + Offset(0f, y * length), 2.dp.toPx())
            }
        }
    }
}

private val browserBackup = BackupAccess(
    saveArchive = ::saveBrowserArchive,
    save = { name, content, failed -> downloadBackup(name, content, failed) },
    open = { selected, failed -> chooseBackup(selected, failed) }
)

@OptIn(ExperimentalWasmJsInterop::class)
private fun downloadBackup(name: String, content: String, failed: () -> Unit): Unit = js("""{
    try {
        const link = document.createElement('a');
        const url = URL.createObjectURL(new Blob([content], {type: 'application/json'}));
        link.href = url;
        link.download = name;
        link.click();
        setTimeout(() => URL.revokeObjectURL(url), 60000);
    } catch (e) { failed(); }
}""")

@OptIn(ExperimentalWasmJsInterop::class)
private fun chooseBackup(selected: (String) -> Unit, failed: () -> Unit): Unit = js("""{
    try {
        const input = document.createElement('input');
        input.type = 'file';
        input.accept = '.json,application/json';
        input.onchange = async () => {
            const file = input.files[0];
            if (!file) return;
            try {
                const bytes = await file.arrayBuffer();
                selected(new TextDecoder('utf-8', {fatal:true}).decode(bytes));
            } catch (e) { failed(); }
        };
        input.click();
    } catch (e) { failed(); }
}""")
