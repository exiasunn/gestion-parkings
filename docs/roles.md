### Les 3 rôles

|  | **A : Communication temps réel** | **B : Réservations et concurrence** | **C : Surveillance et sécurité** |
| --- | --- | --- | --- |
| **Mission** | Faire arriver les données des parkings au serveur | Garantir qu'une place n'est jamais réservée deux fois | Détecter les problèmes et contrôler les accès |
| **Backend** | Agent complet (simulation, envoi UDP, événements TCP), récepteur UDP et serveur TCP multi-clients | Réserver, annuler, libérer ; synchronisation ; historique des opérations | Détection des agents inactifs, alertes de seuil, authentification et rôles, statistiques et export CSV |
| **Threads** | Threads de l'agent, un thread par agent connecté en TCP | `synchronized` ou verrous sur les réservations | Thread de surveillance périodique |
| **Service RMI** | `ParkingService` | `ReservationService` | `AdminService` (login, alertes, stats) |
| **Écran Swing** | Tableau de bord, recherche et filtres, actualisation automatique | Réservations et historique | Connexion, alertes visuelles, statistiques |
| **Démo** | Lancer plusieurs agents en direct | Deux clients réservent la même place en même temps | Couper un agent et voir l'alerte apparaître |