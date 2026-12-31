package de.hauskauf

import kotlinx.serialization.Serializable

// The enum name is persisted. Keep these keys and question IDs stable across releases.
@Serializable
enum class RoomType(val label: String, vararg numbers: Int) {
    BATH("Bad", 61, 62, 63, 64, 65, 58, 77),
    WC("Gäste-WC", 61, 62, 64, 65, 58),
    KITCHEN("Küche", 57, 58, 59, 60, 54, 43, 44),
    LIVING("Wohnzimmer", 101, 102, 103, 41, 42, 43, 44, 45, 46, 49, 54),
    DINING("Esszimmer", 104, 105, 41, 44, 45, 52),
    BEDROOM("Schlafzimmer", 106, 107, 108, 109, 43, 45, 46, 49, 52),
    CHILD("Kinderzimmer", 111, 112, 113, 114, 115, 43, 45, 49),
    OFFICE("Arbeitszimmer", 51, 52, 53, 54, 55, 41, 45, 49),
    GUEST("Gästezimmer", 110, 106, 107, 109, 43, 45, 52),
    HALL("Flur", 36, 37, 38, 39, 40, 44),
    STORAGE("Abstellraum", 116, 119, 120, 43, 44, 61),
    LAUNDRY("Hauswirtschaftsraum", 56, 58, 117, 118, 61, 77, 80),
    CELLAR("Kellerraum", 71, 72, 73, 74, 75, 76, 77, 61),
    ATTIC("Dachraum", 31, 32, 33, 34, 35, 114),
    PLANT("Heizungsraum", 81, 82, 83, 84, 85, 77, 91);

    val ids = numbers.map { "R" + it.toString().padStart(2, '0') }
}

internal val promptById by lazy { catalog.associateBy { it.id } }

internal fun Prompt.supportsYesNoQuickAnswer(): Boolean {
    when (id) {
        "I31", "I38", "I51" -> return false
        "R28", "R42" -> return true
    }
    return listOf(
        "Ist ", "Sind ", "Gibt es ", "Passt ", "Passen ", "Liegt ", "Liegen ",
        "Wird ", "Wurde ", "Wurden ", "Kann ", "Können ", "Lässt sich ",
        "Bleibt ", "Bleiben ", "Reicht ", "Reichen ", "Haben ", "Hat ",
        "Darf ", "Dürfen ", "Muss ", "Müssen ", "Soll ", "Sollen ", "Sollte ", "Sollten ",
        "Will ", "Wollen ", "War ", "Waren ", "Wäre ", "Wären ", "Würde ", "Würden ", "Werden ",
        "Stimmt ", "Stimmen ", "Erreicht ", "Erfüllt "
    ).any { question.startsWith(it, ignoreCase = true) }
}

@Serializable
enum class ReviewOutcome(val label: String) {
    NOT_REVIEWED("Noch nicht bewertet"),
    CLEAR("Unauffällig"),
    CONCERN("Auffällig"),
    UNCLEAR("Unklar"),
    INACCESSIBLE("Nicht zugänglich"),
    NOT_APPLICABLE("Entfällt")
}

@Serializable
enum class InformationSource(val label: String) {
    UNSPECIFIED("Noch nicht zugeordnet"),
    OWN_OBSERVATION("Selbst beobachtet"),
    SELLER_OR_AGENT("Verkäufer oder Makler"),
    DOCUMENT("Unterlage"),
    SPECIALIST("Fachperson"),
    OTHER("Sonstige Quelle")
}

@Serializable
enum class IssuePriority(val label: String) {
    LOW("Niedrig"), MEDIUM("Mittel"), HIGH("Hoch"), UNSURE("Noch offen")
}

