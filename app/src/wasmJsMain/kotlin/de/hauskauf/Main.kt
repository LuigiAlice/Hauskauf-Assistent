package de.hauskauf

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
    private var localReadable = true
    private var sessionOnly = false

    override val warning: String?
        get() = if (sessionOnly) "Nur in diesem Browser-Tab gespeichert. Beim Schließen geht dieser Stand verloren." else null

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
        val saved = try { storage.getItem(key) } catch (_: JsException) { localReadable = false; null } ?: return Journal()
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
        val persisted = localReadable && try {
            storage.setItem(key, saved)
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
    val session = runCatching { Session(BrowserJournalStore()) }.getOrNull()
    ComposeViewport(root) {
        if (session == null) ErrorPage("Die Browserakte konnte nicht gelesen werden. Sie wurde nicht überschrieben.")
        else App(session, ::localTime)
    }
}

@OptIn(ExperimentalWasmJsInterop::class)
private fun localTime(): String = js("new Date().toLocaleDateString('de-DE') + ' · ' + new Date().toLocaleTimeString('de-DE', { hour: '2-digit', minute: '2-digit' })")
