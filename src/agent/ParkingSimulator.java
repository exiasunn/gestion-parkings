package agent;

import common.ParkingState;
import java.time.LocalDateTime;
import java.util.Random;

// simulation de capteurs 
//
public class ParkingSimulator implements Runnable {
    private final String parkingId;
    private final String localisation;
    private final int totalPlaces;
    private final int intervalleMs;
    private final Random random = new Random();
    private int occupiedPlaces;

    public ParkingSimulator(String parkingId, String localisation, int totalPlaces, int intervalleMs) {
        this.parkingId = parkingId;
        this.localisation = localisation;
        this.totalPlaces = totalPlaces;
        this.intervalleMs = intervalleMs;
        this.occupiedPlaces = random.nextInt(totalPlaces + 1);
    }

    // etat actuel lu par le thread d'envoi
    public synchronized ParkingState getEtat() {
        return new ParkingState(parkingId, localisation, totalPlaces, occupiedPlaces, LocalDateTime.now());
    }

    private synchronized void changerOccupation() {
        boolean entree = random.nextInt(100) < 55;
        if (entree && occupiedPlaces < totalPlaces) {
            occupiedPlaces++;
        } else if (!entree && occupiedPlaces > 0) {
            occupiedPlaces--;
        }
    }

    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            changerOccupation();
            try {
                Thread.sleep(intervalleMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

}