@Serializable
data class PointText(
    val answer: String = "",
    val comment: String = "",
    val outcome: ReviewOutcome = ReviewOutcome.NOT_REVIEWED,
    val source: InformationSource = InformationSource.UNSPECIFIED,
    val sourceDetail: String = "",
    val nextStep: String = "",
    val responsible: String = "",
    val dueDate: String = "",
    val followUpDone: Boolean = false,
    val photos: List<PhotoLink> = emptyList(),
    val priority: IssuePriority = IssuePriority.MEDIUM,
    val estimatedCost: String = "",
    val specialistReview: Boolean = false
)

internal fun Visit.recorded(place: Int) = checks[place].orEmpty() + texts[place].orEmpty().keys

internal fun Visit.hasResult(place: Int) = place in reports || recorded(place).isNotEmpty() || photos[place].orEmpty().isNotEmpty()

// A type is a recommendation, never a constraint on existing records.
internal fun House.placeTourPrompts(place: Int): List<Prompt> {
    val current = places.first { it.id == place }
    val room = current.roomType
    if (room != null) return room.ids.map { promptById.getValue(it) }
    val specific = when (current.effectiveAreaType) {
        StandardArea.SHED -> listOf("R16", "R20")
        StandardArea.TERRACE -> listOf("R19")
        StandardArea.BALCONY -> listOf("R17", "R18", "R20")
        else -> null
    }
    if (specific != null) return specific.map { promptById.getValue(it) }
    val anchor = current.effectiveAreaType?.promptAnchor ?: current.promptAnchor
    val group = promptById[anchor]?.group ?: return emptyList()
    return catalog.filter { it.id.startsWith("R") && it.group == group }
}

internal fun House.extraTourEntries(placeId: Int, visibleIds: Set<String>): List<Prompt> {
    val place = places.first { it.id == placeId }
    val notes = placeNotes[placeId]
    val recorded = visits.flatMap { it.recorded(placeId) }.toSet() + notes?.checked.orEmpty() + notes?.texts.orEmpty().keys
    return catalog.filter { it.id !in visibleIds && (it.id in place.assignedPrompts || it.id in recorded) }
}

internal data class PlaceProgress(val answered: Int, val total: Int, val concerns: Int)

private fun House.localPlaceProgress(placeId: Int): PlaceProgress {
    val visible = placeTourPrompts(placeId)
    val extras = extraTourEntries(placeId, visible.map { it.id }.toSet())
    val notes = placeNotes[placeId]
    val recorded = notes?.checked.orEmpty() + notes?.texts.orEmpty().keys
    val prompts = (visible + extras).distinctBy { it.id }
    val concernCount = notes?.texts.orEmpty().values.count {
        it.outcome in setOf(ReviewOutcome.CONCERN, ReviewOutcome.UNCLEAR, ReviewOutcome.INACCESSIBLE)
    } + notes?.report?.selectedFindings.orEmpty().count { it != "Unauffällig" }
    return PlaceProgress(prompts.count { it.id in recorded }, prompts.size, concernCount)
}

internal fun House.placeProgress(placeId: Int): PlaceProgress {
    val related = walkPlaces().map { it.first }.filter { place ->
        place.id == placeId || ancestors(place.id).any { it.id == placeId }
    }
    return related.map { localPlaceProgress(it.id) }.fold(PlaceProgress(0, 0, 0)) { total, progress ->
        PlaceProgress(total.answered + progress.answered, total.total + progress.total, total.concerns + progress.concerns)
    }
}

internal fun House.structureProgress(): PlaceProgress = walkPlaces().map { it.first.id }
    .map(::localPlaceProgress)
    .fold(PlaceProgress(0, 0, 0)) { total, progress ->
        PlaceProgress(total.answered + progress.answered, total.total + progress.total, total.concerns + progress.concerns)
    }


