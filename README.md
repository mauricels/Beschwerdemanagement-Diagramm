# Beschwerdemanagement E-Bike: Prozessanwendung (Durchstich)

> Generiert mit Claude (KI). Verantwortlich: `<Name>`

Ein E-Bike-Händler bearbeitet Kundenbeschwerden. Der Ablauf ist in BPMN modelliert und läuft auf der
**CIB seven** Process Engine. Ein **Quarkus**-Service übernimmt Persistenz (MySQL), Messaging
(ActiveMQ Classic), Integration (Apache Camel) und Eventing (Esper).

Fachliche Beschreibung der Modelle, behobene Probleme und Feedback: [ZUSAMMENFASSUNG.md](ZUSAMMENFASSUNG.md)

## Pflichtpunkte und wo sie umgesetzt sind

| Vorgabe | Umsetzung |
|---|---|
| BPMN, prozessgesteuert | 7 ausführbare Modelle in `bpmn/`, deployt in CIB seven |
| Services (REST) | `BeschwerdeResource` (`POST /beschwerden` startet den Prozess) |
| Persistenz | Service-Task **„Beschwerde speichern“** → `BeschwerdeSpeichernHandler` → JPA/MySQL |
| Asynchrone Nachricht aus dem Prozess in eine JMS-Queue (Sende-Aufgabe) | **„Garantieantrag an Hersteller senden“** (Teilprozess 2) → `GarantieantragSendenHandler` → Queue `garantieantrag` |
| Camel: Queue lesen, Content-Based Routing an mehrere Systeme | `GarantieantragRoute`: AKKU → XML-Datei, MOTOR → DB-Tabelle, sonst → JSON-Datei |
| Bidirektionale Transformation JSON ↔ XML | JSON → XML in `GarantieantragRoute`, XML → JSON in `HerstellerAntwortRoute` |
| Backend-Nachricht per Postman oder Datei in eine Queue | Postman → ActiveMQ-REST-API → Queue `hersteller.antwort`, oder XML-Datei in `daten/in/hersteller-antwort` |
| Camel leitet an einen Prozess weiter, der am Nachrichten-Zwischenereignis wartet | `HerstellerAntwortRoute` → Engine-REST `/message` → **„Herstellerentscheidung erhalten“** |
| Eventing (Esper) | `EsperService`: ≥ 3 Beschwerden zum selben Produkt in 24 h → Eskalations-Alarm |

## Architektur

```
                         ┌───────────────────────── CIB seven Run (Docker, :8080) ─────────────────────────┐
  Postman                │  Process Engine + Cockpit/Tasklist      Modelle aus ./bpmn                       │
     │                   │  Hauptprozess ─► Beschwerde aufnehmen ─► Fehler klären ─► Kostenübernahme klären │
     │                   │                                                     │ Sende-Aufgabe  ▲ Nachrichten-│
     │                   │                                                     │ (ext. Task)    │ ereignis     │
     │                   └──────────▲───────────────────────────────▲──────────┼────────────────┼─────────────┘
     │ POST /beschwerden            │ /message (Start)              │ fetchAndLock/complete      │ /message (Korrelation)
     ▼                              │                               │          │                │
┌──────────────────────── Quarkus: beschwerde-service (:8088) ────────────────────────────────────────────────┐
│ resource/   BeschwerdeResource ─► service/ProzessService ────────┘          │                │            │
│ worker/     WorkerStarter (External-Task-Client)                             │                │            │
│               ├─ BeschwerdeSpeichernHandler ─► service/BeschwerdeService ─► MySQL (beschwerde)              │
│               │                            └─► esper/EsperService (Regel: 3 in 24h → Alarm, GET /alarme)    │
│               ├─ GarantieantragSendenHandler ─► JMS queue:garantieantrag                                    │
│               └─ PlatzhalterHandler (übrige Service-/Sende-Aufgaben, nach Meilenstein ersetzen)             │
│ camel/      GarantieantragRoute (CBR)                                                                       │
│               queue:garantieantrag ─► kategorie? ─ AKKU  ─► JSON→XML ─► daten/out/hersteller-akku/*.xml       │
│                                                  ─ MOTOR ─► SQL ─► MySQL (garantieantrag_motor)            │
│                                                  ─ sonst ─► daten/out/hersteller-allgemein/*.json         │
│             HerstellerAntwortRoute                                                                          │
│               daten/in/hersteller-antwort/*.xml ─► XML→JSON ─► queue:hersteller.antwort                     │
│               queue:hersteller.antwort (auch Postman) ─► ProzessService.korreliere(...) ───────────────────┘
└─────────────────────────────────────────────────────────────────────────────────────────────────────────────┘
        ActiveMQ Classic (Docker, :61616 / Konsole :8161)          MySQL 8 (Docker, :3306, DB beschwerdedb)
```

