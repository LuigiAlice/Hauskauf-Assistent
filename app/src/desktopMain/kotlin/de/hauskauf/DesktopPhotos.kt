package de.hauskauf

import androidx.compose.ui.graphics.toComposeImageBitmap
import java.awt.EventQueue
import java.awt.FileDialog
import java.awt.Frame
import java.io.File
import java.io.ByteArrayOutputStream
import java.awt.image.BufferedImage
import java.nio.file.Files
import javax.imageio.ImageIO
import javax.imageio.stream.FileImageInputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val supportedExtensions = setOf("jpg", "jpeg", "png")

private fun captureOnMac(selected: (String) -> Boolean, failure: () -> Unit) {
    kotlin.concurrent.thread(isDaemon = true, name = "HauskaufCamera") {
        val result = runCatching {
            val folder = File(System.getProperty("user.home"), "Pictures/Hauskauf-Assistent")
            check(folder.isDirectory || folder.mkdirs())
            val target = File(folder, "Foto-${java.util.UUID.randomUUID()}.jpg")
            val helper = Files.createTempFile("HauskaufCamera", ".bin")
            try {
                checkNotNull(PhotoAccess::class.java.getResourceAsStream("/HauskaufCamera")).use {
                    Files.copy(it, helper, java.nio.file.StandardCopyOption.REPLACE_EXISTING)
                }
                check(helper.toFile().setExecutable(true, true))
                when (ProcessBuilder(helper.toString(), target.path).start().waitFor()) {
                    0 -> checkNotNull(localImage(target.path)).path
                    2 -> null
                    else -> error("Kamera nicht verfügbar")
                }
            } finally {
                Files.deleteIfExists(helper)
            }
        }
        EventQueue.invokeLater {
            result.fold({ path -> if (path != null) selected(path) }, { failure() })
        }
    }
}

internal val desktopPhotos = PhotoAccess(
    capture = if (System.getProperty("os.name").startsWith("Mac")) ::captureOnMac else null,
    storageHint = "Neue Aufnahmen liegen unter Bilder/Hauskauf-Assistent.",
    choose = { selected, failure ->
        EventQueue.invokeLater {
            val file = runCatching {
                val dialog = FileDialog(null as Frame?, "Lokales Foto auswählen", FileDialog.LOAD)
                try {
                    dialog.setFilenameFilter { _, name -> File(name).extension.lowercase() in supportedExtensions }
                    dialog.isVisible = true
                    dialog.files.singleOrNull()
                } finally {
                    dialog.dispose()
                }
            }
            if (file.isFailure) failure()
            file.getOrNull()?.let { chosen ->
                val path = runCatching { localImage(chosen.path)?.path }.getOrNull()
                if (path == null) failure() else selected(path)
            }
        }
    },
    preview = { reference, targetEdge ->
        withContext(Dispatchers.IO) {
            runCatching {
                localImage(reference)?.let { file ->
                    FileImageInputStream(file).use { input ->
                        val reader = ImageIO.getImageReaders(input).asSequence().firstOrNull()
                            ?: return@use null
                        try {
                            if (reader.formatName.lowercase() !in supportedExtensions) return@use null
                            reader.input = input
                            val edge = maxOf(reader.getWidth(0), reader.getHeight(0))
                            val sample = ((edge.toLong() + targetEdge - 1) / targetEdge)
                                .toInt().coerceAtLeast(1)
                            val options = reader.defaultReadParam
                            options.setSourceSubsampling(sample, sample, 0, 0)
                            reader.read(0, options).toComposeImageBitmap()
                        } finally {
                            reader.dispose()
                        }
                    }
                }
            }.getOrNull()
        }
    },
    exportJpeg = { reference, maxEdge ->
        withContext(Dispatchers.IO) {
            runCatching { localImage(reference)?.let { imageForExport(it, maxEdge) } }.getOrNull()
        }
    }
)

internal val desktopDocuments = DocumentAccess(
    choose = { selected, failure ->
        EventQueue.invokeLater {
            val chosen = runCatching {
                val dialog = FileDialog(null as Frame?, "Lokale Unterlage auswählen", FileDialog.LOAD)
                try {
                    dialog.isVisible = true
                    dialog.files.singleOrNull()
                } finally {
                    dialog.dispose()
                }
            }
            val file = chosen.getOrNull()?.let { localDocument(it.path) }
            if (chosen.isFailure || (chosen.getOrNull() != null && file == null)) failure()
            else file?.let { selected(it.path) }
        }
    }
)

