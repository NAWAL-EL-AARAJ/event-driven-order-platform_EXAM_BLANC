# Event Driven Order Platform

Plateforme de microservices **event-sourced** pour la gestion des clients, de l'inventaire et des commandes. Elle s'appuie sur **CQRS** et l'**Event Sourcing** avec Axon Framework, publie les événements dans **Kafka**, calcule des statistiques en temps réel avec **Kafka Streams**, et se sécurise avec **Keycloak** (OAuth2 / JWT). Un frontend **Angular** sert d'interface.

![Architecture](docs/images/architecture.png)

## Stack technique

| Domaine | Technologies |
|---|---|
| Backend | Java 21, Spring Boot 3.5, Spring Cloud 2025.0 |
| CQRS / Event Sourcing | Axon Framework 4.10, Axon Server |
| Messagerie | Apache Kafka 3.9 (KRaft), Kafka Streams |
| Persistance | MySQL 8.4 (projections côté requêtes) |
| Infrastructure Spring Cloud | Eureka (discovery), Config Server, Spring Cloud Gateway |
| Sécurité | Keycloak 26, OAuth2 Resource Server (JWT) |
| Frontend | Angular 22, angular-oauth2-oidc |
| Tests | JUnit 5, Axon Test Fixtures |

## Modules

| Module | Port | Rôle |
|---|---|---|
| `common-api` | – | Commandes, événements, DTO partagés |
| `kafka-publisher` | – | Publication des événements Axon dans Kafka (topic `<domaine>-events`) |
| `security-config` | – | Configuration JWT commune (rôles `ADMIN` / `USER`) |
| `discovery-service` | 8761 | Annuaire Eureka |
| `config-service` | 9999 | Spring Cloud Config, lit le dossier `config-repo/` |
| `gateway-service` | 8888 | Point d'entrée unique `/api/**`, CORS pour `localhost:4200` |
| `customer-command` | 8081 | Écriture : création et mise à jour des clients |
| `customer-query` | 8082 | Lecture : projections des clients |
| `inventory-command` | 8083 | Écriture : catégories, produits, réservation et libération de stock |
| `inventory-query` | 8084 | Lecture : catégories et produits avec filtres |
| `order-command` | 8085 | Écriture : cycle de vie des commandes |
| `order-query` | 8086 | Lecture : recherche et comptage des commandes |
| `analytics-service` | 8087 | Statistiques par fenêtres temporelles (Kafka Streams) et flux SSE |
| `frontend` | 4200 | Interface Angular (aperçu, clients, inventaire, commandes) |

## Événements du domaine

- **Client** : `CustomerCreatedEvent`, `CustomerUpdatedEvent`
- **Inventaire** : `CategoryCreatedEvent`, `ProductCreatedEvent`, `ProductStatusChangedEvent`, `StockReservedEvent`, `StockReservationFailedEvent`, `StockReleasedEvent`
- **Commande** : `OrderCreatedEvent`, `OrderStatusChangedEvent`

Les événements sont stockés dans Axon Server, puis republiés dans les topics Kafka `customer-events`, `inventory-events` et `order-events`. Le service analytics consomme `order-events`.

![Diagramme de classes](docs/images/diagramme-classes.png)

## API (via la gateway `http://localhost:8888`)

| Méthode | Chemin | Description |
|---|---|---|
| POST | `/api/customers/commands` | Créer un client |
| PUT | `/api/customers/commands/{customerId}` | Modifier un client |
| GET | `/api/customers/queries` · `/{customerId}` | Lister / consulter les clients |
| POST | `/api/inventory/commands/categories` | Créer une catégorie |
| POST | `/api/inventory/commands/products` | Créer un produit |
| PUT | `/api/inventory/commands/products/{id}/status` | Changer le statut d'un produit |
| POST | `/api/inventory/commands/products/{id}/reservations` | Réserver du stock |
| POST | `/api/inventory/commands/products/{id}/releases` | Libérer du stock |
| GET | `/api/inventory/queries/categories` · `/products` | Lister catégories / produits |
| POST | `/api/orders/commands` | Créer une commande |
| PUT | `/api/orders/commands/{orderId}/confirm` · `prepare` · `ship` · `deliver` · `abandon` | Faire évoluer une commande |
| GET | `/api/orders/queries` · `/{orderId}` · `/customer/{customerId}` | Consulter les commandes |
| GET | `/api/analytics/orders/windows` | Dernières fenêtres de statistiques |
| GET | `/api/analytics/orders/stream` | Flux temps réel (Server-Sent Events) |

Toutes les routes exigent un jeton JWT émis par le realm Keycloak `order-platform`. Le rôle `ADMIN` peut créer et modifier les données ; le rôle `USER` peut lire les données et les statistiques.

## Démarrage

### Prérequis

- JDK 21
- Docker Desktop (Compose v2)
- Node.js et npm (pour le frontend)

### 1. Infrastructure

```powershell
Copy-Item infra/.env.example infra/.env   # puis renseigner les mots de passe
docker compose --env-file infra/.env -f infra/docker-compose.infra.yml up -d
```

Cette commande lance Axon Server (UI <http://localhost:8024>), Kafka (`localhost:9092`), MySQL (`localhost:3306`) et Keycloak (<http://localhost:8180>). Les détails sont dans [infra/README.md](infra/README.md).

### 2. Build

```powershell
./mvnw clean install
```

### 3. Lancer les services, dans cet ordre

1. `discovery-service`
2. `config-service`
3. `gateway-service`
4. les services `*-command`, `*-query` et `analytics-service`

```powershell
./mvnw -pl discovery-service spring-boot:run
```

Le tableau de bord Eureka est accessible sur <http://localhost:8761>.

### 4. Frontend

```powershell
cd frontend
npm install
npm start
```

L'application s'ouvre sur <http://localhost:4200>.

## Tests

```powershell
./mvnw test
```

Les tests couvrent les agrégats Axon (fixtures), les projections, les contrôleurs, la sécurité JWT, le routage Kafka et l'agrégation des statistiques.

## Captures

| Eureka | Axon Server |
|---|---|
| ![Eureka](docs/images/eureka-dashboard.png) | ![Axon](docs/images/axon-overview.png) |

## Auteur

Nawal El Aaraj
