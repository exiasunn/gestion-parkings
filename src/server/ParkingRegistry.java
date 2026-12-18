package server;

import common.ParkingState;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Etat de tous les parkings connus, partage entre les threads de A, B et C. */
public class ParkingRegistry {
    private final Map<String, ParkingState> parkings = new ConcurrentHashMap<>();

    /** Appele a chaque message recu d'un agent. */
    public void mettreAJour(ParkingState etat) {
        parkings.put(etat.getParkingId(), etat);
    }

    /** Renvoie null si le parking est inconnu. */
    public ParkingState get(String parkingId) {
        return parkings.get(parkingId);
    }

    public List<ParkingState> getTous() {
        return new ArrayList<>(parkings.values());
    }
}