**Warum External Tasks?** Engine (Port 8080) und Anwendung (Port 8088) laufen getrennt, wie in der Vorlesung
empfohlen. Die Engine führt Service- und Sende-Aufgaben nicht selbst aus. Sie stellt sie unter einem *Topic* bereit,
der Quarkus-Worker holt sie per Long Polling ab und meldet das Ergebnis zurück. Prozess und Fachcode bleiben so
lose gekoppelt.

**Korrelation:** Der Service-Task „Beschwerde speichern“ legt die Prozessvariable `beschwerdeId` an. Die
Aufruf-Aktivitäten reichen sie an die Teilprozesse weiter (`camunda:in variables="all"`). Die Herstellerantwort
enthält dieselbe `beschwerdeId`, darüber findet die Engine die wartende Instanz.

### Ordnerstruktur

```
bpmn/                     7 BPMN-Modelle (CIB seven / Camunda-7-Format, ausführbar)
beschwerde-service/       Quarkus-Projekt (Maven Wrapper)
  src/main/java/edu/thi/beschwerde/
    model/                Beschwerde, GarantieantragMotor (JPA); Garantieantrag, HerstellerAntwort (Nachrichten)
    repository/           BeschwerdeRepository (Panache)
    service/              BeschwerdeService (Fachlogik), ProzessService (Engine-REST)
    resource/             BeschwerdeResource, AlarmResource (REST)
    worker/               WorkerStarter + Handler für die External Tasks
    camel/                GarantieantragRoute, HerstellerAntwortRoute
    esper/                EsperService, BeschwerdeEvent
  src/main/resources/application.properties
daten/                    entsteht zur Laufzeit: out/ (Herstellersysteme), in/hersteller-antwort (Backend)
demo/                     Beispiel-XML für die Herstellerantwort
postman/                  Postman-Collection
docker-compose.yml        CIB seven, ActiveMQ, MySQL
```

## Starten

Voraussetzungen: **JDK 17** und **Docker**. Maven ist nicht nötig, das Projekt bringt `mvnw` mit.

**Schnellstart (Windows):** Doppelklick auf **`demo-start.cmd`**. Das Skript sucht ein JDK 17, weicht bei belegtem
Port 8080 auf 8085 aus, startet die Container, wartet auf Engine und DB und startet dann den Service.
Es zeigt außerdem alle URLs an. **`demo-reset.cmd`** setzt alles auf einen frischen Stand zurück
(Prozessinstanzen, DB, Dateien). Vorher den Service mit Strg+C beenden.

Manuell:

```bash
# 1. Infrastruktur starten (Engine, Broker, DB). Die BPMN-Modelle werden automatisch deployt.
docker compose up -d
#    Ist Port 8080 belegt:  ENGINE_PORT=8085 docker compose up -d

# 2. Beschwerde-Service starten (Dev-Modus mit Live-Reload)
cd beschwerde-service
./mvnw quarkus:dev                    # Windows: mvnw.cmd quarkus:dev
#    Engine auf anderem Port:  ENGINE_REST_URL=http://localhost:8085/engine-rest ./mvnw quarkus:dev
#    Ohne MySQL (In-Memory-H2): ./mvnw quarkus:dev -Dquarkus.profile=h2
```

| Oberfläche | URL | Login |
|---|---|---|
| Tasklist / Cockpit | http://localhost:8080/camunda/app/tasklist, …/cockpit | demo / demo |
| CIB seven Webclient (neu) | http://localhost:8080/webapp | demo / demo |
| ActiveMQ-Konsole (Queues) | http://localhost:8161/admin/queues.jsp | admin / admin |
| Beschwerde-Service | http://localhost:8088/beschwerden | – |

Postman: `postman/Beschwerdemanagement.postman_collection.json` importieren. Die Variable `beschwerdeId`
in der Collection auf die ID der gerade bearbeiteten Beschwerde setzen.

## Demo-Ablauf (ca. 5 Minuten)

