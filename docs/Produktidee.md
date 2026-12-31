# Produktidee und Bedienung

Dieses Dokument beschreibt das Zielbild. Den aktuellen Funktionsumfang zeigt die [Startanleitung](Start.md).

**Passt dieses Haus zu unserem Alltag und unserem Budget? Was müssen wir vor einer Entscheidung noch klären?** Der Hauskauf-Assistent begleitet private Käufer in Deutschland vom ersten Suchwunsch bis zur eigenen Entscheidung über ein Bestandsobjekt. Alle Schritte funktionieren im Flugmodus. Bilder sind dabei nur verfügbar, wenn die Galerie sie lokal und mit den nötigen Rechten bereitstellt. Version 1 enthält alle Tipps, Erklärungen und Checklisten lokal, arbeitet mit festen Regeln und nutzt keine KI.

Der [Wunsch- und Prüfkatalog](Pruefkatalog.md) enthält die einzelnen Fragen, Beispiele und Fachquellen. Der [Implementierungsplan](Implementierungsplan.md) beschreibt Speicherung, Regeln und Abnahme. Für jede Ansicht gelten die [Leitplanken](Leitplanken.md).

Auf Mac und Android liegt die Hausakte als [lokale Klartextdatei](Implementierungsplan.md#klartextspeicherung) im App-Verzeichnis. Wer Zugriff auf die Datei hat, kann ihre Inhalte lesen. Es gibt keine Passwortabfrage oder Schlüsselzugriffe. Frühere verschlüsselte Akten bleiben separat.

## Vor der Suche · Einmal für alle Häuser

1. **Was kann ich mir leisten?** Eigenkapital, dauerhaft tragbare monatliche Gesamtbelastung einschließlich laufender Kosten, angenommenen jährlichen Sollzins in Prozent, Gesamtbudget vor Reserve und gewünschte Reserve eintragen. Das Budget umfasst Eigenkapital und eingeplantes Darlehen. Die App zeigt den einsetzbaren Betrag nach Reserve. Unbekannte Werte dürfen offenbleiben. Die Zinsannahme ist ein Vergleichswert, keine Finanzierungszusage.
2. **Wo möchte ich wohnen?** Suchort mit Umkreis in Kilometern oder ein frei beschriebenes Gebiet wählen, etwa „westlich der Bahn, zwischen Fluss und Stadtwald“. Der Käufer prüft die Lage selbst. Es braucht weder genaue Adresse noch Standortzugriff.
3. **Was suche ich?** Aus Themen wie Lage, Grundriss, Garten, Energie und Einzug einzelne Wünsche auswählen oder eigene formulieren. Themen lassen sich überspringen und später erweitern. Ein leeres Profil ist zulässig.
4. **Was genau zählt?** Für jedes gewählte Kriterium „Muss“ oder „Wunsch“ festlegen. Dazu einen prüfbaren Zielwert mit Einheit, eine Auswahl oder eine eigene Frage hinterlegen. Beispiel „Werktags morgens mit dem Rad höchstens 30 Minuten bis zur Arbeit“. Bei Bedarf festhalten, welcher Nachweis genügt. Kaufpreisgrenze und maximalen Umbauaufwand getrennt erfassen.
5. **Später ändern?** Vor dem Speichern zeigen, welche Häuser neu zu prüfen sind. Neue Kriterien gelten auch für vorhandene Häuser. Alte Bewertungen bleiben mit dem damaligen Ziel nachvollziehbar. Eine Änderung am einzelnen Haus verändert nie das Profil.

## Selbst suchen · Interessante Angebote auswählen

Der Käufer sucht eigenständig außerhalb der App auf Immobilienportalen oder über andere Wege. Erst wenn ein Angebot interessant ist, legt er es von Hand als Haus an. Die App durchsucht keine Portale, liest keine Links aus und übernimmt keine Inserate.

## Vor der Besichtigung · Ein Eintrag je Kaufobjekt

1. **„Haus hinzufügen“** legt mit einem Kürzel eine eigene Akte an. Optional Ort, Haustyp, Preis, Grundstück, Wohnfläche, Zimmer, Baujahr, Heizung, Ausweisart, Energiekennwert mit Einheit und Stand, Nutzung und Verfügbarkeit ergänzen. Pro Angabe Quelle und Datum festhalten. Nur einzelne zulässige Daten von Hand eintragen.
2. **„Passt es zu uns?“** stellt je Kriterium Ziel, Angabe zum Haus, Herkunft und Bewertung nebeneinander. „Offen“ ist der Ausgangspunkt. Passende und abweichende Werte kann die App vorschlagen. Der Käufer bestätigt „erfüllt“ oder „verfehlt“. Eine Aussage bleibt als solche erkennbar. Fehlende geforderte Belege und Widersprüche bleiben offen.
3. **„Inserat prüfen“** führt vor der Terminentscheidung durch die [einzeln abhakbaren Fragen](Pruefkatalog.md#inseratsprüfung). Je Thema eine kurze Gruppe anzeigen. Wer möchte, öffnet die ganze Liste mit Fortschritt und Filter „Noch offen“. „Fehlt“ und „Widerspruch“ gehen in die Fragen an den Anbieter. Persönliche Muss-Punkte stehen zuerst. Danach „Termin anfragen“, „erst Rückfragen“, „zurückstellen“ oder „aussortieren“ intern vormerken.
4. **„Termin vorbereiten“** zeigt zuerst offene Muss-Fragen, dann fehlende Unterlagen und die nächsten organisatorischen Schritte. Termin und gewünschte Zugänge festhalten, Umfeld erkunden, Rückfragen nach Rolle bündeln. Unterlagen können auch ohne vereinbarten Termin angefragt werden. Die App verschickt nichts.

Die [Makler-Checkliste](Makler-Checkliste.md) ist in der Hausakte, im Rundgang und in der Nachbereitung über „Makler fragen“ erreichbar. Sie zeigt zuerst die offenen Fragen der aktuellen Phase, beim Rundgang passend zum Raum. Wer eine Frage abhakt, markiert sie als gestellt. Antwort, Beleg und Frist gehören zur bestehenden Rückfrage. Eine Zusage bleibt bis zur Klärung sichtbar.

## Haus, Bereiche und optionale Räume

Ein Haus steht ganz oben. Darunter können nebeneinander beliebig viele Bereiche liegen, etwa Wohnung EG, Wohnung OG, Einliegerwohnung, Keller, Dachboden, Grundstück, Garten und Garage. „Wohnung“ ist ein Bereichstyp. Jeder Bereich kann direkt geprüft werden und bei Bedarf eigene Räume erhalten. Ein einfacher Keller braucht weder eine zugehörige Wohnung noch einen zusätzlichen Raum.

- **Einfamilienhaus** mit Kürzel anlegen und direkt „Keller“ prüfen. Der vorgeschlagene Keller lässt sich bei der Anlage abwählen.
- **Mehrfamilienhaus** mit zwei Bereichen vom Typ Wohnung anlegen. „Wohnung EG / Bad“ und „Wohnung OG / Bad“ haben eigene Befunde, Listenstände und Rückfragen. Ein gemeinschaftlicher Keller liegt auf derselben Ebene wie die Wohnungen.
- **Folgetermin** mit demselben Haus und denselben Orten beginnen. Die frühere Beobachtung bleibt ihrem damaligen Termin zugeordnet. Neue Befunde erhalten den gewählten Bereich oder Raum als Bezug.

### Passende Fragen für jeden Raum

Name und Typ sind unabhängig. Der Raum „Nord“ kann ein Bad mit Fragen zu Lüftung und Fugen sein oder ein Arbeitszimmer mit Fragen zu Ruhe und Bildschirmlicht. Bei der Anlage und später stehen [15 Raumtypen](Implementierungsplan.md#zuordnung-der-fragen) und „Ohne Typ“ zur Wahl. Die passende Auswahl öffnet sich beim Anlegen mit Typ. Alle 120 Rundgangsfragen bleiben erreichbar. Ein Typwechsel erhält vorhandene Antworten, Kommentare und Haken. Punkte außerhalb der neuen Auswahl bleiben gesondert sichtbar.

Zu jeder Frage kann der Käufer eine **Antwort** und getrennt davon einen **persönlichen Kommentar** speichern. Beides geht auch ohne Haken. Im Rundgang gilt der Eintrag für diesen Ort und diesen Termin. Bei Inserat und Makler ist der Hausbezug voreingestellt. Für einen bestimmten Ort im laufenden Termin kann ein eigener Eintrag hinzukommen. Der Abschluss bewahrt den damaligen Raumtyp. Spätere Änderungen am Raum ändern das frühere Protokoll nicht.

Beispiel im Bad bei R61. „Fenster zum Hof“ ist die Antwort. „Bei Regen noch einmal ansehen“ ist der persönliche Kommentar. Ob der Punkt abgehakt wird, ob ein Ortsbefund vorliegt und ob eine Rückfrage geklärt ist, bleibt jeweils eine eigene Entscheidung. Die [Anleitung](Start.md#antworten-und-persönliche-kommentare) zeigt, wo man diese Angaben wiederfindet.

## Während jeder Besichtigung · Eine Frage auf einmal

Pro Haus sind beliebig viele Termine möglich, auch mehrere am selben Tag. „Fortsetzen“ öffnet den laufenden Rundgang an der letzten Stelle. „Neuer Termin“ beginnt ein eigenes Protokoll und legt offene Fragen, bisher unzugängliche Stellen und fällige Wiedervorlagen aus **allen** früheren Terminen gezielt vor.

1. **„Rundgang starten“** zeigt den Sicherheitshinweis und die persönliche Merkliste. Der empfohlene Weg führt von der Straße über Grundstück und Gebäudehülle durch Wohnräume, Keller und Technik zum Abschlussgespräch. Bereiche sind frei anwählbar. Bei wenig Zeit zuerst die eigenen Muss-Punkte öffnen.
2. **„Was fällt hier auf?“** zeigt eine kurze Beobachtungsfrage mit großen Tasten für „unauffällig“, „auffällig“, „nicht zugänglich“ und „ungeprüft“. „Warum wichtig?“ öffnet Erklärung und sichere Grenzen. Notiz, Messwert und erlaubtes eigenes Foto sind optional. Jede Eingabe wird lokal gespeichert. Wer im Flur steht, kann dort gleich das Kriterium „stufenloser Eingang“ bewerten.
3. **„Bevor du weitergehst“** erinnert beim Bereichswechsel aktiv an übersehene Punkte. Beispiel im Bad „Passt die Türbreite zu deinem Muss? Wo ist die Lüftung?“ Beim Öffnen des nächsten Bereichs erscheinen dessen persönliche Muss-Fragen, frühere Zugangslücken und ein leicht vergessener Prüfpunkt. Die Hinweise erscheinen auch ohne Auffälligkeit.
4. **„Bevor du gehst“** öffnet sich bei jedem Rundgang vor dem Beenden, auch beim Kurztermin. „Fehlt noch ein Muss? Welche Räume waren verschlossen? Wer reicht was bis wann nach?“ Direkt zurückspringen oder mit Wiedervorlage überspringen. Fehlender Zugang und eine bloße Zusage lassen die Frage offen.

## Nach der Besichtigung · Vom Protokoll zur Entscheidung

1. **„Nachbereiten“** trennt den persönlichen Eindruck von Beobachtungen, Aussagen, Schätzungen und Nachweisen. Aus der Merkliste lassen sich Aufgaben für Verkäufer, Makler, Behörde, Bank, Notariat und Fachleute öffnen. Antworten mit Datum ergänzen und prüfen, ob sie die konkrete Frage klären.
2. **„Folgetermin“** beginnt mit den verbliebenen Lücken und den gewünschten Fachprüfungen. Frühere Einträge bleiben daneben lesbar. Neue Erkenntnisse können eine erledigte Frage wieder öffnen.
3. **„Kosten prüfen“** zeigt je Haus Kaufpreis, Nebenkosten, Maßnahmen nach Zeitraum und verbleibenden Spielraum nach Reserve. Unbezifferte Posten stehen direkt an der Teilsumme. Monatliche Belastung und Finanzierungsstand haben eine eigene Zeile.
4. **„Meine Häuser“** zeigt pro Haus Stand, Preis je m² soweit berechenbar und nächste Aufgabe. Im Vergleich stehen alle Häuser unter demselben aktuellen Profil und Budget nebeneinander. Muss und Wunsch haben getrennte Zahlen für erfüllt, offen und verfehlt. Verfehlte Muss-Punkte erscheinen im Wortlaut. Es gibt keine Gesamtnote.
5. **„Entscheidung festhalten“** zeigt offene und verfehlte Muss-Punkte, fehlende Nachweise, ungeprüfte Bereiche, Fachrisiken, Kostenlücken, Finanzierung und Vertragsfragen. Die persönliche Entscheidung steht bei jedem Haus zunächst auf **„Offen“**. Erst der Käufer wählt ausdrücklich **„Ja, passt zu mir“** oder **„Nein, passt nicht zu mir“**. Datum, Gründe und Bedingungen lassen sich festhalten. „Weiter prüfen“ und „zurückstellen“ steuern nur die Arbeit an der Akte. Auch ein aussortiertes Haus erhält kein automatisches Nein. Bei einem Ja bleiben Lücken sichtbar. Die Wahl ist eine persönliche Einschätzung ohne Zusage an Dritte.
6. **„Bericht“** bietet eine lokale PDF-Vorschau mit Stand, Profilzielen, Annahmen und offenen Punkten zum ausgewählten Haus. Optionale Notizen und lokal erreichbare eigene Bilder einzeln auswählen. Bilder sind zunächst abgewählt. Nur bewusste Freigabe über den Systemdialog.
7. **„Objekt exportieren“** erstellt auf Knopfdruck ein lokales [ZIP-Paket](#objekt-exportieren) für das gewählte Haus, unabhängig vom PDF.

## Fotos

1. **Galerie für dieses Haus einrichten.** Jedes Haus bekommt ein eigenes sichtbares Album in Apple Fotos oder einen eigenen Bilderordner unter Android. Beim ersten Fotoeinsatz der Anlage mit neutralem Namen wie „Haus 7K2“ zustimmen. Vorher erklären, dass Aufnahmen außerhalb der App sichtbar sind und je nach Einstellungen von der Galerie in die Cloud synchronisiert werden können. Ohne Zustimmung bleibt das Haus mit Textnotizen nutzbar.
2. **Spontan aufnehmen.** „Foto“ ist jederzeit im Haus und im Rundgang erreichbar. Am Prüfpunkt „Zählerschrank“ öffnet „Foto“ direkt die In-App-Kamera mit dem [Fotohinweis](Pruefkatalog.md#beim-rundgang) „Nur den geschlossenen Stromschrank von außen aufnehmen“. Vor dem Auslösen Ziel und Erlaubnis prüfen. Jede erfolgreiche Aufnahme wird einmal als Original im Galeriealbum oder -ordner gespeichert. Sie ist dort und in der App ansehbar. Aus der Hausansicht reicht der Hausbezug. Im Rundgang kommen automatisch der aktuelle Termin und der gewählte Raum hinzu, am Prüfpunkt auch dieser selbst.
3. **Ohne App besichtigt?** Haus öffnen oder anlegen, „Eigene Bilder verknüpfen“ wählen und viele eigene Standbilder gezielt über die Systemauswahl markieren. Vorschau, Erlaubnis und Ziel prüfen. Auch in mehreren Durchgängen möglich. Die App verknüpft bestehende Originale ohne Duplikate. Wenn möglich, bietet sie zusätzlich die Aufnahme ins Objektalbum an. Erfordert das eine Verschiebung, bleiben die Bilder am bisherigen Ort und sind in der App beim Haus sichtbar.
4. **„Alle Bilder des Hauses“** zeigt die verknüpften Aufnahmen aus sämtlichen Terminen einschließlich Bildern ohne Termin. Nach Termin, Raum und Prüfpunkt filtern. „Noch zuzuordnen“ findet auch teilweise zugeordnete Bilder und zeigt fehlende Angaben. „Nur am Haus“ grenzt weiter ein. In der Galerie separat hinzugefügte Fotos können bewusst nachverknüpft werden.
5. **Einzeln oder als Gruppe zuordnen.** Zum Beispiel den vergangenen Termin „Samstag“ nachtragen, zwölf Kellerbilder gemeinsam diesem Termin und Raum zuweisen, dann zwei davon dem Punkt „Kellerwand“. Termin, Raum und Prüfpunkt lassen sich korrigieren oder leeren. Auch ein falsches Haus kann berichtigt werden. Die Vorschau zeigt wegfallende Zuordnungen. Alte Beobachtungen bleiben beim jeweiligen Haus. Galerieänderungen immer gesondert bestätigen.
6. **Wenn ein Bild fehlt.** Die App hält keine eigene Bildkopie und keine dauerhaften Vorschaubilder. Bei entzogenem Zugriff, externer Löschung oder nur online vorhandenem Original erscheint ein Platzhalter mit den bisherigen Zuordnungen. „Erneut prüfen“, „Zugriff erlauben“, „Neu verknüpfen“ oder „Verknüpfung lösen“ anbieten. Das Verlustrisiko ist bewusst akzeptiert. Wird das Original in der Galerie gelöscht, steht am Prüfpunkt „Zählerschrank“ nur „Bild nicht verfügbar“. Es gibt weder ein altes Vorschaubild noch einen funktionierenden Bildlink. Beobachtung und Notizen bleiben erhalten. Bei vorübergehend fehlendem Zugriff denselben Hinweis zeigen, ohne eine Löschung zu unterstellen. Ohne sichere Galerieablage keine neue Aufnahme als gespeichert melden.
7. **Löschen in der App** entfernt nur Verweise und zugehörige App-Daten. Auch beim Löschen eines Hauses bleiben Originale und Galeriealbum bzw. Ordner bestehen. In der Galerie verwaltet der Nutzer diese selbst.

## Objekt exportieren

1. **Haus prüfen.** „Objekt exportieren“ öffnet die lokale Vorschau mit Kürzel, Stand, Anzahl der Termine und Bilder, offenen Punkten, Budget, Freitexten und geschätzter Größe. Nur dieses Haus und die dafür maßgeblichen Profil- und Budgetstände gehören ins Paket.
2. **Bilder wählen.** Standardmäßig keine. „Alle erreichbaren Fotos dieses Hauses auswählen“ umfasst auch verknüpfte Bilder ohne Termin oder Prüfpunkt. Einzelne Bilder lassen sich wieder abwählen. Die Vorschau zählt ausgewählte, abgewählte und nicht erreichbare Bilder getrennt. Fehlende Bilder neu verknüpfen oder bewusst ohne sie fortfahren. Nur wenn alle verknüpften Bilder enthalten sind, ist der Export auch hinsichtlich der Bilder vollständig.
3. **„ZIP erstellen“** erzeugt lokal eine lesbare Markdown-Übersicht, versionierte JSON-Daten und die gewählten bereinigten Bilddateien mit relativen Pfaden. Die Übersicht erklärt Zuordnungen, offene Fragen und Unsicherheiten. Auch persönliche Kommentare ohne Haken, ortsbezogene Antworten und frühere Raumtypen gehören zum gewählten Haus und sind vor der Weitergabe zu prüfen. Das entpackte Verzeichnis ist ohne App und Internet nutzbar.
4. **Selbst über die Weitergabe entscheiden.** Lokal sichern oder bewusst über den Systemdialog teilen. Wer später eine externe KI nutzen möchte, kann das ZIP selbst hochladen oder das entpackte Verzeichnis mit einem geeigneten Werkzeug auswerten. Vorher Notizen, Budget, Bildinhalte, Erlaubnisse und die Datenverwendung des Anbieters prüfen. Die App hat keine KI-Anbindung und übermittelt nichts selbst. Externe Antworten anhand von Nachweisen und mit Fachleuten prüfen.

## So bleibt die Liste kurz

In „Heute“ und beim Öffnen eines Hauses erscheinen höchstens drei nächste Aufgaben mit einer Gesamtzahl und „Alle anzeigen“. Sicherheitswarnungen stehen immer vor der Liste. Verfehlte Muss-Punkte bleiben separat sichtbar. Fällige Aufgaben, entscheidende Lücken und passende Fragen für die aktuelle Phase haben Vorrang. „Später“ setzt eine lokale Wiedervorlage zum Datum oder Folgetermin. Beim nächsten Öffnen erinnert die App auch ohne Kalenderzugriff oder Push-Dienst. Ein Phasenwechsel löscht nichts.

## Beispiel · Zwei Häuser, ein Profil

| Ziel | Haus A · Birke | Haus B · Bach |
|---|---|---|
| Muss · zwei getrennt nutzbare Wohnbereiche mit eigenem Eingang und geklärter Nutzung | Zwei Eingänge gesehen, Nachweis zur zweiten Wohnung fehlt → offen | Nur ein gemeinsamer Eingang, vor Ort bestätigt → verfehlt |
| Wunsch · Radweg zur Arbeit höchstens 30 Minuten | Morgens 24 Minuten selbst gefahren → erfüllt | Makler schätzt 20 Minuten, eigene Fahrt steht aus → offen |

**Vorher** heißt es bei Birke, Baujahr 1960, die Elektrik sei modernisiert. Die App fragt nach Jahr, Umfang und Prüfunterlagen. Beim Termin werden zweiadrige Leitungen erwähnt. Die Frage „Welche Stromkreise wurden erneuert?“ geht an die Verkäuferseite, die Prüfung an eine Elektrofachkraft. Bis zur Klärung bleiben mögliche Kosten unbekannt. Das Baujahr allein ergibt keine Mängelbewertung.

**Vor Ort** riecht es im Keller muffig. Die App fragt nach Raum, Stelle und sichtbaren Spuren. Ein Messwert bleibt samt Gerät, Skala, Baustoff und Vergleichsstelle erhalten. Ein Wert ohne Einheit wird nicht als Feuchteprozent interpretiert.

**Danach** erscheint „Gab es hier früher Wasserschäden?“ auch nach einem Neustart. Die Antwort „Rohrbruch repariert“ ist eine Aussage. Ein zugesagter Reparaturbeleg bleibt ausstehend. Beim zweiten Termin werden der erste Eindruck und die neue Beobachtung nebeneinander gezeigt. Bis Nutzung und Kosten geklärt sind, prüft der Käufer weiter. Die Entscheidung bleibt „Offen“. Auch beim günstigeren Haus Bach bleibt der gemeinsame Eingang als verfehltes Muss sichtbar.
