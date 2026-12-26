package agent;

import common.AppConfig;
import common.TcpEventMessage;

import java.net.InetAddress;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

// Demarre un agent 

public class AgentMain {
    public static void main(String[] args) throws Exception {
        String chemin = args.length > 0 ? args[0] : "config/agent.properties";
        AppConfig config = new AppConfig(chemin);
        String serverHost = config.getString("server.host", "localhost");

        // file partagee : la simulation depose les evenements, le thread TCP les envoie
        BlockingQueue<TcpEventMessage> evenements = new LinkedBlockingQueue<>(1000);

        ParkingSimulator simulateur = new ParkingSimulator(
                config.getString("parking.id", "PARKING_01"),
                config.getString("parking.localisation", "Inconnue"),
                config.getInt("parking.places", 100),
                config.getInt("simulation.intervalle", 700),
                evenements);

        UdpSender envoiUdp = new UdpSender(
                simulateur,
                InetAddress.getByName(serverHost),
                config.getInt("serveur.udp.port", 9876),
                config.getInt("envoi.intervalle", 2) * 1000,
                config.getInt("panne.apres", 0) * 1000L,
                config.getInt("panne.duree", 0) * 1000L);

        TcpEventSender envoiTcp = new TcpEventSender(
                serverHost,
                config.getInt("serveur.tcp.port", 9877),
                evenements);

        new Thread(simulateur, "simulation").start();
        new Thread(envoiUdp, "envoi-udp").start();
        new Thread(envoiTcp, "envoi-tcp").start();
    }
}
