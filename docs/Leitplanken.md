# Risikobegrenzung für Deutschland

Planungsstand 30.12.2026. Diese Produktentscheidungen reduzieren Risiken. Eine verbindliche rechtliche Freigabe steht aus.

## Umfang der ersten Version

Alle Tipps, Fragen, Erklärungen, Fotohinweise und Regeln sind Bestandteil der Installation und ohne Verbindung nutzbar. Keine KI in Version 1, auch nicht lokal. Keine externen Modelle, API-Schlüssel, automatischen Uploads oder nachgeladenen Inhalte.

| Bereich | Umsetzungsregel | Prüfung vor Abnahme |
|---|---|---|
| Datenquellen | Einzelne zulässig verwendbare Eckdaten manuell eingeben. Keine Portalabfragen, Linkvorschauen, Inseratskopien, Preisüberwachung oder zentrale Sammlung | Test mit URL im Notizfeld löst keinen Abruf aus |
| Inhalte | Eigene Checklisten und Grafiken erstellen. Lizenzen, Herkunft, erlaubte Nutzung und Stand für jeden Fremdinhalt dokumentieren | Keine fremden Inseratsfotos, Texte oder Grundrisse als Beispieldaten |
| Privatsphäre | Objektkürzel genügt. Kein App-Konto, Tracking, Werbe-SDK, eigener Cloud-Dienst oder Kontaktzugriff. Keine sensiblen Inhalte in Protokollen | Netzverkehr, Fehlerprotokolle, temporäre Dateien und Betriebssystem-Backups prüfen |
| Fotos und Verknüpfung | Nur erlaubte eigene Aufnahmen. Keine Personen, privaten Unterlagen, Namen oder identifizierenden Zählerdetails. Keine fremden Inseratsbilder. Bei fehlender Erlaubnis bleibt die Textnotiz verfügbar | Kamera erst auf Nutzeraktion. Original im sichtbaren Galeriealbum oder Ordner des Hauses, in der App nur Verweis. Bestehende Bilder gezielt auswählen, keinen Vollzugriff voraussetzen |
| Erinnerungen | Aufgaben, Fälligkeiten und Terminverlauf lokal je Haus speichern. Nur Rollen statt Kontaktdaten abfragen | Keine Kalender-, Kontakt- oder Standortberechtigung, keine Nachrichten an Dritte, kein Push-Dienst |
| Ton | Nur Textnotizen in Version 1. Spätere eigene Sprachnotizen getrennt prüfen | Keine Mikrofonberechtigung, keine Gesprächsmitschnitte |
| Ergebnis | Beobachtung, Aussage, Schätzung und Nachweis getrennt ausweisen. Keine Schadensdiagnosen, Verkehrswertgutachten, individuelle Rechtsprüfung oder Kaufgarantie | Ungeklärte Punkte in Vergleich, PDF und ZIP erhalten. Keine Anleitung zum Öffnen von Verteilern oder Eingriffen an Anlagen |
| PDF und Objekt-ZIP | Lokale Vorschau, Fotos standardmäßig abgewählt, nur das gewählte Haus. Erst nach Bestätigung lokal sichern oder bewusst über Systemdialog freigeben | Fremde Hausdaten, private Pfade, Standortmetadaten und nicht ausgewählte Bilder ausschließen. Auf verbleibende externe Kopien hinweisen |

## Lokale Hausakte

