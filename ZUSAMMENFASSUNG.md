# Zusammenfassung, behobene Probleme und Feedback

Stand: sieben Dateien in `bpmn/`, die über Aufruf-Aktivitäten (Call Activities) verknüpft sind. Seit dem Meilenstein-Durchstich liegen sie im CIB-seven-/Camunda-7-Format vor und sind ausführbar (siehe Abschnitt „Technische Umsetzung“). Alle unten aufgeführten Punkte sind im Modell umgesetzt.

## Zusammenfassung

Das Modell beschreibt, wie ein E-Bike-Händler eine Kundenreklamation bearbeitet. Es besteht aus einem Hauptprozess und sechs Teilprozessen.

- **`0_Hauptprozess` (Beschwerdemanagement):** Beschwerde per E-Mail oder Telefon (zwei Nachrichtenflüsse in dasselbe Startereignis) → Beschwerde aufnehmen → Fehler klären (Werkstatt) → Kostenübernahme klären → "Kosten gedeckt?".
  - Nicht gedeckt: Kostenvoranschlag senden und auf die Kundenentscheidung warten (Frist 14 Tage). Bei Annahme geht es in die Reparatur, sonst endet der Prozess ohne Reparatur.
  - Gedeckt: Schadenshöhe einschätzen. Gering führt zur Ersatzteillösung, hoch zu Statusmeldung, Leihrad und Ersatzteilbestellung (parallel) und danach zur Reparatur.
  - Zwei Endereignisse (vorher drei). Lanes: Kundenservice, Werkstatt, Schadensmanagement.
- **`0a_Beschwerde_aufnehmen` (Beschwerdeaufnahme):** Kundendaten erfassen → Kaufbeleg prüfen → Fehlerbild dokumentieren.
- **`1_Fehler_klaeren` (Fehlerklärung):** Fehlerspeicher auslesen → bekannter Fehler? → bekannte Lösung aus der Datenbank auslesen, oder Detaildiagnose und die neue Lösung in der Datenbank speichern.
- **`2_Kostenuebernahme_klaeren` (Kostenübernahmeprüfung):** Gewährleistung (Händler) → Garantie (Hersteller, mit Frist von 30 Tagen und Eskalation) → sonst Versicherung (`2a`).
- **`2a_Versicherungsfall_abwickeln` (Versicherungsfallabwicklung):** Ursache prüfen, melden, auf Antwort warten. Höchstens 3 Erinnerungen (alle 14 Tage), nach 60 Tagen Eskalation.
- **`3_Ersatzteilloesung_festlegen` (Ersatzteilbeschaffung):** Ersatzteil bestellen (`3a`) → Spezialwerkzeug? → Selbsteinbau gewünscht? → Versand mit Anleitung, Einbaumeldung des Kunden oder Rückweg in die Werkstatt.
- **`3a_Ersatzteil_bestellen` (Ersatzteilbestellung):** Verfügbarkeit prüfen → Lager oder Lieferant → Lieferung abwarten (Frist 10 Tage) → Wareneingang prüfen.

## Behobene Probleme

### Formal (BPMN Quick Guide)

- Alle Startereignisse der Teilprozesse haben jetzt Namen.
- Vor jedem verzweigenden Gateway steht eine Aktivität, die die Entscheidung trifft (neu: "Garantiezeitraum prüfen", "Schadenshöhe einschätzen" u. a.).
- Gateways folgen nicht mehr direkt aufeinander. Zwischen Garantie und Herstellerfreigabe liegt "Garantiebedingungen prüfen", zwischen Spezialwerkzeug und Selbsteinbau "Kundenwunsch zum Einbau erfragen".
- Namen ohne Artikel: "Versicherungsantwort abwarten", "Schadenshöhe?".
- Die Pools in den Teil-Dateien heißen nur noch "E-Bike-Händler".

### Modellierung

- Alle Aufgaben haben einen Typ (User, Manual, Service, Send, Receive).
- Gateway-Ausgänge sind nach dem Ergebnis benannt (z. B. "anerkannt/abgelehnt", "gering/hoch").
- In `2_Kostenuebernahme_klaeren` liegt der Hersteller oben und die Versicherung unten, die Nachrichtenflüsse kreuzen keinen Sequenzfluss mehr. Das gilt für alle Dateien (per Skript geprüft).
- ~~Die Dateien sind nicht als ausführbar markiert.~~ Überholt: Für den Durchstich sind alle Modelle ausführbar (siehe unten).

