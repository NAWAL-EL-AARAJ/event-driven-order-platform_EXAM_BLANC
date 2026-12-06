# Infrastructure locale

Ce Compose lance Axon Server en mode standalone, un broker Kafka KRaft à nœud unique et MySQL 8.4. Les images ont des versions fixes pour que les démarrages restent reproductibles. MySQL crée les bases `customer_db`, `inventory_db`, `order_db` et `keycloak_db` lors de la première initialisation de son volume.

## Prérequis

- Docker Desktop ou Docker Engine avec le plugin Compose v2
- Un fichier `infra/.env` contenant `MYSQL_ROOT_PASSWORD` et `KEYCLOAK_ADMIN_PASSWORD`

Dans PowerShell, depuis la racine du dépôt :

```powershell
Copy-Item infra/.env.example infra/.env
notepad infra/.env
docker compose --env-file infra/.env -f infra/docker-compose.infra.yml up -d
docker compose --env-file infra/.env -f infra/docker-compose.infra.yml ps
```

Remplacez les deux valeurs `replace-with-a-local-password` dans `infra/.env` avant de démarrer. Le fichier `.env` n'est pas suivi par Git. L'image MySQL n'exécute les scripts d'initialisation que lors de la création d'un volume de données neuf.

## Accès

- Axon Server UI : <http://localhost:8024>
- Axon Server gRPC : `localhost:8124`
- Kafka pour les applications lancées sur l'hôte : `localhost:9092`
- MySQL : `localhost:3306`, utilisateur `root`, mot de passe défini dans `infra/.env`
- Keycloak : <http://localhost:8180>, realm `order-platform` importé au démarrage. L'identifiant admin initial se règle avec `KEYCLOAK_ADMIN_USERNAME` et `KEYCLOAK_ADMIN_PASSWORD`.
- Depuis les conteneurs du réseau Compose, utilisez `axon-server:8124`, `kafka:19092` et `mysql:3306`. Si les clients Axon tournent dans ces conteneurs, définissez aussi `AXON_SERVER_HOSTNAME=axon-server` dans `infra/.env` pour que le serveur annonce une adresse joignable sur le réseau Compose. La valeur `localhost` convient aux clients lancés directement sur l'hôte.

L'état et l'historique sont conservés dans des volumes Docker nommés. Pour arrêter les conteneurs tout en gardant les données :

```powershell
docker compose --env-file infra/.env -f infra/docker-compose.infra.yml down
```

Pour supprimer aussi les données locales, utilisez `down --volumes`.
