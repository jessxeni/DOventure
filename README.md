# DOventure

**DOventure** ist eine Progressive Web App (PWA), mit der Studierende und Besucher die Stadt
Dortmund spielerisch erkunden. Nutzer entdecken Orte auf einer interaktiven Karte, sammeln beim
Besuch neuer Orte Punkte und schalten Achievements frei.

Das Projekt ist als Multi-Modul-Maven-Repository mit Spring Boot `4.0.6` auf Java `21` aufgebaut.
Es besteht aus zwei Backend-Systemen, die asynchron über einen MQTT-Broker kommunizieren,
einem React-Frontend (PWA)
und einer Datenbank.
GitHub Actions baut das Repository aus der Wurzel-`pom.xml`, sodass beim Umbenennen oder Hinzufügen von Maven-Modulen keine
Workflow-Dateien angepasst werden müssen.

## Team

Team Leader: Jess Schäfer

Members: Tom Joost, Felix Wenig, Leon Walger, Emma Depke, Dennis Hockenbrink, Phil Dünnebacke

## Architektur

Das System ist bewusst in lose gekoppelte Bausteine geteilt:

| Baustein           | Technologie                             | Aufgabe                                                                   |
|--------------------|-----------------------------------------|---------------------------------------------------------------------------|
| `app` (Backend 1)  | Spring Boot, JPA, Spring Security (JWT) | REST-API, Karten-Verwaltung, Score & Achievements, publiziert MQTT-Events |
| `mqtt` (Backend 2) | Standalone Java, Eclipse Paho           | Subscriber, verarbeitet Besuchs-Events unabhängig vom Sender              |
| `frontend`         | React 19, TypeScript, Vite, Leaflet     | PWA mit Kartenansicht, Scoreboard, Achievements und Login                 |
| Broker             | Eclipse Mosquitto 2                     | Vermittelt die asynchrone Kommunikation zwischen `app` und `mqtt`         |
| Datenbank          | H2                                      | Persistiert Nutzer, Orte, Achievements und Scores                         |

Die Entwurfsmuster-Entscheidungen (Factory, Adapter, Observer) sind im folgenden Abschnitt ausführlich begründet.
Die zugehörigen OOD-Klassendiagramme und das Verteilungsdiagramm werden separat abgegeben.

### Zwei Backend-Systeme mit MQTT-Kommunikation

Das Projekt wurde in zwei eigenständige Maven-Module aufgeteilt: app und mqtt.
Di eKommunikation läuft asynchron über den Top  `doventure/location/visited`. 
Das `app`-Backend publiziert ein JSON-Event, wenn ein Nutzer einen Ort besucht.
Das `mqtt`-Backend subscribed auf diesen Topic und verarbeitet die eingehenden Nachrichten unabhängig vom Sender.

### Entwurfsmuster

Im System wurden drei Entwurfsmuster implementiert:
Factory Pattern, Adapter Pattern, Observer Pattern.

#### Factory Pattern

##### Klasse 
`app/src/main/java/com/example/app/map/MapObjectFactory.java`

##### Umsetzung und Begründung

