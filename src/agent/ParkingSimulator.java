package agent;

import common.ParkingState;
import common.TcpEventMessage;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;
import java.util.concurrent.BlockingQueue;

// simulation de capteurs 
//
public class ParkingSimulator implements Runnable {
    private final String parkingId;
    private final String localisation;
    private final int totalPlaces;
    private final int intervalleMs;
    private final BlockingQueue<TcpEventMessage> evenements;
    private final Random random = new Random();
    private int occupiedPlaces;
    // cumules depuis le demarrage : le serveur en deduit les mouvements, meme si un paquet UDP se perd
    private int entrees = 0;
    private int sorties = 0;

    public ParkingSimulator(String parkingId, String localisation, int totalPlaces, int intervalleMs,
                            BlockingQueue<TcpEventMessage> evenements) {
        this.parkingId = parkingId;
        this.localisation = localisation;
        this.totalPlaces = totalPlaces;
        this.intervalleMs = intervalleMs;
        this.evenements = evenements;
        this.occupiedPlaces = random.nextInt(totalPlaces + 1);
        if (occupiedPlaces == totalPlaces) {
            signalerComplet();
        }
    }

    // etat actuel lu par le thread d'envoi
    public synchronized ParkingState getEtat() {
        return new ParkingState(parkingId, localisation, totalPlaces, occupiedPlaces,
                entrees, sorties, LocalDateTime.now());
    }

    private synchronized void changerOccupation() {
        boolean entree = random.nextInt(100) < 55;
        if (entree && occupiedPlaces < totalPlaces) {
            occupiedPlaces++;
            entrees++;
            if (occupiedPlaces == totalPlaces) {
                signalerComplet();
            }
        } else if (!entree && occupiedPlaces > 0) {
            if (occupiedPlaces == totalPlaces) {
                signaler("LIBERATION", "Une place s'est liberee");
            }
            occupiedPlaces--;
            sorties++;
        }

        // evenement rare : capteur defaillant
        if (random.nextInt(200) == 0) {
            signaler("ANOMALIE", "Capteur defaillant place " + (random.nextInt(totalPlaces) + 1));
        }
    }

    private void signalerComplet() {
        signaler("COMPLET", "Les " + totalPlaces + " places sont occupees");
    }

    // offer ne bloque jamais la simulation, meme si le serveur est absent
    private void signaler(String type, String details) {
        TcpEventMessage msg = new TcpEventMessage();
        msg.parkingId = parkingId;
        msg.type = type;
        msg.details = details;
        msg.timestamp = DateTimeFormatter.ISO_LOCAL_DATE_TIME.format(LocalDateTime.now().withNano(0));
        if (!evenements.offer(msg)) {
            System.err.println("[TCP] file pleine, evenement perdu : " + type);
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
