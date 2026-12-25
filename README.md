# Système distribué de surveillance et de gestion de serres agricoles
![Architecture du système](archi.png)

## 1. Présentation

Plateforme distribuée en Java 21, Spring Boot et React/TypeScript permettant de surveiller en temps réel plusieurs serres agricoles simulées (température, humidité de l'air, humidité du sol), de détecter les anomalies et les agents inactifs, et de gérer les interventions techniques sans base de données externe (stockage 100 % en mémoire).

---

## 2. Architecture et rôle des modules

```mermaid
flowchart LR
    A1["Agent SERRE_01\n(Normal)"] -->|UDP :9876\nTCP :9877| S
    A2["Agent SERRE_02\n(Canicule)"] -->|UDP :9876\nTCP :9877| S
    A3["Agent SERRE_03\n(Sécheresse)"] -->|UDP :9876\nTCP :9877| S

    subgraph S["Serveur Central (Spring Boot)"]
        NET["UdpReceiver / TcpServer"] --> SVC["Couche Métier Unique (service/)"]
        SVC --> REPO["Stockage en mémoire (repository/)"]
        SVC --> RMI["Serveur Java RMI (:1099 / :1098)"]
        SVC --> REST["API REST + WebSocket STOMP (:8080)"]
    end

    RMI <-->|Java RMI| RC["Client Test RMI\n(rmi-client-test)"]
    REST <-->|HTTP Basic + WS /ws| FE["Interface Web React\n(Nginx :3000)"]
```

- **`common`** : modèles sérialisables (`Serre`, `Mesure`, `Alert`, `Intervention`, `Equipe`, `Ressource`, `ThresholdConfig`), DTO (`TcpEvent`, `TcpResponse`, `StatsDto`), utilitaire JSON (`JsonUtil`) et interfaces `Remote` RMI (`SerreRmiService`, `AlertRmiService`, `ThresholdRmiService`, `InterventionRmiService`).
- **`agent`** : simulateur autonome d'une serre (`SensorSimulatorThread`, `UdpSenderThread`, `TcpEventClient`) et serveur HTTP de contrôle (`AgentControlHttpServer`).
- **`server`** : serveur central Spring Boot (`network.udp`, `network.tcp`, `repository`, `service`, `rmi`, `rest`, `config`). Une seule couche métier (`service/`) alimente à la fois REST et RMI.
- **`rmi-client-test`** : client Java autonome (`RmiClientTestApp`) démontrant les 4 services RMI et la détection de conflit d'affectation.
- **`frontend`** : application React + TypeScript + Vite servie par Nginx (proxy vers `/api` et `/ws`).

---

## 3. Fonctionnement pas à pas

1. **Démarrage et identification (TCP)** : chaque agent ouvre une socket TCP vers le serveur et envoie un événement `IDENTIFICATION` (`serreId`, `nom`, `site`, `surface`). Le serveur enregistre la serre dans `SerreRepository` et renvoie les seuils courants (`ThresholdConfig`).
2. **Mesures périodiques (UDP)** : toutes les `UDP_INTERVAL_MS` (3 s), l'agent envoie la dernière mesure JSON par UDP. Le serveur (`SerreService.handleMesure`) met à jour la serre, alimente l'historique borné (`MesureRepository`) et vérifie les seuils.
3. **Alertes sans doublons** : `AlertService` maintient une clé active unique `(serreId, capteur, type)`. Que le dépassement vienne de la mesure UDP ou d'un événement TCP (`DEPASSEMENT_SEUIL`, `CAPTEUR_DEFAILLANT`), une seule alerte `ACTIVE` est créée. Lors du retour dans la plage normale (`RETOUR_NORMAL`), elle passe à `RESOLUE`.
4. **Interventions** : cycle `EN_ATTENTE` -> `AFFECTEE` -> `EN_COURS` -> `CLOTUREE` géré par `InterventionService`. L'affectation vérifie la disponibilité de l'équipe et de la ressource.
5. **Agent inactif** : `InactivityMonitorService` vérifie toutes les `INACTIVITY_CHECK_INTERVAL_MS` (5 s) si `dernierMessage` dépasse `INACTIVITY_TIMEOUT_MS` (15 s). Si oui, la serre passe à `INACTIVE` avec une alerte `AGENT_INACTIF`, résolue automatiquement dès reprise des messages.
6. **Reconnexion automatique** : `TcpEventClient` envoie un `HEARTBEAT` toutes les 10 s. Si le serveur redémarre ou coupe la connexion, l'agent tente de se reconnecter toutes les 3 s et ré-envoie automatiquement `IDENTIFICATION`.

---

## 4. Communications et ports

| Protocole | Port par défaut | Rôle et justification |
| :--- | :--- | :--- |
| **UDP** (`DatagramSocket`) | `9876/udp` | Envoi périodique léger des mesures JSON (tolérant à la perte ponctuelle d'un datagramme). |
| **TCP** (`ServerSocket` / `Socket`) | `9877` | Canal fiable avec accusé de réception pour `IDENTIFICATION`, `DEPASSEMENT_SEUIL`, `CAPTEUR_DEFAILLANT`, `RETOUR_NORMAL`, `EVENEMENT_CONFIGURE` et `HEARTBEAT`. |
| **Java RMI** (`LocateRegistry` / `UnicastRemoteObject`) | `1099` (Registry), `1098` (Objets) | Appels de méthodes Java distantes depuis `rmi-client-test` avec `java.rmi.server.hostname` configuré. |
| **HTTP REST** (Spring Web) | `8080` | API JSON sécurisée (`/api/serres`, `/api/alerts`, `/api/interventions`, `/api/thresholds`, `/api/stats`, `/api/export/*`). |
| **WebSocket STOMP** | `8080` (`/ws`) | Notifications temps réel sur `/topic/notifications` (alertes, inactivité, interventions). |
| **HTTP Nginx** (Frontend) | `3000` (conteneur `80`) | Sert l'interface React et proxifie `/api/` et `/ws` vers `server:8080`. |
| **HTTP Contrôle Agents** (`HttpServer` JDK) | `8091`, `8092`, `8093` | Permet de déclencher pannes, coupures réseau et scénarios à chaud sur les 3 agents Docker. |

---

## 5. Threads et gestion de la concurrence

- **Côté agent** : 3 threads applicatifs distincts (`SensorSimulatorThread`, `UdpSenderThread`, `TcpEventClient` avec `LinkedBlockingQueue`) + le serveur HTTP de contrôle.
- **Côté serveur** : un thread `udp-receiver` (`UdpReceiver`), un thread accepteur `tcp-accept` distribuant chaque client TCP dans un pool fixe (`Executors.newFixedThreadPool(10)`), le planificateur `@Scheduled` d'inactivité, les threads Tomcat et les threads RMI.
- **Stockage thread-safe** : `ConcurrentHashMap` (`SerreRepository`, `EquipeRepository`, `RessourceRepository`, `InterventionRepository`, index des alertes actives) et `ConcurrentLinkedDeque` bornées à `HISTORY_MAX_SIZE` (500) dans `MesureRepository` et `AlertRepository`.
- **Verrouillage des interventions** : `InterventionService` protège l'intégralité de l'affectation, de la prise en charge et de la clôture avec un unique `ReentrantLock` équitable (`new ReentrantLock(true)`), empêchant qu'une même intervention soit affectée deux fois ou qu'une même équipe/ressource reçoive deux interventions actives (`AFFECTEE` / `EN_COURS`) en parallèle.

---

## 6. Prérequis, configuration (`.env`) et lancement

### Prérequis
- **Docker** et **Docker Compose** (pour lancer le serveur, le frontend React et les 3 agents sans installer Node.js)
- **Java 21** et **Maven 3.9+** (pour lancer les tests `mvn test` et le client `rmi-client-test` depuis la machine hôte)

### Configuration (`.env`)
Le fichier `.env` à la racine centralise les ports (`SERVER_PORT=8080`, `FRONTEND_PORT=3000`, `UDP_PORT=9876`, `TCP_PORT=9877`, `RMI_REGISTRY_PORT=1099`, `RMI_OBJECT_PORT=1098`, `RMI_HOSTNAME=localhost`), les seuils (`THRESHOLD_TEMP_MIN=10.0`, `THRESHOLD_TEMP_MAX=32.0`, `THRESHOLD_HUM_AIR_MIN=35.0`, `THRESHOLD_HUM_AIR_MAX=85.0`, `THRESHOLD_HUM_SOL_MIN=25.0`, `THRESHOLD_HUM_SOL_MAX=80.0`), la détection d'inactivité (`INACTIVITY_TIMEOUT_MS=15000`) et la simulation (`UDP_INTERVAL_MS=3000`, `SIMULATION_INTERVAL_MS=2000`).

### Lancement de la plateforme
```powershell
docker compose up --build -d
docker compose ps
```

---

## 7. Adresse de l'interface, comptes de test et rôles

- **Interface Web React** : `http://localhost:3000`
- **Comptes configurés dans `server/src/main/resources/users.properties`** :

| Utilisateur | Mot de passe | Rôle | Droits principaux |
| :--- | :--- | :--- | :--- |
| `admin` | `admin123` | `ADMINISTRATEUR` | Accès complet : consultation, exports CSV, création/affectation/clôture d'interventions, modification des seuils (`PUT /api/thresholds`). |
| `tech` | `tech123` | `TECHNICIEN` | Consultation, exports CSV, résolution d'alertes, création, prise en charge et clôture d'interventions (`403` sur modification des seuils et affectation). |
| `tech2` | `tech123` | `TECHNICIEN` | Identique à `tech`. |

---

## 8. Commandes de démonstration (PowerShell)

### Ajouter un agent supplémentaire (en local)
```powershell
$env:SERRE_ID="SERRE_04"; $env:SERRE_NOM="Serre Poivrons"; $env:SERRE_SITE="Site Ouest"; $env:AGENT_CONTROL_PORT="8094"; java -jar agent/target/agent-1.0.0.jar
```

### Simuler un scénario, une panne de capteur ou une coupure réseau (agent `SERRE_01` sur `:8091`)
```powershell
# Passer SERRE_01 en scénario CANICULE (ou NORMAL / SECHERESSE)
curl.exe -X POST "http://localhost:8091/control/scenario?name=CANICULE"

# Déclencher puis restaurer une panne capteur (TEMPERATURE, HUMIDITE_AIR ou HUMIDITE_SOL)
curl.exe -X POST "http://localhost:8091/control/fault?sensor=TEMPERATURE"
curl.exe -X POST "http://localhost:8091/control/restore?sensor=TEMPERATURE"

# Simuler une coupure de communication de 25 secondes (déclenche AGENT_INACTIF après 15 s)
curl.exe -X POST "http://localhost:8091/control/disconnect?seconds=25"
```

### Lancer le client de test RMI (depuis l'hôte)
```powershell
mvn -pl rmi-client-test -am package -DskipTests
java -jar rmi-client-test/target/rmi-client-test-1.0.0.jar
```

### Lancer les tests automatisés et arrêter la plateforme
```powershell
# Tests unitaires et d'intégration (Java)
mvn test

# Arrêt des conteneurs Docker
docker compose down
```

---

## 9. Arborescence du projet et limites

```text
distributedapp/
├── pom.xml
├── .env / .env.example
├── docker-compose.yml
├── README.md
├── common/src/main/java/com/serre/common/          # model, dto, rmi, util
├── agent/src/                                      # config, simulation, network, control + test/
├── server/src/                                     # config, repository, service, network, rmi, rest + test/
├── rmi-client-test/src/main/java/com/serre/rmiclient/
└── frontend/src/                                   # types, services, hooks, components, pages
```

**Limites connues :**
- Les données (mesures, alertes, interventions) sont stockées en mémoire vive : un arrêt du serveur efface l'historique courant (les agents actifs se ré-identifient automatiquement au redémarrage).
- L'authentification HTTP Basic et l'absence de TLS sont adaptées à un cadre pédagogique, mais nécessiteraient HTTPS et des jetons JWT en production.
