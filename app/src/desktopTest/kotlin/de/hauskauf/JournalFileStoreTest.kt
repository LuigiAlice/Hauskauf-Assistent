package de.hauskauf

import java.nio.file.Files
import kotlin.test.*

class JournalFileStoreTest {
    private val dir = Files.createTempDirectory("hauskauf-json-test").toFile()
    private val file = dir.resolve("journal.json")
    private fun store() = JournalFileStore(file)

    @AfterTest fun cleanup() { dir.deleteRecursively() }

    private fun sampleJournal(): Journal {
        var house = House(1, "Prüfhaus")
            .addPlace("Wohnung EG", Kind.UNIT)
            .addPlace("Nord", Kind.ROOM, 2, RoomType.BATH)
            .addPlace("Wohnung OG", Kind.UNIT)
            .addPlace("Nord", Kind.ROOM, 4, RoomType.KITCHEN)
            .start("Montag")
            .record("R61", 3, PointText(comment = "Nächster Besuch · außen prüfen"))
            .record("R57", 5, PointText(answer = "Fenster zum Hof"))
            .toggle("R63", 3)
            .observe(Finding.STAIN, "Wand im Keller", 1)
            .finish()
            .start("Dienstag")
            .record("R61", 3, PointText(answer = "Umlaut Ä · zweite Antwort", comment = "Erneut ansehen"))
            .toggle("R57", 5)
        return Journal().add("Prüfhaus").replace(house)
    }

    @Test fun writesReadableJsonAndReopensWholeJournal() {
        val expected = sampleJournal()
        store().write(expected)
        assertTrue(file.isFile)
        val json = file.readText(Charsets.UTF_8)
        assertTrue(json.startsWith("{"))
        assertTrue(json.contains("\"roomType\":\"BATH\""))
        assertTrue(json.contains("Umlaut Ä · zweite Antwort"))
        assertEquals(expected, store().read())
        assertEquals(setOf(file), dir.listFiles()!!.toSet())
    }

    @Test fun nestedPlacesAssignmentsAndPhotoReferencesRoundTrip() {
        val journal = Journal().add("Test")
        val house = journal.houses.single()
        val shed = house.places.single { it.areaType == StandardArea.SHED }
        val updated = journal.replace(house.togglePromptAssignment(shed.id, "MW01")
            .start("Mo").attachPhoto(shed.id, 1, "synthetic-photo", "Mo").finish())
        store().write(updated)
        val reopened = store().read()
        assertEquals(updated, reopened)
        assertEquals("Grundstück / Garten / Schuppen", reopened.houses.single().path(shed.id))
        assertTrue(reopened.referencesPhoto("synthetic-photo"))
    }

    @Test fun removedAreaStaysRemovedAfterReadingJournal() {
        val journal = Journal().add("Test")
        val house = journal.houses.single()
        val garden = house.places.single { it.areaType == StandardArea.GARDEN }
        val removed = journal.replace(house.removePlace(garden.id))
        store().write(removed)
        val reopened = store().read()
        assertEquals(removed, reopened)
        assertFalse(reopened.houses.single().isInStructure(garden.id))
        assertEquals(house, reopened.houses.single().restorePlace(garden.id))
    }

    @Test fun directEntriesRoundTripWithoutChangingPreviousVisit() {
        val old = Journal().add("Test")
        val house = old.houses.single()
        val bath = house.places.single { it.roomType == RoomType.BATH }
        val legacy = house.start("Mo").record("R61", bath.id, PointText(answer = "Früher")).finish()
        val updated = legacy.recordAtPlace("R61", bath.id, PointText(answer = "Heute"))
            .toggleAtPlace("R61", bath.id).recordPlaceReport(bath.id, setOf("Fugen beschädigt", "Lüftung auffällig"), "Test")
            .attachPlacePhoto(bath.id, "synthetic-direct-photo", "Di")
        store().write(old.replace(updated).add("Anderes Testobjekt"))
        val reopened = store().read()
        assertTrue(reopened.houses.first().placeNotes.isEmpty())
        val originalHouse = reopened.houses.last()
        assertEquals(legacy.visits, originalHouse.visits)
        assertEquals(updated.placeNotes, originalHouse.placeNotes)
        assertTrue(reopened.referencesPhoto("synthetic-direct-photo"))
        assertTrue("Fugen beschädigt" in bath.findingOptions())
        assertFalse("Straßenlärm" in bath.findingOptions())
    }

    @Test fun olderSinglePlaceReportCanBeEditedAsMultipleFindings() {
        file.writeText("""{"houses":[{"id":1,"name":"Test","placeNotes":{"1":{"report":{"finding":"Muffiger Geruch","note":"Alt"}}}}]}""")
        val journal = store().read()
        val house = journal.houses.single()
        val report = house.placeNotes.getValue(1).report!!
        assertEquals(setOf("Muffiger Geruch"), report.selectedFindings)
        store().write(journal.replace(house.recordPlaceReport(1, report.selectedFindings + "Feuchtespuren", report.note)))
        val reopened = store().read().houses.single().placeNotes.getValue(1).report!!
        assertEquals(setOf("Muffiger Geruch", "Feuchtespuren"), reopened.selectedFindings)
        assertEquals("Alt", reopened.note)
    }

    @Test fun absentFileStartsEmptyAndWriteCreatesOnlyJournal() {
        assertFalse(file.exists())
        assertEquals(Journal(), store().read())
        store().write(Journal().add("Synthetisches Haus"))
        assertTrue(file.isFile)
        assertEquals(setOf(file), dir.listFiles()!!.toSet())
        assertEquals("Synthetisches Haus", store().read().houses.single().name)
    }

    @Test fun malformedJsonDoesNotReplaceOrNormalizeExistingBytes() {
        val original = """{"houses":[BROKEN]}""".toByteArray(Charsets.UTF_8)
        file.writeBytes(original)
        assertFails { store().read() }
        assertContentEquals(original, file.readBytes())
        assertEquals(setOf(file), dir.listFiles()!!.toSet())
    }

    @Test fun nonFileAtJournalPathIsReportedWithoutChangingContents() {
        assertTrue(file.mkdir())
        val marker = file.resolve("leave-me.json")
        marker.writeText("synthetic marker")
        assertFails { store().read() }
        assertFails { store().write(Journal().add("Neues Haus")) }
        assertEquals("synthetic marker", marker.readText())
        assertEquals(setOf(file), dir.listFiles()!!.toSet())
    }

    @Test fun oldEncryptedNamedFilesAndKeyLikeMarkersStayByteIdentical() {
        val sentinels = mapOf(
            "journal.hka" to byteArrayOf(1, 0, 3, 5),
            "journal-mac.hka" to byteArrayOf(9, 8, 7, 0),
            "random-legacy-marker" to "synthetic-marker".toByteArray()
        )
        sentinels.forEach { (name, bytes) -> dir.resolve(name).writeBytes(bytes) }
        val store = store()
        val before = sentinels.mapValues { dir.resolve(it.key).readBytes() }
        store.write(sampleJournal())
        assertEquals(sampleJournal(), store.read())
        before.forEach { (name, bytes) -> assertContentEquals(bytes, dir.resolve(name).readBytes()) }
    }
}
