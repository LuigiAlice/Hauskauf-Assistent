package de.hauskauf

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp

private data class PlaceEditRequest(
    val existingId: Int? = null, val parentId: Int? = null, val startAsRoom: Boolean = false
)

private data class ResultEdit(val prompt: Prompt, val placeId: Int? = null, val visitNumber: Int? = null)

@Composable
internal fun ObjectPage(
    house: House,
    save: (House) -> Boolean,
    inspect: (Int) -> Unit,
    sections: PlaceExpansion,
    scroll: LazyListState,
    structureOpen: Boolean,
    toggleStructure: () -> Unit,
    openQuestions: () -> Unit,
    deleteObject: () -> Unit,
    openPhotoGallery: () -> Unit,
    photos: ((Int) -> Unit)?,
    photoAccess: PhotoAccess?,
    now: () -> String,
    releasePhotoIfUnused: (String) -> Unit
) {
    var editRequest by remember { mutableStateOf<PlaceEditRequest?>(null) }
    var resultEdit by remember { mutableStateOf<ResultEdit?>(null) }
    var reportPlace by remember { mutableStateOf<Int?>(null) }
    var removedOpen by remember { mutableStateOf(false) }
    var removeRequest by remember { mutableStateOf<Int?>(null) }
    val inStructure = remember(house.places) { house.walkPlaces().map { it.first } }
    val removed = house.places.filter { it.removed }
    val overallProgress = remember(house) { house.structureProgress() }

    Feed(modifier = Modifier.testTag("object-feed"), state = scroll) {
        item {
            Surface(shape = edge, color = Sage) {
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 60.dp)
                        .testTag("object-structure")
                        .semantics { stateDescription = if (structureOpen) "Aufgeklappt" else "Zugeklappt" }
                        .toggleable(structureOpen, role = Role.Button, onValueChange = { toggleStructure() })
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ExpandIndicator(structureOpen)
                    Heading("Objektstruktur")
                }
            }
        }
        item {
            Sheet {
                Heading("Prüffortschritt")
                Text("${overallProgress.answered} von ${overallProgress.total} Fragen bearbeitet", color = Ink)
                if (overallProgress.concerns > 0) {
                    Hint("${overallProgress.concerns} Auffälligkeiten oder offene Punkte", Pine)
                }
                if (photoAccess != null && house.photoGalleryEntries().isNotEmpty()) {
                    TextButton(openPhotoGallery, Modifier.testTag("open-photo-gallery")) {
                        Text("Alle Fotos · ${house.photoGalleryEntries().size}")
                    }
                }
                if (photos != null) TextButton({ photos(-1) }) { Text("Objektfotos") }
                PhotoThumbnails(house.photosFor(null, null), photoAccess, "Fotos zum Objekt")
            }
        }
        if (structureOpen) placeSections(
            house, sections,
            edit = { id -> editRequest = PlaceEditRequest(existingId = id) },
            inspect = inspect
        ) { place ->
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                house.placeNotes[place.id]?.report?.let { report ->
                    if (report.selectedFindings.isNotEmpty()) {
                        Text(report.selectedFindings.joinToString(" · "), color = Pine)
                    }
                    if (report.note.isNotBlank()) Text(report.note)
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton({ reportPlace = place.id }, Modifier.testTag("report-place-${place.id}")) {
                        Text("Befund und Notiz")
                    }
                    if (photos != null) TextButton({ photos(place.id) }, Modifier.testTag("photos-place-${place.id}")) {
                        Text("Fotos")
                    }
                }
                PhotoThumbnails(house.photosFor(place.id, null), photoAccess)
                house.visits.asReversed().forEach { visit ->
                    PhotoThumbnails(
                        house.photosFor(place.id, visit.number), photoAccess,
                        label = "Fotos · Besichtigung ${visit.number}"
                    )
                }
                LocationResults(house, place.id, photoAccess) { prompt, visit ->
                    resultEdit = ResultEdit(prompt, place.id, visit)
                }
                if (place.kind != Kind.ROOM) Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    OutlinedIconButton(
                        onClick = { editRequest = PlaceEditRequest(parentId = place.id) },
                        modifier = Modifier.testTag("add-child-${place.id}")
                            .semantics { contentDescription = "Unterbereich hinzufügen" }
                    ) {
                        AddPlaceIcon(room = false)
                    }
                    OutlinedIconButton(
                        onClick = { editRequest = PlaceEditRequest(parentId = place.id, startAsRoom = true) },
                        modifier = Modifier.testTag("add-room-${place.id}")
                            .semantics { contentDescription = "Raum hinzufügen" }
                    ) {
                        AddPlaceIcon(room = true)
                    }
                }
            }
        }
        if (structureOpen && (house.checked.isNotEmpty() || house.texts.isNotEmpty())) item {
            Sheet {
                QuestionResults(house.checked, house.texts, photoAccess,
                    title = "Bearbeitete Prüfkriterien zum Objekt") {
                    resultEdit = ResultEdit(it)
                }
            }
        }
        item {
            Sheet {
                if (house.questions.isNotEmpty()) {
                    TextButton(openQuestions) { Text("Rückfragen · ${house.open.size} offen") }
                }
                if (inStructure.none { it.parentId == null && it.effectiveAreaType == StandardArea.PROPERTY }) {
                    TextButton({ editRequest = PlaceEditRequest() }) { Text("Obersten Bereich hinzufügen") }
                }
                TextButton(deleteObject) { Text("Objekt löschen", color = MaterialTheme.colorScheme.error) }
            }
        }
        if (removed.isNotEmpty()) item {
            Sheet {
                TextButton({ removedOpen = !removedOpen }, Modifier.testTag("show-removed-places")) {
                    Text(if (removedOpen) "Entfernte Orte ausblenden" else "Entfernte Orte anzeigen")
                }
            }
        }
        if (removedOpen) items(removed, key = { "removed-${it.id}" }) { place ->
            Sheet {
                Heading(place.name)
                Hint(house.path(place.id))
                TextButton(
                    onClick = { save(house.restorePlace(place.id)) },
                    enabled = house.canRestorePlace(place),
                    modifier = Modifier.testTag("restore-place-${place.id}")
                ) { Text("Wiederherstellen") }
                if (place.parentId?.let { !house.isInStructure(it) } == true) {
                    Hint("Stelle zuerst den übergeordneten Bereich wieder her.")
                } else if (!house.canRestorePlace(place)) {
                    Hint("Benenne zuerst den gleichnamigen Ort in der Struktur um.")
                }
            }
        }
    }
    resultEdit?.let { edit ->
        key(edit) {
            val placeId = edit.placeId
            val visit = edit.visitNumber?.let { number -> house.visits.first { it.number == number } }
            val id = edit.prompt.id
            val notes = placeId?.let { house.placeNotes[it] }
            val checks = when {
                visit != null -> visit.checks[placeId].orEmpty()
                placeId != null -> notes?.checked.orEmpty()
                else -> house.checked
            }
            val texts = when {
                visit != null -> visit.texts[placeId].orEmpty()
                placeId != null -> notes?.texts.orEmpty()
                else -> house.texts
            }
            val placePath = placeId?.let(house::path) ?: "Gesamtes Objekt"
            val context = if (visit != null) "Besichtigung ${visit.number} · $placePath" else placePath
            val checked = id in checks
            PointEditor(
                edit.prompt, context, texts[id] ?: PointText(), { resultEdit = null }, checked,
                photoAccess = photoAccess, now = now, releaseIfUnused = releasePhotoIfUnused
            ) { text, done ->
                val updated = when {
                    visit != null -> house.recordAtVisit(id, requireNotNull(placeId), visit.number, text)
                    placeId != null -> house.recordAtPlace(id, placeId, text)
                    else -> house.record(id, null, text)
                }
                val withCheck = if (done == null || done == checked) updated else when {
                    visit != null -> updated.toggleAtVisit(id, requireNotNull(placeId), visit.number)
                    placeId != null -> updated.toggleAtPlace(id, placeId)
                    else -> updated.toggle(id)
                }
                val saved = save(withCheck)
                if (saved) resultEdit = null
                saved
            }
        }
    }
    editRequest?.let { request ->
        key(request.existingId, request.parentId, request.startAsRoom) {
            PlaceEditorDialog(house, request, { editRequest = null }, save, remove = { id ->
                editRequest = null
                removeRequest = id
            })
        }
    }
    removeRequest?.let { id ->
        AlertDialog(
            onDismissRequest = { removeRequest = null },
            title = { Text("Ort aus der Struktur entfernen?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(house.path(id))
                    Hint("Der Ort und seine Unterorte verschwinden aus der Objektstruktur. Einträge und Fotos bleiben erhalten. Unter „Entfernte Orte“ kannst du den Ort wiederherstellen.")
                }
            },
            confirmButton = {
                Button({ if (save(house.removePlace(id))) removeRequest = null }) { Text("Entfernen") }
            },
            dismissButton = { TextButton({ removeRequest = null }) { Text("Abbrechen") } }
        )
    }
    reportPlace?.let { id -> ObservationDialog(house, id, save, { reportPlace = null }) }
}

