package de.hauskauf

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json

private val backupJson = Json { prettyPrint = true; encodeDefaults = true }

@kotlinx.serialization.Serializable
private data class BundleManifest(val formatVersion: Int, val house: House)

internal fun House.bundleCopy(photoPaths: Map<String, String>): House {
    fun List<PhotoLink>.mapped() = mapNotNull { photo ->
        photoPaths[photo.reference]?.let { path -> photo.copy(reference = path) }
    }
    fun Map<String, PointText>.mapped() = mapValues { (_, text) -> text.copy(photos = text.photos.mapped()) }
    return copy(
        objectPhotos = objectPhotos.mapped(),
        documents = documents.map { it.copy(reference = "", locationHint = "") },
        texts = texts.mapped(),
        placeNotes = placeNotes.mapValues { (_, notes) ->
            notes.copy(photos = notes.photos.mapped(), texts = notes.texts.mapped())
        },
        visits = visits.map { visit ->
            visit.copy(
                photos = visit.photos.mapValues { (_, photos) -> photos.mapped() },
                texts = visit.texts.mapValues { (_, texts) -> texts.mapped() }
            )
        }
    )
}

internal data class ProtocolItem(
    val title: String,
    val lines: List<String> = emptyList(),
    val metadata: String? = null,
    val subsection: String? = null,
    val photos: List<PhotoLink> = emptyList(),
    val finding: Boolean = false,
    val pending: Boolean = false,
    val cost: Boolean = false
)
internal data class ProtocolSection(
    val title: String,
    val items: List<ProtocolItem>,
    val photoLinks: List<PhotoLink> = emptyList(),
    val photoLabel: String = "Fotos am Ort"
)

private fun CostEstimate.hasContent(): Boolean =
    work.isNotBlank() || estimate.isNotBlank() || basis.isNotBlank()

private fun PointText.reportDetails(commentLabel: String = "Kommentar"): List<String> = listOfNotNull(
    answer.takeIf { it.isNotBlank() }?.let { "Antwort: $it" },
    comment.takeIf { it.isNotBlank() }?.let { "$commentLabel: $it" },
    source.takeIf { it != InformationSource.UNSPECIFIED }?.let { "Quelle: ${it.label}" },
    sourceDetail.takeIf { it.isNotBlank() }?.let { "Quelle oder Beleg: $it" },
    priority.label.takeIf { outcome == ReviewOutcome.CONCERN || outcome == ReviewOutcome.UNCLEAR }
        ?.let { "Dringlichkeit: $it" },
    estimatedCost.takeIf { it.isNotBlank() }?.let { "Grobe Kosten: $it" },
    "Fachprüfung empfohlen".takeIf { specialistReview }
)

internal data class ObjectProtocol(val objectName: String, val sections: List<ProtocolSection>) {
    fun asText(): String = buildString {
        appendLine("Objektprotokoll · $objectName")
        sections.forEach { section ->
            appendLine()
            appendLine(section.title)
            section.photoLinks.forEachIndexed { index, photo ->
                appendLine("${section.photoLabel}: Fotoquelle ${index + 1}" +
                    photo.caption.takeIf { it.isNotBlank() }?.let { " · $it" }.orEmpty() +
                    " · Erlaubnis bestätigt am ${photo.permissionConfirmedAt}")
            }
            var previousSubsection: String? = null
            section.items.forEach { item ->
                val subsection = item.subsection
                if (subsection != null && subsection != previousSubsection) {
                    appendLine(subsection)
                }
                previousSubsection = subsection
                if (item.title.isNotBlank()) appendLine(item.title)
                item.metadata?.let { appendLine(it) }
                item.lines.forEach { appendLine(it) }
                item.photos.forEachIndexed { index, photo ->
                    appendLine("Fotoquelle ${index + 1}" +
                        photo.caption.takeIf { it.isNotBlank() }?.let { " · $it" }.orEmpty() +
                        " · Erlaubnis bestätigt am ${photo.permissionConfirmedAt}")
                }
            }
        }
    }.trimEnd()

    fun asMarkdown(photoPaths: Map<String, String> = emptyMap()): String = buildString {
        appendLine("# Objektprotokoll · $objectName")
        sections.forEach { section ->
            appendLine()
            appendLine("## ${section.title}")
            section.photoLinks.forEachIndexed { index, photo ->
                appendLine("- ${section.photoLabel}: Fotoquelle ${index + 1}" +
                    photo.caption.takeIf { it.isNotBlank() }?.let { " · $it" }.orEmpty() +
                    " · Erlaubnis bestätigt am ${photo.permissionConfirmedAt}" +
                    photoPaths[photo.reference]?.let { " · [Bild öffnen](<$it>)" }.orEmpty())
            }
            var previousSubsection: String? = null
            section.items.forEach { item ->
                if (item.subsection != null && item.subsection != previousSubsection) {
                    appendLine()
                    appendLine("### ${item.subsection}")
                }
                previousSubsection = item.subsection
                if (item.title.isNotBlank()) appendLine("**${item.title}**")
                item.metadata?.let { appendLine("_${it}_") }
                item.lines.forEach { appendLine("- $it") }
                item.photos.forEachIndexed { index, photo ->
                    appendLine("- Fotoquelle ${index + 1}" +
                        photo.caption.takeIf { it.isNotBlank() }?.let { " · $it" }.orEmpty() +
                        " · Erlaubnis bestätigt am ${photo.permissionConfirmedAt}" +
                        photoPaths[photo.reference]?.let { " · [Bild öffnen](<$it>)" }.orEmpty())
                }
            }
        }
    }.trimEnd()

