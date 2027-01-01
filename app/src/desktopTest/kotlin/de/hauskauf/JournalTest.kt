package de.hauskauf

import kotlin.test.*

class JournalTest {
    @Test fun objectPlaceAndCriterionPhotosStaySeparateAfterReload() {
        val journal = Journal().add("Test")
        val house = journal.houses.single().attachObjectPhoto("objekt", "Mo")
        assertTrue(house.photosFor(1, null).isEmpty())
        val updated = house.attachPlacePhoto(1, "ort", "Di")
            .recordAtPlace("R11", 1, PointText(photos = listOf(PhotoLink("frage", "Mi"))))
        val json = kotlinx.serialization.json.Json
        val saved = json.encodeToString(Journal.serializer(), journal.replace(updated))
        val restored = json.decodeFromString(Journal.serializer(), saved).validatedBackup().houses.single()
        assertEquals("objekt", restored.photosFor(null, null).single().reference)
        assertEquals("ort", restored.photosFor(1, null).single().reference)
        assertEquals("frage", restored.photoGalleryEntries().single { it.questionId == "R11" }.photo.reference)
        val export = restored.bundleCopy(mapOf("frage" to "fotos/foto-001.jpg"))
        assertEquals("fotos/foto-001.jpg", export.photoLinks().single().reference)
    }

    @Test fun backupRejectsCyclesAndMissingParents() {
        val journal = Journal().add("Test").validatedBackup()
        val house = journal.houses.single()
        for (parent in listOf(1, 2, 99)) {
            val invalid = house.copy(places = listOf(
                Place(1, "A", Kind.AREA, parent), Place(2, "B", Kind.AREA, 1)
            ))
            assertFailsWith<IllegalArgumentException> { journal.replace(invalid).validatedBackup() }
        }
    }

    @Test fun bundleExcludesDeselectedPhotoDetails() {
        val house = House(1, "Test").copy(objectPhotos = listOf(
            PhotoLink("first", "Mo", "Ausgewählt"), PhotoLink("other", "Mo", "Privat")
        ))
        val bundle = house.bundleCopy(mapOf("first" to "bilder/1.jpg"))
        assertEquals("bilder/1.jpg", bundle.objectPhotos.single().reference)
        val report = bundle.protocol().asMarkdown()
        assertFalse(report.contains("Privat"))
        assertTrue(report.contains("Ausgewählt"))
    }

    @Test fun reportSearchRespectsStructuredFilter() {
        val house = Journal().add("Test").houses.single()
            .recordAtPlace("R11", 1, PointText(outcome = ReviewOutcome.CONCERN, nextStep = "Testsuche prüfen"))
            .recordAtPlace("R12", 1, PointText(answer = "Testsuche offen", outcome = ReviewOutcome.CLEAR))
        val report = house.protocol()
        for (filter in listOf(ProtocolFilter.OPEN, ProtocolFilter.FINDINGS)) {
            val result = report.filtered(filter, "Testsuche").asText()
            assertTrue(result.contains("R11"))
            assertFalse(result.contains("R12"))
            assertTrue(report.filtered(filter, "unbekannter Suchtext").sections.isEmpty())
        }
    }

    @Test fun followUpRetainsHistoryAndReopens() {
        val first = House(1, "A").start("Mo").observe(Finding.SMELL, "Nord").finish()
        val answered = first.answer(first.open.single(), "Nur Zusage", "Di", false)
        val closed = answered.answer(answered.open.single(), "Bericht geprüft", "Mi", true)
        assertTrue(closed.open.isEmpty())
        val next = closed.start("Mo").observe(Finding.STAIN, "Süd").finish()
        assertEquals("Nord", next.visits.first().reports.getValue(1).note)
        assertEquals("Süd", next.visits.last().reports.getValue(1).note)
        assertEquals(listOf(1, 2), next.open.single().visits)
        assertEquals(2, next.open.single().replies.size)
        val many = (1..50).fold(next) { h, _ -> h.start("Mo").start("Mo").observe(Finding.NORMAL, "").finish() }
        assertEquals(52, many.visits.size)
        assertEquals(1, many.open.size)
    }

