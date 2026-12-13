# Demo-Anleitung Meilenstein: Beschwerdemanagement E-Bike

> Schritt für Schritt durch die Live-Demo. Jeder Schritt sagt, **was ihr tut**, **was ihr seht** und
> **was ihr dazu sagt**. Die Dauer ist etwa 12 Minuten, die Vorbereitung 15 Minuten vor dem Termin.

---

## Teil A: Vorbereitung (15 Minuten vor dem Termin)

Die Anleitung gilt für **Windows und macOS**. Wo sich etwas unterscheidet, steht beides da.

### A0. Einmalig: Voraussetzungen installieren (am Vortag!)

| | Windows | Mac (Intel oder Apple Silicon M1–M4) |
|---|---|---|
| JDK 17 | z. B. Temurin 17 von adoptium.net | `brew install --cask temurin@17` |
| Docker | Docker Desktop for Windows | Docker Desktop for Mac (passende Chip-Version wählen) |
| Postman | postman.com/downloads oder `winget install Postman.Postman` | postman.com/downloads oder `brew install --cask postman` |
| Repo | `git clone ...` und `git checkout meilenstein-durchstich` | gleich |

> Mac ohne Homebrew: Homebrew von brew.sh installieren oder JDK und Postman als .pkg/.zip von den Webseiten laden.

### A1. Programme starten
- [ ] **Docker Desktop** starten und warten, bis unten links „Engine running“ steht.
- [ ] **Zurücksetzen:** Doppelklick im Repo-Ordner auf
  - Windows: **`demo-reset.cmd`**
  - Mac: **`demo-reset.command`** (im Terminal alternativ `./demo-reset.sh`)

  Warten, bis „Zurueckgesetzt“ erscheint.
  Damit startet ihr bei Beschwerde **Nr. 1**, ohne alte Testdaten.
- [ ] **Starten:** Doppelklick auf
  - Windows: **`demo-start.cmd`**
  - Mac: **`demo-start.command`** (im Terminal alternativ `./demo-start.sh`)

  Dann ca. 1 Minute warten, bis diese Zeile erscheint:
  ```
  ... Listening on: http://localhost:8088
  ```
- [ ] **Dieses Konsolenfenster offen lassen** (Windows: schwarzes Fenster, Mac: Terminal). Das ist die laufende Anwendung. Ihr könnt es auch für die Demo
      nutzen, weil man darin die Log-Meldungen sieht.
- [ ] Notieren, welchen **Engine-Port** das Skript anzeigt (`Engine-Port: 8080` oder `8085`).
      Unten steht immer `<PORT>`: dort diesen Wert einsetzen.

> **Mac, erster Start:** Meldet macOS „kann nicht geöffnet werden“, im Finder **Rechtsklick → Öffnen → Öffnen**.
> Meldet das Terminal `Permission denied`, einmalig im Repo-Ordner ausführen: `chmod +x *.sh *.command beschwerde-service/mvnw`

> **Wichtig:** Das Startskript nur **einmal** starten. Zwei Instanzen gleichzeitig blockieren sich gegenseitig
> (Port 8088).

### A2. Fenster öffnen und anordnen

| Fenster | Adresse / Datei | Login |
|---|---|---|
| Browser-Tab 1: **Tasklist** | `http://localhost:<PORT>/camunda/app/tasklist` | demo / demo |
| Browser-Tab 2: **Cockpit** | `http://localhost:<PORT>/camunda/app/cockpit` | demo / demo |
| Browser-Tab 3: **ActiveMQ** (optional) | `http://localhost:8161/admin/queues.jsp` | admin / admin |
| **Postman** | Collection „Beschwerdemanagement – Durchstich“ | – |
| **Explorer / Finder** | Repo-Ordner, darin später `daten/` | – |
| **Camunda Modeler** | `bpmn/0_Hauptprozess.bpmn` und `bpmn/2_Kostenuebernahme_klaeren.bpmn` | – |
| **IDE** | `beschwerde-service/src/main/java/edu/thi/beschwerde/` | – |

### A3. Postman prüfen (einmalig)
- [ ] Falls die Collection fehlt: **Import** → `postman/Beschwerdemanagement.postman_collection.json`.
- [ ] Collection anklicken → Tab **Variables**: `engine` = `http://localhost:<PORT>/engine-rest`, `beschwerdeId` = `1`, dann **Save**.