internal fun Place.findingOptions(): List<String> {
    val observations = when (roomType) {
        RoomType.BATH, RoomType.WC -> listOf("Fugen beschädigt", "Lüftung auffällig", "Feuchtespuren")
        RoomType.KITCHEN, RoomType.LAUNDRY -> listOf("Anschlüsse auffällig", "Feuchtespuren", "Abluft unklar")
        RoomType.BEDROOM, RoomType.CHILD, RoomType.GUEST -> listOf("Hellhörig", "Verdunkelung eingeschränkt", "Stellfläche knapp")
        RoomType.LIVING, RoomType.DINING -> listOf("Wenig Tageslicht", "Durchgang eng", "Boden uneben")
        RoomType.OFFICE -> listOf("Störgeräusche", "Blendung am Arbeitsplatz", "Anschlüsse fehlen")
        RoomType.HALL, RoomType.STORAGE -> listOf("Durchgang eng", "Boden uneben", "Stauraum knapp")
        RoomType.CELLAR -> listOf("Muffiger Geruch", "Feuchtespuren", "Putz beschädigt")
        RoomType.ATTIC -> listOf("Wasserspuren am Holz", "Dämmung auffällig", "Dachraum schwer zugänglich")
        RoomType.PLANT -> listOf("Korrosion sichtbar", "Anlage auffällig", "Wartungsnachweis fehlt")
        null -> when (effectiveAreaType) {
            StandardArea.STREET -> listOf("Straßenlärm", "Parken schwierig", "Verkehrsweg unübersichtlich")
            StandardArea.ACCESS -> listOf("Zufahrt eng", "Tor beschädigt", "Stellfläche knapp")
            StandardArea.PROPERTY, StandardArea.GARDEN -> listOf("Wasser staut sich", "Gefälle auffällig", "Grenzverlauf unklar")
            StandardArea.TERRACE, StandardArea.BALCONY, StandardArea.OUTBUILDINGS, StandardArea.SHED ->
                listOf("Belag beschädigt", "Geländer oder Einfassung auffällig", "Wasserspuren")
            StandardArea.BUILDING, StandardArea.FACADE, StandardArea.RENOVATIONS ->
                listOf("Risse sichtbar", "Oberfläche beschädigt", "Umbau unklar")
            StandardArea.ROOF, StandardArea.ATTIC -> listOf("Dachkante auffällig", "Dacheindeckung beschädigt", "Wasserspuren")
            StandardArea.WINDOWS -> listOf("Dichtung beschädigt", "Scheibe beschlagen", "Rahmen auffällig")
            StandardArea.BASEMENT -> listOf("Muffiger Geruch", "Feuchtespuren", "Putz beschädigt")
            StandardArea.WATER -> listOf("Leitung tropft", "Korrosion sichtbar", "Abfluss auffällig")
            StandardArea.ELECTRICAL -> listOf("Abdeckung beschädigt", "Leitungen auffällig", "Prüfnachweis fehlt")
            StandardArea.HEATING, StandardArea.SYSTEMS ->
                listOf("Anlage auffällig", "Wartungsnachweis fehlt", "Einbaujahr unklar")
            StandardArea.FLOOR, StandardArea.ENTRY, StandardArea.UNIT ->
                listOf("Zugang eng", "Grundriss weicht ab", "Boden uneben")
            StandardArea.BATH -> listOf("Fugen beschädigt", "Lüftung auffällig", "Feuchtespuren")
            StandardArea.KITCHEN -> listOf("Anschlüsse auffällig", "Feuchtespuren", "Abluft unklar")
            StandardArea.OFFICE -> listOf("Störgeräusche", "Blendung am Arbeitsplatz", "Anschlüsse fehlen")
            StandardArea.LIVING_SLEEPING, StandardArea.LIVING_DINING ->
                listOf("Wenig Tageslicht", "Durchgang eng", "Boden uneben")
            StandardArea.SLEEPING_GUESTS, StandardArea.CHILDREN ->
                listOf("Hellhörig", "Verdunkelung eingeschränkt", "Stellfläche knapp")
            StandardArea.STORAGE -> listOf("Durchgang eng", "Stauraum knapp", "Feuchtespuren")
            null -> emptyList()
        }
    }
    return listOf("Unauffällig") + observations + listOf("Nicht zugänglich", "Sonstiger Befund")
}