    @Test fun unitRoomsAndCommonAreaAreIndependent() {
        val h = House(1, "A").addPlace("Wohnung EG", Kind.UNIT).addPlace("Bad", Kind.ROOM, 2)
            .addPlace("Wohnung OG", Kind.UNIT).addPlace("Bad", Kind.ROOM, 4)
            .start("Mo").observe(Finding.SMELL, "EG", 3).observe(Finding.STAIN, "OG", 5)
            .observe(Finding.BLOCKED, "", 1).observe(Finding.NORMAL, "", 2)
            .toggle("R61", 3).toggle("R62", 5).toggle("R71", 1)
        assertEquals("Wohnung EG / Bad", h.path(3))
        assertEquals("Wohnung OG / Bad", h.path(5))
        assertEquals("Keller", h.path(1))
        assertEquals(setOf(1, 3, 5), h.open.map { it.placeId }.toSet())
        assertEquals(4, h.active!!.reports.size)
        assertEquals(setOf("R61"), h.active!!.checks[3])
        assertEquals(setOf("R62"), h.active!!.checks[5])
        assertEquals(setOf("R71"), h.active!!.checks[1])
        assertFails { h.addPlace("Bad", Kind.ROOM, 2) }
        assertFails { h.addPlace("Tür", Kind.ROOM, 3) }
        assertFails { h.addPlace("Wohnung", Kind.UNIT, 3) }
        assertTrue(h.finish().start("Di").active!!.checks.isEmpty())
    }

    @Test fun catalogKeepsRepeatedAnswersDistinctByPlaceAndVisit() {
        val template = Journal().add("Test").houses.single()
        val bath = template.places.single { it.roomType == RoomType.BATH }
        val wc = template.places.single { it.roomType == RoomType.WC }
        val house = template.start("Mo").record("R61", bath.id, PointText(answer = "Früher")).finish()
            .recordAtPlace("R61", bath.id, PointText(answer = "Fenster"))
            .recordAtPlace("R61", wc.id, PointText(answer = "Lüfter"))
            .toggleAtPlace("R61", wc.id)
            .recordAtPlace("R62", bath.id, PointText(comment = "Noch klären"))
            .record("I01", null, PointText(answer = "Hausweit"))
        val entries = house.catalogEntries()
        val repeated = entries.getValue("R61")
        assertEquals(setOf(bath.id, wc.id), repeated.map { it.placeId }.toSet())
        assertEquals(setOf("Fenster", "Früher", "Lüfter"), repeated.map { it.text?.answer }.toSet())
        assertEquals(1, repeated.single { it.text?.answer == "Früher" }.visitNumber)
        assertTrue(repeated.single { it.placeId == wc.id }.checked)
        assertFalse(entries.getValue("R62").single().answered)
        assertNull(entries.getValue("I01").single().placeId)
        assertEquals(setOf("I01", "R61", "R62"), entries.keys)
    }