Für Mac und Android gilt die [Klartextspeicherung](Implementierungsplan.md#klartextspeicherung). Die App legt ihre Akte ausschließlich im jeweiligen App-Verzeichnis ab. Wer die Datei lesen kann, hat Zugriff auf alle Angaben einschließlich Freitexten und Finanzdaten. Die App verändert keine Schutzmechanismen des Betriebssystems. Keine Passwörter, App-Verschlüsselung, Schlüsselbund- oder Keystore-Zugriffe für die Akte, auch bei Tests und Migration. Frühere verschlüsselte Bestände bleiben ohne Import getrennt. Bei Fehlern den letzten gültigen Stand bewahren.

## Fotos über alle Termine hinweg

1. **Vor der Aufnahme oder Verknüpfung** Erlaubnis der Berechtigten für die konkrete Nutzung klären, besonders in bewohnten Räumen. Bestätigung für den betroffenen Bereich und Termin bzw. die ausgewählte eigene Bildgruppe festhalten. Keine allgemeine Freigabe auf andere Termine oder Häuser übertragen. Bei Korrektur des Hauses Berechtigung erneut bestätigen. Die Betriebssystemfreigabe ersetzt diese Klärung nicht.
2. **Sichtbarkeit vorab erklären.** Je Haus ein eigenes sichtbares, neutral benanntes Album bzw. einen Bilderordner in der Systemgalerie anlegen. Originale sind außerhalb des App-Verzeichnisses sichtbar und unterliegen den Geräte-, Freigabe- und Sicherungseinstellungen des Nutzers. Je nach Einstellung können etwa [iCloud-Fotos](https://support.apple.com/de-de/118447) oder [Google Fotos](https://support.google.com/photos/answer/6174018?hl=de) Bilder unabhängig von der App synchronisieren, auch später nach dem Flugmodus. Bei unklarer Erlaubnis nur Text nutzen.
3. **Zugriff begrenzen.** Kamera und Galerie getrennt und erst bei Bedarf freigeben. Systemauswahl und begrenzte Rechte nutzen, keine pauschale Mediatheksfreigabe verlangen. Nur erlaubte, ausdrücklich ausgewählte eigene Standbilder verknüpfen. Keine Suche im übrigen Bestand, keine Ordnerüberwachung. Nur benötigte Einzelzugriffe erhalten und nach letzter Entknüpfung soweit technisch möglich freigeben. [Plattformgrenzen](Implementierungsplan.md#systemgalerie) beachten.
4. **Keine private Bildablage.** Dauerhaft nur Referenzen und Zuordnungen samt Erlaubnisvermerk in der lokalen JSON-Datei. Keine Bilddateien, eingebetteten Miniaturen, dauerhaften Vorschauen oder Bildinhalte in Protokollen und App-Backups. Vorschauen bei Bedarf aus der Galerie im Arbeitsspeicher erzeugen. Keine Standortberechtigung, keine GPS-Daten in neuen Aufnahmen hinterlegen. Bestehende Originale einschließlich ihrer Metadaten unverändert lassen.
5. **Ausfall und Löschung.** Die App lädt keine Bilder aus der Cloud nach. Fehlende Rechte, nur online verfügbare oder extern gelöschte Fotos dürfen weder Notizen noch Zuordnungen zerstören. Nach externer Löschung ist das Bild auch in der App verloren. „Bild nicht verfügbar“ ohne alte Vorschau oder Bildlink anzeigen. Zugriffsfehler allein belegen keine Löschung. Erneute Auswahl ermöglichen. Entknüpfen und Löschen in der App lassen originale Galerieeinträge, Alben und Ordner unangetastet. Externe Bilder weder ungefragt verschieben noch duplizieren.
6. **PDF und ZIP.** Bei jeder Freigabe erneut mit leerer Bildauswahl starten. Nur bewusst ausgewählte, aktuell erreichbare Standbilder für diesen Export aus den Bildpixeln mit korrekter Ausrichtung erzeugen. Standortdaten, Quellmetadaten, eingebettete Vorschauen, Audio- und Videobestandteile verwerfen. Keine lokalen Galeriekennungen oder Gerätepfade exportieren. Bei Ausfall vor Fertigstellung neu bestätigen lassen. Temporäre Exportdaten nach Erfolg, Abbruch, Fehler oder Neustart bereinigen.

## Freiwillige externe Auswertung

- Das [Objekt-ZIP](Implementierungsplan.md#objekt-zip) ist eine transportable Kopie außerhalb des App-Verzeichnisses. Als unverschlüsselt kennzeichnen. Vor Erstellung auf Ortsangaben, Finanzdaten, freie Notizen, mögliche Identifizierbarkeit von Innenräumen und die Grenzen der Metadatenentfernung hinweisen. Keine automatische Anonymisierung versprechen.
- Haus und Umfang vorab prüfen lassen. Nur notwendige Profil- und Budgetdaten dieses Hauses einschließen. Freitexte können Angaben zu anderen Personen oder Objekten enthalten. Bei Bedarf abbrechen und vor erneutem Export korrigieren. Bilder einzeln oder für dieses Haus gesammelt bewusst auswählen, auch bei erneutem Export. Nur ausgewählte, bereinigte Bildkopien mitgeben. Originale, Vorschaubilder und versteckte Dateianhänge ausschließen.
- Erstellung und Weitergabe sind getrennte Aktionen. Weder ein Konto noch ein KI-Dienst gehört zum Export. Vor einem selbst veranlassten Upload oder der Freigabe eines Ordners Berechtigung zur Weitergabe, Empfänger, Speicherort, Aufbewahrung, Löschung und Nutzung zum Modelltraining prüfen. Externe Kopien können nach dem Löschen in der App fortbestehen.
- Abbruch, Speicherfehler und Neustart dürfen keine zugänglichen Teilarchive oder ungeschützten Arbeitskopien hinterlassen. Nach erfolgreicher Übergabe interne Arbeitsdateien entfernen. Bewusst extern gespeicherte Dateien bleiben beim Nutzer.

## Spätere Ideen mit eigener Freigabe

- PDF- oder OCR-Import erst nach Prüfung der Nutzungsrechte, Daten Dritter und lokalen Zwischenspeicherung. Auch offline ist die Verwendung fremder Inhalte nicht automatisch zulässig.
- Portal-API, regionale Vergleichswerte und Preisverläufe nur bei geklärter Berechtigung für Abruf, Speicherung, Anzeige und kommerzielle Nutzung. Eine verfügbare Schnittstelle allein reicht nicht.
- KI-Fotohilfe erst nach Prüfung von Fehlerfolgen, Datenschutz, anwendbaren KI-Vorgaben und Bildrechten. Hinweise müssen überprüfbar bleiben. Keine Ferndiagnosen.
- Vor Cloud-Synchronisation oder externen Diensten Datenflüsse, Rollen, Rechtsgrundlage, Informationspflichten, Löschung, Verträge und Drittlandtransfers klären.

## Vor öffentlicher Freigabe

- [ ] Datenflüsse einschließlich Store, Support und Absturzberichten dokumentieren. Lokaler Betrieb allein klärt die datenschutzrechtlichen Pflichten nicht.
- [ ] Anbieterangaben, Datenschutzinformationen, Nutzungsbedingungen, Haftung, Verbraucherrechte und gegebenenfalls Barrierefreiheit für das konkrete Vertriebsmodell prüfen lassen.
- [ ] Checklisten und Kostentexte fachlich prüfen. Quellen und Lizenzen dokumentieren.
- [ ] Vor kommerziellem Start IT-rechtliche Prüfung des tatsächlichen Builds und der Werbeaussagen einplanen. Offene wesentliche Punkte sperren die Veröffentlichung.

## Ausgangsquellen für die erneute Prüfung

[ImmoScout24, insbesondere Ziffern 8.2 und 8.3](https://www.immobilienscout24.de/agb/nutzungsagb.html) regelt automatisierte Abfragen und Weiterverwendung. Andere Anbieter separat prüfen. [§ 87b UrhG](https://www.gesetze-im-internet.de/urhg/__87b.html) betrifft unter anderem systematische Entnahmen unter bestimmten Voraussetzungen. [§ 201 StGB](https://www.gesetze-im-internet.de/stgb/__201.html) schützt das nichtöffentlich gesprochene Wort. Zur Datenminimierung und technischen Gestaltung siehe [DSGVO, insbesondere Art. 5, 25 und 32](https://eur-lex.europa.eu/eli/reg/2016/679/oj/deu).
