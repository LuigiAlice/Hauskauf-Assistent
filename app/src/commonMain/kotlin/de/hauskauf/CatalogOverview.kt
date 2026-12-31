package de.hauskauf

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp

internal data class CatalogEntry(
    val placeId: Int?,
    val checked: Boolean,
    val text: PointText?,
    val visitNumber: Int? = null,
    val date: String? = null,
    val previousPath: String? = null
) {
    val answered get() = !text?.answer.isNullOrBlank() ||
        text?.outcome?.let { it != ReviewOutcome.NOT_REVIEWED } == true
}

internal fun House.catalogEntries(): Map<String, List<CatalogEntry>> {
    val byQuestion = mutableMapOf<String, MutableList<CatalogEntry>>()
    fun addEntries(
        placeId: Int?, checks: Set<String>, texts: Map<String, PointText>, visit: Visit? = null
    ) {
        (checks + texts.keys).forEach { id ->
            val entry = CatalogEntry(
                placeId, id in checks, texts[id], visit?.number, visit?.date, visit?.placePaths?.get(placeId)
            )
            byQuestion.getOrPut(id) { mutableListOf() }.add(entry)
        }
    }

    addEntries(null, checked, texts)
    places.forEach { place ->
        placeNotes[place.id]?.let { addEntries(place.id, it.checked, it.texts) }
        visits.asReversed().forEach { visit ->
            addEntries(place.id, visit.checks[place.id].orEmpty(), visit.texts[place.id].orEmpty(), visit)
        }
    }
    return byQuestion
}

private enum class CatalogFilter(val label: String) {
    All("Alle Fragen"), Entries("Mit Einträgen"), Answered("Beantwortet"), Unanswered("Ohne Antwort")
}