    @Test fun protocolKeepsEntriesByObjectPlaceAndVisitWithoutLocalPhotoIdentifiers() {
        val journal = Journal().add("Testobjekt").add("Anderes Objekt")
        val first = journal.houses.last()
        val bath = first.places.single { it.roomType == RoomType.BATH }
        val wc = first.places.single { it.roomType == RoomType.WC }
        val earlier = first.start("Montag").observe(Finding.BLOCKED, "Alter Zugang", bath.id)
            .attachPhoto(bath.id, 1, "content://media/legacy-test-photo", "Montag")
            .record("R61", bath.id, PointText(answer = "Frühere Lüftung")).finish()
        val updated = earlier.recordAtPlace("R61", bath.id, PointText(answer = "Fenster", comment = "Später klären"))
            .recordAtPlace("R61", wc.id, PointText(answer = "Lüfter"))
            .recordPlaceReport(bath.id, setOf("Fugen beschädigt", "Feuchtespuren"), "Eigene Notiz")
            .attachPlacePhoto(bath.id, "/private/tmp/test-foto.jpg", "Dienstag")
            .toggleAtPlace("R62", bath.id)
            .record("I01", null, PointText(answer = "Hausweiter Eintrag"))
            .answer(earlier.questions.single(), "Termin erfragen", "Dienstag", false)
        val protocol = journal.replace(updated).houses.last().protocol().asText()
        listOf("Testobjekt", updated.path(bath.id), updated.path(wc.id), "Antwort: Fenster", "Antwort: Lüfter",
            "Mein Kommentar: Später klären", "Hausweiter Eintrag", "R62", "Frage bearbeitet", "Eigene Notiz",
            "Fugen beschädigt", "Feuchtespuren", "Besichtigung 1", "Frühere Lüftung", "Alter Zugang",
            "Termin erfragen", "Foto 1 · Erlaubnis bestätigt am Montag",
            "Foto 1 · Erlaubnis bestätigt am Dienstag").forEach { assertContains(protocol, it) }
        assertFalse("content://" in protocol)
        assertFalse("/private/tmp" in protocol)
        assertFalse("Anderes Objekt" in protocol)
        val emptyProtocol = journal.houses.first().protocol()
        assertEquals("Kaufüberblick", emptyProtocol.sections.single().title)
        assertContains(emptyProtocol.asText(), "Keine Befunde erfasst.")
        assertContains(emptyProtocol.asText(), "Keine offenen Klärungen erfasst.")
    }

    @Test fun newHouseGetsAllQuestionAreasAndRoomTypes() {
        val existing = House(7, "Bestehend")
            .addPlace("Wohnung OG", Kind.UNIT)
            .addPlace("Nord", Kind.ROOM, 2, RoomType.BATH)
        val before = Journal(houses = listOf(existing), nextId = 8)
        val changed = before.add("Neu")
        assertEquals(existing, changed.houses.single { it.id == existing.id })
        val house = changed.houses.first()
        val root = house.places.single { it.parentId == null }
        assertEquals(StandardArea.entries.toSet(), house.places.mapNotNull { it.areaType }.toSet())
        val rooms = house.places.filter { it.kind == Kind.ROOM }
        assertEquals(StandardArea.PROPERTY, root.areaType)
        assertEquals(RoomType.entries.toSet(), rooms.mapNotNull { it.roomType }.toSet())
        assertEquals("Grundstück / Garten / Schuppen",
            house.path(house.places.single { it.areaType == StandardArea.SHED }.id))
        assertEquals("Grundstück / Haus / Erdgeschoss / Wohnung / Bad",
            house.path(rooms.single { it.roomType == RoomType.BATH }.id))
        assertEquals(listOf(root), house.walkPlaces(expanded = { false }).map { it.first })
        assertEquals(
            catalog.filter { it.id.startsWith("R") }.map { it.id }.toSet(),
            house.places.flatMap { house.placeTourPrompts(it.id) }.map { it.id }.toSet()
        )
        assertTrue(house.start("Mo").finish().open.isEmpty())
    }

    @Test fun movingNestedPlacesKeepsTheirHistoryAndRejectsCycles() {
        val original = House(1, "Test")
            .addPlace("Wohnung", Kind.UNIT, 1, areaType = StandardArea.UNIT)
            .addPlace("Bad", Kind.ROOM, 2, RoomType.BATH)
            .addPlace("Grundstück", Kind.AREA, areaType = StandardArea.PROPERTY)
            .start("Mo").toggle("R61", 3).finish()
        val moved = original.updatePlace(1, "Haus", Kind.AREA, null, parentId = 4,
            areaType = StandardArea.BUILDING)
        assertEquals("Grundstück / Haus / Wohnung / Bad", moved.path(3))
        assertEquals("Keller / Wohnung / Bad", moved.visits.single().placePaths.getValue(3))
        assertTrue(moved.pointHistory(3, "R61").single().checked)
        assertFails { moved.updatePlace(1, "Haus", Kind.AREA, null, parentId = 2) }
        assertFails { moved.updatePlace(1, "Haus", Kind.AREA, null, parentId = 1) }
        assertFails { moved.updatePlace(2, "Wohnung", Kind.ROOM, null, areaType = null) }
    }

