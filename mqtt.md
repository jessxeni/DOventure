# MQTT in DOventure

## Was ist ein MQTT Message Broker?

**MQTT** (Message Queuing Telemetry Transport) ist ein leichtgewichtiges Publish/Subscribe-Protokoll, das für die asynchrone Kommunikation zwischen verteilten Systemen entwickelt wurde.

Ein **Message Broker** ist der zentrale Mittelsmann: Er empfängt Nachrichten von Publishern und verteilt sie an alle Subscriber, die ein passendes Topic abonniert haben. Publisher und Subscriber kennen sich dabei **nicht direkt** — sie kommunizieren ausschließlich über den Broker.

```
[App-Backend] --publish--> [MQTT Broker] --deliver--> [MQTT-Subscriber]
               topic: doventure/location/visited
```

### Vorteile gegenüber direkter Kommunikation

| Eigenschaft | Direkte REST-Kommunikation | MQTT |
|-------------|--------------------------|------|
| Kopplung | eng (Absender kennt Empfänger) | lose (nur Broker bekannt) |
| Synchronität | synchron (wartet auf Antwort) | asynchron (fire-and-forget) |
| Skalierbarkeit | ein Empfänger pro Aufruf | beliebig viele Subscriber |
| Ausfallsicherheit | Absender schlägt fehl wenn Empfänger down | Broker puffert Nachrichten |

---

## Architektur in DOventure

DOventure besteht aus **zwei Backend-Systemen**, die primär über den MQTT-Broker kommunizieren:

```
┌─────────────────────┐        ┌─────────────────────┐        ┌─────────────────────┐
│   app (Spring Boot) │        │  Mosquitto Broker   │        │   mqtt (Subscriber) │
│                     │        │                     │        │                     │
│  POST /api/visit    │        │  Topic:             │        │  MqttSubscriber-    │
│       │             │        │  doventure/         │        │  Service            │
│  LocationVisit-     │─publish│  location/visited   │─deliver│                     │
│  Service            │───────>│                     │───────>│  Empfängt Events    │
│       │             │        │                     │        │  und verarbeitet    │
│  ScoreService  +    │        │  Port: 1883         │        │  sie (z.B. Logging, │
│  MqttPublisher      │        │                     │        │  Statistiken)       │
└─────────────────────┘        └─────────────────────┘        └─────────────────────┘
```

**Topic:** `doventure/location/visited`  
**Nachrichtenformat (JSON):**
```json
{
  "userId": 1,
  "mapObjectId": 5,
  "mapObjectType": "PARK",
  "points": 300
}
```

---

## Implementierung

### 1. MQTT-Subscriber (`mqtt`-Modul)

Das `mqtt`-Modul ist eine eigenständige Java-Anwendung, die beim Start eine Verbindung zum Broker aufbaut und alle eingehenden Nachrichten auf dem konfigurierten Topic empfängt.

**`MqttConfig.java`** — zentrale Konfiguration:
```java
public class MqttConfig {
    public static final String BROKER_URL =
            System.getenv().getOrDefault("MQTT_BROKER_URL", "tcp://localhost:1883");
    public static final String TOPIC_LOCATION_VISITED = "doventure/location/visited";
}
```
Der Broker-URL wird aus der Umgebungsvariable `MQTT_BROKER_URL` gelesen, sodass er in Docker oder anderen Deployments ohne Code-Änderung konfiguriert werden kann.

**`MqttSubscriberService.java`** — verbindet sich und verarbeitet eingehende Nachrichten:
```java
public class MqttSubscriberService implements MqttCallback {

    public void start() {
        client = new MqttClient(MqttConfig.BROKER_URL, MqttConfig.CLIENT_ID);
        client.setCallback(this);
        client.connect(options);
        client.subscribe(MqttConfig.TOPIC_LOCATION_VISITED);
    }

    @Override
    public void messageArrived(String topic, MqttMessage message) {
        System.out.println("Received on [" + topic + "]: " + new String(message.getPayload()));
    }
}
```

