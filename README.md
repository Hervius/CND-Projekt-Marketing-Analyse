# CND-Projekt: Marketing- & Analyse-Service

Dieses Repository enthält die Implementierung der Services **7 (Marketing)** und **8 (Analyse)** für das Modul Cloud-native Development. Es ist Teil des teamübergreifenden Projekts „Kassiersystem" und deckt die Perspektive des Teammitglieds **Herve Roland Mpoka Mayo** ab.

---

## 👥 Teamzuordnung

| Teammitglied | Verantwortete Dienste |
|---|---|
| Joe | Auth-Service, Kunden-Service |
| Philip | Lager-Service, Finance-Service |
| Nicholas | Kassiersystem, Retouren-Service |
| **Herve Mpoka Mayo** | **Marketing-Service (7), Analyse-Service (8)** |

Die Infrastruktur-Artefakte (Docker Compose, Kubernetes, Helm) werden als gemeinsames Team-Artefakt abgegeben. Die Konfiguration für die eigenen Dienste (Marketing/Analyse) ist in diesem Repository enthalten.

---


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

#### Umsetzung im Code (Marketing-Service):

-   Domain (`domain.model`): `Produkt` – unabhängig von Frameworks
-   Application (`application`): `MarketingService` (Business Logic), `LagerDatenPort` (Outbound Port)
-   Adapter (`adapter.in.web`): `MarketingController`, `AuthController`
-   Adapter (`adapter.out.persistence`): `PostgresLagerAdapter`, `ProduktRepository`
-   Adapter (`adapter.out.messaging`): `RabattEventPublisher` (Kafka)
-   Config (`config`): `SecurityConfig` (JWT / OAuth2 Resource Server)
-   Der Analyse-Service folgt demselben hexagonalen Ansatz und konsumiert die Kafka-Events (`rabatt-aktionen`).


## 🚀 Services

### Service 7: Marketing-Service
*   **Aufgabe:** Verwaltet Rabattaktionen und stellt Produktlisten bereit.
*   **Architektur:** Hexagonale Architektur
*   **Sicherheit:** JWT (OAuth2 Resource Server)
*   **Frontend:** `index.html` (Port 80 via nginx)
*   **Kommunikation:** Sendet Events an Kafka (`rabatt-aktionen`)
*   **Persistenz:** PostgreSQL via JPA (`PostgresLagerAdapter`)

### Service 8: Analyse-Service
*   **Aufgabe:** Wertet Verkaufsdaten aus und berechnet Umsätze.
*   **Architektur:** Hexagonale Architektur
*   **Sicherheit:** JWT (OAuth2 Resource Server)
*   **Frontend:** `analyse.html` (Port 80 via nginx)
*   **Kommunikation:** Empfängt Events von Kafka (`rabatt-aktionen`)
*   **Datenhaltung:** Fake-Verkaufsadapter (bewusst einfach gehalten)

## 🛠️ Technologien
*   Java 21, Spring Boot 4.2
*   Docker, Docker Compose
*   nginx (Reverse Proxy)
*   PostgreSQL (Persistenz)
*   Kafka (Event-Driven Architecture)
*   Kubernetes (Manifeste) & Helm (Chart)
*   GitLab CI/CD (Bauautomatisierung)

## 🏃 Lokale Ausführung

Starte die Anwendung mit Docker Compose:

```bash
docker compose up --build -d
```

