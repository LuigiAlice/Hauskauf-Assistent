package de.hauskauf

import kotlinx.serialization.Serializable

data class Prompt(val id: String, val group: String, val question: String)

enum class Section(val title: String, val prefix: String) {
    Listing("Inserat", "I"), Tour("Rundgang", "R"),
    Before("Vorher", "MV"), During("Vor Ort", "MW"), After("Danach", "MN")
}

@Serializable
enum class Finding(val label: String) {
    NORMAL("Unauffällig"), SMELL("Muffiger Geruch"), STAIN("Flecken oder Wasserspuren"),
    BLOCKED("Nicht zugänglich"), UNCHECKED("Ungeprüft")
}

@Serializable
enum class Concern(val question: String, val role: String) {
    WATER("Gab es hier früher Wasserschäden? Was wurde wann behoben?", "Verkäufer oder Makler"),
    ACCESS("Wann können wir diesen Bereich besichtigen?", "Makler"),
    CHECK("Beim nächsten Termin prüfen", "Eigene Erinnerung")
}

@Serializable
enum class Kind(val label: String) {
    AREA("Bereich"), UNIT("Wohnung"), ROOM("Raum")
}

@Serializable
enum class StandardArea(val label: String, val kind: Kind, val promptAnchor: String? = null) {
    UNIT("Wohnung", Kind.UNIT, "R66"),
    STREET("Straße und Nachbarschaft", Kind.AREA, "R01"),
    ACCESS("Zufahrt, Garage und Stellplatz", Kind.AREA, "R06"),
    PROPERTY("Grundstück und Garten", Kind.AREA, "R11"),
    OUTBUILDINGS("Nebengebäude, Balkon und Terrasse", Kind.AREA, "R16"),
    FACADE("Fassade und Sockel", Kind.AREA, "R21"),
    ROOF("Dach von außen", Kind.AREA, "R26"),
    ATTIC("Sicher zugänglicher Dachraum", Kind.AREA, "R31"),
    ENTRY("Eingang, Flur und Treppe", Kind.AREA, "R36"),
    LIVING_SLEEPING("Jedes Wohn- und Schlafzimmer", Kind.AREA, "R41"),
    WINDOWS("Fenster und Außentüren", Kind.AREA, "R46"),
    OFFICE("Arbeitszimmer", Kind.AREA, "R51"),
    KITCHEN("Küche und Hauswirtschaft", Kind.AREA, "R56"),
    BATH("Bad und WC", Kind.AREA, "R61"),
    BASEMENT("Keller und Sockel innen", Kind.AREA, "R71"),
    WATER("Wasser und Abwasser", Kind.AREA, "R76"),
    HEATING("Heizung und Warmwasser", Kind.AREA, "R81"),
    ELECTRICAL("Elektrik", Kind.AREA, "R86"),
    SYSTEMS("Lüftung, Photovoltaik und Speicher", Kind.AREA, "R91"),
    RENOVATIONS("Umbauten und Materialien", Kind.AREA, "R96"),
    LIVING_DINING("Wohnzimmer und Essen", Kind.AREA, "R101"),
    SLEEPING_GUESTS("Schlafen und Gäste", Kind.AREA, "R106"),
    CHILDREN("Kinder und Lernen", Kind.AREA, "R111"),
    STORAGE("Stauraum und Hauswirtschaft", Kind.AREA, "R116"),
    BUILDING("Gebäude", Kind.AREA, "R96"),
    FLOOR("Geschoss", Kind.AREA, "R36"),
    GARDEN("Garten", Kind.AREA, "R11"),
    TERRACE("Terrasse", Kind.AREA, "R16"),
    SHED("Schuppen", Kind.AREA, "R16"),
    BALCONY("Balkon", Kind.AREA, "R17")
}

@Serializable
data class Place(val id: Int, val name: String, val kind: Kind, val parentId: Int? = null,
                 val roomType: RoomType? = null, val promptAnchor: String? = null,
                 val finishRequiresReview: Boolean = true,
                 val areaType: StandardArea? = null,
                 val assignedPrompts: Set<String> = emptySet(),
                 val removed: Boolean = false) {
    val effectiveAreaType get() = areaType ?: StandardArea.entries.find {
        promptAnchor != null && it.promptAnchor == promptAnchor
    }
    val typeLabel get() = roomType?.label ?: effectiveAreaType?.label ?: kind.label
}

