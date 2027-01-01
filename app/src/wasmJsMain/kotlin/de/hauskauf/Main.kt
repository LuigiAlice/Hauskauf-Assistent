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
private class BrowserJournalStore(private val storage: Storage = window.localStorage) : JournalStore {
    private val format = Json { encodeDefaults = true }
    private val key = "hauskauf-assistent.journal"
    private val compressedPrefix = "HAJ1:"

    override fun read(): Journal {
        val saved = storage.getItem(key) ?: return Journal()
        val json = if (saved.startsWith(compressedPrefix)) {
            LZString.decompressFromUTF16(saved.removePrefix(compressedPrefix))
                ?: error("Die komprimierte Browserakte ist beschädigt.")
        } else saved
        return format.decodeFromString(Journal.serializer(), json)
    }

    override fun write(journal: Journal) {
        val json = format.encodeToString(Journal.serializer(), journal)
        val saved = compressedPrefix + LZString.compressToUTF16(json)
        try {
            storage.setItem(key, saved)
        } catch (error: JsException) {
            throw IllegalStateException(
                "Der Browser-Speicher ist voll. Die zuletzt erfolgreich gespeicherte Akte blieb erhalten.",
                error
            )
        }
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