    fun jumpTargets(): List<ProtocolJumpTarget> {
        var nextItemIndex = 1 // The protocol title and actions occupy the first lazy item.
        return sections.map { section ->
            val target = ProtocolJumpTarget(section.title, nextItemIndex)
            nextItemIndex += 1 // Section heading.
            if (section.photoLinks.isNotEmpty()) nextItemIndex += 1
            var previousSubsection: String? = null
            section.items.forEach { entry ->
                if (entry.subsection != null && entry.subsection != previousSubsection) nextItemIndex += 1
                previousSubsection = entry.subsection
                nextItemIndex += 1
            }
            target
        }
    }
}

internal data class ProtocolJumpTarget(val title: String, val itemIndex: Int)

internal enum class ProtocolFilter(val label: String) {
    ALL("Alles"), FINDINGS("Auffälligkeiten"), OPEN("Offene Punkte"), COSTS("Kosten")
}

internal fun ObjectProtocol.filtered(filter: ProtocolFilter, query: String): ObjectProtocol {
    val needle = query.trim()
    val filtered = sections.mapNotNull { section ->
        val sectionMatches = needle.isNotEmpty() && (section.title.contains(needle, ignoreCase = true) ||
            section.photoLinks.any { it.caption.contains(needle, ignoreCase = true) })
        val entries = section.items.filter { item ->
            val matchesFilter = when (filter) {
                ProtocolFilter.ALL -> true
                ProtocolFilter.FINDINGS -> item.finding
                ProtocolFilter.OPEN -> item.pending
                ProtocolFilter.COSTS -> item.cost
            }
            matchesFilter && (needle.isEmpty() || sectionMatches || listOfNotNull(
                item.title, item.metadata, item.subsection
            ).plus(item.lines).any { it.contains(needle, ignoreCase = true) } ||
                item.photos.any { it.caption.contains(needle, ignoreCase = true) })
        }
        if (entries.isNotEmpty() || (sectionMatches && filter == ProtocolFilter.ALL) ||
            (filter == ProtocolFilter.ALL && needle.isEmpty() && section.photoLinks.isNotEmpty())) {
            section.copy(items = entries, photoLinks = if (filter == ProtocolFilter.ALL) section.photoLinks else emptyList())
        }
        else null
    }
    return copy(sections = filtered)
}

internal val PointText.isFinding get() = outcome in setOf(
    ReviewOutcome.CONCERN, ReviewOutcome.UNCLEAR, ReviewOutcome.INACCESSIBLE
)

internal val PointText.needsClarification get() = !followUpDone && (
    nextStep.isNotBlank() || responsible.isNotBlank() || dueDate.isNotBlank() ||
    outcome == ReviewOutcome.UNCLEAR || outcome == ReviewOutcome.INACCESSIBLE ||
    estimatedCost.isNotBlank() || specialistReview ||
    (outcome == ReviewOutcome.NOT_REVIEWED && (answer.isNotBlank() || comment.isNotBlank() ||
        source != InformationSource.UNSPECIFIED || sourceDetail.isNotBlank()))
)