### A4. Kurzer Funktionstest (30 Sekunden)
- [ ] Browser: `http://localhost:8088/beschwerden` zeigt `[]` (leere Liste). Damit laufen App und DB, die Daten sind frisch.
- [ ] Cockpit-Startseite zeigt **7 Prozessdefinitionen**.

---

## Teil B: Die Demo

### Schritt 1: Architektur und Modell zeigen (2 Min.)
- **Tun:** README-Abschnitt „Architektur“ zeigen, danach im Camunda Modeler `0_Hauptprozess.bpmn`.
- **Sagen:**
  - „Die Engine (CIB seven) führt das Modell aus. Unser Quarkus-Service übernimmt Persistenz, Messaging, Integration und Eventing. Er holt sich Service- und Sende-Aufgaben als **External Tasks** ab.“
  - Im Modell zeigen: Start „Beschwerde eingegangen“, Service-Task **„Beschwerde speichern“**, Aufruf von „Kostenübernahme klären“.
  - In `2_Kostenuebernahme_klaeren.bpmn` zeigen: Sende-Aufgabe **„Garantieantrag an Hersteller senden“**, dann Ereignis-Gateway mit Nachrichten-Zwischenereignis **„Herstellerentscheidung erhalten“** und 30-Tage-Timer.

### Schritt 2: Beschwerde einreichen (REST und Persistenz)
- **Tun:** Postman → **1a Beschwerde einreichen (AKKU)** → **Send**.
- **Sehen:** `202 Accepted` mit `prozessInstanzId`.
- **Tun:** Postman → **2 Alle Beschwerden (DB)** → **Send**.
- **Sehen:** Beschwerde mit `"id": 1`, `"status": "EINGEGANGEN"`.
- **Sagen:** „Der REST-Endpunkt startet nur den Prozess. Gespeichert hat der **Service-Task** im Prozess, so wie es der prozessgesteuerte Ansatz vorsieht.“

### Schritt 3: Beschwerde aufnehmen (Tasklist)
- **Tun:** Tasklist → links Filter **„All tasks“** → Aufgabe **Kundendaten erfassen** anklicken.
- **Sehen:** Formular mit Kunde, Produkt, Kategorie, schon befüllt aus dem REST-Aufruf.
- **Tun:** oben rechts **Claim**, dann **Complete**.
- **Tun:** das Gleiche für **Kaufbeleg prüfen** und **Fehlerbild dokumentieren**.

> Ihr müsst jede Aufgabe zuerst mit **Claim** übernehmen, sonst gibt es keinen Complete-Knopf.
> Erscheint die nächste Aufgabe nicht, die Aufgabenliste mit dem Aktualisieren-Symbol neu laden.

- **Sagen:** „Danach läuft ‚Fehler klären‘ automatisch durch. Diese Service-Tasks sind noch Platzhalter.“
  Im Konsolenfenster erscheinen Zeilen mit `[Platzhalter] ... erledigt`.

### Schritt 4: Kostenübernahme prüfen bis zur Sende-Aufgabe
Jeweils **Claim**, Haken wie angegeben, dann **Complete**:

| Aufgabe | Haken |
|---|---|
| Gewährleistungsanspruch prüfen | **leer lassen** (keine Gewährleistung) |
| Garantiezeitraum prüfen | **setzen** (innerhalb der Garantie) |
| Garantiebedingungen prüfen | **setzen** (Herstellerfreigabe erforderlich) |

### Schritt 5: Sende-Aufgabe → JMS → Camel (Content-Based Routing, JSON → XML)
- **Tun:** Explorer/Finder → `daten/out/hersteller-akku/garantieantrag-1.xml` öffnen.
- **Sehen:** der Garantieantrag als **XML** (`<garantieantrag>...`).
- **Tun (optional):** Im Konsolenfenster die Zeilen `Garantieantrag ... in Queue 'garantieantrag' gelegt` und
  `-> Akkuhersteller (XML-Datei garantieantrag-1.xml)` zeigen.
- **Sagen:**
  - „Die Sende-Aufgabe hat den Antrag als JSON **asynchron in die JMS-Queue** gelegt.
  - Die **Camel-Route** liest die Queue und entscheidet nach dem Inhalt, also der **Kategorie**. AKKU geht als XML an den Akkuhersteller.
  - Code dazu: `GarantieantragRoute.java`.“
- **Tun:** Cockpit → **Kostenübernahmeprüfung** → laufende Instanz anklicken.
- **Sehen:** Der Token steht am **Ereignis-Gateway**. Der Prozess **wartet auf die Herstellerentscheidung**.

