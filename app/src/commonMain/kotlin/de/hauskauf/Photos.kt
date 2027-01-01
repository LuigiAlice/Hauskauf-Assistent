package de.hauskauf

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.Alignment
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import kotlinx.serialization.Serializable
import kotlinx.coroutines.isActive

@Serializable
data class PhotoLink(val reference: String, val permissionConfirmedAt: String, val caption: String = "")

class PhotoAccess(
    val choose: (onSelected: (String) -> Boolean, onFailure: () -> Unit) -> Unit,
    val preview: suspend (String, Int) -> ImageBitmap?,
    val release: (String) -> Unit = {},
    val capture: (((String) -> Boolean, () -> Unit) -> Unit)? = null,
    val storageHint: String? = null,
    val exportJpeg: suspend (String, Int) -> ByteArray? = { _, _ -> null }
)

class DocumentAccess(
    val choose: (onSelected: (String) -> Boolean, onFailure: () -> Unit) -> Unit,
    val release: (String) -> Unit = {}
)

class BackupAccess(
    val save: (fileName: String, content: String, onFailure: () -> Unit) -> Unit,
    val open: (onSelected: (String) -> Unit, onFailure: () -> Unit) -> Unit,
    val saveArchive: ((fileName: String, entries: Map<String, ByteArray>, onFailure: () -> Unit) -> Unit)? = null
)

internal data class PhotoGalleryEntry(val photo: PhotoLink, val location: String, val questionId: String? = null) {
    val searchableText: String get() = buildString {
        append(location)
        questionId?.let { append(' ').append(it).append(' ').append(promptById[it]?.question.orEmpty()) }
        append(' ').append(photo.caption)
    }
}

internal fun House.photoGalleryEntries(): List<PhotoGalleryEntry> = buildList {
    objectPhotos.forEach { add(PhotoGalleryEntry(it, "Gesamtes Objekt")) }
    placeNotes.forEach { (placeId, notes) ->
        val location = places.firstOrNull { it.id == placeId }?.let { place ->
            if (isInStructure(placeId)) path(placeId) else "Entfernter Ort · ${place.name}"
        } ?: "Entfernter Ort"
        notes.photos.forEach { add(PhotoGalleryEntry(it, location)) }
        notes.texts.forEach { (id, text) ->
            text.photos.forEach { add(PhotoGalleryEntry(it, location, id)) }
        }
    }
    texts.forEach { (id, text) -> text.photos.forEach { add(PhotoGalleryEntry(it, "Objekt · Prüfkriterium", id)) } }
    visits.forEach { visit ->
        visit.photos.forEach { (placeId, photos) ->
            val location = visit.placePaths[placeId]
                ?: places.firstOrNull { it.id == placeId }?.let { place ->
                    if (isInStructure(placeId)) path(placeId) else "Entfernter Ort · ${place.name}"
                }
                ?: "Ort $placeId"
            photos.forEach { add(PhotoGalleryEntry(it, "Besichtigung ${visit.number} · $location")) }
        }
        visit.texts.forEach { (placeId, texts) ->
            val location = visit.placePaths[placeId]
                ?: places.firstOrNull { it.id == placeId }?.let { place ->
                    if (isInStructure(placeId)) path(placeId) else "Entfernter Ort · ${place.name}"
                }
                ?: "Ort $placeId"
            texts.forEach { (id, text) ->
                text.photos.forEach { add(PhotoGalleryEntry(it, "Besichtigung ${visit.number} · $location", id)) }
            }
        }
    }
}