private fun House.buyerOverview(): ProtocolSection {
    val items = buildList {
        val profileDetails = listOfNotNull(
            profile.address.takeIf { it.isNotBlank() }?.let { "Adresse: $it" },
            profile.listingLink.takeIf { it.isNotBlank() }?.let { "Inserat: $it" },
            profile.purchasePrice.takeIf { it.isNotBlank() }?.let { "Kaufpreis: $it" },
            profile.buildYear.takeIf { it.isNotBlank() }?.let { "Baujahr: $it" },
            profile.livingArea.takeIf { it.isNotBlank() }?.let { "Wohnfläche: $it" },
            profile.landArea.takeIf { it.isNotBlank() }?.let { "Grundstück: $it" },
            profile.rooms.takeIf { it.isNotBlank() }?.let { "Zimmer: $it" },
            profile.energyClass.takeIf { it.isNotBlank() }?.let { "Energieklasse: $it" },
            profile.heating.takeIf { it.isNotBlank() }?.let { "Heizung: $it" },
            profile.renovationStatus.takeIf { it.isNotBlank() }?.let { "Sanierungsstand: $it" },
            profile.agent.takeIf { it.isNotBlank() }?.let { "Makler: $it" },
            profile.contact.takeIf { it.isNotBlank() }?.let { "Kontakt: $it" },
            profile.impression.takeIf { it.isNotBlank() }?.let { "Eindruck: $it" }
        )
        add(ProtocolItem("Objektsteckbrief", profileDetails.ifEmpty { listOf("Noch keine Objektdaten eingetragen.") }))
        add(ProtocolItem("Unterlagen", documents.map { "${it.status.label} · ${it.title}" +
            it.locationHint.takeIf(String::isNotBlank)?.let { hint -> " · $hint" }.orEmpty() +
            it.note.takeIf { note -> note.isNotBlank() }?.let { note -> " · $note" }.orEmpty() }))
        add(ProtocolItem(
            "Persönliche Muss-Kriterien",
            mustCriteria.filter { it.title.isNotBlank() }
                .map { "${it.status.label} · ${it.title}" }
                .ifEmpty { listOf("Noch keine Muss-Kriterien eingetragen.") }
        ))

        val flaggedEntries = catalogEntries().flatMap { (id, entries) ->
            entries.flatMap entryLoop@{ entry ->
                val text = entry.text ?: return@entryLoop emptyList()
                val outcome = text.outcome
                val isFlagged = text.isFinding
                val isUnresolved = text.needsClarification
                if (!isFlagged && !isUnresolved) return@entryLoop emptyList()
                val location = entry.previousPath?.takeIf { entry.visitNumber != null }
                    ?: entry.placeId?.let { path(it) }
                    ?: "Gesamtes Objekt"
                val visit = entry.visitNumber?.let { " · Termin $it" }.orEmpty()
                val result = when {
                    outcome != ReviewOutcome.NOT_REVIEWED -> outcome.label
                    else -> "Noch nicht bewertet"
                }
                val progress = if (entry.checked) "Frage bearbeitet" else "Noch nicht abgehakt"
                val title = "$id · ${promptById[id]?.question ?: "Prüfkriterium nicht verfügbar"}"
                val details = text.reportDetails()
                buildList {
                    if (isFlagged) add(ProtocolItem(
                        title,
                        details + listOfNotNull("Nachverfolgung abgeschlossen".takeIf { text.followUpDone }),
                        metadata = "$result · $progress · $location$visit",
                        subsection = "Befunde"
                    ))
                    if (isUnresolved) add(ProtocolItem(
                        title,
                        details + listOfNotNull(
                            text.nextStep.takeIf { it.isNotBlank() }?.let { "Noch benötigt: $it" },
                            text.responsible.takeIf { it.isNotBlank() }?.let { "Ansprechperson: $it" },
                            text.dueDate.takeIf { it.isNotBlank() }?.let { "Gewünscht bis: $it" }
                        ),
                        metadata = "$result · $progress · $location$visit",
                        subsection = "Offene Klärungen"
                    ))
                }
            }
        }
        val placeFindings = placeNotes.mapNotNull { (placeId, notes) ->
            val report = notes.report ?: return@mapNotNull null
            val findings = report.selectedFindings.filterNot { it == "Unauffällig" }
            if (findings.isEmpty() && report.note.isBlank()) return@mapNotNull null
            ProtocolItem(
                "Befund · ${path(placeId)}",
                findings + listOfNotNull(report.note.takeIf { it.isNotBlank() }),
                subsection = "Befunde"
            )
        }
        val pastFindings = visits.flatMap { visit ->
            visit.reports.mapNotNull { (placeId, report) ->
                if (report.finding == Finding.NORMAL && report.note.isBlank()) return@mapNotNull null
                val location = visit.placePaths[placeId] ?: path(placeId)
                ProtocolItem(
                    "Befund · $location · Termin ${visit.number}",
                    listOfNotNull(report.finding.label.takeIf { report.finding != Finding.NORMAL },
                        report.note.takeIf { it.isNotBlank() }),
                    subsection = "Befunde"
                )
            }
        }
        val openQuestions = questions.filterNot { it.done }.map { question ->
            val dueDate = question.dueDate.takeIf { it.isNotBlank() }?.let { " · bis $it" }.orEmpty()
            ProtocolItem(
                "Rückfrage · ${path(question.placeId)}$dueDate",
                listOfNotNull(
                    question.requestDetail.takeIf { it.isNotBlank() },
                    question.concern.question,
                    "Ansprechperson: ${question.responsible.ifBlank { "noch offen" }}"
                ),
                subsection = "Offene Klärungen"
            )
        }
        val findings = placeFindings + pastFindings + flaggedEntries.filter { it.subsection == "Befunde" }
        val openClarifications = flaggedEntries.filter { it.subsection == "Offene Klärungen" } + openQuestions
        if (findings.isEmpty()) {
            add(ProtocolItem(
                "",
                listOf("Keine Befunde erfasst. Das ist keine Zustandsbewertung des Hauses."),
                subsection = "Befunde"
            ))
        } else {
            addAll(findings.map { it.copy(finding = true) })
        }
        if (openClarifications.isEmpty()) {
            add(ProtocolItem("", listOf("Keine offenen Klärungen erfasst."), subsection = "Offene Klärungen"))
        } else {
            addAll(openClarifications.map { it.copy(pending = true) })
        }

        add(ProtocolItem(
            "Erwartete Arbeiten und Kosten",
            costEstimates.filter { it.hasContent() }.map { item ->
                val estimate = item.estimate.ifBlank { "Kostenschätzung offen" }
                val basis = item.basis.takeIf { it.isNotBlank() }?.let { " · Grundlage: $it" }.orEmpty()
                val location = item.placeId?.let { " · ${path(it)}" }.orEmpty()
                val criterion = item.promptId?.takeIf { id -> id in promptById }?.let { id ->
                    " · $id ${promptById.getValue(id).question}"
                }.orEmpty()
                "${item.work.ifBlank { "Arbeit noch zu benennen" }} · $estimate$basis$location$criterion"
            }.ifEmpty { listOf("Noch keine Arbeiten oder Kostenschätzungen eingetragen.") },
            cost = costEstimates.any { it.hasContent() }
        ))
    }
    return ProtocolSection("Kaufüberblick", items)
}

