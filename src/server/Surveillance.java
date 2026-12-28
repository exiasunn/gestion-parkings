package server;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;

import common.ParkingState;
import common.Alert;

// thread de surveillance periodique (C)
public class Surveillance implements Runnable{
    private final ParkingRegistry registry; // partage avec les autres threads
    private final int delaiInactivite;
    private final List<Alert> alertes = new ArrayList<>(); // partage avec les threads RMI
    private final int seuil;
    private final int delaiRepetition; // secondes minimum entre deux alertes de seuil d'un meme parking
    private final Historique historique;
    // utilises seulement par le thread de surveillance
    private final Set<String> parkingsAuSeuil = new HashSet<>();
    private final Map<String, LocalDateTime> derniereAlerteSeuil = new HashMap<>();
    private final Set<String> parkingsInactifs = new HashSet<>();

    public Surveillance(ParkingRegistry registry, int delaiInactivite, int seuil,
                        int delaiRepetition, Historique historique){
        this.registry = registry;
        this.delaiInactivite = delaiInactivite;
        this.seuil = seuil;
        this.delaiRepetition = delaiRepetition;
        this.historique = historique;
    }

    public void verifierAgents(){
        LocalDateTime limite = LocalDateTime.now().minusSeconds(delaiInactivite); // limite vieillesse message
        
        for(ParkingState p : registry.getTous()) {
            boolean inactif = p.getDernierMessage().isBefore(limite);
            if (inactif && p.isActif()){
                p.setActif(false);
                parkingsInactifs.add(p.getParkingId());
                ajouterAlerte(p.getParkingId(), "Agent inactif depuis plus de " + delaiInactivite + "s");
            }
            // un nouveau message est arrive depuis l'alerte
            if (!inactif && parkingsInactifs.remove(p.getParkingId())) {
                historique.ajouter(p.getParkingId(), "REPRISE", "L'agent transmet a nouveau");
            }
        }
    }

    // synchronized : un seul thread a la fois touche la liste 
    private synchronized void ajouterAlerte(String parkingId, String message){
        alertes.add(new Alert(LocalDateTime.now(), parkingId, message));
        historique.ajouter(parkingId, "ALERTE", message);
        System.out.println("[ALERTE] " + parkingId + " : " + message);
    }

    // synchronized
    // appelee par AdminService : on renvoie une copie
    public synchronized List<Alert> getAlertes() {
        return new ArrayList<>(alertes);
    }

    private void verifierSeuils() {
        for (ParkingState p : registry.getTous()) {
            String id = p.getParkingId();
            boolean auDessus = p.getTauxOccupation() > seuil;

            if (auDessus && !parkingsAuSeuil.contains(id) && delaiEcoule(id)) {
                parkingsAuSeuil.add(id);
                derniereAlerteSeuil.put(id, LocalDateTime.now());
                ajouterAlerte(id, "Taux d'occupation superieur a " + seuil + " %");
            }
            if (!auDessus){
                parkingsAuSeuil.remove(id);
            }
        }
    }

    // evite de repeter l'alerte quand un parking oscille autour du seuil
    private boolean delaiEcoule(String id) {
        LocalDateTime derniere = derniereAlerteSeuil.get(id);
        return derniere == null || derniere.isBefore(LocalDateTime.now().minusSeconds(delaiRepetition));
    }

    @Override
    public void run() {
        try {
            while (!Thread.currentThread().isInterrupted()){ // tant qu'arrêt non demandé
                System.out.println("[SURVEILLANCE] verification...");
                verifierAgents();
                verifierSeuils();
                Thread.sleep(1000); // attend 1s
            }
        } catch (InterruptedException e) {
            // thread se termine
        }
    }
}
