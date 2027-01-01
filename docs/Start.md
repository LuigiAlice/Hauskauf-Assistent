# Hauskauf-Assistent ausprobieren

Stand 0.1 · Lokaler Prototyp für Android und Apple Silicon · Bitte nur Testdaten verwenden.

[Erster Durchlauf](#erster-durchlauf) · [Fotos im Rundgang](#fotos-am-ort) · [Hausstruktur vorbereiten](#hausstruktur-vorbereiten) · [Raumtyp und Prüfliste](#raumtyp-und-prüfliste) · [Antworten und persönliche Kommentare](#antworten-und-persönliche-kommentare) · [Bauen und testen](#neu-bauen-und-testen)

Die App verwendet überall dieselbe einspaltige Handyansicht. Sie füllt den verfügbaren Platz bis zu einer Breite von 440 dp aus und wird auf größeren Bildschirmen mittig angezeigt. Das Mac-Fenster startet in Handybreite.

Das Hauptmenü bleibt am unteren Bildschirmrand. **Struktur** öffnet die Objekthierarchie, **Katalog** alle 216 Fragen, **Inserat** die hausweite Inseratsprüfung und **Makler** die Gesprächsfragen und **Protokoll** den Bericht zum gewählten Objekt. **Objekt löschen** steht weiterhin am Ende der Objektansicht und wird erst nach Bestätigung ausgeführt.

## Lokale Klartextdatei

Der Prototyp speichert Häuser, Termine, Antworten und Kommentare offline in einer lesbaren Datei namens `journal.json`. Dafür benötigt die App weder ein Passwort noch Zugriff auf den Mac-Schlüsselbund oder Android Keystore. Wer die Datei öffnen kann, kann ihren gesamten Inhalt lesen. Die Schutzeinstellungen des Betriebssystems bleiben unverändert.

**Frühere Akten bleiben separat.** Bei der ersten Nutzung ohne vorhandene JSON-Datei beginnst du mit einer leeren Akte. Die früheren verschlüsselten Dateien und Schlüssel bleiben unverändert. Die App sucht nicht nach alten Akten und bietet keinen Import an. Scheitert das Lesen oder das Einlesen des JSON-Formats, meldet die App den Fehler. Die Datei bleibt erhalten.

## Auf dem Mac

Für einen Probelauf ein separates macOS-Testkonto nutzen. Nach dem [Build](#neu-bauen-und-testen) im Finder die App unter `app/build/compose/binaries/main/app/Hauskauf-Assistent.app` doppelklicken. Sie enthält eine eigene Java-Laufzeit. Das Bundle ist für die Plattform des Build-Rechners bestimmt und nicht für den Vertrieb notarisiert.

Auf dem Mac liegt die Akte unter `~/Library/Application Support/Hauskauf-Assistent/journal.json`. Vor dem Wechsel zwischen App und Entwicklungsstart das erste Fenster schließen.

### Entwicklungsstart

Für den **Entwicklungsstart** im Projektordner `start-mac.command` doppelklicken oder im Terminal ausführen.

```sh
./start-mac.command
```

Der Entwicklungsstart nutzt den Gradle-Wrapper und JDK 21. Mit bereits geladenen Abhängigkeiten funktioniert auch `./start-mac.command --offline`. Nach Codeänderungen das Fenster schließen und erneut starten. Für eine aktualisierte Finder-App das Bundle neu bauen.

## Auf Android

Nach dem [Build](#neu-bauen-und-testen) liegt die Debug-APK unter `androidApp/build/outputs/apk/debug/androidApp-debug.apk`. Sie benötigt Android 8.0 (API 26) oder neuer. Für Entwicklung und Tests einen eigenen Emulator verwenden. In Android Studio den Projektordner öffnen und das Modul `androidApp` starten. Alternativ mit dem Android-SDK und der Seriennummer des gewünschten Testgeräts im Terminal installieren.

```sh
export ANDROID_HOME="${ANDROID_HOME:-$HOME/Library/Android/sdk}"
"$ANDROID_HOME/platform-tools/adb" devices
# SERIAL durch die Kennung des eigenen Testemulators ersetzen.
export HAUSKAUF_TEST_SERIAL='SERIAL'
"$ANDROID_HOME/platform-tools/adb" -s "$HAUSKAUF_TEST_SERIAL" install -r androidApp/build/outputs/apk/debug/androidApp-debug.apk
"$ANDROID_HOME/platform-tools/adb" -s "$HAUSKAUF_TEST_SERIAL" shell am start -W -n de.hauskauf.assistent/de.hauskauf.MainActivity
```

Android speichert `journal.json` im privaten App-Verzeichnis `noBackupFilesDir`. Die Android-App und die Mac-App speichern ihre Daten getrennt. Es gibt keine Synchronisierung.

## Im Browser

Tippe rechts oben auf das Symbol mit vier Ecken, um Vollbild zu öffnen oder zu beenden. Es erscheint in Browsern mit aktivierter Vollbildfunktion. Während der Ortsprüfung erreichst du **+ Objekt** über **Struktur**.

Für Safari auf dem iPad ist [WebAssembly GC ab iPadOS 18.2](https://webkit.org/blog/16301/webkit-features-in-safari-18-2/) erforderlich. Auf Tablets bleibt die App mittig in einer Spalte. Auf Apple-WebKit sind die Korrekturen für eine weiße Zeichenfläche und für verrutschte Karten beim Scrollen automatisch aktiv. Bleibt die Seite weiß, probiere im selben Browserprofil die [Anzeige mit erhaltenem Bildpuffer](https://luigialice.github.io/Hauskauf-Assistent/?grafik=webkit). Sie kann mehr Grafikspeicher benötigen. Der normale Link verwendet wieder die automatische Auswahl.

Beim Öffnen erscheint „Die App wird geladen …“. Nach 20 Sekunden kannst du weiter warten oder **Erneut laden** wählen. Falls der Start fehlschlägt, prüfe die Verbindung und die Inhaltsblocker für diese Website. Lösche keine Websitedaten, da dabei die lokale Hausakte und Fotos verloren gehen können.

Öffne die [Web-App auf GitHub Pages](https://luigialice.github.io/Hauskauf-Assistent/). Sie verwendet dieselbe Struktur, denselben Prüfkatalog und dieselben Fragen. Der sichtbare App-Bereich passt sich der dynamischen Höhe des mobilen Browserfensters an; das Hauptmenü bleibt oberhalb der Browserleiste. Der Prüfdialog begrenzt seine scrollbare Eingabefläche auf die verfügbare Höhe, während **Speichern** und **Abbrechen** erreichbar bleiben. Die Hausakte liegt komprimiert im lokalen `localStorage` des Browsers und ist an Browserprofil und Website-Adresse gebunden. Vorhandenes Klartext-JSON bleibt lesbar und wird beim nächsten erfolgreichen Speichern komprimiert. Falls der Browser dauerhaftes Speichern ablehnt, versucht die App den tabinternen `sessionStorage` und weist sichtbar darauf hin, dass dieser Stand beim Schließen des Tabs verloren geht. Die Akte wird nicht mit Android oder Mac synchronisiert. Prüf- und Akteninhalte werden nicht an GitHub oder einen Server übertragen. Für sensible Testdaten ein separates Browserprofil verwenden. Fotos und ZIP-Berichte sind auch im Web verfügbar. Dokumentverknüpfungen gibt es auf Android und Mac.

**Sicherung im Browser.** Im Protokoll steht der Speicherstatus. Bei einer Tab-Warnung vor dem Schließen eine JSON-Sicherung herunterladen. Auch nach dem Neuladen bleibt der Tab-Stand getrennt. Zum Übernehmen in den dauerhaften Speicher die Datei in einem frischen Tab über **Sicherung einspielen** auswählen und den Austausch der gesamten Akte bestätigen. Sichere den bisherigen Stand vorher separat. Auch beim ersten Start ist das Einspielen möglich. Bearbeite die Akte jeweils nur in einem Tab. Die JSON-Datei enthält Klartext und lokale Verweise. Bewahre sie vertraulich auf.

**Protokoll.** Befunde, offene Punkte und Kosten lassen sich mit der Suche kombinieren. Die ZIP-Vorschau berücksichtigt die Fotoauswahl. Ist ein ausgewähltes Foto nicht lesbar, bricht der Export ab. Stelle den Zugriff wieder her oder wähle das Bild ab.

Für einen lokalen Web-Build JDK 21 und den Projekt-Wrapper verwenden:

```sh
./gradlew :app:wasmJsBrowserDistribution
```

Die statische Ausgabe liegt unter `app/build/dist/wasmJs/productionExecutable`. Der GitHub-Pages-Workflow baut diese Ausgabe bei Änderungen auf `main` und veröffentlicht sie automatisch.

### WebKit-Bildtest auf dem Mac

Nach dem Web-Build die Ausgabe lokal bereitstellen.

```sh
python3 -m http.server 8765 --bind 127.0.0.1 --directory app/build/dist/wasmJs/productionExecutable
```

In einem zweiten Terminal am Projektstamm `swift tests/WebKitStart.swift` ausführen. Der Test verwendet ein leeres, nicht persistentes WKWebView und simuliert ein sichtbares Fenster. Er prüft die Startkarte im Speicher ohne gespeichertes Bildschirmfoto. Danach mit `swift tests/WebKitStart.swift --scroll` den Wischtest starten. Dieser öffnet das Inserat für ein erfundenes Testhaus und prüft nach langsamem Scrollen die Fragenfolge und die sichtbaren Karten. Danach den lokalen Server mit Strg+C beenden.

Für den Vergleich erzwingt `?grafik=frame` die WebKit-Korrekturen ohne zusätzlichen WebGL-Flush, `?grafik=webkit` aktiviert zusätzlich den Bildpuffer und WebGL-Flush und `?grafik=standard` schaltet die Korrektur aus. Auf dem iPad Start, Texteingabe, Scrollen und Drehen mit einem erfundenen Testobjekt prüfen.

## Erster Durchlauf

1. Ein erfundenes **Objektkürzel** eingeben und **Objekt anlegen** wählen. Über **+ Objekt** kannst du jederzeit ein weiteres Haus anlegen. Über den Objektnamen wechselst du zwischen deinen Häusern.
2. **Objektstruktur → Grundstück → Haus → Keller** aufklappen. Rechts in jeder Ortsüberschrift öffnet das Kästchen mit Haken **Prüfen**, der Stift **Bearbeiten**.
3. Über **Prüfen** kannst du jederzeit Fragen beantworten, kommentieren und abhaken. **Nächster Ort** führt zum folgenden Bereich. **Struktur** im Hauptmenü öffnet die Hierarchie wieder beim zuletzt geprüften Ort. Auf Android führt auch die System-Zurück-Taste dorthin.
4. Über **Befund und Notiz** am Keller zum Beispiel „Muffiger Geruch“ und „Feuchtespuren“ gemeinsam auswählen und „Wand links“ als Notiz speichern. Die Befunde und die Notiz erscheinen direkt am Ort. Im Bad stehen beispielsweise beschädigte Fugen oder auffällige Lüftung zur Auswahl.

## Hausstruktur vorbereiten

Der Pfeil zeigt bei geschlossenen Bereichen nach unten und bei geöffneten nach oben.

Die aufklappbare **Objektstruktur** enthält das Grundstück und die übrigen obersten Orte. Die vergrößerten Pfeile zeigen gut sichtbar, welche Bereiche sich öffnen lassen. Kurze senkrechte Linien verbinden sichtbare Unterbereiche. Bei tieferen Orten bleiben alle Vorfahrenlinien sichtbar und rücken stufenweise nach rechts. Jede Ortsüberschrift nennt **Bereich** oder **Raum** und den gewählten Typ. Räume haben eine eigene Farbe und bilden die Endpunkte der Hierarchie. Unter **Grundstück** liegen unter anderem **Garten** und **Haus**. Der Garten enthält Terrasse und Schuppen. Das Haus enthält unter anderem Keller, Erdgeschoss, Obergeschoss und Dachgeschoss. Unterorte nutzen die volle Breite; die Farbstufen helfen, Ebenen auseinanderzuhalten. Oben zeigt ein anklickbarer Pfad den gerade sichtbaren Ort und passt sich beim Scrollen an. Tippe auf einen übergeordneten Namen, um dorthin zu springen. Der Pfad zum vorbereiteten Bad lautet **Grundstück → Haus → Erdgeschoss → Wohnung → Bad**. Die Vorlage für neue Objekte enthält alle 30 Bereichstypen und alle 15 Raumtypen. Vorhandene Objekte behalten ihre bisherigen Orte.

- Das **Ordnersymbol mit Plus** legt einen Unterbereich an, etwa ein weiteres Geschoss unter dem Haus. Wähle dazu den Bereichstyp **Geschoss** und einen Namen wie „Zweites Obergeschoss“. Unter demselben Geschoss kannst du mit dem **Türsymbol mit Plus** etwa „Schlafzimmer Nord“ und „Schlafzimmer Süd“ anlegen und beiden den Raumtyp **Schlafzimmer** geben.
- **Bearbeiten** ändert Namen, Typ und übergeordneten Ort. Beim Verschieben folgen Unterorte und Einträge ihrer bisherigen Orts-ID. Räume sind die letzte Ebene der Struktur.
- **Bearbeiten → Aus der Struktur entfernen** blendet einen Ort samt Unterorten aus. Antworten, Befunde und Fotoverweise bleiben gespeichert. Unten in der Objektansicht kannst du unter **Entfernte Orte anzeigen** einen Ort wiederherstellen. Wenn am ursprünglichen Platz inzwischen ein gleichnamiger Ort liegt, gib diesem zuerst einen anderen Namen.
- Vorhandene Akten öffnen mit ihrer bisherigen Struktur. In einer älteren flachen Akte kannst du zuerst einen obersten Bereich vom Typ „Grundstück und Garten“ anlegen und vorhandene Orte über **Bearbeiten → Übergeordneter Ort** darunter verschieben.

## Raumtyp und Prüfliste

Das Symbol **Prüfen** rechts am Ort öffnet passende und zusätzlich zugeordnete Fragen. Gibt es für einen Ort keine Typvorschläge, bleibt die vollständige Rundgangsfragenliste erreichbar. Die Rückkehr **Zur Objektstruktur** steht in der oberen Leiste. Bei mehreren Häusern kannst du dort auch das Objekt wechseln; der Wechsel öffnet die Struktur des anderen Hauses. Ortspfad und Fortschritt sind in einer Zeile zusammengefasst. **Voriger Ort** und **Nächster Ort** wechseln entlang der Objektstruktur. Den Raumtyp kannst du mit dem Stift am Ort ändern.

Der Rundgang umfasst 120 Fragen. Der Gesamtkatalog enthält zusätzlich 60 Inseratsfragen und 36 Maklerfragen. Wenn am Ort eine Frage fehlt, suche sie über **Katalog** und wähle unter **Orten zuordnen** den passenden Ort. Sie erscheint dort unter **Zusätzlich zugeordnet**. Beim Abwählen einer Zuordnung bleiben vorhandene Ergebnisse am Ort.

Fragen zum Alter wichtiger Bauteile findest du im **Inserat** zu Dach, Fenstern, Modernisierung, Dämmung, Wärmeerzeuger sowie Elektrik und Wasserleitungen (I37–I39, I44, I47 und I49). Im Rundgang fragen R25, R50, R65, R78, R82 und R86 nach Einbau- oder Erneuerungszeitpunkten für Dämmung, Fenster, Leitungen, Heizung und Stromkreise. R94 fragt nach dem Inbetriebnahmejahr des Speichers. Wo möglich, Jahr und Umfang anhand von Unterlagen festhalten.


## Gesamter Prüfkatalog

**Suche & Filter** öffnet die Auswahl. **Fertig** blendet sie aus und behält die Auswahl. **Zurücksetzen** zeigt wieder alle Fragen.

Über **Katalog** im Hauptmenü öffnest du den gesamten Prüfkatalog. Jede der 216 Fragen erscheint einmal. Wurde sie an mehreren Orten beantwortet, stehen darunter die gespeicherten Einträge getrennt nach Bereich oder Raum mit vollständigem Ortspfad. **Zum Ort** öffnet die entsprechende Stelle in der Hierarchie. Einträge zu entfernten Orten behalten ihren Pfad und sind als entfernt markiert.

**Mit Einträgen** zeigt Fragen mit Haken, Text, Prüfergebnis oder Quellenhinweis. **Beantwortet** zeigt Fragen mit einer Antwort oder einem festgehaltenen Prüfergebnis. **Ohne Antwort** hilft dir, noch offene Fragen zu finden. Das Suchfeld durchsucht Kennungen, Fragen, Ortspfade und gespeicherte Angaben. Hausweite Einträge und frühere Besichtigungsergebnisse sind entsprechend gekennzeichnet.

## Fotos am Ort

Öffne **Objektfotos** in der Struktur oder **Fotos** in einem aufgeklappten Bereich oder Raum. Für ein Foto zu einer einzelnen Frage öffne den Stift an der Frage. Bestätige jeweils die Erlaubnis und wähle ein JPEG oder PNG aus oder tippe auf **Mit Kamera aufnehmen** bzw. **Kriterium fotografieren**. Beim Kriterium abschließend **Speichern** antippen. Ein Tipp auf das Vorschaubild öffnet die Vollbildansicht. Die Zuordnung bleibt auf den gewählten Ort oder das gewählte Kriterium beschränkt.

- **Web** speichert eine JPEG-Kopie mit höchstens 2048 Pixeln an der langen Seite in IndexedDB. Sie ist an dieses Browserprofil und die Website gebunden. Fotozugriff benötigt freien Browserspeicher. Auf dem Handy entscheidet der Browser, ob er direkt die Kamera oder eine Auswahl öffnet. Am Desktop benötigt die Live-Vorschau eine Kamerafreigabe und HTTPS oder localhost. Im Browser aufgenommene Fotos liegen eventuell nur in der Web-App. Vor dem Löschen von Websitedaten, Entknüpfen oder Ersetzen einer Akte die gewünschten Bilder als ZIP sichern. Die letzte Entknüpfung kann die Browserkopie löschen.
- **Android** verwendet ab Android 10 den Bilderordner Hauskauf-Assistent. Unter Android 8 und 9 zuerst den lokalen Speicherort wählen.
- **Mac** nutzt den Systemdialog zur Aufnahme und legt JPEGs unter Bilder/Hauskauf-Assistent ab. Zum Bauen sind die Xcode Command Line Tools erforderlich.

Android und Mac behalten die Originale beim Entknüpfen. Die App lädt keine Bilder hoch. Galerie- oder Verzeichnissynchronisierung kann unabhängig davon aktiv sein.

Im Objektbereich öffnet **Alle Fotos** die Galerie dieses Hauses. Suche nach Ortsname, Frage oder Bildbeschreibung und filtere zwischen Objekt-/Ortsfotos und Kriterienfotos.

## Antworten und persönliche Kommentare

Bei **Inserat** und **Makler** öffnet **Suche** das Suchfeld. **Fertig** erhält den Suchbegriff, **Zurücksetzen** entfernt ihn. Tippe bei **Makler** auf die aktuelle Phase, um zwischen **Vorher**, **Vor Ort** und **Danach** zu wechseln. Im Protokoll öffnet **Suche & Filter** die Auswahl.

Bei unbeantworteten Ja/Nein-Fragen kannst du **Ja** oder **Nein** direkt auf der Fragenkarte speichern. Sobald eine Antwort vorhanden ist, verschwinden diese Schnellantworten. Zum Ändern öffnest du den Stift rechts oben. Im leeren Antwortfeld des Editors stehen Ja/Nein-Schnellantworten bereit, auch bei Frageanfängen wie **Muss …?** und **Soll …?**. Bei Auffälligkeiten kannst du Dringlichkeit, grobe Kosten und eine empfohlene Fachprüfung festhalten. So könnte ein Eintrag zu R61 im Bad des Erdgeschosses aussehen.

| Feld | Beispiel | Wirkung |
|---|---|---|
| Antwort | Fenster zum Hof | Festhalten, was du erfahren hast |
| Mein Kommentar | Beim nächsten Besuch auf Straßenlärm achten | Eigene Überlegung, auch ohne Antwort möglich |
| Prüfergebnis | Unklar | Eigene Einschätzung, getrennt von der Antwort |
| Herkunft | Verkäufer oder Makler | Festhalten, von wem die Angabe stammt |
| Quelle oder Beleg | Exposé, Seite 3 | Kurzer Verweis auf Unterlage oder Gespräch |
| Haken an der Frage | Bleibt vorerst leer | Markiert nur, dass du die Frage bearbeitet hast |

Als Prüfergebnis kannst du **Unauffällig**, **Auffällig**, **Unklar**, **Nicht zugänglich** oder **Entfällt** wählen. Ein Haken bedeutet nicht automatisch „unauffällig“. Die Herkunft kann **Selbst beobachtet**, **Verkäufer oder Makler**, **Unterlage**, **Fachperson** oder eine sonstige Quelle sein. **Speichern** übernimmt alle Angaben. Über den Stift lässt sich jedes Feld ändern oder leeren. **Abbrechen** verwirft die aktuellen Änderungen. Beim Makler bedeutet der Haken „gefragt“.

Mit **Offenen Punkt nachhalten** ergänzst du, was noch fehlt, wer es klärt und bis wann. Markiere die Nachverfolgung später als abgeschlossen. Die Angaben erscheinen beim Kriterium und im Protokoll; offene Punkte stehen außerdem im Kaufüberblick.

In der Hierarchie stehen **Bearbeitete Prüfkriterien** direkt unter dem aufgeklappten Ort. Dort siehst du die Frage, ihren Hakenstatus und alle gespeicherten Antworten und Kommentare. Kriterien mit Haken oder Text erscheinen automatisch. Hausweite Einträge findest du unter **Bearbeitete Prüfkriterien zum Objekt** am Ende der Struktur. Über den **Stift rechts oben auf der Karte** änderst du Haken, Antwort und Kommentar direkt. I22 („Liegt eine nachvollziehbare Wohnflächenberechnung vor?“) findest du unter **Inserat → Wohnfläche und Grundriss**. Nach dem Bearbeiten erscheint sie in der Struktur unter den hausweiten Einträgen.

Antworten, Prüfergebnis, Herkunft, Haken und Kommentare werden direkt am jeweiligen Ort gespeichert. Frühere Besichtigungseinträge behalten diese Angaben und bleiben unter **Frühere Besichtigungsergebnisse** erreichbar. **Ändern** öffnet einen bisherigen Eintrag in seinem ursprünglichen Termin.

**Inserat** und **Makler** im Hauptmenü führen zu hausweiten Einträgen. Zusätzlich zugeordnete Inserat- oder Maklerfragen bearbeitest du direkt in der Prüfliste des betreffenden Orts. Das Hauptmenü führt direkt zu den hausweiten Listen. **Befund und Notiz** gilt für den gesamten Ort. Bei einer reinen Notiz kannst du die Befundauswahl frei lassen.

## Objektprotokoll

**Protokoll** im Hauptmenü öffnet den Bericht zum ausgewählten Objekt. Der Kaufüberblick zeigt den Objektsteckbrief, die Unterlagenliste, persönliche Muss-Kriterien, Befunde, offene Klärungen und erwartete Arbeiten. Unterlagen lassen sich als **Fehlt**, **Angefordert**, **Vorhanden** oder **Geprüft** markieren. Du kannst lokale Dateien oder Fundstellen verknüpfen. Kostennotizen lassen sich einem Ort und einer Frage zuordnen. Bei Prüfeinträgen stehen Frage und Antwort im Vordergrund; Ergebnis, Bearbeitungsstatus und Ort sind kleinere Randangaben. **Befunde** und **Offene Klärungen** erscheinen getrennt. Suche sowie Filter für **Auffälligkeiten** und **Offene Punkte** grenzen den Bericht ein. Über **Objekte vergleichen** siehst du die Steckbriefdaten und den Prüfstand nebeneinander.

Oben bleibt die Abschnittsnavigation sichtbar. Sie zeigt den gerade sichtbaren Abschnitt. Tippe auf **Springen**, um direkt zum Kaufüberblick, einem Ort, einem früheren Termin oder Rückfragen zu wechseln. Die Abschnittsliste lässt sich bei vielen Einträgen scrollen.

Im **Gesamten Prüfkatalog** sind Fragen nach Themenabschnitten gruppiert. Tippe auf einen Abschnitt, um seine Fragen auf- oder zuzuklappen. Die Abschnittszeile zeigt, wie viele Fragen bereits beantwortet sind. Suche und Filter begrenzen die angezeigten Fragen.

Der Bericht fasst Prüfkriterien, Antworten, Kommentare, Prüfergebnisse, Herkunft, Befunde, Notizen und Rückfragen nach Ort zusammen. Eine Rückfrage lässt sich in der Objektstruktur über **Rückfragen** bearbeiten: ergänze, was noch fehlt, wer es klärt und bis wann. Hausweite Einträge und frühere Besichtigungen erscheinen getrennt. Auch erhaltene Einträge entfernter Orte bleiben lesbar.

Die Protokollansicht zeigt die Thumbnails einmal je Ort und Besichtigung, nicht unter jedem Kriterium. Im kopierten **Berichtstext** führen **Fotoquellen** die Fotonummer und den Zeitpunkt der Erlaubnis auf. Die Nummer entspricht der Reihenfolge im Fotodialog. Der Text enthält keine Bilddaten, lokalen Pfade oder Gerätekennungen der Fotodateien.

Mit **Text kopieren** erhältst du den Bericht als Klartext. **Markdown kopieren** bereitet ihn für Markdown-Editoren oder eine spätere externe Auswertung auf. **Drucken oder als PDF sichern** öffnet den Druckdialog des Betriebssystems. Über **Hausakte sichern** speicherst du eine lokale JSON-Sicherung. **Sicherung einspielen** ersetzt nach deiner Bestätigung die aktuelle Hausakte. Sicherungen enthalten Foto- und Dokumentverweise, keine Originaldateien.

**Objektpaket als ZIP** erstellt einen Bericht und versionierte JSON-Daten für das aktuell gewählte Haus. Über **Berichtsvorschau anzeigen** kannst du den Inhalt vorher lesen. Das ZIP ist ein Export für ein Objekt. Die Wiederherstellung liest eine JSON-Sicherung der gesamten Akte, die nur Bildverweise enthält. Fotos sind zunächst abgewählt. Du kannst einzelne Bilder auswählen; sie werden verkleinert, korrekt ausgerichtet und ohne Quellmetadaten eingebettet. Nicht gewählte Fotos und Dokumentverweise fehlen. Das ZIP ist unverschlüsselt und enthält weiterhin deine Notizen, Kontakte und Finanzangaben. Prüfe es vor einer Weitergabe.

## Neu bauen und testen

### Voraussetzungen

Vom Hauptordner mit `settings.gradle.kts` und `gradlew` aus arbeiten. Die [Projektübersicht](../AGENTS.md) verlinkt die Quellen. Für die Mac-App wird macOS benötigt. Der dokumentierte Lauf erfolgte auf Apple Silicon. Die Android-App läuft auf Geräten und Emulatoren ab API 26.

- Ein vollständiges JDK 21 mit `jpackage` und `jlink` verwenden. Das JVM-Ziel im Projekt ist 17. Der [Wrapper](../gradle/wrapper/gradle-wrapper.properties) liefert Gradle 9.6.1. Die [Plugin-Versionen](../settings.gradle.kts) sind Kotlin 2.4.20, Compose Multiplatform 1.11.1 und Android Gradle Plugin 9.1.1.
- Im Android SDK Manager die SDK-Plattform 36, die passenden Build-Tools und Platform-Tools mit `adb` installieren. Für den Oberflächentest im Device Manager einen eigenen leeren Telefonemulator anlegen und starten. Erprobt ist API 34. Das Systemabbild passend zur Rechnerarchitektur wählen.
- Auf macOS die Umgebung wie folgt setzen. Bei abweichendem SDK-Pfad vorher `ANDROID_HOME` auf die eigene Installation setzen. Auf anderen Entwicklungsrechnern `JAVA_HOME` und `ANDROID_HOME` direkt auf die entsprechenden Installationen setzen und den Mac-Paketschritt weglassen.

```sh
export JAVA_HOME="$(/usr/libexec/java_home -v 21)"
export ANDROID_HOME="${ANDROID_HOME:-$HOME/Library/Android/sdk}"
export PATH="$JAVA_HOME/bin:$ANDROID_HOME/platform-tools:$PATH"
```

### Erster Build und Offline-Betrieb

In einer frischen Arbeitskopie müssen neben beiden Modulen auch der Gradle-Wrapper mit `gradle/wrapper/gradle-wrapper.jar` und die beiden Markdown-Kataloge vorhanden sein. Beim ersten Lauf mit Netz lädt der Wrapper die Distribution und Gradle lädt die Abhängigkeiten. Der Katalog wird automatisch erzeugt. Android und Mac arbeiten offline; die Browserausgabe wird als statische Dateien ausgeliefert und speichert Nutzdaten lokal im Browser.

```sh
./gradlew --console=plain :app:desktopTest :androidApp:assembleDebug :androidApp:assembleDebugAndroidTest :app:createDistributable :app:wasmJsBrowserDistribution
```

Mit vorhandener Distribution, vollständigem Cache für diese Aufgaben und lokal installiertem SDK funktioniert der geprüfte Offline-Aufruf. Bei fehlenden Abhängigkeiten den ersten Lauf mit Netz nachholen.

```sh
./gradlew --offline --console=plain :app:desktopTest :androidApp:assembleDebug :androidApp:assembleDebugAndroidTest :app:createDistributable
```

Die beiden APK-Aufgaben bauen App und Testpaket. Android trägt `versionName = "0.1.0"`, das Mac-Bundle `packageVersion = "1.0.0"`. Beide Pakete gehören zum Prototyp 0.1. Die Paketnummern sind unabhängig vom geplanten Funktionsumfang der Version 1 und vom Dateiformat. Der Android-Test läuft anschließend separat. Die JVM-Tests verwenden Speicherobjekte und temporäre Verzeichnisse. Für einen erneuten Testlauf unabhängig vom Gradle-Aufgabenstatus genügt der folgende Befehl.

```sh
./gradlew --offline --console=plain --rerun-tasks :app:desktopTest
```

Die XML-Berichte liegen unter `app/build/test-results/desktopTest/`. APKs, Mac-Bundle, Berichte und generierte Quellen unter den jeweiligen `build/`-Verzeichnissen sind lokale Ausgaben. Sie können beim Neuaufbau entfallen.

### Android-Test mit Prozessneustart

Nur den eigenen Testemulator verwenden. `adb devices` zeigt seine Kennung. Mit `export HAUSKAUF_TEST_SERIAL='SERIAL'` diese Kennung anstelle von `SERIAL` für die folgenden Befehle setzen. Die eigene Variable verhindert, dass ein voreingestelltes Android-Gerät als Testziel dient. Der Test schreibt in die Akte der installierten Debug-App. Er verwendet ein erfundenes Haus und behält es für den zweiten Durchlauf. Zwischen den Durchläufen die App installiert lassen und ihre Daten erhalten.

```sh
(
  set -eu
  testSerial="${HAUSKAUF_TEST_SERIAL:?Kennung des isolierten Testemulators setzen}"
  testName="Test-$(date +%s)"
  adb -s "$testSerial" install -r androidApp/build/outputs/apk/debug/androidApp-debug.apk
  adb -s "$testSerial" install -r -t androidApp/build/outputs/apk/androidTest/debug/androidApp-debug-androidTest.apk
  for reopen in false true
  do
    adb -s "$testSerial" shell am force-stop de.hauskauf.assistent
    result="$(adb -s "$testSerial" shell am instrument -w \
      -e testHouse "$testName" -e reopen "$reopen" \
      de.hauskauf.assistent.test/androidx.test.runner.AndroidJUnitRunner)"
    printf '%s\n' "$result"
    printf '%s\n' "$result" | grep -Fq 'OK (1 test)'
  done
)
```

Der [WorkflowTest](../androidApp/src/androidTest/kotlin/de/hauskauf/WorkflowTest.kt) erwartet beim ersten Durchlauf eine leere Testinstallation. Er legt zwei Objekte an, prüft deren getrennte Antworten, ergänzt ein Geschoss mit Schlafzimmer, entfernt es und erfasst direkt am Ort einen Kellerbefund sowie R61 im Bad. Der zweite Durchlauf prüft diese Einträge und stellt das Geschoss nach dem Prozessneustart wieder her.

### Lokale Fotoauswahl prüfen

Ein künstliches JPEG oder PNG im sichtbaren Ordner der Testinstallation ablegen. Am Grundstück **Fotos** öffnen, Erlaubnis bestätigen und das Testbild über die Systemauswahl verknüpfen. **Foto ansehen** muss das Bild anzeigen. Die App vollständig beenden und am selben Ort erneut öffnen. Die Vorschau muss weiter verfügbar sein. Anschließend **Entknüpfen** wählen. Das Bild muss im ursprünglichen Ordner erhalten bleiben.

### Mac-Test mit Prozessneustart

Dieser manuelle Nachweis steht noch aus. Finder-App und Entwicklungsstart verwenden beide die Akte des angemeldeten Kontos. Ausschließlich ein isoliertes macOS-Testkonto ohne persönliche Akten verwenden. Das gebaute Bundle darin öffnen und zwei Objekte mit gleichnamigen Räumen anlegen, unterschiedliche Haken, Antworten mit Umlauten und mehrzeilige Kommentare speichern und zwischen den Objekten wechseln. Die App vollständig beenden und im selben Testkonto wieder starten. Den gespeicherten Stand in der Oberfläche mit der dortigen Test-JSON vergleichen. Beim Vergleich keine Akteninhalte in Berichte kopieren.

Die [Abnahme des Stifts auf Ergebniskarten](Implementierungsplan.md#abnahme-des-stifts-auf-ergebniskarten) nennt die aktuellen Prüfergebnisse und die offenen Mac-Nachweise.
