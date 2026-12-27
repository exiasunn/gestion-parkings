package agent;

import common.TcpEventMessage;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.BlockingQueue;

// envoi des evenements au serveur en TCP, une ligne JSON par evenement
// la connexion reste ouverte et se refait toute seule si elle tombe
public class TcpEventSender implements Runnable {
    private static final int DELAI_RECONNEXION_MS = 3000;
    private static final int DELAI_REPONSE_MS = 5000;

    private final String serverHost;
    private final int serverPort;
    private final BlockingQueue<TcpEventMessage> evenements;
    // evenement pris dans la file mais pas encore confirme par le serveur
    private TcpEventMessage enCours;

    public TcpEventSender(String serverHost, int serverPort, BlockingQueue<TcpEventMessage> evenements) {
        this.serverHost = serverHost;
        this.serverPort = serverPort;
        this.evenements = evenements;
    }

    static String versJson(TcpEventMessage m) {
        return "{\"parkingId\":\"" + m.parkingId + "\","
                + "\"type\":\"" + m.type + "\","
                + "\"details\":\"" + m.details + "\","
                + "\"timestamp\":\"" + m.timestamp + "\"}";
    }

    @Override
    public void run() {
        try {
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    envoyerEvenements();
                } catch (IOException e) {
                    System.err.println("[TCP] serveur injoignable, nouvel essai : " + e.getMessage());
                }
                Thread.sleep(DELAI_RECONNEXION_MS);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // ne se termine que par une exception (connexion perdue ou thread interrompu)
    private void envoyerEvenements() throws IOException, InterruptedException {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(serverHost, serverPort), DELAI_REPONSE_MS);
            socket.setSoTimeout(DELAI_REPONSE_MS);
            Writer sortie = new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8);
            BufferedReader entree = new BufferedReader(
                    new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            System.out.println("[TCP] connecte a " + serverHost + ":" + serverPort);

            while (true) {
                if (enCours == null) {
                    enCours = evenements.take(); // bloque tant que la file est vide
                }
                sortie.write(versJson(enCours) + "\n");
                sortie.flush();

                // sans reponse, l'evenement reste en cours et sera renvoye
                if (entree.readLine() == null) {
                    throw new IOException("connexion fermee par le serveur");
                }
                System.out.println("[TCP] envoye : " + enCours.type + " -> " + enCours.details);
                enCours = null;
            }
        }
    }
}
