
> [!IMPORTANT]
> Replace this README with a detailed description of your project, your team, your architecture decisions, and instructions on how to run it.

## Team

Team Leader: Jess Xeni Schäfer

Members: Tom Joost, Felix Wenig, Leon Walger, Emma Depke, Dennis Hockenbrink, Phil Dünnebacke

## Quickstart

Run all Maven modules from the repository root:

```bash
./mvnw verify
./mvnw -pl app spring-boot:run
```

Open the starter application endpoints:

```text
http://localhost:8080/
```

Build the default container image from the repository root:

```bash
docker build -f Dockerfile.java --build-arg MODULE=app .
```

## Running the Project

Run all modules and tests:

```bash
./mvnw verify
```

Run the default Spring Boot application module:

```bash
./mvnw -pl app spring-boot:run
```

Package only the default application module:

```bash
./mvnw -pl app -am package
java -jar app/target/app-1.0.0-SNAPSHOT.jar
```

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

## Software Development Lifecycle

Use the template as the foundation for the full project lifecycle:

1. Capture work with the GitHub issue templates.
2. Discuss scope, acceptance criteria, and responsibilities in the issue.
3. Implement changes on a branch and keep the repository build green with `./mvnw verify`.
4. Open a pull request using the PR template and address review feedback.
5. Merge into `main` only after CI passes for both the Maven build and deployable container builds.
6. Let the release workflow package and publish deployable modules that opt into container publishing.
