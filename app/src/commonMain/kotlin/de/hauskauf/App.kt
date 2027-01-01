package de.hauskauf

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

class Session(private val store: JournalStore) {
    var journal by mutableStateOf(store.read())
        private set
    val storageStatus get() = store.status
    var storageWarning by mutableStateOf(store.warning)
        private set
    var error by mutableStateOf(false)
    var conflict by mutableStateOf(false)
        private set

    fun save(next: Journal): Boolean = try {
        store.write(next)
        journal = next
        storageWarning = store.warning
        true
    } catch (failure: Exception) {
        conflict = failure is JournalConflict
        error = true
        false
    }
}

internal val LocalScreenAction = staticCompositionLocalOf<(@Composable () -> Unit)?> { null }

private const val STRUCTURE_HEADER_ITEMS = 2

private enum class Page { Object, Questions, Lists, Catalog, Protocol, Create }

@Composable
fun App(session: Session, now: () -> String, photoAccess: PhotoAccess? = null,
        copyReportText: ((String) -> Boolean)? = null,
        printReport: ((String) -> Boolean)? = null,
        documentAccess: DocumentAccess? = null,
        backupAccess: BackupAccess? = null,
        back: @Composable (Boolean, () -> Unit) -> Unit = { _, _ -> }) = Theme {
    val journal = session.journal
    var selected by remember { mutableStateOf(journal.houses.firstOrNull()?.id) }
    val house = journal.houses.find { it.id == selected } ?: journal.houses.firstOrNull()
    var page by remember(house?.id) { mutableStateOf(Page.Object) }
    var deleting by remember { mutableStateOf(false) }
    var photoPlace by remember(house?.id) { mutableStateOf<Int?>(null) }
    var photoGalleryOpen by remember(house?.id) { mutableStateOf(false) }
    var placeId by remember(house?.id) { mutableStateOf(0) }
    var returnPlace by remember(house?.id) {
        mutableStateOf(house?.let { current -> current.lastPlaceId?.takeIf(current::isInStructure) })
    }
    var currentPlace by remember(house?.id) {
        mutableStateOf(house?.let { current -> current.lastPlaceId?.takeIf(current::isInStructure) })
    }
    var section by remember(house?.id) { mutableStateOf(Section.Listing) }
    var expandedPlaces by remember(house?.id) { mutableStateOf(emptySet<Int>()) }
    var structureOpen by remember(house?.id) { mutableStateOf(true) }
    val scope = rememberCoroutineScope()
    val sections = PlaceExpansion(expandedPlaces) { id ->
        currentPlace = id
        expandedPlaces = if (id in expandedPlaces) expandedPlaces - id else expandedPlaces + id
    }
    val showPhotos: ((Int) -> Unit)? = photoAccess?.let { { id: Int -> photoPlace = id } }
    val releasePhotoIfUnused: (String) -> Unit = { reference ->
        if (!session.journal.referencesPhoto(reference) && session.journal.houses.none { h -> h.documents.any { it.reference == reference } }) photoAccess?.release?.invoke(reference)
    }
    val objectScroll = key(house?.id) { rememberLazyListState() }

    fun replaceJournal(next: Journal): Boolean {
        val old = session.journal
        if (!session.save(next)) return false
        if (photoAccess != null || documentAccess != null) {
            fun Journal.references() = houses.flatMap { h ->
                h.photoLinks().map { it.reference }.toList() + h.documents.map { it.reference }
            }.filter(String::isNotBlank).toSet()
            (old.references() - next.references()).forEach { ref ->
                if (old.referencesPhoto(ref)) photoAccess?.release?.invoke(ref)
                else documentAccess?.release?.invoke(ref)
            }
        }
        return true
    }
    fun save(h: House): Boolean {
        val next = journal.replace(h)
        return if (house?.documents != h.documents) replaceJournal(next) else session.save(next)
    }
    fun inspect(id: Int) {
        house?.let { save(it.copy(lastPlaceId = id)) }
        placeId = id
        returnPlace = id
        currentPlace = id
        section = Section.Tour
        page = Page.Lists
    }
    fun openList(next: Section) {
        placeId = 0
        returnPlace = null
        section = next
        page = Page.Lists
    }
    fun create(name: String) {
        if (session.save(journal.add(name))) {
            selected = journal.nextId
            page = Page.Object
        }
    }
    fun showObject() {
        structureOpen = true
        val target = returnPlace
        if (house != null && target != null) {
            currentPlace = target
            expandedPlaces = expandedPlaces + target + house.ancestors(target).map { it.id }
        }
        page = Page.Object
    }

    fun navigateToPlace(id: Int) {
        if (house == null) return
        save(house.copy(lastPlaceId = id))
        currentPlace = id
        returnPlace = id
        structureOpen = true
        expandedPlaces = expandedPlaces + id + house.ancestors(id).map { it.id }
        page = Page.Object
    }

    fun openStructure() {
        if (returnPlace == null) scope.launch { objectScroll.scrollToItem(0) }
        showObject()
    }

    LaunchedEffect(page, returnPlace) {
        val target = returnPlace
        if (page == Page.Object && house != null && target != null) {
            val row = house.walkPlaces(expanded = { it.id in expandedPlaces })
                .indexOfFirst { (place) -> place.id == target }
            if (row >= 0) objectScroll.scrollToItem(row + STRUCTURE_HEADER_ITEMS)
            returnPlace = null
        }
    }

    LaunchedEffect(page, house?.id, house?.places, structureOpen, expandedPlaces) {
        if (page == Page.Object && house != null && structureOpen) {
            val places = house.walkPlaces(expanded = { it.id in expandedPlaces }).map { it.first }
            snapshotFlow {
                val layout = objectScroll.layoutInfo
                val visiblePlaces = layout.visibleItemsInfo.filter { it.index - STRUCTURE_HEADER_ITEMS in places.indices }
                val currentRow = visiblePlaces.maxByOrNull { item ->
                    (minOf(item.offset + item.size, layout.viewportEndOffset) -
                        maxOf(item.offset, layout.viewportStartOffset)).coerceAtLeast(0)
                }
                currentRow?.index?.minus(STRUCTURE_HEADER_ITEMS)
            }.collect { index ->
                index?.let { places.getOrNull(it)?.id }?.let { currentPlace = it }
            }
        }
    }

    back(page != Page.Object, ::showObject)
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        if (house == null) {
            Column {
                session.storageWarning?.let { Hint(it, modifier = Modifier.padding(12.dp)) }
                CreateObject(::create, showScreenAction = true, backup = backupAccess, restore = { next ->
                    if (replaceJournal(next)) {
                        selected = next.houses.firstOrNull()?.id
                        true
                    } else false
                })
            }
        } else {
            Column(Modifier.fillMaxSize()) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val placeInspection = page == Page.Lists && placeId != 0
                    if (placeInspection) {
                        TextButton(::showObject, Modifier.testTag("back-to-object-structure")) {
                            Text("‹ Zur Objektstruktur")
                        }
                    } else if (page == Page.Create || page == Page.Questions) {
                        TextButton(::showObject) { Text("‹ Objekt") }
                    }
                    Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                        if (placeInspection && journal.houses.size > 1) {
                            PlaceOptionPicker(
                                "Objekt", house.id, journal.houses.map { it.id },
                                label = { id -> journal.houses.first { it.id == id }.name },
                                choose = {
                                    selected = it
                                    placeId = 0
                                    returnPlace = null
                                    currentPlace = null
                                    expandedPlaces = emptySet()
                                    structureOpen = true
                                    page = Page.Object
                                },
                                compact = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else if (placeInspection) {
                            Text(house.name, color = Slate, fontSize = 14.sp, maxLines = 1,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                        } else if (journal.houses.size == 1) Title(house.name)
                        else PlaceOptionPicker("Objekt", house.id, journal.houses.map { it.id },
                            label = { id -> journal.houses.first { it.id == id }.name },
                            choose = { selected = it })
                    }
                    if (page != Page.Create && (!placeInspection || LocalScreenAction.current == null)) TextButton({ page = Page.Create }) { Text("+ Objekt") }
                    LocalScreenAction.current?.invoke()
                }
                session.storageWarning?.let { warning ->
                    Surface(color = Sage, modifier = Modifier.fillMaxWidth().testTag("storage-session-warning")) {
                        Hint(warning, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
                    }
                }
                val breadcrumbPlace = currentPlace?.takeIf { house.isInStructure(it) }
                if (page == Page.Object && breadcrumbPlace != null) {
                    PlaceBreadcrumb(house, breadcrumbPlace, ::navigateToPlace)
                }
                Box(Modifier.weight(1f).fillMaxWidth()) {
                    key(house.id, page) {
                        when (page) {
                            Page.Object -> ObjectPage(
                                house, ::save, ::inspect, sections, objectScroll,
                                structureOpen = structureOpen,
                                toggleStructure = { structureOpen = !structureOpen },
                                openQuestions = { page = Page.Questions },
                                deleteObject = { deleting = true },
                                openPhotoGallery = { photoGalleryOpen = true },
                                photos = showPhotos,
                                photoAccess = photoAccess,
                                now = now,
                                releasePhotoIfUnused = releasePhotoIfUnused
                            )
                            Page.Create -> CreateObject(::create)
                            Page.Questions -> Questions(house, ::save, now)
                            Page.Protocol -> ProtocolPage(
                                house, ::save, copyReportText, photoAccess, journal, documentAccess, backupAccess,
                                printReport, storageStatus = session.storageStatus
                            ) { restored ->
                                val saved = replaceJournal(restored)
                                if (saved) {
                                    selected = restored.houses.firstOrNull()?.id
                                    returnPlace = null
                                    currentPlace = null
                                    expandedPlaces = emptySet()
                                    page = Page.Object
                                }
                                saved
                            }
                            Page.Catalog -> CatalogOverview(house, ::save, photoAccess) { id ->
                                returnPlace = id
                                showObject()
                            }
                            Page.Lists -> Lists(
                                house, section, { section = it }, placeId, ::save,
                                photos = showPhotos,
                                moveTo = ::inspect,
                                photoAccess = photoAccess,
                                now = now,
                                releasePhotoIfUnused = releasePhotoIfUnused
                            )
                        }
                    }
                }
                val destination = when {
                    page == Page.Catalog -> MainDestination.Catalog
                    page == Page.Protocol -> MainDestination.Protocol
                    page == Page.Lists && placeId == 0 && section == Section.Listing -> MainDestination.Listing
                    page == Page.Lists && placeId == 0 && section != Section.Tour -> MainDestination.Agent
                    else -> MainDestination.Structure
                }
                MainMenu(destination) {
                    when (it) {
                        MainDestination.Structure -> openStructure()
                        MainDestination.Catalog -> page = Page.Catalog
                        MainDestination.Listing -> openList(Section.Listing)
                        MainDestination.Agent -> openList(Section.Before)
                        MainDestination.Protocol -> page = Page.Protocol
                    }
                }
            }
        }
    }
    val placeWithPhotos = photoPlace
    if (house != null && placeWithPhotos != null && photoAccess != null) {
        val selectedPlace = placeWithPhotos.takeIf { it >= 0 }
        PhotoDialog(
            house, selectedPlace, photoAccess,
            attach = { reference ->
                val latest = session.journal.houses.find { it.id == house.id }
                if (latest != null && (selectedPlace == null || latest.isInStructure(selectedPlace))) {
                    val updated = selectedPlace?.let { latest.attachPlacePhoto(it, reference, now()) }
                        ?: latest.attachObjectPhoto(reference, now())
                    session.save(session.journal.replace(updated))
                }
                session.journal.referencesPhoto(reference)
            },
            detach = { number, reference ->
                val updated = when {
                    selectedPlace == null -> house.detachObjectPhoto(reference)
                    number == null -> house.detachPlacePhoto(selectedPlace, reference)
                    else -> house.detachPhoto(selectedPlace, number, reference)
                }
                if (save(updated)) releasePhotoIfUnused(reference)
            },
            updateCaption = { number, reference, caption ->
                save(house.updatePhotoCaption(selectedPlace, number, reference, caption))
            },
            dismiss = { photoPlace = null }
        )
    }
    if (photoGalleryOpen && house != null && photoAccess != null) {
        PhotoGalleryDialog(house, photoAccess) { photoGalleryOpen = false }
    }
    if (deleting && house != null) AlertDialog(
        onDismissRequest = { deleting = false }, title = { Text("„${house.name}“ löschen?") },
        text = { Text("Alle Termine, Notizen und Fragen dieses Hauses werden unwiderruflich gelöscht.") },
        confirmButton = { TextButton({
            if (replaceJournal(journal.remove(house.id))) {
                deleting = false
                selected = session.journal.houses.firstOrNull()?.id
            }
        }) { Text("Haus löschen", color = MaterialTheme.colorScheme.error) } },
        dismissButton = { TextButton({ deleting = false }) { Text("Abbrechen") } })
    if (session.error) AlertDialog(onDismissRequest = { session.error = false },
        title = { Text("Nicht gespeichert") },
        text = { Text(if (session.conflict) "Die Akte wurde in einem anderen Tab geändert. Lade die Seite neu, um den gespeicherten Stand zu übernehmen. Deine letzte Änderung wurde nicht gespeichert."
            else "Prüfe freien Speicherplatz und Schreibzugriff. Die bisherige Akte ist unverändert.") },
        confirmButton = { TextButton({ session.error = false }) { Text("Verstanden") } })
}

