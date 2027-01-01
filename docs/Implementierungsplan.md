# Implementierungsplan

[Stand des Prototyps](#stand-des-prototyps) · [Haus vorbereiten und direkt prüfen](#haus-vorbereiten-und-direkt-prüfen) · [Objektansicht](#objektansicht) · [HS-Abnahme](#abnahme-der-hausstruktur) · [Klartextspeicherung](#klartextspeicherung) · [Speicherabnahme](#speicherabnahme) · [Raumtypen und Prüfpunkte](#raumtypen-und-prüfpunkte) · [Abnahme für GPT Luna Max](#abnahme-für-gpt-luna-max) · [Entscheidungsprotokoll](#entscheidungsprotokoll) · [Zielbild und Datenmodell](#datenmodell) · [Abnahme der Version 1](#reihenfolge-und-abnahme)

## Stand des Prototyps

Android und Mac führen die Hausakte offline. Ein Kotlin/Wasm-Webtarget stellt dieselbe gemeinsame Compose-Oberfläche als statische Website bereit und speichert die Akte im `localStorage` des Browsers. Es gibt keine Synchronisierung zwischen Browser, Android und Mac. Die einspaltige Handyansicht enthält verschachtelte, aufklappbare Bereiche vom Grundstück bis zum einzelnen Raum. Alle 216 Fragen sind bei Bedarf einem Ort zuordenbar. Antworten, Prüfergebnisse, Quellenhinweise, Haken, Befunde und lokale Fotoverweise werden direkt am jeweiligen Ort gespeichert. Persönliche Muss-Kriterien, Kostennotizen und Rückfragen mit Ansprechperson und Frist gehören zum ausgewählten Haus. Bestehende Besichtigungsergebnisse bleiben am ursprünglichen Termin. Browser-Dateiauswahl und Fotozugriff sind noch nicht angebunden. Der [aktuelle Teststand](#abnahme-des-stifts-auf-ergebniskarten) und die frühere [Speicherabnahme](#speicherabnahme) dokumentieren die Nachweise.

Suchprofil, Finanzrahmen, Kriterienabgleich, Wiedervorlagen, Vergleich, persönliche Entscheidung, Aufnahme über die Kamera, Sammelauswahl von Bildern, PDF, ZIP und iOS gehören weiterhin zum [Zielbild](Produktidee.md).

## Haus vorbereiten und direkt prüfen

Beim ersten Start das Objekt mit einem Kürzel anlegen. Die [Vorlage](Start.md#hausstruktur-vorbereiten) bildet Grundstück, Garten mit Terrasse und Schuppen sowie Haus, Gebäudeteile, Geschosse, Wohnung, alle 30 Bereichstypen und alle 15 Raumtypen ab. Die Vorlage enthält Vorschläge für R01 bis R120 und lässt sich jederzeit mit **Bearbeiten**, **Unterbereich hinzufügen** und **Raum hinzufügen** anpassen.

**Datenhaltung.** Das Feld parentId verknüpft Bereiche auf beliebig vielen Ebenen. Räume sind Endpunkte. Das Verschieben wahrt Orts-IDs und lehnt Zyklen, Raumnachfolger und doppelte Namen am Ziel ab. Entfernen blendet den Ort samt Unterorten aus dem Rundgang aus. Die Orts-IDs und zugehörigen Einträge bleiben für die Wiederherstellung erhalten. Bereichs- und Raumtypen steuern die Vorschläge. Das Feld assignedPrompts speichert weitere stabile Katalog-IDs. Alte Ortslisten werden beim Laden beibehalten, frühere Anker-IDs bleiben lesbar. Direkte Haken, Texte, Befunde und Fotoverweise liegen in placeNotes je Orts-ID. Gespeicherte Termine behalten ihre bisherigen Pfade, Raumtypen und Einträge. Hausweite Inserat- und Maklereinträge bleiben verfügbar.

## Objektansicht

Alle Seiten verwenden dasselbe einspaltige Handy-Layout. Der gemeinsame Inhaltsbereich passt sich schmaleren Geräten an und ist in breiteren Fenstern mittig auf 440 dp begrenzt. Das Mac-Fenster startet in dieser Breite.

Über **+ Objekt** lassen sich weitere Häuser anlegen und über den Objektnamen auswählen. Die aufklappbare Objektstruktur enthält das Grundstück. Ortskarten nutzen volle Breite; Farbstufen zeigen Ebenen. Ein anklickbarer Pfad oben passt sich an den beim Scrollen sichtbaren Ort an und navigiert zu seinen Elternorten. Die Kopfzeile jedes Orts zeigt den Typ mit der Kennzeichnung „Bereich“ oder „Raum“. Räume haben eine eigene Farbgebung. Die Symbole rechts öffnen **Prüfen** und **Bearbeiten** direkt. **Befund und Notiz** bietet je Bereichs- und Raumtyp passende Vorschläge. Mehrere Befunde können gleichzeitig gewählt werden und erscheinen zusammen mit der Notiz am Ort. Die Prüfliste führt über **Voriger Ort** und **Nächster Ort** entlang der Hierarchie. **Objektstruktur** im Hauptmenü öffnet die Struktur mit dem zuletzt geprüften Ort. Aufgeklappte Orte listen Prüfkriterien mit gesetztem Haken oder vorhandenen Texten direkt auf. Hausweite Ergebnisse stehen am Ende der Struktur.

Das feste Hauptmenü am unteren Bildschirmrand führt zur Objektstruktur, zum gesamten Prüfkatalog, zum Inserat, zu den Maklerfragen und zum Objektprotokoll. Die Löschaktion bleibt mit Bestätigung am Ende der Objektansicht.

Der **gesamte Prüfkatalog** zeigt alle 216 Fragen des ausgewählten Objekts, mit Einträgen getrennt nach Orts-ID und früherer Besichtigung. Ortspfad und Verweis führen zur Hierarchie. Hausweite Einträge werden als Objektbezug angezeigt. Entfernte Orte bleiben mit ihrem Pfad in den Ergebnissen sichtbar. Die Filter unterscheiden gespeicherte Antworten von sonstigen Einträgen.

Neue Fotoverweise speichern Referenz und Erlaubnisdatum am Ort. Historische Fotoverweise bleiben in ihren Terminen. Android öffnet das System-Dateiauswahlfenster für lokale Dokumente. macOS verwendet einen Dateidialog für lokale JPEG- und PNG-Dateien. Die Vorschau entsteht im Arbeitsspeicher. Beim Entknüpfen wird eine Android-Freigabe nach der letzten Nutzung der Referenz freigegeben. [Bedienung](Start.md#fotos-am-ort) · [Leitplanken](Leitplanken.md#fotos-über-alle-termine-hinweg)

## Objektprotokoll

Das schreibgeschützte Protokoll erzeugt aus der ausgewählten Hausakte eine lesbare Übersicht. Hausweite Prüfeinträge, Ortsbefunde und Notizen, Antworten, Kommentare, Haken, Rückfragen und frühere Einträge werden nach Ort oder Termin gruppiert. Die Protokollansicht zeigt Ortsfotos einmal je Ort bzw. Termin. Im kopierten Berichtstext nennen Fotoquellen nur die laufende Nummer und das Erlaubnisdatum. Bilddateien sowie lokale Pfade und Galeriekennungen bleiben außerhalb des Textes. Auf ausdrückliche Bestätigung kopiert die App den Bericht als Text in die Zwischenablage. Eine spätere Weitergabe erfolgt durch die Nutzerin oder den Nutzer.

## Klartextspeicherung

- **Eine Datei je Installation.** `JournalStore` liest und schreibt das gesamte Journal als gewöhnliches UTF-8-JSON in `journal.json`. Auf dem Mac liegt es unter `~/Library/Application Support/Hauskauf-Assistent/`, auf Android unter `noBackupFilesDir`. Die Plattformen bleiben getrennt und offline. Wer die Datei lesen kann, kann alle enthaltenen Angaben lesen.
- **Keine Schlüsselzugriffe.** App, Entwicklungsstart, Tests und etwaige Formatumstellungen der Hausakte kommen ohne App-Passwort, App-Verschlüsselung, macOS-Schlüsselbund und Android Keystore aus. Keine Schlüssel oder Kennungen suchen, prüfen, anlegen, lesen, ändern oder löschen. Auch keine Abfrage zu Testzwecken. Die frühere Anbindung samt nativer Bibliothek, Buildschritt, Passwortdialog und Importpfad wurde entfernt. Betriebssystemschutz, Dateirechte und Sicherungseinstellungen unverändert lassen.
- **Getrennter Bestand.** `journal-mac.hka`, `journal.hka`, `keychain.id`, `salt` und vorhandene Schlüssel unangetastet lassen. Kein Öffnen, Entschlüsseln, Migrieren, Umbenennen, Bereinigen oder Überschreiben. Der Prototyp prüft auch die Existenz der Altakten nicht. Es gibt keinen Hinweis und kein Importangebot. Fehlt die neue Datei, beginnt eine eigene leere Akte. Ein vorhandenes JSON hat immer Vorrang.
- **Datenintegrität.** Nur bei sicher fehlender neuer Datei leer beginnen. Bei Lese- oder Formatfehlern die betroffene Datei erhalten, einen Fehler zeigen und keine leere Akte darüber speichern. Änderungen über eine eigene temporäre Datei im selben Ordner vollständig schreiben und atomar ersetzen. Erfolg erst danach anzeigen. Bei Fehlern den letzten gültigen Stand behalten. Nur eigene temporäre Klartextdateien bereinigen. Die Mac-Sperre gegen gleichzeitiges Schreiben bleibt.
- **Aktuelles Dateiformat.** `JournalFileStore` kodiert das gesamte `Journal` einschließlich Standardwerten als JSON. Eine eigene Schema-Version fehlt. Neue optionale Felder mit passenden Vorgaben versehen. Unbekannte Felder und Enum-Werte können das Öffnen verhindern. Dateinamen, Feldnamen, Typkennungen und Frage-IDs bei Änderungen auf Kompatibilität prüfen. Die Versionsnummer des geplanten Objekt-ZIP gilt nur für den Export.

## Raumtypen und Prüfpunkte

Benennung und Typ von Bereichen und Räumen lassen sich am aufgeklappten Ort über **Bearbeiten** ändern. Im Rundgang steht die Raumtypwahl zusätzlich in der Prüfliste zur Verfügung. Beim Typwechsel bleiben zugeordnete Fragen und bisherige Einträge am Ort.

### Zuordnung der Fragen

Die Reihenfolge folgt `RoomType` in `Rooms.kt`. Die erste Kennung liefert die Einstiegsfrage unter „Prüfen“. Die Themen beschreiben den Grund für die jeweilige Auswahl. Fragen werden über ihre stabilen IDs aus dem [Rundgang](Pruefkatalog.md#beim-rundgang) geladen. Ein Raum erhält keine eigene Kopie des Fragetexts.

| Raumtyp | Zweck der Auswahl | Anzahl | Kennungen in Anzeigereihenfolge |
|---|---|---:|---|
| Bad | Lüftung, Fugen, Duschschwelle, Bewegungsfläche und Leitungen | 7 | R61, R62, R63, R64, R65, R58, R77 |
| Gäste-WC | Lüftung, Platz und Leitungen ohne Duschfrage | 5 | R61, R62, R64, R65, R58 |
| Küche | Anschlüsse, Abluft, Einbauten und sichtbare Spuren | 7 | R57, R58, R59, R60, R54, R43, R44 |
| Wohnzimmer | Sitzgruppe, Licht, Durchgänge, Oberflächen und Anschlüsse | 11 | R101, R102, R103, R41, R42, R43, R44, R45, R46, R49, R54 |
| Esszimmer | Sitzplätze, Weg zur Küche und Laufwege | 6 | R104, R105, R41, R44, R45, R52 |
| Schlafzimmer | Ruhe, Verdunklung, Stellfläche und Nachtweg | 9 | R106, R107, R108, R109, R43, R45, R46, R49, R52 |
| Kinderzimmer | Spiel- und Lernfläche, Licht und spätere Nutzung | 8 | R111, R112, R113, R114, R115, R43, R45, R49 |
| Arbeitszimmer | Gesprächsruhe, Bildschirm, Netz und Sonnenschutz | 8 | R51, R52, R53, R54, R55, R41, R45, R49 |
| Gästezimmer | Gästebett, Schlafkomfort und Weg zum Bad | 7 | R110, R106, R107, R109, R43, R45, R52 |
| Flur | Stufen, Engstellen, Möbeltransport und Boden | 6 | R36, R37, R38, R39, R40, R44 |
| Abstellraum | Regale, Türbreite, Rückwände und Lüftung | 6 | R116, R119, R120, R43, R44, R61 |
| Hauswirtschaftsraum | Wäsche, Lüftung, Leitungen und Rückstau | 7 | R56, R58, R117, R118, R61, R77, R80 |
| Kellerraum | Geruch, Wasser, verdeckte Stellen und Lüftung | 8 | R71, R72, R73, R74, R75, R76, R77, R61 |
| Dachraum | Fenster, Holz, Dämmung, Schrägen und offene Fachfragen | 6 | R31, R32, R33, R34, R35, R114 |
| Heizungsraum | Wartung, Baujahr, Wärmeversorgung und Zuständigkeit | 7 | R81, R82, R83, R84, R85, R77, R91 |

Die Ortsprüfliste zeigt Typvorschläge und zusätzliche Fragen zum Ort. Die Auswahl der zusätzlichen Fragen erfolgt über „Orten zuordnen“ im Gesamtkatalog. „Zur Objektstruktur“ führt zum ausgewählten Ort zurück. Der Gesamtkatalog enthält zusätzlich 60 Inseratsfragen und 36 Maklerfragen. Ohne Typ bleibt die gesamte Liste erreichbar. Bei Wohnungen steht die Gruppe um R66 zuerst. Sonst kann der Name eine Gruppe vorziehen, etwa „Keller“ die Gruppe um R71. Daraus entsteht kein gespeicherter Typ. Ein bewusst gewählter Typ hat immer Vorrang. Die Suche prüft Kennung, Gruppe, Frage, Antwort, Kommentar, Ergebnis und Quellenhinweis innerhalb der aktuellen Auswahl. Der Fortschritt zählt die gesetzten Haken der gewählten Liste unabhängig vom Suchtext.

### Was bei einer Änderung erhalten bleibt

| Eingabe | Bezug im Prototyp | Wirkung |
|---|---|---|
| Raumtyp | Place.roomType | Ändert die Vorschläge. Name, Elternbereich und Orts-ID bleiben gleich. Frühere Typen in abgeschlossenen Terminen bleiben gespeichert. |
| Prüfkriterien | Haus, Ort und Frage-ID | Direkte Haken und Texte liegen in placeNotes. Die Prüfliste zeigt zusätzlich frühere Besichtigungsergebnisse. |
| Inserat und Makler | Haus oder ausgewählter Ort | Der Einstieg über das Hauptmenü speichert hausweit. Zusätzlich im Katalog zugeordnete Fragen werden über die Ortsprüfliste direkt am gewählten Ort bearbeitet. |
| Antwort und persönlicher Kommentar | PointText am gewählten Punkt und Bezug | Beide Felder sind einzeln änderbar. Sind beide leer, entfällt der Text. Der Haken bleibt unabhängig. |
| Ortsbefund und Fotoverweis | placeNotes je Orts-ID | Befund, Notiz und Fotos bleiben beim jeweiligen Ort. Frühere Ortsbefunde und Fotos sind weiterhin in der Besichtigungshistorie verfügbar. |

**Beispiel für einen Typwechsel.** Beim Wechsel von Bad zu Küche bleibt R58 in derselben Ortsliste mit seinen Werten sichtbar. R61 mit Kommentar oder Haken erscheint unter „Weitere Fragen mit Einträgen“. Der zusätzliche Punkt erhöht die Zahl der sieben Küchenvorschläge nicht. „Alle 120“ zeigt jeden Punkt einmal. Zurück beim Typ Bad erscheint der ursprüngliche Eintrag wieder an erster Stelle. Ohne Haken und ohne Text gibt es keinen Eintrag für den Verlauf.

**Frühere Termine und Akten.** In der Objektansicht den jeweiligen Bereich oder Raum aufklappen, um Befunde und Prüfpunkte zu sehen. Frühere Besichtigungseinträge zeigen ihre Besichtigungsnummer und ihr Datum. Die Prüfliste zeigt beim jeweiligen Kriterium außerdem Ergebnisse früherer Termine und lässt Haken, Antwort und Kommentar für den ursprünglichen Termin bearbeiten. Die direkte Eingabe am Ort besitzt eigene Felder und bewahrt frühere Ergebnisse am Kriterium. Eine Versionierung einzelner Bearbeitungen gibt es nicht. Der aktuelle Raumtyp und offene Rückfragen bleiben verfügbar.

Bei älteren JSON-Strukturen gelten fehlende Typen als `null` und fehlende Text- oder Typzuordnungen als leere Sammlungen. Keinem früheren Termin den heutigen Typ zuschreiben. Die Regel betrifft ausschließlich JSON. Verschlüsselte Altakten bleiben getrennt.

## Abnahme für GPT Luna Max

### WebKit-Scrolltest (E-131)

01.01.2027, macOS 27.2.1, JDK 21. `./gradlew --offline :app:wasmJsBrowserDistribution` erfolgreich. Im nicht persistenten WKWebView mit nativem Bildtakt und simulierter Sichtbarkeit die Inseratsliste eines Testhauses langsam nach oben gezogen. Der [Bildtest](Start.md#webkit-bildtest-auf-dem-mac) mit `--scroll` ergab im bisherigen Build 0 dunkle Bildpunkte in der Mitte der Liste, im neuen Build in drei Durchläufen jeweils 11467 bei derselben Fragenfolge. Startkarte sichtbar. Chromium mit Touch, Testhaus und Drehung in allen Grafikmodi geprüft. Die Flüssigkeit auf einem physischen iPad bleibt zu prüfen.

### WebKit-Bildausgabe (E-130)

01.01.2027, macOS 27.2.1, JDK 21. `./gradlew --offline :app:wasmJsBrowserDistribution` erfolgreich. [WebKit-Bildtest](Start.md#webkit-bildtest-auf-dem-mac) mit Swift-Compiler, isoliertem Profil, simulierter Fenstersichtbarkeit und nativem Bildtakt auf localhost. Im Test mit automatischer Korrektur waren 4560 dunkle Bildpunkte in der Startkarte sichtbar. Kontrolllauf ohne Korrektur mit `?grafik=standard` ergab 0 trotz vorhandenem Bedientext. Chromium mit Touch-Emulation zeigte nach Eingabe und Drehung das Testhaus in allen Modi. Standardaufruf in Chromium blieb unverändert. Vor der Veröffentlichung war die HTTPS-Seite im WKWebView weiß. Nach [Pages-Lauf 53200103487](https://github.com/LuigiAlice/Hauskauf-Assistent/actions/runs/53200103487) zeigten die Standardadresse und `?grafik=frame` die Startkarte im selben Testaufbau. Chromium mit Testhaus erneut erfolgreich. Physisches iPad noch offen.

### Rückkehr zur gemeinsamen Oberfläche (E-129)

01.01.2027, macOS, JDK 21. `./gradlew --offline :app:wasmJsBrowserDistribution` erfolgreich. Im leeren Chromium-Testprofil auf localhost öffnete das frühere HTML-Lesezeichen die Compose-App. Das dort angelegte Testhaus war nach Aufruf der Standardadresse und im 2D-Grafikmodus sichtbar. Kein Link zur separaten Oberfläche. Die Ursache der leeren Anzeige auf dem betroffenen iPad bleibt offen.

### Frühere HTML-Ansicht ohne Canvas (E-128, entfernt mit E-129)

01.01.2027, macOS, JDK 21. `./gradlew --offline :app:wasmJsBrowserDistribution` erfolgreich. Auf localhost öffnete ein nicht persistentes WKWebView bei deaktiviertem Canvas ohne simulierten Bildtakt die sichtbare HTML-Startseite. Leeres Chromium-Profil mit Touch und blockiertem Canvas in der HTML-Ansicht bei 820 × 1180 CSS-Pixeln. Testhaus angelegt, Inserat und Ort beantwortet, nach Neuladen beide Einträge im Protokoll geprüft. HTML im Kommentar blieb Text. Vollansicht zeigte dasselbe Objekt und die Antwort. Lokal verhinderte der zweite Tab das Überschreiben des neueren Stands. Die unlesbare Testakte blieb unverändert. Nach [Pages-Lauf 53196081713](https://github.com/LuigiAlice/Hauskauf-Assistent/actions/runs/53196081713) den HTML-Start ohne Canvas in WebKit und den Chromium-Durchlauf mit Testhaus auf der öffentlichen Seite erfolgreich wiederholt. Test auf physischem iPad offen.

### Alternative Anzeige für Tablets (E-127)

01.01.2027, macOS, JDK 21. `./gradlew --offline :app:wasmJsBrowserDistribution` erfolgreich. In leeren Chromium-Profilen mit Touch bei 820 × 1180 CSS-Pixeln und Pixeldichte 2 die Startansicht, Eingabe „Testhaus“ und geöffnete Objektstruktur in beiden Modi per Screenshot verglichen. Nach Drehung auf 1180 × 820 war die Zeichenfläche 440 × 820 CSS-Pixel groß. Im isolierten WKWebView mit simulierten Animationstakten enthielt die 2D-Fläche unterschiedliche Farbwerte. Nach [Pages-Lauf 53194558296](https://github.com/LuigiAlice/Hauskauf-Assistent/actions/runs/53194558296) dieselben Tests erfolgreich auf der öffentlichen Seite wiederholt. Physisches iPad und Ursache der leeren Anzeige bleiben offen.

### Webstart in Safari (E-125)

01.01.2027, macOS, JDK 21. `./gradlew --offline :app:wasmJsBrowserDistribution` erfolgreich. Temporärer WKWebView-Test mit leerem Profil auf localhost bei 820 × 1180 CSS-Pixeln. Die Zeichenfläche war nach E-126 auf 440 CSS-Pixel Breite begrenzt. WebGL zeichnete, „Objekt anlegen“ wurde erreichbar und die Startanzeige verschwand. Simulierte Skriptblockade und fehlendes WebAssembly zeigten jeweils den passenden Hinweis mit „Erneut laden“. Das verdeckte Testfenster nutzte simulierte Animationstakte. Sichtprüfung auf einem echten iPad und langsame Verbindung bleiben offen.

01.01.2027, [Pages-Lauf 53192815253](https://github.com/LuigiAlice/Hauskauf-Assistent/actions/runs/53192815253) für 4efa4639 erfolgreich. Öffentliche URL mit `?v=4efa4639` in isolierten Profilen geprüft. WKWebView mit simulierten Animationstakten erreichte „Objekt anlegen“. Chromium mit Touch-Emulation bei 820 × 1180 und Pixeldichte 2 zeigte im Screenshot das zentrierte Formular. Die Ursache auf dem gemeldeten Gerät bleibt offen.

### Abnahme des Stifts auf Ergebniskarten

**31.12.2026.** Android-APK, Test-APK und Mac-App wurden gebaut. Alle 24 JVM-Tests und beide Android-Durchläufe bestanden. Der Workflow öffnete den Editor von I22 über den Stift auf der Ergebniskarte und bestätigte die bearbeiteten Werte nach einem Prozessneustart. Die grafische Mac-Prüfung steht offen.

### Abnahme der Altersfragen zu Bauteilen

**31.12.2026.** Die vorhandenen I- und R-Kriterien decken jetzt Einbau- und Erneuerungszeitpunkte für Dach, Fenster, Dämmung, Wärmeerzeuger, Wasserleitungen und Stromkreise ab. R94 erfragt außerdem das Inbetriebnahmejahr eines Speichers. Es kamen keine IDs hinzu; die Gesamtzahl bleibt 216. Katalogquelle und Bedienhinweis wurden angepasst. Kein Build und keine Tests ausgeführt, da nur Fragetexte und Dokumentation geändert wurden.

### Abnahme der Käuferübersicht und Quellenangaben

**31.12.2026.** Einträge können neben Antwort und Kommentar ein getrenntes Prüfergebnis, eine Quellenart und einen Quellenhinweis speichern. Der Editor bietet bei passenden Ja/Nein-Fragen Schnellantworten. Fragen lassen sich direkt am Kriterium mit fehlendem Nachweis, Ansprechperson und Frist nachverfolgen und als erledigt markieren. Bestehende Rückfragen erfassen dieselben Angaben. Im Protokoll lassen sich objektbezogene Muss-Kriterien und manuelle Arbeits- und Kostennotizen pflegen; offene Rückfragen und erfasste Auffälligkeiten erscheinen im Kaufüberblick. Altakten erhalten für neue Felder Standardwerte. Build, JVM-Tests und Android-Tests wurden in diesem Lauf nicht ausgeführt.

### Abnahme der Fragegruppen und verständlichen Einträge

**31.12.2026.** Der Kaufüberblick zeigt bei jedem Prüfeintrag die vollständige Frage, danach Ergebnis und Ort und anschließend Antwort und Kommentar. Der Gesamtkatalog ordnet Fragen nach Themenabschnitt; jeder Abschnitt lässt sich auf- und zuklappen und zeigt die Anzahl beantworteter Fragen. Bedienhinweis ergänzt. Build und Tests wurden in diesem Lauf nicht ausgeführt.

### Abnahme der lesbaren Käuferübersicht

**31.12.2026.** Prüffrage und Antwort stehen im Kaufüberblick im Vordergrund. Ergebnis, Bearbeitungsstatus und Ort erscheinen als kleinere Randangaben. Befunde und offene Klärungen stehen in getrennten, markierten Gruppen; leere Gruppen nennen ihren jeweiligen Stand. Berichtstext und Bedienhinweis angepasst. Build und Tests wurden in diesem Lauf nicht ausgeführt.

### Abnahme der platzsparenden Objektstruktur

**31.12.2026.** Ortskarten nutzen auch auf tiefen Ebenen die volle Breite. Ein fest sichtbarer, horizontal scrollbarer Pfad nennt den zuletzt geöffneten oder geprüften Ort; jeder übergeordnete Name springt zu dessen Ortskarte. Die aufklappbare Hierarchie und Farbstufen bleiben erhalten. Bedienhinweis ergänzt. Build und Tests wurden in diesem Lauf nicht ausgeführt.

### Abnahme des scrollenden Breadcrumbs

**31.12.2026.** Der Breadcrumb folgt beim Scrollen dem sichtbaren Ort in der aufgeklappten Struktur. Übergeordnete Pfadelemente springen weiterhin zum gewählten Bereich. Bedienhinweis ergänzt. Build und Tests wurden in diesem Lauf nicht ausgeführt.

### Abnahme der Ja/Nein-Fragen mit Modalverben

**31.12.2026.** Die Schnellantwort-Erkennung umfasst auch Fragen mit „Muss“, „Müssen“, „Soll“ und verwandten Formen. R52 („Muss jemand durch den Raum, um andere Zimmer zu erreichen?“) erhält damit Ja/Nein-Schaltflächen. Bedienhinweis ergänzt. Build und Tests wurden in diesem Lauf nicht ausgeführt.

### Abnahme des kompakten Ortsprüfkopfs

**31.12.2026.** Der Rückweg zur Struktur liegt in der oberen Objektleiste. Der Ortspfad und der Fortschritt teilen sich eine Zeile. Die Gruppenüberschrift für passende Raumfragen ist kleiner gesetzt. Build und Tests wurden in diesem Lauf nicht ausgeführt.

### Abnahme des appweiten Reviews

**31.12.2026.** Die Review-Funde sind umgesetzt: Befunde und offene Klärungen werden unabhängig geführt, auch wenn derselbe Eintrag zu beiden gehört. Teilweise ausgefüllte Kostenzeilen bleiben erhalten. Frühere Prüfeinträge behalten ihren damaligen Ortspfad; gemeinsame Antwort- und Quellenzeilen werden einheitlich ausgegeben. Das Einlesen unterscheidet einen sicher fehlenden Dateipfad von einem unklaren oder ungeeigneten Dateizustand und lehnt fehlerhaftes UTF-8 ab. Die Ja/Nein-Schnellantworten umfassen R28 und R42, schließen Auswahl- und Mehrfachangaben I31, I38 und I51 aus. Orte ohne Typvorschläge zeigen wieder die vollständige Rundgangsliste. Der Breadcrumb folgt dem sichtbarsten Ort; bei mehreren Objekten öffnet der Wechsel aus einer Ortsprüfung die Struktur des anderen Hauses. Veraltete Protokollerwartungen im vorhandenen JVM-Test wurden angepasst. Build und Tests wurden nicht ausgeführt.

### Abnahme der Fotothumbnails

**31.12.2026.** Verknüpfte aktuelle und frühere Fotos erscheinen im Ortsdialog als kleine Vorschaubilder mit Datum und Aktion zum Öffnen oder Entknüpfen. Die Vorschau für die Liste wird stärker verkleinert dekodiert; das große Bild lädt erst beim Antippen. Build und Tests wurden nicht ausgeführt.

### Zuordnung von Fotos zu Prüfkriterien

**31.12.2026.** Fotos sind an Ort oder Besichtigungstermin gebunden, nicht an einzelne Kriterien. Die zwischenzeitliche Anzeige derselben Ortsfotos unter jeder Frage wurde entfernt. Thumbnails erscheinen einmal in der aufgeklappten Ortskarte und einmal im Kopf der Ortsprüfliste. Die Protokollansicht und der kopierte Berichtstext führen Fotoquellen beim Ort und Termin.

### Abnahme von Fotos direkt an Ortskarten

**31.12.2026.** Aufgeklappte Ortskarten zeigen aktuelle und frühere Fotos direkt unter den Ortsaktionen. Die Bilder sind sichtbar, auch wenn für den Ort noch kein Prüfkriterium bearbeitet wurde. Build und Tests wurden nicht ausgeführt.

### Abnahme von Fotos im Protokoll

**31.12.2026.** Aktuelle und frühere Ortsfotos erscheinen einmal je Orts- oder Besichtigungsabschnitt in der Protokollansicht. Sie werden nicht unter jedem Kriterium wiederholt. Der kopierte Berichtstext bleibt bei Quellenverweisen.

### Abnahme der Protokollnavigation

**31.12.2026.** Eine feste Leiste bleibt beim Lesen sichtbar, benennt den aktuellen Abschnitt und öffnet eine scrollbare Sprungliste. Die Sprünge führen zum Kaufüberblick, zu Orts- und Besichtigungsabschnitten sowie Rückfragen. `:app:compileKotlinDesktop` und `:androidApp:compileDebugKotlin` bestanden. Tests wurden nicht ausgeführt.

### Abnahme der Käuferübersicht und Sicherung

**31.12.2026.** Objektsteckbrief und Unterlagenliste lassen sich im Kaufüberblick pflegen. Unterlagen können lokal verknüpft und nach Status geführt werden. Kosten lassen sich Ort und Frage zuordnen. Mehrere Objekte vergleichen sich anhand von Steckbriefdaten und Prüfstand. Das Protokoll lässt sich durchsuchen, nach Auffälligkeiten oder offenen Punkten filtern, als Markdown kopieren und über den Systemdruckdialog drucken. JSON-Sicherung und bestätigte Wiederherstellung verwenden lokale Dateidialoge und enthalten Verweise, keine Originaldateien. Ein ZIP enthält Bericht und versioniertes JSON für ein Haus. Fotos starten abgewählt und werden nur nach Auswahl verkleinert und metadatenfrei eingebettet; Dokumentverweise und nicht ausgewählte Bilder werden entfernt.

### Abnahme der Fotos an Prüfkriterien

**31.12.2026.** Fotos können direkt einem einzelnen Prüfkriterium zugeordnet werden. Diese Bilder erscheinen nur bei diesem Kriterium in Ortsstruktur, Katalog und Protokoll. Ortsfotos bleiben dem Bereich oder Raum zugeordnet. Fotos erhalten Beschreibungen. Die Gesamtgalerie durchsucht Bildbeschreibungen, Ortsnamen und Fragen und kann zwischen Orts- und Kriterienfotos filtern. Android öffnet für Aufnahmen ab API 29 die Systemkamera mit Ziel im Bilderordner. Die App speichert Verweise und erstellt Vorschaubilder im Speicher.

### Abnahme der Bearbeitung in der Objektstruktur

**31.12.2026.** Android-APK, Test-APK und Mac-App wurden offline gebaut. Alle 24 JVM-Tests und beide Android-Durchläufe sind bestanden. Der Workflow beantwortete die hausweite I22, öffnete sie aus der Objektstruktur, änderte Antwort und Haken und bestätigte beide Werte nach einem Prozessneustart. Der Lauf prüfte auch den Rücklink und die Fragezuordnung aus E-080. Die grafische Mac-Prüfung steht offen.

### Abnahme des Rücklinks zur Objektstruktur

**31.12.2026.** Android-APK, Test-APK und Mac-App wurden offline gebaut. Alle 24 JVM-Tests bestanden. Der Android-Test für den Rücklink und die Fragezuordnung im Katalog wurde kompiliert. Der Lauf blieb offen, weil die automatische Freigabe den Start des isolierten Emulators wegen eines Nutzungslimits nicht ausführen konnte. Die grafische Mac-Prüfung steht ebenfalls offen.

### Abnahme der Navigation und Ortsfragen

**31.12.2026.** Android-APK, Test-APK und Mac-App wurden gebaut. Alle 24 JVM-Tests und beide Android-Durchläufe bestanden. Der Workflow prüft, dass die zweite Leiste in Inserat und Makler fehlt und dass sich eine Inseratsfrage aus der Ortsprüfliste dem Bad zuordnen lässt. Die grafische Mac-Prüfung steht offen.

### Abnahme der kurzen Menütitel

**31.12.2026.** Beide Android-Durchläufe auf einem schmalen Emulator mit rund 343 dp Bildschirmbreite bestanden. Der Test bestätigt eine vollständige Zeile für alle fünf Menütitel. 24 JVM-Tests bestanden und die Android- und Mac-Pakete wurden gebaut. Die grafische Mac-Prüfung steht offen.

### Abnahme der Fotofunktionen

**01.01.2027.** `./gradlew --console=plain :app:desktopTest :androidApp:assembleDebug :androidApp:assembleDebugAndroidTest :app:createDistributable :app:wasmJsBrowserDistribution --continue` erfolgreich. 28 Desktoptests einschließlich Fotozuordnung nach JSON-Rundlauf und selektivem Export. Beide Instrumentierungsläufe gemäß Start.md auf isoliertem API-34-Emulator bestanden. Mac-Helfer im App-JAR nachgewiesen. Isoliertes Chrome-Profil mit 375 × 720, synthetischem PNG und simulierter Kamera geprüft. Miniatur und Vollbild nach Neuladen sichtbar, Bildkopie nach letztem Entknüpfen entfernt. ZIP-Auswahl per Miniatur, Integrität von JPEG, JSON und Markdown mit `unzip -t` bestätigt. Offen sind physische Kameras, native Auswahldialoge, Android 8/9 und die manuelle Mac-Ausführung.

### Abnahme des App-Reviews

**01.01.2027.** Erfolgreich mit `./gradlew --console=plain :app:desktopTest :androidApp:assembleDebug :androidApp:assembleDebugAndroidTest :app:createDistributable :app:wasmJsBrowserDistribution --continue`. 27 Desktoptests erfolgreich. Auf dem isolierten Android-34-Emulator bestanden beide in Start.md beschriebenen Instrumentierungsläufe mit Prozessneustart. Danach wurde die Meldung bei konkurrierenden Browseränderungen präzisiert und der gemeinsame Build erneut geprüft. Im isolierten Chrome-Profil bei 375 × 720 waren die Wiederherstellung beim Erststart und der Tab-Hinweis sichtbar. Beim Öffnen des Testorts wurde nur der Tab-Stand komprimiert, der zweite dauerhafte Stand blieb erhalten. Offen bleiben der manuelle Mac-Neustart, echte Kamera- und Dateidialoge sowie der Test auf einem physischen Handy.

### Abnahme der kompakten Hauptbereiche

01.01.2027 · Sichtprüfung auf dem Handy und Android-Bedienlauf offen.

### Abnahme Vollbild

01.01.2027 · Geräteprüfung für Öffnen und Verlassen über Symbol und Systemsteuerung offen.

### Abnahme des kompakten Katalogs

01.01.2027 · Android-Bedienschritte angepasst. Sichtprüfung auf dem Handy offen.

### Abnahme der Aufklapppfeile

**01.01.2027.** Sichtprüfung im mobilen Browser offen. Pfeilrichtung in beiden Zuständen prüfen.

### Abnahme des Webtargets und GitHub Pages

**31.12.2026.** Kotlin/Wasm-Produktionsausgabe wurde mit `:app:wasmJsBrowserDistribution` erfolgreich gebaut. Die erzeugte HTML-Hülle lädt `app.js`; zwei Wasm-Dateien werden relativ geladen. Die Hausakte verwendet das lokale Browser-`localStorage`, ohne Synchronisierung. Das Pages-Workflow-File baut die Website bei Push auf `main`. Dateiauswahl, Fotozugriff sowie Hausaktenimport und -export sind im Browser nicht verfügbar. Der Push `5615e015` wurde von GitHub Actions erfolgreich gebaut und veröffentlicht. Der Browserstart unter `https://luigialice.github.io/Hauskauf-Assistent/` wurde geöffnet und zeigte den Einstieg „Objekt anlegen“.

### Abnahme der mobilen Browserhöhe und des Prüfdialogs

**01.01.2027.** Die HTML-Hülle verwendet die dynamische Browserhöhe und reserviert den unteren sicheren Bildschirmrand. Der Editor begrenzt den scrollbaren Frageninhalt auf 62 % der verfügbaren App-Höhe, damit Kopf- und Aktionszeile Platz behalten. `:app:wasmJsBrowserDistribution` lief erfolgreich. Die konkrete Handyansicht auf Android und iPhone steht für diesen Änderungssatz noch aus.

### Abnahme des Browser-Speicherformats

**01.01.2027.** Browserakten werden mit LZ-String 1.5.0 in UTF-16 komprimiert, bevor sie in `localStorage` geschrieben werden. Das vorhandene Klartext-JSON bleibt lesbar und wird bei der nächsten Änderung ins komprimierte Format überführt. Ein Browser-Quota-Fehler wird in eine speicherbezogene App-Meldung übersetzt; die vorherige Akte bleibt erhalten, wenn der neue Wert nicht gespeichert werden kann. Der Kotlin/Wasm-Produktionsbuild mit der neuen npm-Abhängigkeit lief erfolgreich. Ein absichtlich bis zum Limit gefüllter Browser-Speicher wurde nicht separat simuliert.

### Abnahme des tabinternen Speicher-Fallbacks

**01.01.2027.** Wenn der dauerhafte `localStorage`-Schreibzugriff scheitert, speichert die App ersatzweise in `sessionStorage` und zeigt dauerhaft einen Hinweis zum Verlust beim Schließen des Tabs. Ein Versionsparameter an `app.js` umgeht veraltete Browser-Caches. Der Produktionsbuild `:app:wasmJsBrowserDistribution` war erfolgreich. Der erzeugte Adapter greift auf den Standardexport zu. Ein Browserlauf mit gesperrtem Speicher steht aus.

### Abnahme des Objektprotokolls

**31.12.2026.** Android-APK, Test-APK und Mac-App wurden offline gebaut. Alle 24 JVM-Tests und beide Android-Durchläufe bestanden. Der Modelltest prüft getrennte Objekt-, Orts- und Termineinträge, Befunde, Haken, Rückfragen und Fotoquellen. Lokale Pfade und Galeriekennungen fehlen im kopierbaren Bericht. Android öffnet das schreibgeschützte Protokoll und bestätigt das Kopieren. Die grafische Mac-Prüfung steht offen.

### Abnahme des Hauptmenüs

**31.12.2026.** Android-APK, Test-APK und Mac-App wurden offline gebaut. Alle 23 JVM-Tests und beide Android-Durchläufe sind bestanden. Der Android-Test öffnet alle vier Menüziele, klappt über „Objektstruktur“ die Hierarchie wieder auf und springt aus einer Ortsprüfung sowie aus dem Prüfkatalog zum richtigen Ort. Die grafische Mac-Prüfung steht offen.

### Abnahme der Handyansicht

**31.12.2026.** Android-APK, Test-APK und Mac-App wurden offline gebaut. Alle 23 JVM-Tests bestanden. Beide Android-Durchläufe bestanden. Der Emulator wurde bei normaler Handybreite und mit auf 1600 Pixel verbreitertem Fenster geprüft. Der zweite Durchlauf bestätigte den 440-dp-Inhaltsrahmen auf dem breiteren Bildschirm. Auf macOS wurde die Oberfläche in diesem Lauf nicht geöffnet.

### Abnahme der Hinzufügen-Symbole

**31.12.2026.** Android-APK, Test-APK und Mac-App wurden offline gebaut. Alle 23 JVM-Tests und beide Android-Durchläufe bestanden. Der Workflow legte ein Geschoss über das Ordnersymbol und ein Schlafzimmer über das Türsymbol an. Die grafische Mac-Prüfung steht offen.

### Abnahme des gesamten Prüfkatalogs

**31.12.2026.** Der Offline-Build von Android-APK, Test-APK und Mac-App war erfolgreich. Alle 23 JVM-Tests und beide Android-Durchläufe bestanden. Der Modelltest prüft getrennte Einträge derselben Frage in zwei Räumen und in früheren Terminen. Android speichert unterschiedliche Antworten auf R61 im Bad und Gäste-WC, zeigt beide unter einer Frage samt Ortspfaden und öffnet über den Verweis das Bad in der Hierarchie. Die grafische Mac-Prüfung steht offen.

### Abnahme der Prüfergebnisse in der Hierarchie

**31.12.2026.** Der Offline-Build von Android-APK, Test-APK und Mac-App war erfolgreich. Alle 22 JVM-Tests und beide Android-Durchläufe bestanden. Der Android-Test prüft nach Rückkehr und Neustart die Anzeige von Antwort und Kommentar zu R61 sowie R62 mit Haken direkt unter dem aufgeklappten Bad. Ein unbearbeitetes Kriterium erscheint dort nicht. Die grafische Mac-Prüfung steht offen.

### Abnahme der Mehrfachbefunde und Rücknavigation

**31.12.2026.** Der Offline-Build für Android-APK, Test-APK und Mac-App war erfolgreich. Alle 22 JVM-Tests bestanden. Eine synthetische Altakte mit einem einzelnen Befund ließ sich lesen und mit einem zweiten Befund speichern. In beiden Android-Durchläufen waren das Speichern mehrerer Befunde, ihre Auswahl nach Prozessneustart und die Rückkehr aus der Prüfliste zum aufgeklappten Ort erfolgreich. Die grafische Mac-Prüfung steht offen.

### Abnahme der vollständigen Objektstruktur

**31.12.2026.** 21 JVM-Tests bestanden. Der Vorlagentest bestätigt alle 30 Bereichstypen, alle 15 Raumtypen und die bestehenden Standardpfade. Auf dem isolierten Android-Emulator bestanden beide Durchläufe. Der Workflow schließt und öffnet „Objektstruktur“, prüft das Verschwinden und Wiedererscheinen des Grundstücks und verwendet beide direkten Ortsaktionen. Android- und macOS-Pakete wurden gebaut. Die grafische Mac-Prüfung steht offen.

### Abnahme der direkten Erfassung

**31.12.2026.** Der Offline-Build von Android-APK, Test-APK und Mac-App war erfolgreich. Alle 21 JVM-Tests bestanden. Der neue Dateitest prüft direkt erfasste Antworten, Befunde, Haken und Fotoverweise in zwei getrennten Häusern sowie erhaltene Besichtigungsergebnisse.

**Android, API 34.** Beide Durchläufe des Workflowtests bestanden. Zwei Objekte wurden angelegt und getrennt bearbeitet. Der Test öffnete Prüfen und Bearbeiten über das Ortsmenü, verglich die Befundauswahl für Keller und Bad und bestätigte nach Prozessneustart den Kellerbefund sowie die Antwort im Bad. Ein künstliches PNG wurde direkt am Grundstück ausgewählt und nach Prozessneustart angezeigt. Nach dem Entknüpfen blieb das Original am Speicherort. Die grafische Mac-Prüfung bleibt offen.

### Abnahme der Objektansicht

**31.12.2026.** Der Offline-Build von Android-Debug-APK, Test-APK und Mac-Distributable war erfolgreich. Alle 17 JVM-Tests bestanden. Sie prüfen unter anderem die vollständige Abdeckung der Rundgangsfragen, verschachtelte und verschiebbare Orte, Zyklen, Fragezuordnung und das erneute Einlesen lokaler Fotoverweise.

- **Android, API 34.** Auf einem frischen Testemulator ein Objekt angelegt, Garten und Schuppen auf- und zugeklappt, mit „Nächster Ort“ und „Voriger Ort“ durch den Keller navigiert, Prüffragen und Befund erfasst und frühere Ergebnisse nach einem Prozessneustart im ursprünglichen Termin bearbeitet. Beide Durchläufe meldeten jeweils OK (1 test).
- **Android-Fotos.** Ein künstliches PNG über die Systemauswahl am Grundstück verknüpft und vor und nach Prozessneustart als Vorschau angezeigt. Beim Entknüpfen blieb das Original am Speicherort.
- **macOS.** Das Paket für Apple Silicon wurde gebaut. Die grafische Prüfung einschließlich Dateiauswahl und Prozessneustart im isolierten Mac-Konto steht offen.

### Abnahme der flexiblen Struktur

**31.12.2026.** Der Offline-Build für Android-Debug-APK, Test-APK und Mac-Distributable war erfolgreich. Alle 20 JVM-Tests bestanden. Die neuen Tests belegen das Entfernen und Wiederherstellen verschachtelter Orte, unveränderte Orts-IDs, erhaltene Antworten und Fotoverweise, Namenskonflikte und dauerhaft gespeicherte Entfernungen.

**Android, API 34.** Das zusätzliche Geschoss mit Schlafzimmer wurde über die Oberfläche angelegt und aus der Struktur entfernt. Der zweite Durchlauf stellte es nach Prozessneustart samt Schlafzimmer wieder her. Auch die früheren Rundgangsprüfungen liefen in beiden Durchläufen durch. Die grafische Mac-Prüfung bleibt offen.

### Abnahme der Hausstruktur

**Teilnachweise vom 30.12.2026.** Die Fälle beschreiben die vollständige Abnahme. Im aktuellen Lauf mit synthetischen Daten wurden folgende Teile geprüft.

- **HS-01 und HS-02.** Die frühere Prüfung der sechs abwählbaren Bereiche ist durch HS-07 ersetzt. Unveränderte Bestandsorte, gleichnamige Räume in zwei Wohnungen und die Ablehnung von Duplikaten sind in der JVM geprüft. Die vollständige Vorabbearbeitung über die Oberfläche bleibt offen.
- **HS-03 bis HS-05.** Android zeigt R71 in der Kellervorschau ohne Eintragseditor, startet am selben Ort und speichert „Muffiger Geruch“ mit Notiz. Im zweiten Termin folgen Raum „Nord“, „Prüfen“ und Bad → Küche → Bad. Die JVM belegt die Trennung zweier Bäder und weitere Einträge beim Typwechsel. Unter anderem fehlen noch die Badvorschau, die Bearbeitung vor Ort mit Abbruch und der reine Kommentar im Abschlusscheck.
- **HS-06.** Die JVM belegt stabile IDs, Pfade, Abschlusstyp, Haken und Kommentar nach Umbenennung sowie leere Prüfwerte im Folgetermin. Android zeigt den Kopf von Termin 2 und nach dem Prozessneustart die offene Kellerfrage mit früherer Notiz. Der vollständige Verlauf nach Umbenennung in der Oberfläche und alle grafischen Mac-Fälle stehen aus.
- **HS-07.** `:app:desktopTest` bestand mit 14 JVM-Tests. Der Lauf prüft alle vorbereiteten Themenbereiche, alle 15 Raumtypen, die Zuordnung aller R01–R120 zu Kataloggruppen und dass unbesichtigte Vorlagen keine offenen Rückfragen erzeugen. Android-Debug-APK, Android-Test-APK und Mac-Distributable wurden gebaut. Der Android-Ablauf ist in HS-08 geprüft. Die grafische Mac-Prüfung steht aus.
- **HS-08.** JVM-Prüfung bestätigt, dass ein früheres R-Ergebnis während eines späteren Termins geändert werden kann, der neue Eintrag im aktuellen Termin erhalten bleibt und die Historie nach Besuchsnummer sortiert erscheint. Der Android-Test bestand beide Prozessdurchläufe. Er zeigt Ergebnisse aus Termin 1 nach dem Neustart in Termin 2, ändert sie und speichert zusätzlich einen eigenen Eintrag für Termin 2. Die grafische Mac-Prüfung steht aus.
- **UI-01 / E-060.** Der Android-Test öffnet Keller und Bad über den Hausbaum, scrollt bis zum Keller, erfasst einen Befund und prüft nach dem Prozessneustart die nach Orten gruppierte Hausakte. Beide Durchläufe melden `OK (1 test)`. Desktop und Android kompilieren; die grafische Mac-Prüfung bleibt offen.

| Fall | Durchführung und erwartetes Ergebnis |
|---|---|
| HS-01 | A nur mit Kürzel speichern. Alle 24 Themenbereiche und 15 Raumtypen mit eindeutigen IDs sind vorhanden. Neue vorbereitete Orte erzeugen keine offenen Rückfragen. Neustart erhält Struktur und IDs. Eine ältere JSON-Akte mit eigenen Orten bleibt unverändert. |
| HS-02 | Ohne Termin „Wohnung“ in „Wohnung EG“ umbenennen, „Wohnung OG“ ergänzen und in beiden „Nord“ als Bad anlegen. Doppelte Namen nur innerhalb desselben Bereichs ablehnen. Abbrechen und Neustart prüfen. Zwei getrennte Pfade, weiterhin kein Termin. |
| HS-03 | EG / Nord über „Prüfen“ öffnen. Sofort sieben Badfragen ab R61 als Vorschau, keine Eingabe oder neue Besichtigung durch bloßes Öffnen. Explizit starten, am selben Ort in Termin 1 antworten, kommentieren und abhaken. OG / Nord bleibt leer. |
| HS-04 | Im selben Rundgang Bereich und Raum ergänzen, Bezeichnungen und Typ ändern. Bad → Küche zeigt direkt sieben Fragen ab R57. R61 bleibt als zusätzlicher Eintrag erhalten. „Alle 120“, Raum ohne Typ, Wohnung und Keller prüfen. Kein zweiter Termin, kein Verlust gespeicherter Werte. |
| HS-05 | Im Keller ohne vorherigen Haken „Prüfen“ → „Befund und Notiz“ → „Muffiger Geruch“ speichern, erneut bearbeiten und abbrechen. Genau eine Wasserfrage. Ein reiner Listenkommentar ersetzt im Abschlusscheck keinen Ortsbefund. |
| HS-06 | Abschließen, zwischen den Terminen umbenennen und ergänzen, neu öffnen und Folgetermin starten. Historischer Pfad, Abschlusstyp, Texte, Haken und Befunde aus Termin 1 bleiben lesbar. Neue Orte erscheinen nur im aktuellen Bestand. Offene Rückfragen folgen der Orts-ID. Termin 2 beginnt mit leeren Prüfwerten. |
| HS-07 | Für ein neues Haus prüfen, dass jedes R01–R120 in mindestens einer angelegten Bereichsgruppe erscheint und alle 15 Raumtypen angelegt sind. Einen Termin ohne Befunde abschließen. Vorbereitete, nicht ausdrücklich prüfpflichtige Orte dürfen keine offenen „Beim nächsten Termin prüfen“-Aufgaben erzeugen. |
| HS-08 | R61 an einem Ort in Termin 1 beantworten und abhaken. Termin 2 starten und denselben Ort öffnen. Antwort und Kommentar aus Termin 1 sind beim Kriterium sichtbar und bearbeitbar. Eine neue Antwort in Termin 2 bleibt als eigener Stand erhalten. Änderungen an Termin 1 bleiben diesem Termin zugeordnet. |
| UI-01 | Im Hausbaum Bereich und Raum öffnen. Eine lange Liste bis zu einem weiter unten liegenden Ort scrollen. Nach einem Besichtigungstermin die Hausakte öffnen: Befund, Notiz, Haken, Antwort und Kommentar stehen beim zugehörigen Bereich oder Raum, jeweils mit Termin und Datum. Prüfkriterien öffnen und frühere Ergebnisse bearbeiten. Android-Prozessneustart wiederholen. |

**Android-Nachweis für R61 und Hausbaum am 30.12.2026 erbracht.** Der [WorkflowTest](../androidApp/src/androidTest/kotlin/de/hauskauf/WorkflowTest.kt) öffnet Orte im Baum, speichert Antwort und Kommentar am selben Ort in Termin 1 und bestätigt den Bereichsbefund in der Hausakte. Nach Prozessneustart in Termin 2 zeigt er beide alten Felder an, bearbeitet den früheren Eintrag und speichert zusätzlich eine Antwort im aktuellen Termin. Beide Durchläufe bestanden.

### Speicherabnahme

**Nachweise vom 30.12.2026 für den JSON-Prototyp 0.1.** Der [Offline-Build](Start.md#erster-build-und-offline-betrieb) für Mac-Bundle, Android-Debug-APK und Test-APK gelang. 9 Modelltests und 5 Dateitests auf der JVM bestanden. Auf einem eigenen Android-Emulator mit API 34 bestand der [Oberflächentest](Start.md#android-test-mit-prozessneustart) zweimal mit Prozessstopp dazwischen. Die JVM-Tests liefen auf dem Mac ohne grafischen App-Start. Nur synthetische Daten verwenden, auch für alle offenen Teilfälle.

Die lokalen Nachweise liegen in `build/structure-final-gradle.log`, `app/build/test-results/desktopTest/` und `build/structure-android-test.log`. Den korrigierten Android-Lauf mit getrennter Feldprüfung dokumentiert `build/android-fields-test.log`. Die früheren Protokolle `build/plain-final-gradle.log`, `build/plain-desktop-rerun.log` und `build/plain-android-test.log` betreffen die erste JSON-Fassung mit 7 Modell- und 5 Dateitests. Die Logdateien entstehen durch separate Aufzeichnung der Ausgaben. In einer frischen Arbeitskopie gelten die [Befehle und erwarteten Ergebnisse](Start.md#neu-bauen-und-testen).

| Fall | Abnahmekriterium auf Mac und Android | Nachweis und verbleibende Prüfung |
|---|---|---|
| S-01 | Vorab Quellcode, Testpfade und Buildkonfiguration auf verbliebene Zugriffe für die Hausakte prüfen. Neue Pakete ohne Schlüsselbundbibliothek bauen. Start, Speichern und Wiederöffnen ohne Schlüsselzugriff, Passwortdialog oder Import. Keine Schlüsselverwaltung zur Kontrolle aufrufen. | Quellen und Buildpfade geprüft. Native Anbindung entfernt, beide Pakete gebaut. Android startet und öffnet erneut. Grafischer Mac-Start offen. |
| S-02 | Offline zwei Räume, zwei Termine, Umlaute, Kommentare, Haken und Rückfrage speichern. Die neue Datei im App-Verzeichnis lässt sich unmittelbar als UTF-8-JSON lesen. Nach Prozessneustart sind alle Werte und Zuordnungen erhalten. | JVM liest die JSON-Datei direkt und vergleicht das vollständige Modell mit zwei Räumen und zwei Terminen. Android bestätigt nach Prozessneustart den Ablauf mit einem Raum und leerem Haken. Vollständiger Vergleich nach Prozessneustart auf beiden Plattformen offen. |
| S-03 | Nur harmlose Platzhalter mit den alten Dateinamen im Testprofil anlegen. Mit und ohne vorhandene `journal.json` starten. Neue Akte bearbeiten und Haus löschen. Platzhalter bleiben bytegleich. Die App greift höchstens auf die Existenz alter Aktendateien zu. | JVM bestätigt bytegleiche Platzhalter für beide alten Aktendateien nach Schreiben und Lesen. Start mit beiden Ausgangslagen, Bearbeiten und Löschen im selben Test mit Platzhaltern auf beiden Plattformen offen. |
| S-04 | Ungültiges oder nicht lesbares JSON und unterbrochenes Schreiben prüfen. Fehler erkennbar, keine stille Rücksetzung, keine Erfolgsmeldung, zuvor vorhandene Datei unverändert. Nach behobenem Schreibfehler bleibt der letzte gültige Stand nutzbar. | JVM prüft ungültiges JSON, ein Verzeichnis am Dateipfad und einen simulierten Fehler von `JournalStore.write`. Unterbrechung vor dem Ersetzen einer gültigen Datei, Zugriffsfehler und erfolgreicher Wiederanlauf offen. |
| S-05 | Keine Ablage in einem öffentlichen Ordner, keine Übertragung, keine Aktentexte in Protokollen. Betriebssystemschutz und bestehende App-Verzeichnisse bleiben erhalten. Android-Prozessneustart und grafischen Mac-Neustart mit der neuen Version dokumentieren. | Lokale Ablage im Code und Android-Datei im privaten Verzeichnis bestätigt. Android-Prozessneustart bestanden. Grafischer Mac-Neustart und vollständige Laufzeitprüfung von Protokollen und Übertragungen offen. |

### Bisheriger Nachweis für Raumtypen

**Aktueller Stand.** Beide Android-Durchläufe von RT-09 einschließlich der [getrennten Prüfung von Antwort und Kommentar](#abnahme-der-hausstruktur) nach Prozessneustart bestanden. Der grafische Mac-Test RT-10 steht noch aus.

**Statischer Nachweis für RT-01 vom 30.12.2026.** Die beiden Markdown-Listen stimmen bei allen 216 Einträgen nach ID, Gruppe und Fragetext mit `app/build/generated/hauskauf/de/hauskauf/Catalog.kt` überein. Die [Zuordnungstabelle](#zuordnung-der-fragen) entspricht allen 15 geordneten Listen in `app/src/commonMain/kotlin/de/hauskauf/Rooms.kt`. Die 107 Zuordnungen verwenden 65 verschiedene Fragen. Alle 20 Ergänzungen von R101 bis R120 erscheinen in mindestens einem Typ. Die übrigen 55 Rundgangsfragen bleiben über die Gesamtliste erreichbar. Das Verhalten der Oberfläche ist separat zu prüfen.

**Testaufbau.** Nur im Hauptprojekt arbeiten. Für Android ein eigenes Emulatorprofil, für die grafische Mac-App ein isoliertes Testkonto und für JVM-Dateitests ein temporäres Verzeichnis mit eigener JSON-Datei verwenden. Vor dem App-Start sicherstellen, dass der Speicher auf das Testprofil zeigt. Kein Zugriff auf persönliche Hausakten. Fiktive Häuser A und B anlegen. Unter A zwei Wohnungen mit je einem Raum „Nord“ und einen Keller direkt am Haus erfassen. Beide Räume zunächst als Bad führen. Die [Bedienung](Start.md#raumtyp-und-prüfliste) und die [Sollzuordnung](#zuordnung-der-fragen) gelten für beide Oberflächen.

| Fall | Durchführung | Erwartetes Ergebnis | Stand der JSON-Version vom 30.12.2026 |
|---|---|---|---|
| RT-01 | Alle 15 Typen automatisiert gegen den erzeugten Katalog prüfen. Den gesamten Katalog mit den beiden Markdown-Listen abgleichen. | Pro Typ genau die IDs der Tabelle in derselben Reihenfolge, jede einmal und auflösbar. 60 I-, 120 R- und je 12 MV-, MW- und MN-Fragen. Die 20 neuen R-IDs sind mindestens einem Typ zugeordnet. | Statischer Abgleich am 30.12.2026 bestanden. Dauerhafter automatisierter Test der Typzuordnung offen |
| RT-02 | „Nord“ als Bad anlegen. Einen anderen Raum ohne Typ anlegen und später als Wohnzimmer führen. Auch einem Raum namens „Bad“ den Typ Küche geben. | Automatisch sieben Badfragen ab R61. Ohne Typ alle 120. Wohnzimmer beginnt mit R101 und hat zehn Fragen. In der Küche sieben ab R57, unabhängig vom Namen. Die Einstiegsfrage unter „Prüfen“ passt zum Typ. | Bad und Küche auf Android und JVM geprüft. Wohnzimmer und abweichender Name offen |
| RT-03 | In beiden Räumen „Nord“ R61 mit verschiedenen Antworten, Kommentaren und Haken speichern. In Haus B denselben Namen und Punkt verwenden. Keller direkt prüfen. | Getrennte Werte je Haus, Termin und Orts-ID. Beide Bäder haben denselben Vorschlag, beide Pfade bleiben unterscheidbar. Der Keller braucht weder Wohnung noch Raumtyp. | JVM bestätigt getrennte Texte in zwei Bädern namens „Nord“. Gleicher Punkt in Haus B noch offen |
| RT-04 | R61 zunächst nur mit „Später prüfen“ kommentieren. „Fenster zum Hof“ als Antwort ergänzen. Ein Feld ändern, Änderung abbrechen, Haken setzen und wieder lösen. Dann Texte einzeln leeren. | Kein automatischer Haken. Das andere Feld bleibt jeweils unverändert. Abbruch speichert nichts. Ein leerer Text entfernt keinen Haken. Ohne Text und Haken verschwindet nur dieser Eintrag aus der Verlaufszählung. | JVM und Android bestätigen getrennte Felder und leeren Haken, auf Android auch nach Prozessneustart. Abbruch einer Änderung, Setzen und Lösen des Hakens sowie einzelnes Leeren noch offen |
| RT-05 | R58 beantworten, R61 nur kommentieren und R63 nur abhaken. Bad → Küche → Ohne Typ → Bad wechseln. Unter „Alle 120“ sowie nach Kennung und Kommentar suchen. | R58 bleibt gemeinsam sichtbar. R61 und R63 bleiben in der Küche unter „Weitere Fragen mit Einträgen“ bearbeitbar. Die Küchenliste hat weiterhin sieben Vorschläge. Jeder gespeicherte Punkt erscheint genau einmal, der Zähler reagiert nur auf Haken der Auswahl. | JVM bestätigt zusätzliche Einträge R61 und R63 sowie „Ohne Typ“. Android bestätigt den Wechsel zurück zu Bad. R58, Suche und Zählung offen |
| RT-06 | Für alle 216 IDs die Texte und Haken im zulässigen Kontext schreiben und wieder lesen. In der Oberfläche I01, MV02, MW03 und MN01 je einmal unter „Gesamtes Haus“ und „Für diesen Ort“ unterschiedlich ausfüllen. | Beide Stände bleiben getrennt. R-Punkte ohne Ort und laufenden Termin sind nur lesbar. Ein Wechsel der Liste zeigt den tatsächlich aktiven Bezug. „Gefragt“ klärt keine Rückfrage. | Offen |
| RT-07 | Nur Kommentar ohne Ortsbefund speichern. Abschlusscheck öffnen, zurückgehen, Befund und Rückfrage ergänzen. Abschließen. Am selben Tag erneut starten, Typ ändern und denselben Punkt neu beantworten. | Der Kommentar ersetzt keinen Befund. Frühere Haken, reine Kommentare, alter Abschlusstyp und Notiz sind in der Akte lesbar. Der neue Termin beginnt mit leeren Prüfwerten. Offene Rückfragen bleiben erhalten. | JVM bestätigt getrennte Termintexte, leere neue Prüfwerte und Abschlusstyp. Gesamter Ablauf in der Oberfläche offen |
| RT-08 | Eine synthetische JSON-Akte ohne `roomType`, `texts` und `roomTypes` laden. Sie enthält einen alten Termin, Orts- und Haushaken, Befunde und beantwortete Rückfragen. Einen Typ und Kommentar ergänzen, speichern und erneut öffnen. | Vorhandene IDs, Haken, Notizen und Rückfragen bleiben identisch. Der alte Termin erhält rückwirkend keinen Typ. Der neue Eintrag ist lesbar. | Älteres JSON mit Haken und Befund auf JVM erfolgreich ergänzt und neu gelesen. Kombinierter Fall mit beantworteter Rückfrage offen |
| RT-09 | [Android-Test in zwei Durchläufen](Start.md#android-test-mit-prozessneustart) auf demselben Testemulator ausführen. Dazwischen den App-Prozess beenden. | Zweimal `OK (1 test)` für denselben Testnamen. Nach Neustart Termin 2, Kellerbefund aus Termin 1, Raumtyp Bad, R61 mit getrennt geprüfter Antwort und persönlichem Kommentar sowie leerem Haken vorfinden. | Beide Durchläufe am 30.12.2026 bestanden, siehe `build/android-fields-test.log` |
| RT-10 | Mac-Bundle im isolierten Profil öffnen, RT-03 bis RT-07 mit Umlauten und mehrzeiligem Kommentar durchführen. Vollständig beenden und wieder öffnen. | Alle Texte, Haken und früheren Raumtypen stimmen nach Neustart mit der lokalen JSON-Datei überein. | Grafischer Ablauf offen, siehe S-02 und S-05 |
| RT-11 | S-03 und S-04 mit geänderter Typwahl und bearbeitetem Kommentar durchführen. | Fehler sichtbar, keine stille Rücksetzung. Die separate frühere Akte bleibt erhalten. | Kombination von Typwechsel und Speicherfehler offen |
| RT-12 | Mit kleiner Android-Anzeige, eingeblendeter Tastatur, großer Schrift und schmalem Mac-Fenster den längsten Raumtyp wählen. In einer langen Liste tief liegenden Punkt bearbeiten. | Typmenü, Pfad, „Alle 120“, „Ort wechseln“, beide Felder, Speichern und Abbrechen sind erreichbar. Der Haken lässt sich getrennt vom Bearbeiten bedienen. Kein versehentlicher Ortswechsel. | Offen |

**Abschluss der Übergabe.** Zu jedem Fall Datum, Build, Plattform, Ergebnis und Fundstelle des Nachweises vermerken. Neue Testergebnisse ergänzen, frühere Befunde erhalten. Offene Punkte und Abweichungen ausdrücklich benennen. Eine erfolgreiche Kompilierung belegt nur den Bau. Für die Funktionsabnahme müssen die zugehörigen Bedien- und Neustartfälle bestehen.

### Offene technische Punkte

Für die noch offenen Teile von [HS-01 bis HS-06](#abnahme-der-hausstruktur) den neuen Bedienweg verwenden. Die [Abnahme der Version 1](#reihenfolge-und-abnahme) bleibt umfassender.

1. **Datenintegrität und Neustart nachweisen.** Zuerst S-03 und S-04 mit vorhandener gültiger Akte und Platzhaltern abschließen. Wenn `File.exists()` den Wert `false` liefert, beginnt die App mit einer leeren Akte. Prüfen, ob ein unzugänglicher Pfad mit einer fehlenden Datei verwechselt werden kann. Anschließend die fehlenden Nachweise zu S-01, S-02 und S-05 einschließlich [grafischem Mac-Neustart](Start.md#mac-test-mit-prozessneustart) erbringen. Keine Schlüsselzugriffe.
2. **Raumlisten vollständig prüfen.** Für RT-01 alle 15 Zuordnungen dauerhaft automatisiert abgleichen. RT-06 über alle 216 Kennungen, die offenen Teilfälle von RT-02 bis RT-08 sowie RT-10 bis RT-12 abschließen. Die Fehlerfälle mit Typwechsel und Kommentar kombinieren.
3. **Frühere Angaben lesbar halten.** Der Verlauf verwendet den aktuellen Fragetext. Vor inhaltlichen Umdeutungen oder dem Entfernen von IDs historische Texte und eine kompatible Übernahme der JSON-Verweise vorsehen. Korrekturen von Befunden innerhalb eines Termins nachvollziehbar erhalten.
4. **Rundgang fortsetzen und Aufgaben verknüpfen.** Die App merkt sich Ort, Suchfilter und Wahl zwischen Haus und Ort noch nicht dauerhaft. Listen und „Fragen“ führen getrennte Einträge. Wiedervorlagen und Belege so ergänzen, dass frühere Texte, offene Aufgaben und deren Herkunft erhalten bleiben.

## Technischer Vorschlag

Android hat Vorrang. Der Mac nutzt dieselbe Fachlogik und Compose-Oberfläche über die JVM. Für iOS später eine eigene Startansicht und Speicheranbindung ergänzen. Systemgalerie, lokale JSON-Speicherung und Exporte je Zielplattform separat erproben. Kein Backend für Version 1.

Die Oberfläche greift über lokale Schnittstellen auf Objekte und Medien zu. Regeln und Kostenberechnung bleiben unabhängig von der Oberfläche testbar. Alle Tipps, Checklisten, Erklärungen und Bildhinweise versioniert mit der App ausliefern. Version 1 enthält keine KI. Bestehende Antworten behalten ihre ursprüngliche Regelversion. Keine Portal-, Karten-, Kontakt- oder Kalenderabfragen. Externe Quellen dienen ausschließlich der Redaktion.

## Datenmodell

Stabile IDs, lokale Zeitangaben mit Datum und nachvollziehbare Änderungsstände verwenden. Leere Werte als unbekannt behandeln. Eine Herkunft besteht aus Art (Beobachtung, Aussage, Schätzung, Nachweis), Datum, ggf. Rolle und knapper Fundstelle. Mehrere Angaben zum selben Sachverhalt dürfen voneinander abweichen.

| Datensatz | Wesentliche Felder und Beziehungen |
|---|---|
| Suchprofil | Hausübergreifende Sammlung mit Versionsstand und Budgetversion. Suchgebiet wahlweise Suchort und Umkreis in km oder freie Gebietsbeschreibung. Auch leer nutzbar |
| Kriterium | Stabile ID und Revision, Profil, Vorlage oder eigener Text, Kategorie, Muss/Wunsch, Ziel als Ja/Nein, Auswahl, Text, Minimum, Maximum oder Spanne mit Einheit, gewünschter Beleg, Phase, optional Bereich und Prüfpunkt, aktiv/archiviert |
| Budget | Eigenkapital, monatlich tragbare Gesamtbelastung, angenommener Sollzins in Prozent pro Jahr, Gesamtbudget vor Reserve, Reserve, Stand. Finanzierungsannahmen von bestätigten Angeboten trennen |
| Haus | ID und Kürzel, optional Ort, Typ, Grundstücks- und Wohnfläche, Preis in Cent, Zimmer, Baujahr, Heizung, Energiekennwert mit Einheit, Ausweisart und Stand, Nutzung, Verfügbarkeit, Bearbeitungsphase |
| Hausangabe | Haus-ID, Feld, Wert, Einheit, Herkunft, ggf. Termin oder Unterlage. Korrektur verweist auf Vorgänger. Aktuellen Wert ausdrücklich wählen |
| Inseratsprüfung | Haus-ID, I-Punkt samt Version, Bearbeitungsstand, Angabe vorhanden/fehlt/widersprüchlich/entfällt, Herkunft, Bezug zu Hausangaben, Kriterien und Aufgaben, Datum. Lokale Terminentscheidung mit Grund und Wiedervorlage unabhängig vom späteren Kaufentscheid |
| Abgleich | Haus-ID und Kriteriumsrevision, Ist-Angabe oder persönliche Bewertung, Quellenverweise, offen/erfüllt/verfehlt, Begründung, Bestätigungsstand und Datum. Historie getrennt je Haus |
| Termin | Haus-ID, eigene Termin-ID, Zeitpunkt optional, Zweck, geplant/laufend/beendet, letzte Position, Abschlussstand mit Ortspfaden und Raumtypen je Orts-ID, Notiz. Beliebig viele pro Haus, auch nachträglich und am selben Tag |
| Bereich | Haus-ID, stabile Orts-ID, Name und Typ (allgemeiner Bereich oder Wohnung). Direkt unter dem Haus. Mehrere Wohnungen und gemeinsame Bereiche nebeneinander |
| Raum | Stabile Orts-ID, freier Name, optionaler Raumtyp mit stabiler Kennung, Verweis auf genau einen Bereich desselben Hauses. Gleicher Raumname in verschiedenen Bereichen zulässig. Raumtyp je abgeschlossenem Termin erhalten |
| Listeneintrag | Haus-ID und Punkt-ID, beim Ortsbezug zusätzlich Termin-ID und Orts-ID. Haken, Antwort und persönlicher Kommentar unabhängig. Für Version 1 auch Regelversion und Herkunft festhalten |
| Prüfpunkt | Punkt-ID, Regelversion, Phase, passende Bereiche und Bedingungen, Frage, Erklärung, Sicherheit, Kurzmerker, optional Fotohinweis und Folgeaktion |
| Rundgangsfortschritt | Termin-ID, Orts-ID und R-Punkt samt Version, angezeigt/bearbeitet/übersprungen, Antwortverweis, Wiedervorlage. Bei bestätigtem Wegfall den Grund erhalten |
| Beobachtung | Termin-ID, Orts-ID, Prüfpunkt samt Version, Zeitpunkt, Status, Notiz, ggf. Messwert mit Einheit oder Rohskala, Gerät, Baustoff, Vergleichsstelle und Herkunft. Mehrere Einträge möglich |
| Unterlage | Haus-ID, Art, Umfang, Rolle, fehlt/angefragt/zugesagt/eingesehen/geklärt, Datum, offene Abweichung, Bezug zu Aufgabe und Kriterium. Nur Vermerk, keine Datei |
| Aufgabe | Haus-ID, Art, stabiler Anlass, verknüpfte Ursprungseinträge, ggf. Orts-ID, Punkt und Kriterium, Frage, Rolle, Fälligkeit oder nächster passender Termin, Status (offen, zu prüfen, erledigt), Verlauf aus Antworten, Belegen und Prüfentscheidungen mit Datum |
| Maklerfrage | Haus-ID, Vorlagen-ID und Version, Phase, Bezug zu Prüfpunkten, ggf. Termin, Orts-ID und Stelle, gefragt am, zugehörige Aufgaben-IDs. Antworten, Nachweise, zugesagte Frist und eigene Wiedervorlage über die Aufgabe halten |
| Galerieziel | Pro Haus ein eigener neutraler Name mit eindeutiger Kennung, iOS-Album-ID oder Android-Speichermedium und relativer Ordner, Einrichtungsstand. Unabhängig vom änderbaren Hauskürzel |
| Fotoverweis | ID, **Haus-ID erforderlich**, lokale Medienreferenz (iOS-Asset-ID oder Android-Content-URI), Herkunft Kamera/Systemauswahl, Erlaubnisvermerk, ggf. Termin-ID, Orts-ID, Prüfpunkt und Beobachtungs-ID. Verfügbarkeit bei Nutzung neu prüfen. Keine Bilddaten, keine dauerhaften Miniaturen |
| Kostenposition | Haus-ID, Art, einmalig/monatlich/jährlich, Betrag, Spanne oder unbekannt, ggf. Prozentsatz und Bezugsgröße, Quelle, Stand, Zeitraum, Szenario, ggf. Aufgabenbezug |
| Finanzierung | Haus-ID, Status, Stand, angebotener Sollzins, Angebotsrate, Zinsbindung, Tilgung, Restschuld, offene Bedingungen. Rate nur einmal in die Monatsrechnung übernehmen |
| Entscheidung | Haus-ID, Datum, persönliche Wahl (offen/ja/nein), Gründe, Bedingungen, Verweise auf Profil-, Budget-, Kosten- und Prüfstand einschließlich offener Punkte. Neue Entscheidung ergänzt die Historie |

### Hausstruktur

- [Hausstruktur vorbereiten und anpassen](#haus-vorbereiten-und-direkt-prüfen) ist unabhängig vom Termin möglich. Beliebig viele Bereiche je Haus und optional beliebig viele Räume je Bereich. Sowohl Bereiche als auch Räume sind eigenständige Prüfziele. Es gibt keine Pflichtwohnung und keine Unterräume von Räumen.
- Im Prototyp repräsentiert `Place` beide Ebenen. `AREA` und `UNIT` haben keine übergeordnete Orts-ID. `ROOM` verweist auf einen der beiden Typen. Identität über Haus-ID und Orts-ID sichern. Namen dienen der Anzeige und sind nur unter demselben Elternobjekt eindeutig.
- Für Prüflisten, Beobachtungen und Aufgaben konsequent den ausgewählten Ort verwenden. „Wohnung OG / Bad“ und „Wohnung EG / Bad“ bleiben über alle Termine getrennt. Bei R66–R70 je Wohnung einen eigenen Stand führen. Die geplante Fotozuordnung erlaubt auch einen Bereich ohne Raum. Beim Export die Hierarchie und alle betroffenen IDs mitgeben.

### Profil und Vergleich

- Bereits vor der Suche einmal Finanzrahmen, Gebiet und Profil lokal speichern. Umkreis als nicht negative Kilometerangabe zum Suchort, alternativ Freitext. Keine automatische Entfernungsermittlung. Nutzer suchen außerhalb der App selbst auf Portalen und legen interessante Kandidaten einzeln von Hand an. I01 übernimmt das Ziel und fragt die tatsächliche Lage ab.
- Nur aktiv ausgewählte Kriterien zählen. Fehlender Abgleich bedeutet „offen“. Beim Anlegen eines Hauses sind alle aktiven Kriterien verfügbar. Keine Antworten, Fotos oder Aufgaben anderer Häuser übernehmen.
- Bei vergleichbaren Zahlen und Einheiten eine Passung vorschlagen, inklusive Gleichheit an der Grenze. Freitext manuell bewerten. Erst nach Bestätigung werten. Unvereinbare Einheiten, widersprüchliche Angaben oder fehlende geforderte Nachweise halten den Punkt offen. Die Ursache anzeigen.
- Bei geändertem Ziel, Belegbedarf oder widersprechendem neuen Ist-Wert betroffene Abgleiche erneut öffnen. Reine Änderung von Muss zu Wunsch oder umgekehrt verschiebt die bestätigte Bewertung. Archivieren entfernt das Kriterium aus dem aktiven Vergleich. Zugehörige offene Aufgaben zur Überprüfung markieren. Kein stilles Löschen.
- Im Vergleich je Haus dieselbe aktuelle Profil- und Budgetversion verwenden. Je Priorität alle drei Zustände zählen. Verfehlte Muss-Punkte, offene Fragen, unzugängliche Stellen und fehlende Kosten im Vergleich und beiden Exportformaten sichtbar halten. Frühere Entscheidungen mit damaligen Ständen anzeigen und spätere Änderungen kennzeichnen.

### Abarbeitbare Listen

- [Inseratsprüfung](Pruefkatalog.md#inseratsprüfung) mit I01–I60 vor der Terminentscheidung, [Rundgang](Pruefkatalog.md#beim-rundgang) mit R01–R120 bei jedem Termin. [Raumtyp und Ort](#raumtypen-und-prüfpunkte) bestimmen die Vorschläge. Neben der geführten Ansicht alle Punkte nach Thema oder Bereich aufklappbar anbieten. Nach „Noch offen“, „Muss“ und „Wiedervorlage“ filtern. Haken einzeln setzen und korrigieren. Zuletzt bearbeitete Stelle wieder öffnen.
- Fortschritt je Gruppe und insgesamt als „bearbeitet von relevant“ zählen. Bestätigtes „entfällt“ aus dem Nenner nehmen. „Später“ und „ungeprüft“ zählen nicht als bearbeitet. Fehlende Inseratsangaben, Widersprüche, Auffälligkeiten und fehlender Zugang zählen als erfasste Antworten, bleiben aber in der separaten Zahl „noch zu klären“. Nie 100 % bearbeitet als Kaufreife ausgeben.
- Für jedes Haus vor dem ersten Termin eine eigene Prüfung führen. I39 und R86 können auf dieselbe Elektrofrage verweisen. Die Zuordnung läuft über den gemeinsamen fachlichen Anlass. Die ursprüngliche Aussage bleibt neben der späteren Beobachtung erhalten. „Erst Rückfragen“ ordnet offene Punkte der Anbieterrolle zu. „Termin anfragen“ öffnet die Planung, „zurückstellen“ die Wiedervorlage, „aussortieren“ nimmt das Haus aus „Heute“. Keine Nachrichten versenden.
- Beim Rundgang die 120 Vorlagen je nach vorhandenen Bereichen aktivieren. Mehrere Zimmer erzeugen separate Antworten je Raum. Eigene Fragen ergänzen den Umfang. R87 und R88 verknüpfen die Fotohinweise für Stromzähler und Zählerschrank.

### Maklerfragen

Die [Makler-Checkliste](Makler-Checkliste.md) enthält je zwölf Formulierungen vor, während und nach der Besichtigung. Sie ist eine weitere Ansicht der Rückfragen. Die Vorlagen erscheinen bei passenden offenen Kriterien, Inseratsangaben oder Beobachtungen und können einzeln ausgewählt werden. Das Öffnen der Liste legt keine Aufgaben an.

- Bei „gefragt“ Gesprächsdatum und ggf. Termin ergänzen. Den Stand „gefragt“ getrennt von „geklärt“ ausweisen. Antworten als Aussagen mit Rolle und Datum im Verlauf ergänzen. Zugesagte Frist und selbst gewählten Erinnerungstermin getrennt speichern. Ungeklärte Zusagen und fehlende Belege in Abschlusscheck, „Heute“, Folgetermin und Exporten aus derselben Aufgabe lesen.
- Die Zuordnung verwendet je Haus den konkreten Klärungsgegenstand mit Raum, Stelle oder Unterlage. Verschiedene Formulierungen, Rollen, Vorlagen-IDs und Termine erzeugen für denselben Gegenstand keine weiteren Aufgaben. MV09 und MN08 betreffen denselben Kellerzugang, MW03 und MN01 denselben Elektroprüfbericht. Vorhandene Fristen anzeigen und bei Änderungen den alten Stand erhalten.
- Verweise in Klammern beschreiben den Kontext. Verschiedene Fragen zum gleichen Raum oder Dokument getrennt halten, etwa Grundriss anfordern und eine Wandabweichung klären. Bei mehreren zugesagten Berichten in MN02 jeden Bericht einzeln zuordnen. Ist der Bezug unklar, bestehende Aufgabe auswählen oder neuen Anlass bestätigen. Keine automatische Zusammenführung nach ähnlichem Wortlaut.

### Erinnerungen und Terminverlauf

1. **Vorbereitung.** Grundfragen plus passende Kriterien und objektabhängige Karten wählen. Unbekannter Kellerstatus erzeugt zunächst die Frage nach dem Keller. Erst bei bestätigtem Vorhandensein die Details anbieten. Bestätigtes „entfällt“ gilt für den Bereich, nie als erfülltes Profilziel. Korrektur reaktiviert passende Fragen.
2. **Nächste Schritte.** In „Heute“ und auf der Hauskarte maximal drei Aufgaben zeigen. Zuerst überfällige und heute fällige, dann offene Muss-Fragen und Fachklärungen, danach übrige passende Aufgaben. Innerhalb einer Gruppe nach Fälligkeit und stabiler ID sortieren. Aufgeschobene bis zur Wiedervorlage unter „Alle“ führen. Sicherheitswarnungen und verfehlte Muss-Punkte nicht in dieses Limit einrechnen.
3. **Start und Wiederaufnahme.** Neuer Termin lädt die offenen Punkte des Hauses aus allen Terminen nach Raum, mit letztem Stand und Ursprung. Auch nie besuchte Bereiche und fehlende Zugänge einbeziehen. Fortsetzen verwendet dieselbe Termin-ID und Position. Ein neuer Termin übernimmt keine alten Beobachtungen als aktuelle Antworten.
4. **Bei jedem Bereich.** Beim Eintritt aktuell relevante Muss-Fragen, frühere Lücken und einen festen Merker aus dem [Rundgang](Pruefkatalog.md#beim-rundgang) aktiv nacheinander anbieten. Eine Karte zugleich, weitere auf Abruf. Beim Verlassen einmal an Übersehenes erinnern. Je Termin, Raum und Karte den Bearbeitungsstand speichern. Innerhalb des Termins nur neue oder bewusst wieder aufgerufene Hinweise erneut zeigen. Beim nächsten Termin die kurzen Merker wieder anbieten.
5. **Reaktion.** „Unauffällig“ gilt für den sichtbaren Ausschnitt. „Auffällig“ öffnet eine passende Rückfrage. „Nicht zugänglich“ erzeugt die konkrete Zugangsaufgabe. „Ungeprüft“ oder „Später“ behält die Lücke. Datum oder nächster passender Termin wählbar, ohne Auswahl nächster passender Termin. Für nie betretene Bereiche eine gebündelte Wiedervorlage statt einer Aufgabe je Detailfrage.
6. **Abschluss.** Vor jedem Beenden die [drei Abschlusskarten](Pruefkatalog.md#vor-dem-gehen) auch für nicht betretene Bereiche zeigen. Rücksprung, einzelne oder gesamte Wiedervorlage ermöglichen. Beim Überspringen offene Punkte sichern. Nach einem Abbruch ohne Abschluss beim Fortsetzen wieder anbieten. Keine Sperre zum Verlassen der App.
7. **Nachverfolgung.** Der Schlüssel pro offener Aufgabe besteht aus Haus, Anlassart, fachlichem Bezug (z. B. Raum und Punkt oder Unterlage) und stabiler Kennung des Klärungsgegenstands. Wortlaut und Termin-ID gehören zur Herkunft. Wiederholtes Speichern oder ein erneut verschlossener Raum ergänzt dieselbe Aufgabe. Neue Antwort oder Zusage setzt „zu prüfen“. Erst bewusste Klärung mit Datum setzt „erledigt“. Bei Korrektur bisherigen Verlauf behalten, offene Folgen erneut prüfen und bei neuem Widerspruch wieder öffnen. Ein neuer Zugang erledigt nur die Zugangsfrage.
8. **Entscheidung.** Je Haus mit „Offen“ starten. Ausschließlich durch persönliche Auswahl „Ja, passt zu mir“ oder „Nein, passt nicht zu mir“ setzen. Änderungen und bewusstes Zurücksetzen auf „Offen“ mit Datum im Verlauf festhalten. Bearbeitungsstand, Wiedervorlagen, Kriterien und Kosten setzen keine Entscheidung. In Haus, Vergleich, PDF und ZIP Entscheidung und verbliebene Lücken zeigen. Keine automatische Zusage, Kontaktaufnahme oder Rangfolge.

## Systemgalerie

**Geplant.** Die folgenden Medienfunktionen sind im Prototyp noch offen.

**Je Haus ein sichtbares Ziel.** Beim Anlegen des Hauses ein eigenes Galerieziel vormerken und bei erster Fotonutzung nach Aufklärung und Freigabe einrichten. Keine Adresse im Namen. Gleichnamige Häuser und nachträgliche Umbenennungen dürfen keine Alben vermischen. Die [Medienregeln](Leitplanken.md#fotos-über-alle-termine-hinweg) gelten einschließlich der Hinweise zu externer Galerie-Synchronisierung.

| Plattform | Neuanlagen und Aufnahmen | Bestehende Bilder und Zugriffsgrenzen |
|---|---|---|
| iOS | Über PhotoKit ein eigenes Benutzeralbum in Fotos anlegen. Neue Aufnahme einmal als Asset erzeugen und dem Album zuweisen. Lokale Kennungen von Album und Asset speichern. Ab iOS 15 unterstützt Apple eigene Alben auch bei eingeschränkter Mediathek. | Bestehende freigegebene Assets nach Bestätigung dem Album hinzufügen. Die Auswahl im Picker allein garantiert keinen späteren Lesezugriff. Asset-ID und tatsächlichen PhotoKit-Zugriff prüfen. Bei Bedarf begrenzte Auswahl erweitern lassen. Reines Hinzufügen reicht für späteres Anzeigen nicht aus. |
| Android | Ab Android 10 über MediaStore.Images ein Original unter `Pictures/Hauskauf/<objektkennung>/` mit `RELATIVE_PATH` speichern. Beim ersten Bild entsteht der Ordner. Während des Schreibens `IS_PENDING` setzen, nach Erfolg veröffentlichen und Content-URI behalten. | Über den Photo Picker mehrere Bilder auswählen. Dauerhaftes Leserecht je URI mit `takePersistableUriPermission` sichern, soweit unterstützt. Rechte können verloren gehen und sind zahlenmäßig begrenzt. Ein anderer Ordner würde eine Standortänderung der Datei bedeuten. Bestehende Originale am Ort belassen, bei fehlender kopierfreier Albumfunktion nur verknüpfen. |

**Grenzen im Prototyp prüfen.** iOS-Kennungen sind an die lokale Mediathek gebunden. Android-Galerien können Ordner unterschiedlich darstellen. Kein plattformübergreifendes Albumverhalten versprechen. Zielversionen nach Gerätetests festlegen. Protokollieren, wo eingeschränkte Rechte, fehlende persistierbare Referenzen oder Galerieanbieter die Funktion begrenzen. Weder Vollzugriff erzwingen noch eine private Kopie als Ausweichlösung anlegen.

**Offizielle Grundlagen.** Apple beschreibt [lokale Kennungen und eigene Alben bei beschränktem Zugriff](https://developer.apple.com/videos/play/wwdc2021/10046/?time=451), [Zugriffsstufen](https://developer.apple.com/documentation/photos/phaccesslevel), [Albumzuordnung](https://developer.apple.com/documentation/photos/phassetcollectionchangerequest/addassets%28_%3A%29) und [lokalen Ressourcenzugriff ohne iCloud-Abruf](https://developer.apple.com/documentation/photos/phassetresourcerequestoptions/isnetworkaccessallowed). Google dokumentiert [MediaStore und gemeinsame Medien](https://developer.android.com/training/data-storage/shared/media), [Dateiorte](https://developer.android.com/reference/android/provider/MediaStore.MediaColumns#RELATIVE_PATH) sowie [Mehrfachauswahl und Medienfreigaben](https://developer.android.com/training/data-storage/shared/photo-picker).

### Aufnahme, Zuordnung und Ausfall

- In-App-Kamera im Haus, im Rundgang und am Prüfpunkt anbieten. Vor Auslösen Sicherheit, Erlaubnis, Kamera- und Zielzugriff prüfen. Erst nach erfolgreichem Speichern in der Galerie die Referenz mit dem aktuellen Kontext bestätigen. Ohne Termin direkt am Haus verknüpfen. Kein künstlicher Befund nötig. Bei fehlender Galerie, abgelehntem Zugriff oder Platzmangel Fehler und Textalternative anbieten.
- Bei Unterbrechung zwischen Galerie- und Datenbankspeicherung nur anhand der Vorgangskennung und vorhandener Referenzen abgleichen. Bereits veröffentlichte Originale nie automatisch löschen oder nochmals speichern. Unfertige eigene Schreibvorgänge bereinigen. Bei unklarer Zuordnung vorhandenes Bild zur erneuten Auswahl anbieten.
- Mehrfachauswahl in wiederholbaren Gruppen. Vorschau, Abwahl, Zielhaus und Erlaubnis bestätigen. Keine Bilddateien importieren. Erneute Auswahl derselben Medienreferenz je Haus überspringen, mögliche Mehrdeutigkeiten durch den Nutzer klären. Erfolgreiche, schon verknüpfte und nicht dauerhaft erreichbare Einträge getrennt ausweisen. Keine erfolgreiche dauerhafte Verknüpfung ohne brauchbare Referenz melden.
- Übersicht nach Haus-ID direkt aus Fotoverweisen bilden. Keine automatische Übernahme des übrigen Albuminhalts. Filter für Termin, Raum, Prüfpunkt, „Nur am Haus“ und „Noch zuzuordnen“ (mindestens eine der drei Angaben fehlt). Das Fehlen einer optionalen Zuordnung ist kein fachlicher Mangel.
- Für Einzel- und Gruppenkorrektur je Feld „beibehalten“, „setzen“ oder „lösen“. Zieltermine auch rückwirkend anlegen. Nur Verweise desselben Hauses und passende Raum-Punkt-Kombinationen zulassen. Beim Hauswechsel unpassende Bezüge einschließlich Beobachtung lösen und Erlaubnis erneut klären. Vorschau mit Anzahl und Änderungen, dann gemeinsam speichern oder unverändert abbrechen. Keine stillen Änderungen an Galerie, Beobachtungen oder Prüfwerten.
- Nur lokal erreichbare Originale lesen. Bei Apple Netzwerkzugriff für Ressourcen deaktivieren. Bei Android die lokale Verfügbarkeit je Anbieter prüfen, keinen Cloud-Abruf anstoßen. Bei nicht sicher lokal lesbarer Quelle erneute Auswahl eines lokalen Originals anbieten. Galerieänderungen beim Wiederöffnen, Rückkehr in die App und vor Export prüfen. Anzeige im Arbeitsspeicher bei Zugriffsverlust sofort verwerfen, keinen dauerhaften Bildcache verwenden.
- **Akzeptiertes Verlustrisiko.** Nach externer Löschung des Originals gibt es in der App kein Bild mehr. Am Prüfpunkt und in der Übersicht „Bild nicht verfügbar“ ohne altes Vorschaubild oder funktionierenden Bildlink anzeigen. Notiz, Beobachtung und Zuordnungskontext erhalten. Fehlender Zugriff beweist keine Löschung. Erneut prüfen, Freigabe aktualisieren, manuell neu verknüpfen oder Verweis lösen. Bei fehlendem Album Einrichtung erneut anbieten, noch vorhandene Bilder getrennt prüfen.
- Beim Entknüpfen oder Löschen eines Hauses nur betroffene App-Daten und nicht mehr benötigte Einzelzugriffe entfernen. Originale, Alben und Ordner in der Systemgalerie bleiben erhalten.

## Objekt-ZIP

**Geplant.** Die folgenden Angaben beschreiben das Zielformat.

**Ein Haus, ein konsistenter Datenstand.** Neben dem PDF einen unabhängigen lokalen Export anbieten. Beim Öffnen der Vorschau das Haus festlegen. Ausgehend von seiner ID nur zugehörige Daten und die für dieses Haus relevanten gemeinsamen Kriterien und Budgetstände übernehmen. Keine globale Datenbankkopie. Bei Änderungen bis zur Erstellung Vorschau aktualisieren und erneut bestätigen lassen. Die Fotoauswahl beginnt jedes Mal leer. Für PDF und ZIP nur bewusst ausgewählte, aktuell lokal lesbare Bilder verwenden. Bilddaten ausschließlich für die Exportdauer verarbeiten und ohne Standort- oder sonstige Quellmetadaten ausgeben.

| Relativer Pfad ab dem entpackten Ordner | Inhalt |
|---|---|
| `README.md` | Lesbare Übersicht zum Haus, Exportzeit, Formatversion, Orientierung zu Dateien, Begriffen, Einheiten und Status. Kurzvergleich mit Profilzielen, Terminchronik, offene Fragen, Kosten und Lücken. Bildverzeichnis mit relativen Links, auch für unsortierte Bilder |
| `objekt.json` | Vollständige strukturierte Objektdaten in UTF-8. Wurzelfelder `schemaVersion`, `exportiertAm`, `katalogVersion`, `haus`, `inseratspruefung`, `rundgangsfortschritt`, `profil`, `abgleiche`, `termine`, `bereiche`, `raeume`, `pruefpunkte`, `listeneintraege`, `angaben`, `beobachtungen`, `unterlagen`, `aufgaben`, `maklerfragen`, `budget`, `kosten`, `finanzierung`, `entscheidungen`, `fotos` und `bildauswahl` |
| `bilder/<fotoId>.<endung>` | Je ausgewähltem und erreichbarem Foto genau eine eigenständig lesbare, bereinigte Bilddatei. Eindeutige neutrale ID, Endung passend zum tatsächlichen Format. Kein Originaldateiname, kein Gerätepfad |

- **Bezüge.** Stabile, innerhalb des Pakets eindeutige IDs. Alle verwendeten Revisionen und Klartexte für Kriterien, Fragen, Merker und Status beilegen. Aktive Ziele einschließlich offener eigener Kriterien sowie für frühere Bewertungen und Entscheidungen benötigte Stände aufnehmen. Jeder Termin einschließlich geplanter, laufender und nachgetragener Termine behält seine eigenen Beobachtungen. Quellenart, Rolle, Datum, Aussagen, Messkontext, widersprüchliche Angaben, Schätzungen, Nachweise, Aufgabenverlauf, Fälligkeiten und ungeklärte Risiken erhalten.
- **Prüflisten.** Pro Eintrag den Haus- oder Ortsbezug, die Punkt-ID und Frageversion, Haken, Antwort und persönlichen Kommentar getrennt übertragen. Auch reine Kommentare und frühere Punkte außerhalb der aktuellen Typauswahl einschließen. Den aktuellen Raumtyp und den jeweiligen Typ bei Terminabschluss getrennt ausweisen. In der Vorschau auf persönliche Texte hinweisen.
- **Zahlen.** Zeitangaben nach ISO 8601, Geld als ganzzahlige Cent in EUR, andere Werte mit Einheit. Fehlendes als `null` samt Klärungsstand. Kostenpositionen, Alternativen, Zeiträume, Berechnungsgrundlagen, Teilsummen, Reserve, Monatsbelastung und Unsicherheiten im jeweiligen Szenario erhalten. Keine Umdeutung unbekannter Werte in Nullbeträge.
- **Fotos.** `bildauswahl` nennt Gesamtzahl, enthaltene, abgewählte und nicht erreichbare Anzahl getrennt. „Alle erreichbaren Fotos“ umfasst auch unsortierte Verknüpfungen. Fehlende Bilder vorab anzeigen und Fortfahren ohne sie bestätigen lassen. Galeriekennungen und Rechte bleiben lokal. Nur ausgewählte Bilder in `fotos` und Markdown verlinken. Beispiel für ein noch unsortiertes Bild mit ausschließlich Hausbezug folgt unten. Bei Zuordnung die passenden IDs setzen. Keine leeren Dateiverweise auf abgewählte Bilder in anderen Datensätzen. Wird ein Bild nach Auswahl unerreichbar, Erstellung stoppen und neue Vorschau zur Bestätigung anbieten. Keine defekten Links oder alten Miniaturen aufnehmen.
- **Erstellung.** Größe und freien Platz prüfen. Bilder fortlaufend ins private Arbeitsarchiv schreiben. Nur erzeugte relative Pfade mit Schrägstrichen verwenden, keine absoluten Pfade, übergeordneten Pfadsegmente oder symbolischen Links. Nutzereingaben in Markdown als Text ausgeben. Vor Freigabe JSON lesen, IDs und Dateien in beide Richtungen prüfen. Erst ein gültiges Paket lokal sichern oder über den Systemdialog weitergeben. Bei Abbruch, Fehler oder Neustart Arbeitsdateien bereinigen. Keine automatische Übertragung und keine Abhängigkeit von einem Auswertungsanbieter.

So sieht ein Eintrag in `fotos` bei bestätigter Bildauswahl aus.

```json
{
  "id": "foto-017",
  "hausId": "haus-01",
  "pfad": "bilder/foto-017.jpg",
  "quelle": "Systemauswahl",
  "terminId": null,
  "bereichId": null,
  "raumId": null,
  "pruefpunktId": null,
  "beobachtungId": null
}
```

## Reihenfolge und Abnahme

**Ziel für Version 1.** Diese Reihenfolge beschreibt die vollständige Auslieferung. Einzelne Funktionen späterer Schritte sind bereits im Prototyp vorhanden. Die Abnahme aller Schritte steht aus. Für jeden Lauf synthetische Daten und einen isolierten Speicher verwenden. Den Betrieb im Flugmodus prüfen.

| Schritt | Arbeitspaket | Abnahme vor dem nächsten Schritt |
|---|---|---|
| 0 | Plattformvergleich, lokale Klartextspeicherung, Medienauswahl, Exporte und Bibliothekslizenzen | Prototyp G1–G2 auf echten Geräten bestehen. S-01 bis S-05 bestehen. App-Daten und Galeriebezug nach Neustart lesbar. PDF und ZIP mit lokalen Testbildern offline erzeugt |
| 1 | Haus und Termin, erster Kellerprüfpunkt und Folgefrage | Im Flugmodus Haus nur mit Kürzel anlegen, Geruch melden, beenden, neu öffnen. Genau eine offene Rückfrage zur Schadenshistorie |
| 2 | Suchprofil, Hausangaben, Katalog, Unterlagen, Rundgang und beliebig viele Termine | Fälle [HS-01 bis HS-06](#abnahme-der-hausstruktur), [RT-01 bis RT-12](#bisheriger-nachweis-für-raumtypen), H1, L1–L2, M1–M3, P0–P3 und T1–T4 bestehen. Unbekanntes Baujahr zulässig |
| 3 | Kamerafreigabe, Mehrfachauswahl, Zuordnung, Bildübersicht und Entknüpfung | Fälle F1–F6 bestehen. Keine Kamera- oder Mediatheksfreigabe zum Schreiben einer Notiz erforderlich |
| 4 | Nebenkosten, Maßnahmen, Budget, Vergleich und Entscheidungsverlauf | Rechenfälle und Fall E1 bestehen. Keine automatische Kaufentscheidung |
| 5 | Fragenliste, PDF, Objekt-ZIP und manuelle Freigabe | Fälle X1–X4 bestehen, einschließlich Offline-Prüfung nach dem Entpacken |
| 6 | Gerätetests, Schriftvergrößerung, Screenreader, Datenmigration, Datenschutz und fachliche Prüfung | D1–D2 bestehen. Alle Freigabepunkte der [Leitplanken](Leitplanken.md) dokumentiert, keine ungeklärten kritischen Fehler |

### Stand von Schritt 1

- [x] Haus mit Kürzel und laufenden Termin mit stabilen IDs anlegen.
- [x] Über `JournalFileStore` auf Mac und Android die separate Klartextdatei verwenden.
- [ ] Die offenen Teile der [Speicherabnahme S-01 bis S-05](#speicherabnahme) abschließen.
- [x] Im Keller „Muffiger Geruch“ und eine Notiz speichern. Eine Rückfrage zur Schadenshistorie je Ort weiterführen.
- [ ] Bei einer Befundkorrektur den früheren Stand nachvollziehbar erhalten und betroffene Aufgaben zur erneuten Prüfung markieren.
- [ ] Geräteverlust, Sicherungen, beschädigtes JSON, unterbrochene Schreibvorgänge und Löschung auf beiden Plattformen abschließend prüfen.

### Konkrete Abnahmefälle

| Fall | Durchführung und erwartetes Ergebnis |
|---|---|
| G1 | iOS-Prototyp mit begrenzter Auswahl und zwei gleich benannten Häusern. Zwei unterscheidbare Alben, je ein sichtbares Original in Fotos und App. Bereits vorhandenes freigegebenes Bild demselben Album ohne zweites Asset hinzufügen. Nach Neustart im Flugmodus wieder öffnen. Bei reinem Hinzufügen oder verweigertem Zugriff keine funktionierende Albumansicht vortäuschen |
| G2 | Android-Prototyp mit zwei Galerie-Apps testen. Ordner je Haus ab erstem Foto, Sichtbarkeit nach Veröffentlichung und URI-Zugriff nach Geräteneustart prüfen. Bestehendes Bild aus anderem Ordner bleibt am Ort. Fehlendes dauerhaftes URI-Recht und verlorene Freigabe simulieren. Grenzen je Gerät dokumentieren |
| H1 | Nur mit Kürzel beginnen. Keller direkt am Haus prüfen. „Wohnung“ in „Wohnung EG“ umbenennen und „Wohnung OG“ ergänzen, in jeder „Bad“ anlegen. Befunde und Listenstände pro Bad, Wohnung und Keller getrennt speichern. Gleiche Auffälligkeit in beiden Bädern ergibt zwei räumlich eindeutige Rückfragen. Nach Neustart und Folgetermin alle Pfade und frühere Befunde prüfen |
| L1 | Vor einem Termin alle 60 Inseratsfragen in zwölf Themen öffnen. I21 als widersprüchlich markieren, I39 ohne Nachweis erfassen und I42 auslassen. Nach Neustart Fortschritt, offene Anbieterfragen und Wiedervorlage prüfen. Auch ein vollständig bearbeitetes Inserat mit offenen Nachweisen bleibt ungeklärt |
| L2 | Im vollständigen Rundgang 120 Vorlagen in 24 Gruppen und je eine aktive Erinnerungsfrage prüfen. Zwei Schlafzimmer getrennt bearbeiten. I39 bei R86 aufgreifen, genau eine offene Frage weiterführen. „Später“ und unzugängliche Stellen im Folgetermin gezielt vorlegen. Inseratsstand und Verlauf im ZIP nachlesen |
| M1 | Im Flugmodus je zwölf Maklerfragen pro Phase öffnen. Keine Aufgaben allein durch Anzeigen. Bei I22 die Berechnung anfragen und MV02 abhaken. Nach Neustart eine offene Aufgabe mit „gefragt“. Die gesonderte Grundrissfrage MV01 bleibt unberührt |
| M2 | MW03 bei R90 abhaken, Antwort und Frist speichern, MN01 öffnen. Nur eine fällige Aufgabe trotz wiederholten Speicherns. Teilnachweis für das Erdgeschoss hält das Obergeschoss offen. Passenden Nachweis prüfen und bewusst abschließen. Verlauf mit Frist im Objekt-ZIP überprüfen |
| M3 | Bei MV09 Kellerzugang anfragen, verschlossenen Raum überspringen, über MN08 und MN07 Folgetermin mit Sachverständigen planen. Beim Folgetermin nur den Zugang klären. Fleck MW08 und Grundrissabweichung MN04 bleiben als getrennte Fragen sichtbar. Kein automatischer Versand |
| P0 | Vor der Suche 100.000 € Eigenkapital, 2.100 € Monatsgrenze, 3,5 % angenommenen Sollzins pro Jahr, 450.000 € Gesamtbudget und 30.000 € Reserve eintragen. Nach Neustart 420.000 € einsetzbar. Suchort mit 15 km Umkreis, danach freie Gebietsbeschreibung testen. Zwei extern gefundene Häuser manuell anlegen. I01 und Vergleich verwenden jeweils denselben aktuellen Stand, ohne Portal- oder Standortzugriff |
| P1 | Haus A ohne Profil anlegen. Danach Muss „mindestens 120 m²“, Wunsch „Garten“ und eigenes Muss „Lastenrad durch Tor“ hinzufügen. A und neues Haus B starten für alle drei offen. Bei A 120 m² bestätigen, B bleibt offen. Kein Kopieren von Belegen oder Aufgaben |
| P2 | Bei A Ziel auf 130 m² erhöhen. A wird neu vorgelegt, vorherige Bestätigung bleibt historisch. Bei B fehlende Einheit und widersprüchliche Flächenangaben ergänzen. Keine automatische Erfüllung. Wunsch zu Muss ändern und archivieren, getrennte Zähler und historische Ansicht kontrollieren |
| P3 | Aussage „zweite Wohnung“ ohne geforderten Nutzungsbeleg bleibt offen. „Zugesagt“ und ein unpassender Plan schließen die Frage nicht. Nach passendem Nachweis bewusst bestätigen. Günstigeres Haus mit verfehltem Muss zeigt dies weiter im Wortlaut |
| T1 | Beim ersten, zweiten und dritten Rundgang ohne gemeldeten Mangel Bad öffnen. Persönliches Türbreiten-Muss und Lüftungsmerker erscheinen aktiv. Weitergehen, „Später“ wählen, zurückspringen und neu starten. Keine doppelte Aufgabe, letzte Position bleibt erhalten |
| T2 | Termin 1 Keller hinten verschlossen, Termin 2 nur Erdgeschoss, Termin 3 Keller wieder zugänglich. Vor jedem Folgetermin und am Keller ursprüngliche Lücke mit Ort anzeigen. Neue Beobachtung ergänzt den Verlauf. Zugang klären, separate Wasserfrage bleibt offen. Mit 50 weiteren Terminen und zwei am selben Tag prüfen, dass keine feste Obergrenze oder Überschreibung besteht |
| T3 | Bei jedem Termin ganze Bereiche und ein eigenes Muss ohne Raum auslassen. Vor dem Gehen drei Abschlusskarten mit Lücken und Zusagen erhalten. Einmal zurückspringen, einmal komplett überspringen. Nach Neustart und beim nächsten Termin sind alle offenen Punkte auffindbar. Datierte Wiedervorlage vor Fälligkeit unter „Alle“, am Stichtag in „Heute“ |
| T4 | Fünf fällige Aufgaben, zwei Vermerke zum selben Schaden und eine widersprechende Antwort erfassen. Drei nächste Aufgaben und Gesamtzahl prüfen. Keine Duplikate. Erledigte Frage mit Verlauf erneut öffnen. Unbekannter Messwert ohne Einheit bleibt Rohwert. Keine Diagnose oder gefährliche Prüfanweisung |
| F1 | Aus der Hausansicht ohne Termin, im Rundgang und direkt an „Stromzähler“ sowie „Zählerschrank“ die In-App-Kamera öffnen. Sichere Außenansicht vorab sichtbar. Je ein Original im externen Objektalbum bzw. Ordner und korrekter Verweis in der App. Ohne Kamera- oder Speicherrecht Text weiter nutzbar |
| F2 | Besichtigung ohne App. 80 freigegebene lokale Originale per Mehrfachauswahl ggf. in Gruppen nur Haus A zuweisen. Eines abwählen. Nach Neustart bei bestehendem Zugriff 79 Verweise. Erneute Auswahl erzeugt weder neue Originale noch doppelte Verweise. Defekte Datei, Abbruch und Platzmangel gesondert testen |
| F3 | Termin nachtragen, zwölf Kellerbilder gemeinsam zuweisen, zwei einem Prüfpunkt zuordnen. Einzeln und gesammelt korrigieren, lösen und abbrechen. Filter für teilweise und ganz unsortierte Bilder sowie Gesamtansicht über alle Termine prüfen. Wechsel nach B entfernt fremde Verweise erst nach Bestätigung. Beobachtungen und Galerieoriginale bleiben unverändert |
| F4 | Bild mit GPS-Daten und gedrehter Anzeige verknüpfen. Original unverändert, Ausrichtung korrekt, keine Standortmetadaten im Export. Einzelbild und Gruppe entknüpfen, dann Haus löschen. Galerieoriginale und Alben bleiben erhalten. App-Speicher einschließlich Cache auf Bildkopien und dauerhafte Miniaturen prüfen |
| F5 | Am Prüfpunkt „Zählerschrank“ Notiz und Beobachtung ergänzen und direkt das geschlossene Gehäuse fotografieren. Bild zuerst im Objektalbum und in der App öffnen. Original extern löschen. Nach Rückkehr und Neustart steht dort „Bild nicht verfügbar“. Kein altes Vorschaubild, kein funktionierender Bildlink, kein Bild im PDF oder ZIP. Beobachtung und Notiz bleiben |
| F6 | Zugriff vorübergehend entziehen, nur online verfügbares Bild im Flugmodus öffnen und Album extern entfernen. Jeweils keine sichere Löschung behaupten. Zugriff wiederherstellen, Album neu einrichten oder Ersatzbild bewusst verknüpfen. Richtigen Prüfpunkt ohne doppelte Beobachtung wiederfinden |
| E1 | A erfüllt alle Kriterien, B verfehlt ein Muss und wird zurückgestellt. Beide bleiben „Offen“. Bei A trotz offener Fachprüfung „Ja, passt zu mir“ wählen, bei B „Nein, passt nicht zu mir“. Nach Neustart, Profiländerung und Export beide Entscheidungen und Lücken prüfen. A bewusst wieder öffnen. Historie erhalten, B unverändert, keine Nachricht an Dritte |
| X1 | PDF-Vorschau ohne Fotos, dann mit einem ausdrücklich gewählten Bild. Lange Notizen, Umlaute, offene Fragen und Kostenspannen lesbar. Erneuter Export startet ohne Bilder |
| X2 | Objekt-ZIP für A mit allen Fotos einschließlich unsortierter Bilder erzeugen. Auf anderem Gerät offline entpacken. Markdown ohne App lesen, JSON parsen, Version, Terminanzahl, Quellen, Profilbewertungen, aktuelle und frühere Raumtypen, Haus- und Ortseinträge einschließlich reiner Kommentare, Antworten, Kosten und Unsicherheiten mit Testbestand abgleichen. Jede nicht leere ID auflösen, jeden relativen Bildpfad aus Markdown und JSON öffnen. Jede Bilddatei gehört genau einem Fotoeintrag |
| X3 | Ohne Fotos und mit Teilmenge wiederholen. Keine unerwünschten Dateien, defekten Verweise, externen Pfade oder Vorschaubilder. Eindeutige Testmarkierungen aus B in allen Archivbestandteilen ausschließen. Bei fehlendem Original keine Erfolgsmeldung für vollständige Bildauswahl. Erneut bestätigtes Paket ohne dieses Bild hat korrekte Zähler und nur auflösbare Links. Keine Übertragung beim Erstellen |
| X4 | Vorschau, Erzeugung und Freigabe abbrechen, Speicherfehler und Neustart simulieren. Keine temporären PDF-, ZIP- oder Bildreste. Bewusst gesicherte externe Kopien bleiben nach Hauslöschung erhalten |
| D1 | Frisch installiert im Flugmodus alle Phasen durchlaufen. Alle Tipps und Checklisten lokal verfügbar. URL im Freitext löst keinen Abruf aus. Auch mit Netz keine App-Anfragen, KI, Telemetrie oder Uploads. Plattformauswahl, Berechtigungen, Backups, Fehlerprotokolle und temporäre Dateien getrennt prüfen |
| D2 | Mit großer Schrift und Screenreader Start, Bereichswechsel, Überspringen, Abschluss, Bildauswahl und Export bedienen. Nach Migration bleiben ursprüngliche Fragen, Bewertungen, Terminverlauf und Medienbezüge lesbar |

## Rechenregeln und Testfälle

Geld in Cent speichern. Prozentuale Positionen einzeln kaufmännisch auf Cent runden. Preis je Quadratmeter nur bei positiver bekannter Fläche berechnen. Zeiträume überschneiden sich nicht – sofort, danach bis Jahr 5, Jahre 6–10 und Jahre 11–20. Gegenseitig ausschließende Alternativen als getrennte Szenarien rechnen.

**Gemeinsame Annahmen.** Gesamtbudget und Gesamtmittel bezeichnen denselben Betrag einschließlich Eigenkapital und geplantem Darlehen. Eigenkapital nicht erneut addieren. Reserve einmal abziehen. Bei Reserve über Gesamtbudget auf die Lücke hinweisen. Angenommenen Sollzins mit Stand im Vergleich neben dem jeweiligen Bankangebot zeigen. Aus Zins und Monatsgrenze allein weder Darlehenshöhe noch Kreditrate ableiten.

**Einmaliger Kapitalbedarf.** Kaufpreis, Nebenkosten und Maßnahmen je Zeitraum kumulieren. Zwischen Einzug und späteren Zeiträumen umschalten, immer denselben Horizont für alle Häuser zeigen. Einsetzbare Mittel sind Gesamtmittel abzüglich Reserve. Für den kleinsten Spielraum die obere Kostengrenze abziehen, für den größten die untere. Fehlt eine Grundlage, nur bekannte Teilsummen mit Anzahl der Lücken anzeigen. Ohne Budget oder Reserve keinen freien Betrag ausweisen.

**Laufende Belastung.** Monatliche Rate und laufende Monatsbeträge plus ein Zwölftel der jährlichen Kosten separat gegen das Monatslimit prüfen. Jahresbeträge zuerst summieren und dann den Monatsanteil auf Cent runden. Wiederkehrende Zahlungen nicht zum einmaligen Kapitalbedarf addieren. In Hausgeld enthaltene Positionen als bereits berücksichtigt markieren.

**Fiktiver Testfall** mit 350.000 € Preis, 140 m², 35.000 € eingegebenen Nebenkosten, 20.000 bis 40.000 € Maßnahmen, 450.000 € verfügbaren Mitteln und 30.000 € Mindestreserve.

- Preis je Quadratmeter ergibt 2.500 €.
- Bekannte Gesamtkosten ergeben 405.000 bis 425.000 €.
- Nach Reserve sind 420.000 € einsetzbar. Der günstigere Fall lässt 15.000 € übrig, im teureren fehlen 5.000 €.
- Weitere Kellermaßnahme ohne Betrag führt zum Zusatz „1 Kostenposition offen“. Die Summe ist als Teilsumme zu kennzeichnen.
- Bei fehlender Fläche bleibt der Quadratmeterpreis offen. Bei vertauschten Kostengrenzen Eingabe korrigieren lassen.
- Bei 1.450 € Rate, 350 € monatlichen Kosten und 2.400 € jährlich ergeben sich 2.000 € pro Monat. Gegenüber 2.100 € Monatsgrenze bleiben 100 €. Eine fehlende Versicherungsprämie macht daraus eine Teilsumme mit offenem Spielraum.
- Zwei alternative Heizungsangebote zu 18.000 € und 24.000 € ergeben zwei Szenarien. Keines enthält 42.000 € für beide Angebote zusammen.

Diese Werte sind Testdaten. Die App liefert keine regionalen Marktpreise oder fest hinterlegten Steuersätze.

## Entscheidungsprotokoll

Das Datum bezeichnet den Tag der Dokumentation. Die ersten Einträge fassen die bisherigen Projektentscheidungen zusammen. **Umgesetzt** bezeichnet den im Prototyp vorhandenen Funktionsumfang. Die Testabdeckung steht separat in der [Abnahme](#abnahme-für-gpt-luna-max). **Teilweise** benennt eine verbleibende Lücke, **geplant** eine festgelegte spätere Funktion, **offen** einen ausstehenden Nachweis oder eine ausstehende Wahl. **Festgelegt** kennzeichnet verbindliche Arbeits- oder Produktregeln. **Abgelöst** bezeichnet frühere Vorgaben ohne aktuelle Gültigkeit. Für die Speicherung gelten E-044 bis E-050.

Bei jeder weiteren Entscheidung unten eine neue Zeile mit fortlaufender Nummer, Datum, Entscheidung, Grund, Auswirkungen und Status ergänzen. Änderungen mit der früheren Nummer verknüpfen und die frühere Begründung erhalten. Zugehörige Bedienung, Datenmodell und Abnahme im selben Schritt aktualisieren.

| ID | Datum | Entscheidung | Grund | Auswirkungen | Status |
|---|---|---|---|---|---|
| E-001 | 30.12.2026 | Private Hauskäufer in Deutschland durch den gesamten Kaufprozess begleiten | Fragen ändern sich vor, während und nach einer Besichtigung | Eigene Phasen von der Vorbereitung über die Prüfung bis zur persönlichen Entscheidung | Teilweise |
| E-002 | 30.12.2026 | Version 1 vollständig offline und ohne integrierte KI betreiben | Vor Ort fehlt oft Netz, persönliche Daten sollen lokal bleiben | Fragen und Tipps mitliefern. Keine Konten, Netzabfragen, Telemetrie, automatischen Uploads oder Modellaufrufe | Festgelegt |
| E-003 | 30.12.2026 | Angebote extern suchen und interessante Häuser von Hand anlegen | Käufer wählen die Kandidaten selbst aus | Kürzel genügt. Keine Portalabfrage, Inseratsübernahme, Linkvorschau oder Standortsuche. Weitere Hausangaben folgen | Teilweise |
| E-004 | 30.12.2026 | Finanzrahmen und Suchgebiet vor der Suche einmal erfassen | Gleiche Ausgangslage für alle Häuser | Eigenkapital, Monatslimit, angenommener Sollzins, Budget vor Reserve, Reserve sowie Ort mit Umkreis in km oder frei beschriebenem Gebiet. Leere Werte bleiben offen | Geplant |
| E-005 | 30.12.2026 | Hausübergreifende Muss- und Wunschkriterien einschließlich eigener Kriterien | Persönliche Ziele müssen je Objekt prüfbar sein | Ziel, Einheit und Belegbedarf versionieren. Je Haus offen, erfüllt oder verfehlt. Bei Änderungen alte Bewertung erhalten | Geplant |
| E-006 | 30.12.2026 | Einmalige Kosten und Monatsbelastung getrennt vergleichen | Reserve und wiederkehrende Beträge dürfen nur einmal zählen | Centbeträge, Spannen, Alternativen, offene Posten und gemeinsame Annahmen gemäß [Rechenregeln](#rechenregeln-und-testfälle) | Geplant |
| E-007 | 30.12.2026 | Entscheidung beim Käufer belassen | Fortschritt und Kosten ersetzen keine persönliche Abwägung | Je Haus zunächst „Offen“, dann ausdrücklich „Ja, passt zu mir“ oder „Nein, passt nicht zu mir“. Keine Rangfolge oder Zusage | Geplant |
| E-008 | 30.12.2026 | Beobachtung, Aussage, Schätzung und Nachweis unterscheiden | Unsicherheiten und Fachprüfungen müssen erkennbar bleiben | Keine Diagnose oder gefährlichen Handgriffe. Fachfragen und Unterlagen mit Herkunft und Stand vorsehen | Teilweise |
| E-009 | 30.12.2026 | Haus → Bereiche → optionale Räume | Ein- und Mehrfamilienhäuser brauchen dieselbe flexible Struktur | Wohnung ist ein Bereichstyp. Themenbereiche für den Rundgang und alle Raumtypen werden beim Anlegen gemäß E-058 vorbereitet. Orts-ID je Haus, Name je Elternobjekt eindeutig | Umgesetzt |
| E-010 | 30.12.2026 | Beliebig viele Termine je Haus, jeweils ein laufender Termin | Folgebesuche dürfen frühere Beobachtungen nicht verdrängen | Eigene Terminnummer auch am selben Tag. Befund und Notiz pro Ort und Termin, frühere Protokolle in der Akte | Umgesetzt |
| E-011 | 30.12.2026 | Kellergeruch als ersten durchgängigen Ablauf verwenden | Eine Beobachtung soll zu einer konkreten Rückfrage führen | Geruch und Flecken führen zur Wasserfrage. Zugang und ungeprüfte Orte haben eigene Anlässe. Rückfragen je Ort und Anlass weiterführen, Antworten getrennt klären | Umgesetzt |
| E-012 | 30.12.2026 | Offene Punkte bei jedem Besuch gezielt vorlegen | Leicht vergessene oder verschlossene Stellen brauchen eine zweite Chance | Offene Fragen und Abschlussdialog vorhanden. Persönliche Muss-Karten, „Später“, Fälligkeiten, höchstens drei nächste Aufgaben und Erinnerungen beim Bereichswechsel ausstehend | Teilweise |
| E-013 | 30.12.2026 | Inserat vor der Terminentscheidung mit 60 Fragen prüfen | Lücken und Widersprüche früh erkennen | Zwölf Themen mit je fünf Punkten. Gezielte Anbieterfragen und lokale Terminentscheidung folgen | Teilweise |
| E-014 | 30.12.2026 | Eigene Maklerliste mit je zwölf Sie-Fragen vor, während und nach dem Besuch | Direkte Fragen sollen im Gespräch auffindbar sein | Haken bedeutet „gefragt“. Belege, Zusagen, Fristen und mehrere Formulierungen desselben Anlasses später einer Aufgabe zuordnen | Teilweise |
| E-015 | 30.12.2026 | Android zuerst, Mac mit eigener Laufzeit, iOS später | Mobile Nutzung und Erprobung am Notebook mit gemeinsamer Bedienung | Kotlin Multiplatform und Compose Multiplatform, gemeinsame Oberfläche und Regeln, JVM-Dateizugriff. Für iOS fehlen Einstieg, Zeitquelle und Speicheranbindung | Teilweise |
| E-016 | 30.12.2026 | Gespeicherten Hauptordner von `hauskauf-assistent` als einzige maßgebliche Arbeitskopie verwenden | Das gespeicherte Projekt soll direkt startbar sein | Gradle-Wrapper, Startskript, Dokumentation und lokale Builds dort pflegen. Alten Worktree mit ungesicherten Änderungen unangetastet lassen | Festgelegt |
| E-017 | 30.12.2026 | Lokale verschlüsselte Akte hinter `JournalStore` | Einheitliches Speichern und Wiederöffnen auf beiden Plattformen | Serialisierte Hausdaten mit AES-GCM als Ganzes ersetzen. Schreibfehler dürfen den letzten Stand nicht verdrängen. Keine Synchronisierung zwischen Geräten | Abgelöst |
| E-018 | 30.12.2026 | Reguläre App-Passwörter durch Betriebssystemschlüssel ersetzen | Direkter Start ohne separate Zugangsdaten | Android Keystore und macOS-Schlüsselbund. Auf dem Mac nur die Kennung neben der Akte, ein schreibendes Fenster. Systemabfrage möglich, Schlüsselverlust kann Zugriff verhindern | Abgelöst |
| E-019 | 30.12.2026 | Frühere Passwortakte auf dem Mac nur freiwillig importieren | Vorhandene Daten und regulären Start schützen | Alte Dateien bleiben erhalten. Bisheriges Passwort nur beim Import. Häuser unter neuen IDs ergänzen, Importstatus gemeinsam speichern | Abgelöst |
| E-020 | 30.12.2026 | Text auch ohne Medienrechte ermöglichen | Nutzer sollen nur notwendige Daten preisgeben | Keine Kontakt-, Mikrofon-, Kalender- oder Standortabfrage. Keine Gesprächsmitschnitte. Protokolle, Sicherungen und Löschung vor Freigabe prüfen | Festgelegt |
| E-021 | 30.12.2026 | Sichtbare Systemgalerie ersetzt die ursprünglich erwogene private Bildablage | Aufnahmen sollen auch außerhalb der App nutzbar sein | Pro Haus neutrales iOS-Album oder Android-Ordner. In-App-Kamera im Haus, im Rundgang und am Punkt. Nur Verweise, keine privaten Bildkopien oder dauerhaften Miniaturen | Geplant |
| E-022 | 30.12.2026 | Bestehende eigene Fotos bewusst gesammelt verknüpfen | Ein Termin kann ganz ohne App stattfinden | Erlaubnis und Systemauswahl, keine ungefragte Verschiebung. Hausbezug genügt. Später einzeln oder gruppenweise zuordnen, korrigieren und nach unsortierten Bildern filtern | Geplant |
| E-023 | 30.12.2026 | Verlust des extern gelöschten Originals bewusst akzeptieren | Es gibt nur das Galerieoriginal | „Bild nicht verfügbar“ ohne Vorschau oder Bildlink. Notizen erhalten. Entzogene Rechte gesondert prüfen, erneut verknüpfen können. App-Löschung lässt Galerie unverändert. Galerie-Synchronisierung erläutern | Geplant |
| E-024 | 30.12.2026 | PDF und vollständiges lokales Objekt-ZIP getrennt anbieten | Ein Haus soll auch außerhalb der App lesbar und freiwillig auswertbar sein | Markdown, versioniertes JSON und relative Bildpfade. Alle Termine und relevanten Profilstände. Vorschau, leere Fotoauswahl, bewusst alle erreichbaren wählbar. Metadaten entfernen, Abbruch bereinigen, keine automatische Weitergabe | Geplant |
| E-025 | 30.12.2026 | Den Rundgang um 20 Fragen auf 120 in 24 Gruppen erweitern | Wohn-, Schlaf-, Gäste-, Kinder- und Wirtschaftsräume brauchen gezielte Fragen | R101–R120 ergänzen die bisherigen IDs. Gradle erzeugt aus den beiden Markdown-Listen 216 eindeutige Fragen für beide Plattformen | Umgesetzt |
| E-026 | 30.12.2026 | 15 optionale Raumtypen unabhängig vom Namen verwenden | „Nord“ kann ein Bad oder eine Küche sein | Auswahl bei Anlage und später. Nur Räume haben einen Typ. „Ohne Typ“ bleibt zulässig. Stabile interne Typkennung unabhängig vom sichtbaren Text | Umgesetzt |
| E-027 | 30.12.2026 | Typen festen, geordneten Frage-IDs zuordnen | Passende Fragen sollen ohne Netz und ohne Namensdeutung erscheinen | [Zuordnungstabelle](#zuordnung-der-fragen) mit fünf bis zehn Vorschlägen. Automatisches Öffnen bei Anlage mit Typ direkt in „Besichtigung“. Unter „Bereiche“ über „Prüfen“ gemäß E-054. Zugriff auf „Alle 120“ | Umgesetzt |
| E-028 | 30.12.2026 | Antwort, persönlicher Kommentar und Haken getrennt bearbeiten | Eine Notiz soll vor der Antwort und ohne Abhaken möglich sein | Zwei optionale Textfelder je Punkt. Explizites Speichern, Abbruch ohne Übernahme. Suche umfasst auch Texte. Der Fortschritt zählt nur Haken | Umgesetzt |
| E-029 | 30.12.2026 | Prüfeinträge an IDs statt Namen oder Typ binden | Gleichartige Räume und wiederholte Termine müssen unabhängig bleiben | Rundgang je Haus, Termin, Ort und Punkt. Inserat und Makler standardmäßig je Haus, optional zusätzlich je Termin und Ort. Keine automatische Übertragung | Umgesetzt |
| E-030 | 30.12.2026 | Typwechsel ändert nur die Auswahl der Vorschläge | Früher erfasste Punkte müssen auffindbar bleiben | Gemeinsame IDs behalten Werte. Weitere erfasste R-Punkte bleiben bearbeitbar. Die Zählung der Vorschläge bleibt getrennt | Umgesetzt |
| E-031 | 30.12.2026 | Abschlusstyp und Einträge je Termin erhalten | Spätere Umnutzung soll das alte Protokoll nicht umdeuten | Beim Abschluss den Typ je Raum sichern. Haken und Texte im aufgeklappten Terminverlauf zeigen. Bearbeitung früherer Ergebnisse beim Kriterium gemäß E-059 | Erweitert durch E-059 |
| E-032 | 30.12.2026 | Fehlende neue Datenfelder mit leeren Standardwerten lesen | Bestehende Räume ohne Typ und frühere Listenstände weiter nutzen | Keine automatische Typzuweisung und keine rückwirkende Änderung. Synthetische Altstruktur geprüft, siehe E-042 und RT-08 | Umgesetzt |
| E-033 | 30.12.2026 | Aufgaben, Ortsbefunde und Listenkommentare getrennt führen | Ein persönlicher Eindruck ist kein Nachweis | Eintrag allein ändert weder Befund noch Rückfrage. Spätere Verknüpfungen müssen die drei Inhalte und ihren jeweiligen Bezug erhalten | Umgesetzt |
| E-034 | 30.12.2026 | Vor Freigabe Kompatibilität, Sicherheit und Bedienung mit isolierten Daten prüfen | Ein gebautes Paket allein belegt keine funktionierende Datenübernahme | JVM-Tests, Android-Prozessneustart, Mac-Neustart und RT-01 bis RT-12 dokumentieren. Keine persönlichen Akten für Tests, keine Veröffentlichung | Teilweise |
| E-035 | 30.12.2026 | Planung mit Astra, Code und Teständerungen mit GPT Luna Max | Ausdrückliche Arbeitsteilung des Nutzers | Planung und Anleitung getrennt von Implementierung und Testcode übergeben. Neue Entscheidungen hier fortschreiben. Die Modellwahl für die Entwicklung ändert den Offline-Betrieb der App nicht | Festgelegt |
| E-036 | 30.12.2026 | Keinen Ersatzschlüssel für eine bestehende Akte erzeugen | Der ursprüngliche Schlüssel wird zum Öffnen benötigt | Bei verweigertem Zugriff oder verlorener Kennung die Datei unverändert lassen. Damals unter E-041 umgesetzt. Geräteprüfung zum Schlüsselverlust durch E-045 aufgehoben | Abgelöst |
| E-037 | 30.12.2026 | Fragen und Bewertungen mit ihrer ursprünglichen Version lesbar halten | Ein später geänderter Fragetext kann alte Antworten verfälschen | IDs stabil halten, Regelversionen und historische Texte vor Katalogänderungen absichern. Der Prototyp liest aktuell die mitgelieferte Fassung | Geplant |
| E-038 | 30.12.2026 | Im Terminverlauf jeden Punkt mit Text oder Haken einmal anzeigen | Auch ein einzelner Kommentar muss wiederzufinden sein | Nach Ort aufklappen. Haken und Text desselben Punktes erhöhen die Anzahl gemeinsam nur um eins. Hausweite Einträge bleiben in den Listen | Umgesetzt |
| E-039 | 30.12.2026 | Änderungen im laufenden Termin ausdrücklich speichern | Ein Entwurf soll sich abbrechen lassen | Typwahl in der Prüfliste und Haken wirken sofort. Im Ortsdialog die Typwahl bestätigen. Beim Speichern von Text wird die letzte Fassung je Feld ersetzt. Frühere Ergebnisse bleiben im Kriterium sichtbar und bearbeitbar gemäß E-059 | Erweitert durch E-059 |
| E-040 | 30.12.2026 | Typauswahl, Gesamtliste und Suche kombinieren | Auch seltene Fragen außerhalb der Vorschläge müssen erreichbar bleiben | Die Suche wirkt innerhalb der Auswahl auf ID, Thema, Frage und eigene Texte. Der Fortschritt zeigt den Stand vor der Suche. In der Vorschau sind Rundgangseinträge gesperrt | Umgesetzt |
| E-041 | 30.12.2026 | E-036 auf Android vor der Schlüsselerzeugung durchsetzen | Ein neuer Schlüssel könnte die vorhandene Akte nicht öffnen | Vorhandenen Schlüssel nutzen. Nur wenn Akte und Schlüssel fehlen, einen Schlüssel erzeugen. Bei vorhandener Datei ohne Schlüssel Öffnungsfehler anzeigen und die Datei erhalten | Abgelöst |
| E-042 | 30.12.2026 | E-032 mit einer synthetischen Altakte ohne neue Raumfelder prüfen | Änderungen an Räumen dürfen abgeschlossene Termine nicht umdeuten | Typ und Kommentar im Folgetermin ergänzen. Nach erneutem Lesen bleiben alter Befund und neuer Text getrennt. Der damals vorgesehene Mac-Import entfällt durch E-046 | Umgesetzt |
| E-043 | 30.12.2026 | E-030 und E-034 mit Typwechsel und Neustart prüfen | Frühere Einträge müssen auch nach einem Wechsel wieder auffindbar sein | RT-09 bestätigt nach Prozessneustart unter Android die Antwort und den persönlichen Kommentar in getrennten Feldern an R61 sowie den leeren Haken. Die JVM prüft die JSON-Datei. Der grafische Mac-Test bleibt offen | Teilweise |
| E-044 | 30.12.2026 | E-017 und E-018 durch lokale Klartextspeicherung ersetzen | Ausdrücklicher Nutzerwunsch für beide Plattformen | Separate Datei `journal.json` im bisherigen App-Verzeichnis. Keine App-Verschlüsselung oder Passwortabfrage. Wer die Datei lesen kann, sieht alle Inhalte. Offline-Betrieb und Betriebssystemschutz bleiben | Umgesetzt |
| E-045 | 30.12.2026 | E-036 und E-041 durch vollständigen Verzicht auf Schlüsselzugriffe ersetzen | Der Nutzer schließt jede Interaktion mit dem Schlüsselbund aus | Weder macOS-Schlüsselbund noch Android Keystore für die Akte verwenden. Gilt auch für Tests und Migration. Keine Schlüssel prüfen, erzeugen oder löschen | Umgesetzt |
| E-046 | 30.12.2026 | E-019 und den Importteil von E-042 aufheben | Verschlüsselte Altakten sollen unverändert bleiben | Keine Übernahme oder Entschlüsselung. Neue Akte getrennt führen. Der Prototyp lässt die Altakten ohne Prüfung oder Hinweis liegen | Umgesetzt |
| E-047 | 30.12.2026 | Dateiintegrität und Neustart separat nachweisen | Fehler dürfen keinen bestehenden Datenstand verdrängen | Vollständig schreiben und atomar ersetzen. Fehler sichtbar machen. S-01 bis S-05 ersetzen frühere Speicherprüfungen einschließlich des Tests zum Schlüsselverlust. Teilnachweise und Lücken stehen in der [Speicherabnahme](#speicherabnahme) | Teilweise |
| E-048 | 30.12.2026 | E-044 und E-047 über eine gemeinsame JVM-Dateiimplementierung umsetzen | Android und Mac nutzen dasselbe Datenmodell und brauchen denselben Schreibablauf | `JournalFileStore` schreibt UTF-8 mit Standardwerten in eine temporäre Datei im Zielordner, synchronisiert den Dateideskriptor und ersetzt atomar. `Session.save` übernimmt den neuen Stand erst danach. Die Mac-App sperrt `journal.lock` gegen einen zweiten Schreiber | Umgesetzt |
| E-049 | 30.12.2026 | Kompatibilität der lokalen JSON-Akte über stabile Feldnamen, Enum-Werte und IDs wahren | Umbenennen oder Entfernen kann frühere Termine unlesbar machen | E-032 gilt für fehlende optionale Felder. Für die unversionierte Datei vor Formatänderungen die Lesbarkeit älterer Strukturen prüfen. Unbekannte Felder können das Öffnen verhindern | Festgelegt |
| E-050 | 30.12.2026 | Dateitests und Neustart der Oberfläche getrennt ausweisen | Ein erneutes Einlesen innerhalb der JVM belegt keinen grafischen Neustart | 14 JVM-Tests und beide Android-Durchläufe dokumentiert. Grafischer Mac-Neustart, vollständiger Löschablauf mit Platzhaltern und unterbrochenes Ersetzen einer gültigen Datei bleiben offen | Teilweise |
| E-051 | 30.12.2026 | [AGENTS.md](../AGENTS.md) als Einstieg ohne Chat pflegen | Ein KI-Harness soll aus dem Projekt heraus weiterarbeiten können | Hauptordner und Rollen gemäß E-016 und E-035 wahren. Relative Pfade, Build- und Testanleitung sowie Abnahme bei Änderungen mitführen. Keine persönlichen Daten, festen Gerätenamen oder lokalen Benutzerpfade in die Übergabe aufnehmen | Festgelegt |
| E-052 | 30.12.2026 | E-009 um sechs abwählbare Standardbereiche erweitern | Häufige Orte sofort bereitstellen | Wohnung, Keller, Dachboden, Grundstück, Garten und Garage einzeln vorauswählen. Auch leere Auswahl zulässig. Keine Ergänzung im Bestand, keine feste Keller-ID | Abgelöst durch E-058 |
| E-053 | 30.12.2026 | Bereiche und Räume vor, zwischen und während Terminen bearbeiten | Vorbereitung und Ergänzungen vor Ort brauchen dieselben Daten | „Bereiche“ und „Bereiche verwalten“ führen zur gleichen Struktur. Name, Bereichsart und Raumtyp an stabilen Orts-IDs ändern. Kein automatischer Termin | Umgesetzt |
| E-054 | 30.12.2026 | E-027 und E-040 um den direkten Einstieg über „Prüfen“ ergänzen | Alle passenden Prüfkriterien sollen sofort sichtbar sein | Alle Fragen des Raumtyps, sonst Gesamtliste mit passender Gruppe zuerst. Ohne Termin Vorschau. Ein ausdrücklicher Start aus der Vorschau aktiviert die Eingabe am selben Ort | Umgesetzt |
| E-055 | 30.12.2026 | E-011 und E-033 im neuen Prüfablauf erhalten | Befunde und Rückfragen müssen neben der Liste erreichbar bleiben | „Befund und Notiz“ öffnet während des Termins aus Liste, Hausstruktur und Rundgang denselben Dialog. Haken und Kommentare bleiben unabhängig. [Prüfstand HS-01 bis HS-06](#abnahme-der-hausstruktur) | Umgesetzt |
| E-056 | 30.12.2026 | E-031 um historische Ortspfade beim Abschluss ergänzen | Umbenennung und Typwechsel sollen frühere Protokolle verständlich lassen | Pfad und Typ je Orts-ID in `Visit.placePaths` und `roomTypes` sichern. Ohne alten Pfad den aktuellen Namen verwenden, fehlenden Typ leer lassen. Offene Rückfragen folgen dem aktuellen Ort | Umgesetzt |
| E-057 | 30.12.2026 | Scrollposition des Rundgangs an die Terminnummer binden | Der Abschlussknopf am Listenende verdeckte beim Folgetermin die offenen Punkte | `key(visit.number)` lässt jeden neuen Rundgang oben beginnen. Keine dauerhafte Speicherung der Scrollposition in der Akte | Umgesetzt |
| E-058 | 30.12.2026 | E-052 durch vollständige vorbereitete Rundgangsstruktur ersetzen | Alle Prüffragen sollen bei jedem neuen Haus an einem passenden Ort auffindbar sein | Beim Anlegen 24 thematische Bereiche für alle R01–R120 und alle 15 typisierten Räume unter „Wohnung“ erzeugen. Bereichsfragen über stabile Anker-IDs ihren Kataloggruppen zuordnen. Vorbereitete Orte lösen beim Abschluss keine Rückfrage aus, solange sie nicht ausdrücklich prüfpflichtig sind. Inserat- und Maklerfragen bleiben hausweit. Bestehende Häuser bleiben unverändert | Abgelöst durch E-061 und E-062 |
| E-059 | 30.12.2026 | Besichtigung als zeitlichen Rahmen für fortlaufende Informationssammlung führen | Käufer sollen frühere Ergebnisse beim erneuten Prüfen desselben Kriteriums vergleichen und korrigieren können | Ergebnisse bleiben je Haus, Ort, Frage und Besichtigung gespeichert. Die Prüfliste zeigt frühere Haken, Antworten und Kommentare direkt beim Kriterium. Frühere Einträge sind dem ursprünglichen Termin zugeordnet und bearbeitbar. Ein neuer Termin erhält eigene Eingabefelder und übernimmt keine Werte. Einzelne Änderungsversionen werden nicht protokolliert | Umgesetzt |
| E-060 | 30.12.2026 | Haus, Bereiche und Räume als primären Navigationsbaum abbilden | Eine baumförmige Ortsnavigation und Ergebnisse an ihrem Ort machen die Sammlung verständlicher als eine nach Terminen getrennte Akte | Hausknoten öffnet die Hausakte. Besichtigungsergebnisse liegen unter Bereich und Raum, zeigen ihre zeitliche Zuordnung und bleiben über „Prüfkriterien öffnen“ editierbar. Der Navigationsbaum ist auf Desktop dauerhaft und mobil über „Baum“ erreichbar. Lange Listen und Baum zeigen Scrollleisten | Abgelöst durch E-063 |
| E-061 | 31.12.2026 | Physische Objektstruktur vom Grundstück bis zum Raum | Beim Rundgang soll der Ort der tatsächlichen Immobilie entsprechen | Neue Vorlage mit Garten, Nebenteilen, Haus, Geschossen und Räumen. Bereiche verschachteln und verschieben, Orts-IDs und Altakten erhalten. Löst die Vorlagenstruktur aus E-058 ab | Umgesetzt |
| E-062 | 31.12.2026 | Typvorschläge durch dauerhafte Fragezuordnungen je Ort ergänzen | Auch Fragen außerhalb der Typvorschläge können dort relevant sein | Alle 216 IDs sind zuordenbar. Ergebnisse bleiben je Ort und Termin. Löst den Hausbezug als einzige Zuordnung für Inserat und Makler aus E-058 ab | Umgesetzt |
| E-063 | 31.12.2026 | Eine Objektansicht mit verschachtelten, aufklappbaren Bereichen und Ortswechsel im Rundgang | Bedienung auf dem Handy während des Gehens durch das Objekt | Ersetzt E-060. Die erste Ansicht legt das Objekt an. Prüfen, Bearbeiten, Befund und Fotos sind direkt am Ort erreichbar. Der Terminstart aus E-057 beginnt weiterhin oben | Umgesetzt |
| E-064 | 31.12.2026 | Eigene lokale Standbilder am Ort und Termin einzeln verknüpfen | Bilder sollen den Befund vor Ort ergänzen | JPEG und PNG über Systemauswahl, Erlaubnis je Verknüpfung, Vorschau im Speicher und lokale Referenz in der Akte. Kamera, Sammelauswahl und Export bleiben geplant | Umgesetzt im Prototyp |
| E-065 | 31.12.2026 | Die Standardstruktur um frei benannte Unterbereiche, mehrere Räume desselben Typs und wiederherstellbares Entfernen ergänzen | Die vorbereitete Struktur muss zu Objekten mit unterschiedlicher Aufteilung passen | Ergänzt E-061. Entfernte Orte samt Unterorten zählen im Rundgang und bei offenen Rückfragen des aktuellen Objekts nicht mit. Antworten, Befunde und Fotoverweise bleiben erhalten. Wiederherstellung setzt einen aktiven Elternort und einen freien Namen voraus | Umgesetzt |
| E-066 | 31.12.2026 | Weitere Objekte jederzeit anlegen und strikt getrennt bearbeiten | Käufer vergleichen mehrere Immobilien | Die Objektansicht bietet zusätzlich + Objekt und bei mehreren Häusern den Objektwechsel | Umgesetzt |
| E-067 | 31.12.2026 | Prüfeinträge, Befunde, Notizen und Fotos direkt am Ort speichern | Die Erfassung soll jederzeit verfügbar sein | Löst die Terminbindung neuer Eingaben aus E-062 bis E-064 ab. Alte Termine und ihre Ergebnisse bleiben in der Akte. Typgerechte Befunde ersetzen die einheitliche Auswahl für neue Eingaben | Umgesetzt |
| E-068 | 31.12.2026 | Ortsaktionen ins Kopfmenü verschieben und Ebenen farblich unterscheiden | Die verschachtelten Bereiche sollen auf dem Handy schneller erfassbar sein | Ergänzt E-063. Prüfen und Bearbeiten sind am geschlossenen Ort erreichbar. Befund und Notiz werden direkt am Ort angezeigt | Durch E-069 angepasst |
| E-069 | 31.12.2026 | Ortsaktionen direkt als Symbole anzeigen und den Abschnitt Objektstruktur aufklappbar machen | Die Struktur soll als gemeinsame Hierarchie funktionieren. Bereich und Raum müssen einzeln erkennbar sein | Ersetzt das Kopfmenü aus E-068. Die Kopfzeile zeigt die Ortsart und den Typ. Räume haben eine eigene Farbe | Umgesetzt |
| E-070 | 31.12.2026 | Jeden Bereichs- und Raumtyp in der Startvorlage aufnehmen | Neu angelegte Objekte sollen das gesamte Typenangebot zeigen | Ergänzt E-061 um die fehlenden Bereichstypen. Die Standardpfade der vorhandenen Vorlage und bestehende Akten bleiben erhalten | Umgesetzt |
| E-071 | 31.12.2026 | Mehrere Befunde je Ort zulassen und aus der Prüfliste zum zuletzt geprüften Ort zurückführen | Mehrere Auffälligkeiten sollen gemeinsam erfasst werden. Die Ortsstruktur dient als Orientierung während der Prüfung | Ergänzt E-067 und E-069. Checkboxen speichern mehrere Befunde. Ältere einzelne Befunde bleiben lesbar und können erweitert werden. Die Rückkehr klappt den Ort und seine übergeordneten Bereiche auf | Umgesetzt |
| E-072 | 31.12.2026 | Bearbeitete Prüfkriterien direkt in der Hierarchie anzeigen | Antworten und Kommentare sollen bei der Orientierung im Objekt ohne erneutes Öffnen der Prüfliste sichtbar sein | Kriterien mit Haken, Antwort oder Kommentar stehen unter dem aufgeklappten Ort. Hausweite Einträge erscheinen am Ende der Struktur. Die Besichtigungshistorie bleibt beim jeweiligen Termin | Umgesetzt |
| E-073 | 31.12.2026 | Gesamten Prüfkatalog mit ortsbezogenen Ergebnissen öffnen | Dieselbe Frage kann an mehreren Orten bearbeitet werden und soll auffindbar bleiben | Alle 216 Fragen erscheinen je einmal mit getrennten Ergebnissen je Ort und Besichtigung. Ortsverweise springen in die Hierarchie. Filter zeigen Antworten oder alle gespeicherten Einträge | Umgesetzt |
| E-074 | 31.12.2026 | Unterbereich und Raum über eigene Symbole hinzufügen | Die Strukturaktionen sollen auf dem Handy kompakt und direkt erreichbar sein | Ordner mit Plus öffnet den Bereichsdialog. Tür mit Plus öffnet den Raumdialog. Beide Schaltflächen behalten ihre zugänglichen Namen | Umgesetzt |
| E-075 | 31.12.2026 | Eine einspaltige Handyansicht auf beiden Plattformen verwenden | Die Bedienung soll überall der Ansicht auf dem Handy entsprechen | Ein gemeinsamer Inhaltsrahmen begrenzt alle Seiten auf 440 dp. Schmalere Fenster nutzen den verfügbaren Platz, breitere zentrieren die Ansicht. Das Mac-Fenster startet in Handybreite | Umgesetzt |
| E-076 | 31.12.2026 | Hauptnavigation am unteren Bildschirmrand bündeln | Die vier Hauptziele sollen von jeder Objektansicht schnell erreichbar sein | Objektstruktur, Prüfkatalog, Inserat und Maklerfragen wechseln über eine feste Leiste. Die Rückkehr aus einer Ortsprüfung behält den letzten Ort. Die bestätigungspflichtige Löschaktion bleibt am Ende der Objektansicht | Umgesetzt |
| E-077 | 31.12.2026 | Ein schreibgeschütztes Objektprotokoll mit kopierbarem Text anbieten | Einträge sollen gemeinsam gelesen und freiwillig weitergegeben werden können | Neues Hauptmenüziel. Nur das gewählte Objekt erscheint im Bericht. Fotos erscheinen als Quellenangaben am Ort und Termin, ohne Bilddateien, Pfade oder Galeriekennungen. Kopieren erfordert eine Bestätigung | Umgesetzt |
| E-078 | 31.12.2026 | Hauptmenüpunkte für schmale Handyansicht kürzen | „Objektstruktur“ und „Maklerfragen“ wurden im Hauptmenü umgebrochen | Die sichtbaren Namen sind „Struktur“, „Katalog“ und „Makler“. Die Leiste verwendet eine kompakte Schrift und bleibt einzeilig und die vollständigen zugänglichen Namen bleiben erhalten | Umgesetzt |
| E-079 | 31.12.2026 | Hauptnavigation und Ortsprüfliste eindeutig trennen | Die zweite Leiste für Inserat, Prüfkriterien und Makler wiederholte die Navigation und verdeckte den Bezug zum Ort | Inserat und Makler sind unten hausweit erreichbar. „Fragen am Ort“ wechselt den Fragentyp nur für den gewählten Ort. Die drei Maklerphasen bleiben innerhalb der Maklerliste. „120 Rundgangsfragen“ bezeichnet den Rundgang als Teil der 216 Katalogfragen | Umgesetzt |
| E-080 | 31.12.2026 | Ortsprüfliste auf Prüfen und Rückkehr zur Struktur konzentrieren | Drei zusätzliche Steuerelemente erschwerten die Orientierung am geprüften Ort | Ersetzt die Ortsauswahl aus E-079. „Zur Objektstruktur“ öffnet den gewählten Ort in der Hierarchie. Suche und Zuordnung für alle Fragen liegen im Gesamtkatalog. Fotos, Befunde und Ortswechsel bleiben am Ort erreichbar | Umgesetzt |
| E-081 | 31.12.2026 | Bearbeitete Prüfkriterien direkt an ihrer Ergebniskarte bearbeiten | Eine sichtbare Antwort wie die hausweite I22 soll sich am gleichen Ort ändern lassen | „Eintrag bearbeiten“ öffnet den gewohnten Editor mit Hakenstatus. Hausbezug, Ortsbezug und frühere Besichtigungsbezüge bleiben beim Speichern getrennt | Umgesetzt |
| E-082 | 31.12.2026 | Bearbeiten auf Ergebniskarten als Stift rechts oben anzeigen | Die Aktion soll zu den übrigen Bearbeiten-Symbolen passen und weniger Platz beanspruchen | Ersetzt die sichtbare Textschaltfläche aus E-081 auf Ergebniskarten. Der Stift öffnet denselben Editor und trägt die Frage-ID in seiner zugänglichen Beschriftung | Umgesetzt |
| E-083 | 31.12.2026 | Alter und Erneuerung wichtiger Bauteile gezielt erfragen | Baujahr und Modernisierung allein zeigen oft nicht, welche Teile wann eingebaut oder ersetzt wurden | Bestehende Fragen decken nun Dach, Fenster, Dämmung, Wärmeerzeuger, Wasserleitungen und Stromkreise mit Einbau- oder Erneuerungszeitpunkt ab. R94 fragt nach dem Inbetriebnahmejahr des Speichers. IDs und Umfang von 216 Fragen bleiben stabil; Bedienhinweis ergänzt | Umgesetzt |
| E-084 | 31.12.2026 | Käuferfragen, Herkunft und offene Entscheidungen an einer Stelle ordnen | Käufer sollen unterscheiden können, was sie beobachtet, gehört, belegt oder noch nicht geklärt haben | Prüfergebnis und Haken sind getrennt. Passende Fragen haben Ja/Nein-Schnellantworten und können Quellenart samt Kurzverweis tragen. Kriterien und Rückfragen erfassen Bedarf, Ansprechperson und Frist. Das Objektprotokoll zeigt und bearbeitet persönliche Muss-Kriterien sowie manuelle Arbeits- und Kostennotizen; es erzeugt keine Gesamtbewertung | Umgesetzt |
| E-085 | 31.12.2026 | Kaufüberblick und Gesamtkatalog verständlich gruppieren | Prüfeinträge ohne Fragetext sind nicht einzuordnen; der vollständige Katalog ist auf dem Handy schwer zu überblicken | Der Kaufüberblick zeigt die vollständige Frage vor Ergebnis, Ort und Antwort. Katalogfragen sind nach Themenabschnitt gruppiert; Abschnitte lassen sich einzeln auf- und zuklappen und zeigen beantwortete Mengen | Umgesetzt |
| E-086 | 31.12.2026 | Befunde und offene Klärungen im Kaufüberblick lesbar trennen | Gleich gewichtete Textzeilen machen Frage, Antwort, Status und Ort schwer unterscheidbar | Frage und Antwort sind visuell hervorgehoben. Ergebnis, Bearbeitung und Ort stehen als Randangaben darunter. Befunde und offene Klärungen erscheinen in eigenen Gruppen mit passenden Leerhinweisen | Umgesetzt |
| E-087 | 31.12.2026 | Tiefe Ebenen ohne breite Einrückung navigierbar machen | Verschachtelte Karten verlieren auf dem Handy nutzbare Breite | Ortskarten füllen die Breite. Ein fester, horizontal scrollbarer Breadcrumb zeigt den zuletzt geöffneten oder geprüften Ort und führt zu übergeordneten Orten. Farbstufen und Aufklappverhalten bleiben bestehen | Umgesetzt |
| E-088 | 31.12.2026 | Breadcrumb beim Scrollen an den sichtbaren Ort binden | Der letzte geöffnete Ort kann nach dem Scrollen außerhalb des Bildschirms liegen und passt dann nicht zur Ansicht | Der fest sichtbare Breadcrumb aktualisiert sich mit dem aktuell sichtbaren Ortsbereich. Übergeordnete Namen bleiben anklickbar | Umgesetzt |
| E-089 | 31.12.2026 | Ja/Nein-Schnellantworten bei modalen Fragen anbieten | R52 beginnt mit „Muss“ und wurde von der bisherigen Startwortliste nicht erkannt | Modalverben und ihre gebräuchlichen Frageformen ergänzen die Erkennung. R52 zeigt Ja/Nein-Schnellantworten; Katalogumfang und IDs bleiben unverändert | Umgesetzt |
| E-090 | 31.12.2026 | Den Kopfbereich der Ortsprüfliste verkürzen | Der Objektname, Rückweg, Ortsaktionen, Pfad, Fortschritt und Gruppenname drängen die Fragen auf dem Handy weit nach unten | Rückweg in die obere Leiste verlegt; Pfad und Fortschritt teilen eine Zeile; Titel „Passend für …“ wird kleiner angezeigt. Ortsname, Befund, Fotos und Fortschritt bleiben erreichbar | Umgesetzt |
| E-091 | 31.12.2026 | Alle Review-Erkenntnisse zur App seit dem ersten Prototyp beheben | Review zeigte fehlerhafte Gruppierung im Kaufüberblick, Verlust unvollständiger Kostenangaben, unsichere Dateifallerkennung, tolerantes UTF-8-Decoding, unpassende Ja/Nein-Schnellantworten, nicht erreichbare Fragen an Orten ohne Vorschläge, aktuelle statt historische Ortsangaben und einen zu früh wechselnden Breadcrumb | Befunde und Klärungen unabhängig gruppieren; Teilkosten erhalten; alte Pfade nutzen; gemeinsame Protokollzeilen bündeln; Dateizustand und UTF-8 strikt prüfen; passende Frageformen erkennen; volle Ortsliste verfügbar halten; Breadcrumb nach Sichtbarkeit wählen; Objektwechsel in der Ortsprüfung erhalten; veraltete Testaussagen aktualisieren | Umgesetzt |
| E-092 | 31.12.2026 | Verknüpfte Fotos als kleine Vorschaubilder auflisten | Textlinks erfordern jedes Foto einzeln zu öffnen, um es zuzuordnen | Aktuelle und frühere Fotos erhalten kleine, stark verkleinerte Vorschaubilder im Fotodialog. Großansicht und Entknüpfen bleiben direkt erreichbar; die Akte speichert weiterhin nur lokale Fotoverweise | Umgesetzt |
| E-093 | 31.12.2026 | Orts- und terminbezogene Fotos bei Prüfeinträgen erreichbar machen | Antworten und Haken sind in mehreren Ansichten sichtbar; die dazugehörigen Bilder waren nur im Fotodialog auffindbar | Thumbnails einmal am Ort und im Ortsprüfkopf anzeigen; Bilder nicht unter jedes Kriterium duplizieren. Ersetzt die zunächst vorgeschlagene Anzeige je Kriterium | Durch E-094 präzisiert |
| E-094 | 31.12.2026 | Thumbnails direkt am Bereich oder Raum anzeigen | Ein hochgeladenes Foto war bei einem Ort ohne bearbeitete Prüfkriterien in der Struktur nicht sichtbar und wurde irrtümlich bei jeder Frage wiederholt | Aktuelle und historische Ortsfotos einmal unter den Ortsaktionen und im Kopf der Ortsprüfliste zeigen, unabhängig davon, ob Prüfkriterien bearbeitet sind | Umgesetzt |
| E-095 | 31.12.2026 | Ortsfotos im Protokoll sichtbar machen | In der Protokollansicht waren Fotos nur als Textquelle beschrieben | Thumbnails einmal je Ort und Besichtigung zeigen, ohne sie unter allen Kriterien zu wiederholen. Im kopierten Text nur Fotoquellen aufführen | Umgesetzt |
| E-096 | 31.12.2026 | Abschnittsnavigation im Protokoll dauerhaft erreichbar machen | Bei langen Berichten ist der Wechsel zwischen Überblick, Orten und früheren Terminen umständlich | Eine feste Leiste zeigt den aktuellen Abschnitt. Eine scrollbare Sprungliste führt direkt zum Kaufüberblick, zu Orten, Besichtigungen und Rückfragen | Umgesetzt |
| E-097 | 31.12.2026 | Käuferdaten und Unterlagenstatus am Objekt erfassen | Käufer brauchen zentrale Angebotsdaten und eine Erinnerung an fehlende Nachweise | Steckbrieffelder und Dokumentcheckliste pro Haus. Lokale Dateiverweise statt Kopien in der JSON-Akte | Umgesetzt |
| E-098 | 31.12.2026 | Prüfstand und Mängelhinweise beim Durchgehen sichtbar machen | Käufer sollen Fortschritt, Dringlichkeit und Klärungsbedarf ohne manuelle Zählung erkennen | Elternbereiche summieren Antworten und Auffälligkeiten ihrer Unterorte. Direktantworten, Kosten- und Fachprüfungshinweise erscheinen am Kriterium. Katalog bietet Filter für unbeantwortete Fragen, Protokollsuche und Mängelfilter | Umgesetzt |
| E-099 | 31.12.2026 | Fotoverweise am Objekt und einzelnen Kriterien ergänzen | Bilder sollen eindeutig zum Objekt, Ort oder konkreten Prüfkriterium gehören | Objekt- und Kriterienfotos erhalten eigene Verknüpfungen und Beschreibungen. Ortsbilder erscheinen nicht automatisch unter Fragen. Android öffnet die Systemkamera ab API 29 direkt im sichtbaren Bilderordner | Umgesetzt |
| E-100 | 31.12.2026 | Objekte vergleichen, Berichte drucken und Hausakten lokal sichern | Käufer sollen mehrere Kandidaten abwägen und die Akte extern lesbar halten können | Vergleich nebeneinander, Markdown-Kopie, Betriebssystemdruckdialog, JSON-Sicherung mit bestätigter Wiederherstellung und versioniertes ZIP je Haus. Fotos starten abgewählt und werden korrekt ausgerichtet, verkleinert und ohne Quellmetadaten eingebettet; andere Objektakten und Dokumentverweise fehlen | Umgesetzt |
| E-101 | 31.12.2026 | Texteingabe ohne integrierten Sprachdienst beibehalten | Die App arbeitet offline und verlangt keine Mikrofonberechtigung | Die Ja/Nein-Karten verkürzen Tippen. Diktat kann über eine vom Nutzer aktivierte Funktion der Bildschirmtastatur erfolgen. Die App nimmt keinen Ton auf | Festgelegt |
| E-102 | 31.12.2026 | Eine durchsuchbare Fotogalerie für das gewählte Objekt anbieten | Fotos an verschiedenen Ebenen sind einzeln schwer zu überblicken | Alle Objekt-, Orts-, Termin- und Kriterienbilder erscheinen in einer Galerie. Suche findet Ortsnamen, Fragen und Bildbeschreibungen; Filter trennt Kriterienfotos von Objekt- und Ortsfotos | Umgesetzt |
| E-103 | 31.12.2026 | Berichtsvorschau und Fotoverweise im Objektpaket sichtbar machen | Vor einer Weitergabe sollen Käufer sehen, welche Inhalte und Bilder im Archiv enthalten sind | ZIP-Vorschau zeigt den Bericht. Nur ausgewählte Bilder werden eingebettet; Markdown und JSON verweisen mit relativen Pfaden darauf. Gerätepfade, lokale Dokumentverweise und nicht gewählte Bilder fehlen | Umgesetzt |
| E-104 | 31.12.2026 | Ja/Nein-Schnellantworten nach einer Antwort ausblenden | Antwort und Schnellantworten gleichzeitig zeigen wirkt doppelt und lädt zu versehentlicher Änderung ein | Auf Karten und im Editor erscheinen Schnellantworten nur bei leerem Antwortfeld. Vorhandene Antworten werden über den Editor geändert | Umgesetzt |
| E-105 | 31.12.2026 | Aufklapppfeile in der mobilen Hierarchie vergrößern | Kleine Pfeile sind schwer zu erkennen und wirken nicht wie ein klarer Bedienhinweis | Bereichs-, Objektstruktur- und Katalogpfeile werden größer dargestellt und erhalten eine 40 dp breite Anzeigefläche | Umgesetzt |
| E-106 | 31.12.2026 | Sichtbare Unterbereiche durch Linien verbinden | Farbstufen allein machen die Eltern-Kind-Beziehung beim Scrollen schwer erkennbar | Senkrechte Linien in den Abständen verbinden aufgeklappte Hierarchiekarten aufeinanderfolgend, ohne zusätzliche Einrückung | Umgesetzt |
| E-107 | 31.12.2026 | Vorfahrenlinien mit jeder Hierarchieebene nach rechts staffeln | Ein einzelner Strich macht bei tiefen Unterbereichen nicht sichtbar, welche übergeordneten Zweige dazugehören | In jedem Abstand bleiben alle Vorfahrenlinien sichtbar; jede Ebene erhält einen zusätzlichen horizontalen Versatz | Umgesetzt |
| E-108 | 31.12.2026 | Gemeinsame Compose-App als Kotlin/Wasm-Webtarget bereitstellen | Die Handyansicht soll auch direkt im Browser erreichbar sein | Neues `wasmJs`-Target mit lokaler Browserakte in `localStorage`, eigener HTML-Hülle und reproduzierbarem Gradle-Build. Web-Dateidialoge für Fotos, Dokumente, Import und Export bleiben eine Lücke | Umgesetzt |
| E-109 | 31.12.2026 | Webausgabe über GitHub Pages aus dem Hauptbranch veröffentlichen | Eine statische Adresse ermöglicht den direkten Browserstart ohne App-Installation | Pages-Workflow baut die Wasm-Ausgabe und veröffentlicht sie bei Änderungen auf `main`; Quellprojekt und Dokumentation liegen im öffentlichen GitHub-Repository | Umgesetzt |
| E-110 | 01.01.2027 | Webansicht und Prüfdialog an die sichtbare Handyhöhe anpassen | Browserleisten überdeckten das untere Hauptmenü; lange Prüfdialoge beanspruchten zu viel Höhe | Web-Hülle nutzt `100dvh`, begrenzt Dokument-Scrollen und berücksichtigt den sicheren unteren Rand. Der Prüfdialog beschränkt seinen scrollbaren Inhalt auf 62 % der verfügbaren App-Höhe, seine Aktionen bleiben sichtbar | Umgesetzt |
| E-111 | 01.01.2027 | Browserakte verlustfrei komprimieren und JavaScript-Speicherfehler abfangen | Große lokale Akten überschreiten die begrenzte `localStorage`-Kapazität; der ungefangene `QuotaExceededError` erscheint als JavaScript-Ausnahme | Mit LZ-String wird JSON vor dem Speichern komprimiert. Unkomprimierte Bestandsakten bleiben lesbar und migrieren beim nächsten erfolgreichen Speichern. Browserfehler werden als verständlicher Speichermangel behandelt, ohne den zuletzt gespeicherten Stand zu überschreiben | Umgesetzt |
| E-112 | 01.01.2027 | Bei verweigertem dauerhaftem Browserspeicher tabintern weiterspeichern und den Verlust klar anzeigen | Auch das Anlegen eines frischen Objekts scheiterte trotz komprimierter Akte | Bei Fehlern in `localStorage` wird `sessionStorage` versucht. Ein Hinweis bleibt sichtbar, dass der Stand beim Schließen des Tabs verloren geht. Ein Versionsparameter am Webbundle fordert nach einem Deploy eine neue Datei statt eines veralteten Browser-Caches an | Umgesetzt |
| E-113 | 01.01.2027 | Standardexport für LZ-String verwenden und E-111 sowie E-112 ergänzen | Der bisherige Adapter erwartete ein zusätzliches Objekt im Modul | Der Adapter nutzt den Standardexport. Der Tab schreibt einen einzigen Wert. Bei einem Fehler beim Lesen des dauerhaften Speichers bleibt dieser für die Sitzung vor Überschreiben geschützt | Umgesetzt |
| E-114 | 01.01.2027 | Pfeile aus E-105 mit Canvas zeichnen | Im Browser fehlen die Dreieckszeichen | Struktur, Katalog, Raumtyp und Protokoll verwenden zwei Linien ohne Schriftabhängigkeit | Umgesetzt |
| E-115 | 01.01.2027 | Katalogkopf verkürzen | Suche und Filter verdrängten Fragen auf kleinen Displays | Bedienelemente bei Bedarf öffnen, Auswahl erhalten und Zuordnung neben der Kennung zeigen | Umgesetzt |
| E-116 | 01.01.2027 | Vollbild in der Web-App anbieten | Mehr Platz für Fragen auf dem Handy | Schalter im Kopf bei verfügbarer Fullscreen API, in der Ortsprüfung anstelle von + Objekt. Der Zustand folgt dem Browser | Umgesetzt |
| E-117 | 01.01.2027 | Kompakte Bedienung aus E-115 auf weitere Hauptbereiche übertragen | Feste Leisten und Aktionen verdrängen Fragen | Inserat und Makler bündeln Suche und Fortschritt, Phasen sind auswählbar. Stift auf Fragenkarten, schmale Fortschrittsanzeige in der Struktur und kompakte Protokollnavigation | Umgesetzt |
| E-118 | 01.01.2027 | E-112 ergänzen und Tab-Stand isolieren | Dauerhafte Akten vor Überschreiben schützen | Speicherstatus, Vergleich vor dem Schreiben, JSON-Sicherung und bestätigter Import mit Strukturprüfung | umgesetzt |
| E-119 | 01.01.2027 | Bildzugriff und Export absichern | Kamerabilder müssen erhalten und abgewählte Bilder privat bleiben | MediaStore lesen, letzte Freigaben nach dem Speichern lösen, ZIP aus gefilterter Kopie erstellen, fehlgeschlagene Ausgaben bereinigen | umgesetzt |
| E-120 | 01.01.2027 | E-117 ergänzen und Navigation, Protokoll und Editor vereinheitlichen | Falsche Zielzeilen und Suchtreffer erschwerten die Prüfung | Gemeinsamer Kopfzeilenversatz, strukturierte Filter mit Suche, Details aufklappen, Ablagehinweis getrennt vom Dateiverweis | umgesetzt |
| E-121 | 01.01.2027 | Regressionstests aktualisieren | Beschriftungen und Abläufe haben sich geändert | Android-Neustart und Desktopprüfungen für Filter, ZIP und Sicherung | geprüft |
| E-122 | 01.01.2027 | E-108 und E-119 um Webfotos ergänzen | Dateiverweise überleben die Auswahl im Browser nicht zuverlässig | JPEG-Kopien bis 2048 Pixel in IndexedDB, lokale Kamera und Bildauswahl, JSON mit Referenzen und ZIP mit gewählten Bildern | umgesetzt |
| E-123 | 01.01.2027 | Kamera auf Mac und Android 8–9 ergänzen | Aufnahme auf allen vorhandenen Targets ermöglichen | AppKit-Systemdialog über mitgelieferten Helfer, älteres Android mit lokaler Zielauswahl | umgesetzt, Gerätetest offen |
| E-124 | 01.01.2027 | E-102 und E-103 erweitern | Fotos vor dem Export unterscheiden und nur im richtigen Kontext zeigen | Vollbild, Miniaturen im ZIP-Dialog, getrennter Objekt- und Ortsbezug, Bereinigung verworfener Verweise | umgesetzt |
| E-125 | 01.01.2027 | Webstart bis zum ersten Compose-Frame sichtbar machen | In Safari blieb bei Startproblemen eine leere Fläche | HTML zeigt Ladestatus, prüft WebAssembly GC und bietet bei Fehlern oder langer Wartezeit erneutes Laden an. Speicherung unverändert | umgesetzt, iPad-Test offen |
| E-126 | 01.01.2027 | Web-Zeichenfläche an die App-Breite aus Design.kt anpassen | Auf dem Tablet beanspruchten leere Seitenränder Grafikspeicher | Maximal 440 CSS-Pixel breit und zentriert. Startfehler bei WebAssembly und Grafik nach Möglichkeit unterscheiden | WebKit geprüft, iPad-Test offen |
| E-127 | 01.01.2027 | Startsignal aus E-125 auf den Zeichenlauf verschieben und alternative Anzeige anbieten | Nach der Ladeanzeige blieb die Seite auf dem iPad leer | ?grafik=2d kopiert das Skiko-Bild nach Zeichenvorgängen auf ein zweites Canvas. Zusätzlicher Grafikaufwand nur auf Wunsch. Eingabe und Speicher bleiben unverändert | lokal geprüft, iPad-Test offen |
| E-128 | 01.01.2027 | HTML-Ansicht als Ausweichweg für E-127 | Die 2D-Kopie blieb auf dem betroffenen iPad ebenfalls leer | Native Formulare ohne ComposeViewport, Canvas oder WebGL. Bestehende Speicherlogik für Objekte, Ortsfragen, Inserat, Makler, Protokoll und JSON. Vollansicht bleibt verfügbar | abgelöst durch E-129 |
| E-129 | 01.01.2027 | Separate HTML-Ansicht aus E-128 entfernen | Nur eine gemeinsame Oberfläche pflegen | Alle Web-Einstiege verwenden wieder Compose. Die lokale Hausakte und der Grafikmodus aus E-127 bleiben erhalten. Die leere Anzeige auf dem iPad ist weiterhin offen | umgesetzt |
| E-130 | 01.01.2027 | E-127 und E-129 um WebKit-Korrektur ergänzen | Weiße Compose-Fläche trotz vorhandener Bedienelemente, siehe [CMP-11109](https://youtrack.jetbrains.com/issue/CMP-11109) | JavaScript ruft den Frame-Callback auf und führt danach gl.flush() auf dem Compose-Kontext aus. Bildpuffer nur auf Wunsch erhalten. Bei WebKit-Updates erneut prüfen | Flush-Verhalten durch E-131 geändert |
| E-131 | 01.01.2027 | E-130 für Scrollen und Grafikübergabe anpassen | WebKit zeichnete beim langsamen Wischen Karten unvollständig, siehe [SKIKO-1230](https://youtrack.jetbrains.com/issue/SKIKO-1230) | Webpack erzeugt für WebKit geschützte Skiko-Aufrufe. Die reguläre Anzeige nutzt den JavaScript-Callback ohne zusätzlichen Flush. Nur der explizite Puffermodus behält ihn. Bei Skiko-Updates neu prüfen | lokal geprüft, iPad-Test offen |