    @Test fun assignedQuestionAndPhotoStayWithTheSelectedPlaceAndVisit() {
        val house = House(1, "Test").addPlace("Garten", Kind.AREA, 1, areaType = StandardArea.GARDEN)
            .togglePromptAssignment(2, "I01")
            .start("Mo").record("I01", 2, PointText(answer = "Testantwort")).toggle("I01", 2)
            .attachPhoto(2, 1, "synthetic-photo", "Mo")
            .attachPhoto(2, 1, "synthetic-photo", "Mo")
            .finish().start("Di")
        assertEquals(setOf("I01"), house.places.last().assignedPrompts)
        assertEquals(listOf(PhotoLink("synthetic-photo", "Mo")), house.visits.first().photos[2])
        assertTrue(house.active!!.photos.isEmpty())
        assertTrue(house.checked.isEmpty())
        assertEquals(PointText(answer = "Testantwort"), house.pointHistory(2, "I01").single().text)
        assertTrue(house.togglePromptAssignment(2, "I01").pointHistory(2, "I01").single().checked)
        assertTrue(house.detachPhoto(2, 1, "synthetic-photo").visits.first().photos.isEmpty())
    }

    @Test fun removedSubtreeLeavesRoundButKeepsItsHistoryAndIdentity() {
        val original = House(1, "Test", places = emptyList())
            .addPlace("Haus", Kind.AREA, areaType = StandardArea.BUILDING)
            .addPlace("Zweites Obergeschoss", Kind.AREA, 1, areaType = StandardArea.FLOOR)
            .addPlace("Schlafzimmer Nord", Kind.ROOM, 2, RoomType.BEDROOM)
            .addPlace("Schlafzimmer Süd", Kind.ROOM, 2, RoomType.BEDROOM)
            .start("Mo").observe(Finding.BLOCKED, "Testnotiz", 3)
            .record("R106", 3, PointText(answer = "Testantwort"))
            .attachPhoto(3, 1, "synthetic-photo", "Mo")
        val removed = original.removePlace(2)
        assertEquals(listOf(1), removed.walkPlaces().map { it.first.id })
        assertEquals(listOf(1), removed.pendingPlaces(removed.active!!).map { it.id })
        assertTrue(removed.open.isEmpty())
        assertFails { removed.addPlace("Neuer Raum", Kind.ROOM, 2, RoomType.BEDROOM) }
        val finished = removed.finish()
        assertEquals("Haus / Zweites Obergeschoss / Schlafzimmer Nord",
            finished.visits.single().placePaths.getValue(3))
        assertTrue(4 !in finished.visits.single().placePaths)
        val restored = finished.restorePlace(2)
        assertEquals(listOf(1, 2, 3, 4), restored.walkPlaces().map { it.first.id })
        assertTrue(restored.open.any { it.placeId == 3 })
        assertEquals("Testantwort", restored.pointHistory(3, "R106").single().text?.answer)
        assertEquals("synthetic-photo", restored.visits.single().photos.getValue(3).single().reference)
    }

    @Test fun restoreChecksParentAndActiveNames() {
        val house = House(1, "Test").addPlace("Abstellraum", Kind.ROOM, 1, RoomType.STORAGE)
            .removePlace(2).removePlace(1)
        assertFails { house.restorePlace(2) }
        val replacement = house.restorePlace(1).addPlace("Abstellraum", Kind.ROOM, 1, RoomType.STORAGE)
        assertFails { replacement.restorePlace(2) }
        assertEquals(listOf(1, 2), replacement.removePlace(3).restorePlace(2).walkPlaces().map { it.first.id })
    }

