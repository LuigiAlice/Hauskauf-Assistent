@file:OptIn(kotlin.js.ExperimentalWasmJsInterop::class)
@file:JsModule("lz-string")

package de.hauskauf

import kotlin.js.JsModule
import kotlin.js.JsName

internal external object LZString {
    @JsName("compressToUTF16")
    fun compressToUTF16(input: String): String

    @JsName("decompressFromUTF16")
    fun decompressFromUTF16(input: String): String?
}
