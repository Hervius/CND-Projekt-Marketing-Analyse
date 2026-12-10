# CND-Projekt: Marketing- & Analyse-Service

Dieses Repository enthält die Implementierung der Services 7 (Marketing) und 8 (Analyse) für das Modul Cloud-native Development.

## 🏗️ Architektur-Übersicht

### Lokale Entwicklung (Docker Compose)
Das folgende Diagramm zeigt die aktuelle Architektur mit Docker Compose, nginx als Reverse Proxy und Kafka für die Event-Kommunikation.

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

    %% Datenhaltung (Fake Adapter)
    Marketing -.->|FakeDaten| FakeDB_M[(Fake Lager Adapter)]
    Analyse -.->|FakeDaten| FakeDB_A[(Fake Verkaufs Adapter)]

    %% Styling
    classDef container fill:#e1f5fe,stroke:#01579b,stroke-width:2px;
    classDef broker fill:#fff3e0,stroke:#e65100,stroke-width:2px;
    classDef client fill:#f3e5f5,stroke:#4a148c,stroke-width:2px;
    
    class Nginx,Marketing,Analyse container;
    class Kafka broker;
    class User client;
```

### Kubernetes-Architektur (Zielzustand)
Dieses Diagramm zeigt, wie die Anwendung in einem Kubernetes-Cluster betrieben wird.


graph TD
%% Client
User([Browser]) -->|HTTP| Ingress[Kubernetes Ingress<br/>nginx-basiert]

```mermaid
    %% Routing durch Ingress
    Ingress -->|/marketing/*| SvcM[Service: marketing-service<br/>ClusterIP]
    Ingress -->|/analyse/*| SvcA[Service: analyse-service<br/>ClusterIP]
    Ingress -->|/*| SvcM

    %% Pods hinter den Services
    SvcM --> PodM1[Marketing Pod 1]
    SvcM --> PodM2[Marketing Pod 2]
    
    SvcA --> PodA1[Analyse Pod 1]
    SvcA --> PodA2[Analyse Pod 2]

    %% Interne Kommunikation (Kafka)
    PodM1 & PodM2 -->|Produces| KafkaSts[(Kafka StatefulSet)]
    KafkaSts -->|Consumes| PodA1 & PodA2

    %% Config & Secrets
    Secret[JWT Secret] -.->|Injiziert in| PodM1 & PodA1
    ConfigMap[ConfigMap<br/>z.B. Kafka URL] -.->|Injiziert in| PodM1 & PodA1

    %% Styling
    classDef k8s fill:#e8f5e9,stroke:#2e7d32,stroke-width:2px;
    classDef pod fill:#e3f2fd,stroke:#1565c0,stroke-width:2px;
    classDef broker fill:#fff3e0,stroke:#e65100,stroke-width:2px;
    classDef client fill:#f3e5f5,stroke:#4a148c,stroke-width:2px;

    class Ingress,SvcM,SvcA,Secret,ConfigMap k8s;
    class PodM1,PodM2,PodA1,PodA2 pod;
    class KafkaSts broker;
    class User client;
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

## 🏃 Lokale Ausführung

Starte die Anwendung mit Docker Compose:

```bash
docker compose up --build -d
```

**Marketing-Frontend:** [http://localhost/](http://localhost/)

**Analyse-Frontend:** [http://localhost/analyse.html](http://localhost/analyse.html)


### 🔐 Demo-Zugangsdaten (nur für lokale Tests)
Für dieses Projekt wurde ein einfacher, hartcodierter Login implementiert. In einer echten Produktionsumgebung würde dies durch einen dedizierten Auth-Service (z.B. Keycloak) oder eine Datenbank gesteuert werden.

*   **Benutzername:** `admin`
*   **Passwort:** `admin`
