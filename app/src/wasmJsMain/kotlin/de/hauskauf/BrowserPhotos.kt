@file:OptIn(kotlin.js.ExperimentalWasmJsInterop::class)

package de.hauskauf

import androidx.compose.ui.graphics.toComposeImageBitmap
import kotlinx.coroutines.suspendCancellableCoroutine
import org.jetbrains.skia.Image
import kotlin.coroutines.resume
import kotlin.io.encoding.Base64
import kotlin.js.JsAny
import kotlin.js.JsModule
import kotlin.js.JsException

private fun choosePhoto(camera: Boolean, selected: (String) -> Boolean, failed: () -> Unit): Unit =
    js("window.housePhotos.choose(camera, selected, failed)")

private fun readPhoto(ref: String, edge: Int, result: (String) -> Unit): Unit =
    js("window.housePhotos.read(ref, edge, result)")

private fun removePhoto(ref: String): Unit = js("window.housePhotos.remove(ref)")

private suspend fun photoBytes(ref: String, edge: Int): ByteArray? {
    val data = suspendCancellableCoroutine<String> { continuation ->
        readPhoto(ref, edge) { continuation.resume(it) }
    }
    return data.takeIf { it.isNotEmpty() }?.let { Base64.decode(it) }
}

internal fun browserPhotos(canRelease: (String) -> Boolean) = PhotoAccess(
    choose = { selected, failed -> choosePhoto(false, selected, failed) },
    capture = { selected, failed -> choosePhoto(true, selected, failed) },
    release = { if (canRelease(it)) removePhoto(it) },
    preview = { ref, edge ->
        photoBytes(ref, edge)?.let { Image.makeFromEncoded(it).toComposeImageBitmap() }
    },
    exportJpeg = ::photoBytes,
    storageHint = "Eine Bildkopie bleibt in diesem Browser (max. 2048 Pixel). Beim Löschen der Websitedaten geht sie verloren. Sichere Fotos über den ZIP-Bericht."
)

@JsModule("fflate")
private external object Fflate : JsAny {
    fun zipSync(files: JsAny, options: JsAny): JsAny
}

private fun emptyFiles(): JsAny = js("Object.create(null)")
private fun zipOptions(): JsAny = js("({level: 0})")
private fun addFile(files: JsAny, path: String, data: String): Unit =
    js("{ files[path] = Uint8Array.from(atob(data), c => c.charCodeAt(0)); }")

private fun downloadArchive(name: String, bytes: JsAny): Unit = js("""{
    const link = document.createElement('a');
    const url = URL.createObjectURL(new Blob([bytes], {type:'application/zip'}));
    link.href = url;
    link.download = name;
    link.click();
    setTimeout(() => URL.revokeObjectURL(url), 60000);
}""")

internal fun saveBrowserArchive(name: String, entries: Map<String, ByteArray>, failed: () -> Unit) {
    try {
        val files = emptyFiles()
        entries.forEach { (path, data) -> addFile(files, path, Base64.encode(data)) }
        downloadArchive(name, Fflate.zipSync(files, zipOptions()))
    } catch (_: JsException) { failed() }
}
