package common;

import java.io.Serializable;
import java.time.LocalDateTime;

/** Etat d'un parking. Le serveur en cree un nouveau a chaque message UDP recu. */
public class ParkingState implements Serializable {
    private static final long serialVersionUID = 2L;

    private final String parkingId;
    private final String localisation;
    private final int totalPlaces;
    private final int occupiedPlaces;
    /** Nombre d'entrees et de sorties depuis le demarrage de l'agent. */
    private final int entrees;
    private final int sorties;
    /** Heure du dernier message recu : sert a detecter les agents inactifs. */
    private final LocalDateTime dernierMessage;
    /** volatile : modifie par le thread de surveillance, lu par d'autres threads. */
    private volatile boolean actif = true;

    public ParkingState(String parkingId, String localisation, int totalPlaces,
                        int occupiedPlaces, int entrees, int sorties, LocalDateTime dernierMessage) {
        this.parkingId = parkingId;
        this.localisation = localisation;
        this.totalPlaces = totalPlaces;
        this.occupiedPlaces = occupiedPlaces;
        this.entrees = entrees;
        this.sorties = sorties;
        this.dernierMessage = dernierMessage;
    }

    public String getParkingId() { return parkingId; }
    public String getLocalisation() { return localisation; }
    public int getTotalPlaces() { return totalPlaces; }
    public int getOccupiedPlaces() { return occupiedPlaces; }
    public int getEntrees() { return entrees; }
    public int getSorties() { return sorties; }
    public int getAvailablePlaces() { return totalPlaces - occupiedPlaces; }
    public LocalDateTime getDernierMessage() { return dernierMessage; }
    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }

    /** Taux d'occupation en pourcentage. */
    public double getTauxOccupation() {
        return totalPlaces == 0 ? 0 : 100.0 * occupiedPlaces / totalPlaces;
    }
}