private fun writeExport(file: File, write: (java.nio.file.Path) -> Unit) {
    val target = file.toPath()
    val temporary = Files.createTempFile(target.parent, ".hauskauf-", ".tmp")
    try {
        write(temporary)
        Files.move(temporary, target, java.nio.file.StandardCopyOption.ATOMIC_MOVE,
            java.nio.file.StandardCopyOption.REPLACE_EXISTING)
    } finally {
        Files.deleteIfExists(temporary)
    }
}

internal val desktopBackups = BackupAccess(
    save = { fileName, content, failure ->
        EventQueue.invokeLater {
            val chosen = runCatching {
                val dialog = FileDialog(null as Frame?, "Hausakte sichern", FileDialog.SAVE)
                try {
                    dialog.file = fileName
                    dialog.isVisible = true
                    dialog.files.singleOrNull()
                } finally {
                    dialog.dispose()
                }
            }
            val file = chosen.getOrNull()?.let { localDocumentTarget(it.path) }
            if (chosen.isFailure || (chosen.getOrNull() != null && file == null)) failure()
            else if (file != null && runCatching {
                    writeExport(file) { Files.writeString(it, content, Charsets.UTF_8) }
                }.isFailure) failure()
        }
    },
    open = { selected, failure ->
        EventQueue.invokeLater {
            val chosen = runCatching {
                val dialog = FileDialog(null as Frame?, "Hausakte wiederherstellen", FileDialog.LOAD)
                try {
                    dialog.isVisible = true
                    dialog.files.singleOrNull()
                } finally {
                    dialog.dispose()
                }
            }
            val file = chosen.getOrNull()?.let { localDocument(it.path) }
            val content = file?.let { runCatching { Files.readString(it.toPath(), Charsets.UTF_8) }.getOrNull() }
            if (chosen.isFailure || (chosen.getOrNull() != null && content == null)) failure()
            else content?.let(selected)
        }
    },
    saveArchive = { fileName, entries, failure ->
        EventQueue.invokeLater {
            val chosen = runCatching {
                val dialog = FileDialog(null as Frame?, "Objektpaket erstellen", FileDialog.SAVE)
                try {
                    dialog.file = fileName
                    dialog.isVisible = true
                    dialog.files.singleOrNull()
                } finally {
                    dialog.dispose()
                }
            }
            val file = chosen.getOrNull()?.let { localDocumentTarget(it.path) }
            if (chosen.isFailure || (chosen.getOrNull() != null && file == null)) failure()
            else if (file != null && runCatching {
                    writeExport(file) { target ->
                        ZipOutputStream(Files.newOutputStream(target).buffered()).use { zip ->
                            entries.forEach { (name, bytes) ->
                                zip.putNextEntry(ZipEntry(name))
                                zip.write(bytes)
                                zip.closeEntry()
                            }
                        }
                    }
                }.isFailure) failure()
        }
    }
)

private fun imageForExport(file: File, maxEdge: Int): ByteArray? {
    if (file.length() !in 1..100_000_000) return null
    val sourceBytes = Files.readAllBytes(file.toPath())
    val source = FileImageInputStream(file).use { input ->
        val reader = ImageIO.getImageReaders(input).asSequence().firstOrNull() ?: return null
        try {
            reader.input = input
            val sourceWidth = reader.getWidth(0)
            val sourceHeight = reader.getHeight(0)
            if (sourceWidth.toLong() * sourceHeight > 60_000_000L) return null
            val sample = ((maxOf(sourceWidth, sourceHeight).toLong() + maxEdge - 1) / maxEdge)
                .toInt().coerceAtLeast(1)
            reader.read(0, reader.defaultReadParam.apply { setSourceSubsampling(sample, sample, 0, 0) })
        } finally {
            reader.dispose()
        }
    }
    val oriented = orient(source, readExifOrientation(sourceBytes))
    val scale = minOf(1.0, maxEdge.toDouble() / maxOf(oriented.width, oriented.height))
    val width = (oriented.width * scale).toInt().coerceAtLeast(1)
    val height = (oriented.height * scale).toInt().coerceAtLeast(1)
    val rgb = BufferedImage(width, height, BufferedImage.TYPE_INT_RGB)
    val graphics = rgb.createGraphics()
    try {
        graphics.color = java.awt.Color.WHITE
        graphics.fillRect(0, 0, width, height)
        graphics.drawImage(oriented, 0, 0, width, height, null)
    } finally {
        graphics.dispose()
    }
    return ByteArrayOutputStream().use { output ->
        check(ImageIO.write(rgb, "jpg", output))
        output.toByteArray()
    }
}