internal fun House.protocol(): ObjectProtocol {
    val criteria = catalogEntries().flatMap { (id, entries) -> entries.map { id to it } }
        .groupBy { (_, entry) -> entry.placeId to entry.visitNumber }
    val sections = buildList {
        add(buyerOverview())
        fun addSection(
            title: String, placeId: Int?, visitNumber: Int? = null,
            findings: Collection<String> = emptyList(), note: String = "", photos: List<PhotoLink> = emptyList()
        ) {
            val items = buildList {
                if (findings.isNotEmpty()) add(ProtocolItem("Befund", findings.toList(), subsection = "Befunde", finding = findings.any { it != "Unauffällig" && it != Finding.NORMAL.label }))
                if (note.isNotBlank()) add(ProtocolItem("Notiz", listOf(note), subsection = "Befunde"))
                criteria[placeId to visitNumber].orEmpty().sortedBy { it.first }.forEach { (id, entry) ->
                val lines = buildList {
                        if (entry.checked) add("Frage bearbeitet")
                        entry.text?.outcome?.takeIf { it != ReviewOutcome.NOT_REVIEWED }
                            ?.let { add("Prüfergebnis: ${it.label}") }
                        entry.text?.let { addAll(it.reportDetails("Mein Kommentar")) }
                        entry.text?.nextStep?.takeIf { it.isNotBlank() }?.let { add("Noch benötigt: $it") }
                        entry.text?.responsible?.takeIf { it.isNotBlank() }?.let { add("Ansprechperson: $it") }
                        entry.text?.dueDate?.takeIf { it.isNotBlank() }?.let { add("Gewünscht bis: $it") }
                        if (entry.text?.followUpDone == true) add("Nachverfolgung abgeschlossen")
                    }
                    val issue = entry.text?.isFinding == true
                    val unresolved = entry.text?.needsClarification == true
                    add(ProtocolItem(
                        "$id · ${promptById[id]?.question.orEmpty()}", lines,
                        subsection = when {
                            issue -> "Befunde"
                            unresolved -> "Offene Klärungen"
                            else -> null
                        },
                        photos = entry.text?.photos.orEmpty(), finding = issue, pending = unresolved,
                        cost = !entry.text?.estimatedCost.isNullOrBlank()
                    ))
                }
                if (photos.isNotEmpty()) add(ProtocolItem("Fotoquellen", photos.mapIndexed { index, photo ->
                    "Foto ${index + 1}" + photo.caption.takeIf { it.isNotBlank() }?.let { " · $it" }.orEmpty() +
                        " · Erlaubnis bestätigt am ${photo.permissionConfirmedAt}"
                }, subsection = "Fotos"))
            }
            if (items.isNotEmpty() || photos.isNotEmpty()) add(ProtocolSection(
                title,
                items,
                photos,
                visitNumber?.let { "Fotos · Besichtigung $it" } ?: "Fotos am Ort"
            ))
        }

        addSection("Gesamtes Objekt", null, photos = objectPhotos)
        val currentPlaces = walkPlaces().map { it.first }
        val visibleIds = currentPlaces.map { it.id }.toSet()
        val ordered = currentPlaces + places.filter { it.id !in visibleIds }
        ordered.forEach { place ->
            val path = path(place.id)
            val title = if (place.id in visibleIds) path else "$path · Aus der Struktur entfernt"
            val notes = placeNotes[place.id]
            addSection(title, place.id, findings = notes?.report?.selectedFindings.orEmpty(),
                note = notes?.report?.note.orEmpty(), photos = notes?.photos.orEmpty())
            visits.forEach { visit ->
                val report = visit.reports[place.id]
                val visitPath = visit.placePaths[place.id] ?: path
                addSection("$visitPath · Besichtigung ${visit.number} · ${visit.date}", place.id, visit.number,
                    findings = listOfNotNull(report?.finding?.label), note = report?.note.orEmpty(),
                    photos = visit.photos[place.id].orEmpty())
            }
            val followUps = questions.filter { it.placeId == place.id }
            if (followUps.isNotEmpty()) {
                add(ProtocolSection("$title · Rückfragen", followUps.map { question ->
                    val state = if (question.done) "Geklärt" else "Offen"
                    ProtocolItem("$state · ${question.concern.question}",
                        listOfNotNull(
                            question.requestDetail.takeIf { it.isNotBlank() }?.let { "Noch benötigt: $it" },
                            "Ansprechperson: ${question.responsible.ifBlank { "noch offen" }}",
                            question.dueDate.takeIf { it.isNotBlank() }?.let { "Gewünscht bis: $it" }
                        ) + question.replies.map { "${it.date} · ${it.text}" }, pending = !question.done)
                }))
            }
        }
    }
    return ObjectProtocol(name, sections)
}

