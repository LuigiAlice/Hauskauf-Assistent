# Hauskauf-Assistent

Projektstart · 30.12.2026 · Deutschland · Planungsstand 0.2

## Offline-Prototyp 0.1

Android und Mac verwenden dieselbe einspaltige Handyansicht. Auf größeren Bildschirmen wird sie mittig angezeigt. Das Browserziel läuft als Kotlin/Wasm und nutzt dieselbe Compose-Oberfläche.

**[Web-App auf GitHub Pages](https://luigialice.github.io/Hauskauf-Assistent/)** · [Projekt auf GitHub](https://github.com/LuigiAlice/Hauskauf-Assistent) · **[Start und Test auf Mac und Android](docs/Start.md)** · **[Einstieg für KI und Entwicklung](AGENTS.md)** · [Build und Neustarttests](docs/Start.md#neu-bauen-und-testen)

Mac und Android speichern die Hausakte getrennt und offline in [journal.json](docs/Start.md#lokale-klartextdatei). Die Datei ist im Klartext lesbar. Die App benötigt dafür weder Passwort noch Schlüsselzugriff. Frühere verschlüsselte Akten bleiben separat und werden nicht importiert.

Ein Objekt mit einem erfundenen Kürzel anlegen und in derselben Ansicht das **Grundstück** aufklappen. Darunter liegen Garten, Haus und weitere Außenbereiche. Im Haus gelangst du über Geschosse und Wohnungen bis zu den einzelnen Räumen. [Hausstruktur vorbereiten](docs/Start.md#hausstruktur-vorbereiten)

Über **+ Objekt** kannst du weitere Häuser anlegen. Die Symbole rechts an jeder Ortsüberschrift öffnen **Prüfen** und **Bearbeiten** direkt. Unter **Objektstruktur** liegt das Grundstück mit den untergeordneten Bereichen und Räumen. Fragen, Befunde, Notizen und Fotos lassen sich jederzeit direkt am Ort erfassen. [Erster Durchlauf](docs/Start.md#erster-durchlauf)

Neue Objekte enthalten alle 30 Bereichstypen und 15 Raumtypen mit passenden Prüffragen. Im [gesamten Prüfkatalog](docs/Start.md#gesamter-prüfkatalog) findest du alle 216 Fragen mit Antworten und Verweisen auf die jeweiligen Orte. Eigene lokale JPEG- und PNG-Dateien lassen sich am jeweiligen Ort verknüpfen und ansehen. [Prüfliste](docs/Start.md#raumtyp-und-prüfliste) · [Fotos](docs/Start.md#fotos-am-ort)

Im **Protokoll** kannst du die gespeicherten Befunde, Notizen und Prüfergebnisse eines Objekts nachlesen und als Text kopieren. Fotos erscheinen als Quellenangaben. [Objektprotokoll](docs/Start.md#objektprotokoll)

**Stand vom 01.01.2027.** Android-APK, Mac-App und Web-App sind gebaut. 28 Desktoptests und beide Android-Durchläufe sind bestanden. Die grafische Mac-Prüfung und physische Kameratests stehen offen. [Abnahme](docs/Implementierungsplan.md#abnahme-der-fotofunktionen)

## Web-App

Die Browserfassung speichert ihre Akte lokal im `localStorage` des jeweiligen Browsers. Sie synchronisiert keine Daten und lädt keine Akte hoch. Der Web-Build entsteht mit `./gradlew :app:wasmJsBrowserDistribution`. Die [Web-App auf GitHub Pages](https://luigialice.github.io/Hauskauf-Assistent/) wird aus dem Workflow in `.github/workflows/pages.yml` gebaut und veröffentlicht. Im Protokoll kannst du eine JSON-Sicherung herunterladen und wieder einspielen. Bei einer Warnung zum Tab-Speicher vor dem Schließen sichern. Android, Mac und Web unterstützen Fotoauswahl, Kamera bei verfügbarer Hardware, Vollbild und den ZIP-Bericht mit ausgewählten Fotos. Der Browser speichert Bildkopien lokal in IndexedDB. Dokumentverknüpfungen bleiben den nativen Apps vorbehalten.

## Zielbild für Version 1

Vor der Suche legen private Käufer einmal ihren Finanzrahmen, das Suchgebiet und persönliche Muss- und Wunschkriterien fest. Sie suchen selbst auf Portalen und legen interessante Häuser von Hand an. Die App begleitet die Inseratsprüfung, Vorbereitung, beliebig viele Besichtigungen, Nachbereitung und den Vergleich. Die Entscheidung je Haus bleibt offen, bis der Käufer „Ja, passt zu mir“ oder „Nein, passt nicht zu mir“ wählt.

Version 1 ist vollständig offline und ohne KI geplant. Tipps und Checklisten sind mitgeliefert. Fotos liegen in der Systemgalerie, je Haus in einem eigenen Album oder Ordner. Bestehende Bilder lassen sich gesammelt verknüpfen. Die App speichert nur Verweise und Zuordnungen. Offline sind nur lokal verfügbare und freigegebene Bilder sichtbar. Die Galerie kann unabhängig von der App mit einer Cloud synchronisieren. PDF und [Objekt-ZIP](docs/Produktidee.md#objekt-exportieren) entstehen lokal. Über eine spätere externe Auswertung entscheidet der Nutzer. Die Sammelauswahl bleibt geplant.

## Einstieg

1. [Produktidee und Beispielbesichtigung](docs/Produktidee.md)
2. [Wunsch- und Prüfkatalog mit Fachquellen](docs/Pruefkatalog.md) · [60 Fragen zum Inserat](docs/Pruefkatalog.md#inseratsprüfung) · [120 Fragen zum Rundgang](docs/Pruefkatalog.md#beim-rundgang)
3. [Makler-Checkliste mit 36 Gesprächsfragen](docs/Makler-Checkliste.md) · [Vorher](docs/Makler-Checkliste.md#vor-der-besichtigung) · [Vor Ort](docs/Makler-Checkliste.md#während-der-besichtigung) · [Danach](docs/Makler-Checkliste.md#nach-der-besichtigung)
4. [Datenschutz, Rechte und Freigabe](docs/Leitplanken.md)
5. [Implementierungsplan](docs/Implementierungsplan.md) · [Entscheidungsprotokoll](docs/Implementierungsplan.md#entscheidungsprotokoll) · [Abnahme der Raumlisten](docs/Implementierungsplan.md#abnahme-für-gpt-luna-max)

Der Quellcode liegt in `app` (gemeinsame Logik, Oberfläche und Desktop) und `androidApp` (Android-Einstieg). Die beiden Markdown-Checklisten sind Eingaben des Builds. Die [Projektübersicht](AGENTS.md#einstiegspunkte) verlinkt den Code und erklärt, wie Änderungen dokumentiert werden.