### Fachlich

- Kostenvoranschlag: Der Kunde entscheidet (Frist 14 Tage). Annahme führt in die Reparatur, Ablehnung oder Fristende beendet den Prozess.
- Hersteller: Frist von 30 Tagen, danach "Antrag eskalieren". Versicherung: höchstens 3 Erinnerungen, nach 60 Tagen Eskalation.
- Selbsteinbau: Der Kunde meldet das Ergebnis. Bei Misserfolg wird der Werkstatteinbau vereinbart, ohne Rückmeldung nach 21 Tagen endet der Teilprozess.
- Gesetzliche Gewährleistung (Händler) wird vor der freiwilligen Garantie (Hersteller) geprüft.
- "Fehler klären" liegt jetzt in der Lane Werkstatt.
- Bei hohem Schaden laufen Statusmeldung, Leihrad und Ersatzteilbestellung (parallel) vor der Reparatur.

## Feedback vom Professor (umgesetzt)

| Kritikpunkt | Umsetzung |
|---|---|
| Mehrere Endpunkte in den Teilprozessen, weniger im Hauptprozess | Varianten liegen in den Teilprozessen (z. B. vier Endereignisse in `3`). Der Hauptprozess hat zwei statt drei Enden: "Beschwerde abgeschlossen" (Reparatur oder Selbsteinbau) und "Beschwerde ohne Reparatur abgeschlossen" (Kostenvoranschlag abgelehnt). |
| "Beschwerde eingegangen" detaillieren | Neuer Teilprozess `0a_Beschwerde_aufnehmen`: Kundendaten erfassen, Kaufbeleg prüfen, Fehlerbild dokumentieren |
| Ersatzteile bestellen detaillierter | Neuer Teilprozess `3a_Ersatzteil_bestellen`: Verfügbarkeit prüfen, Lager oder Lieferant, Lieferung abwarten (mit Frist), Wareneingang prüfen |
| Substantive bei Prozessnamen | Fehlerklärung, Kostenübernahmeprüfung, Versicherungsfallabwicklung, Ersatzteilbeschaffung, Ersatzteilbestellung, Beschwerdeaufnahme, Beschwerdemanagement. Aufgaben bleiben Objekt + Verb. |

## Die Box "Kostenübernahme klären"

Die Box hat jetzt die Standardgröße 100 × 80. Im Hauptprozess sind nur noch vier Nachrichtenflüsse zu Hersteller und Versicherung eingezeichnet (je Partner eine Richtung pro Nachricht). Die Erinnerungen an die Versicherung sind in `2a_Versicherungsfall_abwickeln` zu sehen.

## Hinweis

Das Layout der Diagramme wurde per Skript erzeugt und nur rechnerisch geprüft (keine Überlappungen, keine Kreuzung von Nachrichtenflüssen mit Sequenzflüssen). Ein einziger Sequenzfluss kreuzt einen anderen (im Hauptprozess "Einbau nicht erforderlich" und der parallele Join zur Reparatur). Beim ersten Öffnen im Camunda Modeler bitte Beschriftungen bei Bedarf von Hand nachziehen.

## Technische Umsetzung (Durchstich)

- Format von Camunda 8 (Zeebe) auf CIB seven (Camunda 7) umgestellt: `camunda`-Namespace, `isExecutable="true"`, `historyTimeToLive`.
- Neuer Service-Task **„Beschwerde speichern“** im Hauptprozess direkt nach dem Startereignis.
- Nachrichten definiert: `BeschwerdeEingegangen` (Start), `Herstellerentscheidung`, `Kundenentscheidung`, `Versicherungsantwort`, `Einbaumeldung`, `LieferungEingetroffen`.
- Service- und Sende-Aufgaben als External Tasks mit Topic (z. B. `garantieantrag-senden`).
- Gateways: Bedingung auf dem Ja-Zweig, der andere Zweig ist Default-Fluss. Die Werte kommen aus Formularfeldern der User-Tasks
  oder aus Listenern an den Endereignissen der Teilprozesse (`kostenGedeckt`, `deckungszusage`, `einbauWerkstatt`).
- Aufruf-Aktivitäten reichen alle Variablen und den Business Key hin und zurück.