@Composable
internal fun ProtocolPage(
    house: House,
    save: (House) -> Boolean,
    copyText: ((String) -> Boolean)?,
    photoAccess: PhotoAccess? = null,
    journal: Journal,
    documentAccess: DocumentAccess? = null,
    backupAccess: BackupAccess? = null,
    printReport: ((String) -> Boolean)? = null,
    storageStatus: String? = null,
    restoreJournal: (Journal) -> Boolean
) {
    val report = remember(house) { house.protocol() }
    var confirmCopy by remember { mutableStateOf(false) }
    var markdownCopy by remember { mutableStateOf(false) }
    var copyResult by remember { mutableStateOf<String?>(null) }
    var editingOverview by remember { mutableStateOf(false) }
    var showSectionPicker by remember { mutableStateOf(false) }
    var showComparison by remember { mutableStateOf(false) }

    var showBundleExport by remember { mutableStateOf(false) }
    var backupFailure by remember { mutableStateOf(false) }
    var controlsOpen by remember { mutableStateOf(false) }
    var searchText by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(ProtocolFilter.ALL) }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val displayedReport = remember(report, filter, searchText) { report.filtered(filter, searchText) }
    val jumpTargets = remember(displayedReport) { displayedReport.jumpTargets() }
    val currentSection = jumpTargets.lastOrNull { it.itemIndex <= listState.firstVisibleItemIndex }?.title
        ?: "Kaufüberblick"

    SelectionContainer {
        Column(Modifier.fillMaxSize()) {
            Surface(color = Sage) {
                Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Text(currentSection, Modifier.weight(1f), color = Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    TextButton(
                        onClick = { showSectionPicker = true },
                        enabled = jumpTargets.isNotEmpty(),
                        modifier = Modifier.testTag("protocol-jump-button")
                    ) {
                        Text("Springen")
                        ExpandIndicator(showSectionPicker, compact = true)
                    }
                }
            }
            Feed(modifier = Modifier.weight(1f).testTag("protocol-feed"), state = listState) {
                item {
                    Sheet(Sage) {
                        Heading("Objektprotokoll")
                        storageStatus?.let { Hint(it) }
                        FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                            listOf(ProtocolFilter.FINDINGS, ProtocolFilter.OPEN, ProtocolFilter.COSTS).forEach { option ->
                                FilterChip(filter == option, {
                                    filter = if (filter == option) ProtocolFilter.ALL else option
                                }, { Text(when (option) {
                                    ProtocolFilter.FINDINGS -> "Befunde"
                                    ProtocolFilter.OPEN -> "Offen"
                                    else -> "Kosten"
                                }) })
                            }
                        }
                        TextButton({ editingOverview = true }, Modifier.testTag("edit-buyer-overview")) {
                            Text("Kaufüberblick bearbeiten")
                        }
                        if (copyText != null && report.sections.isNotEmpty()) {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Button({ markdownCopy = false; confirmCopy = true }) { Text("Text kopieren") }
                                TextButton({ markdownCopy = true; confirmCopy = true }) { Text("Markdown kopieren") }
                            }
                        }
                        printReport?.let { print ->
                            TextButton({
                                copyResult = if (print(report.asText())) "Druckdialog geöffnet."
                                else "Der Druckdialog konnte nicht geöffnet werden."
                            }) { Text("Drucken oder als PDF sichern") }
                        }
                        if (journal.houses.size > 1) TextButton({ showComparison = true }) {
                            Text("Objekte vergleichen")
                        }
                        backupAccess?.let { access ->
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                TextButton({
                                    backupFailure = false
                                    val content = backupJson.encodeToString(Journal.serializer(), journal)
                                    access.save("hauskauf-sicherung.json", content) { backupFailure = true }
                                }) { Text("Hausakte sichern") }
                                RestoreAction(access, restoreJournal)
                            }
                            if (access.saveArchive != null && photoAccess != null) {
                                TextButton({ backupFailure = false; showBundleExport = true }) {
                                    Text("Objektpaket als ZIP")
                                }
                            }
                            Hint("Die JSON-Sicherung enthält die Hausakte und Verweise. Originalfotos und verknüpfte Unterlagen bleiben am bisherigen Speicherort.")
                            if (backupFailure) Hint("Die lokale Sicherung konnte nicht gelesen oder geschrieben werden.")
                        }
                        TextButton({ controlsOpen = !controlsOpen }) {
                            Text(when {
                                controlsOpen -> "Fertig"
                                filter != ProtocolFilter.ALL || searchText.isNotBlank() -> "Filter aktiv"
                                else -> "Suche & Filter"
                            })
                            ExpandIndicator(controlsOpen, compact = true)
                        }
                        if (controlsOpen) {
                            OutlinedTextField(
                                searchText,
                                { searchText = it.take(200) },
                                Modifier.fillMaxWidth().testTag("protocol-search"),
                                singleLine = true,
                                label = { Text("Protokoll durchsuchen") }
                            )
                            TextButton({ filter = ProtocolFilter.ALL; searchText = "" }) { Text("Alles anzeigen") }
                        } else if (filter != ProtocolFilter.ALL || searchText.isNotBlank()) {
                            TextButton({ filter = ProtocolFilter.ALL; searchText = "" }) {
                                Text("Filter zurücksetzen")
                            }
                        }
                        copyResult?.let { Hint(it) }
                        if (displayedReport.sections.isEmpty()) Hint(
                            if (report.sections.isEmpty()) "Für dieses Objekt sind noch keine Einträge vorhanden."
                            else "Keine passenden Protokolleinträge gefunden."
                        )
                    }
                }
                displayedReport.sections.forEach { section ->
                    item { Heading(section.title) }
                    if (section.photoLinks.isNotEmpty()) item {
                        Sheet {
                            PhotoThumbnails(section.photoLinks, photoAccess, section.photoLabel)
                        }
                    }
                    var previousSubsection: String? = null
                    section.items.forEach { entry ->
                        val subsection = entry.subsection
                        if (subsection != null && subsection != previousSubsection) {
                            item { Sheet(Sage) { Heading(subsection) } }
                        }
                        previousSubsection = subsection
                        item {
                            Sheet {
                                if (entry.metadata != null) {
                                    Text(entry.title, color = Ink, style = MaterialTheme.typography.titleMedium)
                                    Hint(entry.metadata)
                                } else if (entry.title.isNotBlank()) {
                                    Text(entry.title, color = Pine)
                                }
                                entry.lines.forEach { Text(it) }
                                PhotoThumbnails(
                                    entry.photos, photoAccess,
                                    "Fotos zu ${entry.title.takeWhile { it != '·' }.trim()}"
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSectionPicker) {
        AlertDialog(
            onDismissRequest = { showSectionPicker = false },
            title = { Heading("Abschnitt öffnen") },
            text = {
                Column(
                    Modifier.heightIn(max = 480.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    jumpTargets.forEach { target ->
                        TextButton(
                            onClick = {
                                showSectionPicker = false
                                scope.launch { listState.animateScrollToItem(target.itemIndex) }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(target.title, Modifier.fillMaxWidth(), maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            },
            confirmButton = { TextButton({ showSectionPicker = false }) { Text("Schließen") } }
        )
    }

    if (showComparison) HouseCompareDialog(journal.houses, { showComparison = false })

    if (showBundleExport && backupAccess?.saveArchive != null && photoAccess != null) {
        BundleExportDialog(
            house, photoAccess, backupAccess.saveArchive,
            dismiss = { showBundleExport = false },
            failure = { backupFailure = true }
        )
    }

    if (confirmCopy && copyText != null) {
        AlertDialog(
            onDismissRequest = { confirmCopy = false },
            title = { Text(if (markdownCopy) "Markdown kopieren?" else "Berichtstext kopieren?") },
            text = { Text("Der Text enthält deine Einträge zu diesem Objekt. Prüfe persönliche Angaben, bevor du ihn weitergibst. Fotos erscheinen als Quellenangaben.") },
            confirmButton = {
                Button({
                    val content = if (markdownCopy) report.asMarkdown() else report.asText()
                    copyResult = if (copyText(content)) "Berichtstext kopiert."
                    else "Berichtstext konnte nicht kopiert werden."
                    confirmCopy = false
                }) { Text("Kopieren") }
            },
            dismissButton = { TextButton({ confirmCopy = false }) { Text("Abbrechen") } }
        )
    }

    if (editingOverview) BuyerOverviewEditor(house, documentAccess, { editingOverview = false }) { updated ->
        if (save(updated)) editingOverview = false
    }
}

@Composable
private fun BundleExportDialog(
    house: House,
    photoAccess: PhotoAccess,
    saveArchive: (String, Map<String, ByteArray>, () -> Unit) -> Unit,
    dismiss: () -> Unit,
    failure: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val entries = remember(house) { house.photoGalleryEntries().groupBy { it.photo.reference } }
    var selected by remember(house.id) { mutableStateOf(emptySet<String>()) }
    var exporting by remember { mutableStateOf(false) }
    var exportError by remember { mutableStateOf(false) }
    var showPreview by remember { mutableStateOf(false) }
    var previewPhoto by remember { mutableStateOf<PhotoLink?>(null) }
    previewPhoto?.let { photo ->
        PhotoPreviewDialog(photo, "Foto im Objektpaket", photoAccess) { previewPhoto = null }
    }
    AlertDialog(
        onDismissRequest = { if (!exporting) dismiss() },
        title = { Text("Objektpaket erstellen") },
        text = {
            LazyColumn(Modifier.fillMaxWidth().heightIn(max = 540.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    Text("Das ZIP enthält Bericht und Daten dieses Objekts. Fotos starten abgewählt. Gewählte Bilder werden verkleinert und ohne Quellmetadaten eingebettet.")
                    Text("Das ZIP ist unverschlüsselt. Notizen, Kontakte, Finanzangaben und Innenräume können persönlich oder identifizierend sein. Prüfe das Paket vor einer Weitergabe.")
                    TextButton({ showPreview = !showPreview }) {
                        Text(if (showPreview) "Berichtsvorschau ausblenden" else "Berichtsvorschau anzeigen")
                    }
                    if (showPreview) {
                        Surface(color = Fog, shape = edge) {
                            Column(Modifier.fillMaxWidth().heightIn(max = 200.dp).verticalScroll(rememberScrollState()).padding(10.dp)) {
                                Text(house.bundleCopy(selected.associateWith { it }).protocol().asText(), color = Ink)
                            }
                        }
                    }
                    if (entries.isEmpty()) Hint("Noch keine Fotos vorhanden.")
                    if (exportError) Hint("Das Paket konnte nicht vollständig erstellt werden. Prüfe, ob die gewählten Bilder noch erreichbar sind.")
                }
                itemsIndexed(entries.entries.toList(), key = { _, pair -> pair.key }) { index, (reference, contexts) ->
                    Row(
                        Modifier.fillMaxWidth().heightIn(min = 52.dp)
                            .clickable(enabled = !exporting) { selected = if (reference in selected) selected - reference else selected + reference },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(reference in selected, enabled = !exporting, onCheckedChange = {
                            selected = if (it) selected + reference else selected - reference
                        })
                        val photo = contexts.first().photo
                        Box(Modifier.width(72.dp)) {
                            PhotoThumbnail(photo, index, photoAccess) { previewPhoto = photo }
                        }
                        Column(Modifier.weight(1f)) {
                            Hint(contexts.joinToString(" · ") { context ->
                                context.questionId?.let { "${context.location} · $it" } ?: context.location
                            })
                        }
                    }
                }
                if (exporting) item { Hint("Bilder werden bereinigt und das ZIP vorbereitet …") }
            }
        },
        confirmButton = {
            Button(enabled = !exporting, onClick = {
                exporting = true
                scope.launch {
                    try {
                        val photoPaths = linkedMapOf<String, String>()
                        val files = linkedMapOf<String, ByteArray>()
                        selected.forEachIndexed { index, reference ->
                            val path = "fotos/foto-${(index + 1).toString().padStart(3, '0')}.jpg"
                            val bytes = photoAccess.exportJpeg(reference, 2048)
                                ?: error("Ein ausgewähltes Foto ist nicht verfügbar oder kann nicht bereinigt werden.")
                            photoPaths[reference] = path
                            files[path] = bytes
                        }
                        val exportedHouse = house.bundleCopy(photoPaths)
                        files["hausakte.json"] = backupJson.encodeToString(
                            BundleManifest.serializer(), BundleManifest(1, exportedHouse)
                        ).encodeToByteArray()
                        val photoIndex = entries.entries.filter { it.key in selected }.flatMap { (reference, contexts) ->
                            val path = photoPaths.getValue(reference)
                            contexts.map { context ->
                                "- `$path` · ${context.questionId?.let { "${context.location} · $it" } ?: context.location}" +
                                    context.photo.caption.takeIf(String::isNotBlank)?.let { " · $it" }.orEmpty()
                            }
                        }
                        val readme = buildString {
                            appendLine(exportedHouse.protocol().asMarkdown(photoPaths.values.associateWith { it }))
                            appendLine()
                            appendLine("## Fotoanhang")
                            if (photoIndex.isEmpty()) appendLine("Keine Fotos ausgewählt.")
                            else photoIndex.forEach(::appendLine)
                            appendLine()
                            appendLine("Die JSON-Datei enthält nur dieses Objekt. Nicht ausgewählte Fotos und lokale Dokumentverweise sind entfernt.")
                        }
                        files["bericht.md"] = readme.encodeToByteArray()
                        val safeName = house.name.replace(Regex("[^A-Za-z0-9._-]+"), "-").take(40).ifBlank { "objekt" }
                        saveArchive("$safeName-bericht.zip", files, failure)
                        dismiss()
                    } catch (_: Exception) {
                        exporting = false
                        exportError = true
                    }
                }
            }) { Text("ZIP erstellen") }
        },
        dismissButton = { TextButton(enabled = !exporting, onClick = dismiss) { Text("Abbrechen") } }
    )
}

@Composable
private fun BuyerOverviewEditor(
    house: House,
    documentAccess: DocumentAccess?,
    cancel: () -> Unit,
    save: (House) -> Unit
) {
    var criteria by remember(house) { mutableStateOf(house.mustCriteria) }
    var costs by remember(house) { mutableStateOf(house.costEstimates) }
    var profile by remember(house) { mutableStateOf(house.profile) }
    var documents by remember(house) { mutableStateOf(house.documents) }

    AlertDialog(
        onDismissRequest = cancel,
        title = { Heading("Kaufüberblick") },
        text = {
            Column(
                Modifier.heightIn(max = 440.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Hint("Objektsteckbrief")
                ProfileField("Adresse", profile.address) { profile = profile.copy(address = it) }
                ProfileField("Inseratslink", profile.listingLink) { profile = profile.copy(listingLink = it) }
                ProfileField("Kaufpreis", profile.purchasePrice) { profile = profile.copy(purchasePrice = it) }
                ProfileField("Baujahr", profile.buildYear) { profile = profile.copy(buildYear = it) }
                ProfileField("Wohnfläche", profile.livingArea) { profile = profile.copy(livingArea = it) }
                ProfileField("Grundstücksfläche", profile.landArea) { profile = profile.copy(landArea = it) }
                ProfileField("Zimmer", profile.rooms) { profile = profile.copy(rooms = it) }
                ProfileField("Energieklasse", profile.energyClass) { profile = profile.copy(energyClass = it) }
                ProfileField("Heizungsart", profile.heating) { profile = profile.copy(heating = it) }
                ProfileField("Sanierungsstand", profile.renovationStatus) { profile = profile.copy(renovationStatus = it) }
                ProfileField("Makler", profile.agent) { profile = profile.copy(agent = it) }
                ProfileField("Kontakt", profile.contact) { profile = profile.copy(contact = it) }
                ProfileField("Persönlicher Eindruck", profile.impression, multiline = true) {
                    profile = profile.copy(impression = it)
                }

                HorizontalDivider()
                Hint("Unterlagen")
                documents.forEach { document ->
                    Sheet {
                        Text(document.title, color = Ink)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            DocumentStatus.entries.forEach { status ->
                                FilterChip(
                                    selected = document.status == status,
                                    onClick = { documents = documents.map {
                                        if (it.id == document.id) it.copy(status = status) else it
                                    } },
                                    label = { Text(status.label) }
                                )
                            }
                        }
                        OutlinedTextField(
                            value = document.locationHint,
                            onValueChange = { value -> documents = documents.map {
                                if (it.id == document.id) it.copy(locationHint = value.take(300)) else it
                            } },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Fundstelle oder Dateiname") },
                            singleLine = true
                        )
                        if (document.reference.isNotBlank()) TextButton({
                            documents = documents.map {
                                if (it.id == document.id) it.copy(reference = "") else it
                            }
                        }) { Text("Verknüpfung entfernen") }
                        documentAccess?.let { access ->
                            var failure by remember(document.id) { mutableStateOf(false) }
                            TextButton({
                                failure = false
                                access.choose({ reference ->
                                    documents = documents.map {
                                        if (it.id == document.id) it.copy(reference = reference) else it
                                    }
                                    true
                                }, { failure = true })
                            }) { Text("Datei lokal verknüpfen") }
                            if (failure) Hint("Die lokale Datei konnte nicht ausgewählt werden.")
                        }
                        OutlinedTextField(
                            document.note,
                            { value -> documents = documents.map {
                                if (it.id == document.id) it.copy(note = value.take(500)) else it
                            } },
                            Modifier.fillMaxWidth(),
                            label = { Text("Notiz") }
                        )
                        TextButton({ documents = documents.filterNot { it.id == document.id } }) { Text("Entfernen") }
                    }
                }
                TextButton({ documents = documents + PropertyDocument(
                    (documents.maxOfOrNull { it.id } ?: 0) + 1, "Eigene Unterlage"
                ) }) { Text("+ Unterlage ergänzen") }

                HorizontalDivider()
                Hint("Eigene Kaufkriterien")
                criteria.forEach { criterion ->
                    Sheet {
                        OutlinedTextField(
                            criterion.title,
                            { title -> criteria = criteria.map { if (it.id == criterion.id) it.copy(title = title.take(300)) else it } },
                            Modifier.fillMaxWidth(),
                            label = { Text("Muss-Kriterium") }
                        )
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            MustStatus.entries.forEach { status ->
                                FilterChip(
                                    selected = criterion.status == status,
                                    onClick = { criteria = criteria.map { if (it.id == criterion.id) it.copy(status = status) else it } },
                                    label = { Text(status.label) }
                                )
                            }
                        }
                        TextButton({ criteria = criteria.filterNot { it.id == criterion.id } }) { Text("Entfernen") }
                    }
                }
                TextButton({ criteria = criteria + BuyerMust((criteria.maxOfOrNull { it.id } ?: 0) + 1, "") }) {
                    Text("+ Muss-Kriterium")
                }

                HorizontalDivider()
                Hint("Arbeiten und Kostenschätzungen")
                costs.forEach { cost ->
                    Sheet {
                        OutlinedTextField(
                            cost.work,
                            { work -> costs = costs.map { if (it.id == cost.id) it.copy(work = work.take(300)) else it } },
                            Modifier.fillMaxWidth(),
                            label = { Text("Arbeit oder Risiko") }
                        )
                        OutlinedTextField(
                            cost.estimate,
                            { estimate -> costs = costs.map { if (it.id == cost.id) it.copy(estimate = estimate.take(200)) else it } },
                            Modifier.fillMaxWidth(),
                            label = { Text("Schätzung oder Spanne") },
                            placeholder = { Text("z. B. 8.000–12.000 € oder noch offen") }
                        )
                        OutlinedTextField(
                            cost.basis,
                            { basis -> costs = costs.map { if (it.id == cost.id) it.copy(basis = basis.take(500)) else it } },
                            Modifier.fillMaxWidth(),
                            label = { Text("Grundlage oder Quelle") },
                            placeholder = { Text("z. B. Angebot, Fachauskunft, eigene Schätzung") }
                        )
                        PlaceOptionPicker(
                            "Betroffener Ort", cost.placeId,
                            listOf(null) + house.walkPlaces().map { it.first.id },
                            label = { id -> id?.let(house::path) ?: "Gesamtes Objekt" },
                            choose = { placeId -> costs = costs.map {
                                if (it.id == cost.id) it.copy(placeId = placeId) else it
                            } }
                        )
                        OutlinedTextField(
                            cost.promptId.orEmpty(),
                            { value -> costs = costs.map {
                                if (it.id == cost.id) it.copy(promptId = value.take(5).uppercase()) else it
                            } },
                            Modifier.fillMaxWidth(),
                            label = { Text("Zugehörige Frage-ID") },
                            placeholder = { Text("z. B. R76") },
                            singleLine = true
                        )
                        TextButton({ costs = costs.filterNot { it.id == cost.id } }) { Text("Entfernen") }
                    }
                }
                TextButton({ costs = costs + CostEstimate((costs.maxOfOrNull { it.id } ?: 0) + 1, "") }) {
                    Text("+ Arbeit oder Kosten ergänzen")
                }
                Hint("Die Übersicht bewertet das Objekt nicht automatisch und ersetzt keine Kostenermittlung.")
            }
        },
        confirmButton = {
            Button({
                save(house.copy(
                    mustCriteria = criteria.filter { it.title.isNotBlank() },
                    costEstimates = costs.filter { it.hasContent() },
                    profile = profile,
                    documents = documents
                ))
            }) { Text("Speichern") }
        },
        dismissButton = { TextButton(cancel) { Text("Abbrechen") } }
    )
}

@Composable
private fun ProfileField(label: String, value: String, multiline: Boolean = false, onChange: (String) -> Unit) {
    OutlinedTextField(
        value,
        { onChange(it.take(1000)) },
        Modifier.fillMaxWidth(),
        label = { Text(label) },
        singleLine = !multiline,
        minLines = if (multiline) 2 else 1,
        maxLines = if (multiline) 5 else 1
    )
}

@Composable
private fun HouseCompareDialog(houses: List<House>, dismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = dismiss,
        title = { Heading("Objekte vergleichen") },
        text = {
            Row(
                Modifier.heightIn(max = 480.dp).verticalScroll(rememberScrollState())
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                houses.forEach { house ->
                    val progress = house.structureProgress()
                    val findings = house.protocol().sections.firstOrNull()?.items
                        ?.filter { it.subsection == "Befunde" }.orEmpty().size
                    Column(
                        Modifier.width(220.dp).background(Sage, edge).padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Heading(house.name)
                        CompareValue("Kaufpreis", house.profile.purchasePrice)
                        CompareValue("Wohnfläche", house.profile.livingArea)
                        CompareValue("Grundstück", house.profile.landArea)
                        CompareValue("Baujahr", house.profile.buildYear)
                        CompareValue("Heizung", house.profile.heating)
                        CompareValue("Fragen bearbeitet", "${progress.answered} von ${progress.total}")
                        CompareValue("Auffälligkeiten", findings.toString())
                        CompareValue("Offene Rückfragen", house.open.size.toString())
                        CompareValue("Erfasste Arbeiten", house.costEstimates.count { it.work.isNotBlank() }.toString())
                        CompareValue("Muss-Kriterien erfüllt", house.mustCriteria.count { it.status == MustStatus.FITS }.toString())
                    }
                }
            }
        },
        confirmButton = { TextButton(dismiss) { Text("Schließen") } }
    )
}

@Composable
private fun CompareValue(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Hint(label)
        Text(value.ifBlank { "Noch offen" }, color = Ink)
    }
}

@Composable
internal fun RestoreAction(access: BackupAccess, restoreJournal: (Journal) -> Boolean) {
    var pendingRestore by remember { mutableStateOf<Journal?>(null) }
    var failed by remember { mutableStateOf(false) }
    TextButton({
        failed = false
        access.open({ content ->
            pendingRestore = runCatching {
                Json.decodeFromString(Journal.serializer(), content).validatedBackup()
            }.getOrNull()
            failed = pendingRestore == null
        }, { failed = true })
    }) { Text("Sicherung einspielen") }
    if (failed) AlertDialog(
        onDismissRequest = { failed = false },
        text = { Text("Sicherung unlesbar oder ungültig. Die aktuelle Akte bleibt erhalten.") },
        confirmButton = { TextButton({ failed = false }) { Text("OK") } }
    )
    pendingRestore?.let { restored ->
        AlertDialog(
            onDismissRequest = { pendingRestore = null },
            title = { Heading("Hausakte wiederherstellen?") },
            text = { Text("Die Sicherung enthält ${restored.houses.size} Objekte. Beim Wiederherstellen ersetzt sie die aktuell gespeicherte Hausakte. Foto- und Dokumentdateien bleiben in ihren bisherigen lokalen Speicherorten.") },
            confirmButton = {
                Button({ if (restoreJournal(restored)) pendingRestore = null }) { Text("Wiederherstellen") }
            },
            dismissButton = { TextButton({ pendingRestore = null }) { Text("Abbrechen") } }
        )
    }

}