1. **Beschwerde einreichen:** Postman *1a* (Kategorie AKKU). Antwort: `prozessInstanzId`.
   Im Cockpit erscheint die Instanz. Postman *2* zeigt die gespeicherte Beschwerde mit `id` (Persistenz per Service-Task).
2. **Tasklist** (Filter „All tasks“), Aufgaben der Reihe nach erledigen:
   - *Kundendaten erfassen*, *Kaufbeleg prüfen*, *Fehlerbild dokumentieren*: einfach „Complete“.
     „Fehler klären“ läuft automatisch durch (Service-Tasks, noch Platzhalter).
   - *Gewährleistungsanspruch prüfen*: **nicht** anhaken
   - *Garantiezeitraum prüfen*: **anhaken** (innerhalb)
   - *Garantiebedingungen prüfen*: **anhaken** (Herstellerfreigabe erforderlich)
3. **Sende-Aufgabe und CBR:** Der Garantieantrag liegt jetzt als **XML** in
   `daten/out/hersteller-akku/garantieantrag-<id>.xml` (JSON → XML). Im Cockpit wartet der Teilprozess
   „Kostenübernahme klären“ am Ereignis-Gateway („Herstellerentscheidung erhalten“ oder 30-Tage-Frist).
4. **Backend antwortet:** Postman *5* (Herstellerantwort in die Queue `hersteller.antwort`).
   Camel korreliert die Antwort, der Prozess läuft weiter zur Aufgabe *Herstellerentscheidung prüfen*.
   Das Formular ist mit „Garantie anerkannt“ und dem Kommentar des Herstellers vorbefüllt.
5. **Weitere Routing-Ziele:** Postman *1b* (MOTOR) und *1c* (RAHMEN) senden, in der Tasklist wie in Schritt 2 erledigen.
   - MOTOR → Postman *4* zeigt den Eintrag in der DB-Tabelle `garantieantrag_motor`
   - RAHMEN → JSON-Datei in `daten/out/hersteller-allgemein/`
6. **Antwort per Datei (XML → JSON):** `demo/antwort-beschwerde-2.xml` (beschwerdeId anpassen) nach
   `daten/in/hersteller-antwort/` kopieren. Camel liest die Datei, wandelt sie in JSON um, legt sie in die Queue
   und korreliert sie. Die Datei landet danach in `.verarbeitet/`.
7. **Esper:** Nach 3 Beschwerden zum selben Produkt (1a, 1b, 1c nutzen alle „E-Bike Trekking 500“)
   erscheint im Log `ESKALATION: 3 Beschwerden zum Produkt ...`, und Postman *6* zeigt den Alarm.
   Hinweis: Esper hält Ereignisse nur im Speicher, nach einem Neustart zählt es von vorn.

Danach kann die Instanz bis „Beschwerde abgeschlossen“ weiterlaufen (z. B. *Schadenshöhe einschätzen* ohne Haken,
*Verfügbarkeit prüfen* mit Haken, *Kundenwunsch zum Einbau erfragen* ohne Haken).

## Bekannte Einschränkungen (Stand Meilenstein)

- Die Service- und Sende-Aufgaben außerhalb des Durchstichs (Fehlerspeicher, Kostenvoranschlag, Versicherung, Ersatzteil …)
  erledigt `PlatzhalterHandler`: Er protokolliert sie nur und schließt sie ab.
- Die Engine nutzt ihre eingebaute H2-Datenbank im Container. Nach `docker compose down` sind Prozessinstanzen weg,
  die Fachdaten in MySQL (Volume `mysql-daten`) bleiben erhalten.
- Empfangs-Nachrichten außerhalb des Durchstichs (Kundenentscheidung, Versicherungsantwort, Einbaumeldung, Lieferung)
  sind modelliert, haben aber noch keine Camel-Route. Man kann sie per Engine-REST `/message` testen.

## Kennzeichnung KI-generierter Code

Laut Projektvorgaben gilt: Der überwiegende Teil des Codes wurde von **Claude (KI)** erzeugt, deshalb steht in jeder
Datei „Generiert mit Claude (KI)“. Selbst geschriebene Änderungen markiert ihr so:

```java
// BEGINN eigener Code: <Name>
...
// ENDE eigener Code: <Name>
```

Tragt in jeder Datei unter `Verantwortlich: <Name>` die zuständige Person ein.