    @Test fun renameKeepsPlaceIdentityAndFinishedHistoryPath() {
        val house = House(1, "A")
            .addPlace("Wohnung EG", Kind.UNIT)
            .addPlace("Nord", Kind.ROOM, 2, RoomType.BATH)
            .start("Mo")
            .record("R61", 3, PointText(comment = "Fenster prüfen"))
            .toggle("R63", 3)
            .finish()
        val renamed = house
            .updatePlace(2, "Wohnung Erdgeschoss", Kind.UNIT, null)
            .updatePlace(3, "Nordbad", Kind.ROOM, RoomType.KITCHEN)
        assertEquals(2, renamed.places.first { it.id == 2 }.id)
        assertEquals(3, renamed.places.first { it.id == 3 }.id)
        assertEquals("Wohnung Erdgeschoss / Nordbad", renamed.path(3))
        assertEquals("Wohnung EG / Nord", renamed.visits.single().placePaths.getValue(3))
        assertEquals(RoomType.BATH, renamed.visits.single().roomTypes.getValue(3))
        assertEquals(PointText(comment = "Fenster prüfen"), renamed.visits.single().texts[3]!!.getValue("R61"))
        assertEquals(setOf("R63"), renamed.visits.single().checks.getValue(3))
    }

    @Test fun housesRemainIsolated() {
        val data = Journal().add("A").add("B")
        val b = data.houses.first().start("Mo").toggle("MV01").toggle("I01")
        val saved = data.replace(b)
        assertEquals(2, saved.houses.first().checked.size)
        assertTrue(saved.houses.last().checked.isEmpty())
        assertEquals("A", saved.remove(b.id).houses.single().name)
        assertFails { data.add("  ") }
    }

    @Test fun failedWriteLeavesLastGoodState() {
        val session = Session(object : JournalStore {
            override fun read() = Journal()
            override fun write(journal: Journal) = error("Kein Speicher")
        })
        assertFalse(session.save(Journal().add("A")))
        assertTrue(session.journal.houses.isEmpty())
        assertTrue(session.error)
    }

    @Test fun roomTypesAndQuestionsStayScopedAcrossChangesAndVisits() {
        var house = House(1, "A")
            .addPlace("Wohnung EG", Kind.UNIT)
            .addPlace("Nord", Kind.ROOM, 2, RoomType.BATH)
            .addPlace("Wohnung OG", Kind.UNIT)
            .addPlace("Nord", Kind.ROOM, 4, RoomType.BATH)
            .start("Mo")
        val eg = 3
        val og = 5
        assertEquals(RoomType.BATH, house.places.single { it.id == eg }.roomType)
        assertEquals(listOf("R61", "R62", "R63", "R64", "R65", "R58", "R77"),
            house.placeTourPrompts(eg).map { it.id })
        house = house.record("R61", eg, PointText(comment = "Besuch wiederholen"))
        house = house.record("R61", eg, PointText(answer = "Fenster zum Hof", comment = "Besuch wiederholen"))
        house = house.record("R61", og, PointText(comment = "Andere Wohnung"))
        house = house.record("I01", null, PointText(answer = "Hausweit"))
        house = house.toggle("R63", eg)
        assertFalse("R61" in house.active!!.checks[eg].orEmpty())
        assertEquals(PointText("Fenster zum Hof", "Besuch wiederholen"), house.active!!.texts[eg]!!["R61"])
        assertEquals(PointText(comment = "Andere Wohnung"), house.active!!.texts[og]!!["R61"])
        assertEquals(PointText(answer = "Hausweit"), house.texts["I01"])

        house = house.setRoomType(eg, RoomType.KITCHEN)
        assertEquals(listOf("R57", "R58", "R59", "R60", "R54", "R43", "R44"),
            house.placeTourPrompts(eg).map { it.id })
        assertEquals(setOf("R61", "R63"), house.extraTourEntries(eg, house.placeTourPrompts(eg).map { it.id }.toSet()).map { it.id }.toSet())
        assertEquals(7, house.placeTourPrompts(eg).size)
        house = house.setRoomType(eg, null)
        assertTrue(house.placeTourPrompts(eg).isEmpty())
        assertEquals(PointText("Fenster zum Hof", "Besuch wiederholen"), house.active!!.texts[eg]!!["R61"])
        assertEquals(PointText(comment = "Andere Wohnung"), house.active!!.texts[og]!!["R61"])
        house = house.finish()
        assertEquals(RoomType.BATH, house.activeOrLastType(og))
        assertEquals("Wohnung EG / Nord", house.visits.last().placePaths.getValue(eg))
        assertEquals("Wohnung OG / Nord", house.visits.last().placePaths.getValue(og))
        house = house.start("Di")
        assertTrue(house.active!!.texts.isEmpty())
        assertTrue(house.active!!.checks.isEmpty())
        house = house.record("R61", eg, PointText(comment = "Termin zwei"))
        assertEquals("Besuch wiederholen", house.visits.first().texts[eg]!!["R61"]!!.comment)
        assertEquals("Termin zwei", house.active!!.texts[eg]!!["R61"]!!.comment)
        assertEquals(listOf(2, 1), house.pointHistory(eg, "R61").map { it.visitNumber })
        house = house.recordAtVisit("R61", eg, 1, PointText("Fenster zum Garten", "Beim Folgetermin bestätigt"))
        house = house.toggleAtVisit("R61", eg, 1)
        assertEquals(PointText("Fenster zum Garten", "Beim Folgetermin bestätigt"),
            house.visits.first().texts[eg]!!["R61"])
        assertTrue("R61" in house.visits.first().checks[eg].orEmpty())
        assertEquals("Termin zwei", house.active!!.texts[eg]!!["R61"]!!.comment)
        assertEquals("Wohnung EG / Nord", house.path(eg))
        assertEquals("Wohnung OG / Nord", house.path(og))
    }