@Serializable
data class Report(val finding: Finding, val note: String)

@Serializable
data class Reply(val text: String, val date: String)

@Serializable
data class FollowUp(
    val placeId: Int,
    val concern: Concern,
    val visits: List<Int>,
    val replies: List<Reply> = emptyList(),
    val done: Boolean = false,
    val requestDetail: String = "",
    val responsible: String = concern.role,
    val dueDate: String = ""
)

@Serializable
enum class MustStatus(val label: String) {
    OPEN("Offen"), FITS("Passt"), MISSES("Passt nicht")
}

@Serializable
data class BuyerMust(val id: Int, val title: String, val status: MustStatus = MustStatus.OPEN)

@Serializable
data class CostEstimate(
    val id: Int,
    val work: String,
    val estimate: String = "",
    val basis: String = "",
    val placeId: Int? = null,
    val promptId: String? = null
)

@Serializable
data class PropertyProfile(
    val address: String = "",
    val listingLink: String = "",
    val purchasePrice: String = "",
    val buildYear: String = "",
    val livingArea: String = "",
    val landArea: String = "",
    val rooms: String = "",
    val energyClass: String = "",
    val heating: String = "",
    val renovationStatus: String = "",
    val agent: String = "",
    val contact: String = "",
    val impression: String = ""
)

@Serializable
enum class DocumentStatus(val label: String) {
    MISSING("Fehlt"), REQUESTED("Angefordert"), RECEIVED("Vorhanden"), CHECKED("Geprüft")
}

@Serializable
data class PropertyDocument(
    val id: Int,
    val title: String,
    val status: DocumentStatus = DocumentStatus.MISSING,
    val note: String = "",
    val reference: String = "",
    val locationHint: String = ""
)

private fun standardDocumentChecklist() = listOf(
    "Grundbuchauszug", "Energieausweis", "Grundrisse", "Wohnflächenberechnung",
    "Baugenehmigungen", "Modernisierungsnachweise", "Wartungsprotokolle", "Verbrauchsabrechnungen"
).mapIndexed { index, title -> PropertyDocument(index + 1, title) }

@Serializable
data class Visit(
    val number: Int,
    val date: String,
    val reports: Map<Int, Report> = emptyMap(),
    val finished: Boolean = false,
    val checks: Map<Int, Set<String>> = emptyMap(),
    val texts: Map<Int, Map<String, PointText>> = emptyMap(),
    val roomTypes: Map<Int, RoomType> = emptyMap(),
    val placePaths: Map<Int, String> = emptyMap(),
    val photos: Map<Int, List<PhotoLink>> = emptyMap()
)

data class PointHistory(
    val visitNumber: Int,
    val date: String,
    val checked: Boolean,
    val text: PointText?
)

@Serializable
data class PlaceReport(
    val finding: String = "", // Single selection in older files.
    val note: String = "",
    val findings: Set<String> = emptySet()
) {
    val selectedFindings get() = findings + listOfNotNull(finding.takeIf { it.isNotBlank() })
}

@Serializable
data class PlaceNotes(
    val checked: Set<String> = emptySet(),
    val texts: Map<String, PointText> = emptyMap(),
    val report: PlaceReport? = null,
    val photos: List<PhotoLink> = emptyList()
)

