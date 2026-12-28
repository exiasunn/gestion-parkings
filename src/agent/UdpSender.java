package agent;

import common.ParkingState;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;

// envoi périodique de l etat du parking au serveur, en UDP 
//
public class UdpSender implements Runnable {
    private final ParkingSimulator simulateur;
    private final InetAddress adresseServeur;
    private final int portServeur;
    private final int intervalleMs;
    // panne simulee : aucun envoi pendant panneDureeMs, une fois panneApresMs ecoulees (0 = pas de panne)
    private final long panneApresMs;
    private final long panneDureeMs;

    public UdpSender(ParkingSimulator simulateur, InetAddress adresseServeur, int portServeur, int intervalleMs,
                     long panneApresMs, long panneDureeMs) {
        this.simulateur = simulateur;
        this.adresseServeur = adresseServeur;
        this.portServeur = portServeur;
        this.intervalleMs = intervalleMs;
        this.panneApresMs = panneApresMs;
        this.panneDureeMs = panneDureeMs;
    }

    // Construit le json a la main + localisation
    static String versJson(ParkingState e) {
        return "{\"parkingId\":\"" + e.getParkingId() + "\","
                + "\"localisation\":\"" + e.getLocalisation() + "\","
                + "\"totalPlaces\":" + e.getTotalPlaces() + ","
                + "\"occupiedPlaces\":" + e.getOccupiedPlaces() + ","
                + "\"availablePlaces\":" + e.getAvailablePlaces() + ","
                + "\"entrees\":" + e.getEntrees() + ","
                + "\"sorties\":" + e.getSorties() + ","
                + "\"timestamp\":\"" + DateTimeFormatter.ISO_LOCAL_DATE_TIME.format(e.getDernierMessage().withNano(0))
                + "\"}";
    }

    @Override
    public void run() {
        try (DatagramSocket socket = new DatagramSocket()) {
            long debut = System.nanoTime();
            boolean panneFaite = panneApresMs <= 0 || panneDureeMs <= 0;

            while (!Thread.currentThread().isInterrupted()) {
                if (!panneFaite && (System.nanoTime() - debut) / 1_000_000 >= panneApresMs) {
                    panneFaite = true;
                    System.out.println("[UDP] panne simulee pendant " + panneDureeMs / 1000 + " s");
                    Thread.sleep(panneDureeMs);
                    System.out.println("[UDP] fin de la panne");
                }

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
