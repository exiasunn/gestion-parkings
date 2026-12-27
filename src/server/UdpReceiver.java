package server;

import common.ParkingState;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

// recoit les etats des agents en UDP et met a jour le registre
public class UdpReceiver implements Runnable {
    private final int port;
    private final ParkingRegistry registry;

    public UdpReceiver(int port, ParkingRegistry registry) {
        this.port = port;
        this.registry = registry;
    }

    @Override
    public void run() {
        try (DatagramSocket socket = new DatagramSocket(port)) {
            System.out.println("[UDP] en ecoute sur le port " + port);
            byte[] tampon = new byte[1024];

            while (!Thread.currentThread().isInterrupted()) {
                DatagramPacket paquet = new DatagramPacket(tampon, tampon.length);
                socket.receive(paquet); // bloque jusqu'au prochain message

                String json = new String(paquet.getData(), 0, paquet.getLength(), StandardCharsets.UTF_8);
                try {
                    ParkingState etat = depuisJson(json);
                    registry.mettreAJour(etat);
                    System.out.println("[UDP] recu : " + etat.getParkingId() + " "
                            + etat.getOccupiedPlaces() + "/" + etat.getTotalPlaces());
                } catch (IllegalArgumentException e) {
                    // un message invalide ne doit pas arreter le thread
                    System.err.println("[UDP] message ignore : " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("[UDP] erreur : " + e.getMessage());
        }
    }

    static ParkingState depuisJson(String json) {
        String id = JsonUtil.extraireString(json, "parkingId");
        String localisation = JsonUtil.extraireString(json, "localisation");
        int total = JsonUtil.extraireInt(json, "totalPlaces");
        int occupees = JsonUtil.extraireInt(json, "occupiedPlaces");

        if (occupees > total) {
            throw new IllegalArgumentException("places incoherentes : " + occupees + "/" + total);
        }
        // heure du serveur, pas celle de l'agent
        return new ParkingState(id, localisation, total, occupees, LocalDateTime.now());
    }
}