@Composable
private fun PlaceEditorDialog(
    house: House,
    request: PlaceEditRequest,
    dismiss: () -> Unit,
    save: (House) -> Boolean,
    remove: (Int) -> Unit
) {
    val existing = request.existingId?.let { id -> house.places.firstOrNull { it.id == id } }
    var label by remember(request.existingId) { mutableStateOf(existing?.name.orEmpty()) }
    var room by remember { mutableStateOf(existing?.kind == Kind.ROOM || request.startAsRoom) }
    var roomType by remember { mutableStateOf(existing?.roomType) }
    var areaType by remember {
        mutableStateOf(existing?.effectiveAreaType ?: StandardArea.UNIT.takeIf { existing?.kind == Kind.UNIT })
    }
    var parentId by remember { mutableStateOf(existing?.parentId ?: request.parentId) }
    val parents = remember(house.places, existing?.id) { house.parentOptions(existing?.id) }
    val hasChildren = existing != null && house.places.any { it.parentId == existing.id }
    val validName = house.availablePlaceName(label, parentId, existing?.id)

    AlertDialog(
        onDismissRequest = dismiss,
        title = { Text(if (existing == null) "Ort hinzufügen" else "Ort bearbeiten") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                PlaceOptionPicker("Übergeordneter Ort", parentId, listOf(null) + parents.map { it.id },
                    label = { id -> id?.let(house::path) ?: house.name },
                    choose = { parentId = it })
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(!room, { room = false }, { Text("Bereich") })
                    FilterChip(room, { room = true }, { Text("Raum") }, enabled = !hasChildren)
                }
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it.take(50) },
                    singleLine = true,
                    label = { Text("Bezeichnung") },
                    modifier = Modifier.testTag("place-name")
                )
                if (room) {
                    RoomPicker(roomType) { roomType = it }
                    if (parentId == null) Hint("Wähle für den Raum einen übergeordneten Bereich.")
                } else {
                    val structuralTypes = listOf(StandardArea.PROPERTY, StandardArea.BUILDING,
                        StandardArea.FLOOR, StandardArea.UNIT, StandardArea.GARDEN)
                    PlaceOptionPicker("Bereichstyp", areaType,
                        listOf(null) + structuralTypes + (StandardArea.entries - structuralTypes.toSet()),
                        label = { it?.label ?: "Ohne Typ" }, choose = { areaType = it })
                }
                if (label.isNotBlank() && !validName) Hint("Dieser Name existiert hier schon.")
                if (existing != null) {
                    TextButton({ remove(existing.id) }, Modifier.testTag("remove-place-${existing.id}")) {
                        Text("Aus der Struktur entfernen", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val kind = if (room) Kind.ROOM else areaType?.kind ?: Kind.AREA
                    val selectedRoomType = roomType.takeIf { room }
                    val selectedAreaType = areaType.takeUnless { room }
                    val changed = if (existing == null) {
                        house.addPlace(label, kind, parentId, selectedRoomType, selectedAreaType)
                    } else {
                        house.updatePlace(existing.id, label, kind, selectedRoomType, parentId, selectedAreaType)
                    }
                    if (save(changed)) dismiss()
                },
                enabled = validName && (!room || parentId != null)
            ) { Text(if (existing == null) "Hinzufügen" else "Speichern") }
        },
        dismissButton = { TextButton(onClick = dismiss) { Text("Abbrechen") } }
    )
}


