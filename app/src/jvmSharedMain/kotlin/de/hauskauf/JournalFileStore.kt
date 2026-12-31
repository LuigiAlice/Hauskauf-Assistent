package de.hauskauf

import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.charset.CodingErrorAction
import java.nio.file.LinkOption
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlinx.serialization.json.Json

fun localTime(): String = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy · HH:mm"))

// Each app owns one ordinary UTF-8 JSON journal in its private application directory.
class JournalFileStore(private val file: File) : JournalStore {
    private val format = Json { encodeDefaults = true }

    override fun read(): Journal {
        val path = file.toPath()
        if (Files.notExists(path, LinkOption.NOFOLLOW_LINKS)) return Journal()
        check(Files.exists(path, LinkOption.NOFOLLOW_LINKS)) { "Journal path status is unavailable" }
        require(Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS)) { "Journal path is not a regular file" }
        val content = Charsets.UTF_8.newDecoder()
            .onMalformedInput(CodingErrorAction.REPORT)
            .onUnmappableCharacter(CodingErrorAction.REPORT)
            .decode(ByteBuffer.wrap(Files.readAllBytes(path)))
            .toString()
        return format.decodeFromString(Journal.serializer(), content)
    }

    override fun write(journal: Journal) {
        val parent = requireNotNull(file.absoluteFile.parentFile)
        check(parent.isDirectory) { "Journal directory is unavailable" }
        val bytes = format.encodeToString(Journal.serializer(), journal).toByteArray(Charsets.UTF_8)
        val temp = File.createTempFile(".journal-", ".tmp", parent)
        try {
            FileOutputStream(temp).use {
                it.write(bytes)
                it.fd.sync()
            }
            Files.move(temp.toPath(), file.toPath(),
                StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
        } finally {
            Files.deleteIfExists(temp.toPath())
        }
    }
}
