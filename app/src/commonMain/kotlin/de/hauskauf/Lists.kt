package de.hauskauf

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.*
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.isActive

@Composable
internal fun Lists(
    house: House,
    section: Section,
    choose: (Section) -> Unit,
    place: Int,
    save: (House) -> Boolean,
    photos: ((Int) -> Unit)?,
    moveTo: (Int) -> Unit,
    photoAccess: PhotoAccess? = null,
    now: () -> String = { "" },
    releasePhotoIfUnused: (String) -> Unit = {}
) {
    val tour = section == Section.Tour
    val current = house.places.find { it.id == place }
    val scoped = current != null
    val notes = current?.let { house.placeNotes[it.id] }
    val checked = if (scoped) notes?.checked.orEmpty() else house.checked
    val texts = if (scoped) notes?.texts.orEmpty() else house.texts
    val context = if (scoped) house.path(place) else "Gesamtes Haus"
    val suggested = if (tour && scoped) house.placeTourPrompts(place) else emptyList()
    val suggestedIds = suggested.map { it.id }.toSet()
    val assigned = current?.assignedPrompts.orEmpty()
    val focused = tour && scoped && suggested.isNotEmpty()
    var filter by remember(section, place) { mutableStateOf("") }
    var searchOpen by remember(section, place) { mutableStateOf(false) }
    var editing by remember(section, place, scoped) { mutableStateOf<Pair<Prompt, Int?>?>(null) }
    var reportPlace by remember(place) { mutableStateOf<Int?>(null) }
    val prompts = if (focused) suggested else {
        val group = if (tour && scoped) promptById[house.preferredPrompt(place)]?.group else null
        catalog.filter { it.id.startsWith(section.prefix) }.sortedBy { it.group != group }
    }
    val extra = if (tour && scoped) house.extraTourEntries(place, prompts.map { it.id }.toSet()) else emptyList()
    val count = (prompts + extra).distinctBy { it.id }.count {
        it.id in checked || (section.ordinal < Section.Before.ordinal && it.id in texts)
    }
    fun matches(p: Prompt): Boolean {
        val text = texts[p.id]
        val pastText = if (scoped) house.pointHistory(place, p.id).flatMap {
            listOfNotNull(
                it.text?.answer, it.text?.comment, it.text?.outcome?.label, it.text?.source?.label,
                it.text?.sourceDetail, it.text?.nextStep, it.text?.responsible, it.text?.dueDate
            )
        } else emptyList()
        return (listOfNotNull(
            p.question, p.group, p.id, text?.answer, text?.comment,
            text?.outcome?.label, text?.source?.label, text?.sourceDetail,
            text?.nextStep, text?.responsible, text?.dueDate
        ) + pastText)
            .any { it.contains(filter.trim(), true) }
    }
    Column(Modifier.fillMaxSize()) {
        if (!scoped) {
            val agent = section.ordinal >= Section.Before.ordinal
            var phasesOpen by remember { mutableStateOf(false) }
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(if (agent) "Makler" else "Inserat", style = MaterialTheme.typography.titleMedium)
                    Hint("$count/${prompts.size} " + if (agent) "gefragt" else "bearbeitet")
                }
                if (agent) Box {
                    TextButton({ phasesOpen = true }, contentPadding = PaddingValues(horizontal = 4.dp)) {
                        Text(section.title)
                        ExpandIndicator(phasesOpen, compact = true)
                    }
                    DropdownMenu(phasesOpen, { phasesOpen = false }) {
                        Section.entries.drop(Section.Before.ordinal).forEach { phase ->
                            DropdownMenuItem(text = { Text(phase.title) }, onClick = {
                                phasesOpen = false
                                choose(phase)
                            })
                        }
                    }
                }
                TextButton({ searchOpen = !searchOpen }, contentPadding = PaddingValues(horizontal = 4.dp)) {
                    Text(if (searchOpen) "Fertig" else "Suche")
                    ExpandIndicator(searchOpen, compact = true)
                }
            }
            if (searchOpen) OutlinedTextField(
                filter, { filter = it }, Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                singleLine = true, label = { Text("Fragen und Einträge suchen") }
            ) else if (filter.isNotBlank()) {
                TextButton({ filter = "" }, Modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
                    Text(filter, Modifier.weight(1f), maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                    Text("Zurücksetzen")
                }
            }
        }
        if (current != null) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f)) { Heading(current.name) }
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton({ reportPlace = place }) { Text("Befund und Notiz") }
                    if (photos != null) TextButton({ photos(place) }) { Text("Fotos") }
                }
                PhotoThumbnails(house.photosFor(place, null), photoAccess)
                house.visits.asReversed().forEach { visit ->
                    PhotoThumbnails(
                        house.photosFor(place, visit.number), photoAccess,
                        label = "Fotos · Besichtigung ${visit.number}"
                    )
                }
            }
        }
        if (scoped) Column(Modifier.padding(horizontal = 16.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    context,
                    modifier = Modifier.weight(1f),
                    color = Slate,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
                Hint("$count/${prompts.size + extra.size} " + if (section.ordinal >= 2) "gefragt" else "bearbeitet")
            }
        }
        key(section, filter, place) {
            val visible = prompts.filter(::matches)
            val focusedLabel = current?.typeLabel.orEmpty()
            val groups = if (focused) linkedMapOf("Passend für $focusedLabel" to visible)
                else visible.groupBy { it.group }.toMutableMap()
            if (extra.isNotEmpty()) {
                groups["Zusätzlich zugeordnet"] = extra.filter { it.id in assigned && matches(it) }
                groups["Weitere Fragen mit Einträgen"] = extra.filter { it.id !in assigned && matches(it) }
            }
            Box(Modifier.weight(1f)) {
                Feed(modifier = Modifier.testTag("list-feed")) {
                    if (groups.values.all { it.isEmpty() }) item {
                        Hint("Keine Fragen in dieser Auswahl.")
                    }
                    groups.forEach { (group, questions) ->
                        if (questions.isNotEmpty()) item {
                            Hint(group, Pine)
                        }
                        items(questions, key = { it.id }) { p ->
                            val done = p.id in checked
                            val entry = texts[p.id]
                            val history = if (scoped) {
                                house.pointHistory(place, p.id)
                            } else emptyList()
                            Surface(shape = edge, color = if (done) Sage else MaterialTheme.colorScheme.surface) {
                                Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp)) {
                                    Column(Modifier.fillMaxWidth().toggleable(done, role = Role.Checkbox) {
                                        save(if (scoped) house.toggleAtPlace(p.id, place) else house.toggle(p.id))
                                    }) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Checkbox(done, null)
                                            Hint(p.id, Pine, Modifier.weight(1f).padding(start = 10.dp))
                                            IconButton({ editing = p to null }, Modifier.testTag("edit-${p.id}")
                                                .semantics { contentDescription = "Antwort und Kommentar zu ${p.id} bearbeiten" }) {
                                                PlaceActionIcon(edit = true)
                                            }
                                        }
                                        Text(p.question, Modifier.fillMaxWidth().padding(bottom = 6.dp))
                                    }
                                    if (entry != null) {
                                        PointSummary(entry)
                                        PhotoThumbnails(entry.photos, photoAccess, "Fotos zu ${p.id}")
                                    }
                                    if (p.supportsYesNoQuickAnswer() && entry?.answer.isNullOrBlank()) {
                                        Row(
                                            Modifier.fillMaxWidth().padding(bottom = 2.dp),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            listOf("Ja", "Nein").forEach { answer ->
                                                FilterChip(
                                                    selected = entry?.answer == answer,
                                                    onClick = {
                                                        val updatedEntry = (entry ?: PointText()).copy(answer = answer)
                                                        save(if (scoped) house.recordAtPlace(p.id, place, updatedEntry)
                                                            else house.record(p.id, null, updatedEntry))
                                                    },
                                                    label = { Text(answer) },
                                                    modifier = Modifier.testTag("quick-card-${p.id}-${answer.lowercase()}")
                                                )
                                            }
                                        }
                                    }
                                    if (history.isNotEmpty()) {
                                        Column(Modifier.fillMaxWidth().padding(start = 52.dp, bottom = 8.dp)) {
                                            Hint("Frühere Besichtigungsergebnisse", Pine)
                                            history.forEach { previous ->
                                                Column(Modifier.fillMaxWidth()) {
                                                    Row(
                                                        Modifier.fillMaxWidth(),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Checkbox(
                                                            previous.checked,
                                                            onCheckedChange = {
                                                                save(house.toggleAtVisit(p.id, place, previous.visitNumber))
                                                            }
                                                        )
                                                        Hint(
                                                            "Besichtigung ${previous.visitNumber} · ${previous.date}",
                                                            Pine,
                                                            modifier = Modifier.weight(1f)
                                                        )
                                                        TextButton({ editing = p to previous.visitNumber }) {
                                                            Text("Ändern")
                                                        }
                                                    }
                                                    previous.text?.let {
                                                        Column(Modifier.padding(bottom = 2.dp)) {
                                                            PointSummary(it)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    if (scoped && p.id !in suggestedIds) {
                                        val pinned = p.id in assigned
                                        FilterChip(pinned, { save(house.togglePromptAssignment(place, p.id)) },
                                            { Text(if (pinned) "Dem Ort zugeordnet" else "Dem Ort zuordnen") },
                                            modifier = Modifier.testTag("assign-${p.id}"))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        if (tour && scoped) {
            val route = house.walkPlaces().map { it.first }
            val index = route.indexOfFirst { it.id == place }
            val previous = route.getOrNull(index - 1)
            val next = route.getOrNull(index + 1)
            HorizontalDivider()
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton({ previous?.let { moveTo(it.id) } }, enabled = previous != null) { Text("‹ Voriger Ort") }
                Hint("${index + 1} / ${route.size}")
                TextButton({ next?.let { moveTo(it.id) } }, enabled = next != null) { Text("Nächster Ort ›") }
            }
        }
    }
    editing?.let { (prompt, visitNumber) ->
        val savedEntry = if (visitNumber != null) {
            house.visits.firstOrNull { it.number == visitNumber }?.texts?.get(place)?.get(prompt.id)
        } else texts[prompt.id]
        val editorContext = if (visitNumber != null) {
            "Besichtigung $visitNumber · ${house.path(place)}"
        } else context
        PointEditor(
            prompt, editorContext, savedEntry ?: PointText(), { editing = null },
            photoAccess = photoAccess, now = now, releaseIfUnused = releasePhotoIfUnused
        ) { text, _ ->
            val updated = if (visitNumber != null) {
                house.recordAtVisit(prompt.id, place, visitNumber, text)
            } else if (scoped) house.recordAtPlace(prompt.id, place, text)
            else house.record(prompt.id, null, text)
            val saved = save(updated)
            if (saved) editing = null
            saved
        }
    }
    reportPlace?.let { id ->
        ObservationDialog(house, id, save, { reportPlace = null })
    }
}

@Composable
internal fun PointSummary(entry: PointText) {
    if (entry.outcome != ReviewOutcome.NOT_REVIEWED) {
        Hint("Prüfergebnis · ${entry.outcome.label}", Pine)
    } else if (entry.answer.isNotBlank() || entry.comment.isNotBlank()) {
        Hint("Prüfergebnis · noch offen")
    }
    if (entry.answer.isNotBlank()) {
        Hint("Antwort", Pine)
        Text(entry.answer)
    }
    if (entry.comment.isNotBlank()) {
        Hint("Mein Kommentar", Pine)
        Text(entry.comment)
    }
    if (entry.source != InformationSource.UNSPECIFIED) {
        Hint("Quelle · ${entry.source.label}", Pine)
    }
    if (entry.sourceDetail.isNotBlank()) {
        Hint("Quelle oder Beleg: ${entry.sourceDetail}")
    }
    if (entry.nextStep.isNotBlank()) Hint("Noch benötigt: ${entry.nextStep}")
    if (entry.responsible.isNotBlank()) Hint("Ansprechperson: ${entry.responsible}")
    if (entry.dueDate.isNotBlank()) Hint("Gewünscht bis: ${entry.dueDate}")
    if (entry.followUpDone) Hint("Nachverfolgung abgeschlossen", Pine)
    entry.estimatedCost.takeIf { it.isNotBlank() }?.let { Hint("Grobe Kosten · $it") }
    if (entry.specialistReview) Hint("Fachprüfung empfohlen", Pine)
}

@Composable
internal fun PointEditor(
    prompt: Prompt,
    context: String,
    entry: PointText,
    cancel: () -> Unit,
    checked: Boolean? = null,
    photoAccess: PhotoAccess? = null,
    now: () -> String = { "" },
    releaseIfUnused: (String) -> Unit = {},
    save: (PointText, Boolean?) -> Boolean
) {
    var answer by remember { mutableStateOf(entry.answer) }
    var comment by remember { mutableStateOf(entry.comment) }
    var outcome by remember { mutableStateOf(entry.outcome) }
    var source by remember { mutableStateOf(entry.source) }
    var sourceDetail by remember { mutableStateOf(entry.sourceDetail) }
    var nextStep by remember { mutableStateOf(entry.nextStep) }
    var responsible by remember { mutableStateOf(entry.responsible) }
    var dueDate by remember { mutableStateOf(entry.dueDate) }
    var followUpDone by remember { mutableStateOf(entry.followUpDone) }
    var photos by remember(entry) { mutableStateOf(entry.photos) }
    var priority by remember(entry) { mutableStateOf(entry.priority) }
    var estimatedCost by remember(entry) { mutableStateOf(entry.estimatedCost) }
    var specialistReview by remember(entry) { mutableStateOf(entry.specialistReview) }
    val editorScope = rememberCoroutineScope()
    var photoPermission by remember { mutableStateOf(false) }
    var photoFailure by remember { mutableStateOf(false) }
    var detailsOpen by remember { mutableStateOf(false) }
    var followUpOpen by remember { mutableStateOf(
        entry.nextStep.isNotBlank() || entry.responsible.isNotBlank() || entry.dueDate.isNotBlank() || entry.followUpDone
    ) }
    var done by remember { mutableStateOf(checked ?: false) }
    fun addPhoto(reference: String): Boolean {
        if (!editorScope.isActive) return false
        photos = (photos + PhotoLink(reference, now())).distinctBy { it.reference }
        return true
    }
    fun cancelEditor() {
        photos.filterNot { selected -> entry.photos.any { it.reference == selected.reference } }
            .forEach { releaseIfUnused(it.reference) }
        cancel()
    }
    BoxWithConstraints {
    AlertDialog(onDismissRequest = ::cancelEditor,
        title = { Heading("${prompt.id} · Eintrag") },
        text = {
            Column(
                Modifier.heightIn(max = maxHeight * 0.62f)
                    .verticalScroll(rememberScrollState())
                    .testTag("point-editor-scroll-content"),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Hint(context)
                Text(prompt.question)
                if (prompt.supportsYesNoQuickAnswer() && answer.isBlank()) {
                    Hint("Schnellantwort")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = answer == "Ja",
                            onClick = { answer = "Ja" },
                            label = { Text("Ja") },
                            modifier = Modifier.testTag("quick-answer-yes")
                        )
                        FilterChip(
                            selected = answer == "Nein",
                            onClick = { answer = "Nein" },
                            label = { Text("Nein") },
                            modifier = Modifier.testTag("quick-answer-no")
                        )
                    }
                }
                OutlinedTextField(answer, { answer = it }, Modifier.fillMaxWidth().testTag("answer"),
                    minLines = 2, maxLines = 5, label = { Text("Antwort") })
                OutlinedTextField(comment, { comment = it }, Modifier.fillMaxWidth().testTag("comment"),
                    minLines = 2, maxLines = 5, label = { Text("Mein Kommentar") })
                Hint("Prüfergebnis")
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    ReviewOutcome.entries.forEach { option ->
                        FilterChip(
                            selected = outcome == option,
                            onClick = { outcome = option },
                            label = { Text(option.label) },
                            modifier = Modifier.testTag("outcome-${option.name.lowercase()}")
                        )
                    }
                }
                TextButton({ detailsOpen = !detailsOpen }) {
                    Text("Weitere Angaben")
                    ExpandIndicator(detailsOpen, compact = true)
                }
                if (detailsOpen) {
                    Hint("Auffälligkeit einschätzen")
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        IssuePriority.entries.forEach { option ->
                            FilterChip(priority == option, { priority = option }, { Text(option.label) })
                        }
                    }
                    OutlinedTextField(
                        estimatedCost,
                        { estimatedCost = it.take(100) },
                        Modifier.fillMaxWidth(),
                        label = { Text("Grobe Kosten") },
                        placeholder = { Text("z. B. 8.000–12.000 € oder noch offen") },
                        singleLine = true
                    )
                    Row(
                        Modifier.fillMaxWidth().toggleable(specialistReview, role = Role.Checkbox) {
                            specialistReview = it
                        },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(specialistReview, onCheckedChange = null)
                        Text("Fachperson soll das prüfen")
                    }
                    Hint("Herkunft der Information")
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        InformationSource.entries.forEach { option ->
                            FilterChip(
                                selected = source == option,
                                onClick = { source = option },
                                label = { Text(option.label) },
                                modifier = Modifier.testTag("source-${option.name.lowercase()}")
                            )
                        }
                    }
                    OutlinedTextField(
                        sourceDetail, { sourceDetail = it.take(1000) }, Modifier.fillMaxWidth().testTag("source-detail"),
                        singleLine = true, label = { Text("Quelle oder Beleg") },
                        placeholder = { Text("z. B. Exposé, Seite 3") }
                    )
                    TextButton({ followUpOpen = !followUpOpen }) {
                        Text(if (followUpOpen) "Nachverfolgung ausblenden" else "Offenen Punkt nachhalten")
                    }
                    if (followUpOpen) {
                        OutlinedTextField(
                            nextStep, { nextStep = it.take(1000) }, Modifier.fillMaxWidth().testTag("followup-request"),
                            label = { Text("Was fehlt noch?") }, placeholder = { Text("z. B. Prüfbericht zur Heizung") }
                        )
                        OutlinedTextField(
                            responsible, { responsible = it.take(200) }, Modifier.fillMaxWidth().testTag("followup-owner"),
                            label = { Text("Wer klärt das?") }, placeholder = { Text("z. B. Verkäuferseite") }
                        )
                        OutlinedTextField(
                            dueDate, { dueDate = it.take(40) }, Modifier.fillMaxWidth().testTag("followup-date"),
                            label = { Text("Bis wann?") }, placeholder = { Text("z. B. 15.01.2027") }, singleLine = true
                        )
                        Row(
                            Modifier.fillMaxWidth().toggleable(followUpDone, role = Role.Checkbox) { followUpDone = it },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(followUpDone, onCheckedChange = null)
                            Text("Nachverfolgung abgeschlossen")
                        }
                    }
                }
                photoAccess?.let { access ->
                    Hint("Fotos nur zu diesem Prüfkriterium")
                    access.storageHint?.let { Hint(it) }
                    Row(
                        Modifier.fillMaxWidth().toggleable(photoPermission, role = Role.Checkbox) {
                            photoPermission = it
                        },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(photoPermission, onCheckedChange = null)
                        Text("Die Erlaubnis für diese Fotos liegt vor.")
                    }
                    Button(enabled = photoPermission, onClick = {
                        photoPermission = false
                        photoFailure = false
                        access.choose(::addPhoto, { photoFailure = true })
                    }) { Text("Foto zum Kriterium auswählen") }
                    access.capture?.let { capture ->
                        Button(enabled = photoPermission, onClick = {
                            photoPermission = false
                            photoFailure = false
                            capture(::addPhoto, { photoFailure = true })
                        }) { Text("Kriterium fotografieren") }
                    }
                    if (photoFailure) Hint("Das Foto konnte nicht verknüpft werden.")
                    PhotoThumbnails(photos, access, "Fotos zu ${prompt.id}")
                    photos.forEachIndexed { index, photo ->
                        OutlinedTextField(
                            photo.caption,
                            { caption -> photos = photos.map {
                                if (it.reference == photo.reference) it.copy(caption = caption.take(300)) else it
                            } },
                            Modifier.fillMaxWidth(),
                            label = { Text("Beschreibung Foto ${index + 1}") },
                            singleLine = true
                        )
                        TextButton({
                            photos = photos.filterNot { it.reference == photo.reference }
                            if (entry.photos.none { it.reference == photo.reference }) releaseIfUnused(photo.reference)
                        }) {
                            Text("Foto entfernen")
                        }
                    }
                }
                if (checked == null) {
                    Hint("Der Haken steht nur für bearbeitet. Ergebnis und Quelle hältst du getrennt fest.")
                } else {
                    Row(
                        Modifier.fillMaxWidth().toggleable(done, role = Role.Checkbox) { done = it },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(done, onCheckedChange = null)
                        Text("Frage bearbeitet")
                    }
                }
            }
        },
        confirmButton = {
            Button({
                val updated = PointText(
                    answer, comment, outcome, source, sourceDetail.trim(), nextStep.trim(),
                    responsible.trim(), dueDate.trim(), followUpDone, photos,
                    priority, estimatedCost.trim(), specialistReview
                )
                if (save(updated, done.takeIf { checked != null })) {
                    entry.photos.filterNot { old -> photos.any { it.reference == old.reference } }
                        .forEach { releaseIfUnused(it.reference) }
                }
            }) {
                Text("Speichern")
            }
        },
        dismissButton = { TextButton(::cancelEditor) { Text("Abbrechen") } })
    }
}