@Composable
internal fun <T> PlaceOptionPicker(
    title: String,
    selected: T,
    options: List<T>,
    label: (T) -> String,
    choose: (T) -> Unit,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    var open by remember { mutableStateOf(false) }
    Box {
        OutlinedButton({ open = true }, modifier = modifier, shape = edge) {
            Text(
                if (compact) label(selected) else "$title · ${label(selected)}",
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )
        }
        DropdownMenu(open, { open = false }, modifier = Modifier.heightIn(max = 320.dp)) {
            options.forEach { option ->
                DropdownMenuItem(text = { Text(label(option)) }, onClick = {
                    open = false
                    if (option != selected) choose(option)
                })
            }
        }
    }
}


internal data class PlaceExpansion(val openIds: Set<Int>, val toggle: (Int) -> Unit)

internal fun LazyListScope.placeSections(
    house: House,
    expansion: PlaceExpansion,
    edit: (Int) -> Unit,
    inspect: (Int) -> Unit,
    content: @Composable (Place) -> Unit
) {
    items(house.walkPlaces(expanded = { it.id in expansion.openIds }), key = { (place) -> place.id }) { (place, depth) ->
        val open = place.id in expansion.openIds
        val colors = listOf(Sage, Color(0xffE7EFFA), Color(0xffF4EBDD), Color(0xffEBE8F7))
        val room = place.kind == Kind.ROOM
        val tint = if (room) Color(0xffFFF0D5) else colors[depth % colors.size]
        val kindLabel = if (room) "Raum" else "Bereich"
        val type = place.roomType?.label ?: place.effectiveAreaType?.label
        val classification = listOfNotNull(kindLabel, type).joinToString(" · ")
        Box(Modifier.fillMaxWidth()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
                shape = edge,
                border = BorderStroke(1.dp, tint)
            ) {
                Column {
                    Row(Modifier.fillMaxWidth().background(tint), verticalAlignment = Alignment.CenterVertically) {
                        Row(
                            Modifier.weight(1f).heightIn(min = 60.dp)
                                .testTag("place-section-${place.id}")
                                .semantics { stateDescription = if (open) "Aufgeklappt" else "Zugeklappt" }
                                .toggleable(value = open, role = Role.Button, onValueChange = { expansion.toggle(place.id) })
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ExpandIndicator(open)
                            Column(Modifier.weight(1f)) {
                                Heading(place.name)
                                Hint(classification)
                                val progress = house.placeProgress(place.id)
                                Hint("${progress.answered} von ${progress.total} bearbeitet" +
                                    (if (place.kind == Kind.ROOM) "" else " im Bereich") +
                                    if (progress.concerns > 0) " · ${progress.concerns} Auffälligkeiten" else "")
                                if (!open) house.placeNotes[place.id]?.report?.let { report ->
                                    val summary = (report.selectedFindings + report.note).filter { it.isNotBlank() }.joinToString(" · ")
                                    Text(summary, color = Pine, maxLines = 2,
                                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                                }
                            }
                        }
                        IconButton({ inspect(place.id) }, Modifier.testTag("inspect-place-${place.id}")
                            .semantics { contentDescription = "Prüfen: ${place.name}" }) {
                            PlaceActionIcon(edit = false)
                        }
                        IconButton({ edit(place.id) }, Modifier.testTag("edit-place-${place.id}")
                            .semantics { contentDescription = "Bearbeiten: ${place.name}" }) {
                            PlaceActionIcon(edit = true)
                        }
                    }
                    if (open) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Column(Modifier.padding(12.dp)) { content(place) }
                    }
                }
            }
            if (depth > 0) Canvas(
                Modifier.offset(y = (-14).dp).fillMaxWidth().height(14.dp)
            ) {
                for (lineDepth in 1..depth) {
                    val x = 31.dp.toPx() + (lineDepth - 1) * 12.dp.toPx()
                    drawLine(
                        color = Pine.copy(alpha = if (lineDepth == depth) 0.65f else 0.38f),
                        start = Offset(x, 0f),
                        end = Offset(x, size.height),
                        strokeWidth = if (lineDepth == depth) 2.dp.toPx() else 1.5.dp.toPx()
                    )
                }
            }
        }
    }
}