@Serializable
data class House(
    val id: Int,
    val name: String,
    val places: List<Place> = listOf(Place(1, "Keller", Kind.AREA)),
    val visits: List<Visit> = emptyList(),
    val questions: List<FollowUp> = emptyList(),
    val checked: Set<String> = emptySet(),
    val texts: Map<String, PointText> = emptyMap(),
    val placeNotes: Map<Int, PlaceNotes> = emptyMap(),
    val mustCriteria: List<BuyerMust> = emptyList(),
    val costEstimates: List<CostEstimate> = emptyList(),
    val profile: PropertyProfile = PropertyProfile(),
    val documents: List<PropertyDocument> = standardDocumentChecklist(),
    val objectPhotos: List<PhotoLink> = emptyList(),
    val lastPlaceId: Int? = null
) {
    val active get() = visits.lastOrNull()?.takeUnless { it.finished }
    val open get() = questions.filter { !it.done && isInStructure(it.placeId) }

    internal fun isInStructure(id: Int): Boolean =
        places.any { it.id == id && !it.removed } && ancestors(id).none { it.removed }

    fun ancestors(id: Int): List<Place> =
        generateSequence(places.first { it.id == id }.parentId) { parent ->
            places.first { it.id == parent }.parentId
        }.map { parent -> places.first { it.id == parent } }.toList().asReversed()

    fun path(id: Int): String =
        (ancestors(id) + places.first { it.id == id }).joinToString(" / ") { it.name }

    internal fun walkPlaces(
        parentId: Int? = null,
        expanded: (Place) -> Boolean = { true }
    ): List<Pair<Place, Int>> {
        if (parentId != null && !isInStructure(parentId)) return emptyList()
        val children = places.filterNot { it.removed }.groupBy { it.parentId }
        return buildList {
            fun walk(parent: Int?, depth: Int) {
                children[parent].orEmpty().forEach { place ->
                    add(place to depth)
                    if (expanded(place)) walk(place.id, depth + 1)
                }
            }
            walk(parentId, 0)
        }
    }

    internal fun parentOptions(placeId: Int?): List<Place> = walkPlaces().map { it.first }.filter {
        it.kind != Kind.ROOM && it.id != placeId && ancestors(it.id).none { parent -> parent.id == placeId }
    }

    fun preferredPrompt(id: Int): String? {
        val place = places.first { it.id == id }
        place.roomType?.let { return it.ids.first() }
        place.effectiveAreaType?.promptAnchor?.let { return it }
        place.promptAnchor?.let { return it }
        return when {
            place.kind == Kind.UNIT -> "R66"
            else -> listOf(
                "keller" to "R71", "bad" to "R61", "wc" to "R61", "garten" to "R11",
                "grundstück" to "R11", "garage" to "R06", "dachboden" to "R31",
                "dach" to "R26", "küche" to "R56", "heizung" to "R81",
                "flur" to "R36", "elektrik" to "R86", "zimmer" to "R41"
            ).find { place.name.contains(it.first, ignoreCase = true) }?.second
        }
    }

    internal fun availablePlaceName(label: String, parentId: Int?, except: Int? = null) =
        label.isNotBlank() && places.none {
            !it.removed && it.id != except && it.parentId == parentId && it.name.equals(label.trim(), ignoreCase = true)
        }

    private fun validatePlace(kind: Kind, parentId: Int?, roomType: RoomType?, areaType: StandardArea?) {
        require(kind != Kind.ROOM || parentId != null)
        require(parentId == null || (isInStructure(parentId) && places.first { it.id == parentId }.kind != Kind.ROOM))
        require(roomType == null || kind == Kind.ROOM)
        require(areaType == null || areaType.kind == kind)
    }

    fun addPlace(
        label: String, kind: Kind, parentId: Int? = null, roomType: RoomType? = null,
        areaType: StandardArea? = null
    ): House {
        validatePlace(kind, parentId, roomType, areaType)
        require(availablePlaceName(label, parentId))
        val nextId = (places.maxOfOrNull { it.id } ?: 0) + 1
        return copy(places = places + Place(nextId, label.trim(), kind, parentId, roomType, areaType = areaType))
    }

    fun updatePlace(
        placeId: Int, label: String, kind: Kind, roomType: RoomType?,
        parentId: Int? = places.first { it.id == placeId }.parentId,
        areaType: StandardArea? = places.first { it.id == placeId }.effectiveAreaType
    ): House {
        val place = places.first { it.id == placeId }
        require(isInStructure(placeId))
        validatePlace(kind, parentId, roomType, areaType)
        require(places.none { it.parentId == placeId } || kind != Kind.ROOM)
        require(parentId != placeId && (parentId == null || ancestors(parentId).none { it.id == placeId }))
        require(availablePlaceName(label, parentId, placeId))
        val updated = place.copy(name = label.trim(), kind = kind, parentId = parentId,
            roomType = roomType, areaType = areaType, promptAnchor = null)
        return copy(places = places.map { if (it.id == placeId) updated else it })
    }

    fun removePlace(placeId: Int): House {
        require(isInStructure(placeId))
        return copy(places = places.map { if (it.id == placeId) it.copy(removed = true) else it })
    }

    internal fun canRestorePlace(place: Place): Boolean =
        place.removed && (place.parentId == null || isInStructure(place.parentId)) &&
            availablePlaceName(place.name, place.parentId, place.id)

    fun restorePlace(placeId: Int): House {
        val place = places.first { it.id == placeId }
        require(canRestorePlace(place))
        return copy(places = places.map { if (it.id == placeId) it.copy(removed = false) else it })
    }

    fun togglePromptAssignment(placeId: Int, promptId: String): House {
        require(promptId in promptById)
        val place = places.first { it.id == placeId }
        val assignments = place.assignedPrompts
        val updated = if (promptId in assignments) assignments - promptId else assignments + promptId
        return copy(places = places.map { if (it == place) it.copy(assignedPrompts = updated) else it })
    }

    fun setRoomType(placeId: Int, type: RoomType?): House {
        require(places.any { it.id == placeId && it.kind == Kind.ROOM })
        return copy(places = places.map { if (it.id == placeId) it.copy(roomType = type) else it })
    }

    private fun editPlaceNotes(placeId: Int, edit: (PlaceNotes) -> PlaceNotes): House {
        require(isInStructure(placeId))
        val next = edit(placeNotes[placeId] ?: PlaceNotes())
        return copy(placeNotes = if (next == PlaceNotes()) placeNotes - placeId else placeNotes + (placeId to next))
    }

    fun toggleAtPlace(id: String, placeId: Int): House {
        require(id in promptById)
        return editPlaceNotes(placeId) { notes ->
            notes.copy(checked = if (id in notes.checked) notes.checked - id else notes.checked + id)
        }
    }

    fun recordAtPlace(id: String, placeId: Int, entry: PointText): House {
        require(id in promptById)
        return editPlaceNotes(placeId) { notes ->
            val texts = if (entry == PointText()) notes.texts - id else notes.texts + (id to entry)
            notes.copy(texts = texts)
        }
    }

    fun recordPlaceReport(placeId: Int, findings: Set<String>, note: String): House =
        editPlaceNotes(placeId) {
            val report = PlaceReport(
                note = note.trim(),
                findings = findings.map(String::trim).filter(String::isNotEmpty).toSet()
            )
            it.copy(report = report.takeUnless { report == PlaceReport() })
        }

    fun attachPlacePhoto(placeId: Int, reference: String, date: String): House {
        require(reference.isNotBlank())
        return editPlaceNotes(placeId) { notes ->
            if (notes.photos.any { it.reference == reference }) notes
            else notes.copy(photos = notes.photos + PhotoLink(reference, date))
        }
    }

    fun detachPlacePhoto(placeId: Int, reference: String): House =
        editPlaceNotes(placeId) { notes -> notes.copy(photos = notes.photos.filterNot { it.reference == reference }) }

    fun attachObjectPhoto(reference: String, date: String): House {
        require(reference.isNotBlank())
        if (objectPhotos.any { it.reference == reference }) return this
        return copy(objectPhotos = objectPhotos + PhotoLink(reference, date))
    }

    fun detachObjectPhoto(reference: String): House =
        copy(objectPhotos = objectPhotos.filterNot { it.reference == reference })

    fun updatePhotoCaption(placeId: Int?, visitNumber: Int?, reference: String, caption: String): House {
        val cleaned = caption.trim().take(300)
        if (visitNumber == null) {
            if (placeId == null) return copy(objectPhotos = objectPhotos.map {
                if (it.reference == reference) it.copy(caption = cleaned) else it
            })
            return editPlaceNotes(placeId) { notes -> notes.copy(photos = notes.photos.map {
                if (it.reference == reference) it.copy(caption = cleaned) else it
            }) }
        }
        return copy(visits = visits.map { visit ->
            if (visit.number != visitNumber || placeId == null) visit
            else visit.copy(photos = visit.photos + (placeId to visit.photos[placeId].orEmpty().map {
                if (it.reference == reference) it.copy(caption = cleaned) else it
            }))
        })
    }

    internal fun photoLinks(): Sequence<PhotoLink> =
        objectPhotos.asSequence() + placeNotes.values.asSequence().flatMap { it.photos } +
            visits.asSequence().flatMap { it.photos.values }.flatMap { it } +
            texts.values.asSequence().flatMap { it.photos } +
            placeNotes.values.asSequence().flatMap { it.texts.values }.flatMap { it.photos } +
            visits.asSequence().flatMap { it.texts.values }.flatMap { it.values }.flatMap { it.photos }

    fun start(date: String): House {
        if (active != null) return this
        return copy(visits = visits + Visit(visits.size + 1, date))
    }

    private fun updateVisit(visit: Visit): House {
        require(active?.number == visit.number)
        return copy(visits = visits.dropLast(1) + visit)
    }

    fun attachPhoto(placeId: Int, visitNumber: Int, reference: String, date: String): House {
        require(places.any { it.id == placeId })
        val visit = requireNotNull(active)
        require(visit.number == visitNumber && reference.isNotBlank())
        val photos = visit.photos[placeId].orEmpty()
        if (photos.any { it.reference == reference }) return this
        return updateVisit(visit.copy(photos = visit.photos + (placeId to (photos + PhotoLink(reference, date)))))
    }

    fun detachPhoto(placeId: Int, visitNumber: Int, reference: String): House {
        val visit = visits.first { it.number == visitNumber }
        val remaining = visit.photos[placeId].orEmpty().filterNot { it.reference == reference }
        val photos = if (remaining.isEmpty()) visit.photos - placeId else visit.photos + (placeId to remaining)
        return copy(visits = visits.map { if (it.number == visitNumber) it.copy(photos = photos) else it })
    }

    fun observe(finding: Finding, note: String, placeId: Int = 1): House {
        require(places.any { it.id == placeId })
        val visit = requireNotNull(active)
        val changed = updateVisit(visit.copy(reports = visit.reports + (placeId to Report(finding, note.trim()))))
        val concern = when (finding) {
            Finding.NORMAL -> return changed
            Finding.BLOCKED -> Concern.ACCESS
            Finding.UNCHECKED -> Concern.CHECK
            Finding.SMELL, Finding.STAIN -> Concern.WATER
        }
        val existing = questions.find { it.placeId == placeId && it.concern == concern }
        if (existing == null) {
            return changed.copy(questions = questions + FollowUp(placeId, concern, listOf(visit.number)))
        }
        if (visit.number in existing.visits) return changed
        return changed.copy(questions = questions.map {
            if (it == existing) it.copy(visits = it.visits + visit.number, done = false) else it
        })
    }

    internal fun pendingPlaces(visit: Visit): List<Place> =
        walkPlaces().map { it.first }.filter { it.finishRequiresReview && !visit.hasResult(it.id) }

    fun finish(): House {
        val missing = pendingPlaces(requireNotNull(active))
        val house = missing.fold(this) { current, place ->
            if (current.open.any { it.placeId == place.id }) current
            else current.observe(Finding.UNCHECKED, "", place.id)
        }
        val completed = requireNotNull(house.active)
        val visitedPlaces = places.filter { isInStructure(it.id) || completed.hasResult(it.id) }
        val types = visitedPlaces.mapNotNull { p -> p.roomType?.let { p.id to it } }.toMap()
        val paths = visitedPlaces.associate { it.id to path(it.id) }
        return house.updateVisit(completed.copy(
            finished = true, roomTypes = types, placePaths = paths
        ))
    }

    fun answer(question: FollowUp, text: String, date: String, done: Boolean): House {
        require(text.isNotBlank() || !done)
        return copy(questions = questions.map {
            if (it != question) it else it.copy(
                replies = if (text.isBlank()) it.replies else it.replies + Reply(text.trim(), date),
                done = done
            )
        })
    }

    fun updateFollowUp(
        question: FollowUp, requestDetail: String, responsible: String, dueDate: String,
        reply: String, date: String, done: Boolean
    ): House {
        require(reply.isNotBlank() || !done || question.replies.isNotEmpty())
        return copy(questions = questions.map {
            if (it != question) it else it.copy(
                requestDetail = requestDetail.trim(),
                responsible = responsible.trim(),
                dueDate = dueDate.trim(),
                replies = if (reply.isBlank()) it.replies else it.replies + Reply(reply.trim(), date),
                done = done
            )
        })
    }

    private fun validateScope(id: String, placeId: Int?) {
        require(id in promptById)
        if (placeId == null) require(!id.startsWith("R"))
        else require(active != null && places.any { it.id == placeId })
    }

    fun record(id: String, placeId: Int?, entry: PointText): House {
        validateScope(id, placeId)
        fun Map<String, PointText>.edit() =
            if (entry == PointText()) this - id else this + (id to entry)
        if (placeId == null) return copy(texts = texts.edit())
        return recordAtVisit(id, placeId, requireNotNull(active).number, entry)
    }

    fun recordAtVisit(id: String, placeId: Int, visitNumber: Int, entry: PointText): House {
        require(id in promptById)
        require(places.any { it.id == placeId })
        val visit = visits.first { it.number == visitNumber }
        val changed = visit.texts[placeId].orEmpty().let {
            if (entry == PointText()) it - id else it + (id to entry)
        }
        val updatedTexts = if (changed.isEmpty()) visit.texts - placeId else visit.texts + (placeId to changed)
        val updated = visit.copy(texts = updatedTexts)
        return copy(visits = visits.map { if (it.number == visitNumber) updated else it })
    }

    fun toggle(id: String, placeId: Int? = null): House {
        validateScope(id, placeId)
        fun Set<String>.flip() = if (id in this) this - id else this + id
        return if (placeId != null) {
            toggleAtVisit(id, placeId, requireNotNull(active).number)
        } else copy(checked = checked.flip())
    }

    fun toggleAtVisit(id: String, placeId: Int, visitNumber: Int): House {
        require(id in promptById)
        require(places.any { it.id == placeId })
        val visit = visits.first { it.number == visitNumber }
        val current = visit.checks[placeId].orEmpty()
        val changed = if (id in current) current - id else current + id
        val updatedChecks = if (changed.isEmpty()) visit.checks - placeId else visit.checks + (placeId to changed)
        val updated = visit.copy(checks = updatedChecks)
        return copy(visits = visits.map { if (it.number == visitNumber) updated else it })
    }

    fun pointHistory(placeId: Int, promptId: String): List<PointHistory> {
        require(places.any { it.id == placeId })
        require(promptId in promptById)
        return visits.asReversed().mapNotNull { visit ->
            val checked = promptId in visit.checks[placeId].orEmpty()
            val text = visit.texts[placeId]?.get(promptId)
            if (!checked && text == null) null
            else PointHistory(visit.number, visit.date, checked, text)
        }
    }
}