### Schritt 6: Backend antwortet per Postman → Camel → Prozess
- **Tun:** Postman → **5 Herstellerantwort in JMS-Queue schreiben** (`beschwerdeId` = 1) → **Send**.
- **Sehen:** `Message sent`.
- **Tun:** Cockpit neu laden: Der Token ist weitergesprungen. In der Tasklist erscheint **Herstellerentscheidung prüfen**.
- **Sehen:** Das Formular ist **vorbefüllt**: „Garantie anerkannt“ angehakt, dazu der Kommentar des Herstellers.
- **Sagen:**
  - „Postman simuliert das **Backend des Herstellers** und schreibt in die Queue `hersteller.antwort`.
  - Camel liest die Antwort und **korreliert** sie über die `beschwerdeId` mit dem wartenden **Nachrichten-Zwischenereignis**.
  - Code dazu: `HerstellerAntwortRoute.java`.“
- **Tun:** **Claim**, dann **Complete**.

### Schritt 7: Prozess zu Ende führen
Jeweils **Claim**, Haken wie angegeben, dann **Complete**:

| Aufgabe | Haken |
|---|---|
| Schadenshöhe einschätzen | **beide leer** (Schaden gering, kein Spezialwerkzeug) |
| Verfügbarkeit prüfen | **setzen** (Teil im Lager) |
| Kundenwunsch zum Einbau erfragen | **leer lassen** (Einbau in der Werkstatt) |

- **Sehen:** Die Tasklist ist für diese Beschwerde leer, der Prozess ist bis **„Beschwerde abgeschlossen“** gelaufen.
- **Nachweis im Browser:**
  `http://localhost:<PORT>/engine-rest/history/process-instance?processDefinitionKey=Process_Beschwerdemanagement&finished=true`
  zeigt `"state": "COMPLETED"`.

> Das klassische Cockpit zeigt in der kostenlosen Version **nur laufende** Instanzen. Abgeschlossene
> Instanzen sieht man sicher über die History-URL oben, eventuell auch im Webclient `http://localhost:<PORT>/webapp`.

### Schritt 8: Weitere Routing-Ziele (DB-Tabelle und JSON-Datei)
- **Tun:** Postman → **1b (MOTOR)** → **Send**, dann **1c (RAHMEN)** → **Send**.
- **Tun:** Tasklist: für **beide** Beschwerden die Schritte 3 und 4 wiederholen, also 6 Aufgaben bis „Garantiebedingungen prüfen“.
  Die Aufgaben beider Beschwerden stehen gemischt in der Liste. Einfach alle offenen Aufgaben abarbeiten, die Haken sind bei beiden gleich.
- **Sehen:**
  - Postman → **4 DB-Tabelle garantieantrag_motor**: Die MOTOR-Beschwerde (`beschwerdeId: 2`) steht in der **Datenbank-Tabelle**.
  - Explorer/Finder → `daten/out/hersteller-allgemein/garantieantrag-3.json`: Die RAHMEN-Beschwerde liegt als **JSON-Datei** dort.
- **Sagen:** „Das ist dieselbe Queue, aber drei verschiedene Zielsysteme, je nach Inhalt: Datei als XML, DB-Tabelle, Datei als JSON.“

### Schritt 9: Antwort per Datei (XML → JSON)
- **Tun:** `demo/antwort-beschwerde-2.xml` in den Ordner `daten/in/hersteller-antwort/` **kopieren**.
- **Sehen:**
  - Nach 2–3 Sekunden ist die Datei in den Unterordner `.verarbeitet` gewandert.
  - In der Tasklist erscheint **Herstellerentscheidung prüfen** für Beschwerde 2, diesmal mit „Garantie anerkannt“ **nicht** angehakt.
- **Sagen:** „Das Backend kann auch eine Datei ablegen. Camel wandelt **XML in JSON** um und legt die Nachricht in die Queue. Ab dort läuft dieselbe Korrelation wie bei Postman. Damit ist die Transformation **in beide Richtungen** gezeigt.“