@Composable
internal fun PlaceActionIcon(edit: Boolean) {
    Canvas(Modifier.size(22.dp)) {
        fun point(x: Float, y: Float) = Offset(size.width * x, size.height * y)
        val shape = Path().apply {
            fun move(x: Float, y: Float) = moveTo(size.width * x, size.height * y)
            fun line(x: Float, y: Float) = lineTo(size.width * x, size.height * y)
            if (edit) {
                move(.15f, .85f)
                line(.21f, .62f)
                line(.68f, .15f)
                line(.85f, .32f)
                line(.38f, .79f)
                close()
            } else {
                move(.24f, .52f)
                line(.43f, .71f)
                line(.77f, .33f)
            }
        }
        val stroke = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        if (!edit) drawRoundRect(Pine, point(.10f, .10f),
            androidx.compose.ui.geometry.Size(size.width * .80f, size.height * .80f),
            androidx.compose.ui.geometry.CornerRadius(3.dp.toPx()), style = stroke)
        drawPath(shape, Pine, style = stroke)
        if (edit) drawLine(Pine, point(.56f, .27f), point(.73f, .44f), strokeWidth = stroke.width)
    }
}


@Composable
private fun AddPlaceIcon(room: Boolean) {
    Canvas(Modifier.size(24.dp)) {
        fun point(x: Float, y: Float) = Offset(size.width * x, size.height * y)
        val outline = Path().apply {
            fun move(x: Float, y: Float) = moveTo(size.width * x, size.height * y)
            fun line(x: Float, y: Float) = lineTo(size.width * x, size.height * y)
            if (room) {
                move(.11f, .86f)
                line(.11f, .15f)
                line(.56f, .15f)
                line(.56f, .86f)
                close()
            } else {
                move(.61f, .36f)
                line(.36f, .36f)
                line(.29f, .24f)
                line(.08f, .24f)
                line(.08f, .79f)
                line(.61f, .79f)
                close()
            }
        }
        val stroke = Stroke(width = 1.7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawPath(outline, Pine, style = stroke)
        if (room) drawCircle(Pine, radius = 1.dp.toPx(), center = point(.42f, .53f))
        drawLine(Pine, point(.72f, .53f), point(.96f, .53f), stroke.width, StrokeCap.Round)
        drawLine(Pine, point(.84f, .41f), point(.84f, .65f), stroke.width, StrokeCap.Round)
    }
}