@Composable
internal fun PhotoGalleryDialog(house: House, access: PhotoAccess, dismiss: () -> Unit) {
    var query by remember { mutableStateOf("") }
    var scope by remember { mutableStateOf("Alle") }
    val entries = remember(house) { house.photoGalleryEntries() }
    val filtered = entries.filter { entry ->
        val criterionPhoto = entry.questionId != null
        (scope == "Alle" || scope == if (criterionPhoto) "Prüfkriterien" else "Objekt und Orte") &&
            (query.isBlank() || entry.searchableText.contains(query.trim(), ignoreCase = true))
    }
    AlertDialog(
        onDismissRequest = dismiss,
        title = { Text("Alle Fotos · ${filtered.size}") },
        text = {
            Column(Modifier.fillMaxWidth().heightIn(max = 540.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("Ort, Frage oder Beschreibung suchen") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Alle", "Objekt und Orte", "Prüfkriterien").forEach { option ->
                        FilterChip(selected = scope == option, onClick = { scope = option }, label = { Text(option) })
                    }
                }
                if (filtered.isEmpty()) Hint("Keine passenden Fotos gefunden.")
                Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    filtered.forEachIndexed { index, entry ->
                        Surface(color = Fog, shape = edge) {
                            Column(Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Hint(entry.location, Pine)
                                entry.questionId?.let { id ->
                                    Text("$id · ${promptById[id]?.question.orEmpty()}", color = Ink)
                                }
                                PhotoThumbnails(listOf(entry.photo), access, "Foto ${index + 1}")
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(dismiss) { Text("Schließen") } }
    )
}

@Composable
internal fun PhotoDialog(
    house: House,
    placeId: Int?,
    access: PhotoAccess,
    attach: (String) -> Boolean,
    detach: (Int?, String) -> Unit,
    updateCaption: (Int?, String, String) -> Unit,
    dismiss: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val accept: (String) -> Boolean = { scope.isActive && attach(it) }
    var permission by remember(placeId) { mutableStateOf(false) }
    var failure by remember { mutableStateOf(false) }
    var preview by remember { mutableStateOf<PhotoLink?>(null) }
    AlertDialog(
        onDismissRequest = dismiss,
        title = { Text("Fotos") },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Hint(placeId?.let(house::path) ?: house.name)
                Hint("Wähle eigene JPEG- oder PNG-Fotos aus dem Album oder Ordner dieses Hauses. Verwende Fotos ohne Personen, private Unterlagen oder identifizierende Zählerdetails. Die Originale bleiben im Album oder Ordner und können je nach Geräteeinstellung synchronisiert werden.")
                access.storageHint?.let { Hint(it) }
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        .toggleable(permission, role = Role.Checkbox, onValueChange = { permission = it }),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(permission, onCheckedChange = null, modifier = Modifier.padding(end = 10.dp))
                    Text("Die Erlaubnis für diese Fotos am Objekt oder Ort liegt vor.")
                }
                Button(enabled = permission, onClick = {
                    permission = false
                    failure = false
                    access.choose(accept, { failure = true })
                }) { Text("Lokales Foto auswählen") }
                access.capture?.let { capture ->
                    Button(enabled = permission, onClick = {
                        permission = false
                        failure = false
                        capture(accept) { failure = true }
                    }) { Text("Mit Kamera aufnehmen") }
                }
                if (failure) Hint("Foto nicht verfügbar. Prüfe Kamerazugriff, Bildformat und freien Speicherplatz.")
                val linked = house.photosFor(placeId, null)
                val visitsWithPhotos = placeId?.let { id ->
                    house.visits.asReversed().filter { it.photos[id].orEmpty().isNotEmpty() }
                }.orEmpty()
                if (linked.isEmpty() && visitsWithPhotos.isEmpty()) Hint("Hier sind noch keine Fotos verknüpft.")
                linked.forEachIndexed { index, photo ->
                    PhotoRow(index, photo, access,
                        { preview = photo }, { detach(null, photo.reference) },
                        { caption -> updateCaption(null, photo.reference, caption) })
                }
                visitsWithPhotos.forEach { previous ->
                    HorizontalDivider()
                    Hint("Besichtigung ${previous.number} · ${previous.date}")
                    previous.photos[placeId].orEmpty().forEachIndexed { index, photo ->
                        PhotoRow(index, photo, access,
                            { preview = photo }, { detach(previous.number, photo.reference) },
                            { caption -> updateCaption(previous.number, photo.reference, caption) })
                    }
                }
            }
        },
        confirmButton = { TextButton(dismiss) { Text("Schließen") } }
    )
    preview?.let { photo ->
                    PhotoPreviewDialog(photo, "Foto zu ${placeId?.let(house::path) ?: house.name}", access) { preview = null }
    }
}

internal fun House.photosFor(placeId: Int?, visitNumber: Int?): List<PhotoLink> {
    if (placeId == null) return if (visitNumber == null) objectPhotos else emptyList()
    if (visitNumber == null) return placeNotes[placeId]?.photos.orEmpty()
    return visits.firstOrNull { it.number == visitNumber }?.photos?.get(placeId).orEmpty()
}

@Composable
internal fun PhotoThumbnails(
    photos: List<PhotoLink>,
    photoAccess: PhotoAccess?,
    label: String = "Fotos am Ort"
) {
    if (photos.isEmpty() || photoAccess == null) return
    var preview by remember(photos) { mutableStateOf<PhotoLink?>(null) }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Hint(label, Pine)
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            photos.forEachIndexed { index, photo ->
                PhotoThumbnail(photo, index, photoAccess) { preview = photo }
            }
        }
    }
    preview?.let { photo -> PhotoPreviewDialog(photo, label, photoAccess) { preview = null } }
}

