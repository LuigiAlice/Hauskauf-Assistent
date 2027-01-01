package de.hauskauf

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.Role
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
internal fun ObservationDialog(house: House, placeId: Int, save: (House) -> Boolean, dismiss: () -> Unit) {
    val place = house.places.first { it.id == placeId }
    val report = house.placeNotes[placeId]?.report
    var selected by remember(placeId) { mutableStateOf(report?.selectedFindings.orEmpty()) }
    var note by remember(placeId) { mutableStateOf(report?.note.orEmpty()) }
    val options = (place.findingOptions() + report?.selectedFindings.orEmpty()).distinct()
    AlertDialog(
        onDismissRequest = dismiss,
        title = { Heading("Befund und Notiz") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Hint(house.path(placeId))
                promptById[house.preferredPrompt(placeId)]?.let { Hint(it.question) }
                options.forEach { option ->
                    val checked = option in selected
                    Row(
                        Modifier.fillMaxWidth().heightIn(min = 40.dp).toggleable(checked, role = Role.Checkbox) {
                            selected = if (it) selected + option else selected - option
                        },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(checked, onCheckedChange = null)
                        Text(option, Modifier.padding(start = 10.dp))
                    }
                }
                OutlinedTextField(note, { note = it.take(3000) }, Modifier.fillMaxWidth().testTag("report-note"),
                    minLines = 2, maxLines = 5, label = { Text("Notiz") })
            }
        },
        confirmButton = { Button({
            if (save(house.recordPlaceReport(placeId, selected, note))) dismiss()
        }) { Text("Speichern") } },
        dismissButton = { TextButton(onClick = dismiss) { Text("Abbrechen") } }
    )
}

@Composable
internal fun Questions(house: House, save: (House) -> Boolean, now: () -> String) {
    var selected by remember { mutableStateOf<FollowUp?>(null) }
    Feed {
        item {
            Heading("Rückfragen")
            Hint("Antworten bleiben in der Hausakte. Es wird nichts verschickt.")
        }
        if (house.questions.isEmpty()) item {
            Sheet { Text("Noch keine Rückfragen. Markiere beim Rundgang eine Auffälligkeit oder einen fehlenden Zugang.") }
        }
        items(house.questions.sortedBy { it.done }) { q ->
            Sheet(if (q.done) Sage else Color.White) {
                Hint(if (q.done) "Geklärt" else "Offen", Pine)
                Heading(house.path(q.placeId))
                if (!house.isInStructure(q.placeId)) Hint("Ort aus der Struktur entfernt")
                Text(q.concern.question)
                q.requestDetail.takeIf { it.isNotBlank() }?.let { Text("Noch benötigt: $it") }
                Hint("Ansprechperson · ${q.responsible.ifBlank { "offen" }}")
                q.dueDate.takeIf { it.isNotBlank() }?.let { Hint("Gewünscht bis · $it") }
                Hint("Erfasst bei Termin " + q.visits.joinToString())
                q.replies.forEach { Hint(it.date); Text(it.text) }
                TextButton({ selected = q }) { Text("Rückfrage bearbeiten") }
                if (q.done) TextButton({ save(house.answer(q, "", now(), false)) }) { Text("Wieder öffnen") }
            }
        }
    }
    selected?.let { question ->
        var requestDetail by remember(question) { mutableStateOf(question.requestDetail) }
        var responsible by remember(question) { mutableStateOf(question.responsible) }
        var dueDate by remember(question) { mutableStateOf(question.dueDate) }
        var reply by remember(question) { mutableStateOf("") }
        var done by remember(question) { mutableStateOf(question.done) }
        AlertDialog(onDismissRequest = { selected = null }, title = { Heading(house.path(question.placeId)) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(question.concern.question)
                    OutlinedTextField(requestDetail, { requestDetail = it.take(1000) }, Modifier.fillMaxWidth(),
                        label = { Text("Was fehlt noch?") }, placeholder = { Text("z. B. Prüfbericht zur Heizung") })
                    OutlinedTextField(responsible, { responsible = it.take(200) }, Modifier.fillMaxWidth(),
                        label = { Text("Wer klärt das?") }, placeholder = { Text("z. B. Verkäuferseite") })
                    OutlinedTextField(dueDate, { dueDate = it.take(40) }, Modifier.fillMaxWidth(),
                        label = { Text("Bis wann?") }, placeholder = { Text("z. B. 15.01.2027") }, singleLine = true)
                    OutlinedTextField(reply, { reply = it.take(3000) }, minLines = 3, maxLines = 6,
                        label = { Text("Antwort oder Nachweis") })
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(done, { done = it })
                        Text("Rückfrage geklärt")
                    }
                    Hint("Eine Zusage allein lässt die Frage offen.")
                }
            }, confirmButton = { Button({
                if (save(house.updateFollowUp(question, requestDetail, responsible, dueDate, reply, now(), done))) {
                    selected = null
                }
            }, enabled = reply.isNotBlank() || !done || question.replies.isNotEmpty()) { Text("Speichern") } },
            dismissButton = { TextButton({ selected = null }) { Text("Abbrechen") } })
    }
}


@Composable
internal fun RoomPicker(type: RoomType?, choose: (RoomType?) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        OutlinedButton({ open = true }, shape = edge) {
            Text("Raumtyp · ${type?.label ?: "Ohne Typ"}")
            ExpandIndicator(open, compact = true)
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false },
            modifier = Modifier.heightIn(max = 320.dp)) {
            (listOf(null) + RoomType.entries).forEach { option ->
                DropdownMenuItem(text = {
                    Text(option?.label ?: "Ohne Typ", color = if (option == type) Pine else Ink,
                        fontWeight = if (option == type) FontWeight.Bold else FontWeight.Normal)
                }, onClick = {
                    open = false
                    if (type != option) choose(option)
                })
            }
        }
    }
}