**Marketing-Frontend (Docker Compose):** [http://localhost:8080/](http://localhost:8080/)

**Analyse-Frontend (Docker Compose):** [http://localhost:8080/analyse.html](http://localhost:8080/analyse.html)

> Hinweis: Bei Kubernetes-Deployment (Ingress) läuft die Anwendung auf Port 80: `http://localhost/` bzw. `http://localhost/analyse.html`.

### Login:

*   **Benutzername:** `admin`
*   **Passwort:** `admin`

## ☸️ Kubernetes-Deployment

Die Kubernetes-Manifeste liegen im Verzeichnis `kubernetes/`:

| Datei | Ressource | Zweck |
|---|---|---|
| `marketing-deployment.yaml` | Deployment | Marketing-Service (1 Replica, Image `marketing-marketing-service:latest`) |
| `marketing-service.yaml` | Service (ClusterIP) | Interner Zugriff auf Port 8080 |
| `analyse-deployment.yaml` | Deployment | Analyse-Service (1 Replica, Image `marketing-analyse-service:latest`) |
| `analyse-service.yaml` | Service (ClusterIP) | Interner Zugriff auf Port 8080 |
| `kafka.yaml` | Service (Headless) + StatefulSet | Kafka-Broker (`apache/kafka:4.0.0`, KRaft-Modus) |
| `secret.yaml` | Secret (Opaque) | JWT-Secret (`jwt-secret`) |
| `ingress.yaml` | Ingress | Routing: `/marketing`, `/analyse`, `/analyse.html`, `/` |

**Zugriff über Ingress (Kubernetes):**
- Marketing: `http://localhost/`
- Analyse: `http://localhost/analyse.html`

**Deployment (Roh-Manifeste):**

```bash
kubectl apply -f kubernetes/
```

**Ingress-Routing:**

-   `/marketing` → `marketing-service:8080`

-   `/analyse` und `/analyse.html` → `analyse-service:8080`

-   `/` → `marketing-service:8080`

**Sicherheit:**

-   JWT-Secret wird als Kubernetes `Secret` (`jwt-secret`) injiziert und in beiden Deployments als Umgebungsvariable `SPRING_SECURITY_OAUTH2_RESOURCESERVER_JWT_SECRET` referenziert.

-   Kafka-Verbindung über `SPRING_KAFKA_BOOTSTRAP_SERVERS=kafka:9092`.

## ⛵ Helm-Chart

Das Helm-Chart liegt im Verzeichnis `helm-chart/` und macht die Kubernetes-Manifeste konfigurierbar.

**Struktur:**

```text
helm-chart/
├── Chart.yaml          # Chart-Metadaten (Name: cnd-projekt, Version 0.1.0)
├── values.yaml         # Konfigurierbare Werte
├── .helmignore
└── templates/
    ├── marketing-deployment.yaml
    ├── marketing-service.yaml
    ├── analyse-deployment.yaml
    ├── analyse-service.yaml
    ├── ingress.yaml
    ├── secret.yaml
    ├── kafka.yaml
    └── postgres.yaml
```


**Konfigurierbare Werte (`values.yaml`):**

| Wert | Beschreibung | Default |
|---|---|---|
| `global.jwtSecret` | JWT-Secret für beide Services | `MeinSuperGeheimerSchluesselFuerDasProjekt123!` |
| `global.kafkaUrl` | Kafka-Bootstrap-URL | `kafka:9092` |
| `marketing.replicaCount` | Replikas Marketing-Service | `1` |
| `marketing.image.repository` | Image-Repository | `marketing-marketing-service` |
| `marketing.image.tag` | Image-Tag | `latest` |
| `marketing.service.port` | Service-Port | `8080` |
| `analyse.replicaCount` | Replikas Analyse-Service | `1` |
| `analyse.image.repository` | Image-Repository | `marketing-analyse-service` |
| `analyse.image.tag` | Image-Tag | `latest` |
| `analyse.service.port` | Service-Port | `8080` |
| `ingress.enabled` | Ingress aktivieren | `true` |
| `ingress.className` | Ingress-Class | `nginx` |

**Deployment mit Helm:**

```bash
helm install cnd-projekt ./helm-chart
```

Beispiel: Image-Tag und Replikas überschreiben:

```bash
helm install cnd-projekt ./helm-chart \
  --set marketing.image.tag=v1.0.0 \
  --set analyse.image.tag=v1.0.0 \
  --set marketing.replicaCount=2 \
  --set ingress.className=nginx
```

**Hinweis:** Kafka wird als StatefulSet im Helm-Chart mitdeployt (`helm-chart/templates/kafka.yaml`). Die Kafka-URL ist über `global.kafkaUrl` in `values.yaml` konfigurierbar.

**PostgreSQL:** Wird ebenfalls als StatefulSet im Helm-Chart mitdeployt (`helm-chart/templates/postgres.yaml` mit Secret, Service und StatefulSet). Der Marketing-Service verbindet sich über `SPRING_DATASOURCE_URL=jdbc:postgresql://postgres:5432/marketingdb`. Hibernate legt die Tabelle `produkt` automatisch an (`SPRING_JPA_HIBERNATE_DDL_AUTO=update`).


## 🧪 Tests

-   **Analyse-Service:** `AnalyseServiceApplicationTests` (`analyse-service/src/test/java/com/example/analyseservice/`)

-   **Marketing-Service:** `MarketingApplicationTests` (`marketing/src/test/java/com/example/marketing/`)

Die Tests werden in der GitLab-CI ausgeführt.


## 🤖 CI/CD Pipeline
Die Pipeline ist in der Datei `.gitlab-ci.yml` definiert und läuft automatisch bei jedem Push auf den `main`-Branch.
Sie führt folgende Schritte aus:

* Build: Kompiliert den Code beider Services (Maven).
* Test: Führt die Unit-Tests aus.
* Docker: Die Docker-Image-Erstellung ist auf dem THI-Runner **deaktiviert**, da Docker-in-Docker (DinD) nicht unterstützt wird.

**Workaround für Docker-Images:**

Da DinD auf dem THI-Runner nicht verfügbar ist, werden die Images lokal gebaut und für das Kubernetes-Deployment bereitgestellt:

```bash
# Im jeweiligen Service-Verzeichnis
docker build -t marketing-marketing-service:latest ./marketing
docker build -t marketing-analyse-service:latest ./analyse-service
```

Für einen Cluster (z. B. Docker Desktop Kubernetes) müssen die Images lokal verfügbar sein (`imagePullPolicy: IfNotPresent` bzw. lokale Images). Für einen Remote-Cluster wären ein Registry-Push oder `docker save`/`docker load`s nötig.

**Optional:** Helm-Chart-Linting (`helm lint ./helm-chart`) und Packaging (`helm package ./helm-chart`) können in die Pipeline aufgenommen werden.

## 📁 Repository-Struktur

```text
.
├── analyse-service/          # Analyse-Service (Spring Boot, hexagonal)
├── marketing/                # Marketing-Service (Spring Boot, hexagonal)
│   ├── docker-compose.yml    # Docker Compose (nginx, Kafka, PostgreSQL, Services)
│   ├── Dockerfile
│   ├── nginx.conf
│   └── ...
├── helm-chart/               # Helm-Chart (konfigurierbare K8s-Manifeste)
│   ├── Chart.yaml
│   ├── values.yaml
│   └── templates/
├── kubernetes/               # Roh-Kubernetes-Manifeste
│   ├── marketing-deployment.yaml
│   ├── marketing-service.yaml
│   ├── analyse-deployment.yaml
│   ├── analyse-service.yaml
│   ├── kafka.yaml
│   ├── secret.yaml
│   └── ingress.yaml
├── .gitlab-ci.yml            # CI/CD-Pipeline
└── README.md
```

> Hinweis: `postgres.yaml` liegt sowohl im Helm-Chart (`helm-chart/templates/postgres.yaml`) als auch im `kubernetes/`-Ordner (`kubernetes/postgres.yaml`).
---

## 🔐 Sicherheitskonzept

- **JWT (OAuth2 Resource Server):** Beide Services validieren JWTs. Das Secret wird über die Umgebungsvariable `SPRING_SECURITY_OAUTH2_RESOURCESERVER_JWT_SECRET` injiziert (in Docker Compose über `.env`, in Kubernetes über das `Secret` `jwt-secret`).
- **Docker:** Die Dockerfiles nutzen einen Multi-Stage-Build mit `eclipse-temurin:21-jre-alpine` als Runtime-Basis-Image. Der Container läuft als Non-root-Benutzer `appuser` (angelegt via `addgroup`/`adduser`).
- **Kubernetes:** Secrets werden nicht im Klartext in Deployments hinterlegt, sondern über `secretKeyRef` referenziert.