    private fun House.activeOrLastType(placeId: Int) = visits.last().roomTypes[placeId]

    @Test fun legacyJournalWithoutRoomFieldsOpensWithDefaults() {
        val legacy = """{"houses":[{"id":7,"name":"Alt","places":[{"id":1,"name":"Keller","kind":"AREA"},{"id":2,"name":"Wohnung","kind":"UNIT"},{"id":3,"name":"Bad","kind":"ROOM","parentId":2}],"visits":[{"number":1,"date":"Mo","reports":{"3":{"finding":"SMELL","note":"Altbefund"}},"finished":true,"checks":{"3":["R61"]}}],"questions":[],"checked":["I01"]}],"nextId":8}"""
        val journal = kotlinx.serialization.json.Json.decodeFromString(Journal.serializer(), legacy)
        val room = journal.houses.single().places.single { it.id == 3 }
        assertNull(room.roomType)
        assertEquals(setOf("R61"), journal.houses.single().visits.single().checks[3])
        assertEquals("Altbefund", journal.houses.single().visits.single().reports[3]?.note)
        val extended = journal.houses.single().copy(places = journal.houses.single().places.map {
            if (it.id == 3) it.copy(roomType = RoomType.BATH) else it
        }).start("Di").record("R61", 3, PointText(comment = "Neu"))
        val roundtrip = kotlinx.serialization.json.Json.decodeFromString(
            Journal.serializer(), kotlinx.serialization.json.Json.encodeToString(Journal.serializer(), journal.replace(extended)))
        assertEquals(RoomType.BATH, roundtrip.houses.single().places.single { it.id == 3 }.roomType)
        assertEquals(PointText(comment = "Neu"), roundtrip.houses.single().visits.last().texts[3]!!["R61"])
        assertEquals("Altbefund", roundtrip.houses.single().visits.first().reports[3]?.note)
        assertTrue(roundtrip.houses.single().visits.first().placePaths.isEmpty())
        assertTrue(roundtrip.houses.single().visits.first().roomTypes.isEmpty())
    }

    @Test fun catalogIsComplete() {
        assertEquals(216, catalog.distinctBy { it.id }.size)
        assertEquals(listOf(60, 120, 12, 12, 12), Section.entries.map { section ->
            catalog.count { it.id.startsWith(section.prefix) }
        })
        assertTrue(catalog.all { it.group.isNotEmpty() && it.question.endsWith("?") })
    }
}