### 2. MQTT-Publisher im App-Backend (Adapter Pattern)

Das `app`-Backend veröffentlicht Nachrichten, wenn ein Nutzer einen Ort besucht. Die Integration erfolgt über das **Adapter-Entwurfsmuster**, um die Abhängigkeit zur Paho-Bibliothek zu kapseln.

**`MqttGateway.java`** — eigenes Interface (Zielschnittstelle des Adapters):
```java
public interface MqttGateway {
    void publish(String topic, String message);
}
```

**`PahoMqttAdapter.java`** — adaptiert den Paho-`MqttClient` auf `MqttGateway`:
```java
@Component
public class PahoMqttAdapter implements MqttGateway {

    @PostConstruct
    public void connect() {
        client = new MqttClient(brokerUrl, "doventure-app-publisher");
        client.connect(options);
    }

    @Override
    public void publish(String topic, String message) {
        client.publish(topic, new MqttMessage(message.getBytes()));
    }
}
```

### 3. Auslöser: Observer Pattern

Die Verbindung zwischen einem Standort-Besuch und dem MQTT-Publish erfolgt über das **Observer-Entwurfsmuster**. Dadurch ist die Publish-Logik vollständig entkoppelt vom eigentlichen Scoring.

```
POST /api/visit
      │
      ▼
LocationVisitService  ──notifies──> ScoreService     (vergibt Punkte)
      │                  (Observer)
      └──────────────────────────> MqttPublisher     (sendet MQTT-Event)
                         (Observer)
```

**`MqttPublisher.java`** — implementiert `LocationVisitObserver` und wird automatisch benachrichtigt:
```java
@Component
public class MqttPublisher implements LocationVisitObserver {

    @Override
    public void onLocationVisited(LocationVisitEvent event) {
        String payload = String.format(
            "{\"userId\":%d,\"mapObjectId\":%d,\"mapObjectType\":\"%s\",\"points\":%d}",
            event.user().getId(), event.mapObjectId(),
            event.mapObjectType(), event.points()
        );
        mqttGateway.publish("doventure/location/visited", payload);
    }
}
```

Spring sammelt alle Beans, die `LocationVisitObserver` implementieren, automatisch in einer Liste und injiziert sie in `LocationVisitService`. Neue Observer können einfach hinzugefügt werden, ohne bestehenden Code zu ändern (Open/Closed Principle).

---

## Ablaufbeispiel

1. Frontend sendet `POST /api/visit` mit `{ userId: 1, mapObjectId: 5, mapObjectType: "PARK", points: 300 }`
2. `LocationVisitService.visitLocation()` lädt den User und erstellt ein `LocationVisitEvent`
3. Alle Observer werden benachrichtigt:
   - `ScoreService` prüft ob der Ort bereits besucht wurde und schreibt ggf. Punkte in die DB
   - `MqttPublisher` veröffentlicht das Event als JSON auf dem Broker
4. Der Mosquitto-Broker stellt die Nachricht dem `mqtt`-Subscriber zu
5. `MqttSubscriberService.messageArrived()` empfängt und verarbeitet die Nachricht

---

## Lokaler Betrieb

### Mit Docker Compose (empfohlen)
```bash
./build.sh        # Linux/Mac
.\build.ps1       # Windows
```
Docker Compose startet automatisch Mosquitto, beide Backends und das Frontend.

### Manuell (ohne Docker)
Voraussetzung: Mosquitto lokal installiert und gestartet (`mosquitto -v`)

```bash
# Terminal 1 – App-Backend
cd app && mvn spring-boot:run

# Terminal 2 – MQTT-Subscriber
cd mqtt && mvn package -DskipTests && java -jar target/mqtt-1.0.0-SNAPSHOT.jar
```

### Besuch testen
```bash
curl -X POST http://localhost:8080/api/visit \
  -H "Content-Type: application/json" \
  -d '{"userId":1,"mapObjectId":1,"mapObjectType":"OFFICIAL_BUILDING","points":200}'
```
Im Terminal des MQTT-Subscribers erscheint dann die empfangene Nachricht.
