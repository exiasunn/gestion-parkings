package agent;

import common.ParkingState;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;

import agent.ParkingSimulator;

// envoi périodique de l etat du parking au serveur, en UDP 
//
public class UdpSender implements Runnable {
    private final ParkingSimulator simulateur;
    private final InetAddress adresseServeur;
    private final int portServeur;
    private final int intervalleMs;

    public UdpSender(ParkingSimulator simulateur, InetAddress adresseServeur, int portServeur, int intervalleMs) {
        this.simulateur = simulateur;
        this.adresseServeur = adresseServeur;
        this.portServeur = portServeur;
        this.intervalleMs = intervalleMs;
    }

    // Construit le json a la main + localisation
    static String versJson(ParkingState e) {
        return "{\"parkingId\":\"" + e.getParkingId() + "\","
                + "\"localisation\":\"" + e.getLocalisation() + "\","
                + "\"totalPlaces\":" + e.getTotalPlaces() + ","
                + "\"occupiedPlaces\":" + e.getOccupiedPlaces() + ","
                + "\"availablePlaces\":" + e.getAvailablePlaces() + ","
                + "\"timestamp\":\"" + DateTimeFormatter.ISO_LOCAL_DATE_TIME.format(e.getDernierMessage().withNano(0))
                + "\"}";
    }

    @Override
    public void run() {
        try (DatagramSocket socket = new DatagramSocket()) {
            while (!Thread.currentThread().isInterrupted()) {
                String json = versJson(simulateur.getEtat());
                byte[] donnees = json.getBytes(StandardCharsets.UTF_8);

                socket.send(new DatagramPacket(donnees, donnees.length, adresseServeur, portServeur));
                System.out.println("[UDP] envoye : " + json);
                Thread.sleep(intervalleMs);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (IOException e) {
            System.err.println("[UDP] erreur : " + e.getMessage());
        }
    }
}