@Composable
internal fun PhotoThumbnail(photo: PhotoLink, index: Int, access: PhotoAccess, onClick: () -> Unit) {
    var thumbnail by remember(photo.reference) { mutableStateOf<ImageBitmap?>(null) }
    var loaded by remember(photo.reference) { mutableStateOf(false) }
    LaunchedEffect(photo.reference) {
        thumbnail = access.preview(photo.reference, 192)
        loaded = true
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        TextButton(onClick, contentPadding = PaddingValues(0.dp)) {
            val image = thumbnail
            if (image != null) {
                Image(
                    image,
                    contentDescription = "Foto ${index + 1} ansehen",
                    modifier = Modifier.size(64.dp).clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    Modifier.size(64.dp).clip(RoundedCornerShape(8.dp)).background(Sage),
                    contentAlignment = Alignment.Center
                ) {
                    Text(if (loaded) "Foto fehlt" else "…", color = if (loaded) MaterialTheme.colorScheme.error else Slate, fontSize = MaterialTheme.typography.labelSmall.fontSize)
                }
            }
        }
        Text("Foto ${index + 1}", style = MaterialTheme.typography.labelSmall)
        photo.caption.takeIf { it.isNotBlank() }?.let {
            Text(it, style = MaterialTheme.typography.labelSmall, maxLines = 2)
        }
    }
}

@Composable
internal fun PhotoPreviewDialog(photo: PhotoLink, label: String, access: PhotoAccess, dismiss: () -> Unit) {
    var loading by remember(photo.reference) { mutableStateOf(true) }
    var image by remember(photo.reference) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(photo.reference) {
        image = access.preview(photo.reference, 2048)
        loading = false
    }
    val current = image
    androidx.compose.ui.window.Dialog(
        onDismissRequest = dismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            Modifier.fillMaxSize().background(Ink).safeDrawingPadding().padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Foto ansehen", Modifier.weight(1f), color = Sage)
                TextButton(dismiss) { Text("Schließen", color = Sage) }
            }
            Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                if (current != null) Image(current, label, Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
                else if (loading) CircularProgressIndicator(color = Sage)
                else Text("Foto nicht erreichbar. Prüfe Speicherort und Leseberechtigung.", color = Sage)
            }
            if (photo.caption.isNotBlank()) Text(photo.caption, color = Sage, maxLines = 4)
        }
    }
}


@Composable
private fun PhotoRow(
    index: Int,
    photo: PhotoLink,
    access: PhotoAccess,
    preview: () -> Unit,
    detach: () -> Unit,
    updateCaption: (String) -> Unit
) {
    var caption by remember(photo.reference, photo.caption) { mutableStateOf(photo.caption) }
    var editingCaption by remember(photo.reference) { mutableStateOf(false) }
    var thumbnail by remember(photo.reference) { mutableStateOf<ImageBitmap?>(null) }
    var loaded by remember(photo.reference) { mutableStateOf(false) }
    LaunchedEffect(photo.reference) {
        thumbnail = access.preview(photo.reference, 256)
        loaded = true
    }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        TextButton(preview, Modifier.weight(1f)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically) {
                val image = thumbnail
                if (image != null) {
                    Image(
                        image,
                        contentDescription = null,
                        modifier = Modifier.size(72.dp).clip(RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        Modifier.size(72.dp).clip(RoundedCornerShape(8.dp)).background(Sage),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(if (loaded) "Foto fehlt" else "…", color = if (loaded) MaterialTheme.colorScheme.error else Slate, fontSize = MaterialTheme.typography.labelSmall.fontSize)
                    }
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Foto ${index + 1} ansehen")
                    Text(photo.permissionConfirmedAt, style = MaterialTheme.typography.bodySmall, color = Slate)
                }
            }
        }
        TextButton(detach) { Text("Entknüpfen") }
    }
    if (editingCaption) {
        OutlinedTextField(
            caption,
            { caption = it.take(300) },
            Modifier.fillMaxWidth(),
            label = { Text("Fotobeschreibung") },
            singleLine = true,
            trailingIcon = {
                TextButton({ updateCaption(caption); editingCaption = false }) { Text("Speichern") }
            }
        )
    } else {
        TextButton({ editingCaption = true }) {
            Text(if (photo.caption.isBlank()) "Beschreibung ergänzen" else "Beschreibung ändern")
        }
    }
}
