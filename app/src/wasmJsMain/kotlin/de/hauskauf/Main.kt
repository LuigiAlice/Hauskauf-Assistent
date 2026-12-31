package de.hauskauf

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import kotlinx.browser.document
import kotlinx.browser.window
import kotlinx.serialization.json.Json
import org.w3c.dom.Storage
import kotlin.js.ExperimentalWasmJsInterop

private class BrowserJournalStore(private val storage: Storage = window.localStorage) : JournalStore {
    private val format = Json { encodeDefaults = true }

    override fun read(): Journal {
        val saved = storage.getItem("hauskauf-assistent.journal") ?: return Journal()
        return format.decodeFromString(Journal.serializer(), saved)
    }

    override fun write(journal: Journal) {
        storage.setItem("hauskauf-assistent.journal", format.encodeToString(Journal.serializer(), journal))
    }
}

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    val root = document.getElementById("root") ?: document.body ?: error("Kein Browserbereich für die App")
    ComposeViewport(root) {
        App(Session(BrowserJournalStore()), ::localTime)
    }
}

@OptIn(ExperimentalWasmJsInterop::class)
private fun localTime(): String = js("new Date().toLocaleDateString('de-DE') + ' · ' + new Date().toLocaleTimeString('de-DE', { hour: '2-digit', minute: '2-digit' })")
