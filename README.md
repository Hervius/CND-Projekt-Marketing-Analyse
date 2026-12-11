# CND-Projekt: Marketing- & Analyse-Service

Dieses Repository enthält die Implementierung der Services 7 (Marketing) und 8 (Analyse) für das Modul Cloud-native Development.

## 🏗️ Architektur-Übersicht

### Lokale Entwicklung (Docker Compose)
Das folgende Diagramm zeigt die Architektur mit Docker Compose. nginx fungiert als Reverse Proxy, Kafka für die asynchrone Kommunikation und PostgreSQL für die Persistenz.

```mermaid
graph TD
    %% Client
    User([Browser]) -->|HTTP Port 80| Nginx[nginx Reverse Proxy]

    %% Routing durch nginx
    Nginx -->|/marketing/*| Marketing[Marketing Service<br/>Port 8080]
    Nginx -->|/analyse/*| Analyse[Analyse Service<br/>Port 8080]
    Nginx -->|/*| Marketing

    %% Interne Kommunikation
    Marketing -->|Sendet Events| Kafka[(Kafka Broker)]
    Kafka -->|Empfängt Events| Analyse

    %% Datenhaltung
    Marketing -->|JPA| Postgres[(PostgreSQL Datenbank)]
    Analyse -.->|FakeDaten| FakeDB_A[(Fake Verkaufs Adapter)]

    %% Styling
    classDef container fill:#e1f5fe,stroke:#01579b,stroke-width:2px;
    classDef broker fill:#fff3e0,stroke:#e65100,stroke-width:2px;
    classDef db fill:#e8f5e9,stroke:#2e7d32,stroke-width:2px;
    classDef client fill:#f3e5f5,stroke:#4a148c,stroke-width:2px;
    
    class Nginx,Marketing,Analyse container;
    class Kafka broker;
    class Postgres,FakeDB_A db;
    class User client;
```

### Hexagonale Architektur (Beispiel: Marketing-Service)
Dieses Diagramm zeigt die innere Struktur des Marketing-Services. Der Kern (Domain & Application) ist unabhängig
von der Außenwelt (Adapter).

```mermaid
graph TD
    subgraph "Adapter (Außenwelt)"
        Web[Web Controller<br/>MarketingController]
        DB[Persistence Adapter<br/>PostgresLagerAdapter]
    end

    subgraph "Application (Ports & Use Cases)"
        InPort[Inbound Port<br/>MarketingUseCase]
        Service[MarketingService<br/>Business Logic]
        OutPort[Outbound Port<br/>LagerDatenPort]
    end

    subgraph "Domain (Kern)"
        Model[Produkt<br/>RabattAktion]
    end

    %% Verbindungen
    Web -->|ruft auf| InPort
    InPort -->|implementiert von| Service
    Service -->|nutzt| OutPort
    OutPort -->|implementiert von| DB
    Service -->|nutzt| Model
    DB -->|liest/schreibt| Model

    %% Styling
    classDef adapter fill:#fff3e0,stroke:#e65100,stroke-width:2px;
    classDef app fill:#e1f5fe,stroke:#01579b,stroke-width:2px;
    classDef domain fill:#e8f5e9,stroke:#2e7d32,stroke-width:2px;
    
    class Web,DB adapter;
    class InPort,Service,OutPort app;
    class Model domain;
```

## 🚀 Services

### Service 7: Marketing-Service
*   **Aufgabe:** Verwaltet Rabattaktionen und stellt Produktlisten bereit.
*   **Architektur:** Hexagonale Architektur
*   **Sicherheit:** JWT (OAuth2 Resource Server)
*   **Frontend:** `index.html` (Port 80 via nginx)
*   **Kommunikation:** Sendet Events an Kafka (`rabatt-aktionen`)

### Service 8: Analyse-Service
*   **Aufgabe:** Wertet Verkaufsdaten aus und berechnet Umsätze.
*   **Architektur:** Hexagonale Architektur
*   **Sicherheit:** JWT (OAuth2 Resource Server)
*   **Frontend:** `analyse.html` (Port 80 via nginx)
*   **Kommunikation:** Empfängt Events von Kafka (`rabatt-aktionen`)

## 🛠️ Technologien
*   Java 21, Spring Boot 4.2
*   Docker, Docker Compose
*   nginx (Reverse Proxy)
*   Kafka (Event-Driven Architecture)
*   Kubernetes & Helm (in Planung)
*   GitLab CI/CD (Bauautomatisierung)

## 🏃 Lokale Ausführung

Starte die Anwendung mit Docker Compose:

```bash
docker compose up --build -d
```

**Marketing-Frontend:** [http://localhost/](http://localhost/)

**Analyse-Frontend:** [http://localhost/analyse.html](http://localhost/analyse.html)


### Login:

*   **Benutzername:** `admin`
*   **Passwort:** `admin`

## 🤖 CI/CD Pipeline
Die Pipeline ist in der Datei .gitlab-ci.yml definiert und läuft automatisch bei jedem Push auf den main-Branch.
Sie führt folgende Schritte aus:

* Build: Kompiliert den Code beider Services.
* Test: Führt die Unit-Tests aus.
* Docker: (Auf dem THI-Runner deaktiviert, da DinD nicht unterstützt wird).