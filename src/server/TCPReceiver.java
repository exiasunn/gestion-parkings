package server;

import common.TcpEventMessage;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

// serveur TCP multi-clients : un thread par agent connecte
public class TCPReceiver implements Runnable {
    private final int port;
    private final Historique historique;

    public TCPReceiver(int port, Historique historique) {
        this.port = port;
        this.historique = historique;
    }

    @Override
    public void run() {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("[TCP] en ecoute sur le port " + port);

            while (!Thread.currentThread().isInterrupted()) {
                Socket socket = serverSocket.accept(); // bloque jusqu'a la connexion d'un agent
                Thread handler = new Thread(new AgentHandler(socket, historique),
                        "tcp-agent-" + socket.getRemoteSocketAddress());
                handler.setDaemon(true); // s'arrete avec le serveur
                handler.start();
            }
        } catch (IOException e) {
            System.err.println("[TCP] erreur serveur : " + e.getMessage());
        }
    }

    // traite la connexion d'un seul agent
    private static class AgentHandler implements Runnable {
        private final Socket socket;
        private final Historique historique;

        AgentHandler(Socket socket, Historique historique) {
            this.socket = socket;
            this.historique = historique;
        }

        @Override
        public void run() {
            String agent = socket.getRemoteSocketAddress().toString();
            System.out.println("[TCP] agent connecte : " + agent);

            try (socket;
                 BufferedReader entree = new BufferedReader(
                         new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
                 Writer sortie = new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8)) {

                String ligne;
                while ((ligne = entree.readLine()) != null) { // null : l'agent a ferme la connexion
                    sortie.write(traiter(ligne) + "\n");
                    sortie.flush();
                }
            } catch (IOException e) {
                System.err.println("[TCP] connexion perdue : " + e.getMessage());
            }
            System.out.println("[TCP] agent deconnecte : " + agent);
        }

        // renvoie la reponse a envoyer a l'agent
        private String traiter(String ligne) {
            try {
                TcpEventMessage msg = depuisJson(ligne);
                historique.ajouter(msg.parkingId, msg.type, msg.details);
                System.out.println("[TCP] recu de " + msg.parkingId + " : " + msg.type + " -> " + msg.details);
                return "OK";
            } catch (IllegalArgumentException e) {
                System.err.println("[TCP] message ignore : " + e.getMessage());
                return "INVALIDE";
            }
        }
    }

    static TcpEventMessage depuisJson(String json) {
        TcpEventMessage msg = new TcpEventMessage();
        msg.parkingId = JsonUtil.extraireString(json, "parkingId");
        msg.type = JsonUtil.extraireString(json, "type");
        msg.details = JsonUtil.extraireString(json, "details");
        msg.timestamp = JsonUtil.extraireString(json, "timestamp");
        return msg;
    }
}
