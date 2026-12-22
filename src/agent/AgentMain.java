package agent;

import common.AppConfig;
import common.ParkingState;

// demmarre un agent

public class AgentMain {
    public static void main(String[] args) throws InterruptedException {
        String chemin = args.length > 0 ? args[0] : "config/agent.properties";
        AppConfig config = new AppConfig(chemin);

        ParkingSimulator simulateur = new ParkingSimulator(
                config.getString("parking.id", "PARKING_01"),
                config.getString("parking.localisation", "Inconnue"),
                config.getInt("parking.places", 100),
                config.getInt("simulation.intervalle", 700));

        Thread threadSimulation = new Thread(simulateur, "simulation");
        threadSimulation.start();

        // affichage temporaire
        while (true) {
            ParkingState etat = simulateur.getEtat();
            System.out.println(etat.getParkingId() + " : " + etat.getOccupiedPlaces() + "/" + etat.getTotalPlaces()
                    + " occupees, " + etat.getAvailablePlaces() + "libres");
            Thread.sleep(2000);
        }
    }
}