@Composable
private fun PlaceBreadcrumb(house: House, placeId: Int, navigate: (Int) -> Unit) {
    val places = house.ancestors(placeId) + house.places.first { it.id == placeId }
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        places.forEachIndexed { index, place ->
            if (index > 0) Hint("›", Pine)
            TextButton(
                onClick = { navigate(place.id) },
                modifier = Modifier.testTag("breadcrumb-place-${place.id}"),
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
            ) { Text(place.name, maxLines = 1) }
        }
    }
}

@Composable
private fun CreateObject(create: (String) -> Unit, showScreenAction: Boolean = false,
    backup: BackupAccess? = null, restore: (Journal) -> Boolean = { false }) {
    var name by remember { mutableStateOf("") }
    Column(Modifier.fillMaxWidth()) {
        Feed {
            item {
                Sheet(Sage) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.weight(1f)) { Heading("Objekt anlegen") }
                        if (showScreenAction) LocalScreenAction.current?.invoke()
                    }
                    OutlinedTextField(
                        name, { name = it.take(50) }, Modifier.fillMaxWidth().testTag("house-name"),
                        label = { Text("Objektkürzel") }, placeholder = { Text("z. B. Haus A") },
                        singleLine = true
                    )
                    if (backup != null) RestoreAction(backup, restore)
                    Button({ create(name) }, enabled = name.isNotBlank()) { Text("Objekt anlegen") }
                }
            }
        }
    }
}

