# Gestion intelligente de parkings

Projet de multi-threading et programmation réseaux. Sujet : [docs/sujet.pdf](docs/sujet.pdf)

> État : serveur, agents et onglets Parkings, Alertes et Statistiques en place. Reste l'onglet Réservations.

## Architecture

```
Agents (1 par parking) --UDP : états / TCP : événements--> Serveur <--RMI--> Interface Swing
```

| Dossier | A | B | C |
| --- | --- | --- | --- |
| `src/common` | `ParkingService` | `ReservationService` | `AdminService` |
| `src/agent` | Simulation, envoi UDP et TCP | – | – |
| `src/server` | Réception UDP et TCP | Réservations, historique | Surveillance, alertes, connexion, statistiques, CSV |
| `src/client` | Tableau de bord, recherche | Réservations, historique | Connexion, alertes, statistiques |

Communs aux trois : les autres classes de `src/common`, `config` (configuration) et `docs` (sujet, rôles, documentation).

Détail des rôles : [docs/roles.md](docs/roles.md)

**Prévenir les autres avant de modifier `src/common` ou `ParkingRegistry`.**

## Installation

Il faut Java 21. Compiler depuis la racine du projet :

```
javac -encoding UTF-8 -d out src/*/*.java
```

## Lancement

Chaque commande dans son propre terminal, le serveur en premier :

```
java -cp out server.ServerMain
java -cp out agent.AgentMain
java -cp out client.FenetreConnexion
```

Comptes : `admin` / `admin` (tous les onglets) ou `user` / `user`.

### Plusieurs agents

Sous Linux, macOS ou Git Bash, `./lancer-agents.sh` lance les 3 agents de la démo (`Ctrl+C` les arrête tous). Sinon, un terminal par agent :

```
java -cp out agent.AgentMain config/agent.properties
java -cp out agent.AgentMain config/agent2.properties
java -cp out agent.AgentMain config/agent3.properties
```

Chaque agent doit avoir un `parking.id` différent, sinon ils écrasent la même ligne.

Scénario de démo : [docs/demo.md](docs/demo.md)
