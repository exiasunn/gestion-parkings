# Scénarios de tests

Prérequis : projet compilé, serveur démarré et 3 agents lancés (voir [guide.md](guide.md)). Exécutés le 28 décembre 2026.

| # | Ce qui est testé | Comment | Résultat attendu | Obtenu |
| --- | --- | --- | --- | --- |
| 1 | États UDP | Lancer les 3 agents | 3 parkings dans l'onglet Parkings, valeurs qui changent | Conforme |
| 2 | Événements TCP | Attendre que `PARKING_02` soit plein | `COMPLET` dans le terminal du serveur et dans l'historique | Conforme |
| 3 | Entrées et sorties | Onglet Reservations, afficher `MOUVEMENTS` | Entrées moins sorties = variation d'occupation | Conforme |
| 4 | Règles et droits de réservation | `java -cp out client.TestReservations` | `TOUS LES TESTS PASSENT` | 14 vérifications sur 14 |
| 5 | Réservations simultanées | Même commande : 1000 demandes, 20 threads, 50 places | Jamais deux réservations pour une place | 50 acceptées, 950 refusées |
| 6 | Deux clients, une place | `java -cp out client.TestConcurrence` | Un `SUCCES`, un `REFUSE` | Conforme |
| 7 | Alerte de seuil | Attendre que `PARKING_02` dépasse 90 % | Une alerte, pas plus d'une par minute et par parking | Conforme |
| 8 | Agent inactif | Attendre la panne de `PARKING_03` (45 s), ou `Ctrl+C` sur un agent | Alerte après 10 s, ligne grise, réservation refusée | Conforme |
| 9 | Reprise d'un agent | Attendre la fin de la panne (25 s) | Parking actif, ligne `REPRISE` dans l'historique | Conforme |
| 10 | Coupure du serveur | Tuer le serveur, le relancer, comparer les journaux | Reconnexion, aucun événement TCP perdu | 155 événements confirmés, 155 reçus |
| 11 | Messages invalides | Envoyer du texte quelconque en UDP et en TCP | Message ignoré, le serveur continue | Conforme (`INVALIDE` en TCP) |
| 12 | Connexion et rôles | `admin`, `user`, puis un mauvais mot de passe | 4 onglets, 2 onglets, refus | Conforme |
| 13 | Export CSV | Bouton `Exporter CSV` | `statistiques.csv` avec une ligne par parking | Conforme |
| 14 | Interface sans serveur | Lancer l'interface seule | Message d'erreur clair | Conforme |

## Remarques

- `TestReservations` choisit le parking actif qui a le plus de places libres et libère tout à la fin. Il refuse de démarrer s'il reste des réservations. S'il y a moins de 50 places libres, moins de 50 demandes sont acceptées : c'est normal.
- `TestConcurrence` laisse la place 3 de `PARKING_01` réservée. Pour le relancer, libérer d'abord cette place avec le compte `admin`.
- `client.TestAdmin` affiche les alertes, les rôles et les statistiques dans le terminal.
