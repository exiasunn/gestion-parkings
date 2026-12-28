# Guide d'installation et d'utilisation

## 1. Installation

Il faut un JDK 21 ou plus récent (`java -version` pour vérifier). Le projet n'utilise aucune bibliothèque externe.

Depuis la racine du projet :

```
javac -encoding UTF-8 -d out src/*/*.java
```

Recompiler après chaque `git pull`. Toutes les commandes se lancent depuis la racine du projet, car les chemins `config/` et `images/` sont relatifs.

## 2. Lancement

Chaque commande dans son propre terminal, dans cet ordre :

| # | Commande | Résultat attendu |
| --- | --- | --- |
| 1 | `java -cp out server.ServerMain` | `Serveur : pret.` |
| 2 | `./lancer-agents.sh` (3 agents), ou `java -cp out agent.AgentMain config/agent.properties` (un seul) | `[TCP] connecte a localhost:9877` |
| 3 | `java -cp out client.ClientMain` | La fenêtre de connexion s'ouvre |

Sous Windows sans Git Bash, lancer un terminal par agent avec `agent.properties`, `agent2.properties` et `agent3.properties`.

### Ajouter un parking

Copier `config/agent.properties`, changer `parking.id` (il doit être unique), `parking.localisation` et `parking.places`, puis lancer `java -cp out agent.AgentMain config/mon-agent.properties`. Le serveur le découvre à son premier message.

## 3. Configuration

`config/server.properties` :

| Clé | Défaut | Rôle |
| --- | --- | --- |
| `rmi.port` | 1099 | Registre RMI. L'interface utilise toujours 1099 |
| `udp.port`, `tcp.port` | 9876, 9877 | Réception des états et des événements |
| `inactivite.delai` | 10 | Secondes sans message avant de déclarer un agent inactif |
| `alerte.seuil` | 90 | Taux d'occupation (%) au-dessus duquel une alerte part |
| `alerte.repetition` | 60 | Secondes minimum entre deux alertes de seuil d'un même parking |

`config/agent*.properties` :

| Clé | Rôle |
| --- | --- |
| `parking.id`, `parking.localisation`, `parking.places` | Identité et taille du parking |
| `server.host`, `serveur.udp.port`, `serveur.tcp.port` | Adresse du serveur |
| `envoi.intervalle` | Secondes entre deux états UDP. Doit rester inférieur à `inactivite.delai` |
| `simulation.intervalle` | Millisecondes entre deux mouvements simulés |
| `panne.apres`, `panne.duree` | Panne simulée, en secondes (`panne.apres=0` : pas de panne) |

## 4. Utilisation

### Connexion

| Compte | Mot de passe | Onglets |
| --- | --- | --- |
| `admin` | `admin` | Parkings, Reservations, Alertes, Statistiques |
| `user` | `user` | Parkings, Reservations |

![Connexion](captures/connexion.png)

### Onglet Parkings

Une ligne par parking, actualisée toutes les 2 secondes. **Rouge** : complet. **Gris** : l'agent ne répond plus, les chiffres sont anciens.

- **Recherche** : une partie de l'identifiant ou de la localisation, par exemple `gare`.
- **Disponibilite** : `TOUS`, `DISPONIBLES` ou `COMPLETS`.

![Parkings](captures/parkings.png)

### Onglet Reservations

- **Reserver** : choisir un parking et un numéro de place, puis cliquer. La demande est refusée si la place est déjà réservée ou n'existe pas, si le parking est plein ou si son agent est inactif.
- **Annuler** ou **Liberer** : sélectionner d'abord une ligne de la liste. Annuler renonce à la réservation, Liberer rend la place après usage. Un utilisateur n'agit que sur ses réservations, l'administrateur sur toutes.
- **Afficher** : filtre l'historique (`RESERVATIONS`, `MOUVEMENTS` pour les entrées et sorties, `EVENEMENTS` pour les alertes et événements des agents). Les 500 lignes les plus récentes sont affichées.

![Réservations](captures/reservations.png)

### Onglet Alertes (administrateur)

Liste des agents inactifs et des dépassements de seuil.

![Alertes](captures/alertes.png)

### Onglet Statistiques (administrateur)

Taux d'occupation de chaque parking. **Exporter CSV** écrit `statistiques.csv` dans le dossier de lancement (séparateur `;`).

![Statistiques](captures/statistiques.png)

## 5. Problèmes fréquents

| Symptôme | Solution |
| --- | --- |
| « Serveur injoignable : demarrez d'abord server.ServerMain » | Démarrer le serveur, puis relancer l'interface |
| « Serveur injoignable » après un redémarrage du serveur | Fermer et relancer l'interface. Les agents, eux, se reconnectent seuls |
| `Port already in use: 1099`, ou une erreur `[UDP]` ou `[TCP]` au démarrage | Un autre serveur tourne déjà : l'arrêter |
| `ClassNotFoundException`, ou `champ manquant` côté serveur | Recompiler, puis relancer le serveur, les agents et l'interface |
| Un parking n'apparaît pas | Vérifier que son `parking.id` est unique et que `server.host` est correct |

Arrêter un programme : `Ctrl+C` dans son terminal. Les réservations et l'historique sont gardés en mémoire : ils disparaissent à l'arrêt du serveur.
