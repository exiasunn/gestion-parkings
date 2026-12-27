# Scénario de démo

## Préparation

Compiler avec `javac -encoding UTF-8 -d out src/*/*.java`, puis ouvrir 3 terminaux à la racine du projet.

| Agent | Parking | Rôle dans la démo |
| --- | --- | --- |
| `config/agent.properties` | `PARKING_01`, Centre-Ville, 100 places | Parking normal |
| `config/agent2.properties` | `PARKING_02`, Gare, 3 places | Se remplit vite : ligne rouge |
| `config/agent3.properties` | `PARKING_03`, Aeroport, 200 places | Panne 45 s après le démarrage, pendant 25 s |

## Déroulé

| # | Action | Ce qu'on voit | Ce qu'on explique |
| --- | --- | --- | --- |
| 1 | `java -cp out server.ServerMain` | `Serveur : pret.` | Threads UDP, TCP et surveillance, services RMI |
| 2 | `java -cp out client.FenetreConnexion`, puis `admin` / `admin` | Tableau de bord vide | Connexion et rôles |
| 3 | `./lancer-agents.sh` | Les 3 parkings apparaissent sans rien toucher | États envoyés en UDP, actualisation toutes les 2 s |
| 4 | Chercher `gare`, puis choisir `COMPLETS` | Le tableau se filtre | `searchParkings` en RMI |
| 5 | Remettre `TOUS`, vider la recherche, attendre que `PARKING_02` soit plein | Ligne rouge, et `COMPLET` dans le terminal du serveur | Événement en TCP car il ne doit pas être perdu |
| 6 | Attendre environ 55 s après l'étape 3 | `PARKING_03` devient gris, une alerte apparaît dans l'onglet Alertes | Thread de surveillance : 10 s sans message = agent inactif |
| 7 | Attendre encore environ 15 s | `PARKING_03` redevient actif | Reprise automatique |
| 8 | `java -cp out client.TestConcurrence` (dans un autre terminal) | Un `SUCCES`, un `REFUSE` | Deux clients, une seule place : `synchronized` |

## À savoir

- Le remplissage de `PARKING_02` est aléatoire : en général moins de 20 secondes, rarement plus de 40.
- Pour couper un agent à la main, le lancer dans son propre terminal (voir le README) et faire `Ctrl+C`.
- Si le serveur redémarre, relancer aussi l'interface.
- L'étape 8 ne donne un `SUCCES` qu'une fois : la place reste réservée jusqu'au redémarrage du serveur.