@Composable
internal fun CatalogOverview(
    house: House,
    save: (House) -> Boolean,
    photoAccess: PhotoAccess?,
    openPlace: (Int) -> Unit
) {
    val results = remember(house) { house.catalogEntries() }
    val paths = remember(house.places) { house.places.associate { it.id to house.path(it.id) } }
    val activePlaces = remember(house.places) { house.walkPlaces().map { it.first } }
    val visible = remember(activePlaces) { activePlaces.map { it.id }.toSet() }
    var assignment by remember { mutableStateOf<Prompt?>(null) }
    var query by remember { mutableStateOf("") }
    var selection by remember { mutableStateOf(CatalogFilter.All) }
    var expandedGroups by remember(house.id) { mutableStateOf(emptySet<String>()) }
    val search = query.trim()
    val prompts = catalog.filter { prompt ->
        val entries = results[prompt.id].orEmpty()
        val matchesFilter = when (selection) {
            CatalogFilter.All -> true
            CatalogFilter.Entries -> entries.isNotEmpty()
            CatalogFilter.Answered -> entries.any { it.answered }
            CatalogFilter.Unanswered -> entries.none { it.answered }
        }
        matchesFilter && (search.isEmpty() || listOf(prompt.id, prompt.question, prompt.group).any {
            it.contains(search, ignoreCase = true)
        } || entries.any { entry ->
            val path = if (entry.placeId == null) "Gesamtes Objekt" else paths[entry.placeId]
            listOfNotNull(
                path, entry.previousPath, entry.text?.answer, entry.text?.comment,
                entry.text?.outcome?.label, entry.text?.source?.label, entry.text?.sourceDetail,
                entry.text?.nextStep, entry.text?.responsible, entry.text?.dueDate
            ).any {
                it.contains(search, ignoreCase = true)
            }
        })
    }

    Column(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Heading("Gesamter Prüfkatalog")
            Hint("${catalog.count { prompt -> results[prompt.id].orEmpty().any { it.answered } }} von ${catalog.size} Fragen beantwortet")
            OutlinedTextField(
                query, {
                    query = it
                    expandedGroups = if (it.isBlank()) emptySet() else catalog.map { prompt -> prompt.group }.toSet()
                }, Modifier.fillMaxWidth().testTag("catalog-search"),
                label = { Text("Frage, Ort oder Antwort suchen") }, singleLine = true
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                CatalogFilter.entries.forEach { filter ->
                    FilterChip(selection == filter, {
                        selection = filter
                        expandedGroups = if (filter == CatalogFilter.All) emptySet()
                            else catalog.map { prompt -> prompt.group }.toSet()
                    }, { Text(filter.label) })
                }
            }
        }

        key(selection, search) {
            val groups = prompts.groupBy { it.group }
            Feed(modifier = Modifier.testTag("catalog-feed")) {
                if (prompts.isEmpty()) item { Hint("Keine passenden Fragen gefunden.") }
                groups.forEach { (group, groupedPrompts) ->
                    val expanded = group in expandedGroups
                    item(key = "group-$group") {
                        Surface(shape = edge, color = Sage) {
                            TextButton(
                                onClick = {
                                    expandedGroups = if (expanded) expandedGroups - group else expandedGroups + group
                                },
                                modifier = Modifier.fillMaxWidth()
                                    .testTag("catalog-group-$group")
                                    .semantics { stateDescription = if (expanded) "Geöffnet" else "Geschlossen" },
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(group, color = Ink, style = MaterialTheme.typography.titleMedium)
                                    Hint(
                                        "${groupedPrompts.count { prompt -> results[prompt.id].orEmpty().any { it.answered } }} von ${groupedPrompts.size} beantwortet"
                                    )
                                }
                                ExpandIndicator(expanded)
                            }
                        }
                    }
                    if (expanded) items(groupedPrompts, key = { it.id }) { prompt ->
                        val entries = results[prompt.id].orEmpty()
                        Sheet {
                            Hint(prompt.id, Pine)
                            Heading(prompt.question)
                            if (activePlaces.isNotEmpty()) {
                                TextButton(
                                    { assignment = prompt },
                                    Modifier.testTag("catalog-assign-${prompt.id}")
                                ) { Text("Orten zuordnen") }
                            }
                            if (entries.isEmpty()) Hint("Noch keine Einträge")
                            entries.groupBy { it.placeId }.forEach { (id, entriesAtPlace) ->
                                HorizontalDivider()
                                when {
                                    id == null -> Text("Gesamtes Objekt")
                                    id in visible -> TextButton(
                                        onClick = { openPlace(id) },
                                        modifier = Modifier.fillMaxWidth().testTag("catalog-place-${prompt.id}-$id"),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                                    ) { Text("Zum Ort › ${paths.getValue(id)}") }
                                    else -> Hint("Aus der Struktur entfernt · ${paths.getValue(id)}")
                                }
                                entriesAtPlace.forEach { entry ->
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        entry.visitNumber?.let {
                                            Hint("Besichtigung $it · ${entry.date.orEmpty()}")
                                            entry.previousPath?.takeIf { oldPath -> oldPath != paths[id] }?.let {
                                                Hint("Damals: $it")
                                            }
                                        }
                                        Hint(if (entry.checked) "Frage bearbeitet" else "Noch nicht abgehakt")
                                        entry.text?.let {
                                            PointSummary(it)
                                            PhotoThumbnails(it.photos, photoAccess, "Fotos zu ${prompt.id}")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    assignment?.let { prompt ->
        var placeQuery by remember(prompt.id) { mutableStateOf("") }
        val choices = activePlaces.filter { paths.getValue(it.id).contains(placeQuery.trim(), ignoreCase = true) }
        AlertDialog(
            onDismissRequest = { assignment = null },
            title = { Text("${prompt.id} Orten zuordnen") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        placeQuery, { placeQuery = it }, Modifier.fillMaxWidth().testTag("catalog-place-search"),
                        label = { Text("Ort suchen") }, singleLine = true
                    )
                    LazyColumn(Modifier.heightIn(max = 280.dp).testTag("catalog-place-options")) {
                        items(choices, key = { it.id }) { place ->
                            FilterChip(
                                selected = prompt.id in place.assignedPrompts,
                                onClick = { save(house.togglePromptAssignment(place.id, prompt.id)) },
                                label = { Text(paths.getValue(place.id)) },
                                modifier = Modifier.fillMaxWidth().testTag("assign-catalog-place-${place.id}")
                            )
                        }
                    }
                }
            },
            confirmButton = { TextButton({ assignment = null }) { Text("Fertig") } }
        )
    }
}