### Schritt 10: Eventing mit Esper
- **Tun:** Postman → **6 Esper-Alarme** → **Send**.
- **Sehen:** `"... ESKALATION: 3 Beschwerden zum Produkt 'E-Bike Trekking 500' in 24h"`. Im Konsolenfenster steht dieselbe Meldung als WARN.
- **Sagen:** „Esper bekommt bei jeder gespeicherten Beschwerde ein Ereignis. Die EPL-Regel zählt in einem **gleitenden 24-Stunden-Fenster pro Produkt** und schlägt ab 3 Beschwerden Alarm.“
  Code dazu: `EsperService.java`, die Regel steht in der Konstante `REGEL`.

### Schritt 11: Abschluss (1 Min.)
- **Sagen**, was noch fehlt:
  - echte Implementierung der Platzhalter-Aufgaben (Fehlerspeicher, Kostenvoranschlag, Versicherung, Ersatzteil),
  - Camel-Routen für die übrigen Nachrichten (Kundenentscheidung, Versicherungsantwort, Einbaumeldung, Lieferung),
  - Engine-Datenbank auf MySQL statt H2.
- Aufteilung im Team nennen (siehe Abschnitt D).

---

## Teil C: Wenn etwas schiefgeht

| Problem | Lösung |
|---|---|
| Start-Skript meldet „docker compose ist fehlgeschlagen“ | Docker Desktop starten, warten, erneut starten |
| Start-Skript meldet „Kein JDK 17 gefunden“ | JDK 17 installieren (siehe A0) oder `JAVA_HOME` auf ein JDK 17 setzen |
| Mac: „kann nicht geöffnet werden, da von einem nicht verifizierten Entwickler“ | Im Finder Rechtsklick → **Öffnen** → Öffnen |
| Mac: `Permission denied` | `chmod +x *.sh *.command beschwerde-service/mvnw` im Repo-Ordner |
| Postman 1a: „Could not send request“ / Fehler 500 | Steht im Konsolenfenster `Listening on: http://localhost:8088`? Sonst warten. Bei `Engine-Fehler`: Variable `engine` bzw. Port prüfen |
| Port 8088 belegt / App startet nicht | Es läuft schon eine Instanz: alle Konsolenfenster schließen, das Start-Skript **einmal** neu starten |
| Aufgabe hat keinen Complete-Knopf | Zuerst **Claim** klicken |
| Nächste Aufgabe erscheint nicht | Aufgabenliste aktualisieren und ca. 5 Sekunden warten (die automatischen Schritte brauchen kurz) |
| Keine XML-Datei in `daten/out/...` | Wurden alle 3 Haken in Schritt 4 richtig gesetzt? Im Cockpit nachsehen, wo der Token steht |
| Postman 5 schickt, aber nichts passiert | `beschwerdeId` in der Collection prüfen. Der Prozess muss **vorher** am Ereignis-Gateway warten (Schritt 5) |
| Esper-Liste leer | Esper zählt nur seit dem letzten App-Start, es braucht 3 Beschwerden zum selben Produkt (1a + 1b + 1c) |
| Gar nichts geht mehr | Konsolenfenster schließen → Reset-Skript → Start-Skript (ca. 2 Min.). Notfalls das **Backup-Video** zeigen |

---

## Teil D: Wer zeigt was (Vorschlag)

| Schritte | Thema | Person |
|---|---|---|
| 1 | Architektur, BPMN, External Tasks | A (Prozess & Engine) |
| 2–4 | REST, Persistenz, Tasklist | B (Services & Persistenz) |
| 5, 8 | Sende-Aufgabe, JMS, Content-Based Routing, JSON → XML | C (Messaging & Routing) |
| 6, 9, 10 | Backend-Antwort, Korrelation, XML → JSON, Esper | D (Integration & Eventing) |
| 7, 11 | Abschluss, offene Punkte | alle |

## Typische Fragen und kurze Antworten
- **Warum External Tasks?** Engine und Anwendung sind getrennt und lose gekoppelt (Ports 8080 und 8088). Der Worker holt die Aufgaben per Long Polling ab.
- **Wie findet die Antwort den richtigen Prozess?** Über Message-Korrelation auf die Prozessvariable `beschwerdeId`.
- **Was passiert ohne Antwort des Herstellers?** Nach 30 Tagen greift der Timer am Ereignis-Gateway, dann folgt „Antrag eskalieren“.
- **Wo ist das Content-Based Routing?** `choice()` in `GarantieantragRoute.java`, entschieden wird nach `kategorie`.
- **Warum asynchron?** Der Prozess wartet nicht auf den Hersteller. Die Queue entkoppelt beide Seiten zeitlich. Die Antwort kommt später als eigene Nachricht.
