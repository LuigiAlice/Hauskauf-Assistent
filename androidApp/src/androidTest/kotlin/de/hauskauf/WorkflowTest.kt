package de.hauskauf

import androidx.compose.ui.test.*
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class WorkflowTest {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()
    private val sample = Journal().add("Beispiel").houses.single()
    private val basement = sample.places.single { it.areaType == StandardArea.BASEMENT }
    private val bath = sample.places.single { it.roomType == RoomType.BATH }
    private val wc = sample.places.single { it.roomType == RoomType.WC }
    private val garden = sample.places.single { it.areaType == StandardArea.GARDEN }
    private val shed = sample.places.single { it.areaType == StandardArea.SHED }
    private val building = sample.places.single { it.areaType == StandardArea.BUILDING }
    private val addedFloorId = sample.places.maxOf { it.id } + 1
    private val addedRoomId = addedFloorId + 1

    private fun awaitText(text: String) {
        ui.waitUntil(15_000) {
            ui.onAllNodesWithText(text, substring = true).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun tap(text: String) {
        awaitText(text)
        ui.onNode(hasText(text) and hasClickAction()).performClick()
    }

    private fun scrollToTag(tag: String, feed: String) =
        ui.onNodeWithTag(feed, useUnmergedTree = true).performScrollToNode(hasTestTag(tag))

    private fun tapTag(tag: String, feed: String) {
        scrollToTag(tag, feed)
        ui.onNodeWithTag(tag).performClick()
    }

    private fun openPlace(place: Place) {
        val ancestors = sample.path(place.id).split(" / ").dropLast(1)
        var parent: Int? = null
        for (name in ancestors + place.name) {
            val current = sample.places.single { it.parentId == parent && it.name == name }
            val tag = "place-section-${current.id}"
            scrollToTag(tag, "object-feed")
            val header = ui.onNodeWithTag(tag)
            if (header.fetchSemanticsNode().config[androidx.compose.ui.semantics.SemanticsProperties.ToggleableState] ==
                androidx.compose.ui.state.ToggleableState.Off) header.performClick()
            parent = current.id
        }
    }

    private fun inspect(place: Place) {
        tapTag("inspect-place-${place.id}", "object-feed")
    }

    private fun setPointField(tag: String, field: String, value: String) {
        tapTag("edit-$tag", "list-feed")
        ui.onNodeWithTag(field).performTextInput(value)
        tap("Speichern")
    }

    @Test fun prepareStructurePreviewReportAndReopen() {
        val args = InstrumentationRegistry.getArguments()
        ui.waitUntil(15_000) { ui.onAllNodesWithTag("phone-viewport").fetchSemanticsNodes().isNotEmpty() }
        val viewport = ui.onNodeWithTag("phone-viewport").getUnclippedBoundsInRoot()
        val viewportWidth = viewport.right.value - viewport.left.value
        assertTrue("Die Ansicht ist breiter als das Handy-Layout", viewportWidth <= 440.5f)
        if (args.getString("wide") == "true") {
            assertTrue("Das Testfenster ist zu schmal", ui.activity.resources.configuration.screenWidthDp > 440)
            assertTrue("Die Handyansicht nutzt ihre vorgesehene Breite", viewportWidth >= 439.5f)
        }
        val name = args.getString("testHouse") ?: "Test-Objekt"
        val secondName = "Zweites Testobjekt"
        if (args.getString("reopen") == "true") {
            tap("Objekt · $secondName")
            tap(name)
            tapTag("edit-result-I22", "object-feed")
            ui.onNodeWithTag("answer").assertTextContains("Berechnung angefordert")
            ui.onNodeWithText("Frage bearbeitet").performScrollTo().assertIsOn()
            tap("Abbrechen")
            tapTag("show-removed-places", "object-feed")
            tapTag("restore-place-$addedFloorId", "object-feed")
            openPlace(building)
            tapTag("place-section-$addedFloorId", "object-feed")
            scrollToTag("place-section-$addedRoomId", "object-feed")
            openPlace(basement)
            awaitText("Wand links")
            tapTag("report-place-${basement.id}", "object-feed")
            ui.onNodeWithText("Muffiger Geruch").assertIsOn()
            ui.onNodeWithText("Feuchtespuren").assertIsOn()
            tap("Abbrechen")
            openPlace(bath)
            awaitText("Fenster zum Hof")
            awaitText("R62 · Frage bearbeitet")
            inspect(bath)
            awaitText("Fenster zum Hof")
            awaitText("Später prüfen")
            setPointField("R61", "answer", "Fenster zum Garten")
            awaitText("Fenster zum Garten")
            return
        }

        ui.waitUntil(15_000) { ui.onAllNodesWithTag("house-name").fetchSemanticsNodes().isNotEmpty() }
        ui.onNodeWithTag("house-name").performTextInput(name)
        tap("Objekt anlegen")
        for (label in listOf("Struktur", "Katalog", "Inserat", "Makler", "Protokoll")) {
            val layouts = mutableListOf<TextLayoutResult>()
            ui.onNodeWithText(label, useUnmergedTree = true)
                .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { read -> read(layouts) }
            val layout = layouts.single()
            assertTrue(
                "$label passt einzeilig in die Navigation",
                layout.lineCount == 1 && !layout.isLineEllipsized(0) &&
                    layout.getLineRight(0) <= layout.size.width + 1
            )
        }
        ui.onNodeWithTag("main-menu-Listing").performClick()
        awaitText("I01")
        setPointField("I22", "answer", "Ja")
        ui.onNodeWithText("Prüfkriterien").assertDoesNotExist()
        ui.onNodeWithTag("main-menu-Listing").assertExists()
        ui.onNodeWithTag("main-menu-Agent").performClick()
        awaitText("MV01")
        ui.onNodeWithText("Prüfkriterien").assertDoesNotExist()
        ui.onNodeWithTag("main-menu-Agent").assertExists()
        ui.onNodeWithTag("main-menu-Structure").performClick()
        tapTag("edit-result-I22", "object-feed")
        ui.onNodeWithTag("answer").assertTextContains("Ja")
        ui.onNodeWithTag("answer").performTextClearance()
        ui.onNodeWithTag("answer").performTextInput("Berechnung angefordert")
        ui.onNodeWithText("Frage bearbeitet").performScrollTo().performClick()
        tap("Speichern")
        awaitText("Berechnung angefordert")
        awaitText("I22 · Frage bearbeitet")
        scrollToTag("object-structure", "object-feed")
        val structure = ui.onNodeWithTag("object-structure")
        val property = sample.places.single { it.areaType == StandardArea.PROPERTY }
        structure.performClick()
        ui.onNodeWithTag("place-section-${property.id}").assertDoesNotExist()
        ui.onNodeWithTag("main-menu-Structure").performClick()
        ui.onNodeWithTag("place-section-${property.id}").assertExists()
        ui.onNodeWithTag("place-section-${garden.id}").assertDoesNotExist()
        openPlace(garden)
        scrollToTag("place-section-${shed.id}", "object-feed")
        tapTag("place-section-${garden.id}", "object-feed")
        ui.onNodeWithTag("place-section-${shed.id}").assertDoesNotExist()

        openPlace(building)
        tapTag("add-child-${building.id}", "object-feed")
        ui.onNodeWithTag("place-name").performTextInput("Zweites Obergeschoss")
        tap("Bereichstyp · Ohne Typ")
        tap("Geschoss")
        tap("Hinzufügen")
        tapTag("place-section-$addedFloorId", "object-feed")
        tapTag("add-room-$addedFloorId", "object-feed")
        ui.onNodeWithTag("place-name").performTextInput("Schlafzimmer Nord")
        tap("Raumtyp · Ohne Typ")
        ui.onNode(hasText("Schlafzimmer") and hasClickAction()).performScrollTo().performClick()
        tap("Hinzufügen")
        scrollToTag("place-section-$addedRoomId", "object-feed")
        tapTag("edit-place-$addedFloorId", "object-feed")
        ui.onNodeWithTag("remove-place-$addedFloorId").performScrollTo().performClick()
        tap("Entfernen")
        ui.onNodeWithTag("place-section-$addedFloorId").assertDoesNotExist()
        ui.onNodeWithTag("place-section-$addedRoomId").assertDoesNotExist()

        openPlace(basement)
        tapTag("report-place-${basement.id}", "object-feed")
        tap("Muffiger Geruch")
        tap("Feuchtespuren")
        ui.onNodeWithTag("report-note").performTextInput("Wand links")
        tap("Speichern")
        awaitText("Wand links")
        tapTag("photos-place-${basement.id}", "object-feed")
        ui.onNodeWithText("Lokales Foto auswählen").assertIsNotEnabled()
        tap("Schließen")

        openPlace(building)
        inspect(basement)
        awaitText(sample.path(basement.id))
        ui.onNodeWithText("Besichtigung starten").assertDoesNotExist()
        ui.onNodeWithTag("main-menu-Structure").performClick()
        scrollToTag("report-place-${basement.id}", "object-feed")
        openPlace(bath)
        inspect(bath)
        ui.onNodeWithText("120 Rundgangsfragen").assertDoesNotExist()
        ui.onNodeWithText("Suchen").assertDoesNotExist()
        tap("‹ Zur Objektstruktur")
        scrollToTag("report-place-${bath.id}", "object-feed")
        ui.onNodeWithTag("main-menu-Catalog").performClick()
        ui.onNodeWithTag("catalog-controls").performClick()
        ui.onNodeWithTag("catalog-search").performTextInput("I01")
        ui.onNodeWithTag("catalog-controls").performClick()
        tapTag("catalog-assign-I01", "catalog-feed")
        ui.onNodeWithTag("catalog-place-search").performTextInput("Bad")
        tapTag("assign-catalog-place-${bath.id}", "catalog-place-options")
        tap("Fertig")
        ui.onNodeWithTag("main-menu-Structure").performClick()
        inspect(bath)
        ui.onNodeWithTag("list-feed", useUnmergedTree = true)
            .performScrollToNode(hasText("I01"))
        awaitText("I01")
        setPointField("R61", "comment", "Später prüfen")
        setPointField("R61", "answer", "Fenster zum Hof")
        ui.onNodeWithTag("list-feed", useUnmergedTree = true).performScrollToNode(hasText("R62"))
        ui.onNode(hasText("R62") and isToggleable()).performClick()
        tap("Befund und Notiz")
        awaitText("Fugen beschädigt")
        ui.onNodeWithText("Muffiger Geruch").assertDoesNotExist()
        tap("Abbrechen")
        ui.onNodeWithTag("main-menu-Structure").performClick()
        awaitText("Bearbeitete Prüfkriterien")
        awaitText("Fenster zum Hof")
        awaitText("Später prüfen")
        awaitText("R62 · Frage bearbeitet")
        ui.onNodeWithText("R63 · Noch nicht abgehakt").assertDoesNotExist()

        openPlace(wc)
        inspect(wc)
        setPointField("R61", "answer", "Lüfter im Gäste-WC")
        ui.onNodeWithTag("main-menu-Catalog").performClick()
        ui.onNodeWithTag("catalog-controls").performClick()
        ui.onNodeWithTag("catalog-search").performTextInput("R61")
        tap("Beantwortet")
        ui.onNodeWithTag("catalog-controls").performClick()
        awaitText("Fenster zum Hof")
        awaitText("Lüfter im Gäste-WC")
        awaitText(sample.path(bath.id))
        awaitText(sample.path(wc.id))
        tapTag("catalog-place-R61-${bath.id}", "catalog-feed")
        scrollToTag("report-place-${bath.id}", "object-feed")
        awaitText("Fenster zum Hof")

        ui.onNodeWithTag("main-menu-Protocol").performClick()
        awaitText("Objektprotokoll")
        ui.onNodeWithTag("protocol-feed", useUnmergedTree = true)
            .performScrollToNode(hasText("Wand links"))
        awaitText("Wand links")
        ui.onNodeWithTag("protocol-feed", useUnmergedTree = true)
            .performScrollToNode(hasText("Antwort: Lüfter im Gäste-WC"))
        awaitText("Antwort: Lüfter im Gäste-WC")
        ui.onNodeWithTag("protocol-feed", useUnmergedTree = true)
            .performScrollToNode(hasText("Text kopieren"))
        tap("Text kopieren")
        tap("Kopieren")
        awaitText("Berichtstext kopiert.")

        tap("+ Objekt")
        ui.onNodeWithTag("house-name").performTextInput(secondName)
        tap("Objekt anlegen")
        awaitText("Objekt · $secondName")
        tap("Objekt · $secondName")
        tap(name)
        openPlace(bath)
        inspect(bath)
        awaitText("Fenster zum Hof")
        tap(name)
        tap(secondName)
        openPlace(bath)
        inspect(bath)
        ui.onNodeWithText("Fenster zum Hof").assertDoesNotExist()
    }
}