@Serializable
data class Journal(
    val houses: List<House> = emptyList(),
    val nextId: Int = 1
) {
    fun add(name: String): Journal {
        require(name.isNotBlank())
        val places = buildList {
            fun area(type: StandardArea, parentId: Int? = null, name: String = type.label): Int {
                val id = size + 1
                add(Place(id, name, type.kind, parentId, areaType = type, finishRequiresReview = false))
                return id
            }
            val property = area(StandardArea.PROPERTY, name = "Grundstück")
            area(StandardArea.STREET, property)
            area(StandardArea.ACCESS, property)
            val garden = area(StandardArea.GARDEN, property)
            area(StandardArea.TERRACE, garden)
            area(StandardArea.SHED, garden)
            val building = area(StandardArea.BUILDING, property, "Haus")
            area(StandardArea.FACADE, building)
            area(StandardArea.ROOF, building)
            area(StandardArea.WINDOWS, building)
            area(StandardArea.BALCONY, building)
            area(StandardArea.WATER, building)
            area(StandardArea.HEATING, building)
            area(StandardArea.ELECTRICAL, building)
            area(StandardArea.SYSTEMS, building)
            val basement = area(StandardArea.BASEMENT, building, "Keller")
            val ground = area(StandardArea.FLOOR, building, "Erdgeschoss")
            val home = area(StandardArea.UNIT, ground)
            val upper = area(StandardArea.FLOOR, building, "Obergeschoss")
            val attic = area(StandardArea.ATTIC, building, "Dachgeschoss")
            area(StandardArea.OUTBUILDINGS, garden, "Nebengebäude und Außenflächen")
            area(StandardArea.ENTRY, building)
            area(StandardArea.RENOVATIONS, building)
            area(StandardArea.LIVING_SLEEPING, home, "Wohn- und Schlafbereiche")
            area(StandardArea.OFFICE, home, "Arbeitsplatz und Anschlüsse")
            area(StandardArea.KITCHEN, home, "Küchen- und Hauswirtschaftsbereich")
            area(StandardArea.BATH, home, "Sanitärbereich")
            area(StandardArea.LIVING_DINING, home, "Wohn- und Essbereich")
            area(StandardArea.STORAGE, home, "Stauraum und Hauswirtschaft")
            area(StandardArea.SLEEPING_GUESTS, upper, "Schlaf- und Gästebereich")
            area(StandardArea.CHILDREN, upper, "Spiel- und Lernbereich")
            RoomType.entries.forEach { type ->
                val parent = when (type) {
                    RoomType.CELLAR, RoomType.PLANT, RoomType.LAUNDRY -> basement
                    RoomType.ATTIC -> attic
                    RoomType.BEDROOM, RoomType.CHILD, RoomType.GUEST -> upper
                    else -> home
                }
                add(Place(size + 1, type.label, Kind.ROOM, parent, type, finishRequiresReview = false))
            }
        }
        val house = House(nextId, name.trim(), places = places)
        return copy(houses = listOf(house) + houses, nextId = nextId + 1)
    }
    fun replace(house: House) = copy(houses = houses.map { if (it.id == house.id) house else it })
    fun remove(id: Int) = copy(houses = houses.filterNot { it.id == id })

    internal fun referencesPhoto(reference: String): Boolean =
        houses.any { house -> house.photoLinks().any { it.reference == reference } }
}

