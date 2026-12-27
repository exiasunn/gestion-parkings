package server;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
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
    private final Set<String> parkingsAuSeuil = new HashSet<>();

    public Surveillance(ParkingRegistry registry, int delaiInactivite, int seuil){
        this.registry = registry;
        this.delaiInactivite = delaiInactivite;
        this.seuil = seuil;
    }

    public void verifierAgents(){
        LocalDateTime limite = LocalDateTime.now().minusSeconds(delaiInactivite); // limite vieillesse message
        
        for(ParkingState p : registry.getTous()) {
            boolean inactif = p.getDernierMessage().isBefore(limite);
            if (inactif && p.isActif()){
                p.setActif(false);
                ajouterAlerte(p.getParkingId(), "Agent inactif depuis plus de " + delaiInactivite + "s");
            }
        }
    }

    // synchronized : un seul thread a la fois touche la liste 
    private synchronized void ajouterAlerte(String parkingId, String message){
        alertes.add(new Alert(LocalDateTime.now(), parkingId, message));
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

            if (auDessus && !parkingsAuSeuil.contains(id)) {
                parkingsAuSeuil.add(id);
                ajouterAlerte(id, "Taux d'occupation superieur a " + seuil + " %");
            }
            if (!auDessus){
                parkingsAuSeuil.remove(id);
            }
        }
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