private fun orient(source: BufferedImage, orientation: Int): BufferedImage {
    if (orientation !in 2..8) return source
    val swap = orientation in setOf(5, 6, 7, 8)
    val width = if (swap) source.height else source.width
    val height = if (swap) source.width else source.height
    val result = BufferedImage(width, height, BufferedImage.TYPE_INT_RGB)
    for (y in 0 until height) for (x in 0 until width) {
        val (sx, sy) = when (orientation) {
            2 -> source.width - 1 - x to y
            3 -> source.width - 1 - x to source.height - 1 - y
            4 -> x to source.height - 1 - y
            5 -> y to x
            6 -> y to source.height - 1 - x
            7 -> source.width - 1 - y to source.height - 1 - x
            else -> source.width - 1 - y to x
        }
        result.setRGB(x, y, source.getRGB(sx, sy))
    }
    return result
}

private fun readExifOrientation(bytes: ByteArray): Int {
    fun u8(index: Int) = bytes[index].toInt() and 0xff
    var segment = 2
    while (segment + 4 < bytes.size && u8(segment) == 0xff) {
        val marker = u8(segment + 1)
        if (marker == 0xda || marker == 0xd9) break
        val length = (u8(segment + 2) shl 8) or u8(segment + 3)
        val start = segment + 4
        if (marker == 0xe1 && length >= 14 && start + length - 2 <= bytes.size &&
            bytes.copyOfRange(start, start + 6).contentEquals(byteArrayOf(69, 120, 105, 102, 0, 0))) {
            val tiff = start + 6
            val little = u8(tiff) == 0x49 && u8(tiff + 1) == 0x49
            fun u16(index: Int): Int = if (little) u8(index) or (u8(index + 1) shl 8)
                else (u8(index) shl 8) or u8(index + 1)
            fun u32(index: Int): Long = if (little) {
                u16(index).toLong() or (u16(index + 2).toLong() shl 16)
            } else (u16(index).toLong() shl 16) or u16(index + 2).toLong()
            val ifd = tiff + u32(tiff + 4).toInt()
            if (ifd + 2 <= bytes.size) {
                val count = u16(ifd)
                for (i in 0 until count) {
                    val entry = ifd + 2 + i * 12
                    if (entry + 12 > bytes.size) break
                    if (u16(entry) == 0x0112) return u16(entry + 8)
                }
            }
            return 1
        }
        segment += 2 + length
    }
    return 1
}

private fun localImage(reference: String): File? {
    val file = File(reference).canonicalFile
    if (!file.isFile || file.extension.lowercase() !in supportedExtensions) return null
    if (generateSequence(file) { it.parentFile }.any {
            it.name in setOf("CloudStorage", "Mobile Documents", "iCloud Drive")
        }) return null
    if (Files.getFileStore(file.toPath()).type() !in setOf("apfs", "hfs", "exfat", "msdos")) return null
    val stat = ProcessBuilder("/usr/bin/stat", "-f", "%Sf", file.path).start()
    val flags = stat.inputStream.bufferedReader().use { it.readText() }
    return file.takeIf { stat.waitFor() == 0 && "dataless" !in flags }
}

private fun localDocument(reference: String): File? {
    val file = File(reference).canonicalFile
    if (!file.isFile) return null
    if (generateSequence(file) { it.parentFile }.any {
            it.name in setOf("CloudStorage", "Mobile Documents", "iCloud Drive")
        }) return null
    if (Files.getFileStore(file.toPath()).type() !in setOf("apfs", "hfs", "exfat", "msdos")) return null
    val stat = ProcessBuilder("/usr/bin/stat", "-f", "%Sf", file.path).start()
    val flags = stat.inputStream.bufferedReader().use { it.readText() }
    return file.takeIf { stat.waitFor() == 0 && "dataless" !in flags }
}

private fun localDocumentTarget(reference: String): File? {
    val file = File(reference).canonicalFile
    val parent = file.parentFile?.takeIf { it.isDirectory } ?: return null
    if (generateSequence(file) { it.parentFile }.any {
            it.name in setOf("CloudStorage", "Mobile Documents", "iCloud Drive")
        }) return null
    if (Files.getFileStore(parent.toPath()).type() !in setOf("apfs", "hfs", "exfat", "msdos")) return null
    return file
}