internal class JournalConflict : IllegalStateException()

interface JournalStore {
    val warning: String? get() = null
    val status: String? get() = warning
    fun read(): Journal
    fun write(journal: Journal)
}

// Validate before replacing a live journal. Never traverse untrusted parent links recursively.
internal fun Journal.validatedBackup(): Journal {
    require(houses.all { it.id > 0 } && houses.distinctBy { it.id }.size == houses.size)
    require(nextId > (houses.maxOfOrNull { it.id } ?: 0) && nextId < Int.MAX_VALUE)
    for (house in houses) {
        val places = house.places.associateBy { it.id }
        require(places.size == house.places.size)
        val names = mutableSetOf<Pair<Int?, String>>()
        for (place in house.places) {
            require(place.id in 1 until Int.MAX_VALUE && place.name.isNotBlank())
            require(place.kind != Kind.ROOM || place.parentId != null)
            require(place.roomType == null || place.kind == Kind.ROOM)
            require(place.areaType == null || place.areaType.kind == place.kind)
            if (!place.removed) require(names.add(place.parentId to place.name.trim().lowercase()))
            var parent = place.parentId
            val visited = mutableSetOf(place.id)
            while (parent != null) {
                require(visited.add(parent))
                val node = requireNotNull(places[parent])
                require(node.kind != Kind.ROOM)
                parent = node.parentId
            }
        }
        require(house.questions.all { it.placeId in places })
        require(house.costEstimates.all { it.placeId == null || it.placeId in places })
        require(house.placeNotes.keys.all { it in places })
        require(house.visits.distinctBy { it.number }.size == house.visits.size)
        for (visit in house.visits) {
            require(listOf(visit.reports.keys, visit.checks.keys, visit.texts.keys, visit.photos.keys,
                visit.placePaths.keys, visit.roomTypes.keys).all { ids -> ids.all { it in places } })
        }
    }
    return this
}