Das System kennt vier Arten von Kartenobjekten (`OfficialBuilding`, `Park`, `Restaurant`, `Sights`, die alle `MapObjectInterface` implementieren. 
Die Factory wird aktuell im Seed-Prozess verwendet, um beim Initialisieren der Datenbank typisierte MapObjects zu erstellen.
Perspektivisch ist die Factory für die Erstellung neuer Kartenobjekte über das Frontend vorgesehen: Wenn Nutzer oder Admins neue Points of Interest anlegen, kann die Factory basierend auf der gewählten Kategorie das passende Objekt instanziieren, ohne dass die Controller-Logik alle konkreten Klassen kennen muss.

Die Factory zentralisiert die Erzeugungslogik an einem Ort. Anstatt `new OfficialBuilding()` an mehreren Stellen im Code zu verstreuen, wird die Instanziierung über `mapObjectFactory.create(MapObjectType.OFFICIAL_BUILDING)` gekapselt. 
Dadurch müssen Änderungen an Konstruktoren oder Initialisierungslogik nur in der Factory vorgenommen werden, nicht in jedem aufrufenden Code. 
Wird ein neuer Typ hinzugefügt (z. B. `MUSEUM`), beschränkt sich die Änderung auf das Enum `MapObjectType` und die Factory – der Seed-Code und andere Nutzer der Factory bleiben unverändert.

#### Adapter Pattern

##### Klassen
`app/src/main/java/com/example/app/mqtt/MqttGateway.java` (Ziel-Interface)
`app/src/main/java/com/example/app/mqtt/PahoMqttAdapter.java` (Adapter)

##### Umsetzung und Begründung
Der `MqttPublisher` muss Nachrichten versenden, aber nicht wissen, welche konkrete MQTT-Bibliothek verwendet wird. Ohne Adapter wäre Paho direkt in `MqttPublisher` eingebunden – ein Wechsel der Bibliothek (z. B. auf HiveMQ Client) würde alle nutzenden Klassen betreffen.

Paho hat eine fremde, inkompatible Schnittstelle (`MqttClient.publish(String, MqttMessage)`) die nicht zur internen Erwartung des Systems passt (`publish(String topic, String message)`). 
Der Adapter macht die externe API mit der internen kompatibel, ohne dass Paho-spezifische Typen (`MqttMessage`, `MqttException) in die Geschäftslogik eindringen.

#### Observer Pattern

##### Klassen
`app/src/main/java/com/example/app/score/LocationVisitObserver.java` (Observer-Interface)
`app/src/main/java/com/example/app/score/LocationVisitEvent.java` (Event-Daten)
`app/src/main/java/com/example/app/score/LocationVisitService.java` (Subject)
`app/src/main/java/com/example/app/score/ScoreService.java` (Observer)
`app/src/main/java/com/example/app/mqtt/MqttPublisher.java` (Observer)

##### Umsetzung und Begründung
Wenn ein Nutzer einen Ort besucht, müssen zwei unabhängige Dinge passieren: Punkte werden vergeben und ein MQTT-Event wird publiziert. Ohne Observer-Muster müsste <code node="[object Object]" >LocationVisitService</code>  beide Services direkt kennen und aufrufen – eine enge Kopplung, die bei jedem neuen Observer (z. B. ein Benachrichtigungsdienst) eine Änderung der bestehenden Klasse erzwingt.

Mit dem Observer-Muster ist `LocationVisitService` offen für Erweiterungen, aber geschlossen für Änderungen (Open/Closed Principle). 
Spring sammelt alle Beans, die `LocationVisitObserver` implementieren, automatisch via Dependency Injection in einer Liste. 
Ein neuer Observer wird einfach als `@Component` hinzugefügt – keine Codeänderung in `LocationVisitService` nötig.


## Quickstart

Gesamtsystem (alle vier Services) mit Docker starten:

```bash
./build.sh          # Linux/macOS
./build.ps1         # Windows (PowerShell)
```

Danach erreichbar:

```text
Frontend:     http://localhost
Backend-API:  http://localhost:8080
H2-Konsole:   http://localhost:8080/h2-console
MQTT-Broker:  localhost:1883
```

Alternativ nur die Maven-Module bauen und testen:

```bash
./mvnw verify
```

## Voraussetzungen

- Java 21
- Docker & Docker Compose (für das Gesamtsystem inkl. Broker und Frontend)
- Node.js ≥ 22.12 (nur für die Frontend-Entwicklung außerhalb von Docker)
- Keine lokale Maven-Installation nötig – das Repository enthält den Maven Wrapper

## Project Structure

```text
DOventure/
├── pom.xml                              # Parent Maven aggregator project
├── docker-compose.yml                   # Multi-container orchestration
├── Dockerfile.java                      # Backend container build
├── Dockerfile.frontend                  # Frontend container build (Nginx)
├── start-docker.sh                      # Docker startup script
│
├── app/                                 # Spring Boot backend module
│   ├── pom.xml
│   └── src/
│       ├── main/
│       │   ├── java/com/example/app/
│       │   │   ├── achievement/         # Achievement & gamification system
│       │   │   ├── security/            # JWT auth & Spring Security config
│       │   │   ├── user/                # User management & authentication
│       │   │   ├── score/               # Scoring engine & location visits
│       │   │   ├── map/                 # Map API & POI management
│       │   │   │   └── objects/         # POI entities (parks, restaurants, sights)
│       │   │   ├── mqtt/                # MQTT messaging integration
│       │   │   └── App.java             # Spring Boot main class
│       │   └── resources/
│       │       └── application.properties
│       └── test/
│           ├── java/
│           └── resources/
│
├── mqtt/                                # Standalone MQTT subscriber module
│   ├── pom.xml
│   └── src/
│       └── main/java/com/example/
│           └── Main.java                # MQTT subscriber main class
│
├── frontend/                            # React PWA (TypeScript + Vite)
│   ├── package.json
│   ├── vite.config.ts
│   ├── tsconfig.json
│   ├── index.html
│   └── src/
│       ├── index.tsx                    # App entry point
│       ├── App.tsx                      # Root component
│       ├── service-worker.ts            # PWA offline support
│       ├── components/                  # React components
│       │   ├── map/                     # Map UI (markers, filters, search)
│       │   └── Footer.tsx
│       ├── types-and-constants/         # TypeScript interfaces & config
│       └── utils/                       # Helper functions (auth, etc.)
│
├── mosquitto/                           # MQTT broker configuration
│   └── mosquitto.conf
│
└── .github/                             # CI/CD pipelines & templates
    └── workflows/
```
