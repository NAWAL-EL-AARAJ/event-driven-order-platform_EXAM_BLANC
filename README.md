# Event Driven Order Platform

Plateforme distribuée de gestion de commandes, conçue en microservices Java/Spring. Le système couvre la gestion des clients, du catalogue et des stocks, la création et le suivi des commandes, ainsi que le calcul d’indicateurs analytiques en continu.


## Sommaire

- [Présentation](#présentation)
- [Architecture](#architecture)
- [Event Sourcing et CQRS](#event-sourcing-et-cqrs)
- [Domaines et modèle métier](#domaines-et-modèle-métier)
- [Création d’une commande et saga](#création-dune-commande-et-saga)
- [Analytique en temps réel](#analytique-en-temps-réel)
- [Sécurité](#sécurité)
- [Frontend Angular](#frontend-angular)
- [Démarrage local](#démarrage-local)
- [API et ports](#api-et-ports)
- [Tests](#tests)
- [Captures de démonstration](#captures-de-démonstration)
- [Décisions techniques](#décisions-techniques)

## Présentation

Le projet est un mini système e-commerce organisé autour de trois domaines : **Customer-Service** gère les clients, **Inventory-Service** gère les catégories, produits et stocks, et **Order-Service** gère les commandes et leurs lignes. Chaque domaine sépare le traitement des commandes d’écriture de ses modèles de lecture.

Les services Spring Boot communiquent avec Axon Server pour le traitement événementiel. Les projections optimisées pour les consultations sont enregistrées dans MySQL. Kafka diffuse les événements vers le service d’analyse. Eureka assure la découverte, Config Server distribue les paramètres, la Gateway fournit une entrée HTTP unique et Keycloak gère l’authentification.

### Stack

| Domaine | Technologies |
| --- | --- |
| Backend | Java 21, Maven multi-modules, Spring Boot 3.5.16, Spring Cloud 2025.0.3 |
| Événements et commandes | Axon Framework 4.10.3, Axon Server |
| Messagerie et analyse | Kafka 3.9.1, Kafka Streams |
| Lecture et identité | MySQL 8, Keycloak 26.3.3, OAuth 2.0 / OpenID Connect |
| Frontend | Angular, TypeScript, Nginx pour le conteneur de production |
| Déploiement local | Docker Compose |

## Architecture

Le frontend obtient un jeton auprès de Keycloak et appelle la Gateway. La Gateway route les requêtes vers les microservices inscrits dans Eureka. Axon Server conserve les événements métier et transporte les commandes et événements Axon. Les services de lecture construisent leurs projections MySQL. Les événements de commande sont également publiés dans Kafka pour Analytics-Service.

![Schéma d’architecture de la plateforme](docs/images/architecture.png)

*Figure 1 — Architecture des microservices et flux entre Angular, Keycloak, Gateway, Axon Server, Kafka et MySQL.*

### Services

| Service | Modules | Port | Responsabilité |
| --- | --- | ---: | --- |
| Eureka | `discovery-service` | 8761 | Registre de découverte des instances. |
| Config Server | `config-service` | 9999 | Configuration centralisée à partir de `config-repo/`. |
| Customer | `customer-command`, `customer-query` | 8081, 8082 | Commandes client et projections de lecture. |
| Inventory | `inventory-command`, `inventory-query` | 8083, 8084 | Catégories, produits, statuts et stock. |
| Order | `order-command`, `order-query` | 8085, 8086 | Commandes, lignes, transitions et saga. |
| Analytics | `analytics-service` | 8087 | Statistiques de commandes calculées par Kafka Streams. |
| API Gateway | `gateway-service` | 8888 | Entrée HTTP du frontend et routage `lb://`. |
| Axon Server | conteneur `axon-server` | 8024 / 8124 | Console d’administration / protocole Axon. |
| Kafka | conteneur `kafka` | 9092 | Broker des événements métier. |
| Keycloak | conteneur `keycloak` | 8180 | Authentification locale (port conteneur : 8080). |
| MySQL | conteneur `mysql` | 3307 | Bases de lecture sur l’hôte (port conteneur : 3306). |
| Frontend | `frontend/` | 4200 | Application Angular. |

## Event Sourcing et CQRS

### Event Sourcing

Le système conserve les **faits métier** sous forme d’événements plutôt que d’enregistrer uniquement le dernier état. Par exemple, l’état du stock résulte de la création du produit suivie des réservations et libérations successives. Axon Server conserve l’historique ; le rejeu de ces événements permet de reconstruire l’état des agrégats.

Les règles métier sont appliquées par les agrégats. Parmi les événements du domaine figurent `CustomerCreatedEvent`, `CustomerUpdatedEvent`, `CategoryCreatedEvent`, `ProductCreatedEvent`, `StockReservedEvent`, `StockReleasedEvent`, `StockReservationFailedEvent`, `OrderCreatedEvent` et `OrderStatusChangedEvent`.

### CQRS

CQRS sépare le côté écriture (**command side**) du côté lecture (**query side**). Le côté écriture valide les commandes et émet des événements. Le côté lecture consomme ces événements et met à jour des vues MySQL adaptées aux consultations. Une projection peut donc refléter un événement avec un court délai : il s’agit de cohérence éventuelle.

| Côté écriture | Côté lecture |
| --- | --- |
| `customer-command` : création et mise à jour des clients. | `customer-query` : liste paginée et recherche par identifiant. |
| `inventory-command` : catégories, produits, réservation et libération du stock. | `inventory-query` : catégories, produits et filtres. |
| `order-command` : création et transitions de commande, orchestration par saga. | `order-query` : commandes, détails et commandes d’un client. |

Axon Server est l’Event Store. MySQL contient les projections et les tokens nécessaires aux processeurs de projection ; les événements métier ne sont pas l’état de lecture MySQL.

## Domaines et modèle métier

![Diagramme de classes du domaine](docs/images/diagramme-classes.png)

*Figure 2 — Agrégats, événements, projections, objets métier et statuts.*

| Objet | Principales données et règles |
| --- | --- |
| `Customer` | Identifiant, nom, adresse, email et téléphone. |
| `Category` | Identifiant, nom et description. |
| `Product` | Identifiant, nom, prix `BigDecimal`, stock, statut et identifiant de catégorie. Le stock nul correspond à une rupture ; une réservation requiert un produit disponible et une quantité suffisante. |
| `Order` | Identifiant, dates de commande et de livraison, adresse, statut, identifiant client et lignes. |
| `OrderLine` | Identifiant produit, quantité, prix unitaire `BigDecimal` et remise en pourcentage (de 0 à 100). |

Les statuts d’une commande suivent le cycle `CREE`, `ACTIVEE`, `ABANDONNEE`, `EN_PREPARATION`, `EXPEDIEE`, `LIVREE`. Les transitions sont contrôlées dans l’agrégat. Les références entre services utilisent des identifiants, sans clé étrangère distribuée.

## Création d’une commande et saga

La création d’une commande répartit le travail entre Order-Service et Inventory-Service. La saga `OrderSaga` orchestre les réservations et compense les étapes réussies si une réservation échoue. Il n’y a pas de transaction ACID globale entre les services.

```mermaid
sequenceDiagram
    actor Client
    participant Gateway
    participant Order as Order-Service
    participant Axon as Axon Server
    participant Inventory as Inventory-Service

    Client->>Gateway: POST /api/orders/commands
    Gateway->>Order: Créer la commande
    Order->>Axon: OrderCreatedEvent (statut CREE)
    Axon-->>Order: Distribuer l’événement à OrderSaga
    Order->>Inventory: ReserveStockCommand pour chaque ligne
    alt Toutes les réservations réussissent
        Inventory-->>Order: StockReservedEvent
        Order->>Axon: ConfirmOrderCommand
        Axon-->>Order: Commande ACTIVEE
    else Une réservation échoue
        Inventory-->>Order: StockReservationFailedEvent
        Order->>Inventory: ReleaseStockCommand pour les lignes réservées
        Order->>Axon: AbandonOrderCommand
        Axon-->>Order: Commande ABANDONNEE
    end
```

La saga utilise un délai de réservation de 30 secondes. Si toutes les lignes sont réservées, la commande est confirmée et passe à `ACTIVEE`. En cas d’échec, les réservations déjà obtenues sont libérées et la commande passe à `ABANDONNEE`.

## Analytique en temps réel

Les événements sont publiés dans les topics `customer-events`, `inventory-events` et `order-events`. Les messages sont sérialisés en JSON ; les producteurs ajoutent les en-têtes `event-id`, `event-type` et `content-type: application/json`.

Analytics-Service consomme `order-events` et Kafka Streams sélectionne les événements `OrderCreatedEvent`. Le traitement déduplique les événements par identifiant, puis calcule le nombre de commandes et la somme des montants dans des fenêtres tumbling de **5 secondes**, avec une période de grâce de **30 secondes** pour les événements tardifs.

- REST : `GET http://localhost:8888/api/analytics/orders/windows`
- Flux SSE : `GET http://localhost:8888/api/analytics/orders/stream`

Le frontend s’abonne au flux SSE pour mettre à jour le tableau de bord.

## Sécurité

Le realm Keycloak `order-platform` définit les rôles `ADMIN` et `USER`. Le client Angular `frontend` est public et utilise OpenID Connect Authorization Code avec PKCE S256. La Gateway et les services valident les JWT. Les lectures sont destinées aux rôles `USER` et `ADMIN` ; les écritures requièrent `ADMIN`. Les identifiants de développement sont configurés localement et ne doivent pas être ajoutés au dépôt.

## Frontend Angular

Le frontend propose les vues des clients, de l’inventaire, des commandes et des statistiques. Les appels métier passent par la Gateway (`http://localhost:8888/api`). L’authentification OIDC protège l’accès aux pages et transmet le JWT aux appels API. L’interface masque les actions d’écriture pour les utilisateurs sans rôle `ADMIN`, tandis que le backend garde la responsabilité d’autoriser les opérations.

En développement, Angular écoute sur `http://localhost:4200`. En conteneur, Nginx sert l’application compilée.

## Démarrage local

### Prérequis

- Docker Desktop avec le moteur démarré pour lancer toute la plateforme.
- Java 21 pour compiler ou lancer les tests Maven.
- Node.js 22.12 ou supérieur et npm pour développer le frontend hors Docker.

### Avec Docker Compose

Depuis la racine du dépôt, créez le fichier d’environnement local à partir du modèle, puis remplacez les valeurs factices par des mots de passe locaux :

```powershell
Copy-Item infra/.env.example infra/.env
```

Lancez la plateforme complète :

```powershell
docker compose --env-file infra/.env up --build -d
docker compose --env-file infra/.env ps
```

Pour consulter les logs ou arrêter les conteneurs :

```powershell
docker compose --env-file infra/.env logs -f
docker compose --env-file infra/.env down
```

Le Compose publie MySQL sur `localhost:3307` afin d’éviter un conflit avec une instance locale utilisant déjà le port 3306. Les services communiquent entre eux sur le réseau Docker avec le port interne 3306. Le fichier `infra/.env` est local et ne doit jamais être commité.

### Frontend hors Docker

```powershell
cd frontend
npm ci
npm start
```

Ouvrez [http://localhost:4200](http://localhost:4200). La Gateway et Keycloak doivent être disponibles pour utiliser l’application.

## API et ports

| Fonction | URL locale |
| --- | --- |
| Angular | [http://localhost:4200](http://localhost:4200) |
| Eureka | [http://localhost:8761](http://localhost:8761) |
| Config Server | [http://localhost:9999](http://localhost:9999) |
| API Gateway | [http://localhost:8888](http://localhost:8888) |
| Keycloak | [http://localhost:8180](http://localhost:8180) |
| Axon Server Console | [http://localhost:8024](http://localhost:8024) |
| Axon Server Protocol | `localhost:8124` |
| Kafka | `localhost:9092` |
| MySQL depuis l’hôte | `localhost:3307` |

Exemples de routes via la Gateway :

| Opération | Route |
| --- | --- |
| Lister les clients | `GET /api/customers/queries` |
| Créer un client | `POST /api/customers/commands` |
| Lister catégories et produits | `GET /api/inventory/queries/categories` et `GET /api/inventory/queries/products` |
| Créer une catégorie ou un produit | `POST /api/inventory/commands/categories` ou `POST /api/inventory/commands/products` |
| Consulter les commandes | `GET /api/orders/queries` |
| Créer une commande | `POST /api/orders/commands` |
| Lire les statistiques | `GET /api/analytics/orders/windows` |
| Écouter les statistiques en direct | `GET /api/analytics/orders/stream` (SSE) |

## Tests

Lancer la vérification complète du backend depuis la racine :

```powershell
./mvnw -q verify
```

Les tests couvrent notamment les agrégats client, catégorie, produit et commande, les projections de lecture, les scénarios nominaux et d’échec de la saga, ainsi que la topologie Kafka Streams. Pour compiler le frontend Angular :

```powershell
cd frontend
npm ci
npm run build
```

## Captures de démonstration

### Images disponibles dans Docker Desktop

![Images locales des services et de l’infrastructure dans Docker Desktop](docs/images/docker-images.png)

*Figure 3 — Images Docker de l’infrastructure et des services du projet visibles dans Docker Desktop.*

### Services enregistrés dans Eureka

![Tableau de bord Eureka affichant les instances enregistrées](docs/images/eureka-dashboard.png)

*Figure 4 — Capture d’Eureka sur le port 8761. Les instances visibles au moment de la capture incluent Analytics-Service et les services de lecture client, inventaire et commande.*

### Axon Server

![Assistant de première initialisation Axon Server](docs/images/axon-first-start.png)

*Figure 5 — Assistant de première initialisation de la console Axon Server.*

![Vue des nœuds, applications et contextes Axon Server](docs/images/axon-overview.png)

*Figure 6 — Vue d’ensemble Axon Server affichant un nœud, des applications et les contextes visibles dans la console.*

## Décisions techniques

- Le dépôt est un monorepo Maven ; `common-api` partage les commandes, événements et enums entre les services métier.
- Axon Framework 4.10.3 est utilisé avec Spring Boot 3.5.16 et Spring Cloud 2025.0.3.
- Les événements métier sont des records immuables. Leurs noms sont au passé ; les commandes représentent des intentions.
- Les montants utilisent `BigDecimal`. Les remises sont des pourcentages entre 0 et 100, et les totaux sont arrondis à deux décimales avec `HALF_UP`.
- Les événements des services de commande sont publiés dans Kafka par des processeurs Axon dédiés. Les producteurs attendent l’accusé du broker ; les tokens correspondants sont conservés dans MySQL.
- L’existence du client est vérifiée par `order-command` à l’aide de la requête Axon partagée `CustomerExistsQuery`.
- Les lectures sont servies par des projections ; les command sides ne possèdent pas de base relationnelle d’état métier indépendante.
- Keycloak est publié sur le port hôte 8180 (port 8080 du conteneur), Axon Server expose sa console sur 8024 et son protocole sur 8124, et MySQL utilise 3307 sur l’hôte.
