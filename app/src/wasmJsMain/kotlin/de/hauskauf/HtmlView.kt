package de.hauskauf

import kotlinx.browser.document
import kotlinx.browser.window
import kotlinx.serialization.json.Json
import org.w3c.dom.*

/** Native form controls for browsers that cannot display the Compose canvas. */
internal class HtmlView(
    private val root: Element,
    private val session: Session?,
    private val backup: BackupAccess
) {
    private val format = Json { encodeDefaults = true }
    private val journal get() = requireNotNull(session).journal

    private fun Element.add(tag: String, text: String = "", style: String = ""): HTMLElement {
        val child = document.createElement(tag) as HTMLElement
        child.textContent = text
        child.className = style
        appendChild(child)
        return child
    }

    private fun Element.button(text: String, style: String = "", action: () -> Unit) =
        add("button", text, style).apply { addEventListener("click", { action() }) }

    private fun Element.input(title: String, value: String = "") =
        (add("label", title).add("input") as HTMLInputElement).also { it.value = value }

    private fun Element.notes(title: String, value: String) =
        (add("label", title).add("textarea") as HTMLTextAreaElement).also { it.value = value }

    private fun Element.choice(title: String, items: List<String>, index: Int) =
        (add("label", title).add("select") as HTMLSelectElement).also { select ->
            items.forEach { select.add("option", it) }
            select.selectedIndex = index
        }

    private fun page(title: String, back: (() -> Unit)? = null) {
        root.textContent = ""
        val top = root.add("header")
        if (back != null) top.button("Zurück", "link", back)
        top.add("span", "Hauskauf-Assistent · HTML")
        root.add("h1", title)
        session?.storageWarning?.let { root.add("p", it, "warning") }
        root.scrollTop = 0.0
    }

    fun start() {
        root.className = "basic"
        if (session == null) {
            page("Hausakte nicht lesbar")
            root.add("p", "Die gespeicherten Daten wurden nicht überschrieben.")
        } else home()
        document.getElementById("startup")?.remove()
    }

    private fun save(next: Journal): Boolean {
        val store = requireNotNull(session)
        if (store.save(next)) return true
        window.alert(if (store.conflict) "In einem anderen Tab geändert. Bitte vor dem Weiterarbeiten neu laden."
            else "Speichern fehlgeschlagen. Die Änderung wurde nicht übernommen.")
        return false
    }

    private fun home() {
        page(if (journal.houses.isEmpty()) "Objekt anlegen" else "Meine Objekte")
        journal.houses.forEach { house ->
            root.button(house.name, "row") { overview(house) }
        }
        val form = root.add("section")
        val name = form.input("Objektkürzel")
        name.maxLength = 50
        name.placeholder = "z. B. Haus A"
        form.button("Objekt anlegen", "primary") {
            if (name.value.isBlank()) name.focus()
            else if (save(journal.add(name.value.trim()))) overview(journal.houses.last())
        }
        if (session?.storageWarning == null) session?.storageStatus?.let { root.add("p", it) }
        if (journal.houses.isNotEmpty()) root.button("JSON-Sicherung herunterladen") {
            backup.save("hausakte.json", format.encodeToString(Journal.serializer(), journal)) {
                window.alert("Sicherung fehlgeschlagen.")
            }
        }
        root.button("Sicherung einspielen") {
            val original = journal
            backup.open({ content ->
                val data = runCatching { format.decodeFromString(Journal.serializer(), content).validatedBackup() }.getOrNull()
                when {
                    data == null -> window.alert("Ungültige Sicherung. Die Hausakte bleibt unverändert.")
                    original !== journal -> window.alert("Die Hausakte wurde inzwischen geändert. Bitte erneut auswählen.")
                    window.confirm("Gesamte Hausakte durch die Sicherung mit ${data.houses.size} Objekten ersetzen?") ->
                        if (save(data)) home()
                }
            }, { window.alert("Die Datei konnte nicht gelesen werden.") })
        }
        root.add("p", "Die HTML-Ansicht nutzt dieselbe lokale Hausakte. Fotos und Strukturbearbeitung gibt es in der Vollansicht.")
        root.add("a", "Vollansicht öffnen").setAttribute("href", "./")
    }

    private fun overview(house: House) {
        page(house.name, ::home)
        val nav = root.add("nav")
        nav.button("Inserat") { questions(house, Section.Listing) }
        nav.button("Makler") { questions(house, Section.Before) }
        nav.button("Protokoll") {
            page("Protokoll") { overview(house) }
            root.add("pre", house.protocol().asText())
        }
        val progress = house.structureProgress()
        root.add("h2", "Objektstruktur")
        root.add("p", "${progress.answered} von ${progress.total} Prüffragen bearbeitet")
        val search = root.input("Ort suchen")
        val rows = house.walkPlaces().map { (place, depth) ->
            val path = house.path(place.id)
            val row = root.button(place.name, "row") { questions(house, Section.Tour, place.id) }
            row.style.paddingLeft = "${14 + depth * 10}px"
            row.add("small", if (place.kind == Kind.ROOM) "Raum" else "Bereich")
            row to path
        }
        search.addEventListener("input", { rows.forEach { (row, path) -> row.hidden = !path.contains(search.value, true) } })
    }

    private fun questions(house: House, section: Section, place: Int? = null, filter: String = "", scroll: Double = 0.0) {
        page(if (place == null) section.title else house.path(place)) { overview(house) }
        if (section.ordinal >= Section.Before.ordinal) {
            val phases = root.add("nav")
            Section.entries.drop(Section.Before.ordinal).forEach { phase ->
                phases.button(phase.title, if (phase == section) "primary" else "") { questions(house, phase) }
            }
        }
        val search = root.input("Fragen durchsuchen", filter)
        val base = catalog.filter { it.id.startsWith(section.prefix) }
        val prompts = if (place == null) base else {
            val recommended = house.placeTourPrompts(place).ifEmpty { base }
            recommended + house.extraTourEntries(place, recommended.map { it.id }.toSet())
        }
        val entries = if (place == null) house.texts else house.placeNotes[place]?.texts.orEmpty()
        val checks = if (place == null) house.checked else house.placeNotes[place]?.checked.orEmpty()
        val rows = prompts.map { prompt ->
            val entry = entries[prompt.id] ?: PointText()
            val checked = prompt.id in checks
            val row = root.button(prompt.question, "row") {
                val position = root.scrollTop
                editor(prompt, entry, checked) { updated, done ->
                    var next = if (updated == null) house else if (place == null) house.record(prompt.id, null, updated)
                        else house.recordAtPlace(prompt.id, place, updated)
                    if (done != checked) next = if (place == null) next.toggle(prompt.id) else next.toggleAtPlace(prompt.id, place)
                    if (updated == null || save(journal.replace(next))) questions(next, section, place, search.value, position)
                }
            }
            row.add("small", "${prompt.id} · ${prompt.group} · " + if (checked) "Abgehakt" else "Offen")
            if (entry.answer.isNotBlank()) row.add("span", entry.answer)
            row to "${prompt.id} ${prompt.group} ${prompt.question} ${entry.answer} ${entry.comment}"
        }
        fun applySearch() { rows.forEach { (row, text) -> row.hidden = !text.contains(search.value.trim(), true) } }
        search.addEventListener("input", { applySearch() })
        applySearch()
        root.scrollTop = scroll
    }

    private fun editor(prompt: Prompt, entry: PointText, checked: Boolean, finish: (PointText?, Boolean) -> Unit) {
        page(prompt.question) { finish(null, checked) }
        val form = root.add("section")
        val answer = form.notes("Antwort", entry.answer)
        if (entry.answer.isEmpty() && prompt.supportsYesNoQuickAnswer()) {
            val quick = form.add("nav")
            listOf("Ja", "Nein").forEach { value -> quick.button(value) { answer.value = value } }
        }
        val comment = form.notes("Kommentar", entry.comment)
        val outcome = form.choice("Prüfergebnis", ReviewOutcome.entries.map { it.label }, entry.outcome.ordinal)
        val source = form.choice("Quelle", InformationSource.entries.map { it.label }, entry.source.ordinal)
        val detail = form.input("Quellenhinweis", entry.sourceDetail)
        val extra = form.add("details")
        extra.add("summary", "Nachverfolgung und Aufwand")
        val need = extra.input("Klärungsbedarf", entry.nextStep)
        val person = extra.input("Ansprechperson", entry.responsible)
        val due = extra.input("Frist", entry.dueDate)
        val closed = extra.choice("Klärung", listOf("Offen", "Erledigt"), if (entry.followUpDone) 1 else 0)
        val priority = extra.choice("Dringlichkeit", IssuePriority.entries.map { it.label }, entry.priority.ordinal)
        val cost = extra.input("Grobe Kosten", entry.estimatedCost)
        val expert = extra.choice("Fachprüfung nötig", listOf("Nein", "Ja"), if (entry.specialistReview) 1 else 0)
        val done = form.choice("Bearbeitung", listOf("Offen", "Abgehakt"), if (checked) 1 else 0)
        form.button("Speichern", "primary") {
            finish(entry.copy(answer = answer.value, comment = comment.value,
                nextStep = need.value, responsible = person.value, dueDate = due.value,
                followUpDone = closed.selectedIndex == 1, priority = IssuePriority.entries[priority.selectedIndex],
                estimatedCost = cost.value, specialistReview = expert.selectedIndex == 1,
                outcome = ReviewOutcome.entries[outcome.selectedIndex],
                source = InformationSource.entries[source.selectedIndex], sourceDetail = detail.value),
                done.selectedIndex == 1)
        }
        form.button("Abbrechen") { finish(null, checked) }
    }
}