@Composable
internal fun Heading(text: String) {
    Text(text, fontSize = 19.sp, lineHeight = 24.sp, fontWeight = FontWeight.Bold, color = Ink)
}

@Composable
internal fun Feed(
    modifier: Modifier = Modifier,
    state: LazyListState = rememberLazyListState(),
    content: LazyListScope.() -> Unit
) {
    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            state = state,
            modifier = modifier.fillMaxSize().padding(end = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 8.dp, top = 14.dp, bottom = 36.dp),
            content = content
        )
        AppVerticalScrollbar(
            state,
            Modifier.align(Alignment.CenterEnd).fillMaxHeight().padding(vertical = 8.dp, horizontal = 2.dp)
        )
    }
}

@Composable
internal fun LocationResults(
    house: House,
    placeId: Int,
    photoAccess: PhotoAccess?,
    edit: (Prompt, Int?) -> Unit
) {
    val notes = house.placeNotes[placeId]
    val previous = house.visits.asReversed().filter { it.hasResult(placeId) }
    if (notes?.checked.orEmpty().isEmpty() && notes?.texts.orEmpty().isEmpty() && previous.isEmpty()) return
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (notes != null) {
            QuestionResults(notes.checked, notes.texts, photoAccess, title = "Bearbeitete Prüfkriterien") { edit(it, null) }
        }
        previous.forEach { visit ->
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Hint("Besichtigung ${visit.number} · ${visit.date}", Pine)
                visit.reports[placeId]?.let { report ->
                    Text("Befund: ${report.finding.label}")
                    if (report.note.isNotBlank()) Text("Notiz: ${report.note}")
                }
                QuestionResults(visit.checks[placeId].orEmpty(), visit.texts[placeId].orEmpty(), photoAccess) {
                    edit(it, visit.number)
                }
            }
        }
    }
}

@Composable
internal fun QuestionResults(
    checked: Set<String>,
    texts: Map<String, PointText>,
    photoAccess: PhotoAccess? = null,
    title: String? = null,
    edit: (Prompt) -> Unit
) {
    val ids = checked + texts.keys
    if (ids.isEmpty()) return
    val known = catalog.filter { it.id in ids }.map { it.id }
    val ordered = known + (ids - known.toSet()).sorted()
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        title?.let { Heading(it) }
        ordered.forEach { id ->
            Surface(color = Fog, shape = edge, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    val prompt = promptById[id]
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Hint("$id · " + if (id in checked) "Frage bearbeitet" else "Noch nicht abgehakt", Pine, Modifier.weight(1f))
                        if (prompt != null) {
                            IconButton(
                                onClick = { edit(prompt) },
                                modifier = Modifier.testTag("edit-result-$id")
                                    .semantics { contentDescription = "Eintrag $id bearbeiten" }
                            ) { PlaceActionIcon(edit = true) }
                        }
                    }
                    Text(prompt?.question ?: id)
                    texts[id]?.let {
                        PointSummary(it)
                        PhotoThumbnails(it.photos, photoAccess, "Fotos zu $id")
                    }
                }
            }
        }
    }
}
